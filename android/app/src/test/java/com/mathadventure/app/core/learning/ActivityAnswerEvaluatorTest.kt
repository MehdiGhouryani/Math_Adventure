package com.mathadventure.app.core.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class ActivityAnswerEvaluatorTest {
    @Test
    fun countSelectionRequiresEachExpectedObjectOnceRegardlessOfTapOrder() {
        val expected = ExpectedAnswer.UniqueIds(setOf("o1", "o2", "o3", "o4"))
        assertEquals(
            EvaluationResult.CORRECT,
            ActivityAnswerEvaluator.evaluate(expected, ActivityResponse.OrderedIds(listOf("o1", "o2", "o3", "o4"))),
        )
        assertEquals(
            EvaluationResult.CORRECT,
            ActivityAnswerEvaluator.evaluate(expected, ActivityResponse.OrderedIds(listOf("o2", "o1", "o4", "o3"))),
        )
        assertEquals(
            EvaluationResult.INCOMPLETE,
            ActivityAnswerEvaluator.evaluate(expected, ActivityResponse.OrderedIds(listOf("o1", "o2"))),
        )
        assertEquals(
            EvaluationResult.INVALID,
            ActivityAnswerEvaluator.evaluate(expected, ActivityResponse.OrderedIds(listOf("o1", "o1", "o3", "o4"))),
        )
        assertEquals(
            EvaluationResult.INVALID,
            ActivityAnswerEvaluator.evaluate(expected, ActivityResponse.OrderedIds(listOf("o1", "o2", "o3", "unknown"))),
        )
        assertEquals(
            EvaluationResult.INVALID,
            ActivityAnswerEvaluator.evaluate(expected, ActivityResponse.OrderedIds(listOf("o1", "o2", "o3", "o4", "o5"))),
        )
    }

    @Test
    fun genuinelyOrderedAnswersRemainOrderSensitive() {
        val expected = ExpectedAnswer.OrderedIds(listOf("first", "second"))
        assertEquals(
            EvaluationResult.INCORRECT,
            ActivityAnswerEvaluator.evaluate(expected, ActivityResponse.OrderedIds(listOf("second", "first"))),
        )
    }

    @Test
    fun numericAndPatternAnswersAreCheckedAgainstAcceptedValues() {
        assertEquals(
            EvaluationResult.CORRECT,
            ActivityAnswerEvaluator.evaluate(ExpectedAnswer.NumericValue(setOf(5)), ActivityResponse.NumericValue(5)),
        )
        assertEquals(
            EvaluationResult.INCORRECT,
            ActivityAnswerEvaluator.evaluate(ExpectedAnswer.NumericValue(setOf(5)), ActivityResponse.NumericValue(4)),
        )
        assertEquals(
            EvaluationResult.CORRECT,
            ActivityAnswerEvaluator.evaluate(ExpectedAnswer.ExactChoice(setOf("star")), ActivityResponse.ExactChoice("star")),
        )
        assertEquals(
            EvaluationResult.INCORRECT,
            ActivityAnswerEvaluator.evaluate(ExpectedAnswer.ExactChoice(setOf("star")), ActivityResponse.ExactChoice("heart")),
        )
    }

    @Test
    fun responseTypeMismatchIsRejected() {
        assertEquals(
            EvaluationResult.INVALID,
            ActivityAnswerEvaluator.evaluate(ExpectedAnswer.NumericValue(setOf(5)), ActivityResponse.ExactChoice("5")),
        )
    }

    @Test
    fun hintsAreRevealedOneAtATimeAndStopWhenExhausted() {
        val hints = HintSequence(listOf("hint-1", "hint-2"))
        assertEquals("hint-1", hints.revealNext())
        assertEquals("hint-2", hints.revealNext())
        assertEquals(null, hints.revealNext())
        assertEquals(2, hints.usedCount)
    }
}
