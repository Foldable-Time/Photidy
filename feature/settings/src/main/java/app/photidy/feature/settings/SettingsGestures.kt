package app.photidy.feature.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.components.PhotidyChip
import app.photidy.core.designsystem.components.PhotidyDivider
import app.photidy.core.designsystem.components.PhotidySectionHeader
import app.photidy.core.designsystem.components.PhotidySurface
import app.photidy.core.designsystem.components.PhotidyTextButton
import app.photidy.core.designsystem.components.photidyActionColor
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme as Theme
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.GestureAction
import app.photidy.core.model.GestureBindings
import app.photidy.core.model.SwipeDirection

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GesturesCard(
    gestures: GestureBindings,
    hapticsEnabled: Boolean,
    onGestureSelected: (SwipeDirection, GestureAction) -> Unit,
    onResetGestures: () -> Unit,
) {
    val colors = Theme.colors
    PhotidySurface(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(PhotidySpacing.lg),
    ) {
        PhotidySectionHeader(
            title = stringResource(LocR.string.settings_gestures_title),
            subtitle = stringResource(LocR.string.settings_gestures_desc),
        )
        Spacer(Modifier.height(PhotidySpacing.xs))

        val directions = listOf(
            SwipeDirection.LEFT,
            SwipeDirection.RIGHT,
            SwipeDirection.UP,
            SwipeDirection.DOWN,
        )
        directions.forEachIndexed { index, direction ->
            GestureEditorRow(
                direction = direction,
                action = gestures.actionFor(direction),
                onActionSelected = { action -> onGestureSelected(direction, action) },
            )
            if (index != directions.lastIndex) {
                PhotidyDivider()
            }
        }

        val usesAlbum = directions.any { gestures.actionFor(it).requiresAlbum }
        if (usesAlbum) {
            Text(
                text = stringResource(LocR.string.settings_gestures_album_hint),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textTertiary,
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            PhotidyTextButton(
                text = stringResource(LocR.string.settings_gestures_reset),
                onClick = onResetGestures,
                tint = colors.accent,
            )
        }

        Spacer(Modifier.height(PhotidySpacing.sm))
        PhotidySectionHeader(title = stringResource(LocR.string.settings_gesture_demo_title))
        GestureDemoCard(
            bindings = gestures,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GestureEditorRow(
    direction: SwipeDirection,
    action: GestureAction,
    onActionSelected: (GestureAction) -> Unit,
) {
    val colors = Theme.colors
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        val actionColor = photidyActionColor(action, colors)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { expanded = !expanded }
                .padding(vertical = PhotidySpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(actionColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = directionIcon(direction),
                    contentDescription = null,
                    tint = actionColor,
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(Modifier.width(PhotidySpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(directionLabelRes(direction)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary,
                )
                Text(
                    text = stringResource(actionLabelRes(action)),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.textTertiary,
                modifier = Modifier.size(20.dp),
            )
        }
        AnimatedVisibility(visible = expanded) {
            FlowRow(
                modifier = Modifier.padding(bottom = PhotidySpacing.sm),
                horizontalArrangement = Arrangement.spacedBy(PhotidySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(PhotidySpacing.sm),
            ) {
                GestureAction.entries.forEach { candidate ->
                    PhotidyChip(
                        label = stringResource(actionLabelRes(candidate)),
                        selected = candidate == action,
                        onClick = {
                            onActionSelected(candidate)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

internal fun directionLabelRes(direction: SwipeDirection): Int = when (direction) {
    SwipeDirection.LEFT -> LocR.string.gesture_left
    SwipeDirection.RIGHT -> LocR.string.gesture_right
    SwipeDirection.UP -> LocR.string.gesture_up
    SwipeDirection.DOWN -> LocR.string.gesture_down
}

internal fun directionIcon(direction: SwipeDirection): ImageVector = when (direction) {
    SwipeDirection.LEFT -> Icons.AutoMirrored.Filled.KeyboardArrowLeft
    SwipeDirection.RIGHT -> Icons.AutoMirrored.Filled.KeyboardArrowRight
    SwipeDirection.UP -> Icons.Filled.KeyboardArrowUp
    SwipeDirection.DOWN -> Icons.Filled.KeyboardArrowDown
}

internal fun actionLabelRes(action: GestureAction): Int = when (action) {
    GestureAction.ADD_TO_DELETE_LIST -> LocR.string.organizer_action_delete
    GestureAction.KEEP -> LocR.string.organizer_action_keep
    GestureAction.FAVORITE -> LocR.string.organizer_action_favorite
    GestureAction.ADD_TO_ALBUM -> LocR.string.organizer_action_album
    GestureAction.SKIP -> LocR.string.organizer_action_skip
    GestureAction.NONE -> LocR.string.organizer_action_none
}
