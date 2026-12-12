package com.mathadventure.app.data.progress

import androidx.room.withTransaction
import com.mathadventure.app.core.learning.ActivityResponse
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.core.learning.RecordedActivityAttempt
import com.mathadventure.app.core.learning.tapSequenceObjectIds
import com.mathadventure.app.data.local.MathAdventureDatabase
import com.mathadventure.app.data.local.ReviewAttemptEntity
import com.mathadventure.app.data.local.ReviewDraftEntity
import org.json.JSONArray

/**
 * Owns release-scoped review attempts and drafts.
 *
 * All writes remain transactional and isolated from pilot_sessions,
 * completed_activities, activity_drafts and the main skill-evidence stream.
 */
internal class PilotReviewRepository(
    private val database: MathAdventureDatabase,
    private val now: () -> Long,
    private val newId: () -> String,
) {
    private val dao = database.pilotSessionDao()

    suspend fun getReviewDraft(
        packId: String,
        contentReleaseId: String,
        task: ActivityTask,
    ): ReviewDraftState {
        val row = dao.getReviewDraft(packId, contentReleaseId, task.activityId) ?: return ReviewDraftState()
        val validIds = task.prompt.tapSequenceObjectIds().orEmpty()
        val selected = if (row.draftType == ProgressDraftContract.COUNT_SEQUENCE_TAPS && validIds.isNotEmpty()) {
            runCatching { JSONArray(row.stateJson).toStringList() }.getOrDefault(emptyList())
                .takeIf { values ->
                    values.size <= validIds.size && values.all(String::isNotBlank) &&
                        values.distinct().size == values.size && validIds.toSet().containsAll(values)
                }.orEmpty()
        } else emptyList()
        val lastResult = row.lastEvaluationResult?.let { value ->
            runCatching { EvaluationResult.valueOf(value) }.getOrNull()
        }?.takeIf { it == EvaluationResult.INCORRECT }
        val hints = row.hintsUsed.coerceIn(0, task.hintsFa.size)
        return ReviewDraftState(
            selectedObjectIds = selected,
            lastEvaluationResult = lastResult,
            hintsUsed = hints,
            lastHintTextFa = row.lastHintTextFa.takeIf { hints > 0 },
            interactionDraftJson = row.stateJson.takeIf { row.draftType in ProgressDraftContract.INTERACTION_DRAFT_TYPES },
            updatedAtEpochMillis = row.updatedAtEpochMillis,
        )
    }

    /** Review drafts are scoped to a content release and never touch main-session drafts. */
    suspend fun saveReviewDraft(
        packId: String,
        contentReleaseId: String,
        task: ActivityTask,
        selectedObjectIds: List<String>,
        lastEvaluationResult: EvaluationResult?,
        hintsUsed: Int,
        lastHintTextFa: String?,
    ) = database.withTransaction {
        require(packId.isNotBlank() && contentReleaseId.isNotBlank())
        require(hintsUsed in 0..task.hintsFa.size) { "Review hint count is out of range" }
        require(lastHintTextFa == null || lastHintTextFa.isNotBlank())
        require(lastEvaluationResult == null || lastEvaluationResult == EvaluationResult.INCORRECT)
        val validIds = task.prompt.tapSequenceObjectIds().orEmpty()
        require(selectedObjectIds.size <= validIds.size) { "Review draft contains too many objects" }
        require(selectedObjectIds.all(String::isNotBlank) && selectedObjectIds.distinct().size == selectedObjectIds.size)
        require(validIds.toSet().containsAll(selectedObjectIds)) { "Review draft contains an unknown object ID" }
        val existing = dao.getReviewDraft(packId, contentReleaseId, task.activityId)
        val previousAttempt = dao.getLatestReviewAttempt(packId, contentReleaseId, task.activityId)
        val timestamp = maxOf(
            now(),
            (existing?.updatedAtEpochMillis ?: 0L) + 1L,
            (previousAttempt?.submittedAtEpochMillis ?: 0L) + 1L,
        )
        val hasUnresolvedIncorrectAttempt = previousAttempt?.evaluationResult == EvaluationResult.INCORRECT.name
        val countSequence = task.prompt.tapSequenceObjectIds() != null
        val existingInteraction = existing?.takeIf { it.draftType in ProgressDraftContract.INTERACTION_DRAFT_TYPES }
        val draftType = when {
            countSequence -> ProgressDraftContract.COUNT_SEQUENCE_TAPS
            existingInteraction != null -> existingInteraction.draftType
            else -> ProgressDraftContract.REVIEW_STATE
        }
        val stateJson = when {
            countSequence -> JSONArray(selectedObjectIds).toString()
            existingInteraction != null -> existingInteraction.stateJson
            else -> JSONArray().toString()
        }
        require(stateJson.length <= ProgressDraftContract.MAX_JSON_LENGTH) { "Review draft is too large" }

        if (selectedObjectIds.isEmpty() && lastEvaluationResult == null && hintsUsed == 0 && lastHintTextFa == null &&
            existingInteraction == null && !hasUnresolvedIncorrectAttempt
        ) {
            dao.deleteReviewDraft(packId, contentReleaseId, task.activityId)
        } else {
            dao.upsertReviewDraft(
                ReviewDraftEntity(
                    packId = packId,
                    contentReleaseId = contentReleaseId,
                    activityId = task.activityId,
                    draftType = draftType,
                    stateJson = stateJson,
                    lastEvaluationResult = lastEvaluationResult?.name,
                    hintsUsed = hintsUsed,
                    lastHintTextFa = lastHintTextFa,
                    updatedAtEpochMillis = timestamp,
                ),
            )
        }
    }

    /** Review interactions persist in review_drafts and never touch the main learning session. */
    suspend fun saveReviewInteractionDraft(
        packId: String,
        contentReleaseId: String,
        task: ActivityTask,
        draftType: String,
        compactState: String,
    ) = database.withTransaction {
        require(packId.isNotBlank() && contentReleaseId.isNotBlank())
        require(draftType in ProgressDraftContract.INTERACTION_DRAFT_TYPES) { "Unknown review interaction draft type" }
        require(compactState.length <= ProgressDraftContract.MAX_JSON_LENGTH) { "Review interaction draft is too large" }
        val existing = dao.getReviewDraft(packId, contentReleaseId, task.activityId)
        val previousAttempt = dao.getLatestReviewAttempt(packId, contentReleaseId, task.activityId)
        val timestamp = maxOf(
            now(),
            (existing?.updatedAtEpochMillis ?: 0L) + 1L,
            (previousAttempt?.submittedAtEpochMillis ?: 0L) + 1L,
        )
        val hints = existing?.hintsUsed ?: 0
        val lastHint = existing?.lastHintTextFa
        val hasUnresolvedIncorrectAttempt = previousAttempt?.evaluationResult == EvaluationResult.INCORRECT.name
        if (compactState.isBlank() && hints == 0 && lastHint == null && !hasUnresolvedIncorrectAttempt) {
            dao.deleteReviewDraft(packId, contentReleaseId, task.activityId)
        } else {
            dao.upsertReviewDraft(
                ReviewDraftEntity(
                    packId = packId,
                    contentReleaseId = contentReleaseId,
                    activityId = task.activityId,
                    draftType = if (compactState.isBlank()) ProgressDraftContract.REVIEW_STATE else draftType,
                    stateJson = if (compactState.isBlank()) JSONArray().toString() else compactState,
                    lastEvaluationResult = null,
                    hintsUsed = hints,
                    lastHintTextFa = lastHint,
                    updatedAtEpochMillis = timestamp,
                ),
            )
        }
    }

    /**
     * Records a review attempt in its own table. It intentionally does not update completed_activities,
     * pilot_sessions, or the main-session evidence stream.
     */
    suspend fun recordReviewAttempt(
        packId: String,
        contentReleaseId: String,
        task: ActivityTask,
        response: ActivityResponse,
        result: EvaluationResult,
        hintsUsed: Int,
        lastHintTextFa: String?,
    ) = database.withTransaction {
        require(packId.isNotBlank() && contentReleaseId.isNotBlank())
        require(result == EvaluationResult.CORRECT || result == EvaluationResult.INCORRECT)
        require(hintsUsed in 0..task.hintsFa.size)
        val tapSequenceIds = task.prompt.tapSequenceObjectIds()
        val orderedResponse = if (tapSequenceIds != null) {
            response as? ActivityResponse.OrderedIds ?: error("Tap-sequence activity requires an ordered ID response")
        } else null
        orderedResponse?.let { ordered ->
            check(ordered.values.size == tapSequenceIds!!.size)
            check(ordered.values.distinct().size == ordered.values.size &&
                ordered.values.toSet() == tapSequenceIds!!.toSet())
        }
        val responseJson = response.toJson().toString()
        require(responseJson.length <= ProgressDraftContract.MAX_JSON_LENGTH) { "Review response is too large" }
        val previousAttempt = dao.getLatestReviewAttempt(packId, contentReleaseId, task.activityId)
        val existingDraft = dao.getReviewDraft(packId, contentReleaseId, task.activityId)
        val timestamp = maxOf(
            now(),
            (previousAttempt?.submittedAtEpochMillis ?: 0L) + 1L,
            (existingDraft?.updatedAtEpochMillis ?: 0L) + 1L,
        )
        dao.insertReviewAttempt(
            ReviewAttemptEntity(
                attemptId = newId(),
                packId = packId,
                contentReleaseId = contentReleaseId,
                activityId = task.activityId,
                skillIdsJson = JSONArray(task.skillIds).toString(),
                responseJson = responseJson,
                evaluationResult = result.name,
                hintsUsed = hintsUsed,
                submittedAtEpochMillis = timestamp,
            ),
        )
        if (result == EvaluationResult.CORRECT) {
            dao.deleteReviewDraft(packId, contentReleaseId, task.activityId)
        } else {
            val selected = orderedResponse?.values.orEmpty()
            val existingInteraction = existingDraft?.takeIf { it.draftType in ProgressDraftContract.INTERACTION_DRAFT_TYPES }
            dao.upsertReviewDraft(
                ReviewDraftEntity(
                    packId = packId,
                    contentReleaseId = contentReleaseId,
                    activityId = task.activityId,
                    draftType = when {
                        tapSequenceIds != null -> ProgressDraftContract.COUNT_SEQUENCE_TAPS
                        existingInteraction != null -> existingInteraction.draftType
                        else -> ProgressDraftContract.REVIEW_STATE
                    },
                    stateJson = when {
                        tapSequenceIds != null -> JSONArray(selected).toString()
                        existingInteraction != null -> existingInteraction.stateJson
                        else -> JSONArray().toString()
                    },
                    lastEvaluationResult = EvaluationResult.INCORRECT.name,
                    hintsUsed = hintsUsed,
                    lastHintTextFa = lastHintTextFa,
                    updatedAtEpochMillis = timestamp,
                ),
            )
        }
    }

    suspend fun getReviewAttemptCount(packId: String, contentReleaseId: String, activityId: String): Int =
        dao.countReviewAttempts(packId, contentReleaseId, activityId)

    suspend fun getLatestReviewAttempt(
        packId: String,
        contentReleaseId: String,
        activityId: String,
    ): RecordedActivityAttempt? =
        dao.getLatestReviewAttempt(packId, contentReleaseId, activityId)?.toRecordedActivityAttempt()
}
