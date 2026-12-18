package app.photidy.core.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

/**
 * Keeps perceptual hashes up to date in the background for every photo that has a content URI.
 * Runs regardless of whether the AI model is enabled, because near-duplicate detection does
 * not need a model. Demo artwork is skipped.
 */
class HashCoordinator(
    private val photoRepository: PhotoRepository,
    private val hasher: PerceptualHasher,
    private val scope: CoroutineScope,
) {

    init {
        scope.launch {
            photoRepository.photos.collect { photos ->
                val pending = photos.filter {
                    it.photo.contentUri != null &&
                        !it.photo.isVideo &&
                        it.state.perceptualHash == null
                }
                if (pending.isEmpty()) return@collect
                for (batch in pending.chunked(BATCH_SIZE)) {
                    currentCoroutineContext().ensureActive()
                    val hashes = HashMap<String, Long>(batch.size)
                    batch.forEach { item ->
                        hasher.hash(item.photo)?.let { hash -> hashes[item.photo.id] = hash }
                    }
                    if (hashes.isNotEmpty()) {
                        photoRepository.savePerceptualHashes(hashes)
                    }
                    yield()
                }
            }
        }
    }

    private companion object {
        const val BATCH_SIZE = 8
    }
}
