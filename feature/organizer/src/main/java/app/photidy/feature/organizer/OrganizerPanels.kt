package app.photidy.feature.organizer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.artwork.PhotoImage
import app.photidy.core.designsystem.components.PhotidyEmptyState
import app.photidy.core.designsystem.components.PhotidySectionHeader
import app.photidy.core.designsystem.components.PhotidySurface
import app.photidy.core.designsystem.components.PhotidyTextButton
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme as Theme
import app.photidy.core.localization.AlbumNames
import app.photidy.core.localization.PhotidyFormatters
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.Album
import app.photidy.core.model.GestureAction
import app.photidy.core.model.PhotoWithState
import java.util.Locale

@Composable
internal fun OrganizerBatchArea(
    state: OrganizerUiState,
    onToggleSelection: (String) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onApply: (GestureAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Theme.colors
    val allSelected = state.batchItems.isNotEmpty() && state.batchIds.size == state.batchItems.size

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (state.batchItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                PhotidyEmptyState(
                    title = stringResource(LocR.string.organizer_batch_empty),
                    message = stringResource(LocR.string.organizer_batch_empty_message),
                )
            }
        } else {
            Text(
                text = stringResource(LocR.string.organizer_batch_hint),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textTertiary,
                modifier = Modifier.padding(vertical = PhotidySpacing.xs),
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(104.dp),
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 900.dp)
                    .fillMaxWidth()
                    .padding(horizontal = PhotidySpacing.lg),
                contentPadding = PaddingValues(vertical = PhotidySpacing.sm),
                horizontalArrangement = Arrangement.spacedBy(PhotidySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(PhotidySpacing.sm),
            ) {
                items(state.batchItems, key = { it.photo.id }) { item ->
                    BatchTile(
                        item = item,
                        selected = item.photo.id in state.batchIds,
                        onClick = { onToggleSelection(item.photo.id) },
                    )
                }
            }
        }

        Text(
            text = stringResource(LocR.string.review_selected, state.batchIds.size),
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            modifier = Modifier.padding(vertical = PhotidySpacing.xs),
        )

        Row(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(horizontal = PhotidySpacing.lg, vertical = PhotidySpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PhotidyTextButton(
                text = stringResource(
                    if (allSelected) {
                        LocR.string.review_deselect_all
                    } else {
                        LocR.string.review_select_all
                    },
                ),
                onClick = if (allSelected) onClearSelection else onSelectAll,
                enabled = state.batchItems.isNotEmpty(),
            )
            Spacer(Modifier.weight(1f))
            PhotidyTextButton(
                text = stringResource(LocR.string.organizer_batch_delete, state.batchIds.size),
                onClick = { onApply(GestureAction.ADD_TO_DELETE_LIST) },
                enabled = state.batchIds.isNotEmpty(),
                tint = colors.danger,
            )
            Spacer(Modifier.width(PhotidySpacing.xs))
            PhotidyTextButton(
                text = stringResource(LocR.string.organizer_batch_keep, state.batchIds.size),
                onClick = { onApply(GestureAction.KEEP) },
                enabled = state.batchIds.isNotEmpty(),
                tint = colors.accent,
            )
        }
    }
}

@Composable
private fun BatchTile(
    item: PhotoWithState,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = Theme.colors
    val corner = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(corner)
            .background(colors.surface)
            .clickable(onClick = onClick),
    ) {
        PhotoImage(photo = item.photo, modifier = Modifier.fillMaxSize(), thumbnail = true)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, colors.scrim.copy(alpha = 0.24f)),
                    ),
                ),
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.accent.copy(alpha = 0.18f)),
            )
        }
        Box(
            modifier = Modifier
                .padding(PhotidySpacing.sm)
                .align(Alignment.TopEnd)
                .size(23.dp)
                .clip(CircleShape)
                .background(if (selected) colors.accent else colors.scrim.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = stringResource(LocR.string.cd_selected),
                    tint = colors.onAccent,
                    modifier = Modifier.size(14.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                )
            }
        }
    }
}

@Composable
internal fun UpNextPanel(
    state: OrganizerUiState,
    locale: Locale,
    modifier: Modifier = Modifier,
) {
    val colors = Theme.colors
    Column(
        modifier = modifier.padding(vertical = PhotidySpacing.sm),
        verticalArrangement = Arrangement.spacedBy(PhotidySpacing.md),
    ) {
        PhotidySurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(PhotidySpacing.lg),
        ) {
            PhotidySectionHeader(title = stringResource(LocR.string.organizer_up_next))
            if (state.upNext.isEmpty()) {
                Text(
                    text = stringResource(LocR.string.organizer_session_remaining, state.remaining),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            } else {
                state.upNext.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(PhotidySpacing.md),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        ) {
                            app.photidy.core.designsystem.artwork.PhotoImage(
                                photo = item.photo,
                                modifier = Modifier.fillMaxSize(),
                                thumbnail = true,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.photo.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = PhotidyFormatters.formatDate(item.photo.capturedAt, locale),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textTertiary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        val stats = state.stats
        if (stats != null) {
            PhotidySurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(PhotidySpacing.lg),
            ) {
                PhotidySectionHeader(title = stringResource(LocR.string.organizer_session_stats))
                StatLine(
                    label = stringResource(
                        LocR.string.organizer_session_acted,
                        stats.reviewed,
                    ),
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
                StatLine(
                    label = stringResource(
                        LocR.string.organizer_session_remaining,
                        state.remaining,
                    ),
                    emphasized = true,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AlbumPickerSheet(
    albums: List<Album>,
    onChoose: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = Theme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.background,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = PhotidySpacing.md)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(colors.glassBorder),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = PhotidySpacing.xxl,
                    end = PhotidySpacing.xxl,
                    bottom = PhotidySpacing.xxxl,
                ),
            verticalArrangement = Arrangement.spacedBy(PhotidySpacing.xs),
        ) {
            Text(
                text = stringResource(LocR.string.organizer_album_picker_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
            )
            Text(
                text = stringResource(LocR.string.organizer_album_picker_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(PhotidySpacing.sm))
            albums.forEach { album ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onChoose(album.id) }
                        .padding(vertical = PhotidySpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PhotidySpacing.md),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.accentSoft.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = album.title ?: stringResource(AlbumNames.nameRes(album.id)),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary,
                    )
                }
            }
        }
    }
}
