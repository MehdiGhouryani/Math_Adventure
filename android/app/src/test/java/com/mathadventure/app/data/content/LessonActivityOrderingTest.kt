package com.mathadventure.app.data.content

import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.ExpectedAnswer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LessonActivityOrderingTest {
    @Test
    fun stageMapDefinesTheCanonicalOrderRatherThanJsonArrayOrder() {
        val lesson = lesson(
            activityIds = listOf("hands-on", "visual", "guided"),
            stageActivities = listOf(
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

        val ordered = LessonActivityOrdering.order(lesson, unorderedSource)

        assertEquals(listOf("hands-on", "visual", "guided"), ordered.map { it.activityId })
    }

    @Test
    fun rejectsActivitiesThatAreNotLinkedExactlyOnceInTheStageMap() {
        val lesson = lesson(
            activityIds = listOf("hands-on", "visual"),
            stageActivities = listOf(
                "story_context" to emptyList(),
                "hands_on" to listOf("hands-on"),
                "visual_representation" to emptyList(),
                "language_symbol" to emptyList(),
                "guided_practice" to emptyList(),
                "learning_transfer" to emptyList(),
                "learning_evidence" to emptyList(),
            ),
        )

        assertThrows(IllegalArgumentException::class.java) {
            LessonActivityOrdering.order(
                lesson,
                listOf(task("hands-on", "hands_on"), task("visual", "visual_representation")),
            )
        }
    }

    @Test
    fun rejectsActivityWhoseDeclaredStageDisagreesWithItsStageMapLink() {
        val lesson = lesson(
            activityIds = listOf("hands-on"),
            stageActivities = listOf(
                "story_context" to emptyList(),
                "hands_on" to listOf("hands-on"),
                "visual_representation" to emptyList(),
                "language_symbol" to emptyList(),
                "guided_practice" to emptyList(),
                "learning_transfer" to emptyList(),
                "learning_evidence" to emptyList(),
            ),
        )

        assertThrows(IllegalArgumentException::class.java) {
            LessonActivityOrdering.order(lesson, listOf(task("hands-on", "learning_transfer")))
        }
    }

    private fun lesson(
        activityIds: List<String>,
        stageActivities: List<Pair<String, List<String>>>,
    ) = LessonContent(
        lessonId = "lesson-1",
        titleFa = "درس آزمایشی",
        objectiveFa = "هدف",
        skillIds = listOf("skill-1"),
        relatedSections = listOf(1),
        activityIds = activityIds,
        stageMap = stageActivities.map { (stageId, ids) ->
            LessonStageContent(
                stageId = stageId,
                titleFa = stageId,
                objectiveFa = "هدف",
                experienceFa = "تجربه",
                componentIds = emptyList(),
                activityIds = ids,
            )
        },
    )

    private fun task(activityId: String, stageId: String) = ActivityTask(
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
}
