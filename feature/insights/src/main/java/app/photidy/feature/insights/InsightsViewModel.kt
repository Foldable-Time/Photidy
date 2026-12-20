package app.photidy.feature.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.photidy.core.data.PhotidyGraph
import app.photidy.core.model.InsightsCalculator
import app.photidy.core.model.InsightsSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

data class InsightsUiState(
    val summary: InsightsSummary = InsightsSummary(),
    val hasAccess: Boolean = true,
)

class InsightsViewModel : ViewModel() {

    private val photoRepository = PhotidyGraph.photoRepository

    init {
        // Insights shows near-duplicate savings, which depend on perceptual hashes.
        PhotidyGraph.hashAnalysis.ensureStarted()
    }

    val uiState: StateFlow<InsightsUiState> = combine(
        photoRepository.photos,
        photoRepository.snapshot,
        photoRepository.libraryState,
    ) { photos, snapshot, library ->
        InsightsUiState(
            summary = InsightsCalculator.calculate(photos, snapshot.session, System.currentTimeMillis()),
            hasAccess = library.hasAccess,
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(1_500),
            initialValue = InsightsUiState(),
        )
}
