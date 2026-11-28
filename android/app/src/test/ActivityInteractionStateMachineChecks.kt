package com.mathadventure.app.core.learning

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
    println("INTERACTION STATE MACHINE: PASS (initial, action, validation, error, retry, hint, pause/resume, correct, persisted completion, reset)")
}
