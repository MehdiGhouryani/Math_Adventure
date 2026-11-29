package com.mathadventure.app.data.content

import org.junit.Test

import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.ExpectedAnswer
import com.mathadventure.app.core.learning.SkillEvidenceRecord

/** Dependency-free checks for the learner-facing lesson trail. */
fun learningTrailChecks() {
    val lessons = listOf(
        LessonContent("lesson-1", "بشمار", "شمارش اشیا", listOf("skill-count", "skill-total"), listOf(1), listOf("a1", "a2")),
        LessonContent("lesson-2", "الگوها", "ادامه الگو", listOf("skill-pattern"), listOf(2), listOf("b1")),
    )
    val activities = listOf(
        ActivityTask(
            activityId = "a1", lessonTitleFa = "بشمار", lessonId = "lesson-1", skillIds = listOf("skill-count"),
            instructionFa = "مهره‌ها را بشمار", prompt = ActivityPrompt.CountSequence(listOf("o1", "o2"), "bead.teal"),
            expectedAnswer = ExpectedAnswer.UniqueIds(setOf("o1", "o2")), hintsFa = emptyList(),
            correctFeedbackFa = "آفرین", incorrectFeedbackFa = "دوباره", explanationFa = null,
        ),
        ActivityTask(
            activityId = "a2", lessonTitleFa = "بشمار", lessonId = "lesson-1", skillIds = listOf("skill-total"),
            instructionFa = "چندتاست؟", prompt = ActivityPrompt.CountTotal(2, "bead.teal", listOf(1, 2, 3)),
            expectedAnswer = ExpectedAnswer.NumericValue(setOf(2)), hintsFa = emptyList(),
            correctFeedbackFa = "آفرین", incorrectFeedbackFa = "دوباره", explanationFa = null,
        ),
        ActivityTask(
            activityId = "b1", lessonTitleFa = "الگوها", lessonId = "lesson-2", skillIds = listOf("skill-pattern"),
            instructionFa = "الگو را ادامه بده", prompt = ActivityPrompt.ContinuePattern(listOf("leaf.token", "star"), listOf("leaf.token", "star")),
            expectedAnswer = ExpectedAnswer.ExactChoice(setOf("leaf.token")), hintsFa = emptyList(),
            correctFeedbackFa = "آفرین", incorrectFeedbackFa = "دوباره", explanationFa = null,
        ),
    )
    val evidence = mapOf(
        "skill-count" to SkillEvidenceRecord("skill-count", 2, 1, setOf("a1"), 1),
    )

    val untouched = LearningTrailBuilder.build(lessons, activities, null, emptySet(), emptyMap())
    check(untouched.lessons.all { it.status == LessonTrailStatus.UPCOMING })
    check(untouched.completedLessonCount == 0 && untouched.completedActivityCount == 0)

    val firstLessonCurrent = LearningTrailBuilder.build(
        lessons, activities, 1, setOf("a1"), evidence,
    )
    check(firstLessonCurrent.lessons[0].status == LessonTrailStatus.CURRENT)
    check(firstLessonCurrent.lessons[0].completedActivityCount == 1)
    check(firstLessonCurrent.lessons[0].skillsWithEvidence == 1)
    check(firstLessonCurrent.lessons[1].status == LessonTrailStatus.UPCOMING)

    val lessonStartedButNotCurrent = LearningTrailBuilder.build(
        lessons, activities, 2, setOf("a1"), evidence,
    )
    check(lessonStartedButNotCurrent.lessons[0].status == LessonTrailStatus.IN_PROGRESS)
    check(lessonStartedButNotCurrent.lessons[1].status == LessonTrailStatus.CURRENT)

    val firstLessonComplete = LearningTrailBuilder.build(
        lessons, activities, 2, setOf("a1", "a2"), evidence,
    )
    check(firstLessonComplete.lessons[0].status == LessonTrailStatus.COMPLETED)
    check(firstLessonComplete.lessons[1].status == LessonTrailStatus.CURRENT)
    check(firstLessonComplete.completedLessonCount == 1)
    check(firstLessonComplete.completedActivityCount == 2)
    check(firstLessonComplete.totalActivityCount == 3)

    val allComplete = LearningTrailBuilder.build(
        lessons, activities, null, setOf("a1", "a2", "b1", "unknown-old-activity"), evidence,
    )
    check(allComplete.lessons.all { it.status == LessonTrailStatus.COMPLETED })
    check(allComplete.completedLessonCount == 2)
    check(allComplete.completedActivityCount == 3) { "Unknown IDs from an older release must not inflate current progress" }

    println("LEARNING TRAIL: PASS (5 state transitions, completion counts, evidence and unknown IDs)")
}

class LearningTrailLegacyRegressionTest {
    @Test
    fun legacyLearningTrailStatesRemainCovered() {
        learningTrailChecks()
    }
}
