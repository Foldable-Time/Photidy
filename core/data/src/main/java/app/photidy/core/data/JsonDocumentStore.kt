package app.photidy.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.util.concurrent.atomic.AtomicLong

/**
 * A JSON document kept in memory and written back after a short pause.
 *
 * Encoding and decoding run on a background dispatcher and writes are coalesced by a version
 * counter, so hot paths such as sliders or swipes never block on disk while [flushAsync] still
 * guarantees the latest value is written when the app leaves the foreground.
 */
internal class JsonDocumentStore<T>(
    private val scope: CoroutineScope,
    private val dataStore: DataStore<Preferences>,
    keyName: String,
    private val serializer: KSerializer<T>,
    private val initial: T,
    private val debounceMs: Long,
) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
    }
    private val key = stringPreferencesKey(keyName)
    private val state = MutableStateFlow<T?>(null)
    private val loaded = CompletableDeferred<Unit>()
    private val updateMutex = Mutex()
    private val persistMutex = Mutex()
    private val version = AtomicLong(0L)

    @Volatile
    private var persistedVersion = 0L

    private var persistJob: Job? = null

    /** Emits the loaded value, then every change. */
    val values: Flow<T> = flow {
        loaded.await()
        emitAll(state.filterNotNull().distinctUntilChanged())
    }

    init {
        scope.launch {
            val stored = runCatching { dataStore.data.first()[key] }.getOrNull()
            state.value = decode(stored)
            loaded.complete(Unit)
        }
    }

    suspend fun awaitLoaded() = loaded.await()

    fun current(): T = state.value ?: initial

    suspend fun update(transform: (T) -> T) {
        updateMutex.withLock {
            awaitLoaded()
            val current = state.value ?: initial
            val next = transform(current)
            if (next != current) {
                apply(next)
                schedulePersist()
            }
        }
    }

    /** Replaces the value, optionally waiting for the write (used when migrating old data). */
    suspend fun replace(next: T, immediate: Boolean = false) {
        updateMutex.withLock {
            awaitLoaded()
            val current = state.value ?: initial
            if (next == current) return@withLock
            apply(next)
            if (immediate) persistNow() else schedulePersist()
        }
    }

    fun flushAsync() {
        scope.launch {
            awaitLoaded()
            persistNow()
        }
    }

    private fun apply(next: T) {
        state.value = next
        version.incrementAndGet()
    }

    private fun schedulePersist() {
        persistJob?.cancel()
        persistJob = scope.launch {
            delay(debounceMs)
            persistNow()
        }
    }

    private suspend fun persistNow() {
        persistMutex.withLock {
            val targetVersion = version.get()
            if (targetVersion == persistedVersion) return
            val current = state.value ?: return
            val encoded = withContext(Dispatchers.Default) {
                json.encodeToString(serializer, current)
            }
            try {
                dataStore.edit { preferences ->
                    preferences[key] = encoded
                }
                persistedVersion = targetVersion
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Keep the in-memory value; the next update or flush retries the write.
            }
        }
    }

    private fun decode(raw: String?): T {
        if (raw.isNullOrBlank()) return initial
        return runCatching { json.decodeFromString(serializer, raw) }.getOrElse { initial }
    }
}
