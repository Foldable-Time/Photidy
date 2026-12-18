package app.photidy.core.model

/** Why a set of photos is considered duplicates. */
enum class DuplicateReason {
    /** Same file size and pixel dimensions. */
    EXACT,

    /** Perceptual hashes are within [PerceptualHash.MAX_HAMMING_DISTANCE]. */
    SIMILAR,
}

/** One set of duplicate photos plus a recommended keeper. */
data class DuplicateGroup(
    val photos: List<PhotoItem>,
    val suggestedKeepId: String,
    val reason: DuplicateReason = DuplicateReason.EXACT,
) {
    /** Bytes that would be freed by keeping only the suggested photo. */
    val reclaimableBytes: Long
        get() = photos.asSequence()
            .filter { it.id != suggestedKeepId }
            .sumOf { it.sizeBytes }
}

/**
 * Duplicate grouping with a keeper suggestion. Photos are first matched by exact size and
 * dimensions, then by their on-device perceptual hash so resized or recompressed copies are
 * caught too. No file content leaves the device.
 */
object DuplicateFinder {

    /** Groups undecided photos; reviewed ones drop out so resolved groups disappear. */
    fun pendingGroups(items: List<PhotoWithState>): List<DuplicateGroup> =
        group(items.filterNot { it.state.isReviewed })

    /** Groups every photo regardless of state, for library-wide statistics. */
    fun allGroups(items: List<PhotoWithState>): List<DuplicateGroup> = group(items)

    private fun group(items: List<PhotoWithState>): List<DuplicateGroup> {
        val eligible = items.filter {
            !it.photo.isVideo &&
                it.photo.sizeBytes > 0 &&
                it.photo.width > 0 &&
                it.photo.height > 0
        }
        if (eligible.size < 2) return emptyList()

        val parent = IntArray(eligible.size) { it }

        // Exact copies share size and dimensions.
        val exactFirst = HashMap<SmartInsights.DuplicateKey, Int>()
        eligible.forEachIndexed { index, item ->
            val key = SmartInsights.DuplicateKey(
                item.photo.sizeBytes,
                item.photo.width,
                item.photo.height,
            )
            val first = exactFirst.putIfAbsent(key, index)
            if (first != null) union(parent, first, index)
        }

        // Near copies share at least one 7-bit band; verify with the full 64-bit distance.
        val buckets = HashMap<Long, MutableList<Int>>()
        eligible.forEachIndexed { index, item ->
            val hash = item.state.perceptualHash ?: return@forEachIndexed
            PerceptualHash.bandKeys(hash).forEach { key ->
                buckets.getOrPut(key) { mutableListOf() }.add(index)
            }
        }
        buckets.values.forEach { bucket ->
            if (bucket.size < 2) return@forEach
            for (a in 0 until bucket.size - 1) {
                val hashA = eligible[bucket[a]].state.perceptualHash ?: continue
                for (b in a + 1 until bucket.size) {
                    val hashB = eligible[bucket[b]].state.perceptualHash ?: continue
                    if (PerceptualHash.isSimilar(hashA, hashB)) {
                        union(parent, bucket[a], bucket[b])
                    }
                }
            }
        }

        return eligible.indices
            .groupBy { find(parent, it) }
            .values
            .filter { it.size >= 2 }
            .map { indices ->
                val members = indices.map { eligible[it] }
                val exact = members
                    .map {
                        SmartInsights.DuplicateKey(
                            it.photo.sizeBytes,
                            it.photo.width,
                            it.photo.height,
                        )
                    }
                    .distinct()
                    .size == 1
                DuplicateGroup(
                    photos = members.map { it.photo },
                    suggestedKeepId = keeper(members),
                    reason = if (exact) DuplicateReason.EXACT else DuplicateReason.SIMILAR,
                )
            }
            .sortedWith(
                compareByDescending<DuplicateGroup> { it.photos.size }
                    .thenBy { it.reason.ordinal },
            )
    }

    private fun find(parent: IntArray, index: Int): Int {
        var current = index
        while (parent[current] != current) {
            parent[current] = parent[parent[current]]
            current = parent[current]
        }
        return current
    }

    private fun union(parent: IntArray, a: Int, b: Int) {
        val rootA = find(parent, a)
        val rootB = find(parent, b)
        if (rootA != rootB) parent[rootB] = rootA
    }

    /**
     * Favourites win, then the newest capture. Size and dimensions are equal inside a group,
     * so the id tie-break only keeps the suggestion deterministic.
     */
    private fun keeper(members: List<PhotoWithState>): String = members
        .sortedWith(
            compareByDescending<PhotoWithState> { it.state.favorite }
                .thenByDescending { it.photo.capturedAt }
                .thenBy { it.photo.id },
        )
        .first()
        .photo
        .id
}
