package app.photidy.core.data

import app.photidy.core.model.AiModelTier
import app.photidy.core.model.AiTag
import app.photidy.core.model.AiTagging
import app.photidy.core.model.AppSettings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

data class AiScanProgress(
    val running: Boolean = false,
    val done: Int = 0,
    val remaining: Int = 0,
) {
    val total: Int
        get() = done + remaining
}

/** Reports whether the selected model file is present on disk; abstracted for testing. */
fun interface AiModelAvailability {
    fun hasModel(tier: AiModelTier): Boolean
}

/** Labels a single photo locally; abstracted so the coordinator can be tested with a fake. */
fun interface PhotoTagger {
    suspend fun analyze(photo: app.photidy.core.model.PhotoItem): List<AiTag>
}

/**
 * Labels the whole library once the user opted in, then keeps labeling only newly seen photos.
 * Photos without a content URI (sample artwork) are ignored, and a photo is remembered as
 * analyzed even when no label matched. Upgrading the model tier re-labels everything with the
 * new model.
 */
class AiAnalysisCoordinator(
    private val photoRepository: PhotoRepository,
    private val settings: Flow<AppSettings>,
    private val modelState: Flow<AiModelState>,
    private val modelAvailability: AiModelAvailability,
    private val aiTagger: PhotoTagger,
    private val scope: CoroutineScope,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {

    private val _progress = MutableStateFlow(AiScanProgress())
    val progress: StateFlow<AiScanProgress> = _progress.asStateFlow()

    private var job: Job? = null
    private var activeTier: AiModelTier? = null

    init {
        scope.launch {
            combine(
                settings,
                modelState,
            ) { currentSettings, model ->
                if (currentSettings.aiRecognitionEnabled && model is AiModelState.Ready) {
                    model.tier
                } else {
                    null
                }
            }
                .distinctUntilChanged()
                .collect { tier -> if (tier != null) start(tier) else stop() }
        }
    }

    private fun start(tier: AiModelTier) {
        if (job?.isActive == true && activeTier == tier) return
        job?.cancel()
        activeTier = tier
        job = scope.launch(dispatcher) {
            // Read the persisted states once, drop tags from another tier/version, then only
            // follow catalog changes. Review decisions no longer trigger full-library scans.
            val initialState = photoRepository.snapshot.first().states
            val stale = initialState.asSequence()
                .filter { (_, state) ->
                    state.aiAnalyzed &&
                        (state.aiModelTier != tier || state.aiTagVersion != AiTagging.VERSION)
                }
                .map { it.key }
                .toHashSet()
            val known = initialState.asSequence()
                .filter { (id, state) ->
                    id !in stale &&
                        state.aiAnalyzed &&
                        state.aiModelTier == tier &&
                        state.aiTagVersion == AiTagging.VERSION
                }
                .map { it.key }
                .toHashSet()
            if (stale.isNotEmpty()) {
                _progress.value = AiScanProgress()
                photoRepository.resetAiTags(stale)
            }

            photoRepository.catalog.collect { items ->
                if (!modelAvailability.hasModel(tier)) {
                    _progress.value = AiScanProgress()
                    return@collect
                }

                val pending = items.filter { item ->
                    item.contentUri != null && !item.isVideo && item.id !in known
                }
                if (pending.isEmpty()) {
                    _progress.value = AiScanProgress()
                    return@collect
                }

                _progress.value = AiScanProgress(running = true, remaining = pending.size)
                var done = 0
                for (batch in pending.chunked(BATCH_SIZE)) {
                    currentCoroutineContext().ensureActive()
                    if (!modelAvailability.hasModel(tier)) return@collect

                    val analyzedIds = HashSet<String>(batch.size)
                    val tags = HashMap<String, List<AiTag>>()
                    batch.forEach { item ->
                        val result = aiTagger.analyze(item)
                        analyzedIds += item.id
                        if (result.isNotEmpty()) tags[item.id] = result
                    }
                    if (!modelAvailability.hasModel(tier)) return@collect

                    photoRepository.saveAiTags(analyzedIds, tags, tier)
                    known += analyzedIds
                    done += batch.size
                    _progress.value = AiScanProgress(
                        running = true,
                        done = done,
                        remaining = (pending.size - done).coerceAtLeast(0),
                    )
                    // Let the UI and other collectors run between batches.
                    yield()
                }
                _progress.value = AiScanProgress()
            }
        }
    }

    private fun stop() {
        job?.cancel()
        job = null
        activeTier = null
        _progress.value = AiScanProgress()
    }

    private companion object {
        const val BATCH_SIZE = 32
    }
}
