package com.mathadventure.app.presentation.pilot

import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.AdaptiveLearningEngine
import com.mathadventure.app.core.learning.AdaptiveSupportTip
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.core.learning.FeedbackPresentation
import com.mathadventure.app.core.learning.SkillEvidenceRecord
import com.mathadventure.app.core.learning.ActivityInteractionStatus
import com.mathadventure.app.data.content.PilotContentPack
import com.mathadventure.app.data.content.LearningTrailBuilder
import com.mathadventure.app.data.content.LearningTrailSummary
import com.mathadventure.app.data.local.PilotSessionEntity
import com.mathadventure.app.data.progress.PilotProgressRepository

/** Immutable identity captured by a renderer when it emits an interaction-draft update. */
data class InteractionDraftTarget(
    val activityId: String,
    val isReviewMode: Boolean,
    val sessionId: String?,
    val packId: String?,
    val contentReleaseId: String?,
)

/** Immutable learner-facing snapshot; derived fields are computed from the same source state. */
data class PilotAppUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val activities: List<ActivityTask> = emptyList(),
    val pack: PilotContentPack? = null,
    val latestSession: PilotSessionEntity? = null,
    val skillEvidence: Map<String, SkillEvidenceRecord> = emptyMap(),
    val completedActivityIds: Set<String> = emptySet(),
    val currentTappedIds: List<String> = emptyList(),
    val currentInteractionDraftJson: String? = null,
    val currentFeedback: FeedbackPresentation? = null,
    val currentHint: String? = null,
    val currentEvaluation: EvaluationResult? = null,
    val isCurrentCorrect: Boolean = false,
    val interactionStatus: ActivityInteractionStatus = ActivityInteractionStatus.INITIAL,
    val reviewActivityId: String? = null,
    val reviewHintsUsed: Int = 0,
) {
    val isReviewMode: Boolean
        get() = reviewActivityId != null

    val currentActivity: ActivityTask?
        get() = if (reviewActivityId != null) activities.firstOrNull { it.activityId == reviewActivityId }
            else latestSession?.activeActivityIndex?.let(activities::getOrNull)

    /** Stable owner token captured by a board so late callbacks cannot target a newer activity/session. */
    val interactionDraftTarget: InteractionDraftTarget?
        get() {
            val task = currentActivity ?: return null
            return InteractionDraftTarget(
                activityId = task.activityId,
                isReviewMode = isReviewMode,
                sessionId = latestSession?.sessionId,
                packId = pack?.packId,
                contentReleaseId = pack?.contentReleaseId,
            )
        }

    val hasActiveSession: Boolean
        get() = latestSession?.status == PilotProgressRepository.STATUS_ACTIVE

    val currentActivityNumber: Int
        get() = if (isReviewMode) activities.indexOfFirst { it.activityId == reviewActivityId } + 1
            else (latestSession?.activeActivityIndex ?: 0) + 1

    val currentHintsUsed: Int
        get() = if (isReviewMode) reviewHintsUsed else latestSession?.hintsUsedForCurrentActivity ?: 0

    /** Learner-facing lesson map derived from local completion and attempt evidence. */
    val learningTrail: LearningTrailSummary
        get() {
            val currentPack = pack ?: return LearningTrailSummary.EMPTY
            val activeIndex = latestSession
                ?.takeIf { it.status == PilotProgressRepository.STATUS_ACTIVE }
                ?.activeActivityIndex
            return LearningTrailBuilder.build(
                lessons = currentPack.lessons,
                activities = activities,
                activeActivityIndex = activeIndex,
                completedActivityIds = completedActivityIds,
                skillEvidence = skillEvidence,
            )
        }

    /** Optional warm-up cue; absent when the evidence is sparse or the graph is only a draft. */
    val adaptiveSupportTip: AdaptiveSupportTip?
        get() {
            if (isReviewMode) return null
            val task = currentActivity ?: return null
            val graph = pack?.skillGraph ?: return null
            return AdaptiveLearningEngine.supportForActivity(task, graph, skillEvidence)
        }
}
