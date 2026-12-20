package app.photidy.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.theme.PhotidySizes
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme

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
private fun ButtonContent(
    text: String,
    leadingIcon: ImageVector?,
    tint: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leadingIcon != null) {
            Icon(
                leadingIcon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(PhotidySizes.iconSmall),
            )
            Spacer(Modifier.width(PhotidySpacing.sm))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = tint,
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
    val interactionSource = remember { MutableInteractionSource() }
    if (tokens.glass) {
        PhotidyGlassSurface(
            modifier = modifier
                .heightIn(min = 52.dp)
                .alpha(if (enabled) 1f else 0.42f)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
            shape = CircleShape,
            tint = colors.accent.copy(alpha = 0.86f),
            borderColor = Color.White.copy(alpha = 0.32f),
            borderWidth = 1.dp,
            contentPadding = PaddingValues(
                horizontal = PhotidySpacing.xxl,
                vertical = PhotidySpacing.md,
            ),
        ) {
            Box(Modifier.align(Alignment.Center)) {
                ButtonContent(text = text, leadingIcon = leadingIcon, tint = colors.onAccent)
            }
        }
        return
    }
    val shape = RoundedCornerShape(tokens.smallCorner)
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .buttonHardShadow(enabled)
            .clip(shape)
            .background(SolidColor(colors.accent), shape)
            .border(
                width = tokens.borderWidth,
                color = if (tokens.hardShadow) colors.textPrimary else colors.glassBorder,
                shape = shape,
            )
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
        ButtonContent(text = text, leadingIcon = leadingIcon, tint = colors.onAccent)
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
    val interactionSource = remember { MutableInteractionSource() }
    if (tokens.glass) {
        PhotidyGlassSurface(
            modifier = modifier
                .heightIn(min = 52.dp)
                .alpha(if (enabled) 1f else 0.42f)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
            shape = CircleShape,
            tint = colors.glass(1.05f),
            borderColor = Color.White.copy(alpha = 0.42f),
            borderWidth = 1.dp,
            contentPadding = PaddingValues(
                horizontal = PhotidySpacing.xxl,
                vertical = PhotidySpacing.md,
            ),
        ) {
            Box(Modifier.align(Alignment.Center)) {
                ButtonContent(text = text, leadingIcon = leadingIcon, tint = colors.textPrimary)
            }
        }
        return
    }
    val shape = RoundedCornerShape(tokens.smallCorner)
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .buttonHardShadow(enabled)
            .clip(shape)
            .background(SolidColor(colors.surface), shape)
            .border(
                width = tokens.borderWidth,
                color = colors.glassBorder,
                shape = shape,
            )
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
        ButtonContent(text = text, leadingIcon = leadingIcon, tint = colors.textPrimary)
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
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 44.dp),
        enabled = enabled,
        shape = CircleShape,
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
    Box(
        modifier = modifier
            .size(PhotidySizes.touchTarget)
            .clip(CircleShape)
            .background(
                color = if (container) colors.glassSurface else Color.Transparent,
                shape = CircleShape,
            )
            .clickable(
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
