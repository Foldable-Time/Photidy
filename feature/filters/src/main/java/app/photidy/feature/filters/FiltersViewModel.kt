package app.photidy.feature.filters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.photidy.core.data.PhotidyGraph
import app.photidy.core.model.Album
import app.photidy.core.model.DateRangeFilter
import app.photidy.core.model.MediaFilter
import app.photidy.core.model.PhotoFilter
import app.photidy.core.model.PhotoSort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

data class FiltersUiState(
    val isLoading: Boolean = true,
    val filter: PhotoFilter = PhotoFilter(),
    val matchCount: Int = 0,
    val albums: List<Album> = emptyList(),
    val recentFilters: List<PhotoFilter> = emptyList(),
    val hasAccess: Boolean = true,
)

private data class LibraryInfo(
    val albums: List<Album>,
    val hasAccess: Boolean,
)

class FiltersViewModel : ViewModel() {

    private val photoRepository = PhotidyGraph.photoRepository
    private val settingsRepository = PhotidyGraph.settingsRepository

    /** Reviewed photos stay out of the way by default, so a second pass resumes where it ended. */
    private val defaultFilter = PhotoFilter(unorganizedOnly = true)
    private val filter = MutableStateFlow(defaultFilter)

    private val libraryInfo = combine(
        photoRepository.albums,
        photoRepository.libraryState,
    ) { albums, library -> LibraryInfo(albums = albums, hasAccess = library.hasAccess) }

    val uiState: StateFlow<FiltersUiState> = combine(
        filter,
        photoRepository.photos,
        libraryInfo,
        settingsRepository.settings,
    ) { current, photos, library, settings ->
        FiltersUiState(
            isLoading = false,
            filter = current,
            matchCount = current.countMatches(photos, System.currentTimeMillis()),
            albums = library.albums,
            recentFilters = settings.recentFilters,
            hasAccess = library.hasAccess,
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(1_500),
        initialValue = FiltersUiState(
            filter = defaultFilter,
            albums = photoRepository.albums.value,
            hasAccess = photoRepository.libraryState.value.hasAccess,
        ),
    )

    fun selectAlbum(albumId: String?) {
        updateFilter { it.copy(albumId = albumId) }
    }

    fun selectMedia(media: MediaFilter) {
        updateFilter { it.copy(media = media) }
    }

    fun selectDateRange(range: DateRangeFilter) {
        updateFilter { it.copy(dateRange = range) }
    }

    fun selectSort(sort: PhotoSort) {
        updateFilter { it.copy(sort = sort) }
    }

    fun setUnorganizedOnly(value: Boolean) {
        updateFilter { it.copy(unorganizedOnly = value) }
    }

    fun applyRecent(recent: PhotoFilter) {
        filter.value = recent
    }

    fun reset() {
        filter.value = defaultFilter
    }

    /** Starts a session and remembers the filter so it can be reused from the top of the screen. */
    suspend fun startSession(): Int {
        val current = filter.value
        val count = photoRepository.startSession(current)
        if (count > 0) {
            settingsRepository.update { settings ->
                settings.copy(
                    recentFilters = (listOf(current) + settings.recentFilters.filterNot { it == current })
                        .take(MAX_RECENT_FILTERS),
                )
            }
        }
        return count
    }

    private fun updateFilter(transform: (PhotoFilter) -> PhotoFilter) {
        filter.value = transform(filter.value)
    }

    private companion object {
        const val MAX_RECENT_FILTERS = 3
    }
}
