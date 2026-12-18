package app.photidy.core.designsystem.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.background.EditorialPaperBackground
import app.photidy.core.designsystem.background.FluidCloudBackground
import app.photidy.core.designsystem.background.NeoBrutalistBackground
import app.photidy.core.designsystem.background.SwissGridBackground
import app.photidy.core.designsystem.theme.PhotidyBackground
import app.photidy.core.designsystem.theme.PhotidyRadius
import app.photidy.core.designsystem.theme.PhotidySizes
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme
import app.photidy.core.model.VisualStyle

@Composable
fun PhotidyScreen(
    modifier: Modifier = Modifier,
    showCloud: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = PhotidyTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        if (showCloud) {
            when (PhotidyTheme.style.background) {
                PhotidyBackground.FLUID_CLOUD -> FluidCloudBackground(Modifier.fillMaxSize())
                PhotidyBackground.GLASS_POOLS -> GlassBackdrop(Modifier.fillMaxSize())
                PhotidyBackground.SWISS_GRID -> SwissGridBackground(Modifier.fillMaxSize())
                PhotidyBackground.EDITORIAL_PAPER -> EditorialPaperBackground(Modifier.fillMaxSize())
                PhotidyBackground.NEO_BRUTALIST -> NeoBrutalistBackground(Modifier.fillMaxSize())
            }
        }
        content()
    }
}

/**
 * Two soft light pools behind the glass surfaces. Without a backdrop the translucent
 * cards read as flat tinted boxes, which makes "Liquid Glass" indistinguishable from Minimal.
 */
@Composable
private fun GlassBackdrop(modifier: Modifier = Modifier) {
    val colors = PhotidyTheme.colors
    val intensity = PhotidyTheme.effectIntensity
    val animated = PhotidyTheme.animationsEnabled
    val driftA = glassDrift(animated, 30_000, 0f)
    val driftB = glassDrift(animated, 44_000, 0.5f)
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(colors.background, colors.backgroundSecondary),
            ),
        )
        val radius = size.width * 0.9f
        val alpha = 0.18f + 0.30f * intensity
        val waveA = kotlin.math.sin(driftA * 2f * Math.PI.toFloat())
        val waveB = kotlin.math.cos(driftB * 2f * Math.PI.toFloat())

        val warm = Offset(
            x = size.width * (0.16f + 0.06f * waveA),
            y = size.height * (0.10f + 0.05f * waveB),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.accentSoft.copy(alpha = alpha), Color.Transparent),
                center = warm,
                radius = radius,
            ),
            radius = radius,
            center = warm,
        )

        val cool = Offset(
            x = size.width * (0.88f - 0.05f * waveB),
            y = size.height * (0.82f - 0.06f * waveA),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.cloudSecondary.copy(alpha = alpha * 0.85f), Color.Transparent),
                center = cool,
                radius = radius,
            ),
            radius = radius,
            center = cool,
        )

        val sheen = Offset(
            x = size.width * (0.52f + 0.10f * waveB),
            y = size.height * (0.42f + 0.08f * waveA),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.cloudPrimary.copy(alpha = alpha * 0.55f),
                    Color.Transparent,
                ),
                center = sheen,
                radius = radius * 0.7f,
            ),
            radius = radius * 0.7f,
            center = sheen,
        )
    }
}

@Composable
private fun glassDrift(enabled: Boolean, durationMillis: Int, initial: Float): Float {
    if (!enabled) return initial + 0.12f
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "glass-$durationMillis")
    val value by transition.animateFloat(
        initialValue = initial,
        targetValue = initial + 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(
                durationMillis = durationMillis,
                easing = androidx.compose.animation.core.LinearEasing,
            ),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
        ),
        label = "glass-phase-$durationMillis",
    )
    return value
}

/**
 * The core surface primitive. Each style supplies its own fill, border weight, corner radius
 * and shadow treatment through [PhotidyTheme.style]; effect intensity scales glass tint and
 * elevation for the translucent styles.
 */
@Composable
fun PhotidySurface(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    contentPadding: PaddingValues = PaddingValues(PhotidySpacing.lg),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PhotidyTheme.colors
    val tokens = PhotidyTheme.style
    val intensity = PhotidyTheme.effectIntensity
    val animations = PhotidyTheme.animationsEnabled
    val cornerShape = shape ?: RoundedCornerShape(tokens.cardCorner)

    val fill: Brush = when {
        tokens.glass && tokens.style == VisualStyle.LIQUID_GLASS -> Brush.linearGradient(
            colors = listOf(
                colors.glass(1.35f + 0.45f * intensity),
                colors.glass(0.55f + 0.30f * intensity),
            ),
        )

        tokens.glass -> Brush.linearGradient(
            colors = listOf(
                colors.glass(1.05f + 0.30f * intensity),
                colors.accentSoft.copy(alpha = 0.14f + 0.16f * intensity),
            ),
        )

        else -> SolidColor(colors.surface)
    }

    val elevation = when {
        tokens.hardShadow -> 0.dp
        tokens.glass -> tokens.surfaceElevation * (0.6f + 0.8f * intensity)
        else -> tokens.surfaceElevation
    }
    val borderColor = colors.glassBorder

    val clickableModifier = if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        val pressed by interactionSource.collectIsPressedAsState()
        val pressScale by animateFloatAsState(
            targetValue = if (pressed && animations) {
                if (tokens.glass) 0.975f else 0.99f
            } else {
                1f
            },
            animationSpec = tween(durationMillis = if (animations) 140 else 0),
            label = "surface-press",
        )
        Modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clickable(
                interactionSource = interactionSource,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    val hardShadowModifier = if (tokens.hardShadow) {
        Modifier.drawBehind {
            val offset = 5.dp.toPx()
            val shadowColor = if (colors.isDark) {
                colors.textPrimary.copy(alpha = 0.55f)
            } else {
                colors.shadow
            }
            drawRoundRect(
                color = shadowColor,
                topLeft = Offset(offset, offset),
                size = Size(
                    width = (size.width - offset).coerceAtLeast(0f),
                    height = (size.height - offset).coerceAtLeast(0f),
                ),
                cornerRadius = CornerRadius(tokens.cardCorner.toPx()),
            )
        }
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .then(hardShadowModifier)
            .shadow(
                elevation = elevation,
                shape = cornerShape,
                clip = false,
                ambientColor = colors.shadow.copy(alpha = 0.22f),
                spotColor = colors.shadow.copy(alpha = 0.28f),
            )
            .clip(cornerShape)
            .background(fill)
            .border(tokens.borderWidth, borderColor, cornerShape)
            .drawWithContent {
                drawContent()
                if (tokens.glass) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.10f + 0.16f * intensity),
                        start = Offset(0f, 0.6f),
                        end = Offset(size.width, 0.6f),
                        strokeWidth = 1f,
                    )
                }
            }
            .then(clickableModifier)
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(PhotidySpacing.sm),
        content = content,
    )
}

@Composable
fun PhotidyTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = PhotidyTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PhotidySizes.topBarHeight)
            .padding(horizontal = PhotidySpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            PhotidyIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                onClick = onBack,
            )
        } else {
            Spacer(Modifier.width(PhotidySpacing.md))
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = PhotidySpacing.xs, end = PhotidySpacing.sm),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        actions()
        Spacer(Modifier.width(PhotidySpacing.xs))
    }
}

@Composable
fun PhotidySectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val colors = PhotidyTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PhotidySpacing.xxs),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textTertiary,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
fun PhotidyEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = PhotidyTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(PhotidySpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PhotidySpacing.md),
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(colors.accentSoft.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(PhotidySizes.iconLarge),
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp),
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(PhotidySpacing.xs))
            PhotidyPrimaryButton(text = actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun PhotidyMetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = PhotidyTheme.colors
    PhotidySurface(
        modifier = modifier,
        contentPadding = PaddingValues(
            horizontal = PhotidySpacing.lg,
            vertical = PhotidySpacing.md,
        ),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }
}

enum class PhotidyBadgeTone {
    NEUTRAL,
    ACCENT,
    DANGER,
}

@Composable
fun PhotidyBadge(
    text: String,
    modifier: Modifier = Modifier,
    tone: PhotidyBadgeTone = PhotidyBadgeTone.NEUTRAL,
) {
    val colors = PhotidyTheme.colors
    val background = when (tone) {
        PhotidyBadgeTone.NEUTRAL -> colors.backgroundSecondary
        PhotidyBadgeTone.ACCENT -> colors.accentSoft
        PhotidyBadgeTone.DANGER -> colors.dangerSoft
    }
    val contentColor = when (tone) {
        PhotidyBadgeTone.NEUTRAL -> colors.textSecondary
        PhotidyBadgeTone.ACCENT -> colors.accent
        PhotidyBadgeTone.DANGER -> colors.danger
    }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(background, CircleShape)
            .padding(horizontal = PhotidySpacing.sm, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
        )
    }
}

@Composable
fun PhotidyProgressLine(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val colors = PhotidyTheme.colors
    val animations = PhotidyTheme.animationsEnabled
    val target = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = if (animations) {
            tween(durationMillis = 520)
        } else {
            tween(durationMillis = 0)
        },
        label = "progress-line",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(3.dp)
            .clip(CircleShape)
            .background(colors.glassBorder),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(CircleShape)
                .background(colors.accent),
        )
    }
}

@Composable
fun PhotidyConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    val colors = PhotidyTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(PhotidyRadius.xl),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (destructive) colors.danger else colors.accent,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = dismissLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary,
                )
            }
        },
    )
}
