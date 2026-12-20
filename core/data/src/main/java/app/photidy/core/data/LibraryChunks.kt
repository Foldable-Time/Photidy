package app.photidy.core.data

import app.photidy.core.model.AiModelTier
import app.photidy.core.model.AiTag
import app.photidy.core.model.LibrarySnapshot
import app.photidy.core.model.OrganizeSession
import app.photidy.core.model.PhotoDecision
import app.photidy.core.model.PhotoState
import app.photidy.core.model.UndoEntry
import kotlinx.serialization.Serializable

/**
 * Storage format for [LibrarySnapshot], split into three documents so a swipe only rewrites the
 * tiny session document plus the changed review states, while AI labels and perceptual hashes
 * live in their own slowly updated document.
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
internal data class AnalysisPhotoState(
    val aiTags: List<AiTag> = emptyList(),
    val aiAnalyzed: Boolean = false,
    val aiModelTier: AiModelTier? = null,
    val aiTagVersion: Int = 0,
    val perceptualHash: Long? = null,
) {
    val isDefault: Boolean
        get() = aiTags.isEmpty() && !aiAnalyzed && aiModelTier == null &&
            aiTagVersion == 0 && perceptualHash == null
}

@Serializable
internal data class ReviewStatesChunk(
    val states: Map<String, ReviewPhotoState> = emptyMap(),
)

@Serializable
internal data class AnalysisStatesChunk(
    val states: Map<String, AnalysisPhotoState> = emptyMap(),
)

internal data class SnapshotChunks(
    val session: SessionChunk,
    val review: ReviewStatesChunk,
    val analysis: AnalysisStatesChunk,
)

internal data class SnapshotDirty(
    val session: Boolean,
    val review: Boolean,
    val analysis: Boolean,
)

internal fun PhotoState.reviewPart(): ReviewPhotoState =
    ReviewPhotoState(decision, favorite, albumOverrideId)

internal fun PhotoState.analysisPart(): AnalysisPhotoState =
    AnalysisPhotoState(aiTags, aiAnalyzed, aiModelTier, aiTagVersion, perceptualHash)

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

internal fun LibrarySnapshot.toAnalysisChunk(): AnalysisStatesChunk {
    if (states.isEmpty()) return AnalysisStatesChunk()
    val map = LinkedHashMap<String, AnalysisPhotoState>()
    states.forEach { (id, state) ->
        val part = state.analysisPart()
        if (!part.isDefault) map[id] = part
    }
    return AnalysisStatesChunk(map)
}

internal fun splitSnapshot(snapshot: LibrarySnapshot): SnapshotChunks = SnapshotChunks(
    session = snapshot.toSessionChunk(),
    review = snapshot.toReviewChunk(),
    analysis = snapshot.toAnalysisChunk(),
)

internal fun mergeChunks(
    session: SessionChunk,
    review: ReviewStatesChunk,
    analysis: AnalysisStatesChunk,
): LibrarySnapshot {
    if (review.states.isEmpty() && analysis.states.isEmpty()) {
        return LibrarySnapshot(
            version = session.version,
            session = session.session,
            undoStack = session.undoStack,
        )
    }
    val ids = LinkedHashSet<String>(review.states.size + analysis.states.size)
    ids += review.states.keys
    ids += analysis.states.keys
    val states = LinkedHashMap<String, PhotoState>(ids.size)
    ids.forEach { id ->
        val reviewState = review.states[id] ?: ReviewPhotoState()
        val analysisState = analysis.states[id] ?: AnalysisPhotoState()
        val state = PhotoState(
            decision = reviewState.decision,
            favorite = reviewState.favorite,
            albumOverrideId = reviewState.albumOverrideId,
            aiTags = analysisState.aiTags,
            aiAnalyzed = analysisState.aiAnalyzed,
            aiModelTier = analysisState.aiModelTier,
            aiTagVersion = analysisState.aiTagVersion,
            perceptualHash = analysisState.perceptualHash,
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
    if (old.states === new.states) return SnapshotDirty(sessionDirty, false, false)
    var reviewDirty = false
    var analysisDirty = false
    for ((id, newState) in new.states) {
        val oldState = old.states[id] ?: PhotoState.Initial
        if (!reviewDirty && oldState.reviewPart() != newState.reviewPart()) reviewDirty = true
        if (!analysisDirty && oldState.analysisPart() != newState.analysisPart()) {
            analysisDirty = true
        }
        if (reviewDirty && analysisDirty) break
    }
    if (!reviewDirty || !analysisDirty) {
        for ((id, oldState) in old.states) {
            if (id in new.states) continue
            if (!reviewDirty && !oldState.reviewPart().isDefault) reviewDirty = true
            if (!analysisDirty && !oldState.analysisPart().isDefault) analysisDirty = true
            if (reviewDirty && analysisDirty) break
        }
    }
    return SnapshotDirty(sessionDirty, reviewDirty, analysisDirty)
}
