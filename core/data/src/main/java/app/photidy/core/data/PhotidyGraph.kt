package app.photidy.core.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Minimal manual dependency graph. A DI framework would add build complexity without
 * value at this stage; feature ViewModels receive their dependencies from here.
 */
object PhotidyGraph {

    @Volatile
    private var initialized = false

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** One shared worker for AI inference and thumbnail hashing, isolated from UI compute. */
    private val analysisDispatcher = Dispatchers.Default.limitedParallelism(1)

    private lateinit var appContext: Context

    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var photoRepository: PhotoRepository
        private set

    lateinit var aiModelManager: AiModelManager
        private set

    lateinit var aiTagger: AiTagger
        private set

    lateinit var aiAnalysis: AiAnalysisCoordinator
        private set

    lateinit var hashAnalysis: HashCoordinator
        private set

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            appContext = context.applicationContext
            settingsRepository = SettingsRepository(appContext, scope)
            photoRepository = PhotoRepository(
                store = LibraryStore(appContext, scope),
                mediaLibrary = AndroidMediaLibrary(appContext),
                mediaEditor = AndroidMediaEditor(appContext),
                settings = settingsRepository.settings,
                scope = scope,
            )
            aiModelManager = AiModelManager(appContext, settingsRepository)
            aiTagger = AiTagger(appContext, aiModelManager)
            aiAnalysis = AiAnalysisCoordinator(
                photoRepository = photoRepository,
                settings = settingsRepository.settings,
                modelState = aiModelManager.state,
                modelAvailability = aiModelManager,
                aiTagger = aiTagger,
                scope = scope,
                dispatcher = analysisDispatcher,
            )
            hashAnalysis = HashCoordinator(
                photoRepository = photoRepository,
                hasher = PerceptualHasher(appContext),
                scope = scope,
                dispatcher = analysisDispatcher,
            )
            initialized = true
        }
    }
}
