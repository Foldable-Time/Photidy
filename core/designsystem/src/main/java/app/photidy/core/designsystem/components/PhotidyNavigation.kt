package app.photidy.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.theme.PhotidyTheme
import kotlin.math.roundToInt

/** One destination in the floating bottom bar. */
data class PhotidyTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

/**
 * Floating glass tab bar. The bar itself is a Haze glass surface (real blurred backdrop) and
 * the selected tab is a liquid droplet that trails, stretches and springs into place.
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
    val intensity = PhotidyTheme.effectIntensity
    val barShape = if (tokens.glass) CircleShape else RoundedCornerShape(tokens.smallCorner)
    val selectedIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val dragIndex = remember { mutableStateOf<Float?>(null) }
    var dragActive by remember { mutableStateOf(false) }
    // Set on release so the droplet settles toward the tab under the finger immediately,
    // without waiting for navigation to deliver the new route.
    var pendingIndex by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(currentRoute) { pendingIndex = null }
    val activeIndex = (pendingIndex ?: selectedIndex).coerceIn(0, items.lastIndex)

    PhotidySurface(
        modifier = modifier.fillMaxWidth(),
        shape = barShape,
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (tokens.glass) {
                        Modifier.pointerInput(items, selectedIndex) {
                            fun indexAt(x: Float, width: Int): Float =
                                ((x / width.coerceAtLeast(1)) * items.size - 0.5f)
                                    .coerceIn(0f, (items.size - 1).toFloat())
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    dragActive = true
                                    dragIndex.value = indexAt(offset.x, size.width)
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    val width = size.width.coerceAtLeast(1)
                                    val current = dragIndex.value
                                        ?: indexAt(change.position.x, width)
                                    val x = ((current + 0.5f) / items.size * width + dragAmount)
                                        .coerceIn(0f, width.toFloat())
                                    dragIndex.value = indexAt(x, width)
                                },
                                onDragEnd = {
                                    val idx = ((dragIndex.value ?: 0f) + 0.5f)
                                        .roundToInt()
                                        .coerceIn(0, items.size - 1)
                                    dragActive = false
                                    pendingIndex = idx
                                    if (idx != selectedIndex) onSelect(items[idx].route)
                                },
                                onDragCancel = { dragActive = false },
                            )
                        }
                    } else {
                        Modifier
                    },
                ),
        ) {
            LiquidDropletIndicator(
                itemCount = items.size,
                selectedIndex = activeIndex,
                modifier = Modifier.matchParentSize(),
                liquid = tokens.glass,
                animated = animations,
                dragIndex = dragIndex,
                dragActive = dragActive,
                highlightColor = Color.White.copy(alpha = if (colors.isDark) 0.20f else 0.70f),
                baseColor = colors.accentSoft,
                rimColor = Color.White.copy(alpha = if (colors.isDark) 0.18f else 0.68f),
                glowColor = if (tokens.glass) {
                    colors.accent.copy(alpha = 0.22f + 0.16f * intensity)
                } else {
                    Color.Black.copy(alpha = 0.10f)
                },
                horizontalInsetFraction = 0.04f,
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
                                onClick = {
                                    pendingIndex = null
                                    onSelect(item.route)
                                },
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
