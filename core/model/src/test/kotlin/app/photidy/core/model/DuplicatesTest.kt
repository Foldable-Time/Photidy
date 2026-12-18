package app.photidy.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DuplicatesTest {

    private val now = 1_700_000_000_000L

    private fun photo(
        id: String,
        capturedAt: Long = now,
        sizeBytes: Long = 2_000_000,
        width: Int = 4000,
        height: Int = 3000,
        isVideo: Boolean = false,
    ) = PhotoItem(
        id = id,
        name = "IMG_$id.jpg",
        albumId = "camera",
        capturedAt = capturedAt,
        width = width,
        height = height,
        sizeBytes = sizeBytes,
        isVideo = isVideo,
    )

    @Test
    fun `pending groups skip photos that are already reviewed`() {
        val items = listOf(
            PhotoWithState(photo("a"), PhotoState(decision = PhotoDecision.KEPT)),
            PhotoWithState(photo("b"), PhotoState(decision = PhotoDecision.DELETE_CANDIDATE)),
            PhotoWithState(photo("c")),
        )

        val groups = DuplicateFinder.pendingGroups(items)

        assertTrue(groups.isEmpty())
    }

    @Test
    fun `reviewed member drops out and singleton groups disappear`() {
        val items = listOf(
            PhotoWithState(photo("a"), PhotoState(decision = PhotoDecision.DELETE_CANDIDATE)),
            PhotoWithState(photo("b")),
            PhotoWithState(photo("c")),
            PhotoWithState(photo("d")),
        )

        val groups = DuplicateFinder.pendingGroups(items)

        assertEquals(1, groups.size)
        assertEquals(setOf("b", "c", "d"), groups.single().photos.mapTo(HashSet()) { it.id })
    }

    @Test
    fun `newest capture is suggested when nothing is favourited`() {
        val items = listOf(
            PhotoWithState(photo("old", capturedAt = now - 5_000)),
            PhotoWithState(photo("new", capturedAt = now)),
            PhotoWithState(photo("middle", capturedAt = now - 1_000)),
        )

        val group = DuplicateFinder.pendingGroups(items).single()

        assertEquals("new", group.suggestedKeepId)
    }

    @Test
    fun `favourites win over newer photos`() {
        val items = listOf(
            PhotoWithState(photo("old", capturedAt = now - 5_000), PhotoState(favorite = true)),
            PhotoWithState(photo("new", capturedAt = now)),
        )

        val group = DuplicateFinder.pendingGroups(items).single()

        assertEquals("old", group.suggestedKeepId)
    }

    @Test
    fun `reclaimable bytes exclude the suggested keeper`() {
        val items = listOf(
            PhotoWithState(photo("a", sizeBytes = 2_000_000)),
            PhotoWithState(photo("b", sizeBytes = 2_000_000)),
            PhotoWithState(photo("c", sizeBytes = 2_000_000)),
        )

        val group = DuplicateFinder.pendingGroups(items).single()

        assertEquals(4_000_000L, group.reclaimableBytes)
    }

    @Test
    fun `videos and singletons are ignored`() {
        val items = listOf(
            PhotoWithState(photo("v1", isVideo = true)),
            PhotoWithState(photo("v2", isVideo = true)),
            PhotoWithState(photo("solo", sizeBytes = 9_000_000)),
        )

        assertTrue(DuplicateFinder.allGroups(items).isEmpty())
    }

    @Test
    fun `perceptual hash finds resized near copies`() {
        val baseHash = 0x0F0F_0F0F_0F0F_0F0FL
        // Flip three bits: well within the similarity threshold, but a different file.
        val nearHash = baseHash xor 0b111L
        val items = listOf(
            PhotoWithState(
                photo("original", width = 4032, height = 3024, sizeBytes = 4_000_000),
                PhotoState(perceptualHash = baseHash),
            ),
            PhotoWithState(
                photo("resized", width = 1600, height = 1200, sizeBytes = 1_200_000),
                PhotoState(perceptualHash = nearHash),
            ),
        )

        val group = DuplicateFinder.pendingGroups(items).single()

        assertEquals(setOf("original", "resized"), group.photos.mapTo(HashSet()) { it.id })
        assertEquals(DuplicateReason.SIMILAR, group.reason)
    }

    @Test
    fun `different perceptual hashes stay separate`() {
        val items = listOf(
            PhotoWithState(
                photo("a", width = 1000, height = 1000, sizeBytes = 100),
                PhotoState(perceptualHash = 0L),
            ),
            PhotoWithState(
                photo("b", width = 1000, height = 1001, sizeBytes = 101),
                PhotoState(perceptualHash = -1L),
            ),
        )

        assertTrue(DuplicateFinder.pendingGroups(items).isEmpty())
    }

    @Test
    fun `exact copies are still labelled exact`() {
        val items = listOf(
            PhotoWithState(photo("a"), PhotoState(perceptualHash = 123L)),
            PhotoWithState(photo("b"), PhotoState(perceptualHash = 123L)),
        )

        val group = DuplicateFinder.pendingGroups(items).single()

        assertEquals(DuplicateReason.EXACT, group.reason)
    }

    @Test
    fun `dHash is stable and sensitive to brightness flips`() {
        val flat = IntArray(PerceptualHash.GRID_WIDTH * PerceptualHash.GRID_HEIGHT) { it }
        val reversed = IntArray(flat.size) { flat.size - it }

        val hashA = PerceptualHash.dHash(flat)
        val hashB = PerceptualHash.dHash(reversed)

        assertEquals(hashA, PerceptualHash.dHash(flat))
        assertEquals(0, PerceptualHash.hammingDistance(hashA, hashA))
        assertTrue(PerceptualHash.hammingDistance(hashA, hashB) > PerceptualHash.MAX_HAMMING_DISTANCE)
        assertTrue(PerceptualHash.isSimilar(hashA, hashA xor 0xFFL))
    }
}
