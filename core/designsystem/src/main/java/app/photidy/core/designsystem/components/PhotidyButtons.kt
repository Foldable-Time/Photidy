package app.photidy.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.theme.LocalGlassLight
import app.photidy.core.designsystem.theme.LocalHazeState
import app.photidy.core.designsystem.theme.PhotidySizes
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme
import app.photidy.core.designsystem.theme.photidyGlass

/**
 * Diagonal gloss plus a slowly sweeping reflection band, matching the glass cards. Kept in a
 * draw pass so the moving highlight never recomposes the button.
 */
@Composable
private fun Modifier.glassSheen(): Modifier {
    if (!PhotidyTheme.style.glass) return this
    val lightState = LocalGlassLight.current
    val colors = PhotidyTheme.colors
    val intensity = PhotidyTheme.effectIntensity
    return this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        val gloss = if (colors.isDark) 0.16f + 0.10f * intensity else 0.28f + 0.16f * intensity
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = gloss),
                    Color.Transparent,
                    Color.White.copy(alpha = gloss * 0.35f),
                ),
                start = Offset(0f, 0f),
                end = Offset(w * 0.9f, h),
            ),
        )
        val bandCenter = w * (0.5f + 0.6f * lightState.value)
        val bandWidth = w * 0.34f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = if (colors.isDark) 0.16f + 0.12f * intensity else 0.30f + 0.20f * intensity),
                    Color.Transparent,
                ),
                start = Offset(bandCenter - bandWidth, 0f),
                end = Offset(bandCenter + bandWidth, h),
            ),
        )
    }
}

/** Apple-like press feedback: a quick, shallow scale that respects the animation setting. */
@Composable
private fun rememberPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float,
): Float {
    val pressed by interactionSource.collectIsPressedAsState()
    val animations = PhotidyTheme.animationsEnabled
    val scale by animateFloatAsState(
        targetValue = if (pressed && animations) pressedScale else 1f,
        animationSpec = tween(durationMillis = if (animations) 120 else 0),
        label = "press-scale",
    )
    return scale
}

@Composable
private fun Modifier.buttonHardShadow(enabled: Boolean): Modifier {
    val colors = PhotidyTheme.colors
    val tokens = PhotidyTheme.style
    if (!tokens.hardShadow) return this
    return drawBehind {
        val offset = 4.dp.toPx()
        val shadowColor = if (colors.isDark && enabled) {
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
            cornerRadius = CornerRadius(tokens.smallCorner.toPx()),
        )
    }
}

@Composable
fun PhotidyPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val colors = PhotidyTheme.colors
    val tokens = PhotidyTheme.style
    val animations = PhotidyTheme.animationsEnabled
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && animations) 0.96f else 1f,
        animationSpec = tween(durationMillis = if (animations) 110 else 0),
        label = "primary-press",
    )
    val shape = if (tokens.glass) CircleShape else RoundedCornerShape(tokens.smallCorner)
    val hazeState = LocalHazeState.current
    val useHaze = tokens.glass && hazeState != null
    val intensity = PhotidyTheme.effectIntensity
    val glassShape = (shape as? RoundedCornerShape) ?: RoundedCornerShape(50)
    val glassModifier = if (useHaze) {
        Modifier.photidyGlass(
            shape = glassShape,
            style = tokens.style,
            isDark = colors.isDark,
            intensity = intensity,
            tint = colors.accent.copy(alpha = 0.46f + 0.16f * intensity),
            blurRadius = 14.dp,
            fallbackColor = colors.accent.copy(alpha = 0.92f),
        )
    } else {
        Modifier
    }
    val fill: Brush = if (tokens.glass) {
        Brush.verticalGradient(
            listOf(
                colors.accent.copy(alpha = 0.94f),
                colors.accent,
            ),
        )
    } else {
        SolidColor(colors.accent)
    }
    val solidModifier = if (useHaze) {
        Modifier
    } else {
        Modifier
            .clip(shape)
            .background(fill, shape)
            .border(
                width = tokens.borderWidth,
                color = if (tokens.hardShadow) colors.textPrimary else Color.White.copy(alpha = 0.22f),
                shape = shape,
            )
    }
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.42f
            }
            .buttonHardShadow(enabled)
            .then(
                if (tokens.glass) {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = shape,
                        ambientColor = colors.accent.copy(alpha = 0.45f),
                        spotColor = colors.accent.copy(alpha = 0.32f),
                    )
                } else {
                    Modifier
                },
            )
            .then(glassModifier)
            .then(solidModifier)
            .then(Modifier.glassSheen())
            .drawWithContent {
                drawContent()
                if (tokens.glass) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.42f),
                        start = Offset(size.height * 0.2f, 1.5f),
                        end = Offset(size.width - size.height * 0.2f, 1.5f),
                        strokeWidth = 1.5f,
                    )
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = PhotidySpacing.xxl, vertical = PhotidySpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                Icon(
                    leadingIcon,
                    contentDescription = null,
                    tint = colors.onAccent,
                    modifier = Modifier.size(PhotidySizes.iconSmall),
                )
                Spacer(Modifier.width(PhotidySpacing.sm))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onAccent,
            )
        }
    }
}

@Composable
fun PhotidySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val colors = PhotidyTheme.colors
    val tokens = PhotidyTheme.style
    val animations = PhotidyTheme.animationsEnabled
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && animations) 0.96f else 1f,
        animationSpec = tween(durationMillis = if (animations) 110 else 0),
        label = "secondary-press",
    )
    val shape = if (tokens.glass) CircleShape else RoundedCornerShape(tokens.smallCorner)
    val hazeState = LocalHazeState.current
    val useHaze = tokens.glass && hazeState != null
    val intensity = PhotidyTheme.effectIntensity
    val glassShape = (shape as? RoundedCornerShape) ?: RoundedCornerShape(50)
    val glassModifier = if (useHaze) {
        Modifier.photidyGlass(
            shape = glassShape,
            style = tokens.style,
            isDark = colors.isDark,
            intensity = intensity,
            tint = Color.White.copy(
                alpha = if (colors.isDark) 0.08f + 0.06f * intensity else 0.22f + 0.14f * intensity,
            ),
            blurRadius = 14.dp,
            fallbackColor = colors.surface.copy(alpha = if (colors.isDark) 0.52f else 0.66f),
        )
    } else {
        Modifier
    }
    val fill: Brush = if (tokens.glass) {
        Brush.verticalGradient(
            listOf(
                colors.glass(1.6f),
                colors.glass(0.7f),
            ),
        )
    } else {
        SolidColor(colors.surface)
    }
    val solidModifier = if (useHaze) {
        Modifier
    } else {
        Modifier
            .clip(shape)
            .background(fill, shape)
            .border(
                width = tokens.borderWidth,
                color = if (tokens.glass) Color.White.copy(alpha = 0.45f) else colors.glassBorder,
                shape = shape,
            )
    }
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.42f
            }
            .buttonHardShadow(enabled)
            .then(
                if (tokens.glass) {
                    Modifier.shadow(
                        elevation = 5.dp,
                        shape = shape,
                        ambientColor = colors.shadow.copy(alpha = 0.20f),
                        spotColor = colors.shadow.copy(alpha = 0.22f),
                    )
                } else {
                    Modifier
                },
            )
            .then(glassModifier)
            .then(solidModifier)
            .then(Modifier.glassSheen())
            .drawWithContent {
                drawContent()
                if (tokens.glass) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = Offset(size.height * 0.2f, 1.5f),
                        end = Offset(size.width - size.height * 0.2f, 1.5f),
                        strokeWidth = 1.5f,
                    )
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = PhotidySpacing.xxl, vertical = PhotidySpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                Icon(
                    leadingIcon,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(PhotidySizes.iconSmall),
                )
                Spacer(Modifier.width(PhotidySpacing.sm))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = colors.textPrimary,
            )
        }
    }
}

@Composable
fun PhotidyTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = PhotidyTheme.colors.textSecondary,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberPressScale(interactionSource, pressedScale = 0.97f)
    TextButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        enabled = enabled,
        shape = CircleShape,
        interactionSource = interactionSource,
        colors = ButtonDefaults.textButtonColors(
            contentColor = tint,
            disabledContentColor = tint.copy(alpha = 0.4f),
        ),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun PhotidyIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = PhotidyTheme.colors.textPrimary,
    container: Boolean = false,
) {
    val colors = PhotidyTheme.colors
    val animations = PhotidyTheme.animationsEnabled
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && animations) 0.9f else 1f,
        animationSpec = tween(durationMillis = if (animations) 110 else 0),
        label = "icon-press",
    )
    val background by animateColorAsState(
        targetValue = when {
            container -> colors.glassSurface
            pressed -> colors.accentSoft.copy(alpha = 0.6f)
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = if (animations) 110 else 0),
        label = "icon-background",
    )
    Box(
        modifier = modifier
            .size(PhotidySizes.touchTarget)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(
                color = background,
                shape = CircleShape,
            )
            .clickable(
                interactionSource = interactionSource,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.35f),
            modifier = Modifier.size(PhotidySizes.icon),
        )
    }
}
