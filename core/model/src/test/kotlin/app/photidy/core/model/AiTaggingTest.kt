package app.photidy.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiTaggingTest {

    private val now = System.currentTimeMillis()

    private fun photo(id: String) = PhotoItem(
        id = id,
        name = "IMG_$id.jpg",
        albumId = "camera",
        capturedAt = now,
        width = 4000,
        height = 3000,
        sizeBytes = 1_000_000,
    )

    @Test
    fun `common labels map to friendly categories`() {
        assertEquals(listOf(AiTag.FOOD), AiTagging.tagsFor(listOf("pizza")))
        assertEquals(listOf(AiTag.PET), AiTagging.tagsFor(listOf("Maltese dog")))
        assertEquals(listOf(AiTag.PET), AiTagging.tagsFor(listOf("golden retriever")))
        assertEquals(listOf(AiTag.DOCUMENT), AiTagging.tagsFor(listOf("web site")))
        assertTrue(AiTag.NATURE in AiTagging.tagsFor(listOf("seashore")))
        assertEquals(listOf(AiTag.LANDMARK), AiTagging.tagsFor(listOf("castle")))
    }

    @Test
    fun `expanded labels cover vehicles animals and objects`() {
        assertTrue(AiTag.CAR in AiTagging.tagsFor(listOf("sports car")))
        assertTrue(AiTag.TRAIN in AiTagging.tagsFor(listOf("bullet train")))
        assertTrue(AiTag.BIRD in AiTagging.tagsFor(listOf("bald eagle")))
        assertTrue(AiTag.SEA_LIFE in AiTagging.tagsFor(listOf("goldfish")))
        assertTrue(AiTag.FRUIT in AiTagging.tagsFor(listOf("Granny Smith")))
    }

    @Test
    fun `food labels are not mistaken for pets`() {
        assertEquals(listOf(AiTag.FOOD), AiTagging.tagsFor(listOf("hotdog")))
    }

    @Test
    fun `unknown or empty labels produce no tags`() {
        assertTrue(AiTagging.tagsFor(emptyList()).isEmpty())
        assertTrue(AiTagging.tagsFor(listOf("abacus", "gasmask")).isEmpty())
    }

    @Test
    fun `multiple labels can produce multiple tags`() {
        val tags = AiTagging.tagsFor(listOf("pizza", "seashore"))

        assertEquals(listOf(AiTag.FOOD, AiTag.NATURE, AiTag.WATER), tags)
    }

    @Test
    fun `every tag has multilingual search keywords`() {
        AiTag.entries.forEach { tag ->
            assertTrue("missing keywords for $tag", AiTagKeywords.keywordsFor(tag).isNotEmpty())
        }
    }

    @Test
    fun `search keywords understand several languages`() {
        assertTrue(AiTagKeywords.matches(AiTag.PET, "猫"))
        assertTrue(AiTagKeywords.matches(AiTag.PET, "貓"))
        assertTrue(AiTagKeywords.matches(AiTag.PET, "cat"))
        assertTrue(AiTagKeywords.matches(AiTag.PET, "Katze"))
        assertTrue(AiTagKeywords.matches(AiTag.PET, "gato"))
        assertTrue(AiTagKeywords.matches(AiTag.PET, "chien"))
        assertTrue(AiTagKeywords.matches(AiTag.TRAIN, "火车"))
        assertTrue(AiTagKeywords.matches(AiTag.WATER, "海边"))
        assertFalse(AiTagKeywords.matches(AiTag.CAR, "猫"))
        assertFalse(AiTagKeywords.matches(AiTag.DOCUMENT, "dog"))
    }

    @Test
    fun `ai tag filter keeps only analyzed photos with that tag`() {
        val items = listOf(
            PhotoWithState(
                photo("food"),
                PhotoState(aiTags = listOf(AiTag.FOOD), aiAnalyzed = true),
            ),
            PhotoWithState(
                photo("pet"),
                PhotoState(aiTags = listOf(AiTag.PET), aiAnalyzed = true),
            ),
            PhotoWithState(photo("unanalyzed")),
        )

        val ids = PhotoFilter(aiTag = AiTag.FOOD).applyTo(items, now).map { it.photo.id }

        assertEquals(listOf("food"), ids)
    }
}
