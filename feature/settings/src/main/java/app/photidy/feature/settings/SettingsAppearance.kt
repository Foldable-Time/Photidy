package app.photidy.feature.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.components.PhotidyDivider
import app.photidy.core.designsystem.components.PhotidySectionHeader
import app.photidy.core.designsystem.components.PhotidySegment
import app.photidy.core.designsystem.components.PhotidySegmentedControl
import app.photidy.core.designsystem.components.PhotidySettingRow
import app.photidy.core.designsystem.components.PhotidySlider
import app.photidy.core.designsystem.components.PhotidySurface
import app.photidy.core.designsystem.components.PhotidySwitch
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.photidyStyleTokens
import app.photidy.core.designsystem.theme.PhotidyTheme as Theme
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.AnimationStyle
import app.photidy.core.model.AppSettings
import app.photidy.core.model.ThemeMode
import app.photidy.core.model.VisualStyle

@Composable
internal fun AppearanceCard(
    settings: AppSettings,
    onThemeSelected: (ThemeMode) -> Unit,
    onStyleSelected: (VisualStyle) -> Unit,
    onIntensityChanged: (Float) -> Unit,
    onAnimationStyleSelected: (AnimationStyle) -> Unit,
    onAnimationsToggled: (Boolean) -> Unit,
    onHapticsToggled: (Boolean) -> Unit,
) {
    val colors = Theme.colors
    PhotidySurface(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(PhotidySpacing.lg),
    ) {
        PhotidySectionHeader(title = stringResource(LocR.string.settings_appearance))
        Spacer(Modifier.height(PhotidySpacing.xs))

        Text(
            text = stringResource(LocR.string.settings_theme),
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        PhotidySegmentedControl(
            options = listOf(
                PhotidySegment(ThemeMode.SYSTEM, stringResource(LocR.string.settings_theme_system)),
                PhotidySegment(ThemeMode.LIGHT, stringResource(LocR.string.settings_theme_light)),
                PhotidySegment(ThemeMode.DARK, stringResource(LocR.string.settings_theme_dark)),
            ),
            selected = settings.themeMode,
            onSelect = onThemeSelected,
        )

        Spacer(Modifier.height(PhotidySpacing.sm))
        Text(
            text = stringResource(LocR.string.settings_style),
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        VisualStyle.entries.forEach { style ->
            StyleOptionRow(
                style = style,
                selected = settings.visualStyle == style,
                onClick = { onStyleSelected(style) },
            )
        }

        val hasGlassEffects = settings.visualStyle == VisualStyle.LIQUID_GLASS ||
            settings.visualStyle == VisualStyle.FLUID_CLOUD
        if (hasGlassEffects) {
            PhotidyDivider(Modifier.padding(vertical = PhotidySpacing.xs))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(LocR.string.settings_intensity),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(
                        LocR.string.settings_intensity_value,
                        (settings.effectIntensity * 100).toInt(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
            PhotidySlider(
                value = settings.effectIntensity,
                onValueChange = onIntensityChanged,
            )
        }

        PhotidyDivider(Modifier.padding(vertical = PhotidySpacing.xs))

        Text(
            text = stringResource(LocR.string.settings_animation),
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        PhotidySegmentedControl(
            options = listOf(
                PhotidySegment(AnimationStyle.GENTLE, stringResource(LocR.string.settings_animation_gentle)),
                PhotidySegment(AnimationStyle.NATURAL, stringResource(LocR.string.settings_animation_natural)),
                PhotidySegment(AnimationStyle.LIVELY, stringResource(LocR.string.settings_animation_lively)),
            ),
            selected = settings.animationStyle,
            onSelect = onAnimationStyleSelected,
        )

        PhotidySettingRow(
            title = stringResource(LocR.string.settings_animations),
            subtitle = stringResource(LocR.string.settings_animations_desc),
            trailing = {
                PhotidySwitch(
                    checked = settings.animationsEnabled,
                    onCheckedChange = onAnimationsToggled,
                )
            },
        )
        PhotidySettingRow(
            title = stringResource(LocR.string.settings_haptics),
            subtitle = stringResource(LocR.string.settings_haptics_desc),
            trailing = {
                PhotidySwitch(
                    checked = settings.hapticsEnabled,
                    onCheckedChange = onHapticsToggled,
                )
            },
        )
    }
}

@Composable
internal fun StyleOptionRow(
    style: VisualStyle,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = Theme.colors
    val title = when (style) {
        VisualStyle.MINIMAL -> stringResource(LocR.string.settings_style_minimal)
        VisualStyle.LIQUID_GLASS -> stringResource(LocR.string.settings_style_glass)
        VisualStyle.FLUID_CLOUD -> stringResource(LocR.string.settings_style_cloud)
        VisualStyle.EDITORIAL -> stringResource(LocR.string.settings_style_editorial)
        VisualStyle.NEO_BRUTALIST -> stringResource(LocR.string.settings_style_brutalist)
        VisualStyle.DORAEMON -> stringResource(LocR.string.settings_style_doraemon)
        VisualStyle.CONAN -> stringResource(LocR.string.settings_style_conan)
        VisualStyle.INK_WASH -> stringResource(LocR.string.settings_style_ink_wash)
        VisualStyle.PORCELAIN -> stringResource(LocR.string.settings_style_porcelain)
    }
    val description = when (style) {
        VisualStyle.MINIMAL -> stringResource(LocR.string.settings_style_minimal_desc)
        VisualStyle.LIQUID_GLASS -> stringResource(LocR.string.settings_style_glass_desc)
        VisualStyle.FLUID_CLOUD -> stringResource(LocR.string.settings_style_cloud_desc)
        VisualStyle.EDITORIAL -> stringResource(LocR.string.settings_style_editorial_desc)
        VisualStyle.NEO_BRUTALIST -> stringResource(LocR.string.settings_style_brutalist_desc)
        VisualStyle.DORAEMON -> stringResource(LocR.string.settings_style_doraemon_desc)
        VisualStyle.CONAN -> stringResource(LocR.string.settings_style_conan_desc)
        VisualStyle.INK_WASH -> stringResource(LocR.string.settings_style_ink_wash_desc)
        VisualStyle.PORCELAIN -> stringResource(LocR.string.settings_style_porcelain_desc)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = PhotidySpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StylePreview(
            style = style,
            selected = selected,
            modifier = Modifier.size(width = 56.dp, height = 40.dp),
        )
        Spacer(Modifier.width(PhotidySpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
internal fun StylePreview(
    style: VisualStyle,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = Theme.colors
    val preview = photidyStyleTokens(style, Theme.colors.isDark).colors
    val shape = RoundedCornerShape(
        when (style) {
            VisualStyle.MINIMAL -> 8.dp
            VisualStyle.NEO_BRUTALIST -> 2.dp
            VisualStyle.EDITORIAL -> 5.dp
            VisualStyle.LIQUID_GLASS -> 12.dp
            VisualStyle.FLUID_CLOUD -> 10.dp
            VisualStyle.DORAEMON -> 12.dp
            VisualStyle.CONAN -> 6.dp
            VisualStyle.INK_WASH -> 5.dp
            VisualStyle.PORCELAIN -> 8.dp
        },
    )
    val glassPreview = style == VisualStyle.LIQUID_GLASS || style == VisualStyle.FLUID_CLOUD
    val cardFill = if (glassPreview) preview.glassSurface else preview.surface
    val cardRadiusDp = when (style) {
        VisualStyle.MINIMAL -> 7.dp
        VisualStyle.EDITORIAL -> 4.dp
        VisualStyle.LIQUID_GLASS -> 10.dp
        VisualStyle.FLUID_CLOUD -> 8.dp
        VisualStyle.NEO_BRUTALIST -> 0.dp
        VisualStyle.DORAEMON -> 10.dp
        VisualStyle.CONAN -> 5.dp
        VisualStyle.INK_WASH -> 4.dp
        VisualStyle.PORCELAIN -> 7.dp
    }
    Box(
        modifier = modifier
            .clip(shape)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) colors.accent else colors.glassBorder,
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .drawWithCache {
                    val cardLeft = size.width * 0.18f
                    val cardTop = size.height * 0.22f
                    val cardSize = Size(size.width * 0.64f, size.height * 0.58f)
                    val cardTopLeft = Offset(cardLeft, cardTop)
                    val cardRadius = CornerRadius(cardRadiusDp.toPx())
                    // Tiny warm/cool aura so the glass card preview reads as translucent glass.
                    val auras = if (glassPreview) {
                        val auraA = if (style == VisualStyle.LIQUID_GLASS) Color(0xFF8CC4FF) else Color(0xFF9FE7E0)
                        val auraB = if (style == VisualStyle.LIQUID_GLASS) Color(0xFFC9B4FF) else Color(0xFFBFD6FF)
                        val auraAlpha = if (preview.isDark) 0.42f else 0.65f
                        listOf(
                            Triple(auraA, Offset(size.width * 0.06f, size.height * 0.08f), size.width * 0.9f),
                            Triple(auraB, Offset(size.width * 0.94f, size.height * 0.22f), size.width * 0.8f),
                        ).map { (tint, center, radius) ->
                            Brush.radialGradient(
                                colors = listOf(tint.copy(alpha = auraAlpha), Color.Transparent),
                                center = center,
                                radius = radius,
                            ) to Pair(center, radius)
                        }
                    } else {
                        emptyList()
                    }
                    val outlineColor = when {
                        style == VisualStyle.NEO_BRUTALIST -> preview.glassBorder
                        glassPreview -> Color.White.copy(alpha = if (preview.isDark) 0.22f else 0.75f)
                        else -> Color.Transparent
                    }
                    val outlineWidth = when {
                        style == VisualStyle.NEO_BRUTALIST -> 1.5.dp.toPx()
                        glassPreview -> 0.8.dp.toPx()
                        else -> 0f
                    }
                    val outlineRadius = if (style == VisualStyle.NEO_BRUTALIST) CornerRadius.Zero else cardRadius
                    onDrawBehind {
                        drawRect(color = preview.background)
                        auras.forEach { (brush, circle) ->
                            drawCircle(brush = brush, radius = circle.second, center = circle.first)
                        }
                        drawRoundRect(
                            color = cardFill,
                            topLeft = cardTopLeft,
                            size = cardSize,
                            cornerRadius = cardRadius,
                        )
                        if (outlineWidth > 0f) {
                            drawRoundRect(
                                color = outlineColor,
                                topLeft = cardTopLeft,
                                size = cardSize,
                                cornerRadius = outlineRadius,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = outlineWidth,
                                ),
                            )
                        }
                        drawCircle(
                            color = preview.accent,
                            radius = size.minDimension * 0.15f,
                            center = Offset(size.width * 0.38f, size.height * 0.50f),
                        )
                        drawRect(
                            color = preview.textPrimary.copy(alpha = 0.72f),
                            topLeft = Offset(size.width * 0.50f, size.height * 0.42f),
                            size = Size(size.width * 0.22f, size.height * 0.08f),
                        )
                    }
                },
        )
    }
}
