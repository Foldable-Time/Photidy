package app.photidy.feature.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.photidy.core.data.PhotidyGraph
import app.photidy.core.model.Timeline
import app.photidy.core.model.TimelineGrouping
import app.photidy.core.model.TimelineSection
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TimelineUiState(
    val isLoading: Boolean = true,
    val sections: List<TimelineSection> = emptyList(),
    val totalPhotos: Int = 0,
    val hapticsEnabled: Boolean = true,
    val grouping: TimelineGrouping = TimelineGrouping.MONTH,
)

class TimelineViewModel : ViewModel() {

    private val photoRepository = PhotidyGraph.photoRepository
    private val settingsRepository = PhotidyGraph.settingsRepository

    val uiState: StateFlow<TimelineUiState> = combine(
        photoRepository.photos,
        settingsRepository.settings,
    ) { photos, settings ->
        val sections = Timeline.sections(photos, settings.timelineGrouping)
        TimelineUiState(
            isLoading = false,
            sections = sections,
            totalPhotos = photos.size,
            hapticsEnabled = settings.hapticsEnabled,
            grouping = settings.timelineGrouping,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TimelineUiState(),
    )

    fun setGrouping(grouping: TimelineGrouping) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(timelineGrouping = grouping) }
        }
    }
}
