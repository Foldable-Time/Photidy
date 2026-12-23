package app.photidy.core.model

/**
 * Metadata-only heuristics for library statistics. Nothing is decoded and no file is touched,
 * so these stay instant on large libraries.
 */
object SmartInsights {

    private val screenshotHints = listOf(
        "screenshot",
        "screen_shot",
        "screen-shot",
        "scr_",
        "截屏",
        "截图",
    )

    fun isScreenshot(photo: PhotoItem): Boolean {
        if (photo.isVideo) return false
        val haystack = listOfNotNull(photo.name, photo.albumTitle)
            .joinToString(" ")
            .lowercase()
        return screenshotHints.any { haystack.contains(it) }
    }
}
