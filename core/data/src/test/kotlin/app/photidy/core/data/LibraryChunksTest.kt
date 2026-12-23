package app.photidy.core.data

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
                "b" to PhotoState(decision = PhotoDecision.DELETE_CANDIDATE),
                "c" to PhotoState(favorite = true),
            ),
            undoStack = listOf(UndoEntry("a", PhotoState.Initial, 0)),
        )
    }

    @Test
    fun `split and merge round trip keeps session and photo states`() {
        val snapshot = sampleSnapshot()

        val chunks = splitSnapshot(snapshot)
        val merged = mergeChunks(chunks.session, chunks.review)

        assertEquals(snapshot.session, merged.session)
        assertEquals(snapshot.undoStack, merged.undoStack)
        assertEquals(snapshot.states, merged.states)
        assertEquals(setOf("a", "b", "c"), chunks.review.states.keys)
    }

    @Test
    fun `default state entries are omitted from the review chunk`() {
        val snapshot = LibrarySnapshot(states = mapOf("a" to PhotoState()))

        val chunks = splitSnapshot(snapshot)

        assertTrue(chunks.review.states.isEmpty())
        assertTrue(mergeChunks(chunks.session, chunks.review).states.isEmpty())
    }

    @Test
    fun `diff flags only the documents that changed`() {
        val base = sampleSnapshot()

        val movedCursor = base.copy(session = base.session?.copy(cursor = 1))
        val sessionDirty = diffSnapshot(base, movedCursor)
        assertTrue(sessionDirty.session)
        assertFalse(sessionDirty.review)

        val baseC = base.states.getValue("c")
        val reviewChanged = base.copy(
            states = base.states + ("c" to baseC.copy(decision = PhotoDecision.DELETE_CANDIDATE)),
        )
        val reviewDirty = diffSnapshot(base, reviewChanged)
        assertFalse(reviewDirty.session)
        assertTrue(reviewDirty.review)
    }

    @Test
    fun `removing a photo flags the review document`() {
        val base = sampleSnapshot()
        val removed = base.copy(states = base.states - "a")

        val dirty = diffSnapshot(base, removed)

        assertTrue(dirty.review)
        assertFalse(dirty.session)
    }

    @Test
    fun `session only snapshots still round trip after chunking`() {
        val snapshot = LibrarySnapshot(
            session = OrganizeSession("s", listOf("a"), cursor = 0, startedAt = 5L),
        )

        val chunks = splitSnapshot(snapshot)
        val merged = mergeChunks(chunks.session, chunks.review)

        assertEquals(snapshot, merged)
    }

    @Test
    fun `commit through a chunked store keeps undo state`() {
        val snapshot = SessionEngine.commit(sampleSnapshot(), GestureAction.KEEP)
        val chunks = splitSnapshot(snapshot)
        val merged = mergeChunks(chunks.session, chunks.review)

        assertEquals(snapshot.session?.cursor, merged.session?.cursor)
        assertEquals(snapshot.undoStack.size, merged.undoStack.size)
    }
}
