package app.photidy.feature.organizer

import android.annotation.TargetApi
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.artwork.PhotoImage
import app.photidy.core.designsystem.artwork.PhotidyIcons
import app.photidy.core.designsystem.theme.PhotidySizes
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme
import app.photidy.core.localization.PhotidyFormatters
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.GestureAction
import app.photidy.core.model.GestureBindings
import app.photidy.core.model.PhotoWithState
import app.photidy.core.model.SwipeDirection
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
                modifier = Modifier
                    .matchParentSize()
                    .shadow(12.dp, corner, clip = false),
            )
        }
    }
}

/**
 * Gesture and render pipeline:
 * - drag offsets live in snapshot state and are only read inside draw/layer lambdas, so
 *   dragging does not recompose the card frame by frame;
 * - once a swipe commits, a single [exitProgress] timeline drives a distinct effect for each
 *   action (delete blurs and tears away, keep stamps and slides out, favourite floats up with
 *   hearts, album folds away in 3D).
 */
@Composable
private fun SwipeablePhotoCard(
    item: PhotoWithState,
    bindings: GestureBindings,
    locale: Locale,
    onOpenDetail: () -> Unit,
    onSwipe: (SwipeDirection) -> Unit,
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
                                    animatedOffset.animateTo(Offset.Zero, springSpec)
                                    dragDirection = null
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
        if (action != GestureAction.NONE && intensity > 0.02f) {
            val glowColor = actionColor(action, colors)
            Canvas(modifier = Modifier.matchParentSize().graphicsLayer()) {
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
                    var rotationXValue = 0f
                    var rotationYValue = 0f
                    var blurPx = 0f
                    var layerAlpha = 1f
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
                                // Crumple: the card scrunches toward its centre with a quick wobble
                                // and real blur, then hands over to a crumpled paper ball that is
                                // tossed away (DeleteCrumpleOverlay, drawn outside this blur layer).
                                val e = exit
                                val crumple = (e / 0.40f).coerceIn(0f, 1f)
                                val crumpleEase = easeOutCubic(crumple)
                                val wobble = sin(e * 52f) * crumple * (1f - crumple) * 4f
                                val toss = ((e - 0.34f) / 0.66f).coerceIn(0f, 1f)
                                tx = exitStart.x * (1f - toss) + dirX * w * 0.45f * toss * toss
                                ty = exitStart.y * (1f - toss) -
                                    h * 0.05f * sin(crumple * PI.toFloat())
                                scale = (1f - 0.62f * crumpleEase) * (1f - 0.25f * toss)
                                rotation += (if (dirX >= 0f) 1f else -1f) * (3f * crumple + 5f * toss) + wobble
                                rotationXValue = 12f * crumple * (if (dirY != 0f) dirY else 1f)
                                rotationYValue = -14f * crumple * dirX
                                blurPx = with(density) { 18.dp.toPx() } *
                                    easeOutCubic((e / 0.34f).coerceIn(0f, 1f))
                                layerAlpha = 1f - ((e - 0.24f) / 0.20f).coerceIn(0f, 1f)
                            } else {
                                scale = 1f - 0.04f * progress
                                rotation += (if (offset.x >= 0f) 1f else -1f) * 2f * progress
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
                                rotationYValue = -60f * foldEase
                                rotation += 5f * foldEase
                                scaleYExtra = 1f - 0.18f * sin(foldEase * PI.toFloat())
                                layerAlpha = 1f - ((e - 0.62f) / 0.38f).coerceIn(0f, 1f)
                            } else {
                                scale = 1f - 0.04f * progress
                                rotationYValue = -10f * progress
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
                    rotationZ = rotation.coerceIn(-8f, 8f)
                    this.rotationX = rotationXValue
                    this.rotationY = rotationYValue
                    cameraDistance = 20f * density.density
                    alpha = layerAlpha
                    renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.5f) {
                        composeBlur(blurPx)
                    } else {
                        null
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

        if (effectAction == GestureAction.ADD_TO_DELETE_LIST) {
            DeleteCrumpleOverlay(
                exitProgress = { exitProgress.value },
                exitDirection = { exitDirection },
                modifier = Modifier.matchParentSize(),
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
                // While dragging, a faint warning wash hints at the delete action. The exit
                // itself is handled by DeleteTearOverlay outside the card's blur/clip layer.
                if (!isExiting) {
                    drawRect(color = color.copy(alpha = 0.10f * drag))
                }
            }

            GestureAction.KEEP -> {
                // One single ink stamp slams onto the photo, then the card slides out.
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
                    radius = min(size.width, size.height) * 0.22f,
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
                            Color.White.copy(alpha = 0.20f * glowStrength),
                            color.copy(alpha = 0.30f * glowStrength),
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
                        drawSparkle(pos, heartSize * 0.8f, Color.White, alphaScale)
                    } else {
                        drawHeart(
                            center = pos,
                            radius = heartSize * (0.7f + 0.5f * burst),
                            color = if (index % 2 == 0) color else color.copy(alpha = 0.78f),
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

/**
 * Crumple-to-paper-ball exit for delete. Drawn in its own graphics layer, outside the card's
 * blur and rounded clip, so the ball stays sharp and can be tossed past the card edges:
 * - a few paper crumbs flake off while the card scrunches;
 * - a crumpled paper ball forms at the card centre and is flung in the swipe direction with
 *   spin, a short arc and a motion trail.
 */
@Composable
private fun DeleteCrumpleOverlay(
    exitProgress: () -> Float,
    exitDirection: () -> SwipeDirection?,
    modifier: Modifier = Modifier,
) {
    val colors = PhotidyTheme.colors
    val lightPaper = colors.surface
    val midPaper = colors.backgroundSecondary
    val darkPaper = colors.textTertiary
    val edge = colors.textPrimary.copy(alpha = 0.30f)
    Canvas(modifier = modifier.graphicsLayer()) {
        val exit = exitProgress().coerceIn(0f, 1f)
        if (exit <= 0.18f) return@Canvas
        val dir = exitDirection() ?: return@Canvas
        val dirX = when (dir) {
            SwipeDirection.LEFT -> -1f
            SwipeDirection.RIGHT -> 1f
            else -> 0f
        }
        val dirY = when (dir) {
            SwipeDirection.UP -> -1f
            SwipeDirection.DOWN -> 1f
            else -> 0f
        }
        val cx = size.width / 2f
        val cy = size.height * 0.46f
        val span = size.minDimension

        // Crumbs flaking off while the photo scrunches up.
        val crumbPhase = ((exit - 0.18f) / 0.46f).coerceIn(0f, 1f)
        if (crumbPhase > 0f) {
            val fade = 1f - ((crumbPhase - 0.45f) / 0.55f).coerceIn(0f, 1f)
            if (fade > 0.01f) {
                val spread = 1f - (1f - crumbPhase).pow(2f)
                repeat(16) { index ->
                    val s1 = frac(sin(index * 13.71f + 2.3f) * 43758.55f)
                    val s2 = frac(sin(index * 27.13f + 5.9f) * 24634.63f)
                    val s3 = frac(sin(index * 41.37f + 1.1f) * 13579.24f)
                    val angle = s1 * 2f * PI.toFloat()
                    val radius = span * (0.10f + 0.55f * s2) * spread
                    val pos = Offset(
                        x = cx + cosF(angle) * radius * 1.15f,
                        y = cy + cosF(angle) * radius * 0.85f - span * 0.10f * crumbPhase * s3,
                    )
                    val piece = span * (0.022f + 0.030f * s3)
                    drawShred(
                        center = pos,
                        piece = piece,
                        rotation = angle + crumbPhase * 4.2f * (if (index % 2 == 0) 1f else -1f),
                        fill = (if (index % 3 == 0) lightPaper else midPaper)
                            .copy(alpha = 0.94f * fade),
                        shade = edge.copy(alpha = 0.36f * fade),
                    )
                }
            }
        }

        // Paper ball forms at the card centre, then gets tossed away.
        val ballIn = ((exit - 0.28f) / 0.14f).coerceIn(0f, 1f)
        if (ballIn <= 0f) return@Canvas
        val toss = ((exit - 0.36f) / 0.64f).coerceIn(0f, 1f)
        val tossEase = toss * toss
        val fade = 1f - ((toss - 0.72f) / 0.28f).coerceIn(0f, 1f)
        if (fade <= 0.01f) return@Canvas

        val radius = span * 0.165f * (0.45f + 0.55f * easeOutBack(ballIn))
        val travel = span * 2.15f
        val pos = Offset(
            x = cx + dirX * travel * tossEase,
            y = cy + dirY * travel * 0.55f * tossEase -
                span * 0.42f * sin(toss * PI.toFloat()) +
                span * 0.30f * tossEase,
        )
        val spin = toss * 9.5f * (if (dirX > 0f || dirY > 0f) 1f else -1f) + ballIn * 1.2f

        // Motion trail behind the tossed ball.
        if (toss > 0.12f) {
            val trail = ((toss - 0.12f) / 0.88f).coerceIn(0f, 1f)
            repeat(2) { lag ->
                val back = (0.10f + 0.12f * lag)
                val tp = tossEase - back
                if (tp > 0f) {
                    val trailPos = Offset(
                        x = cx + dirX * travel * tp,
                        y = cy + dirY * travel * 0.55f * tp -
                            span * 0.42f * sin((toss - back).coerceAtLeast(0f) * PI.toFloat()) +
                            span * 0.30f * tp,
                    )
                    drawCircle(
                        color = midPaper.copy(alpha = 0.22f * fade * trail * (1f - 0.3f * lag)),
                        radius = radius * (0.86f - 0.16f * lag),
                        center = trailPos,
                    )
                }
            }
        }

        drawPaperBall(
            center = pos,
            radius = radius,
            rotation = spin,
            light = lightPaper,
            mid = midPaper,
            dark = darkPaper,
            edge = edge,
            alpha = fade,
        )
    }
}

/** Draws a crumpled paper ball: faceted shards, creases and a small highlight. */
private fun DrawScope.drawPaperBall(
    center: Offset,
    radius: Float,
    rotation: Float,
    light: Color,
    mid: Color,
    dark: Color,
    edge: Color,
    alpha: Float,
) {
    if (alpha <= 0.01f || radius <= 1f) return
    val c = cosF(rotation)
    val s = sinF(rotation)
    fun rot(x: Float, y: Float) = Offset(
        center.x + (x * c - y * s) * radius,
        center.y + (x * s + y * c) * radius,
    )
    drawCircle(color = mid.copy(alpha = 0.97f * alpha), radius = radius, center = center)
    val disc = Path().apply {
        addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
    }
    clipPath(disc) {
        val facets = 11
        repeat(facets) { i ->
            val seed = frac(sin(i * 17.3f + 3.1f) * 9237.13f)
            val angle = i * (2f * PI.toFloat() / facets) + seed * 0.5f
            val spike = 0.58f + 0.52f * frac(sin(i * 31.7f + 8.2f) * 5173.9f)
            val half = 0.42f + 0.30f * frac(sin(i * 47.1f + 1.9f) * 3719.7f)
            val p0 = rot(cosF(angle - half) * spike, sinF(angle - half) * spike)
            val p1 = rot(cosF(angle) * (spike + 0.30f), sinF(angle) * (spike + 0.30f))
            val p2 = rot(cosF(angle + half) * spike, sinF(angle + half) * spike)
            val facetColor = when (i % 3) {
                0 -> light
                1 -> mid
                else -> dark.copy(alpha = 0.52f)
            }
            val facet = Path().apply {
                moveTo(center.x, center.y)
                lineTo(p0.x, p0.y)
                lineTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                close()
            }
            drawPath(facet, facetColor.copy(alpha = 0.90f * alpha))
            drawLine(edge.copy(alpha = 0.55f * alpha), center, p1, strokeWidth = 1.3f)
        }
        repeat(6) { i ->
            val seed = frac(sin(i * 29.1f + 4.4f) * 7919.3f)
            val a1 = seed * 2f * PI.toFloat()
            val a2 = a1 + 2.1f + seed
            drawLine(
                color = edge.copy(alpha = 0.40f * alpha),
                start = rot(cosF(a1) * (0.20f + 0.30f * seed), sinF(a1) * (0.20f + 0.30f * seed)),
                end = rot(cosF(a2) * 0.86f, sinF(a2) * 0.86f),
                strokeWidth = 1.4f,
            )
        }
    }
    drawCircle(
        color = Color.White.copy(alpha = 0.32f * alpha),
        radius = radius * 0.22f,
        center = Offset(center.x - radius * 0.34f, center.y - radius * 0.38f),
    )
}

/** Draws one irregular paper shard flying away from the torn photo. */
private fun DrawScope.drawShred(
    center: Offset,
    piece: Float,
    rotation: Float,
    fill: Color,
    shade: Color,
) {
    if (fill.alpha <= 0.01f) return
    val c = cosF(rotation)
    val s = sinF(rotation)
    fun point(x: Float, y: Float) = Offset(
        x = center.x + x * c - y * s,
        y = center.y + x * s + y * c,
    )
    val p0 = point(-piece, -piece * 0.70f)
    val p1 = point(piece, -piece * 0.45f)
    val p2 = point(piece * 0.75f, piece * 0.80f)
    val p3 = point(-piece * 0.80f, piece * 0.55f)
    val path = Path().apply {
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        close()
    }
    drawPath(path, fill)
    drawLine(shade, p0, p1, strokeWidth = 1.4f)
    drawLine(shade, p1, p2, strokeWidth = 1f)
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

private fun exitDurationMillis(action: GestureAction): Int = when (action) {
    GestureAction.ADD_TO_DELETE_LIST -> 860
    GestureAction.KEEP -> 640
    GestureAction.FAVORITE -> 740
    GestureAction.ADD_TO_ALBUM -> 620
    else -> 420
}

internal fun actionIcon(action: GestureAction): ImageVector = when (action) {
    GestureAction.ADD_TO_DELETE_LIST -> Icons.Filled.Delete
    GestureAction.KEEP -> Icons.Filled.Check
    GestureAction.FAVORITE -> Icons.Filled.Favorite
    GestureAction.ADD_TO_ALBUM -> PhotidyIcons.Archive
    GestureAction.SKIP -> Icons.AutoMirrored.Filled.ArrowForward
    GestureAction.NONE -> Icons.Filled.Close
}

internal fun actionColor(
    action: GestureAction,
    colors: app.photidy.core.designsystem.theme.PhotidyColors,
): Color = when (action) {
    GestureAction.ADD_TO_DELETE_LIST -> colors.danger
    GestureAction.KEEP -> colors.success
    GestureAction.FAVORITE -> colors.accent
    GestureAction.ADD_TO_ALBUM -> colors.accent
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

@TargetApi(Build.VERSION_CODES.S)
private fun composeBlur(radius: Float): androidx.compose.ui.graphics.RenderEffect =
    AndroidRenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP).asComposeRenderEffect()
