package app.photidy.core.data

import app.photidy.core.model.AiModelTier
import app.photidy.core.model.AiTag
import app.photidy.core.model.GestureAction
import app.photidy.core.model.LibrarySnapshot
import app.photidy.core.model.OrganizeSession
import app.photidy.core.model.PhotoDecision
import app.photidy.core.model.PhotoFilter
import app.photidy.core.model.PhotoState
import app.photidy.core.model.SessionEngine
import app.photidy.core.model.UndoEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryChunksTest {

    private fun sampleSnapshot(): LibrarySnapshot {
        val started = SessionEngine.startSession(
            LibrarySnapshot(),
            listOf("a", "b", "c"),
            PhotoFilter(),
            now = 1_000L,
        )
        return started.copy(
            states = mapOf(
                "a" to PhotoState(
                    decision = PhotoDecision.KEPT,
                    favorite = true,
                    albumOverrideId = "bucket:1",
                ),
                "b" to PhotoState(
                    aiTags = listOf(AiTag.entries.first()),
                    aiAnalyzed = true,
                    aiModelTier = AiModelTier.BALANCED,
                    aiTagVersion = 2,
                    perceptualHash = 123L,
                ),
                "c" to PhotoState(perceptualHash = 456L),
            ),
            undoStack = listOf(UndoEntry("a", PhotoState.Initial, 0)),
        )
    }

    @Test
    fun `split and merge round trip keeps session and photo states`() {
        val snapshot = sampleSnapshot()

        val chunks = splitSnapshot(snapshot)
        val merged = mergeChunks(chunks.session, chunks.review, chunks.analysis)

        assertEquals(snapshot.session, merged.session)
        assertEquals(snapshot.undoStack, merged.undoStack)
        assertEquals(snapshot.states, merged.states)
        assertEquals(setOf("a"), chunks.review.states.keys)
        assertEquals(setOf("b", "c"), chunks.analysis.states.keys)
    }

    @Test
    fun `default state entries are omitted from both chunks`() {
        val snapshot = LibrarySnapshot(states = mapOf("a" to PhotoState()))

        val chunks = splitSnapshot(snapshot)

        assertTrue(chunks.review.states.isEmpty())
        assertTrue(chunks.analysis.states.isEmpty())
        assertTrue(mergeChunks(chunks.session, chunks.review, chunks.analysis).states.isEmpty())
    }

    @Test
    fun `diff flags only the documents that changed`() {
        val base = sampleSnapshot()

        val movedCursor = base.copy(session = base.session?.copy(cursor = 1))
        val sessionDirty = diffSnapshot(base, movedCursor)
        assertTrue(sessionDirty.session)
        assertFalse(sessionDirty.review)
        assertFalse(sessionDirty.analysis)

        val baseC = base.states.getValue("c")
        val reviewChanged = base.copy(
            states = base.states + ("c" to baseC.copy(decision = PhotoDecision.DELETE_CANDIDATE)),
        )
        val reviewDirty = diffSnapshot(base, reviewChanged)
        assertFalse(reviewDirty.session)
        assertTrue(reviewDirty.review)
        assertFalse(reviewDirty.analysis)

        val analysisChanged = base.copy(
            states = base.states + ("d" to PhotoState(perceptualHash = 999L)),
        )
        val analysisDirty = diffSnapshot(base, analysisChanged)
        assertFalse(analysisDirty.session)
        assertFalse(analysisDirty.review)
        assertTrue(analysisDirty.analysis)
    }

    @Test
    fun `removing a photo flags the chunks that held its fields`() {
        val base = sampleSnapshot()
        val removed = base.copy(states = base.states - "a")

        val dirty = diffSnapshot(base, removed)

        assertTrue(dirty.review)
        assertFalse(dirty.analysis)
        assertFalse(dirty.session)
    }

    @Test
    fun `session only snapshots still round trip after chunking`() {
        val snapshot = LibrarySnapshot(
            session = OrganizeSession("s", listOf("a"), cursor = 0, startedAt = 5L),
        )

        val chunks = splitSnapshot(snapshot)
        val merged = mergeChunks(chunks.session, chunks.review, chunks.analysis)

        assertEquals(snapshot, merged)
    }
}
