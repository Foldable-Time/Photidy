package app.photidy.core.data

import android.net.Uri
import app.photidy.core.model.LibrarySnapshot
import app.photidy.core.model.PhotoItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher

internal class TestSnapshotStore(initial: LibrarySnapshot = LibrarySnapshot()) : SnapshotStore {
    private val state = MutableStateFlow(initial)
    override val snapshot: Flow<LibrarySnapshot> = state
    val current: LibrarySnapshot
        get() = state.value

    override suspend fun update(transform: (LibrarySnapshot) -> LibrarySnapshot) {
        val current = state.value
        val next = transform(current)
        if (next != current) state.value = next
    }

    override fun flushAsync() = Unit
}

internal class TestMediaLibrary(
    var access: Boolean = true,
    var fullAccess: Boolean = true,
    var library: DeviceLibrary = DeviceLibrary(),
) : MediaLibrary {
    override fun hasAccess(): Boolean = access
    override fun hasFullAccess(): Boolean = fullAccess
    override fun registerMediaObserver(onChange: () -> Unit) = Unit
    override suspend fun load(
        limit: Int,
        onPage: ((DeviceLibrary) -> Unit)?,
    ): DeviceLibrary {
        onPage?.invoke(library)
        return library
    }

    override suspend fun trashedSummary(): TrashSummary = TrashSummary()
}

internal object TestMediaEditor : MediaEditor {
    override fun deleteRequest(uris: List<Uri>): MediaRequest = MediaRequest.Unsupported
    override fun writeRequest(uris: List<Uri>): MediaRequest = MediaRequest.Unsupported
    override suspend fun moveToAlbum(uris: List<Uri>, relativePath: String): Int = 0
}

internal fun testPhoto(
    id: String,
    albumId: String = "bucket:1",
    isVideo: Boolean = false,
) = PhotoItem(
    id = "media:$id",
    name = "$id.jpg",
    albumId = albumId,
    capturedAt = 1_000L,
    width = 100,
    height = 100,
    sizeBytes = 10L,
    isVideo = isVideo,
    contentUri = "content://media/external/images/media/$id",
)

@OptIn(ExperimentalCoroutinesApi::class)
internal fun TestScope.testRepositoryScope(): CoroutineScope =
    CoroutineScope(UnconfinedTestDispatcher(testScheduler) + Job())
