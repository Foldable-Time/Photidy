package app.photidy.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.theme.PhotidyTheme

/** One destination in the floating bottom bar. */
data class PhotidyTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

/**
 * Floating bottom tab bar. Selection is a plain tinted pill that switches instantly — no
 * sliding droplet, no spring, no per-frame work.
 */
@Composable
fun PhotidyBottomBar(
    items: List<PhotidyTabItem>,
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val colors = PhotidyTheme.colors
    val tokens = PhotidyTheme.style
    val barShape = if (tokens.glass) CircleShape else RoundedCornerShape(tokens.smallCorner)
    val itemShape = if (tokens.glass) CircleShape else RoundedCornerShape(tokens.smallCorner)

    PhotidySurface(
        modifier = modifier.fillMaxWidth(),
        shape = barShape,
        contentPadding = PaddingValues(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val selected = item.route == currentRoute
                val contentColor = if (selected) colors.accent else colors.textTertiary
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 54.dp)
                        .clip(itemShape)
                        .background(
                            color = if (selected) colors.accentSoft else Color.Transparent,
                            shape = itemShape,
                        )
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onSelect(item.route) },
                        )
                        .padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
