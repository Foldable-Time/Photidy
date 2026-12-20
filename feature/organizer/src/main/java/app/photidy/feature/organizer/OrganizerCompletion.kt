package app.photidy.feature.organizer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.components.PhotidyPrimaryButton
import app.photidy.core.designsystem.components.PhotidySecondaryButton
import app.photidy.core.designsystem.components.PhotidySurface
import app.photidy.core.designsystem.components.PhotidyTextButton
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme as Theme
import app.photidy.core.localization.R as LocR

@Composable
internal fun StatLine(label: String, emphasized: Boolean = false) {
    val colors = Theme.colors
    Text(
        text = label,
        style = if (emphasized) {
            MaterialTheme.typography.titleSmall
        } else {
            MaterialTheme.typography.bodySmall
        },
        color = if (emphasized) colors.textPrimary else colors.textSecondary,
    )
}

@Composable
internal fun OrganizerCompletion(
    state: OrganizerUiState,
    onOpenReview: () -> Unit,
    onBackHome: () -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Theme.colors
    val stats = state.stats
    val kept = ((stats?.reviewed ?: 0) - (stats?.markedForDeletion ?: 0)).coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .padding(PhotidySpacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PhotidySpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(colors.accentSoft.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(32.dp),
                )
            }
            Text(
                text = stringResource(LocR.string.organizer_complete_title),
                style = MaterialTheme.typography.displaySmall,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = pluralStringResource(
                    LocR.plurals.reviewed_photos_message,
                    state.total,
                    state.total,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(PhotidySpacing.xs))
            if (stats != null) {
                PhotidySurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(PhotidySpacing.lg),
                ) {
                    StatLine(
                        label = stringResource(LocR.string.organizer_complete_kept, kept),
                    )
                    StatLine(
                        label = stringResource(
                            LocR.string.organizer_complete_delete,
                            stats.markedForDeletion,
                        ),
                    )
                    StatLine(
                        label = stringResource(
                            LocR.string.organizer_complete_favorites,
                            stats.favorites,
                        ),
                    )
                }
            }
            Spacer(Modifier.height(PhotidySpacing.xs))
            PhotidyPrimaryButton(
                text = stringResource(LocR.string.organizer_complete_review),
                onClick = onOpenReview,
                modifier = Modifier.fillMaxWidth(),
            )
            PhotidySecondaryButton(
                text = stringResource(LocR.string.organizer_complete_home),
                onClick = onBackHome,
                modifier = Modifier.fillMaxWidth(),
            )
            if (state.canUndo) {
                PhotidyTextButton(
                    text = stringResource(LocR.string.organizer_complete_undo),
                    onClick = onUndo,
                )
            }
        }
    }
}
