package com.mathadventure.app.core.learning

import com.mathadventure.app.data.content.activityContentValidatorChecks
import com.mathadventure.app.data.content.learningTrailChecks
import com.mathadventure.app.data.content.lessonActivityOrderingChecks

/** Dependency-free smoke checks for the pure Kotlin learning domain. */
fun activityAnswerEvaluatorChecks() {
    val expectedObjects = ExpectedAnswer.UniqueIds(setOf("o1", "o2", "o3", "o4"))
    check(ActivityAnswerEvaluator.evaluate(expectedObjects, ActivityResponse.OrderedIds(listOf("o1", "o2", "o3", "o4"))) == EvaluationResult.CORRECT)
    check(ActivityAnswerEvaluator.evaluate(expectedObjects, ActivityResponse.OrderedIds(listOf("o2", "o1", "o4", "o3"))) == EvaluationResult.CORRECT)
    check(ActivityAnswerEvaluator.evaluate(expectedObjects, ActivityResponse.OrderedIds(listOf("o1", "o2"))) == EvaluationResult.INCOMPLETE)
    check(ActivityAnswerEvaluator.evaluate(expectedObjects, ActivityResponse.OrderedIds(listOf("o1", "o1", "o3", "o4"))) == EvaluationResult.INVALID)
    check(ActivityAnswerEvaluator.evaluate(expectedObjects, ActivityResponse.OrderedIds(listOf("o1", "o2", "o3", "unknown"))) == EvaluationResult.INVALID)
    check(ActivityAnswerEvaluator.evaluate(ExpectedAnswer.NumericValue(setOf(5)), ActivityResponse.NumericValue(5)) == EvaluationResult.CORRECT)
    check(ActivityAnswerEvaluator.evaluate(ExpectedAnswer.NumericValue(setOf(5)), ActivityResponse.NumericValue(4)) == EvaluationResult.INCORRECT)
    check(ActivityAnswerEvaluator.evaluate(ExpectedAnswer.ExactChoice(setOf("star")), ActivityResponse.ExactChoice("star")) == EvaluationResult.CORRECT)
    check(ActivityAnswerEvaluator.evaluate(ExpectedAnswer.ExactChoice(setOf("star")), ActivityResponse.ExactChoice("heart")) == EvaluationResult.INCORRECT)
    check(ActivityAnswerEvaluator.evaluate(ExpectedAnswer.NumericValue(setOf(5)), ActivityResponse.ExactChoice("5")) == EvaluationResult.INVALID)
    val sortExpected = ExpectedAnswer.CategoryAssignments(mapOf("leaf" to "leaves", "bird" to "animals"))
    check(ActivityAnswerEvaluator.evaluate(sortExpected, ActivityResponse.CategoryAssignments(mapOf("leaf" to "leaves"))) == EvaluationResult.INCOMPLETE)
    check(ActivityAnswerEvaluator.evaluate(sortExpected, ActivityResponse.CategoryAssignments(mapOf("leaf" to "leaves", "bird" to "animals"), listOf("assign:leaf:leaves"))) == EvaluationResult.CORRECT)
    check(ActivityAnswerEvaluator.evaluate(sortExpected, ActivityResponse.CategoryAssignments(mapOf("leaf" to "animals", "bird" to "leaves"))) == EvaluationResult.INCORRECT)
    check(ActivityAnswerEvaluator.evaluate(sortExpected, ActivityResponse.ExactChoice("leaves")) == EvaluationResult.INVALID)

    // MA-02 counting vertical slice: event order is preserved but is not a correctness rule.
    val fourBeads = ExpectedAnswer.UniqueIds(setOf("bead-01", "bead-02", "bead-03", "bead-04"))
    check(ActivityAnswerEvaluator.evaluate(fourBeads, ActivityResponse.OrderedIds(listOf("bead-03", "bead-01", "bead-04", "bead-02"))) == EvaluationResult.CORRECT)
    check(ActivityAnswerEvaluator.evaluate(fourBeads, ActivityResponse.OrderedIds(listOf("bead-01", "bead-02", "bead-03"))) == EvaluationResult.INCOMPLETE)
    check(ActivityAnswerEvaluator.evaluate(fourBeads, ActivityResponse.OrderedIds(listOf("bead-01", "bead-02", "bead-02", "bead-04"))) == EvaluationResult.INVALID)
    val threeGuidedBeads = ExpectedAnswer.UniqueIds(setOf("guided-01", "guided-02", "guided-03"))
    check(ActivityAnswerEvaluator.evaluate(threeGuidedBeads, ActivityResponse.OrderedIds(listOf("guided-02", "guided-03", "guided-01"))) == EvaluationResult.CORRECT)
    val fiveTransferLeaves = ExpectedAnswer.UniqueIds(setOf("leaf-01", "leaf-02", "leaf-03", "leaf-04", "leaf-05"))
    check(ActivityAnswerEvaluator.evaluate(fiveTransferLeaves, ActivityResponse.OrderedIds(listOf("leaf-05", "leaf-03", "leaf-01", "leaf-04", "leaf-02"))) == EvaluationResult.CORRECT)
    check(ActivityAnswerEvaluator.evaluate(ExpectedAnswer.NumericValue(setOf(3)), ActivityResponse.NumericValue(3)) == EvaluationResult.CORRECT)
    check(ActivityAnswerEvaluator.evaluate(ExpectedAnswer.NumericValue(setOf(5)), ActivityResponse.NumericValue(4)) == EvaluationResult.INCORRECT)

    val hints = HintSequence(listOf("hint-1", "hint-2"))
    check(hints.revealNext() == "hint-1")
    check(hints.usedCount == 1)
    check(hints.revealNext() == "hint-2")
    check(hints.revealNext() == null)
    check(hints.usedCount == 2)

    println("ACTIVITY DOMAIN: PASS (17 evaluator cases + hint sequence, including G1 counting stages)")
}

fun main() {
    runActivityAccessibilityTextChecks()
    activityAnswerEvaluatorChecks()
    learningEngineChecks()
    activityContentValidatorChecks()
    learningTrailChecks()
    lessonActivityOrderingChecks()
    feedbackEngineChecks()
    adaptiveLearningEngineChecks()
    interactiveActivityEngineChecks()
    activityInteractionStateMachineChecks()
    println("LEARNING ENGINE: PASS (graph, evidence, renderers, content validation and lesson trail)")
}
