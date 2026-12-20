package app.photidy.core.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

/**
 * Keeps perceptual hashes up to date in the background for every photo that has a content URI.
 * Runs regardless of whether the AI model is enabled, because near-duplicate detection does
 * not need a model. Sample artwork is skipped.
 *
 * Hashing is heavy, so it only starts once a screen that needs duplicate data calls
 * [ensureStarted]; afterwards it follows catalog changes incrementally.
 */
class HashCoordinator(
    private val photoRepository: PhotoRepository,
    private val hasher: PhotoHasher,
    private val scope: CoroutineScope,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {

    private val startLock = Any()

    @Volatile
    private var started = false

    private var job: Job? = null

    fun ensureStarted() {
        if (started) return
        synchronized(startLock) {
            if (started) return
            started = true
            job = scope.launch(dispatcher) {
                // Seed once from the persisted snapshot, then only react to catalog changes. This
                // keeps the hasher from rescanning the whole library after every review decision.
                val known = photoRepository.snapshot.first().states
                    .filterValues { it.perceptualHash != null }
                    .keys
                    .toHashSet()
                photoRepository.catalog.collect { items ->
                    val pending = items.filter { item ->
                        item.contentUri != null && !item.isVideo && item.id !in known
                    }
                    if (pending.isEmpty()) return@collect
                    for (batch in pending.chunked(BATCH_SIZE)) {
                        currentCoroutineContext().ensureActive()
                        val hashes = HashMap<String, Long>(batch.size)
                        batch.forEach { item ->
                            hasher.hash(item)?.let { hash -> hashes[item.id] = hash }
                            known += item.id
                        }
                        if (hashes.isNotEmpty()) {
                            photoRepository.savePerceptualHashes(hashes)
                        }
                        yield()
                    }
                }
            }
        }
    }

    private companion object {
        const val BATCH_SIZE = 32
    }
}
