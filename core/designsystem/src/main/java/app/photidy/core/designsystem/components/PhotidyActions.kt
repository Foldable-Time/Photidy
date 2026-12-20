package app.photidy.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.artwork.PhotidyIcons
import app.photidy.core.designsystem.theme.PhotidyColors
import app.photidy.core.designsystem.theme.PhotidySizes
import app.photidy.core.designsystem.theme.PhotidyTheme
import app.photidy.core.model.GestureAction
import kotlin.math.max

/**
 * Colour for each swipe action. The four main actions (delete, keep, favourite, album) each get
 * their own distinct colour so the feedback is readable at a glance in every visual style.
 */
fun photidyActionColor(action: GestureAction, colors: PhotidyColors): Color = when (action) {
    GestureAction.ADD_TO_DELETE_LIST -> colors.danger
    GestureAction.KEEP -> colors.success
    GestureAction.FAVORITE -> colors.favorite
    GestureAction.ADD_TO_ALBUM -> colors.album
    GestureAction.SKIP -> colors.textSecondary
    GestureAction.NONE -> colors.textTertiary
}

fun photidyActionIcon(action: GestureAction): ImageVector = when (action) {
    GestureAction.ADD_TO_DELETE_LIST -> Icons.Filled.Delete
    GestureAction.KEEP -> Icons.Filled.Check
    GestureAction.FAVORITE -> Icons.Filled.Favorite
    GestureAction.ADD_TO_ALBUM -> PhotidyIcons.Archive
    GestureAction.SKIP -> Icons.AutoMirrored.Filled.ArrowForward
    GestureAction.NONE -> Icons.Filled.Close
}

/**
 * Coloured border and centred action badge drawn over a photo while a swipe is dragged or its
 * exit animation plays. Shared by the organizer and the Settings gesture test so both look
 * exactly the same. Progress values are read only inside draw/layer lambdas.
 */
@Composable
fun PhotidySwipeActionOverlay(
    action: GestureAction,
    dragProgress: () -> Float,
    exitProgress: () -> Float,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = PhotidySizes.photoCorner,
) {
    val colors = PhotidyTheme.colors
    val color = photidyActionColor(action, colors)
    val density = LocalDensity.current
    val cornerPx = with(density) { cornerRadius.toPx() }
    val strokePx = with(density) { 4.dp.toPx() }
    Canvas(modifier = modifier.graphicsLayer()) {
        val exit = exitProgress()
        val drag = dragProgress()
        val level = (if (exit > 0.001f) max(drag, exit) else drag).coerceIn(0f, 1f)
        if (level <= 0.02f) return@Canvas
        val eased = 1f - (1f - level) * (1f - level)
        val inset = strokePx / 2f
        val rectSize = Size(size.width - strokePx, size.height - strokePx)
        val radius = CornerRadius((cornerPx - inset).coerceAtLeast(0f))
        // Light colour wash keeps the badge legible, then a bold border frames the photo.
        drawRoundRect(
            color = color.copy(alpha = 0.10f * eased),
            topLeft = Offset(inset, inset),
            size = rectSize,
            cornerRadius = radius,
        )
        drawRoundRect(
            color = color.copy(alpha = 0.95f * eased),
            topLeft = Offset(inset, inset),
            size = rectSize,
            cornerRadius = radius,
            style = Stroke(width = strokePx),
        )
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val exit = exitProgress()
                val drag = dragProgress()
                val level = (if (exit > 0.001f) max(drag, exit) else drag).coerceIn(0f, 1f)
                val eased = 1f - (1f - level) * (1f - level)
                alpha = eased
                val badgeScale = 0.72f + 0.28f * easeOutBack(level)
                scaleX = badgeScale
                scaleY = badgeScale
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .background(color, CircleShape)
                .border(3.dp, Color.White.copy(alpha = 0.88f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = photidyActionIcon(action),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(42.dp),
            )
        }
    }
}

private fun easeOutBack(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val v = t.coerceIn(0f, 1f) - 1f
    return 1f + c3 * v * v * v + c1 * v * v
}
