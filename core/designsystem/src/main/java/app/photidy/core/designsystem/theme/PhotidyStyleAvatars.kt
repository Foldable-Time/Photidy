package app.photidy.core.designsystem.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.photidy.core.designsystem.R
import app.photidy.core.model.VisualStyle

/**
 * CC0 avatar accents bundled for the anime-inspired themes. No attribution is required, but the
 * sources are recorded here for transparency (https://www.dicebear.com/licenses/):
 * - Doraemon: DiceBear "cats" style, seed "Dora".
 * - Detective Conan: DiceBear "jonna-kids" style, seed "Dora", navy background.
 */
@DrawableRes
fun photidyStyleAvatarRes(style: VisualStyle): Int? = when (style) {
    VisualStyle.DORAEMON -> R.drawable.photidy_avatar_doraemon
    VisualStyle.CONAN -> R.drawable.photidy_avatar_conan
    else -> null
}

/**
 * Circular theme avatar; emits nothing for styles without a bundled mascot so callers can place
 * it unconditionally in headers or previews.
 */
@Composable
fun PhotidyStyleAvatar(
    style: VisualStyle,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
) {
    val res = photidyStyleAvatarRes(style) ?: return
    Image(
        painter = painterResource(res),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape),
    )
}
