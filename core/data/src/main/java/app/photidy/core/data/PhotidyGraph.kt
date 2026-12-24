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

    private lateinit var appContext: Context

    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var photoRepository: PhotoRepository
        private set

    lateinit var updateRepository: UpdateRepository
        private set

    fun init(context: Context, versionName: String) {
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
            updateRepository = UpdateRepository(
                settingsRepository = settingsRepository,
                currentVersion = versionName,
                scope = scope,
            )
            initialized = true
        }
    }
}
