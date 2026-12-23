package app.photidy.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.theme.PhotidyTheme
import app.photidy.core.model.VisualStyle

/** Three-stop diagonal wash used behind the glass styles. */
@Immutable
data class AmbientGradient(
    val start: Color,
    val mid: Color,
    val end: Color,
)

/** True while a root [PhotidyBackdropHost] paints the screen background. */
val LocalRootBackgroundActive = staticCompositionLocalOf { false }

/**
 * Paints the app background once at the root: a clean solid colour for the flat styles, or a
 * single soft diagonal wash for Liquid Glass / Fluid Cloud. One gradient rect per frame, no
 * blobs, no animation, no shader.
 */
@Composable
fun PhotidyBackdropHost(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = PhotidyTheme.colors
    val tokens = PhotidyTheme.style
    val style = PhotidyTheme.visualStyle
    val intensity = PhotidyTheme.effectIntensity
    val gradient = if (tokens.glass) {
        remember(style, colors.isDark, intensity, colors.background) {
            val scale = 0.55f + 0.45f * intensity
            ambientGradient(style, colors.isDark, scale, colors.background)
        }
    } else {
        null
    }
    Box(modifier = modifier.fillMaxSize()) {
        if (gradient != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val brush = Brush.linearGradient(
                            colors = listOf(gradient.start, gradient.mid, gradient.end),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        )
                        onDrawBehind { drawRect(brush) }
                    },
            )
        } else {
            Box(Modifier.fillMaxSize().background(colors.background))
        }
        CompositionLocalProvider(LocalRootBackgroundActive provides true) {
            content()
        }
    }
}

private fun ambientGradient(
    style: VisualStyle,
    dark: Boolean,
    scale: Float,
    base: Color,
): AmbientGradient? = when (style) {
    VisualStyle.LIQUID_GLASS -> if (dark) {
        AmbientGradient(
            start = lerp(base, Color(0xFF2D6BFF), 0.34f * scale),
            mid = base,
            end = lerp(base, Color(0xFFFF4D8D), 0.26f * scale),
        )
    } else {
        AmbientGradient(
            start = lerp(base, Color(0xFF8CC4FF), 0.58f * scale),
            mid = base,
            end = lerp(base, Color(0xFFFFB9D8), 0.46f * scale),
        )
    }

    VisualStyle.FLUID_CLOUD -> if (dark) {
        AmbientGradient(
            start = lerp(base, Color(0xFF2AB8C6), 0.28f * scale),
            mid = base,
            end = lerp(base, Color(0xFFA8C8FF), 0.20f * scale),
        )
    } else {
        AmbientGradient(
            start = lerp(base, Color(0xFF9FE7E0), 0.50f * scale),
            mid = base,
            end = lerp(base, Color(0xFFBFD6FF), 0.38f * scale),
        )
    }

    else -> null
}

/**
 * Lightweight glass material: translucent tint + hairline border + soft top sheen. No shader,
 * no blur — just flat draws, so it costs the same as a regular surface.
 */
@Composable
fun PhotidyGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape,
    tint: Color,
    borderColor: Color,
    borderWidth: Dp,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = PhotidyTheme.colors
    val highlight = if (colors.isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.40f)
    val rim = if (colors.isDark) Color.White.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.72f)
    Box(modifier = modifier, contentAlignment = contentAlignment) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .background(tint, shape)
                .border(borderWidth, borderColor, shape)
                .drawWithCache {
                    val sheen = Brush.verticalGradient(
                        colors = listOf(highlight, Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.55f,
                    )
                    val inset = size.height * 0.28f
                    onDrawBehind {
                        drawRect(brush = sheen, size = Size(size.width, size.height * 0.55f))
                        drawLine(
                            color = rim,
                            start = Offset(inset, 1f),
                            end = Offset((size.width - inset).coerceAtLeast(inset), 1f),
                            strokeWidth = 1.2f,
                        )
                    }
                },
        )
        Box(modifier = Modifier.padding(contentPadding), content = content)
    }
}
