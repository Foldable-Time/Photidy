package app.photidy.core.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Size
import app.photidy.core.model.PerceptualHash
import app.photidy.core.model.PhotoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Computes a 64-bit dHash from a tiny local thumbnail. Only relative brightness matters, so a
 * 9×8 grid is plenty; nothing is uploaded and no full-resolution bitmap is decoded.
 */
class PerceptualHasher(private val context: Context) {

    suspend fun hash(photo: PhotoItem): Long? = withContext(Dispatchers.Default) {
        val uri = photo.contentUri?.let(Uri::parse) ?: return@withContext null
        runCatching {
            val thumbnail = context.contentResolver.loadThumbnail(uri, THUMB_SIZE, null)
            val scaled = Bitmap.createScaledBitmap(
                thumbnail,
                PerceptualHash.GRID_WIDTH,
                PerceptualHash.GRID_HEIGHT,
                true,
            )
            try {
                val pixels = IntArray(PerceptualHash.GRID_WIDTH * PerceptualHash.GRID_HEIGHT)
                scaled.getPixels(
                    pixels,
                    0,
                    PerceptualHash.GRID_WIDTH,
                    0,
                    0,
                    PerceptualHash.GRID_WIDTH,
                    PerceptualHash.GRID_HEIGHT,
                )
                val luma = IntArray(pixels.size) { index ->
                    val pixel = pixels[index]
                    val red = (pixel shr 16) and 0xFF
                    val green = (pixel shr 8) and 0xFF
                    val blue = pixel and 0xFF
                    (red * 299 + green * 587 + blue * 114) / 1000
                }
                PerceptualHash.dHash(luma)
            } finally {
                if (scaled !== thumbnail) scaled.recycle()
                thumbnail.recycle()
            }
        }.getOrNull()
    }

    private companion object {
        val THUMB_SIZE = Size(64, 64)
    }
}
