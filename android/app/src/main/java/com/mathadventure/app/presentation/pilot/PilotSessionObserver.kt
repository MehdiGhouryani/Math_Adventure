package com.mathadventure.app.presentation.pilot

import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.RecordedActivityAttempt
import com.mathadventure.app.core.learning.SkillEvidenceRecord
import com.mathadventure.app.core.learning.tapSequenceObjectIds
import com.mathadventure.app.data.content.PilotContentPack
import com.mathadventure.app.data.local.PilotSessionEntity
import com.mathadventure.app.data.progress.CountSequenceDraftState
import com.mathadventure.app.data.progress.PilotProgressRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

internal fun ActivityTask.interactionDraftType(): String? = when (val activityPrompt = prompt) {
    is ActivityPrompt.CompareSets -> PilotProgressRepository.DRAFT_TYPE_PAIRING
    is ActivityPrompt.DataGrid -> PilotProgressRepository.DRAFT_TYPE_DATA_GRID
    is ActivityPrompt.CombineGroups -> PilotProgressRepository.DRAFT_TYPE_COMBINE
    is ActivityPrompt.RemoveObjects -> PilotProgressRepository.DRAFT_TYPE_REMOVE
    is ActivityPrompt.ShapeQuestion ->
        if (activityPrompt.questionMode == "sides" || activityPrompt.questionMode == "corners" || activityPrompt.questionMode == "rods" || activityPrompt.questionMode == "edges")
            PilotProgressRepository.DRAFT_TYPE_SHAPE_FEATURES else null
    is ActivityPrompt.CategorySort ->
        if (activityPrompt.items.isNotEmpty()) PilotProgressRepository.DRAFT_TYPE_CATEGORY_SORT else null
    is ActivityPrompt.TraceNumber -> PilotProgressRepository.DRAFT_TYPE_NUMBER_TRACE
    else -> null
}

internal data class SessionObservation(
    val session: PilotSessionEntity?,
    val evidence: Map<String, SkillEvidenceRecord>,
    val completedActivityIds: Set<String>,
    val countSequenceDraft: CountSequenceDraftState,
    val latestAttempt: RecordedActivityAttempt?,
    val interactionDraftJson: String?,
    val activityDraftUpdatedAtEpochMillis: Long? = null,
    val activityDraftLastEvaluationResult: String? = null,
)

internal class PilotSessionObserver(
    private val progressRepository: PilotProgressRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observe(pack: PilotContentPack): Flow<SessionObservation> =
        progressRepository.observeLatestSession(pack.packId, pack.contentReleaseId)
            .flatMapLatest { session ->
                if (session == null) {
                    flowOf(SessionObservation(null, emptyMap(), emptySet(), CountSequenceDraftState(), null, null))
                } else {
                    val evidenceFlow = progressRepository.observeSkillEvidenceForPack(pack.packId, pack.contentReleaseId)
                    val completedFlow = progressRepository.observeCompletedActivityIdsForPack(pack.packId, pack.contentReleaseId)
                    val activeTask = pack.activities.getOrNull(session.activeActivityIndex)
                    if (activeTask == null) {
                        combine(evidenceFlow, completedFlow) { evidence, completed ->
                            SessionObservation(session, evidence, completed.toSet(), CountSequenceDraftState(), null, null)
                        }
                    } else {
                        val attemptFlow = progressRepository.observeLatestAttempt(session.sessionId, activeTask.activityId)
                        val activityDraftFlow = progressRepository.observeActivityDraftState(session.sessionId, activeTask.activityId)
                        val tapSequenceIds = activeTask.prompt.tapSequenceObjectIds()
                        if (tapSequenceIds != null) {
                            combine(
                                evidenceFlow,
                                completedFlow,
                                progressRepository.observeCountSequenceDraft(
                                    session.sessionId,
                                    activeTask.activityId,
                                    tapSequenceIds,
                                ),
                                attemptFlow,
                                activityDraftFlow,
                            ) { evidence, completed, draft, attempt, activityDraft ->
                                SessionObservation(
                                    session,
                                    evidence,
                                    completed.toSet(),
                                    draft,
                                    attempt,
                                    null,
                                    activityDraft?.updatedAtEpochMillis,
                                    activityDraft?.lastEvaluationResult,
                                )
                            }
                        } else {
                            val draftType = activeTask.interactionDraftType()
                            combine(evidenceFlow, completedFlow, attemptFlow, activityDraftFlow) { evidence, completed, attempt, activityDraft ->
                                SessionObservation(
                                    session,
                                    evidence,
                                    completed.toSet(),
                                    CountSequenceDraftState(),
                                    attempt,
                                    activityDraft?.takeIf { it.draftType == draftType }?.stateJson,
                                    activityDraft?.updatedAtEpochMillis,
                                    activityDraft?.lastEvaluationResult,
                                )
                            }
                        }
                    }
                }
            }
}
