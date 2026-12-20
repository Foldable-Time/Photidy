package app.photidy.core.designsystem.artwork

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import app.photidy.core.model.PhotoItem
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlin.math.roundToInt

/** Full-screen preview is capped at twice the screen size so huge originals stay affordable. */
private const val FULL_SCREEN_SCALE = 2

/**
 * Unified photo rendering: real media is decoded by Coil (video shows its first frame),
 * while procedural artwork previews keep using the offline [PhotoArtwork] painter.
 *
 * Grid thumbnails leave the request size undefined so Coil resolves it from the composable's
 * layout constraints; full-screen previews are capped at twice the screen size.
 */
@Composable
fun PhotoImage(
    photo: PhotoItem,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
    /** Grids pass true so Coil decodes the actual tile size instead of a full-resolution photo. */
    thumbnail: Boolean = false,
) {
    val uri = photo.contentUri
    if (uri.isNullOrBlank()) {
        PhotoArtwork(
            photo = photo,
            modifier = modifier,
            contentDescription = contentDescription,
        )
        return
    }

    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenCap = remember(
        configuration.screenWidthDp,
        configuration.screenHeightDp,
        density,
    ) {
        val width = with(density) {
            (configuration.screenWidthDp.dp.toPx() * FULL_SCREEN_SCALE).roundToInt()
        }
        val height = with(density) {
            (configuration.screenHeightDp.dp.toPx() * FULL_SCREEN_SCALE).roundToInt()
        }
        width.coerceAtLeast(1) to height.coerceAtLeast(1)
    }
    // Keep the same request object across recompositions so Coil can reuse cached work
    // and the grid does not pay for a crossfade layer on every tile.
    val request = remember(uri, thumbnail, context, screenCap) {
        ImageRequest.Builder(context)
            .data(Uri.parse(uri))
            .apply {
                if (!thumbnail) {
                    size(screenCap.first, screenCap.second)
                }
            }
            .crossfade(!thumbnail)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        alignment = alignment,
    )
}
