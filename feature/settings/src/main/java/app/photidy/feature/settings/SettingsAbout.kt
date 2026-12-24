package app.photidy.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.photidy.core.data.UpdateState
import app.photidy.core.designsystem.artwork.PhotidyIcons
import app.photidy.core.designsystem.components.PhotidyDivider
import app.photidy.core.designsystem.components.PhotidyPrimaryButton
import app.photidy.core.designsystem.components.PhotidySecondaryButton
import app.photidy.core.designsystem.components.PhotidySectionHeader
import app.photidy.core.designsystem.components.PhotidySettingRow
import app.photidy.core.designsystem.components.PhotidySurface
import app.photidy.core.designsystem.components.PhotidySwitch
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme as Theme
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.AppLanguage
import app.photidy.core.model.AppRelease
import app.photidy.core.model.AppSettings

@Composable
internal fun LanguageCard(
    settings: AppSettings,
    onLanguageSelected: (AppLanguage) -> Unit,
) {
    val colors = Theme.colors
    var expanded by remember { mutableStateOf(false) }
    PhotidySurface(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(PhotidySpacing.lg),
    ) {
        PhotidySectionHeader(title = stringResource(LocR.string.settings_language))
        Spacer(Modifier.height(PhotidySpacing.xs))
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { expanded = true }
                    .padding(vertical = PhotidySpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = languageLabel(settings.language),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) {
                        Icons.Filled.KeyboardArrowUp
                    } else {
                        Icons.Filled.KeyboardArrowDown
                    },
                    contentDescription = null,
                    tint = colors.textTertiary,
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = colors.surface,
            ) {
                AppLanguage.entries.forEach { language ->
                    val selected = language == settings.language
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = languageLabel(language),
                                color = if (selected) colors.accent else colors.textPrimary,
                            )
                        },
                        trailingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = stringResource(LocR.string.cd_selected),
                                    tint = colors.accent,
                                )
                            }
                        } else {
                            null
                        },
                        onClick = {
                            expanded = false
                            onLanguageSelected(language)
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun languageLabel(language: AppLanguage): String = stringResource(
    when (language) {
        AppLanguage.SYSTEM -> LocR.string.settings_language_system
        AppLanguage.CHINESE -> LocR.string.settings_language_zh
        AppLanguage.CHINESE_TRADITIONAL -> LocR.string.settings_language_zh_tw
        AppLanguage.ENGLISH -> LocR.string.settings_language_en
        AppLanguage.GERMAN -> LocR.string.settings_language_de
        AppLanguage.JAPANESE -> LocR.string.settings_language_ja
        AppLanguage.KOREAN -> LocR.string.settings_language_ko
        AppLanguage.SPANISH -> LocR.string.settings_language_es
        AppLanguage.FRENCH -> LocR.string.settings_language_fr
        AppLanguage.ITALIAN -> LocR.string.settings_language_it
    },
)

@Composable
internal fun AboutCard(
    appVersion: String,
    updateState: UpdateState,
    autoUpdateCheck: Boolean,
    onCheckUpdate: () -> Unit,
    onAutoUpdateToggled: (Boolean) -> Unit,
    onOpenUpdate: (AppRelease) -> Unit,
) {
    val colors = Theme.colors
    PhotidySurface(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(PhotidySpacing.lg),
    ) {
        PhotidySectionHeader(title = stringResource(LocR.string.settings_about))
        Spacer(Modifier.height(PhotidySpacing.xs))
        Text(
            text = stringResource(LocR.string.brand_name),
            style = MaterialTheme.typography.headlineSmall,
            color = colors.textPrimary,
        )
        Text(
            text = stringResource(LocR.string.settings_version, appVersion),
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(PhotidySpacing.sm))
        PhotidyDivider()
        Spacer(Modifier.height(PhotidySpacing.sm))
        Text(
            text = stringResource(LocR.string.settings_update_title),
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        Text(
            text = when (updateState) {
                UpdateState.Idle -> stringResource(LocR.string.settings_update_idle)
                UpdateState.Checking -> stringResource(LocR.string.settings_update_checking)
                UpdateState.UpToDate -> stringResource(LocR.string.settings_update_up_to_date)
                UpdateState.Failed -> stringResource(LocR.string.settings_update_failed)
                is UpdateState.Available -> stringResource(
                    LocR.string.settings_update_available,
                    updateState.release.versionName,
                )
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (updateState is UpdateState.Failed) colors.danger else colors.textSecondary,
        )
        Spacer(Modifier.height(PhotidySpacing.xs))
        when (updateState) {
            is UpdateState.Available -> PhotidyPrimaryButton(
                text = stringResource(
                    LocR.string.settings_update_action,
                    updateState.release.versionName,
                ),
                onClick = { onOpenUpdate(updateState.release) },
                modifier = Modifier.fillMaxWidth(),
            )

            else -> PhotidySecondaryButton(
                text = stringResource(
                    if (updateState is UpdateState.Failed) {
                        LocR.string.settings_update_retry
                    } else {
                        LocR.string.settings_update_check
                    },
                ),
                onClick = onCheckUpdate,
                enabled = updateState !is UpdateState.Checking,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        PhotidySettingRow(
            title = stringResource(LocR.string.settings_update_auto),
            subtitle = stringResource(LocR.string.settings_update_auto_desc),
            trailing = {
                PhotidySwitch(
                    checked = autoUpdateCheck,
                    onCheckedChange = onAutoUpdateToggled,
                )
            },
        )
        Spacer(Modifier.height(PhotidySpacing.sm))
        PhotidyDivider()
        Spacer(Modifier.height(PhotidySpacing.sm))
        Text(
            text = stringResource(LocR.string.settings_privacy_title),
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        Text(
            text = stringResource(LocR.string.settings_privacy_body),
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(PhotidySpacing.sm))
        val uriHandler = LocalUriHandler.current
        Text(
            text = stringResource(LocR.string.settings_org_title),
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        Text(
            text = stringResource(LocR.string.settings_org_body),
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(PhotidySpacing.xs))
        PhotidySecondaryButton(
            text = stringResource(LocR.string.settings_org_link),
            leadingIcon = PhotidyIcons.GitHub,
            onClick = { uriHandler.openUri("https://github.com/Foldable-Time") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(PhotidySpacing.sm))
        Text(
            text = stringResource(LocR.string.settings_developer_title),
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        Text(
            text = stringResource(LocR.string.settings_developer_body),
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(PhotidySpacing.sm))
        Text(
            text = stringResource(LocR.string.settings_support_title),
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        Text(
            text = stringResource(LocR.string.settings_support_body),
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(PhotidySpacing.xs))
        PhotidyPrimaryButton(
            text = stringResource(LocR.string.settings_support_button),
            leadingIcon = PhotidyIcons.Coffee,
            onClick = { uriHandler.openUri("https://www.buymeacoffee.com/fdjiehuae") },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
