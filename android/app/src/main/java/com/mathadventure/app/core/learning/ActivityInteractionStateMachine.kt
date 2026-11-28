package com.mathadventure.app.core.learning

enum class ActivityInteractionStatus {
    INITIAL,
    IN_PROGRESS,
    AWAITING_VALIDATION,
    CORRECT,
    INCORRECT,
    HINT_SHOWN,
    RETRY_AVAILABLE,
    COMPLETED,
    PAUSED,
}

sealed interface ActivityInteractionEvent {
    data object Started : ActivityInteractionEvent
    data object ActionRecorded : ActivityInteractionEvent
    data object Validate : ActivityInteractionEvent
    data class Evaluated(val result: EvaluationResult) : ActivityInteractionEvent
    data object HintRequested : ActivityInteractionEvent
    data object Retry : ActivityInteractionEvent
    data object Complete : ActivityInteractionEvent
    data object Pause : ActivityInteractionEvent
    data object Resume : ActivityInteractionEvent
    data object Reset : ActivityInteractionEvent
}

/** Centralizes legal learner-interaction transitions; it never changes evidence or mastery policy. */
object ActivityInteractionStateMachine {
    fun transition(
        current: ActivityInteractionStatus,
        event: ActivityInteractionEvent,
    ): ActivityInteractionStatus = when (event) {
        ActivityInteractionEvent.Started -> if (current == ActivityInteractionStatus.INITIAL) ActivityInteractionStatus.IN_PROGRESS else current
        ActivityInteractionEvent.ActionRecorded -> when (current) {
            ActivityInteractionStatus.CORRECT, ActivityInteractionStatus.COMPLETED -> current
            ActivityInteractionStatus.PAUSED -> current
            else -> ActivityInteractionStatus.IN_PROGRESS
        }
        ActivityInteractionEvent.Validate -> when (current) {
            ActivityInteractionStatus.COMPLETED, ActivityInteractionStatus.CORRECT, ActivityInteractionStatus.PAUSED -> current
            else -> ActivityInteractionStatus.AWAITING_VALIDATION
        }
        is ActivityInteractionEvent.Evaluated -> when (current) {
            ActivityInteractionStatus.INITIAL,
            ActivityInteractionStatus.CORRECT,
            ActivityInteractionStatus.COMPLETED,
            ActivityInteractionStatus.PAUSED,
            -> current
            else -> when (event.result) {
                EvaluationResult.CORRECT -> ActivityInteractionStatus.CORRECT
                EvaluationResult.INCORRECT -> ActivityInteractionStatus.INCORRECT
                EvaluationResult.INCOMPLETE, EvaluationResult.INVALID -> ActivityInteractionStatus.IN_PROGRESS
            }
        }
        ActivityInteractionEvent.HintRequested -> when (current) {
            ActivityInteractionStatus.CORRECT, ActivityInteractionStatus.COMPLETED, ActivityInteractionStatus.PAUSED -> current
            else -> ActivityInteractionStatus.HINT_SHOWN
        }
        ActivityInteractionEvent.Retry -> when (current) {
            ActivityInteractionStatus.INCORRECT, ActivityInteractionStatus.HINT_SHOWN, ActivityInteractionStatus.RETRY_AVAILABLE -> ActivityInteractionStatus.RETRY_AVAILABLE
            else -> current
        }
        ActivityInteractionEvent.Complete -> if (current == ActivityInteractionStatus.CORRECT || current == ActivityInteractionStatus.COMPLETED) ActivityInteractionStatus.COMPLETED else current
        ActivityInteractionEvent.Pause -> if (current == ActivityInteractionStatus.COMPLETED) current else ActivityInteractionStatus.PAUSED
        ActivityInteractionEvent.Resume -> if (current == ActivityInteractionStatus.PAUSED) ActivityInteractionStatus.IN_PROGRESS else current
        ActivityInteractionEvent.Reset -> ActivityInteractionStatus.INITIAL
    }
}
