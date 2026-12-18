package app.photidy.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.photidy.core.model.VisualStyle

/** Which backdrop the active style paints behind screens. */
enum class PhotidyBackground {
    SWISS_GRID,
    GLASS_POOLS,
    FLUID_CLOUD,
    EDITORIAL_PAPER,
    NEO_BRUTALIST,
}

/**
 * Complete visual recipe of a style. Every style switches its own light/dark palette, type
 * family, corner radius, border weight and surface treatment, so the five styles read as
 * genuinely different designs rather than one palette with different wallpapers.
 */
@Immutable
data class PhotidyStyleTokens(
    val style: VisualStyle,
    val colors: PhotidyColors,
    val displayFont: FontFamily,
    val bodyFont: FontFamily,
    val displayWeight: FontWeight,
    val cardCorner: Dp,
    val smallCorner: Dp,
    val borderWidth: Dp,
    val surfaceElevation: Dp,
    /** True for Liquid Glass and Fluid Cloud: translucent fills and top highlights. */
    val glass: Boolean,
    /** True for Neo-Brutalist: solid offset shadow instead of a soft elevation shadow. */
    val hardShadow: Boolean,
    val background: PhotidyBackground,
)

fun photidyStyleTokens(style: VisualStyle, dark: Boolean): PhotidyStyleTokens = when (style) {
    VisualStyle.MINIMAL -> PhotidyStyleTokens(
        style = style,
        colors = if (dark) SwissDarkColors else SwissLightColors,
        displayFont = FontFamily.SansSerif,
        bodyFont = FontFamily.SansSerif,
        displayWeight = FontWeight.Bold,
        cardCorner = 2.dp,
        smallCorner = 2.dp,
        borderWidth = 1.dp,
        surfaceElevation = 0.dp,
        glass = false,
        hardShadow = false,
        background = PhotidyBackground.SWISS_GRID,
    )

    VisualStyle.LIQUID_GLASS -> PhotidyStyleTokens(
        style = style,
        colors = if (dark) LiquidGlassDarkColors else LiquidGlassLightColors,
        displayFont = FontFamily.SansSerif,
        bodyFont = FontFamily.SansSerif,
        displayWeight = FontWeight.SemiBold,
        cardCorner = 26.dp,
        smallCorner = 16.dp,
        borderWidth = 1.dp,
        surfaceElevation = 6.dp,
        glass = true,
        hardShadow = false,
        background = PhotidyBackground.GLASS_POOLS,
    )

    VisualStyle.FLUID_CLOUD -> PhotidyStyleTokens(
        style = style,
        colors = if (dark) FluidCloudDarkColors else FluidCloudLightColors,
        displayFont = FontFamily.SansSerif,
        bodyFont = FontFamily.SansSerif,
        displayWeight = FontWeight.Medium,
        cardCorner = 22.dp,
        smallCorner = 14.dp,
        borderWidth = 1.dp,
        surfaceElevation = 4.dp,
        glass = true,
        hardShadow = false,
        background = PhotidyBackground.FLUID_CLOUD,
    )

    VisualStyle.EDITORIAL -> PhotidyStyleTokens(
        style = style,
        colors = if (dark) EditorialDarkColors else EditorialLightColors,
        displayFont = FontFamily.Serif,
        bodyFont = FontFamily.SansSerif,
        displayWeight = FontWeight.Normal,
        cardCorner = 6.dp,
        smallCorner = 4.dp,
        borderWidth = 1.dp,
        surfaceElevation = 1.dp,
        glass = false,
        hardShadow = false,
        background = PhotidyBackground.EDITORIAL_PAPER,
    )

    VisualStyle.NEO_BRUTALIST -> PhotidyStyleTokens(
        style = style,
        colors = if (dark) NeoBrutalistDarkColors else NeoBrutalistLightColors,
        displayFont = FontFamily.SansSerif,
        bodyFont = FontFamily.SansSerif,
        displayWeight = FontWeight.Black,
        cardCorner = 0.dp,
        smallCorner = 0.dp,
        borderWidth = 2.5.dp,
        surfaceElevation = 0.dp,
        glass = false,
        hardShadow = true,
        background = PhotidyBackground.NEO_BRUTALIST,
    )
}

private val SwissLightColors = PhotidyColors(
    isDark = false,
    background = Color(0xFFF7F6F1),
    backgroundSecondary = Color(0xFFE9E7DF),
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0xCCFFFFFF),
    glassBorder = Color(0x2E111111),
    textPrimary = Color(0xFF111111),
    textSecondary = Color(0xFF555550),
    textTertiary = Color(0xFF8A8982),
    accent = Color(0xFFD6281C),
    accentSoft = Color(0xFFF7D9D5),
    onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFC41E15),
    dangerSoft = Color(0xFFF6D4D0),
    success = Color(0xFF1E7A4D),
    cloudPrimary = Color(0xFFE7ECF2),
    cloudSecondary = Color(0xFFF0EAE0),
    cloudTertiary = Color(0xFFE9EEEA),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)

private val SwissDarkColors = PhotidyColors(
    isDark = true,
    background = Color(0xFF0B0B0B),
    backgroundSecondary = Color(0xFF171717),
    surface = Color(0xFF151515),
    glassSurface = Color(0x14FFFFFF),
    glassBorder = Color(0x33FFFFFF),
    textPrimary = Color(0xFFF4F4EF),
    textSecondary = Color(0xFFA8A8A2),
    textTertiary = Color(0xFF6F6F69),
    accent = Color(0xFFFF4A3D),
    accentSoft = Color(0xFF3A1512),
    onAccent = Color(0xFF0B0B0B),
    danger = Color(0xFFFF6B5E),
    dangerSoft = Color(0xFF3D1A16),
    success = Color(0xFF58C48B),
    cloudPrimary = Color(0xFF1A1E24),
    cloudSecondary = Color(0xFF22221D),
    cloudTertiary = Color(0xFF1B1B1B),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)

private val LiquidGlassLightColors = PhotidyColors(
    isDark = false,
    background = Color(0xFFF2F2F7),
    backgroundSecondary = Color(0xFFE5E5EA),
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0xB8FFFFFF),
    glassBorder = Color(0x3DFFFFFF),
    textPrimary = Color(0xFF1C1C1E),
    textSecondary = Color(0xFF636366),
    textTertiary = Color(0xFF8E8E93),
    accent = Color(0xFF007AFF),
    accentSoft = Color(0xFFD6E9FF),
    onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFFF3B30),
    dangerSoft = Color(0xFFFFE0DD),
    success = Color(0xFF34C759),
    cloudPrimary = Color(0xFFDCEBFF),
    cloudSecondary = Color(0xFFE9DFFC),
    cloudTertiary = Color(0xFFDDF6EE),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)

private val LiquidGlassDarkColors = PhotidyColors(
    isDark = true,
    background = Color(0xFF000000),
    backgroundSecondary = Color(0xFF0E0E10),
    surface = Color(0xFF1C1C1E),
    glassSurface = Color(0x1FFFFFFF),
    glassBorder = Color(0x30FFFFFF),
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFFAEAEB2),
    textTertiary = Color(0xFF7C7C82),
    accent = Color(0xFF0A84FF),
    accentSoft = Color(0xFF12345E),
    onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFFF453A),
    dangerSoft = Color(0xFF3D1613),
    success = Color(0xFF30D158),
    cloudPrimary = Color(0xFF1B2C45),
    cloudSecondary = Color(0xFF2A2340),
    cloudTertiary = Color(0xFF16332C),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)

private val FluidCloudLightColors = PhotidyColors(
    isDark = false,
    background = Color(0xFFF2F7F7),
    backgroundSecondary = Color(0xFFE6F0F1),
    surface = Color(0xFFFBFDFD),
    glassSurface = Color(0xB3FFFFFF),
    glassBorder = Color(0x242E8C9A),
    textPrimary = Color(0xFF1B2729),
    textSecondary = Color(0xFF56666A),
    textTertiary = Color(0xFF8A989C),
    accent = Color(0xFF2E8C9A),
    accentSoft = Color(0xFFD3EBEF),
    onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFC25B52),
    dangerSoft = Color(0xFFF5DDDA),
    success = Color(0xFF3F8F75),
    cloudPrimary = Color(0xFFCDEBF5),
    cloudSecondary = Color(0xFFDDE6F8),
    cloudTertiary = Color(0xFFD9F0E4),
    scrim = Color(0xFF0A1618),
    shadow = Color(0xFF1E3A40),
)

private val FluidCloudDarkColors = PhotidyColors(
    isDark = true,
    background = Color(0xFF091214),
    backgroundSecondary = Color(0xFF0F1B1E),
    surface = Color(0xFF122024),
    glassSurface = Color(0x17FFFFFF),
    glassBorder = Color(0x2B8FC2D0),
    textPrimary = Color(0xFFEAF3F3),
    textSecondary = Color(0xFF9DB0B3),
    textTertiary = Color(0xFF6B7E82),
    accent = Color(0xFF6BCBD6),
    accentSoft = Color(0xFF17363D),
    onAccent = Color(0xFF06181B),
    danger = Color(0xFFE38B82),
    dangerSoft = Color(0xFF3A2523),
    success = Color(0xFF78C9A8),
    cloudPrimary = Color(0xFF143B4A),
    cloudSecondary = Color(0xFF1E2F52),
    cloudTertiary = Color(0xFF153E36),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)

private val EditorialLightColors = PhotidyColors(
    isDark = false,
    background = Color(0xFFF7F0E3),
    backgroundSecondary = Color(0xFFEEE4D2),
    surface = Color(0xFFFCF8F0),
    glassSurface = Color(0xCCFCF8F0),
    glassBorder = Color(0x33261E14),
    textPrimary = Color(0xFF241E17),
    textSecondary = Color(0xFF6A5E50),
    textTertiary = Color(0xFF9A8D7C),
    accent = Color(0xFFB04A2B),
    accentSoft = Color(0xFFF0D9CC),
    onAccent = Color(0xFFFFF8F0),
    danger = Color(0xFFA83A2E),
    dangerSoft = Color(0xFFF2D6D0),
    success = Color(0xFF4E7A56),
    cloudPrimary = Color(0xFFE7DDCF),
    cloudSecondary = Color(0xFFEAD9CE),
    cloudTertiary = Color(0xFFEFE7D8),
    scrim = Color(0xFF1A1410),
    shadow = Color(0xFF2E241A),
)

private val EditorialDarkColors = PhotidyColors(
    isDark = true,
    background = Color(0xFF17130F),
    backgroundSecondary = Color(0xFF211B15),
    surface = Color(0xFF221C16),
    glassSurface = Color(0x1AFFF4E0),
    glassBorder = Color(0x33FFF4E0),
    textPrimary = Color(0xFFF2E8D8),
    textSecondary = Color(0xFFB8A993),
    textTertiary = Color(0xFF857767),
    accent = Color(0xFFE07A52),
    accentSoft = Color(0xFF3B2418),
    onAccent = Color(0xFF1A120C),
    danger = Color(0xFFE07362),
    dangerSoft = Color(0xFF3D201B),
    success = Color(0xFF7FA983),
    cloudPrimary = Color(0xFF322A20),
    cloudSecondary = Color(0xFF352721),
    cloudTertiary = Color(0xFF2E2A20),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)

private val NeoBrutalistLightColors = PhotidyColors(
    isDark = false,
    background = Color(0xFFF4EFDF),
    backgroundSecondary = Color(0xFFE9E2CD),
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0xE6FFFFFF),
    glassBorder = Color(0xFF111111),
    textPrimary = Color(0xFF111111),
    textSecondary = Color(0xFF3D3A32),
    textTertiary = Color(0xFF6B6658),
    accent = Color(0xFFFFD23F),
    accentSoft = Color(0xFFFFEBA8),
    onAccent = Color(0xFF111111),
    danger = Color(0xFFFF4D4D),
    dangerSoft = Color(0xFFFFD1D1),
    success = Color(0xFF2BB673),
    cloudPrimary = Color(0xFFBFE3FF),
    cloudSecondary = Color(0xFFE6D4FF),
    cloudTertiary = Color(0xFFFFF0B3),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF111111),
)

private val NeoBrutalistDarkColors = PhotidyColors(
    isDark = true,
    background = Color(0xFF0F0F0F),
    backgroundSecondary = Color(0xFF191919),
    surface = Color(0xFF1E1E1E),
    glassSurface = Color(0xFF1E1E1E),
    glassBorder = Color(0xFFF4EFDF),
    textPrimary = Color(0xFFF7F1E1),
    textSecondary = Color(0xFFC9C2AE),
    textTertiary = Color(0xFF8F8878),
    accent = Color(0xFFFFE066),
    accentSoft = Color(0xFF3D361C),
    onAccent = Color(0xFF111111),
    danger = Color(0xFFFF6B6B),
    dangerSoft = Color(0xFF3D1F1F),
    success = Color(0xFF45D18A),
    cloudPrimary = Color(0xFF16354A),
    cloudSecondary = Color(0xFF2E234A),
    cloudTertiary = Color(0xFF3F3A1A),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)
