package app.photidy.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
 * Floating glass tab bar with a single droplet indicator that glides between destinations.
 * Glass styles stretch and spring the droplet and add a bright sheen; flat styles get a
 * simple, crisp highlight.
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
    val animations = PhotidyTheme.animationsEnabled
    val barShape = if (tokens.glass) CircleShape else RoundedCornerShape(tokens.smallCorner)

    PhotidySurface(
        modifier = modifier.fillMaxWidth(),
        shape = barShape,
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val itemWidth = maxWidth / items.size
            val selectedIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
            val inset = 2.dp
            val targetOffset = itemWidth * selectedIndex + inset
            val offsetX by animateDpAsState(
                targetValue = targetOffset,
                animationSpec = if (animations && tokens.glass) {
                    spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
                } else {
                    tween(durationMillis = if (animations) 200 else 0)
                },
                label = "tab-offset",
            )
            val stretch = remember { Animatable(1f) }
            LaunchedEffect(selectedIndex) {
                if (!animations || !tokens.glass) {
                    stretch.snapTo(1f)
                    return@LaunchedEffect
                }
                stretch.snapTo(1f)
                stretch.animateTo(1.14f, tween(durationMillis = 90))
                stretch.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium))
            }

            Box(
                modifier = Modifier
                    .offset(x = offsetX)
                    .width((itemWidth - inset * 2).coerceAtLeast(0.dp))
                    .height(54.dp)
                    .graphicsLayer {
                        scaleX = stretch.value
                        scaleY = 1f - (stretch.value - 1f) * 0.28f
                    }
                    .then(
                        if (tokens.glass) {
                            Modifier.shadow(
                                elevation = 4.dp,
                                shape = CircleShape,
                                ambientColor = colors.accent.copy(alpha = 0.30f),
                                spotColor = colors.accent.copy(alpha = 0.24f),
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(CircleShape)
                    .background(
                        brush = if (tokens.glass) {
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (colors.isDark) 0.15f else 0.55f),
                                    colors.accentSoft.copy(alpha = 0.92f),
                                    colors.accentSoft.copy(alpha = 0.72f),
                                ),
                            )
                        } else {
                            Brush.verticalGradient(listOf(colors.accentSoft, colors.accentSoft))
                        },
                        shape = CircleShape,
                    )
                    .border(
                        width = if (tokens.glass) 1.dp else 0.dp,
                        color = Color.White.copy(alpha = if (colors.isDark) 0.16f else 0.62f),
                        shape = CircleShape,
                    ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val selected = item.route == currentRoute
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) colors.accent else colors.textTertiary,
                        animationSpec = tween(durationMillis = if (animations) 200 else 0),
                        label = "tab-content",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.08f else 1f,
                        animationSpec = tween(durationMillis = if (animations) 200 else 0),
                        label = "tab-icon",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .clip(CircleShape)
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
                            modifier = Modifier
                                .padding(bottom = 2.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                },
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
}
