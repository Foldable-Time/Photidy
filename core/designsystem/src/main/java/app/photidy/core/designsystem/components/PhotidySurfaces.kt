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
import androidx.compose.runtime.CompositionLocalProvider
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
import app.photidy.core.designsystem.theme.PhotidyRadius
import app.photidy.core.designsystem.theme.PhotidySizes
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme

/**
 * Screen container. Screens stay transparent so the shared ambient background (painted once
 * by [PhotidyBackdropHost]) shows through and can be refracted by glass surfaces; previews and
 * standalone hosts without a backdrop fall back to the solid style background.
 */
@Composable
fun PhotidyScreen(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val ambient = LocalRootBackgroundActive.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (ambient) Modifier else Modifier.background(PhotidyTheme.colors.background)),
    ) {
        content()
    }
}

/**
 * The core surface primitive. Each style supplies its own fill, border weight, corner radius
 * and shadow treatment through [PhotidyTheme.style]. Glass styles route through the flat
 * translucent [PhotidyGlassSurface]; the modern minimal style uses a soft hand-drawn shadow.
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
    val cornerShape = shape ?: RoundedCornerShape(tokens.cardCorner)

    val clickableModifier = if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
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

    // A one-rect soft shadow instead of a RenderNode elevation shadow: far cheaper on
    // mid/low-end GPUs while still giving cards a gentle modern lift.
    val softShadowModifier = if (tokens.glass || tokens.style == app.photidy.core.model.VisualStyle.MINIMAL) {
        val baseAlpha = if (tokens.glass) {
            if (colors.isDark) 0.34f else 0.06f + 0.05f * intensity
        } else {
            if (colors.isDark) 0.30f else 0.045f
        }
        Modifier.drawBehind {
            val offset = 2.dp.toPx()
            drawRoundRect(
                color = colors.shadow.copy(alpha = baseAlpha),
                topLeft = Offset(0f, offset),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(tokens.cardCorner.toPx() + 2.dp.toPx()),
            )
        }
    } else {
        Modifier
    }

    if (tokens.glass) {
        PhotidyGlassSurface(
            modifier = modifier
                .then(softShadowModifier)
                .then(clickableModifier),
            shape = cornerShape,
            tint = colors.glass(1.0f),
            borderColor = colors.glassBorder,
            borderWidth = tokens.borderWidth,
            contentPadding = contentPadding,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(PhotidySpacing.sm),
                content = content,
            )
        }
        return
    }

    Column(
        modifier = modifier
            .then(hardShadowModifier)
            .then(softShadowModifier)
            .clip(cornerShape)
            .background(SolidColor(colors.surface), cornerShape)
            .border(tokens.borderWidth, colors.glassBorder, cornerShape)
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
    // Read the animation state inside the layer so only this 3dp bar redraws while it grows.
    val animated = animateFloatAsState(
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
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = animated.value
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                }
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
