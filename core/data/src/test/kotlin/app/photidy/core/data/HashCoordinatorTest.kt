package app.photidy.core.data

import app.photidy.core.model.AppSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HashCoordinatorTest {

    @Test
    fun `hashing starts on demand and only processes new photos`() = runTest {
        val media = TestMediaLibrary(
            library = DeviceLibrary(
                photos = listOf(
                    testPhoto("a"),
                    testPhoto("b"),
                    testPhoto("clip", isVideo = true),
                ),
            ),
        )
        val store = TestSnapshotStore()
        val scope = testRepositoryScope()
        val repository = PhotoRepository(
            store = store,
            mediaLibrary = media,
            mediaEditor = TestMediaEditor,
            settings = MutableStateFlow(AppSettings()),
            scope = scope,
        )
        advanceUntilIdle()

        val hashed = mutableListOf<String>()
        val coordinator = HashCoordinator(
            photoRepository = repository,
            hasher = { photo ->
                hashed += photo.id
                photo.id.length.toLong()
            },
            scope = scope,
            dispatcher = UnconfinedTestDispatcher(testScheduler),
        )
        advanceUntilIdle()
        assertTrue(hashed.isEmpty())

        coordinator.ensureStarted()
        advanceUntilIdle()
        assertEquals(listOf("media:a", "media:b"), hashed)
        assertEquals(2, store.current.states.values.count { it.perceptualHash != null })

        // Review decisions change the snapshot but must not trigger re-hashing.
        repository.markForDeletion("media:a")
        advanceUntilIdle()
        assertEquals(listOf("media:a", "media:b"), hashed)

        // New device photos are hashed incrementally.
        media.library = DeviceLibrary(
            photos = listOf(testPhoto("a"), testPhoto("b"), testPhoto("c")),
        )
        repository.refreshDeviceLibrary()
        advanceUntilIdle()
        assertEquals(listOf("media:a", "media:b", "media:c"), hashed)

        coordinator.ensureStarted()
        advanceUntilIdle()
        assertEquals(3, hashed.size)
    }
}
