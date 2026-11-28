package com.mathadventure.app.data.content

import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.ExpectedAnswer
import com.mathadventure.app.core.learning.SkillEvidenceRecord
import org.junit.Assert.assertEquals
import org.junit.Test

class LearningTrailBuilderTest {
    private val lessons = listOf(
        LessonContent("lesson-1", "بشمار", "شمارش", listOf("count", "total"), listOf(1), listOf("a1", "a2")),
        LessonContent("lesson-2", "الگو", "ادامه الگو", listOf("pattern"), listOf(2), listOf("b1")),
    )
    private val activities = listOf(
        task("a1", "lesson-1", "count"),
        task("a2", "lesson-1", "total"),
        task("b1", "lesson-2", "pattern"),
    )

    @Test
    fun allLessonsAreAvailableBeforeAChildStarts() {
        val trail = LearningTrailBuilder.build(lessons, activities, null, emptySet(), emptyMap())
        assertEquals(listOf(LessonTrailStatus.UPCOMING, LessonTrailStatus.UPCOMING), trail.lessons.map { it.status })
        assertEquals(0, trail.completedActivityCount)
    }

    @Test
    fun currentAndInProgressAreDistinguishedWithoutLockingLessons() {
        val trail = LearningTrailBuilder.build(lessons, activities, 2, setOf("a1"), emptyMap())
        assertEquals(LessonTrailStatus.IN_PROGRESS, trail.lessons[0].status)
        assertEquals(LessonTrailStatus.CURRENT, trail.lessons[1].status)
        assertEquals(1, trail.lessons[0].completedActivityCount)
    }

    @Test
    fun evidenceIsCountedAsRecordedSkillsNotAsMastery() {
        val evidence = mapOf("count" to SkillEvidenceRecord("count", 2, 1, setOf("a1"), 1))
        val trail = LearningTrailBuilder.build(lessons, activities, 0, emptySet(), evidence)
        assertEquals(1, trail.lessons[0].skillsWithEvidence)
        assertEquals(2, trail.lessons[0].totalSkillCount)
    }

    private fun task(activityId: String, lessonId: String, skillId: String) = ActivityTask(
        activityId = activityId,
        lessonTitleFa = lessonId,
        lessonId = lessonId,
        skillIds = listOf(skillId),
        instructionFa = "دستور",
        prompt = ActivityPrompt.CountTotal(2, "bead", listOf(1, 2, 3)),
        expectedAnswer = ExpectedAnswer.NumericValue(setOf(2)),
        hintsFa = emptyList(),
        correctFeedbackFa = "آفرین",
        incorrectFeedbackFa = "دوباره",
        explanationFa = null,
    )
}
