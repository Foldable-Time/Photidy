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
import app.photidy.core.designsystem.background.EditorialPaperBackground
import app.photidy.core.designsystem.background.FluidCloudBackground
import app.photidy.core.designsystem.background.NeoBrutalistBackground
import app.photidy.core.designsystem.background.SwissGridBackground
import app.photidy.core.designsystem.theme.LocalGlassLight
import app.photidy.core.designsystem.theme.LocalHazeState
import app.photidy.core.designsystem.theme.PhotidyBackground
import app.photidy.core.designsystem.theme.PhotidyRadius
import app.photidy.core.designsystem.theme.photidyGlass
import app.photidy.core.designsystem.theme.PhotidySizes
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme
import app.photidy.core.model.VisualStyle
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Screen container. The app-level nav host provides a shared Haze state and paints the
 * animated backdrop once behind all routes, so glass surfaces can refract it everywhere
 * (including the floating bottom bar). Previews without a provider paint their own source.
 */
@Composable
fun PhotidyScreen(
    modifier: Modifier = Modifier,
    showCloud: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = PhotidyTheme.colors
    val externalHaze = LocalHazeState.current
    val localHaze = rememberHazeState()
    val activeHaze = externalHaze ?: localHaze
    CompositionLocalProvider(LocalHazeState provides activeHaze) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(if (externalHaze == null) colors.background else Color.Transparent),
        ) {
            if (showCloud && externalHaze == null) {
                PhotidyBackdrop(
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(localHaze),
                )
            }
            content()
        }
    }
}

/** Paints the animated backdrop for the active style; used as the Haze capture source. */
@Composable
fun PhotidyBackdrop(modifier: Modifier = Modifier) {
    when (PhotidyTheme.style.background) {
        PhotidyBackground.FLUID_CLOUD -> FluidCloudBackground(modifier)
        PhotidyBackground.GLASS_POOLS -> GlassBackdrop(modifier)
        PhotidyBackground.SWISS_GRID -> SwissGridBackground(modifier)
        PhotidyBackground.EDITORIAL_PAPER -> EditorialPaperBackground(modifier)
        PhotidyBackground.NEO_BRUTALIST -> NeoBrutalistBackground(modifier)
    }
}

/**
 * Saturated colour pools and bokeh behind the glass surfaces. A near-white backdrop gave
 * Haze nothing to blur, so cards read as flat tinted boxes; these drifting colour masses
 * and bright orbs make the blur and refraction visible through every glass surface.
 */
@Composable
private fun GlassBackdrop(modifier: Modifier = Modifier) {
    val colors = PhotidyTheme.colors
    val intensity = PhotidyTheme.effectIntensity
    val animated = PhotidyTheme.animationsEnabled
    val driftA = glassDrift(animated, 9_000, 0f)
    val driftB = glassDrift(animated, 13_000, 0.5f)
    val driftC = glassDrift(animated, 17_000, 0.2f)
    val driftD = glassDrift(animated, 11_000, 0.7f)
    val dark = colors.isDark
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.background,
                    colors.backgroundSecondary,
                    colors.background,
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height),
            ),
        )
        val tau = 2f * Math.PI.toFloat()
        val waveA = kotlin.math.sin(driftA * tau)
        val waveB = kotlin.math.cos(driftB * tau)
        val waveC = kotlin.math.sin(driftC * tau)
        val waveD = kotlin.math.cos(driftD * tau)

        val poolRadius = size.width * 0.68f
        val poolAlpha = if (dark) 0.34f + 0.24f * intensity else 0.34f + 0.30f * intensity
        val blue = if (dark) Color(0xFF2F6BFF) else Color(0xFF4D93FF)
        val violet = if (dark) Color(0xFF7C4DFF) else Color(0xFF9B7BFF)
        val pink = if (dark) Color(0xFFE05A9A) else Color(0xFFFF7FB6)
        val mint = if (dark) Color(0xFF19B890) else Color(0xFF4FD9BD)
        val poolColors = listOf(blue, violet, pink, mint)
        val poolCenters = listOf(
            Offset(size.width * (0.18f + 0.34f * waveA), size.height * (0.14f + 0.22f * waveB)),
            Offset(size.width * (0.84f - 0.30f * waveB), size.height * (0.28f + 0.22f * waveC)),
            Offset(size.width * (0.28f + 0.30f * waveC), size.height * (0.58f + 0.24f * waveA)),
            Offset(size.width * (0.76f - 0.28f * waveA), size.height * (0.80f - 0.22f * waveB)),
        )
        poolCenters.forEachIndexed { index, center ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        poolColors[index].copy(alpha = poolAlpha),
                        poolColors[index].copy(alpha = poolAlpha * 0.35f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = poolRadius,
                ),
                radius = poolRadius,
                center = center,
            )
        }

        // Small bright orbs travel across the pools; blurred through a card they become the
        // moving highlights that sell the glass as translucent rather than merely tinted.
        val orbColor = Color.White.copy(alpha = if (dark) 0.20f + 0.12f * intensity else 0.42f + 0.24f * intensity)
        val orbRadius = size.width * 0.055f
        val orbs = listOf(
            Offset(size.width * (0.12f + 0.72f * driftA), size.height * (0.18f + 0.34f * driftC)),
            Offset(size.width * (0.88f - 0.68f * driftB), size.height * (0.30f + 0.26f * driftD)),
            Offset(size.width * (0.20f + 0.60f * driftC), size.height * (0.52f + 0.30f * driftB)),
            Offset(size.width * (0.80f - 0.62f * driftD), size.height * (0.66f + 0.20f * driftA)),
            Offset(size.width * (0.45f + 0.38f * waveD), size.height * (0.86f + 0.08f * waveC)),
        )
        orbs.forEach { center ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orbColor, Color.Transparent),
                    center = center,
                    radius = orbRadius,
                ),
                radius = orbRadius,
                center = center,
            )
        }

        // A bright travelling caustic band, like light refracting through moving glass.
        val bandX = size.width * (driftC * 1.8f - 0.4f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.20f + 0.16f * intensity),
                    Color.Transparent,
                ),
                center = Offset(bandX, size.height * 0.32f),
                radius = size.width * 0.42f,
            ),
            radius = size.width * 0.42f,
            center = Offset(bandX, size.height * 0.32f),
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
    val hazeState = LocalHazeState.current
    val useHazeGlass = tokens.glass && hazeState != null
    val glassShape = (cornerShape as? RoundedCornerShape)
        ?: RoundedCornerShape(tokens.cardCorner)

    val glassTint: Color = when (tokens.style) {
        VisualStyle.LIQUID_GLASS -> Color.White.copy(
            alpha = if (colors.isDark) 0.05f + 0.07f * intensity else 0.08f + 0.10f * intensity,
        )
        else -> colors.glass(
            if (colors.isDark) 1.1f + 1.4f * intensity else 0.17f + 0.20f * intensity,
        )
    }
    val lightState = LocalGlassLight.current
    val glassModifier = if (useHazeGlass) {
        Modifier.photidyGlass(
            shape = glassShape,
            style = tokens.style,
            isDark = colors.isDark,
            intensity = intensity,
            tint = glassTint,
            fallbackColor = if (tokens.style == VisualStyle.LIQUID_GLASS) {
                colors.surface.copy(alpha = if (colors.isDark) 0.42f else 0.60f)
            } else {
                colors.surface.copy(alpha = 0.78f)
            },
        )
    } else {
        Modifier
    }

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
        tokens.glass -> tokens.surfaceElevation * (0.7f + 0.8f * intensity)
        else -> tokens.surfaceElevation
    }
    val borderColor = colors.glassBorder
    val ambientShadow = if (tokens.glass) {
        colors.accent.copy(alpha = 0.20f + 0.16f * intensity)
    } else {
        colors.shadow.copy(alpha = 0.22f)
    }
    val spotShadow = if (tokens.glass) {
        colors.cloudSecondary.copy(alpha = 0.24f + 0.14f * intensity)
    } else {
        colors.shadow.copy(alpha = 0.28f)
    }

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

    val fallbackSurfaceModifier = if (useHazeGlass) {
        Modifier
    } else {
        Modifier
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
    }

    val reflectionModifier = if (useHazeGlass) {
        Modifier.drawWithContent {
            drawContent()
            val light = lightState.value
            val w = size.width
            val h = size.height
            val liquid = tokens.style == VisualStyle.LIQUID_GLASS
            // Static diagonal gloss, brightest at the top-left corner like light on a pane.
            val glossAlpha = if (colors.isDark) 0.10f + 0.08f * intensity else 0.20f + 0.12f * intensity
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = glossAlpha),
                        Color.White.copy(alpha = glossAlpha * 0.25f),
                        Color.Transparent,
                        Color.White.copy(alpha = glossAlpha * 0.30f),
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.9f, h),
                ),
            )
            // A travelling diagonal reflection, like light moving across a glass pane.
            val bandCenter = w * (0.5f + 0.56f * light)
            val bandWidth = w * (if (liquid) 0.30f else 0.24f)
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = if (colors.isDark) 0.14f + 0.10f * intensity else 0.28f + 0.18f * intensity),
                        Color.Transparent,
                    ),
                    start = Offset(bandCenter - bandWidth, 0f),
                    end = Offset(bandCenter + bandWidth, h),
                ),
            )
            // Thick-glass lens rim: bright top-left highlight plus a faint dark inner shade.
            val radius = CornerRadius(tokens.cardCorner.toPx())
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (colors.isDark) 0.42f else 0.78f),
                        Color.White.copy(alpha = 0.08f),
                        Color.White.copy(alpha = 0.30f),
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
                topLeft = Offset(1.2.dp.toPx(), 1.2.dp.toPx()),
                size = Size(
                    width = (w - 2.4.dp.toPx()).coerceAtLeast(0f),
                    height = (h - 2.4.dp.toPx()).coerceAtLeast(0f),
                ),
                cornerRadius = radius,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = if (liquid) 2.2.dp.toPx() else 1.2.dp.toPx(),
                ),
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = if (colors.isDark) 0.16f else 0.06f),
                    ),
                    startY = 0f,
                    endY = h,
                ),
                topLeft = Offset(1.5.dp.toPx(), 1.5.dp.toPx()),
                size = Size(
                    width = (w - 3.dp.toPx()).coerceAtLeast(0f),
                    height = (h - 3.dp.toPx()).coerceAtLeast(0f),
                ),
                cornerRadius = radius,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 2.dp.toPx(),
                ),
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
                ambientColor = ambientShadow,
                spotColor = spotShadow,
            )
            .then(glassModifier)
            .then(fallbackSurfaceModifier)
            .then(reflectionModifier)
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
