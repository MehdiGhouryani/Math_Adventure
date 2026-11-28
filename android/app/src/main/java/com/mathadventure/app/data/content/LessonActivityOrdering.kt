package com.mathadventure.app.data.content

import com.mathadventure.app.core.learning.ActivityTask

/**
 * Produces the learner-facing activity sequence from the authored seven-stage map.
 * The stage map is the canonical curriculum order; JSON activity-array order is not.
 */
object LessonActivityOrdering {
    fun order(
        lesson: LessonContent,
        sourceActivities: List<ActivityTask>,
    ): List<ActivityTask> {
        if (lesson.stageMap.isEmpty()) return sourceActivities

        val sourceById = sourceActivities.associateBy { it.activityId }
        require(sourceById.size == sourceActivities.size) {
            "Activity IDs must be unique in lesson ${lesson.lessonId}"
        }

        val stagedIds = lesson.stageMap.flatMap { it.activityIds }
        require(stagedIds.size == stagedIds.distinct().size) {
            "An activity may appear in only one stage of lesson ${lesson.lessonId}"
        }
        require(stagedIds.toSet() == sourceById.keys) {
            "The stage map must reference every lesson activity exactly once in lesson ${lesson.lessonId}"
        }

        return stagedIds.map { activityId ->
            val activity = checkNotNull(sourceById[activityId])
            val owningStage = lesson.stageMap.first { activityId in it.activityIds }
            require(activity.stageId == owningStage.stageId) {
                "Activity $activityId declares stage ${activity.stageId}, but is linked to ${owningStage.stageId}"
            }
            activity
        }
    }
}
