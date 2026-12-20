package app.photidy.feature.settings

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.artwork.PhotoImage
import app.photidy.core.designsystem.components.PhotidySwipeActionOverlay
import app.photidy.core.designsystem.components.photidyActionIcon
import app.photidy.core.designsystem.theme.PhotidySizes
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.GestureAction
import app.photidy.core.model.GestureBindings
import app.photidy.core.model.PhotoItem
import app.photidy.core.model.PhotoScene
import app.photidy.core.model.SwipeDirection
import app.photidy.core.platform.PhotidyHaptics
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * A small, honest sandbox that mirrors the real organizer card: same photo card, same coloured
 * border and centred action badge, same thresholds and the same 260ms exit slide. Swipes never
 * commit; a committed swipe plays the slide-out and then resets the card so it can be tried again.
 */
@Composable
internal fun GestureDemoCard(
    bindings: GestureBindings,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = PhotidyTheme.colors
    val motion = PhotidyTheme.motion
    val animations = PhotidyTheme.animationsEnabled
    val context = LocalContext.current
    val density = LocalDensity.current
    val corner = RoundedCornerShape(PhotidySizes.photoCorner)
    val scope = rememberCoroutineScope()

    val dragOffset = remember { mutableStateOf(Offset.Zero) }
    val animatedOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val exitProgress = remember { Animatable(0f) }
    var dragging by remember { mutableStateOf(false) }
    var dragDirection by remember { mutableStateOf<SwipeDirection?>(null) }
    var exitAction by remember { mutableStateOf(GestureAction.NONE) }
    var exitDirection by remember { mutableStateOf<SwipeDirection?>(null) }
    var exitStart by remember { mutableStateOf(Offset.Zero) }
    var animationJob by remember { mutableStateOf<Job?>(null) }
    var committed by remember { mutableStateOf(false) }
    var widthPx by remember { mutableFloatStateOf(1f) }
    var heightPx by remember { mutableFloatStateOf(1f) }

    val demoPhoto = remember {
        PhotoItem(
            id = "gesture_demo",
            name = "IMG_0001.jpg",
            albumId = "camera",
            capturedAt = 1_760_000_000_000,
            width = 4032,
            height = 3024,
            sizeBytes = 4_200_000,
            scene = PhotoScene.MOUNTAIN_DAWN,
            artSeed = 7,
        )
    }

    val currentOffset: () -> Offset = {
        if (dragging) dragOffset.value else animatedOffset.value
    }
    val currentProgress: () -> Float = {
        val direction = dragDirection
        if (direction == null) {
            0f
        } else {
            val distance = directionalDistance(currentOffset(), direction)
            (distance / thresholdFor(direction, widthPx, heightPx)).coerceIn(0f, 1f)
        }
    }

    val action = dragDirection?.let { bindings.actionFor(it) } ?: GestureAction.NONE
    val effectAction = if (exitAction != GestureAction.NONE) exitAction else action
    val edgeGuard = with(density) { 26.dp.toPx() }
    val flingThreshold = with(density) { 1_050.dp.toPx() }
    val springSpec = spring<Offset>(
        dampingRatio = motion.springGentle.dampingRatio,
        stiffness = motion.springGentle.stiffness,
    )

    Box(
        modifier = modifier
            .height(200.dp)
            .onSizeChanged {
                widthPx = it.width.toFloat()
                heightPx = it.height.toFloat()
            }
            .pointerInput(bindings, animations, hapticsEnabled) {
                var ignoreGesture = false
                var tracker: VelocityTracker? = null

                detectDragGestures(
                    onDragStart = { start ->
                        ignoreGesture = committed ||
                            start.x < edgeGuard ||
                            start.x > size.width - edgeGuard
                        if (!ignoreGesture) {
                            animationJob?.cancel()
                            animationJob = null
                            tracker = VelocityTracker()
                            dragOffset.value = Offset.Zero
                            dragging = true
                            dragDirection = null
                            exitAction = GestureAction.NONE
                            scope.launch { exitProgress.snapTo(0f) }
                        }
                    },
                    onDrag = drag@{ change, delta ->
                        if (ignoreGesture) return@drag
                        tracker?.addPosition(change.uptimeMillis, change.position)
                        dragOffset.value += delta
                        val newDirection = directionOf(dragOffset.value)
                        if (newDirection != dragDirection) {
                            dragDirection = newDirection
                        }
                        change.consume()
                    },
                    onDragEnd = end@{
                        if (ignoreGesture) {
                            ignoreGesture = false
                            return@end
                        }
                        val velocity = tracker?.calculateVelocity() ?: Velocity.Zero
                        val releaseDirection = directionOf(dragOffset.value) ?: dragDirection
                        val releaseAction = releaseDirection
                            ?.let { bindings.actionFor(it) }
                            ?: GestureAction.NONE
                        val distance = releaseDirection
                            ?.let { directionalDistance(dragOffset.value, it) }
                            ?: 0f
                        val threshold = releaseDirection
                            ?.let { thresholdFor(it, widthPx, heightPx) }
                            ?: Float.MAX_VALUE
                        val speed = releaseDirection
                            ?.let { directionalSpeed(velocity.x, velocity.y, it) }
                            ?: 0f
                        val shouldCommit = releaseDirection != null &&
                            releaseAction != GestureAction.NONE &&
                            (distance > threshold || speed > flingThreshold)
                        val commitDirection = releaseDirection.takeIf { shouldCommit }
                        val startOffset = dragOffset.value

                        animationJob = scope.launch {
                            animatedOffset.snapTo(startOffset)
                            dragging = false

                            if (commitDirection != null) {
                                if (releaseAction.requiresAlbum) {
                                    // The real organizer opens an album picker here; the demo has none.
                                    if (animations) {
                                        animatedOffset.animateTo(Offset.Zero, springSpec)
                                    } else {
                                        animatedOffset.snapTo(Offset.Zero)
                                    }
                                    dragDirection = null
                                } else {
                                    if (hapticsEnabled) {
                                        if (releaseAction == GestureAction.ADD_TO_DELETE_LIST) {
                                            PhotidyHaptics.delete(context)
                                        } else {
                                            PhotidyHaptics.confirm(context)
                                        }
                                    }
                                    exitAction = releaseAction
                                    exitDirection = commitDirection
                                    exitStart = startOffset
                                    committed = true
                                    exitProgress.snapTo(0f)
                                    if (animations) {
                                        exitProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(
                                                durationMillis = 260,
                                                easing = motion.easingStandard,
                                            ),
                                        )
                                        delay(140)
                                    } else {
                                        exitProgress.snapTo(1f)
                                    }
                                    // Reset for another try.
                                    exitAction = GestureAction.NONE
                                    exitDirection = null
                                    dragDirection = null
                                    dragOffset.value = Offset.Zero
                                    animatedOffset.snapTo(Offset.Zero)
                                    exitProgress.snapTo(0f)
                                    committed = false
                                }
                            } else {
                                if (animations) {
                                    animatedOffset.animateTo(Offset.Zero, springSpec)
                                } else {
                                    animatedOffset.snapTo(Offset.Zero)
                                }
                                dragDirection = null
                            }
                        }
                    },
                    onDragCancel = {
                        val startOffset = dragOffset.value
                        animationJob?.cancel()
                        animationJob = scope.launch {
                            animatedOffset.snapTo(startOffset)
                            dragging = false
                            if (animations) {
                                animatedOffset.animateTo(Offset.Zero, springSpec)
                            } else {
                                animatedOffset.snapTo(Offset.Zero)
                            }
                            dragDirection = null
                        }
                    },
                )
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val offset = currentOffset()
                    val progress = currentProgress()
                    val exit = if (exitAction != GestureAction.NONE) exitProgress.value else 0f
                    val w = widthPx.coerceAtLeast(1f)
                    val h = heightPx.coerceAtLeast(1f)
                    val dirX = when (exitDirection) {
                        SwipeDirection.LEFT -> -1f
                        SwipeDirection.RIGHT -> 1f
                        else -> 0f
                    }
                    val dirY = when (exitDirection) {
                        SwipeDirection.UP -> -1f
                        SwipeDirection.DOWN -> 1f
                        else -> 0f
                    }
                    var tx = offset.x
                    var ty = offset.y
                    var rotation = (offset.x / w) * 4f
                    var scale = 1f - 0.02f * progress
                    var layerAlpha = 1f
                    if (exit > 0f) {
                        val t = exit.coerceIn(0f, 1f)
                        val slide = t * t
                        tx = exitStart.x * (1f - t) + dirX * w * 1.35f * slide
                        ty = exitStart.y * (1f - t) + dirY * h * 1.25f * slide
                        rotation += dirX * 3f * t
                        scale *= 1f - 0.03f * t
                        layerAlpha = 1f - ((t - 0.55f) / 0.45f).coerceIn(0f, 1f)
                    }
                    translationX = tx
                    translationY = ty
                    rotationZ = rotation.coerceIn(-6f, 6f)
                    scaleX = scale
                    scaleY = scale
                    alpha = layerAlpha
                }
                .clip(corner)
                .background(colors.surface),
        ) {
            PhotoImage(
                photo = demoPhoto,
                modifier = Modifier.matchParentSize(),
                contentDescription = null,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(104.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, colors.scrim.copy(alpha = 0.62f)),
                        ),
                    ),
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(PhotidySpacing.lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PhotidySpacing.xs),
            ) {
                if (action != GestureAction.NONE) {
                    Icon(
                        imageVector = photidyActionIcon(action),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = if (action == GestureAction.NONE) {
                        stringResource(LocR.string.settings_gesture_demo_hint)
                    } else {
                        stringResource(
                            LocR.string.settings_gesture_demo_result,
                            stringResource(actionLabelRes(action)),
                        )
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                )
            }
            if (effectAction != GestureAction.NONE) {
                PhotidySwipeActionOverlay(
                    action = effectAction,
                    dragProgress = currentProgress,
                    exitProgress = { exitProgress.value },
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
    }
}

private fun directionOf(offset: Offset): SwipeDirection? {
    if (offset.getDistance() < 14f) return null
    return if (abs(offset.x) >= abs(offset.y)) {
        if (offset.x > 0) SwipeDirection.RIGHT else SwipeDirection.LEFT
    } else {
        if (offset.y > 0) SwipeDirection.DOWN else SwipeDirection.UP
    }
}

private fun directionalDistance(offset: Offset, direction: SwipeDirection): Float = when (direction) {
    SwipeDirection.LEFT -> -offset.x
    SwipeDirection.RIGHT -> offset.x
    SwipeDirection.UP -> -offset.y
    SwipeDirection.DOWN -> offset.y
}

private fun directionalSpeed(vx: Float, vy: Float, direction: SwipeDirection): Float = when (direction) {
    SwipeDirection.LEFT -> -vx
    SwipeDirection.RIGHT -> vx
    SwipeDirection.UP -> -vy
    SwipeDirection.DOWN -> vy
}

private fun thresholdFor(direction: SwipeDirection, width: Float, height: Float): Float =
    if (direction == SwipeDirection.LEFT || direction == SwipeDirection.RIGHT) {
        width * 0.26f
    } else {
        height * 0.22f
    }
