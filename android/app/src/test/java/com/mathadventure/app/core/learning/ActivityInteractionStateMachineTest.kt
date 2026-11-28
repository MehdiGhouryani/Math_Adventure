package com.mathadventure.app.core.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class ActivityInteractionStateMachineTest {
    @Test
    fun lateEvaluationsCannotReopenInitialCorrectCompletedOrPausedStates() {
        val protectedStatuses = listOf(
            ActivityInteractionStatus.INITIAL,
            ActivityInteractionStatus.CORRECT,
            ActivityInteractionStatus.COMPLETED,
            ActivityInteractionStatus.PAUSED,
        )
        val results = listOf(
            EvaluationResult.CORRECT,
            EvaluationResult.INCORRECT,
            EvaluationResult.INCOMPLETE,
            EvaluationResult.INVALID,
        )

        protectedStatuses.forEach { status ->
            results.forEach { result ->
                assertEquals(
                    "A late $result result must not change $status",
                    status,
                    ActivityInteractionStateMachine.transition(
                        status,
                        ActivityInteractionEvent.Evaluated(result),
                    ),
                )
            }
        }
    }

    @Test
    fun activeActivityStillAcceptsEvaluationResults() {
        assertEquals(
            ActivityInteractionStatus.CORRECT,
            ActivityInteractionStateMachine.transition(
                ActivityInteractionStatus.AWAITING_VALIDATION,
                ActivityInteractionEvent.Evaluated(EvaluationResult.CORRECT),
            ),
        )
        assertEquals(
            ActivityInteractionStatus.INCORRECT,
            ActivityInteractionStateMachine.transition(
                ActivityInteractionStatus.IN_PROGRESS,
                ActivityInteractionEvent.Evaluated(EvaluationResult.INCORRECT),
            ),
        )
    }
    
    @Test
    fun resumeEventRestoresEditableInteractionAfterPause() {
        assertEquals(
            ActivityInteractionStatus.IN_PROGRESS,
            ActivityInteractionStateMachine.transition(
                ActivityInteractionStatus.PAUSED,
                ActivityInteractionEvent.Resume,
            ),
        )
    }
}
