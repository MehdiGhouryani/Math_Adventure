package com.mathadventure.app.data.content

import org.junit.Test

import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.ExpectedAnswer

/** Dependency-free checks for the stageMap-to-activity ordering contract. */
fun lessonActivityOrderingChecks() {
    fun lesson(ids: List<String>, stages: List<Pair<String, List<String>>>) = LessonContent(
        lessonId = "lesson-1",
        titleFa = "درس آزمایشی",
        objectiveFa = "هدف",
        skillIds = listOf("skill-1"),
        relatedSections = listOf(1),
        activityIds = ids,
        stageMap = stages.map { (stageId, activityIds) ->
            LessonStageContent(
                stageId = stageId,
                titleFa = stageId,
                objectiveFa = "هدف",
                experienceFa = "تجربه",
                componentIds = emptyList(),
                activityIds = activityIds,
            )
        },
    )

    fun task(activityId: String, stageId: String) = ActivityTask(
        activityId = activityId,
        lessonTitleFa = "درس آزمایشی",
        lessonId = "lesson-1",
        skillIds = listOf("skill-1"),
        instructionFa = "دستور",
        prompt = ActivityPrompt.CountTotal(2, "token.default", listOf(1, 2, 3)),
        expectedAnswer = ExpectedAnswer.NumericValue(setOf(2)),
        hintsFa = emptyList(),
        correctFeedbackFa = "آفرین",
        incorrectFeedbackFa = "دوباره تلاش کن",
        explanationFa = null,
        stageId = stageId,
    )

    val orderedLesson = lesson(
        listOf("hands-on", "visual", "guided"),
        listOf(
            "story_context" to emptyList(),
            "hands_on" to listOf("hands-on"),
            "visual_representation" to listOf("visual"),
            "language_symbol" to emptyList(),
            "guided_practice" to listOf("guided"),
            "learning_transfer" to emptyList(),
            "learning_evidence" to emptyList(),
        ),
    )
    val unorderedSource = listOf(
        task("guided", "guided_practice"),
        task("visual", "visual_representation"),
        task("hands-on", "hands_on"),
    )
    val result = LessonActivityOrdering.order(orderedLesson, unorderedSource)
    check(result.map { it.activityId } == listOf("hands-on", "visual", "guided"))

    val incompleteLesson = lesson(
        listOf("hands-on", "visual"),
        listOf(
            "story_context" to emptyList(),
            "hands_on" to listOf("hands-on"),
            "visual_representation" to emptyList(),
            "language_symbol" to emptyList(),
            "guided_practice" to emptyList(),
            "learning_transfer" to emptyList(),
            "learning_evidence" to emptyList(),
        ),
    )
    check(runCatching {
        LessonActivityOrdering.order(
            incompleteLesson,
            listOf(task("hands-on", "hands_on"), task("visual", "visual_representation")),
        )
    }.isFailure)

    check(runCatching {
        LessonActivityOrdering.order(
            orderedLesson.copy(activityIds = listOf("hands-on", "visual", "guided")),
            listOf(task("hands-on", "learning_transfer"), task("visual", "visual_representation"), task("guided", "guided_practice")),
        )
    }.isFailure)

    println("LESSON ACTIVITY ORDER: PASS (canonical order, incomplete mapping rejection, stage mismatch rejection)")
}

class LessonActivityOrderingLegacyRegressionTest {
    @Test
    fun legacyStageOrderingCasesRemainCovered() {
        lessonActivityOrderingChecks()
    }
}
