package app.photidy.core.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartInsightsTest {

    private val now = System.currentTimeMillis()

    private fun photo(
        id: String,
        name: String = "IMG_$id.jpg",
        albumTitle: String? = null,
        isVideo: Boolean = false,
    ) = PhotoItem(
        id = id,
        name = name,
        albumId = "bucket:$id",
        capturedAt = now - id.hashCode().toLong(),
        width = 4000,
        height = 3000,
        sizeBytes = 1_000_000,
        isVideo = isVideo,
        albumTitle = albumTitle,
    )

    @Test
    fun `screenshot names and buckets are detected`() {
        assertTrue(SmartInsights.isScreenshot(photo("a", name = "Screenshot_20261114.png")))
        assertTrue(SmartInsights.isScreenshot(photo("b", albumTitle = "Screenshots")))
        assertTrue(SmartInsights.isScreenshot(photo("c", name = "截屏_2026.png")))
        assertFalse(SmartInsights.isScreenshot(photo("d", name = "IMG_0042.jpg")))
    }

    @Test
    fun `videos are never treated as screenshots`() {
        assertFalse(
            SmartInsights.isScreenshot(
                photo("v", name = "Screenshot_recording.mp4", isVideo = true),
            ),
        )
    }
}
