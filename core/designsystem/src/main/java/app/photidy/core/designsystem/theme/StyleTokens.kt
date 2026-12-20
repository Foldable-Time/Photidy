package app.photidy.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.photidy.core.model.VisualStyle

/**
 * Complete visual recipe of a style. Following a restrained, Apple-like approach, every
 * style is a solid-colour system built from one neutral ramp, one accent and the two
 * semantic colours (danger / success); styles differ by accent, neutral temperature,
 * corner radius, border weight and typography rather than by decorative backgrounds.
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
)

fun photidyStyleTokens(style: VisualStyle, dark: Boolean): PhotidyStyleTokens = when (style) {
    VisualStyle.MINIMAL -> PhotidyStyleTokens(
        style = style,
        colors = if (dark) SwissDarkColors else SwissLightColors,
        displayFont = FontFamily.SansSerif,
        bodyFont = FontFamily.SansSerif,
        displayWeight = FontWeight.Bold,
        cardCorner = 20.dp,
        smallCorner = 14.dp,
        borderWidth = 1.dp,
        surfaceElevation = 0.dp,
        glass = false,
        hardShadow = false,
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
        surfaceElevation = 4.dp,
        glass = true,
        hardShadow = false,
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
        surfaceElevation = 3.dp,
        glass = true,
        hardShadow = false,
    )

    VisualStyle.EDITORIAL -> PhotidyStyleTokens(
        style = style,
        colors = if (dark) EditorialDarkColors else EditorialLightColors,
        displayFont = FontFamily.Serif,
        bodyFont = FontFamily.SansSerif,
        displayWeight = FontWeight.Normal,
        cardCorner = 8.dp,
        smallCorner = 6.dp,
        borderWidth = 1.dp,
        surfaceElevation = 1.dp,
        glass = false,
        hardShadow = false,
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
    )
}

private val SwissLightColors = PhotidyColors(
    isDark = false,
    background = Color(0xFFF3F4F6),
    backgroundSecondary = Color(0xFFE8EAEE),
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0xE6FFFFFF),
    glassBorder = Color(0x14000000),
    textPrimary = Color(0xFF111827),
    textSecondary = Color(0xFF6B7280),
    textTertiary = Color(0xFF9CA3AF),
    accent = Color(0xFFE5484D),
    accentSoft = Color(0xFFFDE8E8),
    onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFDC2626),
    dangerSoft = Color(0xFFFEE2E2),
    success = Color(0xFF16A34A),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF111827),
)

private val SwissDarkColors = PhotidyColors(
    isDark = true,
    background = Color(0xFF0B0C0E),
    backgroundSecondary = Color(0xFF15171A),
    surface = Color(0xFF16181C),
    glassSurface = Color(0x14FFFFFF),
    glassBorder = Color(0x1FFFFFFF),
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFFA1A1AA),
    textTertiary = Color(0xFF71717A),
    accent = Color(0xFFFF6369),
    accentSoft = Color(0xFF3A1517),
    onAccent = Color(0xFF0B0B0B),
    danger = Color(0xFFF87171),
    dangerSoft = Color(0xFF3D1A1A),
    success = Color(0xFF4ADE80),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)

private val LiquidGlassLightColors = PhotidyColors(
    isDark = false,
    background = Color(0xFFF2F3F7),
    backgroundSecondary = Color(0xFFE5E7EC),
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0x99FFFFFF),
    glassBorder = Color(0x1F000000),
    textPrimary = Color(0xFF1C1C1E),
    textSecondary = Color(0xFF636366),
    textTertiary = Color(0xFF8E8E93),
    accent = Color(0xFF007AFF),
    accentSoft = Color(0xFFD6E9FF),
    onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFFF3B30),
    dangerSoft = Color(0xFFFFE0DD),
    success = Color(0xFF34C759),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)

private val LiquidGlassDarkColors = PhotidyColors(
    isDark = true,
    background = Color(0xFF05060A),
    backgroundSecondary = Color(0xFF1C1C1E),
    surface = Color(0xFF1C1C1E),
    glassSurface = Color(0x40FFFFFF),
    glassBorder = Color(0x33FFFFFF),
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFFAEAEB2),
    textTertiary = Color(0xFF7C7C82),
    accent = Color(0xFF0A84FF),
    accentSoft = Color(0xFF12345E),
    onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFFF453A),
    dangerSoft = Color(0xFF3D1613),
    success = Color(0xFF30D158),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)

private val FluidCloudLightColors = PhotidyColors(
    isDark = false,
    background = Color(0xFFF0F6F6),
    backgroundSecondary = Color(0xFFE3ECEE),
    surface = Color(0xFFFFFFFF),
    glassSurface = Color(0x8CFFFFFF),
    glassBorder = Color(0x1F000000),
    textPrimary = Color(0xFF1B2729),
    textSecondary = Color(0xFF556468),
    textTertiary = Color(0xFF8B989C),
    accent = Color(0xFF2E8C9A),
    accentSoft = Color(0xFFD3EBEF),
    onAccent = Color(0xFFFFFFFF),
    danger = Color(0xFFC25B52),
    dangerSoft = Color(0xFFF5DDDA),
    success = Color(0xFF3F8F75),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)

private val FluidCloudDarkColors = PhotidyColors(
    isDark = true,
    background = Color(0xFF0A1113),
    backgroundSecondary = Color(0xFF131E21),
    surface = Color(0xFF162327),
    glassSurface = Color(0x3DFFFFFF),
    glassBorder = Color(0x2BFFFFFF),
    textPrimary = Color(0xFFEAF3F3),
    textSecondary = Color(0xFF9DB0B3),
    textTertiary = Color(0xFF6B7E82),
    accent = Color(0xFF6BCBD6),
    accentSoft = Color(0xFF17363D),
    onAccent = Color(0xFF06181B),
    danger = Color(0xFFE38B82),
    dangerSoft = Color(0xFF3A2523),
    success = Color(0xFF78C9A8),
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)

private val EditorialLightColors = PhotidyColors(
    isDark = false,
    background = Color(0xFFF7F2E9),
    backgroundSecondary = Color(0xFFEDE5D8),
    surface = Color(0xFFFFFDF8),
    glassSurface = Color(0xD9FFFDF8),
    glassBorder = Color(0x24261E14),
    textPrimary = Color(0xFF241E17),
    textSecondary = Color(0xFF6A5E50),
    textTertiary = Color(0xFF9A8D7C),
    accent = Color(0xFFA8482A),
    accentSoft = Color(0xFFF0D9CC),
    onAccent = Color(0xFFFFF8F0),
    danger = Color(0xFFA83A2E),
    dangerSoft = Color(0xFFF2D6D0),
    success = Color(0xFF4E7A56),
    scrim = Color(0xFF1A1410),
    shadow = Color(0xFF2E241A),
)

private val EditorialDarkColors = PhotidyColors(
    isDark = true,
    background = Color(0xFF17130F),
    backgroundSecondary = Color(0xFF211B15),
    surface = Color(0xFF241E18),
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
    scrim = Color(0xFF000000),
    shadow = Color(0xFF000000),
)
