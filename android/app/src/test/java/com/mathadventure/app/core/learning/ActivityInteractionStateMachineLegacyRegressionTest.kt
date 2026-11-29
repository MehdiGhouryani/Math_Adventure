package com.mathadventure.app.core.learning

import org.junit.Test

fun activityInteractionStateMachineChecks() {
    var state = ActivityInteractionStateMachine.transition(ActivityInteractionStatus.INITIAL, ActivityInteractionEvent.Started)
    check(state == ActivityInteractionStatus.IN_PROGRESS)
    state = ActivityInteractionStateMachine.transition(state, ActivityInteractionEvent.ActionRecorded)
    state = ActivityInteractionStateMachine.transition(state, ActivityInteractionEvent.Validate)
    check(state == ActivityInteractionStatus.AWAITING_VALIDATION)
    state = ActivityInteractionStateMachine.transition(state, ActivityInteractionEvent.Evaluated(EvaluationResult.INCORRECT))
    check(state == ActivityInteractionStatus.INCORRECT)
    state = ActivityInteractionStateMachine.transition(state, ActivityInteractionEvent.Retry)
    check(state == ActivityInteractionStatus.RETRY_AVAILABLE)
    state = ActivityInteractionStateMachine.transition(state, ActivityInteractionEvent.HintRequested)
    check(state == ActivityInteractionStatus.HINT_SHOWN)
    state = ActivityInteractionStateMachine.transition(state, ActivityInteractionEvent.Pause)
    check(state == ActivityInteractionStatus.PAUSED)
    state = ActivityInteractionStateMachine.transition(state, ActivityInteractionEvent.Resume)
    check(state == ActivityInteractionStatus.IN_PROGRESS)
    state = ActivityInteractionStateMachine.transition(state, ActivityInteractionEvent.Evaluated(EvaluationResult.CORRECT))
    check(state == ActivityInteractionStatus.CORRECT)
    state = ActivityInteractionStateMachine.transition(state, ActivityInteractionEvent.Complete)
    check(state == ActivityInteractionStatus.COMPLETED)
    state = ActivityInteractionStateMachine.transition(state, ActivityInteractionEvent.ActionRecorded)
    check(state == ActivityInteractionStatus.COMPLETED) { "Completed response must not become editable by stray input" }
    state = ActivityInteractionStateMachine.transition(state, ActivityInteractionEvent.Reset)
    check(state == ActivityInteractionStatus.INITIAL)

    // Late asynchronous evaluations must not reopen a paused, completed, or not-yet-started activity.
    val protectedStatuses = listOf(
        ActivityInteractionStatus.INITIAL,
        ActivityInteractionStatus.CORRECT,
        ActivityInteractionStatus.COMPLETED,
        ActivityInteractionStatus.PAUSED,
    )
    val lateResults = listOf(
        EvaluationResult.CORRECT,
        EvaluationResult.INCORRECT,
        EvaluationResult.INCOMPLETE,
        EvaluationResult.INVALID,
    )
    protectedStatuses.forEach { protectedStatus ->
        lateResults.forEach { result ->
            check(
                ActivityInteractionStateMachine.transition(
                    protectedStatus,
                    ActivityInteractionEvent.Evaluated(result),
                ) == protectedStatus,
            ) { "Late $result evaluation must not change $protectedStatus" }
        }
    }
    println("INTERACTION STATE MACHINE: PASS (initial, action, validation, error, retry, hint, pause/resume, correct, persisted completion, reset, late-evaluation guards)")
}

class ActivityInteractionStateMachineLegacyRegressionTest {
    @Test
    fun legacyStateTransitionsRemainCovered() {
        activityInteractionStateMachineChecks()
    }
}
