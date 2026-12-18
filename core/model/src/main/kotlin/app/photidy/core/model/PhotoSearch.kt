package app.photidy.core.model

import java.time.Instant
import java.time.ZoneId

/** One search result plus why it matched, so the UI can explain the hit. */
data class SearchHit(
    val item: PhotoWithState,
    val matchedTags: List<AiTag> = emptyList(),
    val matchedMetadata: Boolean = false,
)

/**
 * Metadata and on-device label search. Nothing is decoded and nothing leaves the device; the
 * query is matched against file names, albums, date fragments and the [AiTag] labels produced
 * by the optional local model, including multilingual synonyms.
 */
object PhotoSearch {

    fun search(items: List<PhotoWithState>, query: String): List<PhotoWithState> =
        searchHits(items, query).map { it.item }

    fun searchHits(items: List<PhotoWithState>, query: String): List<SearchHit> {
        val terms = query.trim().lowercase().split(WHITESPACE).filter { it.isNotEmpty() }
        if (terms.isEmpty()) return emptyList()
        return items
            .asSequence()
            .mapNotNull { item -> evaluate(item, terms) }
            .sortedByDescending { it.item.photo.capturedAt }
            .toList()
    }

    private fun evaluate(item: PhotoWithState, terms: List<String>): SearchHit? {
        var metadataMatched = false
        val tags = LinkedHashSet<AiTag>()
        for (term in terms) {
            val metadata = matches(item.photo, term)
            val tagHits = item.state.aiTags.filter { tag -> AiTagKeywords.matches(tag, term) }
            if (!metadata && tagHits.isEmpty()) return null
            if (metadata) metadataMatched = true
            tags += tagHits
        }
        return SearchHit(
            item = item,
            matchedTags = tags.sortedBy { it.ordinal },
            matchedMetadata = metadataMatched,
        )
    }

    private fun matches(photo: PhotoItem, term: String): Boolean {
        val haystack = haystack(photo)
        if (haystack.contains(term)) return true
        // Separators are easy to forget on a phone keyboard, so IMG1003 also finds IMG_1003.
        val compactTerm = compact(term)
        return compactTerm.isNotEmpty() && compact(haystack).contains(compactTerm)
    }

    private fun haystack(photo: PhotoItem): String = buildString {
        append(photo.name.lowercase()).append(' ')
        photo.albumTitle?.let { append(it.lowercase()).append(' ') }
        append(photo.albumId.lowercase()).append(' ')
        append(dateTokens(photo.capturedAt))
    }

    /** Accepts 2026-11-17, 2026/11/17, 20261117 and 2026年11月17日 style fragments. */
    private fun dateTokens(capturedAt: Long): String {
        if (capturedAt <= 0L) return ""
        val date = Instant.ofEpochMilli(capturedAt).atZone(ZoneId.systemDefault()).toLocalDate()
        val year = date.year
        val month = date.monthValue
        val day = date.dayOfMonth
        val monthPadded = month.toString().padStart(2, '0')
        val dayPadded = day.toString().padStart(2, '0')
        return "$year-$monthPadded-$dayPadded $year/$month/$day " +
            "$year$monthPadded$dayPadded ${year}年${month}月${day}日 " +
            "${year}年${month}月 ${month}月"
    }

    private val WHITESPACE = Regex("\\s+")

    private fun compact(value: String): String = value.filter { it.isLetterOrDigit() }
}
