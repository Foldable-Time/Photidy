package app.photidy.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.photidy.core.model.VisualStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/** Shared Haze source for the whole window; null in previews before a backdrop exists. */
val LocalHazeState = compositionLocalOf<HazeState?> { null }

/**
 * Slow sweeping light position (between -0.85 and 0.85) used to animate reflections across
 * glass surfaces. Read inside Canvas draw lambdas so moving highlights do not recompose.
 */
val LocalGlassLight = compositionLocalOf<State<Float>> { mutableStateOf(0f) }

/**
 * Real backdrop blur and glass tint using Haze. The Haze source is the animated screen
 * backdrop, so cards and bars actually show blurred, moving colour through them instead of
 * an opaque gradient. Callers layer refraction-like edge highlights and moving reflections
 * on top for the full Liquid Glass read.
 */
@Composable
fun Modifier.photidyGlass(
    shape: RoundedCornerShape,
    style: VisualStyle,
    isDark: Boolean,
    intensity: Float,
    tint: Color = Color.Transparent,
    blurRadius: Dp? = null,
    fallbackColor: Color = Color.Transparent,
    enabled: Boolean = true,
): Modifier {
    if (!enabled) return this
    val hazeState = LocalHazeState.current ?: return this
    val liquid = style == VisualStyle.LIQUID_GLASS
    val blur = blurRadius ?: if (liquid) 22.dp else 14.dp
    val noise = if (liquid) 0.10f else 0.06f
    val hazeStyle = remember(style, isDark, intensity, tint, blur, noise, fallbackColor, liquid) {
        HazeStyle(
            backgroundColor = Color.Transparent,
            tints = listOf(
                HazeTint(
                    tint.copy(
                        alpha = (tint.alpha * (0.9f + 0.25f * intensity)).coerceIn(0f, 1f),
                    ),
                ),
            ),
            blurRadius = blur * (0.75f + 0.5f * intensity),
            noiseFactor = noise,
            fallbackTint = HazeTint(fallbackColor),
        )
    }
    return this
        .clip(shape)
        .hazeEffect(state = hazeState, style = hazeStyle)
}
