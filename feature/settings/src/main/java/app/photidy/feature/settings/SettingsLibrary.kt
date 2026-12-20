package app.photidy.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.photidy.core.data.LibraryState
import app.photidy.core.designsystem.components.PhotidySectionHeader
import app.photidy.core.designsystem.components.PhotidySecondaryButton
import app.photidy.core.designsystem.components.PhotidySurface
import app.photidy.core.designsystem.components.PhotidyTextButton
import app.photidy.core.designsystem.theme.PhotidyRadius
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme as Theme
import app.photidy.core.localization.AlbumNames
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.Album

@Composable
internal fun LibraryCard(
    library: LibraryState,
    albums: List<Album>,
    excludedAlbumIds: Set<String>,
    onToggleAlbum: (String) -> Unit,
    onSelectAllAlbums: () -> Unit,
    onClearAlbums: () -> Unit,
    onRefresh: () -> Unit,
    onRequestAccess: () -> Unit,
) {
    val colors = Theme.colors
    var showAlbumPicker by remember { mutableStateOf(false) }
    val deviceSubtitle = when {
        !library.hasAccess -> stringResource(LocR.string.settings_library_no_access)
        library.isScanning -> stringResource(LocR.string.settings_library_scanning)
        !library.hasFullAccess -> pluralStringResource(
            LocR.plurals.device_photos_found_limited,
            library.devicePhotoCount,
            library.devicePhotoCount,
        )
        else -> pluralStringResource(
            LocR.plurals.device_photos_found,
            library.devicePhotoCount,
            library.devicePhotoCount,
        )
    }
    val includedCount = albums.count { it.id !in excludedAlbumIds }
    PhotidySurface(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(PhotidySpacing.lg),
    ) {
        PhotidySectionHeader(title = stringResource(LocR.string.settings_library))
        Spacer(Modifier.height(PhotidySpacing.xs))
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(LocR.string.settings_library_device),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary,
            )
            Text(
                text = deviceSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
        if (!library.hasAccess) {
            Spacer(Modifier.height(PhotidySpacing.sm))
            PhotidySecondaryButton(
                text = stringResource(LocR.string.settings_library_allow),
                onClick = onRequestAccess,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            if (albums.isNotEmpty()) {
                Spacer(Modifier.height(PhotidySpacing.sm))
                AlbumPickerRow(
                    title = stringResource(LocR.string.settings_library_albums),
                    subtitle = if (includedCount == albums.size) {
                        stringResource(LocR.string.settings_library_albums_all, albums.size)
                    } else {
                        pluralStringResource(
                            LocR.plurals.settings_library_albums_count,
                            albums.size,
                            includedCount,
                            albums.size,
                        )
                    },
                    onClick = { showAlbumPicker = true },
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                PhotidyTextButton(
                    text = stringResource(LocR.string.settings_library_rescan),
                    onClick = onRefresh,
                    enabled = !library.isScanning,
                    tint = colors.accent,
                )
                if (!library.hasFullAccess) {
                    PhotidyTextButton(
                        text = stringResource(LocR.string.settings_library_allow),
                        onClick = onRequestAccess,
                        tint = colors.accent,
                    )
                }
            }
        }
    }
    if (showAlbumPicker) {
        AlbumPickerDialog(
            albums = albums,
            excludedAlbumIds = excludedAlbumIds,
            onToggleAlbum = onToggleAlbum,
            onSelectAll = onSelectAllAlbums,
            onClear = onClearAlbums,
            onDismiss = { showAlbumPicker = false },
        )
    }
}

@Composable
internal fun AlbumPickerRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val colors = Theme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = PhotidySpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textTertiary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
internal fun AlbumPickerDialog(
    albums: List<Album>,
    excludedAlbumIds: Set<String>,
    onToggleAlbum: (String) -> Unit,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = Theme.colors
    val allIncluded = albums.none { it.id in excludedAlbumIds }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(PhotidyRadius.xl),
        title = {
            Text(
                text = stringResource(LocR.string.settings_library_albums_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
            )
        },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                item(key = "all-albums") {
                    AlbumOptionRow(
                        title = stringResource(LocR.string.settings_library_albums_all_option),
                        count = albums.sumOf { it.photoCount },
                        selected = allIncluded,
                        onClick = { if (allIncluded) onClear() else onSelectAll() },
                    )
                }
                items(albums, key = { it.id }) { album ->
                    AlbumOptionRow(
                        title = album.title
                            ?: stringResource(AlbumNames.nameRes(album.id)),
                        count = album.photoCount,
                        selected = album.id !in excludedAlbumIds,
                        onClick = { onToggleAlbum(album.id) },
                    )
                }
            }
        },
        confirmButton = {
            PhotidyTextButton(
                text = stringResource(LocR.string.common_done),
                onClick = onDismiss,
                tint = colors.accent,
            )
        },
    )
}

@Composable
internal fun AlbumOptionRow(
    title: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = Theme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick() })
            .padding(vertical = PhotidySpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary,
            )
            if (count > 0) {
                Text(
                    text = pluralStringResource(LocR.plurals.photo_count, count, count),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) colors.accent.copy(alpha = 0.14f) else Color.Transparent)
                .border(
                    width = 1.dp,
                    color = if (selected) colors.accent else colors.glassBorder,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = stringResource(LocR.string.cd_selected),
                    tint = colors.accent,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
