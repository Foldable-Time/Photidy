package app.photidy.feature.timeline

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme as Theme
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.Timeline
import app.photidy.core.platform.PhotidyHaptics
import kotlin.math.roundToInt

/**
 * Google Photos style scrubber that floats over the right edge of the timeline grid.
 *
 * The rail is a clean line with no ticks. Touching or dragging it jumps straight to the matching
 * month or day; while dragging, the slim thumb swells into a larger round knob and a small pill
 * beside it shows the section label. Everything is drawn on a single canvas and driven by pointer
 * input, so the grid never recomposes while scrubbing.
 */
@Composable
internal fun TimelineScrubber(
    sectionCount: Int,
    activeSection: Int,
    labels: List<String>,
    hapticsEnabled: Boolean,
    onSectionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (sectionCount < 2) return
    val colors = Theme.colors
    val context = LocalContext.current
    val maxIndex = sectionCount - 1
    val description = stringResource(LocR.string.timeline_scrubber_desc)

    var scrubbing by remember { mutableStateOf(false) }
    var scrubSection by remember { mutableIntStateOf(activeSection.coerceIn(0, maxIndex)) }
    val scrubFraction = remember { mutableFloatStateOf(Timeline.fractionOf(activeSection, sectionCount)) }
    var bubbleHeightPx by remember { mutableIntStateOf(0) }
    val currentActive by rememberUpdatedState(activeSection)
    val currentOnSelected by rememberUpdatedState(onSectionSelected)
    val currentHaptics by rememberUpdatedState(hapticsEnabled)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val containerHeightPx = with(density) { maxHeight.toPx() }
        val railWidth = 40.dp
        val railWidthPx = with(density) { railWidth.toPx() }
        val stripWidthPx = with(density) { 16.dp.toPx() }
        val railHeight = (maxHeight * 0.62f).coerceIn(200.dp, 420.dp)
        val railHeightPx = with(density) { railHeight.toPx() }
        val railTopPx = (containerHeightPx - railHeightPx) / 2f
        val thumbHeightPx = with(density) { 30.dp.toPx() }
        val thumbHalfPx = thumbHeightPx / 2f
        val usablePx = (railHeightPx - thumbHeightPx).coerceAtLeast(1f)
        val gapPx = with(density) { 8.dp.toPx() }
        val bubbleInsetPx = railWidthPx / 2f + stripWidthPx / 2f + gapPx

        val stripColor = colors.surface.copy(alpha = 0.82f)
        val stripBorder = colors.glassBorder
        val trackColor = colors.textTertiary.copy(alpha = 0.35f)
        val idleThumbColor = colors.textSecondary.copy(alpha = 0.6f)
        val activeThumbColor = colors.accent
        val trackWidthPx = with(density) { 2.dp.toPx() }
        val thumbWidthPx = with(density) { 4.dp.toPx() }
        val scrubRadiusPx = with(density) { 12.dp.toPx() }
        val scrubRingPx = with(density) { 2.dp.toPx() }
        val borderWidthPx = with(density) { 1.dp.toPx() }

        fun updateFromRailY(yPx: Float) {
            val fraction = ((yPx - thumbHalfPx) / usablePx).coerceIn(0f, 1f)
            scrubFraction.floatValue = fraction
            val index = Timeline.sectionAt(fraction, sectionCount)
            if (index != scrubSection) {
                scrubSection = index
                currentOnSelected(index)
                if (currentHaptics) PhotidyHaptics.tick(context)
            }
        }

        Canvas(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(railWidth)
                .height(railHeight)
                .semantics { contentDescription = description }
                .pointerInput(sectionCount, usablePx, thumbHalfPx) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        scrubbing = true
                        scrubSection = currentActive.coerceIn(0, maxIndex)
                        scrubFraction.floatValue = Timeline.fractionOf(scrubSection, sectionCount)
                        updateFromRailY(down.position.y)
                        down.consume()
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            updateFromRailY(change.position.y)
                            change.consume()
                        }
                        scrubbing = false
                    }
                },
        ) {
            val cx = size.width / 2f
            val stripLeft = cx - stripWidthPx / 2f
            val stripRadius = CornerRadius(stripWidthPx / 2f)
            drawRoundRect(
                color = stripColor,
                topLeft = Offset(stripLeft, 0f),
                size = Size(stripWidthPx, size.height),
                cornerRadius = stripRadius,
            )
            drawRoundRect(
                color = stripBorder,
                topLeft = Offset(stripLeft + borderWidthPx / 2f, borderWidthPx / 2f),
                size = Size(stripWidthPx - borderWidthPx, size.height - borderWidthPx),
                cornerRadius = stripRadius,
                style = Stroke(borderWidthPx),
            )

            val top = thumbHalfPx
            drawLine(
                color = trackColor,
                start = Offset(cx, top),
                end = Offset(cx, top + usablePx),
                strokeWidth = trackWidthPx,
                cap = StrokeCap.Round,
            )

            val fraction = if (scrubbing) {
                scrubFraction.floatValue
            } else {
                Timeline.fractionOf(activeSection, sectionCount)
            }
            val thumbCenterY = top + fraction * usablePx
            if (scrubbing) {
                // Dragging turns the slim thumb into a larger round knob beside the label pill.
                drawCircle(
                    color = colors.surface,
                    radius = scrubRadiusPx + scrubRingPx,
                    center = Offset(cx, thumbCenterY),
                )
                drawCircle(
                    color = activeThumbColor,
                    radius = scrubRadiusPx,
                    center = Offset(cx, thumbCenterY),
                )
            } else {
                drawRoundRect(
                    color = idleThumbColor,
                    topLeft = Offset(
                        x = cx - thumbWidthPx / 2f,
                        y = (thumbCenterY - thumbHeightPx / 2f).coerceIn(0f, size.height - thumbHeightPx),
                    ),
                    size = Size(thumbWidthPx, thumbHeightPx),
                    cornerRadius = CornerRadius(thumbWidthPx / 2f),
                )
            }
        }

        if (scrubbing) {
            val label = labels.getOrElse(scrubSection) { "" }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset {
                        val thumbCenterY = railTopPx + thumbHalfPx + scrubFraction.floatValue * usablePx
                        val y = (thumbCenterY - bubbleHeightPx / 2f)
                            .coerceIn(gapPx, (containerHeightPx - bubbleHeightPx - gapPx).coerceAtLeast(gapPx))
                        IntOffset(-bubbleInsetPx.roundToInt(), y.roundToInt())
                    }
                    .onSizeChanged { bubbleHeightPx = it.height }
                    .clip(CircleShape)
                    .background(colors.textPrimary, CircleShape)
                    .padding(horizontal = PhotidySpacing.md, vertical = 6.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.background,
                    maxLines = 1,
                )
            }
        }
    }
}
