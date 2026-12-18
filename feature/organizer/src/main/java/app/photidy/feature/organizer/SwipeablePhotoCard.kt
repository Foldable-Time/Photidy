package app.photidy.feature.organizer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.artwork.PhotoImage
import app.photidy.core.designsystem.theme.PhotidySizes
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme
import app.photidy.core.localization.PhotidyFormatters
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.GestureAction
import app.photidy.core.model.GestureBindings
import app.photidy.core.model.PhotoWithState
import app.photidy.core.model.SwipeDirection
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

@Composable
fun PhotoCardStack(
    current: PhotoWithState,
    next: PhotoWithState?,
    bindings: GestureBindings,
    onOpenDetail: () -> Unit,
    onSwipe: (SwipeDirection) -> Unit,
    modifier: Modifier = Modifier,
    onDragDirectionChanged: (SwipeDirection?) -> Unit = {},
    onThresholdReached: () -> Unit = {},
    externalAction: GestureAction? = null,
    onExternalActionStarted: () -> Unit = {},
) {
    val colors = PhotidyTheme.colors
    val locale: Locale = LocalConfiguration.current.locales[0]
    BoxWithConstraints(modifier = modifier) {
        val ratio = current.photo.aspectRatio.coerceAtLeast(0.4f)
        val availableWidth = minOf(maxWidth, 640.dp)
        val widthByHeight = maxHeight * ratio
        val cardWidth = minOf(availableWidth, widthByHeight)
        val cardHeight = cardWidth / ratio
        val corner = RoundedCornerShape(PhotidySizes.photoCorner)

        Box(
            modifier = Modifier
                .size(cardWidth, cardHeight)
                .align(Alignment.Center),
        ) {
            if (next != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(6.dp)
                        .graphicsLayer {
                            scaleX = 0.95f
                            scaleY = 0.95f
                            alpha = 0.65f
                        }
                        .shadow(10.dp, corner, clip = false),
                ) {
                    PhotoCardFace(
                        item = next,
                        locale = locale,
                        onOpenDetail = {},
                        modifier = Modifier
                            .matchParentSize()
                            .clip(corner)
                            .background(colors.surface),
                    )
                }
            }

            SwipeablePhotoCard(
                item = current,
                bindings = bindings,
                locale = locale,
                onOpenDetail = onOpenDetail,
                onSwipe = onSwipe,
                onDragDirectionChanged = onDragDirectionChanged,
                onThresholdReached = onThresholdReached,
                externalAction = externalAction,
                onExternalActionStarted = onExternalActionStarted,
                modifier = Modifier
                    .matchParentSize()
                    .shadow(16.dp, corner, clip = false),
            )
        }
    }
}

/**
 * Gesture and render pipeline:
 * - drag offsets live in snapshot state and are only read inside draw/layer lambdas, so
 *   dragging does not recompose the card frame by frame;
 * - once a swipe commits, a single [exitProgress] timeline drives a distinct effect for each
 *   action (delete crumples into a paper ball and is thrown away, keep stamps and slides out,
 *   favourite floats up with hearts, album folds away in 3D);
 * - the bottom action bar can trigger the same exit via [externalAction].
 */
@Composable
private fun SwipeablePhotoCard(
    item: PhotoWithState,
    bindings: GestureBindings,
    locale: Locale,
    onOpenDetail: () -> Unit,
    onSwipe: (SwipeDirection) -> Unit,
    onDragDirectionChanged: (SwipeDirection?) -> Unit,
    onThresholdReached: () -> Unit,
    externalAction: GestureAction?,
    onExternalActionStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PhotidyTheme.colors
    val motion = PhotidyTheme.motion
    val animations = PhotidyTheme.animationsEnabled
    val intensity = PhotidyTheme.effectIntensity
    val style = PhotidyTheme.visualStyle
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val corner = RoundedCornerShape(PhotidySizes.photoCorner)

    val dragOffset = remember(item.photo.id) { mutableStateOf(Offset.Zero) }
    val animatedOffset = remember(item.photo.id) {
        Animatable(Offset.Zero, Offset.VectorConverter)
    }
    val exitProgress = remember(item.photo.id) { Animatable(0f) }
    var dragging by remember(item.photo.id) { mutableStateOf(false) }
    var dragDirection by remember(item.photo.id) { mutableStateOf<SwipeDirection?>(null) }
    var exitAction by remember(item.photo.id) { mutableStateOf(GestureAction.NONE) }
    var exitDirection by remember(item.photo.id) { mutableStateOf<SwipeDirection?>(null) }
    var exitStart by remember(item.photo.id) { mutableStateOf(Offset.Zero) }
    var thresholdFired by remember(item.photo.id) { mutableStateOf(false) }
    var animationJob by remember(item.photo.id) { mutableStateOf<Job?>(null) }
    var committed by remember(item.photo.id) { mutableStateOf(false) }
    var widthPx by remember { mutableFloatStateOf(1f) }
    var heightPx by remember { mutableFloatStateOf(1f) }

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
    val edgeGuard = with(density) { 26.dp.toPx() }
    val flingThreshold = with(density) { 1_050.dp.toPx() }
    val springSpec = spring<Offset>(
        dampingRatio = motion.springGentle.dampingRatio,
        stiffness = motion.springGentle.stiffness,
    )

    val launchExit: (SwipeDirection, GestureAction, Offset) -> Unit = { direction, act, start ->
        animationJob?.cancel()
        committed = true
        exitAction = act
        exitDirection = direction
        exitStart = start
        dragDirection = direction
        onDragDirectionChanged(direction)
        animationJob = scope.launch {
            dragging = false
            animatedOffset.snapTo(start)
            exitProgress.snapTo(0f)
            if (animations) {
                exitProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = exitDurationMillis(act),
                        easing = motion.easingStandard,
                    ),
                )
            } else {
                exitProgress.snapTo(1f)
            }
            onSwipe(direction)
            onDragDirectionChanged(null)
        }
    }

    LaunchedEffect(externalAction, item.photo.id) {
        val act = externalAction ?: return@LaunchedEffect
        onExternalActionStarted()
        if (committed || act == GestureAction.NONE || act.requiresAlbum) return@LaunchedEffect
        val direction = directionForAction(bindings, act)
        val start = kickOffsetFor(direction, widthPx, heightPx)
        dragOffset.value = start
        launchExit(direction, act, start)
    }

    Box(
        modifier = modifier
            .testTag("photo_card")
            .onSizeChanged {
                widthPx = it.width.toFloat()
                heightPx = it.height.toFloat()
            }
            .pointerInput(item.photo.id, bindings, animations) {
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
                            dragOffset.value = Offset.Zero
                            dragging = true
                            dragDirection = null
                            exitAction = GestureAction.NONE
                            thresholdFired = false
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
                            onDragDirectionChanged(newDirection)
                            thresholdFired = false
                        }
                        if (newDirection != null) {
                            val progress = directionalDistance(dragOffset.value, newDirection) /
                                thresholdFor(newDirection, widthPx, heightPx)
                            if (!thresholdFired && progress >= 1f) {
                                thresholdFired = true
                                onThresholdReached()
                            } else if (thresholdFired && progress < 0.7f) {
                                thresholdFired = false
                            }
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
                                    animatedOffset.animateTo(Offset.Zero, springSpec)
                                    dragDirection = null
                                    onDragDirectionChanged(null)
                                    onSwipe(commitDirection)
                                } else {
                                    exitAction = releaseAction
                                    exitDirection = commitDirection
                                    exitStart = startOffset
                                    committed = true
                                    exitProgress.snapTo(0f)
                                    if (animations) {
                                        exitProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(
                                                durationMillis = exitDurationMillis(releaseAction),
                                                easing = motion.easingStandard,
                                            ),
                                        )
                                    } else {
                                        exitProgress.snapTo(1f)
                                    }
                                    onSwipe(commitDirection)
                                    onDragDirectionChanged(null)
                                }
                            } else {
                                if (animations) {
                                    animatedOffset.animateTo(Offset.Zero, springSpec)
                                } else {
                                    animatedOffset.snapTo(Offset.Zero)
                                }
                                dragDirection = null
                                thresholdFired = false
                                onDragDirectionChanged(null)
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
                            thresholdFired = false
                            onDragDirectionChanged(null)
                        }
                    },
                )
            },
    ) {
        if (action != GestureAction.NONE && intensity > 0.02f) {
            val glowColor = actionColor(action, colors)
            Canvas(modifier = Modifier.matchParentSize()) {
                val progress = currentProgress()
                val exit = exitProgress.value
                val strength = max(progress, exit)
                if (strength <= 0.04f) return@Canvas
                val offset = currentOffset()
                val center = Offset(
                    x = size.width / 2f - offset.x * 0.25f,
                    y = size.height / 2f - offset.y * 0.25f,
                )
                val radius = max(size.width, size.height) * 0.76f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = 0.38f * strength * intensity),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
            }
        }

        val effectAction = if (exitAction != GestureAction.NONE) exitAction else action
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    val offset = currentOffset()
                    val progress = currentProgress()
                    val exit = if (exitAction != GestureAction.NONE) exitProgress.value else 0f
                    var tx = offset.x
                    var ty = offset.y
                    var scale = 1f
                    var scaleYExtra = 1f
                    var rotation = (offset.x / widthPx.coerceAtLeast(1f)) * 8f
                    var rotationY = 0f
                    var layerAlpha = 1f
                    var clipShape: Shape? = null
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

                    when (effectAction) {
                        GestureAction.ADD_TO_DELETE_LIST -> {
                            if (exit > 0f) {
                                val e = exit
                                val crumple = (e / 0.42f).coerceIn(0f, 1f)
                                val throwPhase = ((e - 0.42f) / 0.58f).coerceIn(0f, 1f)
                                val throwEase = throwPhase * throwPhase
                                val pull = 1f - 0.18f * crumple
                                tx = exitStart.x * pull + dirX * w * 1.3f * throwEase
                                ty = exitStart.y * pull + dirY * h * 0.25f * throwEase -
                                    h * 0.42f * sin(e * PI.toFloat()) +
                                    h * 0.18f * throwEase
                                clipShape = CrumpleShape(
                                    progress = crumple,
                                    cornerRadius = PhotidySizes.photoCorner.value,
                                    seed = item.photo.id.hashCode(),
                                )
                                rotation += (if (dirX >= 0f) 1f else -1f) *
                                    (4f * crumple + 10f * throwPhase)
                                layerAlpha = 1f - ((e - 0.70f) / 0.30f).coerceIn(0f, 1f)
                                scale = pull * (1f - 0.22f * throwPhase)
                            } else {
                                scale = 1f - 0.05f * progress
                                rotation += (if (offset.x >= 0f) 1f else -1f) * 2.5f * progress
                            }
                        }

                        GestureAction.KEEP -> {
                            if (exit > 0f) {
                                val e = exit
                                val stamp = (e / 0.40f).coerceIn(0f, 1f)
                                val slide = ((e - 0.32f) / 0.68f).coerceIn(0f, 1f)
                                val slideEase = slide * slide * slide
                                tx = exitStart.x * (1f - slideEase) + dirX * w * 1.5f * slideEase
                                ty = exitStart.y * (1f - slideEase) + dirY * h * 1.25f * slideEase
                                scale = 1f - 0.035f * sin(stamp * PI.toFloat()) + 0.02f * slideEase
                                rotation += dirX * 4f * slideEase
                                layerAlpha = 1f - 0.18f * slideEase
                            } else {
                                scale = 1f + 0.02f * progress
                            }
                        }

                        GestureAction.FAVORITE -> {
                            if (exit > 0f) {
                                val e = exit
                                val floatEase = 1f - (1f - e).pow(2.2f)
                                tx = exitStart.x * (1f - floatEase) + dirX * w * 0.95f * floatEase
                                ty = exitStart.y * (1f - floatEase) - h * 1.2f * floatEase
                                scale = 1f + 0.08f * sin(e * PI.toFloat())
                                rotation += sin(e * 4f * PI.toFloat()) * 3.2f
                                layerAlpha = 1f - ((e - 0.62f) / 0.38f).coerceIn(0f, 1f)
                            } else {
                                scale = 1f + 0.045f * progress
                                ty -= progress * 10f
                                rotation += sin(progress * 2f * PI.toFloat()) * 1.5f
                            }
                        }

                        GestureAction.ADD_TO_ALBUM -> {
                            if (exit > 0f) {
                                val e = exit
                                val foldEase = e * e * (3f - 2f * e)
                                tx = exitStart.x * (1f - foldEase) - w * 0.42f * foldEase
                                ty = exitStart.y * (1f - foldEase) + h * 0.50f * foldEase
                                scale = 1f - 0.42f * foldEase
                                rotationY = -72f * foldEase
                                rotation += 5f * foldEase
                                scaleYExtra = 1f - 0.18f * sin(foldEase * PI.toFloat())
                                layerAlpha = 1f - ((e - 0.62f) / 0.38f).coerceIn(0f, 1f)
                            } else {
                                scale = 1f - 0.04f * progress
                                rotationY = -12f * progress
                            }
                        }

                        else -> {
                            if (exit > 0f) {
                                tx = exitStart.x + dirX * w * 1.4f * exit
                                ty = exitStart.y + dirY * h * 1.3f * exit
                                layerAlpha = 1f - 0.2f * exit
                            }
                        }
                    }

                    translationX = tx
                    translationY = ty
                    scaleX = scale
                    scaleY = scale * scaleYExtra
                    rotationZ = rotation.coerceIn(-14f, 14f)
                    this.rotationY = rotationY
                    cameraDistance = 18f * density.density
                    alpha = layerAlpha
                    if (clipShape != null) {
                        shape = clipShape
                        clip = true
                    }
                },
        ) {
            PhotoCardFace(
                item = item,
                locale = locale,
                onOpenDetail = onOpenDetail,
                modifier = Modifier
                    .matchParentSize()
                    .clip(corner)
                    .background(colors.surface),
            )
            PhotoEffectOverlay(
                action = effectAction,
                dragProgress = currentProgress,
                exitProgress = { exitProgress.value },
                modifier = Modifier
                    .matchParentSize()
                    .clip(corner),
            )
            if (action != GestureAction.NONE) {
                Box(
                    modifier = Modifier
                        .align(feedbackAlignment(dragDirection))
                        .padding(PhotidySpacing.md)
                        .graphicsLayer {
                            val exit = if (exitAction != GestureAction.NONE) exitProgress.value else 0f
                            val drag = currentProgress()
                            alpha = if (exit > 0f) {
                                1f - ((exit - 0.55f) / 0.45f).coerceIn(0f, 1f)
                            } else {
                                drag
                            }
                            val grow = if (exit > 0f) 1f else drag
                            scaleX = 0.86f + 0.14f * grow
                            scaleY = 0.86f + 0.14f * grow
                        },
                ) {
                    ActionFeedback(action = effectAction.takeIf { it != GestureAction.NONE } ?: action)
                }
            }
        }

        if (action != GestureAction.NONE) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(corner)
                    .graphicsLayer {
                        val exit = if (exitAction != GestureAction.NONE) exitProgress.value else 0f
                        alpha = if (exit > 0f) {
                            0.85f * (1f - ((exit - 0.45f) / 0.55f).coerceIn(0f, 1f))
                        } else {
                            0.7f * currentProgress()
                        }
                    }
                    .border(
                        width = 3.dp,
                        color = actionColor(action, colors),
                        shape = corner,
                    ),
            )
        }
    }
}

@Composable
private fun PhotoCardFace(
    item: PhotoWithState,
    locale: Locale,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PhotidyTheme.colors
    val photo = item.photo
    val duration = photo.durationSeconds
    Box(modifier = modifier) {
        PhotoImage(
            photo = photo,
            modifier = Modifier.matchParentSize(),
            contentDescription = photo.name,
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(128.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, colors.scrim.copy(alpha = 0.62f)),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(PhotidySpacing.lg),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = PhotidyFormatters.formatDate(photo.capturedAt, locale),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.94f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(PhotidySpacing.sm)) {
                Text(
                    text = PhotidyFormatters.formatBytes(photo.sizeBytes, locale),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.7f),
                )
                if (photo.isVideo && duration != null) {
                    Text(
                        text = PhotidyFormatters.formatDuration(duration),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(PhotidySpacing.md)
                .clip(CircleShape)
                .background(colors.scrim.copy(alpha = 0.32f))
                .clickable(onClick = onOpenDetail)
                .padding(horizontal = PhotidySpacing.sm, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = stringResource(LocR.string.organizer_card_detail),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.9f),
            )
        }

        if (item.state.favorite) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(PhotidySpacing.md)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colors.scrim.copy(alpha = 0.32f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = stringResource(LocR.string.cd_favorite),
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

/**
 * Big, high-contrast direction badge with a glass body: a bright ring, a saturated icon disc
 * with an outer glow and white icon glyph. It stays readable over both light and dark photos.
 */
@Composable
private fun ActionFeedback(
    action: GestureAction,
    modifier: Modifier = Modifier,
) {
    val colors = PhotidyTheme.colors
    val color = actionColor(action, colors)
    val pillShape = RoundedCornerShape(32.dp)
    Column(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = pillShape,
                clip = false,
                ambientColor = color.copy(alpha = 0.65f),
                spotColor = color.copy(alpha = 0.65f),
            )
            .clip(pillShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        colors.scrim.copy(alpha = 0.72f),
                        colors.scrim.copy(alpha = 0.62f),
                    ),
                ),
                shape = pillShape,
            )
            .border(2.dp, color.copy(alpha = 0.88f), pillShape)
            .padding(horizontal = PhotidySpacing.lg, vertical = PhotidySpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PhotidySpacing.xs),
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = color.copy(alpha = 0.75f),
                    spotColor = color.copy(alpha = 0.75f),
                )
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.36f),
                            color.copy(alpha = 0.50f),
                            color.copy(alpha = 0.24f),
                        ),
                    ),
                    shape = CircleShape,
                )
                .border(3.dp, color, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = actionIcon(action),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(58.dp),
            )
        }
        Text(
            text = stringResource(actionLabelRes(action)),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Per-direction photo effects drawn over the card while dragging and while it exits. */
@Composable
private fun PhotoEffectOverlay(
    action: GestureAction,
    dragProgress: () -> Float,
    exitProgress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val color = actionColor(action, PhotidyTheme.colors)
    Canvas(modifier = modifier) {
        val exit = exitProgress().coerceIn(0f, 1f)
        val drag = dragProgress().coerceIn(0f, 1f)
        val isExiting = exit > 0.001f
        val progress = if (isExiting) exit else drag
        if (progress <= 0.01f || action == GestureAction.NONE) return@Canvas

        when (action) {
            GestureAction.ADD_TO_DELETE_LIST -> {
                // Scrunch shading: deterministic paper facets and crease highlights.
                val dark = if (isExiting) progress.coerceIn(0f, 1f) else progress * 0.5f
                drawRect(color = Color(0xFF120F0B).copy(alpha = 0.34f * dark))
                val creaseAlpha = if (isExiting) progress.coerceIn(0f, 1f) else progress * 0.55f
                drawPaperFacets(creaseAlpha, progress)
            }

            GestureAction.KEEP -> {
                // Big green ink stamp slams onto the photo, then the card slides out.
                val stampPhase = if (isExiting) {
                    (progress / 0.36f).coerceIn(0f, 1f)
                } else {
                    progress
                }
                val fade = if (isExiting) {
                    1f - ((progress - 0.68f) / 0.32f).coerceIn(0f, 1f)
                } else {
                    progress * 0.75f
                }
                val scale = if (isExiting) {
                    lerp(2.2f, 1f, easeOutBack(stampPhase))
                } else {
                    0.92f + 0.08f * progress
                }
                drawStamp(
                    center = Offset(size.width * 0.5f, size.height * 0.44f),
                    radius = min(size.width, size.height) * 0.27f,
                    color = color,
                    alpha = fade.coerceIn(0f, 1f),
                    scale = scale,
                )
                if (isExiting && stampPhase > 0.6f) {
                    val ring = (stampPhase - 0.6f) / 0.4f
                    drawCircle(
                        color = color.copy(alpha = 0.5f * (1f - ring)),
                        radius = min(size.width, size.height) * (0.30f + 0.25f * ring),
                        center = Offset(size.width * 0.5f, size.height * 0.44f),
                        style = Stroke(width = 6.dp.toPx() * (1f - ring * 0.7f)),
                    )
                }
                drawRect(color = color.copy(alpha = 0.14f * fade))
            }

            GestureAction.FAVORITE -> {
                // Pink-gold glow, then hearts and sparkles rising with the floating card.
                val glowStrength = if (isExiting) {
                    (progress / 0.5f).coerceIn(0f, 1f) * (1f - ((progress - 0.75f) / 0.25f).coerceIn(0f, 1f))
                } else {
                    progress
                }
                val center = Offset(size.width * 0.5f, size.height * 0.42f)
                val radius = max(size.width, size.height) * 0.78f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFD36B).copy(alpha = 0.40f * glowStrength),
                            color.copy(alpha = 0.26f * glowStrength),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
                val burst = if (isExiting) easeOutCubic(progress.coerceIn(0f, 1f)) else progress * 0.6f
                val alphaScale = if (isExiting) {
                    1f - ((progress - 0.72f) / 0.28f).coerceIn(0f, 1f)
                } else {
                    progress
                }
                repeat(11) { index ->
                    val seedX = frac(sin(index * 37.3f + 1.7f) * 9117.31f)
                    val seedY = frac(sin(index * 53.1f + 4.1f) * 4231.17f)
                    val startX = size.width * (0.32f + 0.36f * seedX)
                    val startY = size.height * (0.44f + 0.18f * seedY)
                    val spreadX = (seedX - 0.5f) * size.width * 0.85f
                    val rise = size.height * (0.35f + 0.65f * seedY)
                    val pos = Offset(
                        x = startX + spreadX * burst,
                        y = startY - rise * burst,
                    )
                    val heartSize = min(size.width, size.height) * (0.045f + 0.03f * (index % 3))
                    if (index % 3 == 0) {
                        drawSparkle(pos, heartSize * 0.8f, Color(0xFFFFF3C9), alphaScale)
                    } else {
                        drawHeart(
                            center = pos,
                            radius = heartSize * (0.7f + 0.5f * burst),
                            color = if (index % 2 == 0) Color(0xFFFF6FA5) else Color(0xFFFFC24B),
                            alpha = 0.92f * alphaScale,
                        )
                    }
                }
            }

            GestureAction.ADD_TO_ALBUM -> {
                // Fold crease and blue glow as the card folds toward the album corner.
                val fold = if (isExiting) progress.coerceIn(0f, 1f) else progress
                val shade = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(0f, size.height)
                    close()
                }
                val sheen = Path().apply {
                    moveTo(size.width, size.height)
                    lineTo(size.width, 0f)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(shade, Color.Black.copy(alpha = 0.28f * fold))
                drawPath(sheen, Color.White.copy(alpha = 0.16f * fold))
                drawLine(
                    color = color.copy(alpha = 0.65f * fold),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = 4.dp.toPx(),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = 0.32f * fold),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.2f, size.height * 0.82f),
                        radius = max(size.width, size.height) * 0.65f,
                    ),
                    radius = max(size.width, size.height) * 0.65f,
                    center = Offset(size.width * 0.2f, size.height * 0.82f),
                )
            }

            else -> Unit
        }
    }
}

private fun DrawScope.drawPaperFacets(alpha: Float, progress: Float) {
    if (alpha <= 0.01f) return
    val w = size.width
    val h = size.height
    val cols = 5
    val rows = 6
    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val seed = row * 31 + col * 17
            val jx0 = (frac(sin(seed * 1.7f) * 43758.5f) - 0.5f) * w / cols * 0.8f
            val jy0 = (frac(sin(seed * 2.9f) * 24634.6f) - 0.5f) * h / rows * 0.8f
            val x0 = col * w / cols + jx0
            val y0 = row * h / rows + jy0
            val x1 = x0 + w / cols
            val y1 = y0 + h / rows
            val cx = (x0 + x1) / 2f + (frac(sin(seed * 5.1f) * 9821.2f) - 0.5f) * w * 0.12f
            val cy = (y0 + y1) / 2f + (frac(sin(seed * 7.3f) * 7123.9f) - 0.5f) * h * 0.12f
            val pathA = Path().apply {
                moveTo(x0, y0)
                lineTo(x1, y0)
                lineTo(cx, cy)
                close()
            }
            val pathB = Path().apply {
                moveTo(x1, y0)
                lineTo(x1, y1)
                lineTo(cx, cy)
                close()
            }
            val pathC = Path().apply {
                moveTo(x1, y1)
                lineTo(x0, y1)
                lineTo(cx, cy)
                close()
            }
            val pathD = Path().apply {
                moveTo(x0, y1)
                lineTo(x0, y0)
                lineTo(cx, cy)
                close()
            }
            val light = Color.White.copy(alpha = 0.22f * alpha)
            val dark = Color.Black.copy(alpha = 0.26f * alpha)
            drawPath(pathA, light)
            drawPath(pathB, dark)
            drawPath(pathC, light)
            drawPath(pathD, dark)
            drawLine(
                color = Color.White.copy(alpha = 0.30f * alpha),
                start = Offset(x0, y0),
                end = Offset(cx, cy),
                strokeWidth = 1.5f,
            )
            drawLine(
                color = Color.Black.copy(alpha = 0.35f * alpha),
                start = Offset(cx + 1.5f, cy + 1.5f),
                end = Offset(x1, y1),
                strokeWidth = 1.5f,
            )
        }
    }
    // Radial ball shading grows as the photo scrunches up.
    val center = Offset(w / 2f, h / 2f)
    val radius = max(w, h) * (0.32f + 0.22f * progress)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.28f * alpha),
                Color.Transparent,
                Color.Black.copy(alpha = 0.32f * alpha),
            ),
            center = Offset(w * 0.42f, h * 0.38f),
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

private fun DrawScope.drawStamp(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float,
    scale: Float,
) {
    if (alpha <= 0.01f) return
    val r = radius * scale
    drawCircle(
        color = color.copy(alpha = 0.30f * alpha),
        radius = r,
        center = center,
    )
    drawCircle(
        color = color.copy(alpha = 0.95f * alpha),
        radius = r,
        center = center,
        style = Stroke(width = r * 0.10f),
    )
    drawCircle(
        color = color.copy(alpha = 0.70f * alpha),
        radius = r * 0.82f,
        center = center,
        style = Stroke(width = r * 0.035f),
    )
    val check = Path().apply {
        moveTo(center.x - r * 0.42f, center.y + r * 0.02f)
        lineTo(center.x - r * 0.10f, center.y + r * 0.34f)
        lineTo(center.x + r * 0.48f, center.y - r * 0.34f)
    }
    drawPath(
        path = check,
        color = Color.White.copy(alpha = 0.95f * alpha),
        style = Stroke(width = r * 0.16f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round),
    )
    // Ink splatter dots make the stamp feel stamped rather than drawn.
    repeat(10) { index ->
        val angle = index * 0.63f + 0.4f
        val dist = r * (1.16f + 0.3f * frac(sin(index * 9.3f) * 4421f))
        val dotR = r * (0.035f + 0.03f * (index % 3))
        drawCircle(
            color = color.copy(alpha = 0.75f * alpha),
            radius = dotR,
            center = Offset(
                center.x + cosF(angle) * dist,
                center.y + sinF(angle) * dist,
            ),
        )
    }
}

private fun DrawScope.drawHeart(center: Offset, radius: Float, color: Color, alpha: Float) {
    if (alpha <= 0.01f || radius <= 0.5f) return
    val path = Path().apply {
        moveTo(center.x, center.y + radius * 0.85f)
        cubicTo(
            center.x - radius * 1.45f,
            center.y + radius * 0.05f,
            center.x - radius * 0.95f,
            center.y - radius * 0.95f,
            center.x,
            center.y - radius * 0.32f,
        )
        cubicTo(
            center.x + radius * 0.95f,
            center.y - radius * 0.95f,
            center.x + radius * 1.45f,
            center.y + radius * 0.05f,
            center.x,
            center.y + radius * 0.85f,
        )
        close()
    }
    drawPath(path, color.copy(alpha = alpha))
    drawCircle(
        color = Color.White.copy(alpha = 0.45f * alpha),
        radius = radius * 0.22f,
        center = Offset(center.x - radius * 0.38f, center.y - radius * 0.28f),
    )
}

private fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color, alpha: Float) {
    if (alpha <= 0.01f || radius <= 0.5f) return
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + radius * 0.16f, center.y - radius * 0.16f, center.x + radius, center.y)
        quadraticTo(center.x + radius * 0.16f, center.y + radius * 0.16f, center.x, center.y + radius)
        quadraticTo(center.x - radius * 0.16f, center.y + radius * 0.16f, center.x - radius, center.y)
        quadraticTo(center.x - radius * 0.16f, center.y - radius * 0.16f, center.x, center.y - radius)
        close()
    }
    drawPath(path, color.copy(alpha = alpha))
}

/**
 * Morphs the card outline from its rounded rectangle into a jagged paper ball as the delete
 * exit plays. Jitter is deterministic per photo so the crumple looks the same every run.
 */
private class CrumpleShape(
    private val progress: Float,
    private val cornerRadius: Float,
    private val seed: Int,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val w = size.width
        val h = size.height
        if (progress <= 0.001f) {
            return Outline.Rounded(
                RoundRect(
                    rect = Rect(0f, 0f, w, h),
                    cornerRadius = CornerRadius(
                        cornerRadius * density.density,
                        cornerRadius * density.density,
                    ),
                ),
            )
        }
        val p = progress.coerceIn(0f, 1f)
        val points = 40
        val cx = w / 2f
        val cy = h / 2f
        val ballBase = min(w, h) * 0.27f
        val path = Path()
        for (i in 0 until points) {
            val theta = (i.toFloat() / points) * 2f * PI.toFloat()
            val cosT = cosF(theta)
            val sinT = sinF(theta)
            // Rounded-rectangle-like base point via superellipse.
            val exp = 2f / 7f
            val bx = cx + (w / 2f) * sign(cosT) * abs(cosT).pow(exp)
            val by = cy + (h / 2f) * sign(sinT) * abs(sinT).pow(exp)
            // Jagged paper-ball target.
            val rnd = frac(sin(i * 12.9898f + seed * 0.017f) * 43758.5453f)
            val rnd2 = frac(sin(i * 78.233f + seed * 0.031f) * 12543.123f)
            val radius = ballBase * (0.74f + 0.52f * rnd)
            val bx2 = cx + cosT * radius
            val by2 = cy + sinT * radius
            val jag = 0.75f + 0.35f * rnd2
            val x = lerp(bx, bx2, p) * jag + cx * (1f - jag)
            val y = lerp(by, by2, p) * jag + cy * (1f - jag)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

private fun directionForAction(bindings: GestureBindings, action: GestureAction): SwipeDirection {
    val preferred = when (action) {
        GestureAction.ADD_TO_DELETE_LIST -> SwipeDirection.LEFT
        GestureAction.KEEP -> SwipeDirection.RIGHT
        GestureAction.FAVORITE -> SwipeDirection.UP
        GestureAction.ADD_TO_ALBUM -> SwipeDirection.DOWN
        else -> SwipeDirection.RIGHT
    }
    if (bindings.actionFor(preferred) == action) return preferred
    return SwipeDirection.entries.firstOrNull { bindings.actionFor(it) == action } ?: preferred
}

private fun kickOffsetFor(direction: SwipeDirection, width: Float, height: Float): Offset = when (direction) {
    SwipeDirection.LEFT -> Offset(-width * 0.22f, 0f)
    SwipeDirection.RIGHT -> Offset(width * 0.22f, 0f)
    SwipeDirection.UP -> Offset(0f, -height * 0.18f)
    SwipeDirection.DOWN -> Offset(0f, height * 0.18f)
}

private fun exitDurationMillis(action: GestureAction): Int = when (action) {
    GestureAction.ADD_TO_DELETE_LIST -> 860
    GestureAction.KEEP -> 640
    GestureAction.FAVORITE -> 740
    GestureAction.ADD_TO_ALBUM -> 620
    else -> 420
}

private fun feedbackAlignment(direction: SwipeDirection?): Alignment = when (direction) {
    SwipeDirection.LEFT -> Alignment.CenterEnd
    SwipeDirection.RIGHT -> Alignment.CenterStart
    SwipeDirection.UP -> Alignment.BottomCenter
    SwipeDirection.DOWN -> Alignment.TopCenter
    null -> Alignment.Center
}

internal fun actionIcon(action: GestureAction): ImageVector = when (action) {
    GestureAction.ADD_TO_DELETE_LIST -> Icons.Filled.Delete
    GestureAction.KEEP -> Icons.Filled.Check
    GestureAction.FAVORITE -> Icons.Filled.Favorite
    GestureAction.ADD_TO_ALBUM -> Icons.AutoMirrored.Filled.List
    GestureAction.SKIP -> Icons.AutoMirrored.Filled.ArrowForward
    GestureAction.NONE -> Icons.Filled.Close
}

internal fun actionLabelRes(action: GestureAction): Int = when (action) {
    GestureAction.ADD_TO_DELETE_LIST -> LocR.string.organizer_action_delete
    GestureAction.KEEP -> LocR.string.organizer_action_keep
    GestureAction.FAVORITE -> LocR.string.organizer_action_favorite
    GestureAction.ADD_TO_ALBUM -> LocR.string.organizer_action_album
    GestureAction.SKIP -> LocR.string.organizer_action_skip
    GestureAction.NONE -> LocR.string.organizer_action_none
}

internal fun actionColor(
    action: GestureAction,
    colors: app.photidy.core.designsystem.theme.PhotidyColors,
): Color = when (action) {
    GestureAction.ADD_TO_DELETE_LIST -> Color(0xFFFF3B30)
    GestureAction.KEEP -> Color(0xFF2FBF71)
    GestureAction.FAVORITE -> Color(0xFFFF4D8D)
    GestureAction.ADD_TO_ALBUM -> Color(0xFF0A84FF)
    GestureAction.SKIP -> colors.textSecondary
    GestureAction.NONE -> colors.textTertiary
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

private fun frac(value: Float): Float = value - floor(value)

private fun lerp(start: Float, end: Float, fraction: Float): Float = start + (end - start) * fraction

private fun cosF(value: Float): Float = kotlin.math.cos(value.toDouble()).toFloat()

private fun sinF(value: Float): Float = sin(value)

private fun easeOutCubic(t: Float): Float {
    val v = 1f - t.coerceIn(0f, 1f)
    return 1f - v * v * v
}

private fun easeOutBack(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val v = t.coerceIn(0f, 1f) - 1f
    return 1f + c3 * v * v * v + c1 * v * v
}
