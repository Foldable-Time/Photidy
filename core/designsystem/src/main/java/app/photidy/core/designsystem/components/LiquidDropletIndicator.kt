package app.photidy.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sign

/**
 * One liquid selection blob shared by segmented controls and the bottom bar. The indicator
 * glides with a spring, stretches while travelling and leaves a trailing blob joined by a
 * neck, which reads as a droplet of liquid rather than a sliding rectangle. The top sheen and
 * rim highlight add the glass reflection.
 */
@Composable
fun LiquidDropletIndicator(
    itemCount: Int,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    liquid: Boolean = true,
    animated: Boolean = true,
    /** Center position of the droplet in item units while a finger drags across the bar. */
    dragIndex: State<Float?>? = null,
    dragActive: Boolean = false,
    highlightColor: Color = Color.White.copy(alpha = 0.6f),
    baseColor: Color = Color(0xFFDDE7DE),
    rimColor: Color = Color.White.copy(alpha = 0.55f),
    glowColor: Color = Color.Black.copy(alpha = 0.14f),
    horizontalInsetFraction: Float = 0.05f,
) {
    if (itemCount <= 0) return
    val position = remember(itemCount) { Animatable(selectedIndex.toFloat()) }
    var wasDragging by remember { mutableStateOf(false) }
    LaunchedEffect(selectedIndex, itemCount, dragActive) {
        if (dragActive) {
            wasDragging = true
            return@LaunchedEffect
        }
        if (!animated) {
            wasDragging = false
            position.snapTo(selectedIndex.toFloat())
            return@LaunchedEffect
        }
        val spec: AnimationSpec<Float> = if (liquid) {
            // Crisp, nearly critically damped slide: reads as liquid but settles quickly.
            spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
        } else {
            tween(durationMillis = 180)
        }
        if (wasDragging) {
            // Settle from where the finger released instead of snapping back to the old tab.
            val drag = dragIndex?.value
            wasDragging = false
            if (drag != null) {
                position.snapTo(drag.coerceIn(0f, (itemCount - 1).toFloat()))
            }
        }
        position.animateTo(targetValue = selectedIndex.toFloat(), animationSpec = spec)
    }

    // Isolated in its own graphics layer: animating the droplet only re-records this small
    // layer instead of invalidating the whole screen every frame.
    Canvas(modifier = modifier.graphicsLayer()) {
        val itemWidth = size.width / itemCount
        val dragPos = if (dragActive) dragIndex?.value?.coerceIn(0f, (itemCount - 1).toFloat()) else null
        val pos = dragPos ?: position.value
        val delta = if (dragPos != null) dragPos - position.value else selectedIndex - position.value
        val distance = abs(delta).coerceIn(0f, 1f)
        val direction = sign(delta)
        val height = size.height * 0.90f
        val centerY = size.height / 2f - if (dragPos != null) size.height * 0.03f else 0f
        val centerX = itemWidth * (pos + 0.50f)
        val baseHalf = itemWidth * (0.5f - horizontalInsetFraction)
        val halfWidth = baseHalf * (1f + 0.16f * distance * if (liquid) 1f else 0f)
        val corner = CornerRadius(height / 2f)

        // Soft projected shadow beneath the droplet (single solid pill, cheap to draw).
        drawRoundRect(
            color = glowColor,
            topLeft = Offset(centerX - halfWidth, centerY - height / 2f + 3.dp.toPx()),
            size = Size(halfWidth * 2f, height),
            cornerRadius = corner,
        )

        // Liquid tail: a smaller trailing blob joined by a neck while the droplet travels.
        if (liquid && distance > 0.05f) {
            val trailFactor = 0.22f + 0.36f * distance
            val trailX = centerX - direction * itemWidth * trailFactor
            val trailRadius = height * (0.26f + 0.12f * distance)
            val neckLeft = minOf(centerX, trailX)
            val neckRight = maxOf(centerX, trailX)
            drawRoundRect(
                color = baseColor,
                topLeft = Offset(neckLeft, centerY - trailRadius),
                size = Size(neckRight - neckLeft, trailRadius * 2f),
                cornerRadius = CornerRadius(trailRadius),
            )
            drawCircle(
                color = baseColor,
                radius = trailRadius,
                center = Offset(trailX, centerY),
            )
        }

        // Main droplet body, squashing slightly while it stretches.
        val bodyHeight = height * (1f - 0.08f * distance)
        drawRoundRect(
            color = baseColor,
            topLeft = Offset(centerX - halfWidth, centerY - bodyHeight / 2f),
            size = Size(halfWidth * 2f, bodyHeight),
            cornerRadius = CornerRadius(bodyHeight / 2f),
        )

        // Specular top highlight and bright rim (flat colours, no shader allocation).
        drawOval(
            color = highlightColor.copy(alpha = (highlightColor.alpha * 0.72f).coerceIn(0f, 0.55f)),
            topLeft = Offset(centerX - halfWidth * 0.62f, centerY - bodyHeight * 0.38f),
            size = Size(halfWidth * 1.24f, bodyHeight * 0.22f),
        )
        drawRoundRect(
            color = rimColor,
            topLeft = Offset(centerX - halfWidth + 1.dp.toPx(), centerY - bodyHeight / 2f + 1.dp.toPx()),
            size = Size(
                (halfWidth * 2f - 2.dp.toPx()).coerceAtLeast(0f),
                (bodyHeight - 2.dp.toPx()).coerceAtLeast(0f),
            ),
            cornerRadius = CornerRadius(bodyHeight / 2f),
            style = Stroke(width = 1.2.dp.toPx()),
        )
    }
}
