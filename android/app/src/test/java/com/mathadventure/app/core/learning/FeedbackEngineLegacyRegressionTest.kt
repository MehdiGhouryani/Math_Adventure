package com.mathadventure.app.core.learning

import org.junit.Test

/** Dependency-free regression checks for child-centred, type-aware feedback. */
fun feedbackEngineLegacyChecks() {
    fun task(prompt: ActivityPrompt, expected: ExpectedAnswer) = ActivityTask(
        activityId = "feedback-test",
        lessonTitleFa = "تمرین",
        skillIds = listOf("MA-G1-CNT-001"),
        instructionFa = "تمرین کن",
        prompt = prompt,
        expectedAnswer = expected,
        hintsFa = listOf("راهنمایی اول", "راهنمایی دوم"),
        correctFeedbackFa = "پاسخ درست است.",
        incorrectFeedbackFa = "متن عمومی قدیمی",
        explanationFa = "توضیح آموزشی کوتاه.",
    )
    fun attempt(response: ActivityResponse, result: EvaluationResult = EvaluationResult.INCORRECT) =
        RecordedActivityAttempt(response, result, hintsUsed = 1, submittedAtEpochMillis = 10L)

    val countSequence = task(
        ActivityPrompt.CountSequence(listOf("o1", "o2", "o3"), "bead.teal"),
        ExpectedAnswer.UniqueIds(setOf("o1", "o2", "o3")),
    )
    val sequenceFeedback = FeedbackEngine.create(
        countSequence, attempt(ActivityResponse.OrderedIds(listOf("o2", "o1", "o3"))),
    )
    check(sequenceFeedback.kind == FeedbackKind.COUNT_SEQUENCE_REVIEW)
    check(sequenceFeedback.retryAllowed && sequenceFeedback.strategyFa!!.contains("فقط یک بار"))

    val total = task(ActivityPrompt.CountTotal(5, "leaf.token", listOf(4, 5, 6)), ExpectedAnswer.NumericValue(setOf(5)))
    val totalFeedback = FeedbackEngine.create(total, attempt(ActivityResponse.NumericValue(4)))
    check(totalFeedback.kind == FeedbackKind.COUNT_TOTAL_REVIEW)
    check(totalFeedback.strategyFa!!.contains("آخرین عدد"))
    check(totalFeedback.messageFa == "متن عمومی قدیمی")

    val pattern = task(ActivityPrompt.ContinuePattern(listOf("leaf.token", "star", "leaf.token"), listOf("star", "heart")), ExpectedAnswer.ExactChoice(setOf("star")))
    check(FeedbackEngine.create(pattern, attempt(ActivityResponse.ExactChoice("heart"))).kind == FeedbackKind.PATTERN_REVIEW)

    val compare = task(
        ActivityPrompt.CompareSets(3, 3, "bead.teal", "گروه اول", "گروه دوم", listOf("left_more", "right_more", "equal")),
        ExpectedAnswer.ExactChoice(setOf("equal")),
    )
    val compareFeedback = FeedbackEngine.create(compare, attempt(ActivityResponse.ExactChoice("left_more")))
    check(compareFeedback.kind == FeedbackKind.SET_COMPARISON_REVIEW)
    check(compareFeedback.messageFa == "متن عمومی قدیمی")
    check(compareFeedback.strategyFa!!.contains("تعداد دو گروه برابر است"))

    val neighbor = task(
        ActivityPrompt.NumberNeighbor(4, NumberRelation.BEFORE, listOf(3, 5)),
        ExpectedAnswer.NumericValue(setOf(3)),
    )
    val neighborFeedback = FeedbackEngine.create(neighbor, attempt(ActivityResponse.NumericValue(5)))
    check(neighborFeedback.kind == FeedbackKind.NUMBER_DIRECTION_REVIEW)
    check(neighborFeedback.strategyFa!!.contains("جهت مخالف"))

    val combine = task(ActivityPrompt.CombineGroups(2, 3, "bead.teal", listOf(4, 5, 6)), ExpectedAnswer.NumericValue(setOf(5)))
    check(FeedbackEngine.create(combine, attempt(ActivityResponse.NumericValue(4))).kind == FeedbackKind.COMBINE_GROUPS_REVIEW)

    val remove = task(ActivityPrompt.RemoveObjects(4, 1, "bead.teal", listOf(2, 3, 4)), ExpectedAnswer.NumericValue(setOf(3)))
    val removeFeedback = FeedbackEngine.create(remove, attempt(ActivityResponse.NumericValue(4)))
    check(removeFeedback.kind == FeedbackKind.REMAINING_OBJECTS_REVIEW)
    check(removeFeedback.strategyFa!!.contains("باقی"))

    val correctFeedback = FeedbackEngine.create(total, attempt(ActivityResponse.NumericValue(5), EvaluationResult.CORRECT))
    check(correctFeedback.kind == FeedbackKind.SUCCESS)
    check(!correctFeedback.retryAllowed)
    check(correctFeedback.messageFa == "پاسخ درست است.")

    val incompleteFeedback = FeedbackEngine.createInputGuidance(countSequence, EvaluationResult.INCOMPLETE)
    check(incompleteFeedback.kind == FeedbackKind.INCOMPLETE_RESPONSE && incompleteFeedback.retryAllowed)
    val invalidFeedback = FeedbackEngine.createInputGuidance(total, EvaluationResult.INVALID)
    check(invalidFeedback.kind == FeedbackKind.INVALID_RESPONSE && invalidFeedback.retryAllowed)

    println("FEEDBACK ENGINE: PASS (7 prompt strategies, transient input states, retry and success)")
}

class FeedbackEngineLegacyRegressionTest {
    @Test
    fun legacyFeedbackStrategiesRemainCovered() {
        feedbackEngineLegacyChecks()
    }
}
