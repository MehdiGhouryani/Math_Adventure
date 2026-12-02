package com.mathadventure.app.data.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningEngagementBuilderTest {
    @Test
    fun starsAndFirstMissionUseUniqueActivityCompletionSummary() {
        val trail = LearningTrailSummary(
            lessons = listOf(
                lesson("lesson-1", "باغ شمارش", LessonTrailStatus.COMPLETED, 2, 2),
                lesson("lesson-2", "باغ الگو", LessonTrailStatus.IN_PROGRESS, 1, 3),
            ),
            completedLessonCount = 1,
            totalLessonCount = 2,
            completedActivityCount = 3,
            totalActivityCount = 5,
        )

        val result = LearningEngagementBuilder.build(trail)

        assertEquals(3, result.earnedStars)
        assertEquals(5, result.possibleStars)
        assertEquals(3, result.firstMission.completedActivities)
        assertEquals(3, result.firstMission.targetActivities)
        assertTrue(result.firstMission.isCompleted)
        assertEquals(listOf("lesson-1"), result.collectedBadges.map { it.lessonId })
        assertEquals(2, result.totalBadges)
    }

    @Test
    fun wrongAttemptsAndHintsCannotReduceOrIncreaseDerivedRewards() {
        // The builder accepts completion evidence only. Attempt count, response speed and hints
        // are intentionally absent from its input and cannot modify this outcome.
        val trail = LearningTrailSummary(
            lessons = listOf(lesson("lesson-1", "باغ شمارش", LessonTrailStatus.IN_PROGRESS, 2, 4)),
            completedLessonCount = 0,
            totalLessonCount = 1,
            completedActivityCount = 2,
            totalActivityCount = 4,
        )

        val result = LearningEngagementBuilder.build(trail)

        assertEquals(2, result.earnedStars)
        assertEquals(2, result.firstMission.completedActivities)
        assertFalse(result.firstMission.isCompleted)
        assertTrue(result.collectedBadges.isEmpty())
    }

    @Test
    fun emptyTrailHasNoStarsMissionsProgressOrBadges() {
        val result = LearningEngagementBuilder.build(LearningTrailSummary.EMPTY)

        assertEquals(0, result.earnedStars)
        assertEquals(0, result.possibleStars)
        assertEquals(0, result.firstMission.completedActivities)
        assertFalse(result.firstMission.isCompleted)
        assertTrue(result.collectedBadges.isEmpty())
        assertEquals(0, result.totalBadges)
    }

    @Test
    fun aLessonBadgeRequiresEveryActivityInThatLesson() {
        val trail = LearningTrailSummary(
            lessons = listOf(
                lesson("lesson-1", "باغ شمارش", LessonTrailStatus.IN_PROGRESS, 1, 2),
                lesson("lesson-2", "باغ الگو", LessonTrailStatus.COMPLETED, 3, 3),
            ),
            completedLessonCount = 1,
            totalLessonCount = 2,
            completedActivityCount = 4,
            totalActivityCount = 5,
        )

        val result = LearningEngagementBuilder.build(trail)

        assertEquals(listOf("lesson-2"), result.collectedBadges.map { it.lessonId })
    }

    private fun lesson(
        id: String,
        title: String,
        status: LessonTrailStatus,
        completed: Int,
        total: Int,
    ) = LessonTrailItem(
        lessonId = id,
        titleFa = title,
        objectiveFa = "هدف آموزشی",
        status = status,
        completedActivityCount = completed,
        totalActivityCount = total,
        skillsWithEvidence = 0,
        totalSkillCount = 1,
    )
}
