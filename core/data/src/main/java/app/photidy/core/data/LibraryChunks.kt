package app.photidy.core.data

import app.photidy.core.model.LibrarySnapshot
import app.photidy.core.model.OrganizeSession
import app.photidy.core.model.PhotoDecision
import app.photidy.core.model.PhotoState
import app.photidy.core.model.UndoEntry
import kotlinx.serialization.Serializable

/**
 * Storage format for [LibrarySnapshot], split into two documents so a swipe only rewrites the
 * tiny session document plus the changed review states.
 */
@Serializable
internal data class SessionChunk(
    val version: Int = 1,
    val session: OrganizeSession? = null,
    val undoStack: List<UndoEntry> = emptyList(),
)

@Serializable
internal data class ReviewPhotoState(
    val decision: PhotoDecision = PhotoDecision.UNREVIEWED,
    val favorite: Boolean = false,
    val albumOverrideId: String? = null,
) {
    val isDefault: Boolean
        get() = decision == PhotoDecision.UNREVIEWED && !favorite && albumOverrideId == null
}

@Serializable
internal data class ReviewStatesChunk(
    val states: Map<String, ReviewPhotoState> = emptyMap(),
)

internal data class SnapshotChunks(
    val session: SessionChunk,
    val review: ReviewStatesChunk,
)

internal data class SnapshotDirty(
    val session: Boolean,
    val review: Boolean,
)

internal fun PhotoState.reviewPart(): ReviewPhotoState =
    ReviewPhotoState(decision, favorite, albumOverrideId)

internal fun LibrarySnapshot.toSessionChunk(): SessionChunk =
    SessionChunk(version, session, undoStack)

internal fun LibrarySnapshot.toReviewChunk(): ReviewStatesChunk {
    if (states.isEmpty()) return ReviewStatesChunk()
    val map = LinkedHashMap<String, ReviewPhotoState>()
    states.forEach { (id, state) ->
        val part = state.reviewPart()
        if (!part.isDefault) map[id] = part
    }
    return ReviewStatesChunk(map)
}

internal fun splitSnapshot(snapshot: LibrarySnapshot): SnapshotChunks = SnapshotChunks(
    session = snapshot.toSessionChunk(),
    review = snapshot.toReviewChunk(),
)

internal fun mergeChunks(
    session: SessionChunk,
    review: ReviewStatesChunk,
): LibrarySnapshot {
    if (review.states.isEmpty()) {
        return LibrarySnapshot(
            version = session.version,
            session = session.session,
            undoStack = session.undoStack,
        )
    }
    val states = LinkedHashMap<String, PhotoState>(review.states.size)
    review.states.forEach { (id, reviewState) ->
        val state = PhotoState(
            decision = reviewState.decision,
            favorite = reviewState.favorite,
            albumOverrideId = reviewState.albumOverrideId,
        )
        if (state != PhotoState.Initial) states[id] = state
    }
    return LibrarySnapshot(
        version = session.version,
        states = states,
        session = session.session,
        undoStack = session.undoStack,
    )
}

internal fun diffSnapshot(old: LibrarySnapshot, new: LibrarySnapshot): SnapshotDirty {
    val sessionDirty =
        old.version != new.version || old.session != new.session || old.undoStack != new.undoStack
    if (old.states === new.states) return SnapshotDirty(sessionDirty, false)
    var reviewDirty = false
    for ((id, newState) in new.states) {
        val oldState = old.states[id] ?: PhotoState.Initial
        if (oldState.reviewPart() != newState.reviewPart()) {
            reviewDirty = true
            break
        }
    }
    if (!reviewDirty) {
        for ((id, oldState) in old.states) {
            if (id in new.states) continue
            if (!oldState.reviewPart().isDefault) {
                reviewDirty = true
                break
            }
        }
    }
    return SnapshotDirty(sessionDirty, reviewDirty)
}
