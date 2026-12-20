package app.photidy.core.model

import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimelineTest {

    private val zone: ZoneId = ZoneId.of("UTC")

    private fun millis(year: Int, month: Int, day: Int, hour: Int = 12): Long =
        ZonedDateTime.of(year, month, day, hour, 0, 0, 0, zone).toInstant().toEpochMilli()

    private fun photo(id: String, capturedAt: Long) = PhotoItem(
        id = id,
        name = "IMG_$id.jpg",
        albumId = "camera",
        capturedAt = capturedAt,
        width = 4000,
        height = 3000,
        sizeBytes = 2_000_000,
    )

    @Test
    fun `months are ordered newest first`() {
        val items = listOf(
            PhotoWithState(photo("sep", millis(2026, 9, 3))),
            PhotoWithState(photo("nov", millis(2026, 11, 2))),
            PhotoWithState(photo("oct", millis(2026, 10, 20))),
        )

        val sections = Timeline.sections(items, zoneId = zone)

        assertEquals(listOf(11, 10, 9), sections.map { it.month })
        assertTrue(sections.all { it.isDated })
        assertTrue(sections.none { it.isDay })
    }

    @Test
    fun `photos inside a month are newest first`() {
        val items = listOf(
            PhotoWithState(photo("early", millis(2026, 11, 2, 8))),
            PhotoWithState(photo("late", millis(2026, 11, 2, 20))),
        )

        val section = Timeline.sections(items, zoneId = zone).single()

        assertEquals(listOf("late", "early"), section.photos.map { it.id })
    }

    @Test
    fun `undated photos are collected in a final bucket`() {
        val items = listOf(
            PhotoWithState(photo("dated", millis(2026, 11, 2))),
            PhotoWithState(photo("b", 0L)),
            PhotoWithState(photo("a", -1L)),
        )

        val sections = Timeline.sections(items, zoneId = zone)

        assertEquals(2, sections.size)
        val unknown = sections.last()
        assertTrue(!unknown.isDated)
        assertEquals(listOf("a", "b"), unknown.photos.map { it.id })
    }

    @Test
    fun `empty input produces no sections`() {
        assertTrue(Timeline.sections(emptyList(), zoneId = zone).isEmpty())
    }

    @Test
    fun `day grouping orders days newest first and keeps month fields`() {
        val items = listOf(
            PhotoWithState(photo("sep3", millis(2026, 9, 3))),
            PhotoWithState(photo("nov2", millis(2026, 11, 2))),
            PhotoWithState(photo("nov1", millis(2026, 11, 1))),
            PhotoWithState(photo("sep5", millis(2026, 9, 5))),
        )

        val sections = Timeline.sections(items, TimelineGrouping.DAY, zone)

        assertEquals(
            listOf(
                Triple(2026, 11, 2),
                Triple(2026, 11, 1),
                Triple(2026, 9, 5),
                Triple(2026, 9, 3),
            ),
            sections.map { Triple(it.year, it.month, it.day) },
        )
        assertTrue(sections.all { it.isDay })
    }

    @Test
    fun `photos on the same day are newest first and undated stay last`() {
        val items = listOf(
            PhotoWithState(photo("morning", millis(2026, 11, 2, 8))),
            PhotoWithState(photo("evening", millis(2026, 11, 2, 20))),
            PhotoWithState(photo("unknown", 0L)),
        )

        val sections = Timeline.sections(items, TimelineGrouping.DAY, zone)

        assertEquals(2, sections.size)
        assertEquals(listOf("evening", "morning"), sections.first().photos.map { it.id })
        assertTrue(sections.first().isDay)

        val unknown = sections.last()
        assertFalse(unknown.isDated)
        assertFalse(unknown.isDay)
        assertEquals(listOf("unknown"), unknown.photos.map { it.id })
    }

    @Test
    fun `scrubber fraction maps to the nearest section`() {
        assertEquals(0, Timeline.sectionAt(0f, 5))
        assertEquals(2, Timeline.sectionAt(0.5f, 5))
        assertEquals(4, Timeline.sectionAt(1f, 5))
        assertEquals(1, Timeline.sectionAt(0.3f, 5))
        assertEquals(4, Timeline.sectionAt(1.4f, 5))
        assertEquals(0, Timeline.sectionAt(-0.2f, 5))
    }

    @Test
    fun `scrubber handles empty and single-section timelines`() {
        assertEquals(0, Timeline.sectionAt(0.7f, 0))
        assertEquals(0, Timeline.sectionAt(0.7f, 1))
        assertEquals(0f, Timeline.fractionOf(0, 0), 0f)
        assertEquals(0f, Timeline.fractionOf(0, 1), 0f)
    }

    @Test
    fun `section fraction round-trips through sectionAt`() {
        val count = 7
        for (index in 0 until count) {
            val fraction = Timeline.fractionOf(index, count)
            assertEquals(index, Timeline.sectionAt(fraction, count))
        }
    }
}
