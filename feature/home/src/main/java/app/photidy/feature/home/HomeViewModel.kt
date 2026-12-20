package app.photidy.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.photidy.core.data.LibraryState
import app.photidy.core.data.PhotidyGraph
import app.photidy.core.model.LibraryStatsCalculator
import app.photidy.core.model.PhotoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val isLoading: Boolean = true,
    val totalPhotos: Int = 0,
    val organizedCount: Int = 0,
    val favoriteCount: Int = 0,
    val deleteCount: Int = 0,
    val deleteBytes: Long = 0,
    val activeSessionRemaining: Int? = null,
    val sessionCompleted: Boolean = false,
    val previewPhotos: List<PhotoItem> = emptyList(),
    val library: LibraryState = LibraryState(),
)

class HomeViewModel : ViewModel() {

    private val photoRepository = PhotidyGraph.photoRepository

    val uiState: StateFlow<HomeUiState> = combine(
        photoRepository.catalog,
        photoRepository.snapshot,
        photoRepository.photoIndex,
        photoRepository.libraryState,
    ) { catalog, snapshot, photoIndex, library ->
        val stats = LibraryStatsCalculator.calculate(catalog, snapshot.states)
        val session = snapshot.session
        // A session stays dormant while access is revoked; it resumes once access returns.
        val active = session?.takeUnless { it.isComplete }?.takeIf { library.hasAccess }

        val previews = if (active != null) {
            active.queue.drop(active.cursor).take(3).mapNotNull { photoIndex[it] }
        } else {
            catalog.take(3)
        }

        HomeUiState(
            isLoading = false,
            totalPhotos = stats.total,
            organizedCount = stats.organized,
            favoriteCount = stats.favorites,
            deleteCount = stats.deleteCount,
            deleteBytes = stats.deleteBytes,
            activeSessionRemaining = active?.remaining,
            sessionCompleted = session?.isComplete == true && library.hasAccess,
            previewPhotos = previews,
            library = library,
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(1_500),
            initialValue = HomeUiState(),
        )

    /** Called after the read permission request succeeds so the scan can start immediately. */
    fun onAccessGranted() {
        photoRepository.refreshDeviceLibrary()
    }
}
