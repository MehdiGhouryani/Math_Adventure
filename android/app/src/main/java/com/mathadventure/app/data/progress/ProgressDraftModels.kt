package com.mathadventure.app.data.progress

import com.mathadventure.app.core.learning.EvaluationResult

/** Resumable input state for the counting renderer. */
data class CountSequenceDraftState(
    val selectedObjectIds: List<String> = emptyList(),
    val lastEvaluationResult: EvaluationResult? = null,
    val updatedAtEpochMillis: Long? = null,
)

/** Metadata needed to decide whether an unfinished interaction supersedes stale feedback. */
data class ActivityInteractionDraftState(
    val draftType: String,
    val stateJson: String,
    val lastEvaluationResult: String?,
    val updatedAtEpochMillis: Long,
)

data class ReviewDraftState(
    val selectedObjectIds: List<String> = emptyList(),
    val lastEvaluationResult: EvaluationResult? = null,
    val hintsUsed: Int = 0,
    val lastHintTextFa: String? = null,
    val interactionDraftJson: String? = null,
    val updatedAtEpochMillis: Long? = null,
)


/** Shared persistence contract for main-session and review interaction drafts. */
internal object ProgressDraftContract {
    const val COUNT_SEQUENCE_TAPS = "count_sequence_taps"
    const val REVIEW_STATE = "review_activity_state"
    const val PAIRING = "pairing_state"
    const val DATA_GRID = "data_grid_state"
    const val COMBINE = "combine_state"
    const val REMOVE = "remove_state"
    const val SHAPE_FEATURES = "shape_features_state"
    const val CATEGORY_SORT = "category_sort_state"
    const val NUMBER_TRACE = "number_trace_state"
    const val MAX_JSON_LENGTH = 4_096

    val INTERACTION_DRAFT_TYPES = setOf(
        PAIRING,
        DATA_GRID,
        COMBINE,
        REMOVE,
        SHAPE_FEATURES,
        CATEGORY_SORT,
        NUMBER_TRACE,
    )
}
