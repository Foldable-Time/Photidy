package app.photidy.core.designsystem.background

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.theme.PhotidyTheme

/** Swiss/Bauhaus backdrop: off-white grid with a single red rule at the top. */
@Composable
fun SwissGridBackground(modifier: Modifier = Modifier) {
    val colors = PhotidyTheme.colors
    Canvas(modifier = modifier) {
        drawRect(color = colors.background)
        val step = 56.dp.toPx()
        val line = colors.glassBorder.copy(alpha = colors.glassBorder.alpha * 0.35f)
        var x = step
        while (x < size.width) {
            drawLine(line, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += step
        }
        var y = step
        while (y < size.height) {
            drawLine(line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += step
        }
        drawRect(
            color = colors.accent,
            topLeft = Offset.Zero,
            size = Size(size.width, 3.dp.toPx()),
        )
    }
}

/** Editorial backdrop: warm paper gradient with fine horizontal print rules. */
@Composable
fun EditorialPaperBackground(modifier: Modifier = Modifier) {
    val colors = PhotidyTheme.colors
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(colors.background, colors.backgroundSecondary),
            ),
        )
        val step = 34.dp.toPx()
        val rule = colors.glassBorder.copy(alpha = colors.glassBorder.alpha * 0.45f)
        var y = step
        while (y < size.height) {
            drawLine(rule, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += step
        }
        val margin = 22.dp.toPx()
        drawLine(
            color = colors.accent.copy(alpha = 0.18f),
            start = Offset(margin, 0f),
            end = Offset(margin, size.height),
            strokeWidth = 1f,
        )
    }
}

/** Neo-brutalist backdrop: bold geometric blocks with inked outlines. */
@Composable
fun NeoBrutalistBackground(modifier: Modifier = Modifier) {
    val colors = PhotidyTheme.colors
    Canvas(modifier = modifier) {
        drawRect(color = colors.background)
        val ink = colors.glassBorder
        val strokeWidth = 3.dp.toPx()

        // A soft top accent disc and a small halftone patch; the lower half stays clean so
        // cards and lists are not covered by a large decorative block.
        val blobRadius = size.minDimension * 0.30f
        val blobCenter = Offset(size.width * 1.04f, size.height * 0.10f)
        drawCircle(colors.accent.copy(alpha = 0.45f), radius = blobRadius, center = blobCenter)
        drawCircle(
            color = ink,
            radius = blobRadius,
            center = blobCenter,
            style = Stroke(width = strokeWidth),
        )

        val dotColor = colors.textPrimary.copy(alpha = 0.10f)
        val spacing = 18.dp.toPx()
        val radius = 2.2.dp.toPx()
        var row = 0
        while (row < 4) {
            var column = 0
            while (column < 4) {
                drawCircle(
                    color = dotColor,
                    radius = radius,
                    center = Offset(
                        x = size.width * 0.08f + column * spacing,
                        y = size.height * 0.10f + row * spacing,
                    ),
                )
                column++
            }
            row++
        }
    }
}
