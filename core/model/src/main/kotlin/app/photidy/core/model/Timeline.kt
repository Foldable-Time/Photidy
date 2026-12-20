package app.photidy.core.model

import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.roundToInt

/** How the timeline buckets photos. */
@Serializable
enum class TimelineGrouping {
    MONTH,
    DAY,
}

/** Photos grouped by month or by day; newest groups come first. */
data class TimelineSection(
    val year: Int,
    val month: Int,
    val photos: List<PhotoItem>,
    /** Day of the month when grouped by day; 0 for month sections. */
    val day: Int = 0,
) {
    /** False for photos without a usable capture date, which are shown last. */
    val isDated: Boolean
        get() = year > 0 && month in 1..12

    /** True when this section covers a single day instead of a whole month. */
    val isDay: Boolean
        get() = isDated && day in 1..31
}

object Timeline {

    const val UNKNOWN_YEAR = 0

    fun sections(
        items: List<PhotoWithState>,
        grouping: TimelineGrouping = TimelineGrouping.MONTH,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<TimelineSection> = sectionsOfPhotos(items.map { it.photo }, grouping, zoneId)

    fun sectionsOfPhotos(
        items: List<PhotoItem>,
        grouping: TimelineGrouping = TimelineGrouping.MONTH,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<TimelineSection> {
        if (items.isEmpty()) return emptyList()
        return when (grouping) {
            TimelineGrouping.MONTH -> monthSections(items, zoneId)
            TimelineGrouping.DAY -> daySections(items, zoneId)
        }
    }

    private fun monthSections(
        items: List<PhotoItem>,
        zoneId: ZoneId,
    ): List<TimelineSection> {
        val dated = LinkedHashMap<YearMonth, MutableList<PhotoItem>>()
        val undated = mutableListOf<PhotoItem>()

        items.forEach { photo ->
            if (photo.capturedAt <= 0L) {
                undated += photo
            } else {
                val month = YearMonth.from(Instant.ofEpochMilli(photo.capturedAt).atZone(zoneId))
                dated.getOrPut(month) { mutableListOf() } += photo
            }
        }

        val sections = dated.entries
            .sortedByDescending { it.key }
            .map { (month, photos) ->
                TimelineSection(
                    year = month.year,
                    month = month.monthValue,
                    photos = photos.sortedByDescending { it.capturedAt },
                )
            }
            .toMutableList()

        if (undated.isNotEmpty()) {
            sections += unknownDateSection(undated)
        }
        return sections
    }

    private fun daySections(
        items: List<PhotoItem>,
        zoneId: ZoneId,
    ): List<TimelineSection> {
        val dated = LinkedHashMap<LocalDate, MutableList<PhotoItem>>()
        val undated = mutableListOf<PhotoItem>()

        items.forEach { photo ->
            if (photo.capturedAt <= 0L) {
                undated += photo
            } else {
                val date = Instant.ofEpochMilli(photo.capturedAt).atZone(zoneId).toLocalDate()
                dated.getOrPut(date) { mutableListOf() } += photo
            }
        }

        val sections = dated.entries
            .sortedByDescending { it.key }
            .map { (date, photos) ->
                TimelineSection(
                    year = date.year,
                    month = date.monthValue,
                    day = date.dayOfMonth,
                    photos = photos.sortedByDescending { it.capturedAt },
                )
            }
            .toMutableList()

        if (undated.isNotEmpty()) {
            sections += unknownDateSection(undated)
        }
        return sections
    }

    private fun unknownDateSection(undated: List<PhotoItem>) = TimelineSection(
        year = UNKNOWN_YEAR,
        month = 0,
        photos = undated.sortedBy { it.name },
    )

    /**
     * Maps a vertical scrubber position (0f = newest section at the top, 1f = oldest at the
     * bottom) to the nearest section index. Empty timelines resolve to 0.
     */
    fun sectionAt(fraction: Float, sectionCount: Int): Int {
        if (sectionCount <= 1) return 0
        val clamped = fraction.coerceIn(0f, 1f)
        return (clamped * (sectionCount - 1)).roundToInt().coerceIn(0, sectionCount - 1)
    }

    /** Inverse of [sectionAt]: vertical position of a section's tick on the scrubber. */
    fun fractionOf(sectionIndex: Int, sectionCount: Int): Float {
        if (sectionCount <= 1) return 0f
        return sectionIndex.coerceIn(0, sectionCount - 1).toFloat() / (sectionCount - 1).toFloat()
    }
}
