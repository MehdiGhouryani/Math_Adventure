package com.mathadventure.app.core.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NumberTraceEvaluatorTest {
    @Test
    fun exactGuidedPathForNumeralsOneAndTwoIsAccepted() {
        for (number in 1..2) {
            assertEquals(
                EvaluationResult.CORRECT,
                NumberTraceEvaluator.evaluate(number, listOf(NumberTraceStroke(NumberTraceTemplates.pointsFor(number)))),
            )
        }
    }

    @Test
    fun missingOrTooShortTraceIsIncomplete() {
        assertEquals(EvaluationResult.INCOMPLETE, NumberTraceEvaluator.evaluate(1, emptyList()))
        assertEquals(
            EvaluationResult.INCOMPLETE,
            NumberTraceEvaluator.evaluate(
                1,
                listOf(NumberTraceStroke(listOf(NumberTracePoint(0.50f, 0.18f), NumberTracePoint(0.50f, 0.25f)))),
            ),
        )
    }

    @Test
    fun reversedTraceDoesNotPassDirectionCheck() {
        assertEquals(
            EvaluationResult.INCORRECT,
            NumberTraceEvaluator.evaluate(1, listOf(NumberTraceStroke(NumberTraceTemplates.pointsFor(1).reversed()))),
        )
    }

    @Test
    fun disconnectedOrExcessiveSegmentsAreRejected() {
        val target = NumberTraceTemplates.pointsFor(2)
        val split = target.size / 2
        val disconnected = listOf(
            NumberTraceStroke(target.take(split)),
            NumberTraceStroke(listOf(NumberTracePoint(0.99f, 0.02f), target.last())),
        )
        assertEquals(EvaluationResult.INCORRECT, NumberTraceEvaluator.evaluate(2, disconnected))
        val excessive = List(3) { NumberTraceStroke(listOf(target.first(), target.last())) }
        assertEquals(EvaluationResult.INVALID, NumberTraceEvaluator.evaluate(2, excessive))
    }

    @Test
    fun outOfBoundsAndUnsupportedTargetsAreInvalid() {
        assertEquals(
            EvaluationResult.INVALID,
            NumberTraceEvaluator.evaluate(
                1,
                listOf(NumberTraceStroke(listOf(NumberTracePoint(-0.1f, 0.2f), NumberTracePoint(0.5f, 0.8f)))),
            ),
        )
        assertEquals(
            EvaluationResult.INVALID,
            NumberTraceEvaluator.evaluate(3, listOf(NumberTraceStroke(NumberTraceTemplates.pointsFor(1)))),
        )
    }

    @Test
    fun twoTouchSegmentsCanContinueOneGuidedPath() {
        val target = NumberTraceTemplates.pointsFor(2)
        val split = target.size / 2
        val strokes = listOf(
            NumberTraceStroke(target.take(split + 1)),
            NumberTraceStroke(target.drop(split)),
        )
        assertEquals(EvaluationResult.CORRECT, NumberTraceEvaluator.evaluate(2, strokes))
    }

    @Test
    fun compactDraftRoundTripsAndRejectsMalformedInput() {
        val original = listOf(NumberTraceStroke(NumberTraceTemplates.pointsFor(2)))
        assertEquals(original, NumberTraceDraftCodec.decode(NumberTraceDraftCodec.encode(original)))
        assertTrue(NumberTraceDraftCodec.decode("nt1|bad,input").isEmpty())
    }
}
