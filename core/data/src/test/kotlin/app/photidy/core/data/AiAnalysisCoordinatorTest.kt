package app.photidy.core.data

import app.photidy.core.model.AiModelTier
import app.photidy.core.model.AiTag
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
class AiAnalysisCoordinatorTest {

    @Test
    fun `analysis follows catalog changes and stops when disabled`() = runTest {
        val media = TestMediaLibrary(
            library = DeviceLibrary(photos = listOf(testPhoto("a"), testPhoto("b"))),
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

        val analyzed = mutableListOf<String>()
        val settings = MutableStateFlow(AppSettings(aiRecognitionEnabled = true))
        val modelState = MutableStateFlow<AiModelState>(AiModelState.Ready(AiModelTier.BALANCED))
        AiAnalysisCoordinator(
            photoRepository = repository,
            settings = settings,
            modelState = modelState,
            modelAvailability = { true },
            aiTagger = { photo ->
                analyzed += photo.id
                listOf(AiTag.entries.first())
            },
            scope = scope,
            dispatcher = UnconfinedTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        assertEquals(listOf("media:a", "media:b"), analyzed)
        assertTrue(
            store.current.states.values.all {
                it.aiAnalyzed &&
                    it.aiModelTier == AiModelTier.BALANCED &&
                    it.aiTags.isNotEmpty()
            },
        )

        // A review decision must not re-analyze the library.
        repository.markForDeletion("media:a")
        advanceUntilIdle()
        assertEquals(2, analyzed.size)

        // Only newly discovered photos are analyzed.
        media.library = DeviceLibrary(
            photos = listOf(testPhoto("a"), testPhoto("b"), testPhoto("c")),
        )
        repository.refreshDeviceLibrary()
        advanceUntilIdle()
        assertEquals(listOf("media:a", "media:b", "media:c"), analyzed)

        // Turning AI off stops analysis for new photos.
        settings.value = AppSettings(aiRecognitionEnabled = false)
        advanceUntilIdle()
        media.library = DeviceLibrary(
            photos = listOf(testPhoto("a"), testPhoto("b"), testPhoto("c"), testPhoto("d")),
        )
        repository.refreshDeviceLibrary()
        advanceUntilIdle()
        assertEquals(3, analyzed.size)
    }
}
