package app.photidy.core.designsystem.background

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import app.photidy.core.designsystem.theme.PhotidyTheme
import kotlin.math.cos
import kotlin.math.sin

/**
 * Fluid Cloud backdrop: five large pastel orbs drift in wide loops at different speeds, so the
 * surface clearly flows instead of sitting still. Radii are tied to the screen width so each
 * orb stays a distinct moving mass on tall phones, and alpha keeps a visible floor at low
 * effect-intensity settings. Motion freezes when animations are turned off.
 */
@Composable
fun FluidCloudBackground(
    modifier: Modifier = Modifier,
    intensityOverride: Float? = null,
) {
    val colors = PhotidyTheme.colors
    val intensity = (intensityOverride ?: PhotidyTheme.effectIntensity).coerceIn(0f, 1f)
    val animated = PhotidyTheme.animationsEnabled
    val dark = colors.isDark

    val phaseA = cloudDrift(animated, 11_000, 0.0f)
    val phaseB = cloudDrift(animated, 15_000, 0.33f)
    val phaseC = cloudDrift(animated, 19_000, 0.66f)
    val phaseD = cloudDrift(animated, 13_000, 0.15f)
    val phaseE = cloudDrift(animated, 21_000, 0.45f)

    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.background,
                    colors.cloudPrimary.copy(alpha = if (dark) 0.60f else 0.85f),
                    colors.backgroundSecondary,
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height),
            ),
        )
        if (intensity <= 0.01f) return@Canvas

        val alpha = 0.62f + 0.38f * intensity
        val tau = 2f * Math.PI.toFloat()

        fun point(phase: Float, cx: Float, cy: Float, ax: Float, ay: Float): Offset {
            val angle = phase * tau
            return Offset(
                x = size.width * (cx + ax * sin(angle)),
                y = size.height * (cy + ay * cos(angle)),
            )
        }

        val orbA = point(phaseA, 0.22f, 0.20f, 0.24f, 0.15f)
        val orbB = point(phaseB, 0.78f, 0.40f, 0.24f, 0.16f)
        val orbC = point(phaseC, 0.46f, 0.80f, 0.28f, 0.12f)
        val orbD = point(phaseD, 0.16f, 0.66f, 0.18f, 0.20f)
        val orbE = point(phaseE, 0.84f, 0.84f, 0.16f, 0.14f)

        val pulseA = 0.92f + 0.16f * sin(phaseA * tau * 2f)
        val pulseB = 0.94f + 0.14f * cos(phaseB * tau * 2f)

        val blue = if (dark) Color(0xFF2E7FA3) else Color(0xFFA7DBF5)
        val violet = if (dark) Color(0xFF4B55B8) else Color(0xFFC3CDFF)
        val mint = if (dark) Color(0xFF2F8A72) else Color(0xFFA8EBD2)
        val pink = if (dark) Color(0xFF8E4F79) else Color(0xFFFFC7DD)
        val sky = if (dark) Color(0xFF2F6B93) else Color(0xFFB4E3FF)

        drawSoftOrb(orbA, size.width * 0.74f * pulseA, blue, alpha)
        drawSoftOrb(orbB, size.width * 0.66f * pulseB, violet, alpha * 0.95f)
        drawSoftOrb(orbC, size.width * 0.68f, mint, alpha * 0.92f)
        drawSoftOrb(orbD, size.width * 0.54f, pink, alpha * 0.85f)
        drawSoftOrb(orbE, size.width * 0.50f, sky, alpha * 0.82f)

        // Drifting bright band makes the flow readable even on low-contrast screens.
        val bandPhase = if (animated) sin(phaseE * tau) else 0.35f
        val bandX = size.width * (0.5f + 0.38f * bandPhase)
        drawSoftOrb(
            Offset(bandX, size.height * 0.34f),
            size.width * 0.42f,
            Color.White,
            0.20f + 0.22f * intensity,
        )

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    colors.background.copy(alpha = 0.08f),
                    Color.Transparent,
                ),
                startY = 0f,
                endY = size.height * 0.35f,
            ),
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSoftOrb(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.45f), Color.Transparent),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

@Composable
private fun cloudDrift(enabled: Boolean, durationMillis: Int, initial: Float): Float {
    if (!enabled) return initial + 0.12f
    val transition = rememberInfiniteTransition(label = "cloud-$durationMillis")
    val value: State<Float> = transition.animateFloat(
        initialValue = initial,
        targetValue = initial + 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cloud-phase-$durationMillis",
    )
    return value.value
}
