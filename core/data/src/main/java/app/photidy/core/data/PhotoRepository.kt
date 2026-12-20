package app.photidy.core.data

import android.content.IntentSender
import android.net.Uri
import app.photidy.core.model.Album
import app.photidy.core.model.AiModelTier
import app.photidy.core.model.AiTag
import app.photidy.core.model.AiTagging
import app.photidy.core.model.AppSettings
import app.photidy.core.model.GestureAction
import app.photidy.core.model.LibrarySnapshot
import app.photidy.core.model.PhotoDecision
import app.photidy.core.model.PhotoFilter
import app.photidy.core.model.PhotoItem
import app.photidy.core.model.PhotoSort
import app.photidy.core.model.PhotoState
import app.photidy.core.model.PhotoWithState
import app.photidy.core.model.SessionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Single source of truth for the photo list and the user's review decisions.
 *
 * The catalog is read-only MediaStore data, narrowed to the albums the user chose to keep.
 * Every action only writes local review state; no file is modified or deleted except through
 * the system confirmation sheets triggered by the UI.
 */
/** Snapshot of the active photo source, used by Home and Settings. */
data class LibraryState(
    val hasAccess: Boolean = false,
    /** False when only the per-item "selected photos" grant is held. */
    val hasFullAccess: Boolean = false,
    val devicePhotoCount: Int = 0,
    val deviceAlbumCount: Int = 0,
    val isScanning: Boolean = false,
)

/** A system-approved move of one device photo into another album folder. */
data class AlbumMove(
    val intentSender: IntentSender,
    val uris: List<Uri>,
    val albumId: String,
    val relativePath: String,
    val photoId: String,
)

class PhotoRepository(
    private val store: SnapshotStore,
    private val mediaLibrary: MediaLibrary,
    private val mediaEditor: MediaEditor,
    settings: Flow<AppSettings>,
    private val scope: CoroutineScope,
    private val now: () -> Long = System::currentTimeMillis,
) {

    private val deviceLibrary = MutableStateFlow(DeviceLibrary())
    private val deviceScanning = MutableStateFlow(false)
    private val deviceAccess = MutableStateFlow(mediaLibrary.hasAccess())
    private val deviceFullAccess = MutableStateFlow(mediaLibrary.hasFullAccess())
    private val trash = MutableStateFlow(TrashSummary())
    private var rescanJob: Job? = null

    @Volatile
    private var rescanPending = false

    private val photosCacheLock = Any()
    private var cachedCatalog: List<PhotoItem>? = null
    private var cachedStates: Map<String, PhotoState>? = null
    private var cachedPhotos: List<PhotoWithState> = emptyList()

    /** Albums the user excluded; updated from settings without rescanning MediaStore. */
    private val excludedAlbums: StateFlow<Set<String>> = settings
        .map { it.excludedAlbumIds }
        .distinctUntilChanged()
        .stateIn(scope, SharingStarted.Eagerly, emptySet())

    private val visibleLibrary: StateFlow<DeviceLibrary> = combine(
        deviceLibrary,
        excludedAlbums,
    ) { device, excluded ->
        filterDeviceLibrary(device, excluded)
    }.stateIn(scope, SharingStarted.Eagerly, DeviceLibrary())

    /** Deleted media still restorable from Android's own trash. */
    val trashed: StateFlow<TrashSummary> = trash

    val snapshot: Flow<LibrarySnapshot> = store.snapshot

    val catalog: StateFlow<List<PhotoItem>> = visibleLibrary
        .map { it.photos }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    /** Albums included in tidying, i.e. the ones the user did not leave out. */
    val albums: StateFlow<List<Album>> = visibleLibrary
        .map { it.albums }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    /** Every device album, including excluded ones, for the album picker and move targets. */
    val allAlbums: StateFlow<List<Album>> = deviceLibrary
        .map { it.albums }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    /** Fast lookup for screens that resolve individual queue entries. */
    val photoIndex: StateFlow<Map<String, PhotoItem>> = catalog
        .map { items -> items.associateBy { it.id } }
        .stateIn(scope, SharingStarted.Eagerly, emptyMap())

    val libraryState: StateFlow<LibraryState> = combine(
        deviceLibrary,
        deviceScanning,
        deviceAccess,
        deviceFullAccess,
    ) { device, scanning, access, fullAccess ->
        LibraryState(
            hasAccess = access,
            hasFullAccess = fullAccess,
            devicePhotoCount = device.photos.size,
            deviceAlbumCount = device.albums.size,
            isScanning = scanning,
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = LibraryState(
            hasAccess = mediaLibrary.hasAccess(),
            hasFullAccess = mediaLibrary.hasFullAccess(),
        ),
    )

    /**
     * One shared off-main list for every screen. Unchanged [PhotoWithState] entries are reused
     * across snapshots, so one swipe only allocates the card whose state actually changed.
     */
    val photos: StateFlow<List<PhotoWithState>> = combine(snapshot, catalog) { snap, items ->
        buildPhotoList(items, snap.states)
    }.flowOn(Dispatchers.Default)
        .stateIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    init {
        runCatching { mediaLibrary.registerMediaObserver { scheduleRescan() } }
        scope.launch {
            excludedAlbums.collect { excluded -> pruneSessionForExclusions(excluded) }
        }
        if (deviceAccess.value) refreshDeviceLibrary()
    }

    private suspend fun pruneSessionForExclusions(excluded: Set<String>) {
        if (excluded.isEmpty()) return
        val removed = deviceLibrary.value.photos
            .asSequence()
            .filter { it.albumId in excluded }
            .mapTo(HashSet()) { it.id }
        if (removed.isEmpty()) return
        store.update { snapshot -> SessionEngine.removeFromQueue(snapshot, removed) }
    }

    private suspend fun pruneSessionToCatalog() {
        if (!deviceAccess.value) return
        val excluded = excludedAlbums.value
        val validIds = HashSet<String>(deviceLibrary.value.photos.size)
        deviceLibrary.value.photos.forEach { photo ->
            if (photo.albumId !in excluded) validIds += photo.id
        }
        store.update { snapshot ->
            val session = snapshot.session ?: return@update snapshot
            val missing = session.queue.filterTo(HashSet()) { it !in validIds }
            if (missing.isEmpty()) snapshot else SessionEngine.removeFromQueue(snapshot, missing)
        }
    }

    private fun buildPhotoList(
        items: List<PhotoItem>,
        states: Map<String, PhotoState>,
    ): List<PhotoWithState> = synchronized(photosCacheLock) {
        if (cachedCatalog === items && cachedStates === states) return cachedPhotos
        val sameCatalog = cachedCatalog === items
        val previousPhotos = cachedPhotos
        val previousStates = cachedStates
        val next = ArrayList<PhotoWithState>(items.size)
        for (index in items.indices) {
            val photo = items[index]
            val state = states[photo.id] ?: PhotoState.Initial
            val previous = if (sameCatalog && index < previousPhotos.size) previousPhotos[index] else null
            val reuse = previous != null &&
                previous.photo === photo &&
                (previousStates?.get(photo.id) ?: PhotoState.Initial) === state
            next += if (reuse) previous!! else PhotoWithState(photo, state)
        }
        cachedCatalog = items
        cachedStates = states
        cachedPhotos = next
        next
    }

    /** Writes pending session and review state while the app leaves the foreground. */
    fun flush() {
        store.flushAsync()
    }

    /** Called on resume: only re-reads MediaStore when the permission state changed. */
    fun refreshIfAccessChanged() {
        if (
            mediaLibrary.hasAccess() != deviceAccess.value ||
            mediaLibrary.hasFullAccess() != deviceFullAccess.value
        ) {
            refreshDeviceLibrary()
        }
    }

    /** Re-reads MediaStore. Safe to call repeatedly; concurrent scans collapse into one. */
    fun refreshDeviceLibrary() {
        deviceAccess.value = mediaLibrary.hasAccess()
        deviceFullAccess.value = mediaLibrary.hasFullAccess()
        if (!deviceAccess.value) {
            deviceLibrary.value = DeviceLibrary()
            trash.value = TrashSummary()
            return
        }
        if (deviceScanning.value) {
            rescanPending = true
            return
        }
        scope.launch {
            deviceScanning.value = true
            try {
                do {
                    rescanPending = false
                    // Pages arrive while the cursor is still open, so the first photos show up
                    // long before a very large library finishes scanning.
                    deviceLibrary.value = mediaLibrary.load { partial ->
                        deviceLibrary.value = partial
                    }
                    // Deletions land in Android's trash, so the count is refreshed with each scan.
                    trash.value = mediaLibrary.trashedSummary()
                } while (rescanPending)
                pruneSessionToCatalog()
            } finally {
                deviceScanning.value = false
            }
        }
    }

    private fun scheduleRescan() {
        if (!deviceAccess.value) return
        rescanJob?.cancel()
        rescanJob = scope.launch {
            delay(OBSERVER_DEBOUNCE_MS)
            refreshDeviceLibrary()
        }
    }

    /**
     * Builds the system delete request for real device photos. Demo entries are ignored because
     * they have no content URI; the caller decides what to show when the request is unsupported.
     */
    fun deleteRequest(ids: Set<String>): MediaRequest =
        mediaEditor.deleteRequest(contentUrisOf(ids))

    /** Called after the system confirmed the deletion: drops local state and re-scans. */
    suspend fun completeDeletion(ids: Set<String>) {
        if (ids.isEmpty()) return
        store.update { snapshot -> SessionEngine.forgetPhotos(snapshot, ids) }
        // Deletion is irreversible without the system trash, so persist it immediately.
        store.flushAsync()
        refreshDeviceLibrary()
    }

    /**
     * Prepares a system-approved album move for a real device photo. Demo photos and albums
     * without a MediaStore path keep the plan-only behaviour and return null.
     */
    fun albumMoveRequest(photoId: String, albumId: String): AlbumMove? {
        val photo = catalog.value.firstOrNull { it.id == photoId } ?: return null
        val uri = photo.contentUri?.let(Uri::parse) ?: return null
        val album = allAlbums.value.firstOrNull { it.id == albumId } ?: return null
        val path = album.relativePath ?: return null
        val request = mediaEditor.writeRequest(listOf(uri))
        if (request !is MediaRequest.Confirmation) return null
        return AlbumMove(
            intentSender = request.intentSender,
            uris = request.uris,
            albumId = albumId,
            relativePath = path,
            photoId = photoId,
        )
    }

    /** Moves the photo after the user approved the write request, then advances the session. */
    suspend fun completeAlbumMove(move: AlbumMove): Boolean {
        val moved = mediaEditor.moveToAlbum(move.uris, move.relativePath) > 0
        if (moved) {
            store.update { snapshot ->
                if (snapshot.session?.currentPhotoId == move.photoId) {
                    SessionEngine.commit(snapshot, GestureAction.ADD_TO_ALBUM, move.albumId)
                } else {
                    snapshot
                }
            }
            store.flushAsync()
            refreshDeviceLibrary()
        }
        return moved
    }

    private fun contentUrisOf(ids: Set<String>): List<Uri> = catalog.value
        .asSequence()
        .filter { it.id in ids }
        .mapNotNull { it.contentUri?.let(Uri::parse) }
        .toList()

    /** Applies [filter], stores the resulting queue and returns its size. */
    suspend fun startSession(filter: PhotoFilter): Int {
        var count = 0
        store.update { snapshot ->
            val matched = filter.applyTo(snapshot.toPhotoWithStates(catalog.value), now())
            // Random order is resolved once here so the session stays stable afterwards.
            val ordered = if (filter.sort == PhotoSort.RANDOM) matched.shuffled() else matched
            val queue = ordered.map { it.photo.id }
            count = queue.size
            if (queue.isEmpty()) {
                snapshot
            } else {
                SessionEngine.startSession(snapshot, queue, filter, now())
            }
        }
        if (count > 0) store.flushAsync()
        return count
    }

    suspend fun commitAction(action: GestureAction, albumId: String? = null) {
        store.update { snapshot ->
            SessionEngine.commit(snapshot, action, albumId)
        }
    }

    /** Applies one decision to every selected photo in the current queue. */
    suspend fun commitBatch(action: GestureAction, photoIds: Set<String>) {
        if (photoIds.isEmpty()) return
        store.update { snapshot ->
            SessionEngine.commitBatch(snapshot, photoIds, action)
        }
    }

    suspend fun undo(): Boolean {
        var undone = false
        store.update { snapshot ->
            if (snapshot.undoStack.isEmpty()) {
                snapshot
            } else {
                undone = true
                SessionEngine.undo(snapshot)
            }
        }
        return undone
    }

    suspend fun toggleFavorite(photoId: String) {
        updateState(photoId) { current ->
            current.copy(favorite = !current.favorite)
        }
    }

    suspend fun markForDeletion(photoId: String) {
        updateState(photoId) { current ->
            current.copy(decision = PhotoDecision.DELETE_CANDIDATE)
        }
    }

    /** Applies the deletion flag to several photos in one write. */
    suspend fun markManyForDeletion(photoIds: Set<String>) {
        if (photoIds.isEmpty()) return
        updateStates(photoIds) { current ->
            if (current.decision == PhotoDecision.DELETE_CANDIDATE) {
                current
            } else {
                current.copy(decision = PhotoDecision.DELETE_CANDIDATE)
            }
        }
    }

    /** Clears the deletion flag without marking the photo as reviewed. */
    suspend fun clearDeleteFlags(photoIds: Set<String>) {
        if (photoIds.isEmpty()) return
        updateStates(photoIds) { current ->
            if (current.decision == PhotoDecision.DELETE_CANDIDATE) {
                current.copy(decision = PhotoDecision.UNREVIEWED)
            } else {
                current
            }
        }
    }

    suspend fun markAsKept(photoId: String) {
        updateState(photoId) { current ->
            current.copy(decision = PhotoDecision.KEPT)
        }
    }

    /** Keeps the photos: removes them from the delete list and marks them reviewed as kept. */
    suspend fun markSelectedAsKept(photoIds: Set<String>) {
        if (photoIds.isEmpty()) return
        updateStates(photoIds) { current ->
            if (current.decision == PhotoDecision.DELETE_CANDIDATE) {
                current.copy(decision = PhotoDecision.KEPT)
            } else {
                current
            }
        }
    }

    /** Restores photos to the untouched state so they can be reviewed again later. */
    suspend fun restorePhotos(photoIds: Set<String>) {
        if (photoIds.isEmpty()) return
        updateStates(photoIds) { current ->
            if (current.decision == PhotoDecision.DELETE_CANDIDATE) {
                current.copy(decision = PhotoDecision.UNREVIEWED)
            } else {
                current
            }
        }
    }

    /**
     * Stores coarse on-device labels for the photos that were just analyzed. [analyzedIds]
     * includes photos without a match so they are not decoded again next time.
     */
    suspend fun saveAiTags(
        analyzedIds: Set<String>,
        tagsByPhoto: Map<String, List<AiTag>>,
        tier: AiModelTier,
    ) {
        if (analyzedIds.isEmpty()) return
        store.update { snapshot ->
            val currentStates = snapshot.states
            var mutable: MutableMap<String, PhotoState>? = null
            analyzedIds.forEach { id ->
                val current = mutable?.get(id) ?: currentStates[id] ?: PhotoState.Initial
                val tags = tagsByPhoto[id].orEmpty().distinct()
                val next = current.copy(
                    aiTags = tags,
                    aiAnalyzed = true,
                    aiModelTier = tier,
                    aiTagVersion = AiTagging.VERSION,
                )
                if (next == current) return@forEach
                val target = mutable ?: currentStates.toMutableMap().also { mutable = it }
                target[id] = next
            }
            val next = mutable ?: return@update snapshot
            snapshot.copy(states = next)
        }
    }

    /** Stores perceptual hashes computed from local thumbnails. */
    suspend fun savePerceptualHashes(hashes: Map<String, Long>) {
        if (hashes.isEmpty()) return
        store.update { snapshot ->
            val currentStates = snapshot.states
            var mutable: MutableMap<String, PhotoState>? = null
            hashes.forEach { (id, hash) ->
                val current = mutable?.get(id) ?: currentStates[id] ?: PhotoState.Initial
                if (current.perceptualHash != hash) {
                    val target = mutable ?: currentStates.toMutableMap().also { mutable = it }
                    target[id] = current.copy(perceptualHash = hash)
                }
            }
            val next = mutable ?: return@update snapshot
            snapshot.copy(states = next)
        }
    }

    /** Drops labels produced by a previous model tier so they can be regenerated. */
    suspend fun resetAiTags(photoIds: Set<String>) {
        if (photoIds.isEmpty()) return
        store.update { snapshot ->
            val currentStates = snapshot.states
            var mutable: MutableMap<String, PhotoState>? = null
            photoIds.forEach { id ->
                val current = mutable?.get(id) ?: currentStates[id] ?: return@forEach
                val next = current.copy(
                    aiTags = emptyList(),
                    aiAnalyzed = false,
                    aiModelTier = null,
                    aiTagVersion = 0,
                )
                if (next == current) return@forEach
                val target = mutable ?: currentStates.toMutableMap().also { mutable = it }
                if (next == PhotoState.Initial) target.remove(id) else target[id] = next
            }
            val next = mutable ?: return@update snapshot
            snapshot.copy(states = next)
        }
    }

    /** Applies [transform] to many photos with a single mutable map copy. */
    private suspend fun updateStates(
        photoIds: Set<String>,
        transform: (PhotoState) -> PhotoState,
    ) {
        store.update { snapshot ->
            val currentStates = snapshot.states
            var mutable: MutableMap<String, PhotoState>? = null
            photoIds.forEach { id ->
                val current = mutable?.get(id) ?: currentStates[id] ?: PhotoState.Initial
                val next = transform(current)
                if (next == current) return@forEach
                val target = mutable ?: currentStates.toMutableMap().also { mutable = it }
                if (next == PhotoState.Initial) target.remove(id) else target[id] = next
            }
            val next = mutable ?: return@update snapshot
            snapshot.copy(states = next)
        }
    }

    private suspend fun updateState(photoId: String, transform: (PhotoState) -> PhotoState) {
        store.update { snapshot ->
            val current = snapshot.states[photoId] ?: PhotoState.Initial
            val next = transform(current)
            if (next == current) {
                snapshot
            } else if (next == PhotoState.Initial) {
                snapshot.copy(states = snapshot.states - photoId)
            } else {
                snapshot.copy(states = snapshot.states + (photoId to next))
            }
        }
    }

    private companion object {
        const val OBSERVER_DEBOUNCE_MS = 600L
        const val STOP_TIMEOUT_MS = 1_500L
    }
}
