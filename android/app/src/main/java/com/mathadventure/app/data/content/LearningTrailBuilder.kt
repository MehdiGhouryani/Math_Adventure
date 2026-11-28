package com.mathadventure.app.data.content

import com.mathadventure.app.core.learning.SkillEvidenceRecord

/**
 * Learner-facing map of lessons in the current local session.
 * It reports concrete completion/evidence only and never turns evidence into mastery.
 */
enum class LessonTrailStatus {
    COMPLETED,
    CURRENT,
    IN_PROGRESS,
    UPCOMING,
}

data class LessonTrailItem(
    val lessonId: String,
    val titleFa: String,
    val objectiveFa: String,
    val status: LessonTrailStatus,
    val completedActivityCount: Int,
    val totalActivityCount: Int,
    val skillsWithEvidence: Int,
    val totalSkillCount: Int,
) {
    init {
        require(lessonId.isNotBlank())
        require(completedActivityCount in 0..totalActivityCount)
        require(skillsWithEvidence in 0..totalSkillCount)
    }
}

data class LearningTrailSummary(
    val lessons: List<LessonTrailItem>,
    val completedLessonCount: Int,
    val totalLessonCount: Int,
    val completedActivityCount: Int,
    val totalActivityCount: Int,
) {
    companion object {
        val EMPTY = LearningTrailSummary(emptyList(), 0, 0, 0, 0)
    }
}

object LearningTrailBuilder {
    /**
     * Builds a non-blocking lesson trail. All lessons remain available; status is descriptive.
     * Unknown completed IDs are ignored because content releases may have changed.
     */
    fun build(
        lessons: List<LessonContent>,
        activities: List<com.mathadventure.app.core.learning.ActivityTask>,
        activeActivityIndex: Int?,
        completedActivityIds: Set<String>,
        skillEvidence: Map<String, SkillEvidenceRecord>,
    ): LearningTrailSummary {
        if (lessons.isEmpty()) return LearningTrailSummary.EMPTY

        require(lessons.map { it.lessonId }.distinct().size == lessons.size) {
            "Lesson IDs must be unique when building a learning trail"
        }
        val activityById = activities.associateBy { it.activityId }
        require(activityById.size == activities.size) { "Activity IDs must be unique when building a learning trail" }

        val activeLessonId = activeActivityIndex
            ?.takeIf { it in activities.indices }
            ?.let { activities[it].lessonId }

        val lessonItems = lessons.map { lesson ->
            val knownActivityIds = lesson.activityIds.filter(activityById::containsKey)
            val completedCount = knownActivityIds.count(completedActivityIds::contains)
            val totalCount = knownActivityIds.size
            val status = when {
                totalCount > 0 && completedCount == totalCount -> LessonTrailStatus.COMPLETED
                activeLessonId == lesson.lessonId -> LessonTrailStatus.CURRENT
                completedCount > 0 -> LessonTrailStatus.IN_PROGRESS
                else -> LessonTrailStatus.UPCOMING
            }
            val skillsWithEvidence = lesson.skillIds.distinct().count { skillId ->
                (skillEvidence[skillId]?.attemptCount ?: 0) > 0
            }
            LessonTrailItem(
                lessonId = lesson.lessonId,
                titleFa = lesson.titleFa,
                objectiveFa = lesson.objectiveFa,
                status = status,
                completedActivityCount = completedCount,
                totalActivityCount = totalCount,
                skillsWithEvidence = skillsWithEvidence,
                totalSkillCount = lesson.skillIds.distinct().size,
            )
        }

        return LearningTrailSummary(
            lessons = lessonItems,
            completedLessonCount = lessonItems.count { it.status == LessonTrailStatus.COMPLETED },
            totalLessonCount = lessonItems.size,
            completedActivityCount = lessonItems.sumOf { it.completedActivityCount },
            totalActivityCount = lessonItems.sumOf { it.totalActivityCount },
        )
    }
}
