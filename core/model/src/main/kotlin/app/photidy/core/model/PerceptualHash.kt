package app.photidy.core.model

/**
 * Difference hash (dHash) over a 9×8 grayscale grid. A photo is reduced to 64 bits that
 * describe relative brightness gradients, so resized or recompressed copies still land
 * close to each other. Pure math: the caller provides luma samples.
 */
object PerceptualHash {

    const val GRID_WIDTH = 9
    const val GRID_HEIGHT = 8

    /** Hamming distance at or below this counts as the same picture. */
    const val MAX_HAMMING_DISTANCE = 8

    /** Number of 7-bit bands used to find candidate pairs without an O(n²) scan. */
    private const val BAND_COUNT = 9
    private const val BAND_MASK = 0x7FL

    /**
     * Builds the 64-bit hash from [GRID_WIDTH] × [GRID_HEIGHT] luma samples in row-major order.
     * Each bit compares a pixel with its right neighbour.
     */
    fun dHash(luma: IntArray): Long {
        require(luma.size >= GRID_WIDTH * GRID_HEIGHT) {
            "dHash needs ${GRID_WIDTH * GRID_HEIGHT} luma samples"
        }
        var hash = 0L
        for (row in 0 until GRID_HEIGHT) {
            val rowStart = row * GRID_WIDTH
            for (col in 0 until GRID_WIDTH - 1) {
                val left = luma[rowStart + col]
                val right = luma[rowStart + col + 1]
                hash = (hash shl 1) or if (left > right) 1L else 0L
            }
        }
        return hash
    }

    fun hammingDistance(a: Long, b: Long): Int = java.lang.Long.bitCount(a xor b)

    fun isSimilar(a: Long, b: Long, threshold: Int = MAX_HAMMING_DISTANCE): Boolean =
        hammingDistance(a, b) <= threshold

    /**
     * 7-bit band keys for [hash]. Two hashes within [MAX_HAMMING_DISTANCE] must share at least
     * one band because eight differing bits can touch at most eight of nine bands.
     */
    fun bandKeys(hash: Long): List<Long> = List(BAND_COUNT) { band ->
        (band.toLong() shl 7) or ((hash ushr (band * 7)) and BAND_MASK)
    }
}
