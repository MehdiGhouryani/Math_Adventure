package com.mathadventure.app.data.content

/**
 * Child-first engagement derived only from unique local completion evidence.
 *
 * This summary is intentionally deterministic: it does not persist a wallet, does not use
 * elapsed time or hint count, and cannot turn repeated attempts into extra stars.
 */
data class LearningMissionProgress(
    val missionId: String,
    val titleFa: String,
    val descriptionFa: String,
    val completedActivities: Int,
    val targetActivities: Int,
    val isCompleted: Boolean,
) {
    init {
        require(missionId.isNotBlank())
        require(completedActivities in 0..targetActivities)
        require(targetActivities > 0)
        require(isCompleted == (completedActivities == targetActivities))
    }
}

data class CollectedLessonBadge(
    val lessonId: String,
    val titleFa: String,
    val descriptionFa: String,
) {
    init {
        require(lessonId.isNotBlank())
        require(titleFa.isNotBlank())
    }
}

data class LearningEngagementSummary(
    val earnedStars: Int,
    val possibleStars: Int,
    val firstMission: LearningMissionProgress,
    val collectedBadges: List<CollectedLessonBadge>,
    val totalBadges: Int,
) {
    init {
        require(earnedStars in 0..possibleStars)
        require(collectedBadges.map { it.lessonId }.distinct().size == collectedBadges.size)
        require(collectedBadges.size <= totalBadges)
    }
}

object LearningEngagementBuilder {
    const val FIRST_MISSION_ID = "first-three-activities"
    const val FIRST_MISSION_TARGET = 3

    /**
     * One star is derived from each distinct completed Activity in the active pack release.
     * A lesson badge is collected only after all of that lesson's Activities are completed.
     * All values come from LearningTrailBuilder, which already uses distinct completion IDs.
     */
    fun build(trail: LearningTrailSummary): LearningEngagementSummary {
        val earnedStars = trail.completedActivityCount.coerceIn(0, trail.totalActivityCount)
        val missionProgress = earnedStars.coerceAtMost(FIRST_MISSION_TARGET)
        val completedLessons = trail.lessons.filter { lesson ->
            lesson.totalActivityCount > 0 &&
                lesson.status == LessonTrailStatus.COMPLETED &&
                lesson.completedActivityCount == lesson.totalActivityCount
        }
        val totalBadges = trail.lessons.count { it.totalActivityCount > 0 }

        return LearningEngagementSummary(
            earnedStars = earnedStars,
            possibleStars = trail.totalActivityCount,
            firstMission = LearningMissionProgress(
                missionId = FIRST_MISSION_ID,
                titleFa = "سه قدم نخست",
                descriptionFa = "سه فعالیت متفاوت را کامل کن.",
                completedActivities = missionProgress,
                targetActivities = FIRST_MISSION_TARGET,
                isCompleted = missionProgress == FIRST_MISSION_TARGET,
            ),
            collectedBadges = completedLessons.map { lesson ->
                CollectedLessonBadge(
                    lessonId = lesson.lessonId,
                    titleFa = lesson.titleFa,
                    descriptionFa = "نشان پایان درس؛ همهٔ فعالیت‌های این درس تکمیل شده‌اند.",
                )
            },
            totalBadges = totalBadges,
        )
    }
}
