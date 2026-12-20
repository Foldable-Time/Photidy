package app.photidy.core.data

import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import app.photidy.core.model.Album
import app.photidy.core.model.PhotoItem
import app.photidy.core.platform.PhotoAccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** One MediaStore row, detached from the cursor so the mapping stays testable. */
data class DeviceMediaRow(
    val mediaId: Long,
    val displayName: String?,
    val mimeType: String?,
    val capturedAt: Long,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
    val isVideo: Boolean,
    val durationSeconds: Int?,
    val bucketId: Long,
    val bucketName: String?,
    val contentUri: String,
    val relativePath: String? = null,
)

data class DeviceLibrary(
    val photos: List<PhotoItem> = emptyList(),
    val albums: List<Album> = emptyList(),
)

/** Deleted media still sitting in Android's trash, with the soonest removal time. */
data class TrashSummary(
    val count: Int = 0,
    val earliestExpiryMillis: Long = 0L,
)

const val UNKNOWN_ALBUM_ID = "bucket:unknown"

/** Read-only device photo library operations, abstracted so the repository stays testable. */
interface MediaLibrary {

    fun hasAccess(): Boolean

    fun hasFullAccess(): Boolean

    /** Registers a listener for external media changes. Implementations may ignore this. */
    fun registerMediaObserver(onChange: () -> Unit)

    suspend fun load(
        limit: Int = MediaLibrary.MAX_PHOTOS,
        onPage: ((DeviceLibrary) -> Unit)? = null,
    ): DeviceLibrary

    suspend fun trashedSummary(): TrashSummary

    companion object {
        /** Rows published per page while a large device library is scanned. */
        const val PAGE_SIZE = 600

        /** After the first page, publish another partial catalog every N rows. */
        const val PUBLISH_EVERY = 2_400
        const val MAX_PHOTOS = 20_000
        const val MAX_ALBUMS = 200
    }
}

/** Queries the device photo library read-only through MediaStore. */
class AndroidMediaLibrary(private val context: Context) : MediaLibrary {

    override fun hasAccess(): Boolean = PhotoAccess.hasAnyAccess(context)

    override fun hasFullAccess(): Boolean = PhotoAccess.hasFullAccess(context)

    override fun registerMediaObserver(onChange: () -> Unit) {
        val callback = onChange
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                callback()
            }
        }
        runCatching {
            context.contentResolver.registerContentObserver(
                MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL),
                true,
                observer,
            )
        }
    }

    override suspend fun load(
        limit: Int,
        onPage: ((DeviceLibrary) -> Unit)?,
    ): DeviceLibrary = withContext(Dispatchers.IO) {
        if (!hasAccess()) return@withContext DeviceLibrary()
        val rows = ArrayList<DeviceMediaRow>(minOf(limit, MediaLibrary.PAGE_SIZE))
        runCatching {
            queryRows(limit) { row ->
                rows += row
                // The first page shows up quickly; later pages publish less often so a large
                // library is not sorted and mapped over and over while scanning.
                if (onPage != null) {
                    val count = rows.size
                    if (
                        count == MediaLibrary.PAGE_SIZE ||
                        (count > MediaLibrary.PAGE_SIZE && count % MediaLibrary.PUBLISH_EVERY == 0)
                    ) {
                        onPage(buildDeviceLibrary(rows, limit))
                    }
                }
            }
        }
        buildDeviceLibrary(rows, limit)
    }

    /**
     * Counts media in Android's own trash and returns the soonest expiry. Only available on
     * Android 11+, where system-confirmed deletion started moving files to the trash.
     */
    override suspend fun trashedSummary(): TrashSummary = withContext(Dispatchers.IO) {
        if (!hasAccess() || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return@withContext TrashSummary()
        }
        runCatching {
            val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
            val projection = arrayOf(MediaStore.MediaColumns.DATE_EXPIRES)
            val selection = "${MediaStore.MediaColumns.IS_TRASHED} = 1"
            context.contentResolver.query(collection, projection, selection, null, null)
                ?.use { cursor ->
                    val expiresColumn = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_EXPIRES)
                    var count = 0
                    var soonest = Long.MAX_VALUE
                    while (cursor.moveToNext()) {
                        count++
                        if (expiresColumn >= 0 && !cursor.isNull(expiresColumn)) {
                            // MediaStore reports this column in seconds.
                            val expires = cursor.getLong(expiresColumn) * 1_000L
                            if (expires in 1 until soonest) soonest = expires
                        }
                    }
                    TrashSummary(
                        count = count,
                        earliestExpiryMillis = if (soonest == Long.MAX_VALUE) 0L else soonest,
                    )
                } ?: TrashSummary()
        }.getOrElse { TrashSummary() }
    }

    private fun queryRows(limit: Int, onRow: (DeviceMediaRow) -> Unit) {
        val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns.DATE_TAKEN,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.WIDTH,
            MediaStore.MediaColumns.HEIGHT,
            MediaStore.MediaColumns.SIZE,
            MediaStore.Files.FileColumns.MEDIA_TYPE,
            MediaStore.MediaColumns.BUCKET_ID,
            MediaStore.MediaColumns.BUCKET_DISPLAY_NAME,
            MediaStore.MediaColumns.RELATIVE_PATH,
            MediaStore.Video.VideoColumns.DURATION,
        )
        val selection = "${MediaStore.Files.FileColumns.MEDIA_TYPE} IN (?, ?)"
        val args = arrayOf(
            MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString(),
            MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString(),
        )
        val order = "${MediaStore.MediaColumns.DATE_TAKEN} DESC, " +
            "${MediaStore.MediaColumns.DATE_ADDED} DESC"

        context.contentResolver.query(
            collection,
            projection,
            selection,
            args,
            order,
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameColumn = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
            val mimeColumn = cursor.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE)
            val takenColumn = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_TAKEN)
            val addedColumn = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_ADDED)
            val widthColumn = cursor.getColumnIndex(MediaStore.MediaColumns.WIDTH)
            val heightColumn = cursor.getColumnIndex(MediaStore.MediaColumns.HEIGHT)
            val sizeColumn = cursor.getColumnIndex(MediaStore.MediaColumns.SIZE)
            val typeColumn = cursor.getColumnIndex(MediaStore.Files.FileColumns.MEDIA_TYPE)
            val bucketColumn = cursor.getColumnIndex(MediaStore.MediaColumns.BUCKET_ID)
            val bucketNameColumn = cursor.getColumnIndex(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME)
            val relativePathColumn = cursor.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)
            val durationColumn = cursor.getColumnIndex(MediaStore.Video.VideoColumns.DURATION)

            var count = 0
            while (cursor.moveToNext() && count < limit) {
                val mediaId = cursor.getLong(idColumn)
                val mediaType = if (typeColumn >= 0) cursor.getInt(typeColumn) else 0
                val mime = mimeColumn.takeIf { it >= 0 }?.let(cursor::getStringOrNull)
                val isVideo = mediaType == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO ||
                    mime?.startsWith("video/") == true
                val takenAt = if (takenColumn >= 0) cursor.getLong(takenColumn) else 0L
                val addedAt = if (addedColumn >= 0) cursor.getLong(addedColumn) else 0L
                val durationMillis = if (isVideo && durationColumn >= 0) {
                    cursor.getLong(durationColumn)
                } else {
                    0L
                }
                onRow(
                    DeviceMediaRow(
                        mediaId = mediaId,
                        displayName = nameColumn.takeIf { it >= 0 }?.let(cursor::getStringOrNull),
                        mimeType = mime,
                        capturedAt = if (takenAt > 0L) takenAt else addedAt * 1_000L,
                        width = if (widthColumn >= 0) cursor.getInt(widthColumn) else 0,
                        height = if (heightColumn >= 0) cursor.getInt(heightColumn) else 0,
                        sizeBytes = if (sizeColumn >= 0) cursor.getLong(sizeColumn) else 0L,
                        isVideo = isVideo,
                        durationSeconds = if (isVideo && durationMillis > 0L) {
                            (durationMillis / 1_000L).toInt()
                        } else {
                            null
                        },
                        bucketId = if (bucketColumn >= 0) cursor.getLong(bucketColumn) else 0L,
                        bucketName = bucketNameColumn.takeIf { it >= 0 }
                            ?.let(cursor::getStringOrNull),
                        contentUri = ContentUris.withAppendedId(
                            // Delete/write requests only accept the typed media collections.
                            mediaCollection(isVideo),
                            mediaId,
                        ).toString(),
                        relativePath = relativePathColumn.takeIf { it >= 0 }
                            ?.let(cursor::getStringOrNull),
                    ),
                )
                count++
            }
        }
    }
}

private fun mediaCollection(isVideo: Boolean): Uri = if (isVideo) {
    MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
} else {
    MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
}

private fun Cursor.getStringOrNull(index: Int): String? =
    if (isNull(index)) null else getString(index)

/** Maps raw rows into the model layer. Pure so it can be unit-tested without Android. */
fun buildDeviceLibrary(rows: List<DeviceMediaRow>, limit: Int = MediaLibrary.MAX_PHOTOS): DeviceLibrary {
    if (rows.isEmpty()) return DeviceLibrary()
    // MediaStore already returns rows by capture time; skip the sort when it is still ordered.
    val included = if (rows.size <= limit && rows.isSortedByCapturedDesc()) {
        rows
    } else {
        rows.sortedByDescending { it.capturedAt }.take(limit)
    }

    val photos = ArrayList<PhotoItem>(included.size)
    val albumAccumulators = LinkedHashMap<Long, AlbumAccumulator>()
    included.forEach { row ->
        photos += PhotoItem(
            id = "media:${row.mediaId}",
            name = row.displayName?.takeIf { it.isNotBlank() } ?: "Media ${row.mediaId}",
            albumId = albumIdOf(row.bucketId),
            capturedAt = row.capturedAt,
            width = row.width,
            height = row.height,
            sizeBytes = row.sizeBytes,
            isVideo = row.isVideo,
            durationSeconds = if (row.isVideo) row.durationSeconds else null,
            contentUri = row.contentUri,
            albumTitle = row.bucketName,
        )
        val accumulator = albumAccumulators.getOrPut(row.bucketId) { AlbumAccumulator() }
        accumulator.count++
        if (accumulator.title == null) accumulator.title = row.bucketName
        if (accumulator.relativePath == null) accumulator.relativePath = row.relativePath
    }

    val albums = albumAccumulators.entries
        .sortedByDescending { it.value.count }
        .take(MediaLibrary.MAX_ALBUMS)
        .map { (bucketId, accumulator) ->
            Album(
                id = albumIdOf(bucketId),
                title = accumulator.title,
                relativePath = accumulator.relativePath,
                photoCount = accumulator.count,
            )
        }

    return DeviceLibrary(photos = photos, albums = albums)
}

/** Keeps only the albums the user wants Photidy to tidy. */
fun filterDeviceLibrary(
    library: DeviceLibrary,
    excludedAlbumIds: Set<String>,
): DeviceLibrary {
    if (excludedAlbumIds.isEmpty() || (library.photos.isEmpty() && library.albums.isEmpty())) {
        return library
    }
    val photos = library.photos.filter { it.albumId !in excludedAlbumIds }
    val albums = library.albums.filter { it.id !in excludedAlbumIds }
    if (photos.size == library.photos.size && albums.size == library.albums.size) {
        return library
    }
    return DeviceLibrary(photos = photos, albums = albums)
}

private class AlbumAccumulator {
    var count: Int = 0
    var title: String? = null
    var relativePath: String? = null
}

private fun List<DeviceMediaRow>.isSortedByCapturedDesc(): Boolean {
    for (index in 1 until size) {
        if (this[index - 1].capturedAt < this[index].capturedAt) return false
    }
    return true
}

fun albumIdOf(bucketId: Long): String =
    if (bucketId == 0L) UNKNOWN_ALBUM_ID else "bucket:$bucketId"
