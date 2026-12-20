package app.photidy.core.data

import android.net.Uri
import app.photidy.core.model.Album
import app.photidy.core.model.AppSettings
import app.photidy.core.model.GestureAction
import app.photidy.core.model.LibrarySnapshot
import app.photidy.core.model.OrganizeSession
import app.photidy.core.model.PhotoDecision
import app.photidy.core.model.PhotoFilter
import app.photidy.core.model.PhotoItem
import app.photidy.core.model.PhotoState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PhotoRepositoryTest {

    private class FakeSnapshotStore(initial: LibrarySnapshot = LibrarySnapshot()) : SnapshotStore {
        private val state = MutableStateFlow(initial)
        override val snapshot: Flow<LibrarySnapshot> = state
        var flushCount: Int = 0
            private set
        val current: LibrarySnapshot
            get() = state.value

        override suspend fun update(transform: (LibrarySnapshot) -> LibrarySnapshot) {
            val current = state.value
            val next = transform(current)
            if (next != current) state.value = next
        }

        override fun flushAsync() {
            flushCount++
        }
    }

    private class FakeMediaLibrary(
        var access: Boolean = true,
        var fullAccess: Boolean = true,
        var library: DeviceLibrary = DeviceLibrary(),
    ) : MediaLibrary {
        var loads: Int = 0
            private set
        override fun hasAccess(): Boolean = access
        override fun hasFullAccess(): Boolean = fullAccess
        override fun registerMediaObserver(onChange: () -> Unit) = Unit
        override suspend fun load(
            limit: Int,
            onPage: ((DeviceLibrary) -> Unit)?,
        ): DeviceLibrary {
            loads++
            onPage?.invoke(library)
            return library
        }

        override suspend fun trashedSummary(): TrashSummary = TrashSummary()
    }

    private object FakeMediaEditor : MediaEditor {
        override fun deleteRequest(uris: List<Uri>): MediaRequest = MediaRequest.Unsupported
        override fun writeRequest(uris: List<Uri>): MediaRequest = MediaRequest.Unsupported
        override suspend fun moveToAlbum(uris: List<Uri>, relativePath: String): Int = 0
    }

    private fun TestScope.repositoryScope(): CoroutineScope =
        CoroutineScope(UnconfinedTestDispatcher(testScheduler) + Job())

    private fun photo(
        id: String,
        albumId: String = "bucket:1",
        capturedAt: Long = 1_000L,
    ) = PhotoItem(
        id = "media:$id",
        name = "$id.jpg",
        albumId = albumId,
        capturedAt = capturedAt,
        width = 100,
        height = 100,
        sizeBytes = 10L,
        contentUri = "content://media/external/images/media/$id",
    )

    @Test
    fun `excluded albums update catalog and albums without rescanning`() = runTest {
        val device = DeviceLibrary(
            photos = listOf(photo("a", "bucket:1"), photo("b", "bucket:2")),
            albums = listOf(
                Album(id = "bucket:1", title = "Camera", relativePath = "DCIM/Camera/", photoCount = 1),
                Album(id = "bucket:2", title = "Trips", relativePath = "Pictures/Trips/", photoCount = 1),
            ),
        )
        val media = FakeMediaLibrary(library = device)
        val settings = MutableStateFlow(AppSettings())
        val repository = PhotoRepository(
            store = FakeSnapshotStore(),
            mediaLibrary = media,
            mediaEditor = FakeMediaEditor,
            settings = settings,
            scope = repositoryScope(),
        )
        advanceUntilIdle()

        assertEquals(1, media.loads)
        assertEquals(listOf("media:a", "media:b"), repository.catalog.value.map { it.id })
        assertEquals(listOf("bucket:1", "bucket:2"), repository.allAlbums.value.map { it.id })

        settings.value = AppSettings(excludedAlbumIds = setOf("bucket:2"))
        advanceUntilIdle()

        assertEquals(listOf("media:a"), repository.catalog.value.map { it.id })
        assertEquals(listOf("bucket:1"), repository.albums.value.map { it.id })
        assertEquals(listOf("bucket:1", "bucket:2"), repository.allAlbums.value.map { it.id })
        assertEquals(1, media.loads)
    }

    @Test
    fun `access changes trigger a scan and revoked access clears the catalog`() = runTest {
        val media = FakeMediaLibrary(
            access = false,
            fullAccess = false,
            library = DeviceLibrary(photos = listOf(photo("a"))),
        )
        val repository = PhotoRepository(
            store = FakeSnapshotStore(),
            mediaLibrary = media,
            mediaEditor = FakeMediaEditor,
            settings = MutableStateFlow(AppSettings()),
            scope = repositoryScope(),
        )
        advanceUntilIdle()

        assertEquals(0, media.loads)
        assertFalse(repository.libraryState.value.hasAccess)

        media.access = true
        media.fullAccess = true
        repository.refreshIfAccessChanged()
        advanceUntilIdle()

        assertEquals(1, media.loads)
        assertTrue(repository.libraryState.value.hasAccess)
        assertEquals(listOf("media:a"), repository.catalog.value.map { it.id })

        repository.refreshIfAccessChanged()
        advanceUntilIdle()
        assertEquals(1, media.loads)

        media.access = false
        media.fullAccess = false
        repository.refreshIfAccessChanged()
        advanceUntilIdle()

        assertFalse(repository.libraryState.value.hasAccess)
        assertTrue(repository.catalog.value.isEmpty())
        assertTrue(repository.allAlbums.value.isEmpty())
    }

    @Test
    fun `starting a session flushes and commits and undoes review decisions`() = runTest {
        val media = FakeMediaLibrary(
            library = DeviceLibrary(
                photos = listOf(photo("a", capturedAt = 200L), photo("b", capturedAt = 100L)),
            ),
        )
        val store = FakeSnapshotStore()
        val repository = PhotoRepository(
            store = store,
            mediaLibrary = media,
            mediaEditor = FakeMediaEditor,
            settings = MutableStateFlow(AppSettings()),
            scope = repositoryScope(),
        )
        advanceUntilIdle()

        assertEquals(2, repository.startSession(PhotoFilter()))
        assertEquals(1, store.flushCount)
        assertEquals(listOf("media:a", "media:b"), store.current.session?.queue)

        repository.commitAction(GestureAction.KEEP)
        assertEquals(PhotoDecision.KEPT, store.current.states["media:a"]?.decision)
        assertEquals(1, store.current.session?.cursor)

        assertTrue(repository.undo())
        assertEquals(0, store.current.session?.cursor)
        assertNull(store.current.states["media:a"])
    }

    @Test
    fun `completeDeletion drops queued photos fixes cursor and flushes immediately`() = runTest {
        val store = FakeSnapshotStore(
            LibrarySnapshot(
                states = mapOf("media:b" to PhotoState(decision = PhotoDecision.KEPT)),
                session = OrganizeSession(
                    id = "session-1",
                    queue = listOf("media:a", "media:b", "media:c"),
                    cursor = 2,
                    startedAt = 1L,
                ),
            ),
        )
        val media = FakeMediaLibrary(
            library = DeviceLibrary(photos = listOf(photo("a"), photo("b"), photo("c"))),
        )
        val repository = PhotoRepository(
            store = store,
            mediaLibrary = media,
            mediaEditor = FakeMediaEditor,
            settings = MutableStateFlow(AppSettings()),
            scope = repositoryScope(),
        )
        advanceUntilIdle()
        val loadsBeforeDeletion = media.loads

        repository.completeDeletion(setOf("media:a"))
        advanceUntilIdle()

        val session = store.current.session!!
        assertEquals(listOf("media:b", "media:c"), session.queue)
        assertEquals(1, session.cursor)
        assertNull(store.current.states["media:a"])
        assertTrue(store.current.states.containsKey("media:b"))
        assertEquals(1, store.flushCount)
        assertEquals(loadsBeforeDeletion + 1, media.loads)
    }

    @Test
    fun `excluding an album trims the active session queue`() = runTest {
        val media = FakeMediaLibrary(
            library = DeviceLibrary(
                photos = listOf(photo("a", "bucket:1"), photo("b", "bucket:2")),
            ),
        )
        val store = FakeSnapshotStore(
            LibrarySnapshot(
                session = OrganizeSession(
                    id = "session-1",
                    queue = listOf("media:a", "media:b"),
                    cursor = 0,
                    startedAt = 1L,
                ),
            ),
        )
        val settings = MutableStateFlow(AppSettings())
        val repository = PhotoRepository(
            store = store,
            mediaLibrary = media,
            mediaEditor = FakeMediaEditor,
            settings = settings,
            scope = repositoryScope(),
        )
        advanceUntilIdle()
        assertEquals(listOf("media:a", "media:b"), store.current.session?.queue)

        settings.value = AppSettings(excludedAlbumIds = setOf("bucket:2"))
        advanceUntilIdle()

        assertEquals(listOf("media:a"), store.current.session?.queue)
        assertEquals(listOf("media:a"), repository.catalog.value.map { it.id })
    }

    @Test
    fun `scanning drops photos missing from the device from the session`() = runTest {
        val store = FakeSnapshotStore(
            LibrarySnapshot(
                session = OrganizeSession(
                    id = "session-1",
                    queue = listOf("media:a", "media:b", "media:c"),
                    cursor = 2,
                    startedAt = 1L,
                ),
            ),
        )
        val media = FakeMediaLibrary(
            library = DeviceLibrary(photos = listOf(photo("a"), photo("b"), photo("c"))),
        )
        val repository = PhotoRepository(
            store = store,
            mediaLibrary = media,
            mediaEditor = FakeMediaEditor,
            settings = MutableStateFlow(AppSettings()),
            scope = repositoryScope(),
        )
        advanceUntilIdle()

        media.library = DeviceLibrary(photos = listOf(photo("a"), photo("c")))
        repository.refreshDeviceLibrary()
        advanceUntilIdle()

        assertEquals(listOf("media:a", "media:c"), store.current.session?.queue)
        assertEquals(1, store.current.session?.cursor)
    }
}
