package app.photidy.core.designsystem.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.photidy.core.localization.R as LocR

/** Shared empty state for screens that cannot show photos until read access is granted. */
@Composable
fun PhotidyLockedState(modifier: Modifier = Modifier) {
    PhotidyEmptyState(
        title = stringResource(LocR.string.library_locked_title),
        message = stringResource(LocR.string.library_locked_message),
        icon = Icons.Filled.Lock,
        modifier = modifier,
    )
}
