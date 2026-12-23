package app.photidy.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.photidy.core.data.PhotidyGraph
import app.photidy.core.model.PhotoSearch
import app.photidy.core.model.PhotoWithState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

data class SearchUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val results: List<PhotoWithState> = emptyList(),
    val hasAccess: Boolean = true,
)

@OptIn(FlowPreview::class)
class SearchViewModel : ViewModel() {

    private val photoRepository = PhotidyGraph.photoRepository
    private val query = MutableStateFlow("")

    /**
     * Search waits a short moment after the last keystroke so ten thousand photos are not
     * rescanned for every character, while the text field itself stays instant.
     */
    private val results = combine(
        photoRepository.photos,
        query.debounce(DEBOUNCE_MS),
    ) { photos, currentQuery ->
        if (currentQuery.isBlank()) emptyList() else PhotoSearch.search(photos, currentQuery)
    }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<SearchUiState> = combine(
        query,
        results,
        photoRepository.libraryState,
    ) { currentQuery, matches, library ->
        SearchUiState(
            isLoading = false,
            query = currentQuery,
            results = if (currentQuery.isBlank()) emptyList() else matches,
            hasAccess = library.hasAccess,
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(1_500),
        initialValue = SearchUiState(),
    )

    fun updateQuery(value: String) {
        query.value = value
    }

    fun clearQuery() {
        query.value = ""
    }

    private companion object {
        const val DEBOUNCE_MS = 150L
    }
}
