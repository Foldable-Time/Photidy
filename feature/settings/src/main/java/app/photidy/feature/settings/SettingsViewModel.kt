package app.photidy.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.photidy.core.data.LibraryState
import app.photidy.core.data.PhotidyGraph
import app.photidy.core.data.UpdateState
import app.photidy.core.localization.LocaleController
import app.photidy.core.model.Album
import app.photidy.core.model.AnimationStyle
import app.photidy.core.model.AppLanguage
import app.photidy.core.model.AppSettings
import app.photidy.core.model.GestureAction
import app.photidy.core.model.GestureBindings
import app.photidy.core.model.SwipeDirection
import app.photidy.core.model.ThemeMode
import app.photidy.core.model.VisualStyle
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel : ViewModel() {

    private val settingsRepository = PhotidyGraph.settingsRepository
    private val photoRepository = PhotidyGraph.photoRepository

    val settings: StateFlow<AppSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(1_500),
        initialValue = AppSettings(),
    )

    val library: StateFlow<LibraryState> = photoRepository.libraryState

    /** Every album on the device, so excluded ones can be turned back on. */
    val albums: StateFlow<List<Album>> = photoRepository.allAlbums

    val updateState: StateFlow<UpdateState> = PhotidyGraph.updateRepository.state

    fun checkForUpdates() {
        viewModelScope.launch {
            PhotidyGraph.updateRepository.checkNow()
        }
    }

    fun setAutoUpdateCheck(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(autoUpdateCheck = enabled) }
            if (enabled) PhotidyGraph.updateRepository.checkIfDue()
        }
    }

    fun markUpdateHandled(versionName: String) {
        PhotidyGraph.updateRepository.dismiss(versionName)
    }

    fun setThemeMode(mode: ThemeMode) {
        update { it.copy(themeMode = mode) }
    }

    fun setVisualStyle(style: VisualStyle) {
        update { it.copy(visualStyle = style) }
    }

    fun setEffectIntensity(value: Float) {
        update { it.copy(effectIntensity = value.coerceIn(0f, 1f)) }
    }

    fun setAnimationStyle(style: AnimationStyle) {
        update { it.copy(animationStyle = style) }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        update { it.copy(animationsEnabled = enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        update { it.copy(hapticsEnabled = enabled) }
    }

    fun setGesture(direction: SwipeDirection, action: GestureAction) {
        update { settings ->
            settings.copy(gestures = settings.gestures.with(direction, action))
        }
    }

    fun resetGestures() {
        update { it.copy(gestures = GestureBindings.Default) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(language = language) }
            LocaleController.apply(language)
        }
    }

    fun toggleAlbum(albumId: String) {
        viewModelScope.launch {
            settingsRepository.update { settings ->
                val excluded = settings.excludedAlbumIds
                settings.copy(
                    excludedAlbumIds = if (albumId in excluded) {
                        excluded - albumId
                    } else {
                        excluded + albumId
                    },
                )
            }
        }
    }

    fun selectAllAlbums() {
        viewModelScope.launch {
            settingsRepository.update { it.copy(excludedAlbumIds = emptySet()) }
        }
    }

    fun clearAlbums(albumIds: Set<String>) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(excludedAlbumIds = albumIds) }
        }
    }

    fun onAccessGranted() {
        photoRepository.refreshDeviceLibrary()
    }

    fun refreshLibrary() {
        photoRepository.refreshDeviceLibrary()
    }

    private fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            settingsRepository.update(transform)
        }
    }
}
