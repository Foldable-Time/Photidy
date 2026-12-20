package app.photidy.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.photidy.core.model.LibrarySnapshot
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private val Context.librarySessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "photidy_library",
)
private val Context.libraryReviewDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "photidy_library_review",
)
private val Context.libraryAnalysisDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "photidy_library_analysis",
)

/** Persistence boundary for the library snapshot, so the repository can be unit-tested. */
interface SnapshotStore {
    val snapshot: Flow<LibrarySnapshot>

    suspend fun update(transform: (LibrarySnapshot) -> LibrarySnapshot)

    /** Writes any pending change immediately; safe to call when the app goes to background. */
    fun flushAsync()
}

/**
 * Persists review state and the active tidy session split across three small JSON documents:
 * session, review decisions and analysis results (AI labels / perceptual hashes). A swipe
 * therefore only rewrites the tiny session document and the review states, while a slow AI or
 * hashing pass never re-encodes the session queue.
 *
 * The in-memory snapshot is the source of truth so updates only copy the few changed
 * collections on a background dispatcher; disk writes are debounced, and [flushAsync]
 * guarantees the latest state is written when the app leaves the foreground.
 */
class LibraryStore(
    context: Context,
    private val scope: CoroutineScope,
) : SnapshotStore {

    private val appContext = context.applicationContext
    private val legacyJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
    }
    private val legacyKey = stringPreferencesKey(LEGACY_SNAPSHOT_KEY)

    private val sessionDoc = JsonDocumentStore(
        scope = scope,
        dataStore = appContext.librarySessionDataStore,
        keyName = SESSION_KEY,
        serializer = SessionChunk.serializer(),
        initial = SessionChunk(),
        debounceMs = SESSION_DEBOUNCE_MS,
    )
    private val reviewDoc = JsonDocumentStore(
        scope = scope,
        dataStore = appContext.libraryReviewDataStore,
        keyName = REVIEW_KEY,
        serializer = ReviewStatesChunk.serializer(),
        initial = ReviewStatesChunk(),
        debounceMs = REVIEW_DEBOUNCE_MS,
    )
    private val analysisDoc = JsonDocumentStore(
        scope = scope,
        dataStore = appContext.libraryAnalysisDataStore,
        keyName = ANALYSIS_KEY,
        serializer = AnalysisStatesChunk.serializer(),
        initial = AnalysisStatesChunk(),
        debounceMs = ANALYSIS_DEBOUNCE_MS,
    )

    private val state = MutableStateFlow(LibrarySnapshot())
    private val loaded = CompletableDeferred<Unit>()
    private val updateMutex = Mutex()

    override val snapshot: Flow<LibrarySnapshot> = flow {
        loaded.await()
        emitAll(state)
    }

    init {
        scope.launch {
            sessionDoc.awaitLoaded()
            reviewDoc.awaitLoaded()
            analysisDoc.awaitLoaded()
            state.value = loadInitial()
            loaded.complete(Unit)
        }
    }

    private suspend fun loadInitial(): LibrarySnapshot {
        val legacyRaw = runCatching {
            appContext.librarySessionDataStore.data.first()[legacyKey]
        }.getOrNull()
        if (!legacyRaw.isNullOrBlank()) {
            val hasNewData = sessionDoc.current() != SessionChunk() ||
                reviewDoc.current().states.isNotEmpty() ||
                analysisDoc.current().states.isNotEmpty()
            if (!hasNewData) {
                val legacy = runCatching {
                    legacyJson.decodeFromString<LibrarySnapshot>(legacyRaw)
                }.getOrNull()
                if (legacy != null) {
                    val chunks = splitSnapshot(legacy)
                    sessionDoc.replace(chunks.session, immediate = true)
                    reviewDoc.replace(chunks.review, immediate = true)
                    analysisDoc.replace(chunks.analysis, immediate = true)
                    removeLegacyKey()
                    return legacy
                }
            } else {
                removeLegacyKey()
            }
        }
        return mergeChunks(sessionDoc.current(), reviewDoc.current(), analysisDoc.current())
    }

    private suspend fun removeLegacyKey() {
        runCatching {
            appContext.librarySessionDataStore.edit { preferences ->
                preferences.remove(legacyKey)
            }
        }
    }

    override suspend fun update(transform: (LibrarySnapshot) -> LibrarySnapshot) {
        withContext(Dispatchers.Default) {
            updateMutex.withLock {
                loaded.await()
                val current = state.value
                val next = transform(current)
                if (next == current) return@withLock
                state.value = next
                val dirty = diffSnapshot(current, next)
                if (dirty.session) sessionDoc.replace(next.toSessionChunk())
                if (dirty.review) reviewDoc.replace(next.toReviewChunk())
                if (dirty.analysis) analysisDoc.replace(next.toAnalysisChunk())
            }
        }
    }

    override fun flushAsync() {
        scope.launch {
            loaded.await()
            sessionDoc.flushAsync()
            reviewDoc.flushAsync()
            analysisDoc.flushAsync()
        }
    }

    private companion object {
        const val LEGACY_SNAPSHOT_KEY = "library_snapshot"
        const val SESSION_KEY = "library_session"
        const val REVIEW_KEY = "review_states"
        const val ANALYSIS_KEY = "analysis_states"
        const val SESSION_DEBOUNCE_MS = 250L
        const val REVIEW_DEBOUNCE_MS = 350L
        const val ANALYSIS_DEBOUNCE_MS = 900L
    }
}
