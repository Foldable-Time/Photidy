package app.photidy.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Serializable
enum class VisualStyle {
    /** Swiss/Bauhaus minimal: grid, bold type, sharp corners. */
    MINIMAL,

    /** Apple-inspired translucent glass with soft depth. The default style. */
    LIQUID_GLASS,

    /** OPPO fluid cloud: slow pastel drifting light. */
    FLUID_CLOUD,

    /** Printed magazine: warm paper, serif headlines, quiet rules. */
    EDITORIAL,

    /** Neo-brutalist: thick ink borders, hard offset shadows, loud colour. */
    NEO_BRUTALIST,

    /** Doraemon-inspired colour palette: sky blue, pocket white and a bell-bright accent. */
    DORAEMON,

    /** Detective Conan-inspired colour palette: deep navy, bow-tie red and crisp files. */
    CONAN,

    /** Chinese ink-wash painting: rice paper, muted ink and cinnabar seal red. */
    INK_WASH,

    /** Blue-and-white porcelain: cool white glaze with cobalt accents. */
    PORCELAIN,
}

@Serializable
enum class AnimationStyle {
    GENTLE,
    NATURAL,
    LIVELY,
}

@Serializable
enum class AppLanguage {
    SYSTEM,
    CHINESE,
    CHINESE_TRADITIONAL,
    ENGLISH,
    GERMAN,
    JAPANESE,
    KOREAN,
    SPANISH,
    FRENCH,
    ITALIAN,
}

@Serializable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val visualStyle: VisualStyle = VisualStyle.LIQUID_GLASS,
    /** 0f..1f. Controls cloud opacity, glass depth and glow strength. */
    val effectIntensity: Float = 0.6f,
    val animationStyle: AnimationStyle = AnimationStyle.NATURAL,
    val animationsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val gestures: GestureBindings = GestureBindings.Default,
    /** Device albums left out of tidying; empty means every album is included. */
    val excludedAlbumIds: Set<String> = emptySet(),
    /** Last filters used to start a session, newest first. */
    val recentFilters: List<PhotoFilter> = emptyList(),
    /** How the Photos timeline groups photos: by month or by day. */
    val timelineGrouping: TimelineGrouping = TimelineGrouping.MONTH,
    /** Whether the app checks GitHub Releases for a newer version once a day. */
    val autoUpdateCheck: Boolean = true,
    /** Timestamp of the last successful update check, used to throttle automatic checks. */
    val lastUpdateCheckAtMillis: Long = 0L,
    /** Version the user already chose to skip, so the same update is not prompted again. */
    val dismissedUpdateVersion: String? = null,
)
