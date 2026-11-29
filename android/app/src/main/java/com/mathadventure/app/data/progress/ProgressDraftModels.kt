package com.mathadventure.app.data.progress

import com.mathadventure.app.core.learning.EvaluationResult

/** Resumable input state for the counting renderer. */
data class CountSequenceDraftState(
    val selectedObjectIds: List<String> = emptyList(),
    val lastEvaluationResult: EvaluationResult? = null,
)

data class ReviewDraftState(
    val selectedObjectIds: List<String> = emptyList(),
    val lastEvaluationResult: EvaluationResult? = null,
    val hintsUsed: Int = 0,
    val lastHintTextFa: String? = null,
    val interactionDraftJson: String? = null,
)
