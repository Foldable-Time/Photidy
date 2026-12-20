package app.photidy.feature.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import app.photidy.core.data.AiModelState
import app.photidy.core.data.AiScanProgress
import app.photidy.core.designsystem.components.PhotidyProgressLine
import app.photidy.core.designsystem.components.PhotidySectionHeader
import app.photidy.core.designsystem.components.PhotidySegment
import app.photidy.core.designsystem.components.PhotidySegmentedControl
import app.photidy.core.designsystem.components.PhotidySettingRow
import app.photidy.core.designsystem.components.PhotidySurface
import app.photidy.core.designsystem.components.PhotidySwitch
import app.photidy.core.designsystem.components.PhotidyTextButton
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme as Theme
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.AiModelTier
import kotlin.math.roundToInt

@Composable
internal fun AiCard(
    enabled: Boolean,
    tier: AiModelTier,
    state: AiModelState,
    progress: AiScanProgress,
    onToggle: (Boolean) -> Unit,
    onTierSelected: (AiModelTier) -> Unit,
    onDownload: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = Theme.colors
    PhotidySurface(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(PhotidySpacing.lg),
    ) {
        PhotidySectionHeader(title = stringResource(LocR.string.settings_ai))
        PhotidySettingRow(
            title = stringResource(LocR.string.settings_ai_toggle),
            subtitle = stringResource(LocR.string.settings_ai_toggle_desc),
            trailing = {
                PhotidySwitch(checked = enabled, onCheckedChange = onToggle)
            },
        )
        if (!enabled) {
            Text(
                text = stringResource(LocR.string.settings_ai_off_note),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textTertiary,
            )
        } else {
            Spacer(Modifier.height(PhotidySpacing.xs))
            Text(
                text = stringResource(LocR.string.settings_ai_tier_title),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(PhotidySpacing.xxs))
            PhotidySegmentedControl(
                options = listOf(
                    PhotidySegment(AiModelTier.LIGHT, stringResource(LocR.string.settings_ai_tier_light)),
                    PhotidySegment(
                        AiModelTier.BALANCED,
                        stringResource(LocR.string.settings_ai_tier_balanced),
                    ),
                    PhotidySegment(
                        AiModelTier.ACCURATE,
                        stringResource(LocR.string.settings_ai_tier_accurate),
                    ),
                ),
                selected = tier,
                onSelect = onTierSelected,
            )
            Spacer(Modifier.height(PhotidySpacing.xxs))
            Text(
                text = aiTierDescription(tier),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textTertiary,
            )
            Spacer(Modifier.height(PhotidySpacing.sm))
            when (state) {
                is AiModelState.Downloading -> {
                    Text(
                        text = stringResource(
                            LocR.string.settings_ai_downloading,
                            (state.progress * 100).roundToInt(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                    Spacer(Modifier.height(PhotidySpacing.xs))
                    PhotidyProgressLine(progress = state.progress)
                }

                is AiModelState.Ready -> {
                    AiStatusRow(
                        text = stringResource(LocR.string.settings_ai_ready),
                        actionLabel = stringResource(LocR.string.settings_ai_delete),
                        onAction = onDelete,
                    )
                    if (progress.running && progress.total > 0) {
                        Spacer(Modifier.height(PhotidySpacing.xs))
                        Text(
                            text = stringResource(
                                LocR.string.settings_ai_scanning,
                                progress.done,
                                progress.total,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                        Spacer(Modifier.height(PhotidySpacing.xxs))
                        PhotidyProgressLine(
                            progress = progress.done.toFloat() / progress.total,
                        )
                    }
                }

                is AiModelState.Failed -> AiStatusRow(
                    text = stringResource(LocR.string.settings_ai_failed),
                    actionLabel = stringResource(LocR.string.settings_ai_retry),
                    onAction = onDownload,
                    tint = colors.danger,
                )

                else -> AiStatusRow(
                    text = stringResource(LocR.string.settings_ai_missing),
                    actionLabel = stringResource(LocR.string.settings_ai_download),
                    onAction = onDownload,
                )
            }
        }
    }
}

@Composable
internal fun aiTierDescription(tier: AiModelTier): String = stringResource(
    when (tier) {
        AiModelTier.LIGHT -> LocR.string.settings_ai_tier_light_desc
        AiModelTier.BALANCED -> LocR.string.settings_ai_tier_balanced_desc
        AiModelTier.ACCURATE -> LocR.string.settings_ai_tier_accurate_desc
    },
)

@Composable
internal fun AiStatusRow(
    text: String,
    actionLabel: String,
    onAction: () -> Unit,
    tint: Color = Theme.colors.textSecondary,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = tint,
            modifier = Modifier.weight(1f),
        )
        PhotidyTextButton(
            text = actionLabel,
            onClick = onAction,
            tint = Theme.colors.accent,
        )
    }
}
