package app.photidy.feature.organizer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.photidy.core.data.AlbumMove
import app.photidy.core.data.PhotidyGraph
import app.photidy.core.model.Album
import app.photidy.core.model.GestureAction
import app.photidy.core.model.GestureBindings
import app.photidy.core.model.PhotoDecision
import app.photidy.core.model.PhotoWithState
import app.photidy.core.model.SwipeDirection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionStatsUi(
    val reviewed: Int = 0,
    val total: Int = 0,
    val markedForDeletion: Int = 0,
    val favorites: Int = 0,
)

data class OrganizerUiState(
    val isLoading: Boolean = true,
    val hasSession: Boolean = false,
    val isComplete: Boolean = false,
    val current: PhotoWithState? = null,
    val next: PhotoWithState? = null,
    val upNext: List<PhotoWithState> = emptyList(),
    val total: Int = 0,
    val cursor: Int = 0,
    val remaining: Int = 0,
    val canUndo: Boolean = false,
    val gestureBindings: GestureBindings = GestureBindings.Default,
    val hapticsEnabled: Boolean = true,
    val pendingAlbumPhotoId: String? = null,
    val albums: List<Album> = emptyList(),
    val stats: SessionStatsUi? = null,
    val batchMode: Boolean = false,
    /** Photos still waiting in the queue, used by the batch picker. */
    val batchItems: List<PhotoWithState> = emptyList(),
    val batchIds: Set<String> = emptySet(),
    val hasAccess: Boolean = true,
) {
    val progress: Float
        get() = if (total == 0) 0f else cursor.toFloat() / total
}

sealed interface OrganizerEvent {
    data object Undone : OrganizerEvent

    /** Asks the route to show the system write confirmation for a real album move. */
    data class RequestMove(val move: AlbumMove) : OrganizerEvent

    data class MoveDone(val albumId: String, val albumTitle: String?) : OrganizerEvent

    data object MoveFailed : OrganizerEvent
}

class OrganizerViewModel : ViewModel() {

    private data class PanelState(
        val pendingAlbumPhotoId: String?,
        val batchActive: Boolean,
        val hasAccess: Boolean,
    )

    private val photoRepository = PhotidyGraph.photoRepository
    private val settingsRepository = PhotidyGraph.settingsRepository
    private val pendingAlbum = MutableStateFlow<String?>(null)
    private val batchActive = MutableStateFlow(false)
    private val batchSelection = MutableStateFlow<Set<String>>(emptySet())
    private val eventChannel = Channel<OrganizerEvent>(Channel.BUFFERED)

    val events = eventChannel.receiveAsFlow()

    private val panels = combine(
        pendingAlbum,
        batchActive,
        photoRepository.libraryState,
    ) { pendingAlbumPhotoId, active, library ->
        PanelState(
            pendingAlbumPhotoId = pendingAlbumPhotoId,
            batchActive = active,
            hasAccess = library.hasAccess,
        )
    }

    /**
     * Resolves only the cards around the cursor from the shared photo index, so a swipe never
     * maps or scans the whole library. Stats are computed once the session is complete and
     * batch items only while the batch picker is open.
     */
    private val baseState: StateFlow<OrganizerUiState> = combine(
        photoRepository.photoIndex,
        photoRepository.snapshot,
        settingsRepository.settings,
        panels,
        photoRepository.allAlbums,
    ) { index, snapshot, settings, panel, albums ->
        val session = snapshot.session
        fun itemAt(photoId: String): PhotoWithState? =
            index[photoId]?.let { PhotoWithState(it, snapshot.stateOf(photoId)) }

        val current = session?.currentPhotoId?.let(::itemAt)
        val next = session?.queue?.getOrNull(session.cursor + 1)?.let(::itemAt)
        val upNext = if (session != null) {
            session.queue.asSequence()
                .drop(session.cursor + 2)
                .take(5)
                .mapNotNull(::itemAt)
                .toList()
        } else {
            emptyList()
        }
        val isComplete = session != null && session.isComplete && session.total > 0
        val stats = if (session != null && isComplete) {
            var reviewed = 0
            var markedForDeletion = 0
            var favorites = 0
            session.queue.forEach { photoId ->
                if (photoId !in index) return@forEach
                val state = snapshot.stateOf(photoId)
                if (state.isReviewed) reviewed++
                if (state.decision == PhotoDecision.DELETE_CANDIDATE) markedForDeletion++
                if (state.favorite) favorites++
            }
            SessionStatsUi(
                reviewed = reviewed,
                total = session.total,
                markedForDeletion = markedForDeletion,
                favorites = favorites,
            )
        } else {
            null
        }
        val batchMode = panel.batchActive && session != null && !session.isComplete
        val batchItems = if (batchMode && session != null) {
            session.queue.asSequence()
                .drop(session.cursor)
                .filter { it in index }
                .filterNot { snapshot.stateOf(it).isReviewed }
                .map { PhotoWithState(index.getValue(it), snapshot.stateOf(it)) }
                .toList()
        } else {
            emptyList()
        }

        OrganizerUiState(
            isLoading = false,
            hasSession = session != null,
            isComplete = isComplete,
            current = current,
            next = next,
            upNext = upNext,
            total = session?.total ?: 0,
            cursor = session?.cursor ?: 0,
            remaining = session?.remaining ?: 0,
            canUndo = snapshot.undoStack.isNotEmpty(),
            gestureBindings = settings.gestures,
            hapticsEnabled = settings.hapticsEnabled,
            pendingAlbumPhotoId = panel.pendingAlbumPhotoId,
            albums = albums,
            stats = stats,
            batchMode = batchMode,
            batchItems = batchItems,
            hasAccess = panel.hasAccess,
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(1_500),
            initialValue = OrganizerUiState(
                albums = photoRepository.allAlbums.value,
                hasAccess = photoRepository.libraryState.value.hasAccess,
            ),
        )

    val uiState: StateFlow<OrganizerUiState> = combine(
        baseState,
        batchSelection,
    ) { base, selected ->
        base.copy(batchIds = if (base.batchMode) selected else emptySet())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(1_500),
        initialValue = baseState.value,
    )

    fun onDirection(direction: SwipeDirection) {
        performAction(uiState.value.gestureBindings.actionFor(direction))
    }

    fun onAction(action: GestureAction) {
        performAction(action)
    }

    private fun performAction(action: GestureAction) {
        if (action == GestureAction.NONE) return
        if (action.requiresAlbum) {
            pendingAlbum.value = uiState.value.current?.photo?.id
            return
        }
        viewModelScope.launch {
            photoRepository.commitAction(action)
        }
    }

    fun chooseAlbum(albumId: String) {
        val photoId = pendingAlbum.value ?: return
        pendingAlbum.value = null
        val move = photoRepository.albumMoveRequest(photoId, albumId)
        if (move == null) {
            // Sample photos, albums without a MediaStore path or Android 10 keep the plan-only flow.
            viewModelScope.launch {
                photoRepository.commitAction(GestureAction.ADD_TO_ALBUM, albumId)
            }
            return
        }
        viewModelScope.launch {
            eventChannel.send(OrganizerEvent.RequestMove(move))
        }
    }

    /** Called by the route with the result of the system write confirmation. */
    fun onMoveResult(move: AlbumMove, granted: Boolean) {
        if (!granted) {
            viewModelScope.launch { eventChannel.send(OrganizerEvent.MoveFailed) }
            return
        }
        viewModelScope.launch {
            val moved = photoRepository.completeAlbumMove(move)
            if (moved) {
                val album = photoRepository.allAlbums.value.firstOrNull { it.id == move.albumId }
                eventChannel.send(OrganizerEvent.MoveDone(move.albumId, album?.title))
            } else {
                eventChannel.send(OrganizerEvent.MoveFailed)
            }
        }
    }

    fun dismissAlbumPicker() {
        pendingAlbum.value = null
    }

    fun toggleBatchMode() {
        val next = !batchActive.value
        batchActive.value = next
        if (!next) batchSelection.value = emptySet()
    }

    fun toggleBatchSelection(photoId: String) {
        if (!batchActive.value) return
        batchSelection.update { ids ->
            if (photoId in ids) ids - photoId else ids + photoId
        }
    }

    fun selectAllBatch() {
        batchActive.value = true
        batchSelection.value = uiState.value.batchItems.mapTo(HashSet()) { it.photo.id }
    }

    fun clearBatchSelection() {
        batchSelection.value = emptySet()
    }

    /** Applies one decision to the whole batch and clears the selection. */
    fun applyBatch(action: GestureAction) {
        if (action == GestureAction.NONE || action.requiresAlbum) return
        val selected = batchSelection.value
        if (selected.isEmpty()) return
        val validIds = uiState.value.batchItems.asSequence()
            .map { it.photo.id }
            .filter { it in selected }
            .toHashSet()
        if (validIds.isEmpty()) return
        viewModelScope.launch {
            photoRepository.commitBatch(action, validIds)
            batchSelection.value = emptySet()
        }
    }

    fun undo() {
        viewModelScope.launch {
            if (photoRepository.undo()) {
                eventChannel.send(OrganizerEvent.Undone)
            }
        }
    }
}
