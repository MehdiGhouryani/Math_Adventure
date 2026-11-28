package com.mathadventure.app.data.progress

import androidx.room.withTransaction
import com.mathadventure.app.core.learning.ActivityResponse
import com.mathadventure.app.core.learning.RecordedActivityAttempt
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.ActivityAttemptEvidence
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.core.learning.SkillEvidenceAggregator
import com.mathadventure.app.core.learning.SkillEvidenceRecord
import com.mathadventure.app.data.local.ActivityAttemptEntity
import com.mathadventure.app.data.local.ActivityDraftEntity
import com.mathadventure.app.data.local.CompletedActivityEntity
import com.mathadventure.app.data.local.MathAdventureDatabase
import com.mathadventure.app.data.local.PilotSessionEntity
import com.mathadventure.app.data.local.ReviewAttemptEntity
import com.mathadventure.app.data.local.ReviewDraftEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class CountSequenceDraftState(
    val selectedObjectIds: List<String> = emptyList(),
    val lastEvaluationResult: EvaluationResult? = null,
)

data class ReviewDraftState(
    val selectedObjectIds: List<String> = emptyList(),
    val lastEvaluationResult: EvaluationResult? = null,
    val hintsUsed: Int = 0,
    val lastHintTextFa: String? = null,
    val interactionDraftJson: String? = null,
)

/**
 * Local-first progress repository for the pilot pack.
 * It records attempts and completed activities only; it never assigns mastery.
 */
class PilotProgressRepository(
    private val database: MathAdventureDatabase,
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    private val dao = database.pilotSessionDao()

    fun observeLatestSession(packId: String, contentReleaseId: String): Flow<PilotSessionEntity?> =
        dao.observeLatestSession(packId, contentReleaseId)

    /** Persists non-scored lesson-stage acknowledgements in the existing session-scoped draft table.
     * Synthetic IDs are namespaced and cannot collide with executable activity IDs.
     */
    suspend fun recordLessonStageMilestone(
        sessionId: String,
        lessonId: String,
        stageId: String,
        milestone: String,
    ) = database.withTransaction {
        require(lessonId.isNotBlank())
        require(stageId in setOf("story_context", "learning_evidence"))
        require(milestone == "acknowledged" || milestone == "reviewed")
        val session = dao.getSession(sessionId) ?: error("Session not found: $sessionId")
        val syntheticActivityId = stageMilestoneKey(lessonId, stageId)
        val timestamp = maxOf(now(), session.updatedAtEpochMillis + 1L)
        val payload = JSONObject().put("lessonId", lessonId).put("stageId", stageId)
            .put("milestone", milestone).put("recordedAtEpochMillis", timestamp).toString()
        dao.upsertActivityDraft(
            ActivityDraftEntity(
                sessionId = sessionId,
                activityId = syntheticActivityId,
                draftType = DRAFT_TYPE_LESSON_STAGE_MILESTONE,
                stateJson = payload,
                lastEvaluationResult = null,
                updatedAtEpochMillis = timestamp,
            ),
        )
        dao.updateSession(session.copy(updatedAtEpochMillis = timestamp))
    }

    suspend fun getLessonStageMilestone(
        sessionId: String, lessonId: String, stageId: String,
    ): String? = dao.getActivityDraft(sessionId, stageMilestoneKey(lessonId, stageId))
        ?.takeIf { it.draftType == DRAFT_TYPE_LESSON_STAGE_MILESTONE }
        ?.let { runCatching { JSONObject(it.stateJson).optString("milestone").takeIf(String::isNotBlank) }.getOrNull() }

    private fun stageMilestoneKey(lessonId: String, stageId: String) =
        "__lesson_stage__:$lessonId:$stageId"

    fun observeAttempts(sessionId: String): Flow<List<ActivityAttemptEntity>> = dao.observeAttempts(sessionId)

    /** Most recent attempt for the active activity; used to restore feedback after process death. */
    fun observeLatestAttempt(sessionId: String, activityId: String): Flow<RecordedActivityAttempt?> =
        dao.observeLatestAttempt(sessionId, activityId).map { it?.toRecordedActivityAttempt() }

    suspend fun getLatestAttempt(sessionId: String, activityId: String): RecordedActivityAttempt? =
        dao.getLatestAttempt(sessionId, activityId)?.toRecordedActivityAttempt()


    /** Completed activities are observed separately from attempts; an incorrect attempt is not completion. */
    fun observeCompletedActivityIds(sessionId: String): Flow<List<String>> =
        dao.observeCompletedActivityIds(sessionId)

    suspend fun getCompletedActivityIds(sessionId: String): Set<String> =
        dao.getCompletedActivityIds(sessionId).toSet()


    fun observeCompletedActivityIdsForPack(packId: String, contentReleaseId: String): Flow<List<String>> =
        dao.observeCompletedActivityIdsForPack(packId, contentReleaseId)

    suspend fun getCompletedActivityIdsForPack(packId: String, contentReleaseId: String): Set<String> =
        dao.getCompletedActivityIdsForPack(packId, contentReleaseId).toSet()

    /** Restores the ordered taps for CountSequence without counting them as an answer attempt. */
    fun observeCountSequenceDraft(
        sessionId: String,
        activityId: String,
        validObjectIds: List<String>,
    ): Flow<CountSequenceDraftState> =
        dao.observeActivityDraft(sessionId, activityId).map { it.toCountSequenceDraft(validObjectIds) }

    /** Observes compact, renderer-specific draft state in the existing Room v5 table. */
    fun observeInteractionDraft(sessionId: String, activityId: String, draftType: String): Flow<String?> =
        dao.observeActivityDraft(sessionId, activityId).map { row ->
            row?.takeIf { it.draftType == draftType }?.stateJson
        }

    /**
     * Persists an unfinished whitelisted interaction without recording an answer attempt.
     * This reuses activity_drafts and therefore does not require a Room schema migration.
     */
    suspend fun saveInteractionDraft(
        sessionId: String,
        activityIds: List<String>,
        activityId: String,
        draftType: String,
        compactState: String,
    ) = database.withTransaction {
        require(draftType in INTERACTION_DRAFT_TYPES) { "Unknown interaction draft type" }
        require(activityIds.isNotEmpty() && activityIds.distinct().size == activityIds.size)
        require(compactState.length <= MAX_DRAFT_JSON_LENGTH) { "Interaction draft is too large" }
        val session = dao.getSession(sessionId) ?: error("Session not found: $sessionId")
        check(session.status == STATUS_ACTIVE) { "Cannot save a draft in a completed session" }
        check(session.activeActivityIndex in activityIds.indices)
        check(activityIds[session.activeActivityIndex] == activityId) {
            "Draft activity does not match the active session activity"
        }
        if (compactState.isBlank()) {
            dao.deleteActivityDraft(sessionId, activityId)
        } else {
            val timestamp = maxOf(now(), session.updatedAtEpochMillis + 1L)
            dao.upsertActivityDraft(
                ActivityDraftEntity(
                    sessionId = sessionId,
                    activityId = activityId,
                    draftType = draftType,
                    stateJson = compactState,
                    lastEvaluationResult = null,
                    updatedAtEpochMillis = timestamp,
                ),
            )
            dao.updateSession(session.copy(updatedAtEpochMillis = timestamp))
        }
    }

    /** Reads a draft before allowing input, avoiding a fast-tap race with the first Flow emission. */
    suspend fun getCountSequenceDraft(
        sessionId: String,
        activityId: String,
        validObjectIds: List<String>,
    ): CountSequenceDraftState = dao.getActivityDraft(sessionId, activityId).toCountSequenceDraft(validObjectIds)

    suspend fun getReviewDraft(
        packId: String,
        contentReleaseId: String,
        task: ActivityTask,
    ): ReviewDraftState {
        val row = dao.getReviewDraft(packId, contentReleaseId, task.activityId) ?: return ReviewDraftState()
        val validIds = (task.prompt as? com.mathadventure.app.core.learning.ActivityPrompt.CountSequence)
            ?.objectIds.orEmpty()
        val selected = if (row.draftType == DRAFT_TYPE_COUNT_SEQUENCE_TAPS && validIds.isNotEmpty()) {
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
            interactionDraftJson = row.stateJson.takeIf { row.draftType in INTERACTION_DRAFT_TYPES },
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
        val validIds = (task.prompt as? com.mathadventure.app.core.learning.ActivityPrompt.CountSequence)
            ?.objectIds.orEmpty()
        require(selectedObjectIds.size <= validIds.size) { "Review draft contains too many objects" }
        require(selectedObjectIds.all(String::isNotBlank) && selectedObjectIds.distinct().size == selectedObjectIds.size)
        require(validIds.toSet().containsAll(selectedObjectIds)) { "Review draft contains an unknown object ID" }
        val existing = dao.getReviewDraft(packId, contentReleaseId, task.activityId)
        val countSequence = task.prompt is com.mathadventure.app.core.learning.ActivityPrompt.CountSequence
        val existingInteraction = existing?.takeIf { it.draftType in INTERACTION_DRAFT_TYPES }
        val draftType = when {
            countSequence -> DRAFT_TYPE_COUNT_SEQUENCE_TAPS
            existingInteraction != null -> existingInteraction.draftType
            else -> DRAFT_TYPE_REVIEW_STATE
        }
        val stateJson = when {
            countSequence -> JSONArray(selectedObjectIds).toString()
            existingInteraction != null -> existingInteraction.stateJson
            else -> JSONArray().toString()
        }
        require(stateJson.length <= MAX_DRAFT_JSON_LENGTH) { "Review draft is too large" }

        if (selectedObjectIds.isEmpty() && lastEvaluationResult == null && hintsUsed == 0 && lastHintTextFa == null && existingInteraction == null) {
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
                    updatedAtEpochMillis = now(),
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
        require(draftType in INTERACTION_DRAFT_TYPES) { "Unknown review interaction draft type" }
        require(compactState.length <= MAX_DRAFT_JSON_LENGTH) { "Review interaction draft is too large" }
        val existing = dao.getReviewDraft(packId, contentReleaseId, task.activityId)
        val hints = existing?.hintsUsed ?: 0
        val lastHint = existing?.lastHintTextFa
        if (compactState.isBlank() && hints == 0 && lastHint == null) {
            dao.deleteReviewDraft(packId, contentReleaseId, task.activityId)
        } else {
            dao.upsertReviewDraft(
                ReviewDraftEntity(
                    packId = packId,
                    contentReleaseId = contentReleaseId,
                    activityId = task.activityId,
                    draftType = if (compactState.isBlank()) DRAFT_TYPE_REVIEW_STATE else draftType,
                    stateJson = if (compactState.isBlank()) JSONArray().toString() else compactState,
                    lastEvaluationResult = existing?.lastEvaluationResult,
                    hintsUsed = hints,
                    lastHintTextFa = lastHint,
                    updatedAtEpochMillis = now(),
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
        val countPrompt = task.prompt as? com.mathadventure.app.core.learning.ActivityPrompt.CountSequence
        val orderedResponse = if (countPrompt != null) {
            response as? ActivityResponse.OrderedIds ?: error("CountSequence requires an ordered object response")
        } else null
        orderedResponse?.let { ordered ->
            check(ordered.values.size == countPrompt!!.objectIds.size)
            check(ordered.values.distinct().size == ordered.values.size &&
                ordered.values.toSet() == countPrompt!!.objectIds.toSet())
        }
        val responseJson = response.toJson().toString()
        require(responseJson.length <= MAX_DRAFT_JSON_LENGTH) { "Review response is too large" }
        val previousAttempt = dao.getLatestReviewAttempt(packId, contentReleaseId, task.activityId)
        val timestamp = maxOf(now(), (previousAttempt?.submittedAtEpochMillis ?: 0L) + 1L)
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
            val existingDraft = dao.getReviewDraft(packId, contentReleaseId, task.activityId)
            val existingInteraction = existingDraft?.takeIf { it.draftType in INTERACTION_DRAFT_TYPES }
            dao.upsertReviewDraft(
                ReviewDraftEntity(
                    packId = packId,
                    contentReleaseId = contentReleaseId,
                    activityId = task.activityId,
                    draftType = when {
                        countPrompt != null -> DRAFT_TYPE_COUNT_SEQUENCE_TAPS
                        existingInteraction != null -> existingInteraction.draftType
                        else -> DRAFT_TYPE_REVIEW_STATE
                    },
                    stateJson = when {
                        countPrompt != null -> JSONArray(selected).toString()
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

    /**
     * Saves a whitelisted CountSequence draft. The draft is not an attempt and does not
     * contribute to skill evidence until the complete answer is submitted.
     */
    suspend fun saveCountSequenceDraft(
        sessionId: String,
        activityIds: List<String>,
        activityId: String,
        selectedObjectIds: List<String>,
        validObjectIds: List<String>,
    ) = database.withTransaction {
        require(activityIds.isNotEmpty() && activityIds.distinct().size == activityIds.size) {
            "Activity IDs must be non-empty and unique"
        }
        require(validObjectIds.isNotEmpty() && validObjectIds.all(String::isNotBlank) && validObjectIds.distinct().size == validObjectIds.size) {
            "Valid object IDs must be non-empty and unique"
        }
        require(selectedObjectIds.size <= validObjectIds.size) { "Draft contains too many selected objects" }
        require(selectedObjectIds.all(String::isNotBlank) && selectedObjectIds.distinct().size == selectedObjectIds.size) {
            "Selected object IDs must be non-empty and unique"
        }
        require(validObjectIds.toSet().containsAll(selectedObjectIds)) { "Draft contains an unknown object ID" }
        require(JSONArray(selectedObjectIds).toString().length <= MAX_DRAFT_JSON_LENGTH) {
            "Activity draft is too large"
        }

        val session = dao.getSession(sessionId) ?: error("Session not found: $sessionId")
        check(session.status == STATUS_ACTIVE) { "Cannot save a draft in a completed session" }
        check(session.activeActivityIndex in activityIds.indices) { "Session activity index is out of range" }
        check(activityIds[session.activeActivityIndex] == activityId) {
            "Draft activity does not match the active session activity"
        }

        if (selectedObjectIds.isEmpty()) {
            dao.deleteActivityDraft(sessionId, activityId)
            return@withTransaction
        }

        val timestamp = maxOf(now(), session.updatedAtEpochMillis + 1L)
        dao.upsertActivityDraft(
            ActivityDraftEntity(
                sessionId = sessionId,
                activityId = activityId,
                draftType = DRAFT_TYPE_COUNT_SEQUENCE_TAPS,
                stateJson = JSONArray(selectedObjectIds).toString(),
                lastEvaluationResult = null,
                updatedAtEpochMillis = timestamp,
            ),
        )
        dao.updateSession(session.copy(updatedAtEpochMillis = timestamp))
    }

    suspend fun clearActivityDraft(sessionId: String, activityId: String) = database.withTransaction {
        dao.deleteActivityDraft(sessionId, activityId)
    }

    /** Derived evidence view; it never writes or assigns a mastery status. */
    fun observeSkillEvidence(sessionId: String): Flow<Map<String, SkillEvidenceRecord>> =
        dao.observeAttempts(sessionId).map { rows ->
            SkillEvidenceAggregator.aggregate(
                rows.map { row ->
                    ActivityAttemptEvidence(
                        activityId = row.activityId,
                        skillIds = JSONArray(row.skillIdsJson).toStringList(),
                        evaluationResult = EvaluationResult.valueOf(row.evaluationResult),
                        hintsUsed = row.hintsUsed,
                    )
                },
            )
        }


    fun observeSkillEvidenceForPack(packId: String, contentReleaseId: String): Flow<Map<String, SkillEvidenceRecord>> =
        dao.observeAttemptsForPack(packId, contentReleaseId).map { rows ->
            SkillEvidenceAggregator.aggregate(
                rows.map { row ->
                    ActivityAttemptEvidence(
                        activityId = row.activityId,
                        skillIds = JSONArray(row.skillIdsJson).toStringList(),
                        evaluationResult = EvaluationResult.valueOf(row.evaluationResult),
                        hintsUsed = row.hintsUsed,
                    )
                },
            )
        }

    suspend fun normalizeLatestSession(
        packId: String,
        contentReleaseId: String,
        contentSchemaVersion: String,
        activityIds: List<String>,
    ): PilotSessionEntity? {
        require(packId.isNotBlank()) { "packId must not be blank" }
        require(contentReleaseId.isNotBlank()) { "contentReleaseId must not be blank" }
        require(contentSchemaVersion.isNotBlank()) { "contentSchemaVersion must not be blank" }
        require(activityIds.isNotEmpty()) { "A session needs at least one activity" }
        require(activityIds.distinct().size == activityIds.size) { "Activity IDs must be unique" }
        return database.withTransaction {
            val latest = dao.getLatestSession(packId, contentReleaseId) ?: return@withTransaction null
            check(latest.contentSchemaVersion == contentSchemaVersion) {
                "The stored session schema does not match this content release"
            }
            if (latest.status != STATUS_ACTIVE) return@withTransaction latest
            normalizeCompletedPrefix(latest, activityIds)
        }
    }

    suspend fun startOrResume(
        packId: String,
        contentReleaseId: String,
        contentSchemaVersion: String,
        activityIds: List<String>,
    ): PilotSessionEntity {
        require(packId.isNotBlank()) { "packId must not be blank" }
        require(contentReleaseId.isNotBlank()) { "contentReleaseId must not be blank" }
        require(contentSchemaVersion.isNotBlank()) { "contentSchemaVersion must not be blank" }
        require(activityIds.isNotEmpty()) { "A session needs at least one activity" }
        require(activityIds.distinct().size == activityIds.size) { "Activity IDs must be unique" }

        return database.withTransaction {
            val latest = dao.getLatestSession(packId, contentReleaseId)
            latest?.let {
                check(it.contentSchemaVersion == contentSchemaVersion) {
                    "The stored session schema does not match this content release"
                }
            }
            val active = if (latest?.status == STATUS_ACTIVE) latest else null
            val session = active ?: newSession(packId, contentReleaseId, contentSchemaVersion, latest?.updatedAtEpochMillis)
            if (active == null) dao.insertSession(session)
            normalizeCompletedPrefix(session, activityIds)
        }
    }

    suspend fun startNewSession(
        packId: String,
        contentReleaseId: String,
        contentSchemaVersion: String,
        startActivityIndex: Int = 0,
    ): PilotSessionEntity = database.withTransaction {
        require(packId.isNotBlank())
        require(contentReleaseId.isNotBlank())
        require(contentSchemaVersion.isNotBlank())
        require(startActivityIndex >= 0) { "startActivityIndex cannot be negative" }
        val previous = dao.getLatestSession(packId, contentReleaseId)
        previous?.let {
            check(it.contentSchemaVersion == contentSchemaVersion) {
                "The stored session schema does not match this content release"
            }
        }
        val session = newSession(
            packId,
            contentReleaseId,
            contentSchemaVersion,
            previous?.updatedAtEpochMillis,
            startActivityIndex,
        )
        dao.insertSession(session)
        previous?.let { dao.deleteDraftsForSession(it.sessionId) }
        session
    }

    suspend fun recordAttempt(
        sessionId: String,
        task: ActivityTask,
        activityIds: List<String>,
        response: ActivityResponse,
        result: EvaluationResult,
        hintsUsed: Int,
    ): PilotSessionEntity = database.withTransaction {
        require(hintsUsed >= 0) { "hintsUsed cannot be negative" }
        require(activityIds.isNotEmpty() && activityIds.distinct().size == activityIds.size) {
            "Activity IDs must be non-empty and unique"
        }
        require(result == EvaluationResult.CORRECT || result == EvaluationResult.INCORRECT) {
            "Only evaluated correct/incorrect answers are persisted as attempts"
        }
        val session = dao.getSession(sessionId) ?: error("Session not found: $sessionId")
        check(session.status == STATUS_ACTIVE) { "Cannot record an attempt in a completed session" }
        check(session.activeActivityIndex in activityIds.indices) { "Session activity index is out of range" }
        check(activityIds[session.activeActivityIndex] == task.activityId) {
            "Attempt activity does not match the active session activity"
        }
        val countSequencePrompt = task.prompt as? com.mathadventure.app.core.learning.ActivityPrompt.CountSequence
        val countSequenceResponse = if (countSequencePrompt != null) {
            response as? ActivityResponse.OrderedIds
                ?: error("CountSequence requires an ordered object response")
        } else null
        countSequenceResponse?.let { ordered ->
            check(ordered.values.size == countSequencePrompt!!.objectIds.size) {
                "CountSequence response must contain every prompt object exactly once"
            }
            check(ordered.values.distinct().size == ordered.values.size &&
                ordered.values.toSet() == countSequencePrompt!!.objectIds.toSet()
            ) { "CountSequence response contains duplicate or unknown objects" }
        }

        // A hint tap and answer submission may overlap on a fast device. Never write a lower count.
        val effectiveHintsUsed = maxOf(hintsUsed, session.hintsUsedForCurrentActivity)
        val timestamp = maxOf(now(), session.updatedAtEpochMillis + 1L)
        val attempt = ActivityAttemptEntity(
            attemptId = newId(),
            sessionId = sessionId,
            activityId = task.activityId,
            skillIdsJson = JSONArray(task.skillIds).toString(),
            responseJson = response.toJson().toString(),
            evaluationResult = result.name,
            hintsUsed = effectiveHintsUsed,
            submittedAtEpochMillis = timestamp,
        )
        dao.insertAttempt(attempt)

        // Local MVP intentionally stores only the learning attempt. Network event queues are deferred.

        var correctCount = session.correctCount
        if (result == EvaluationResult.CORRECT) {
            val inserted = dao.insertCompletedActivity(
                CompletedActivityEntity(sessionId, task.activityId, timestamp),
            )
            if (inserted != -1L) correctCount += 1
            // A completed answer must not be restored as an unfinished interaction.
            dao.deleteActivityDraft(sessionId, task.activityId)
        } else if (countSequencePrompt != null && countSequenceResponse != null) {
            // Preserve the submitted incorrect selection and its feedback across process death.
            dao.upsertActivityDraft(
                ActivityDraftEntity(
                    sessionId = sessionId,
                    activityId = task.activityId,
                    draftType = DRAFT_TYPE_COUNT_SEQUENCE_TAPS,
                    stateJson = JSONArray(countSequenceResponse.values).toString(),
                    lastEvaluationResult = EvaluationResult.INCORRECT.name,
                    updatedAtEpochMillis = timestamp,
                ),
            )
        }

        val updated = session.copy(
            correctCount = correctCount,
            hintsUsedForCurrentActivity = effectiveHintsUsed,
            updatedAtEpochMillis = timestamp,
        )
        dao.updateSession(updated)
        updated
    }

    suspend fun setHintsUsed(sessionId: String, count: Int, hintTextFa: String): PilotSessionEntity = database.withTransaction {
        require(count > 0)
        require(hintTextFa.isNotBlank())
        val session = dao.getSession(sessionId) ?: error("Session not found: $sessionId")
        check(session.status == STATUS_ACTIVE)
        require(count >= session.hintsUsedForCurrentActivity) { "Hint count cannot move backwards" }
        val updated = session.copy(
            hintsUsedForCurrentActivity = count,
            lastHintTextFa = hintTextFa,
            updatedAtEpochMillis = maxOf(now(), session.updatedAtEpochMillis + 1L),
        )
        dao.updateSession(updated)
        updated
    }

    suspend fun advance(sessionId: String, activityIds: List<String>): PilotSessionEntity = database.withTransaction {
        val session = dao.getSession(sessionId) ?: error("Session not found: $sessionId")
        check(session.status == STATUS_ACTIVE) { "Session is already complete" }
        require(activityIds.isNotEmpty())
        require(session.activeActivityIndex in activityIds.indices)

        val currentActivityId = activityIds[session.activeActivityIndex]
        check(dao.isActivityCompleted(sessionId, currentActivityId)) {
            "The current activity must be completed before advancing"
        }

        val nextIndex = session.activeActivityIndex + 1
        val updated = if (nextIndex >= activityIds.size) {
            session.copy(
                activeActivityIndex = activityIds.size,
                hintsUsedForCurrentActivity = 0,
                lastHintTextFa = null,
                status = STATUS_COMPLETED,
                updatedAtEpochMillis = maxOf(now(), session.updatedAtEpochMillis + 1L),
            )
        } else {
            session.copy(
                activeActivityIndex = nextIndex,
                hintsUsedForCurrentActivity = 0,
                lastHintTextFa = null,
                updatedAtEpochMillis = maxOf(now(), session.updatedAtEpochMillis + 1L),
            )
        }
        dao.deleteActivityDraft(sessionId, currentActivityId)
        dao.updateSession(updated)
        updated
    }

    suspend fun getAttemptCount(sessionId: String): Int = dao.countAttempts(sessionId)

    private suspend fun normalizeCompletedPrefix(
        initial: PilotSessionEntity,
        activityIds: List<String>,
    ): PilotSessionEntity {
        var session = initial
        var index = session.activeActivityIndex.coerceIn(0, activityIds.size)
        while (index < activityIds.size && dao.isActivityCompleted(session.sessionId, activityIds[index])) {
            dao.deleteActivityDraft(session.sessionId, activityIds[index])
            index += 1
        }
        val normalizedStatus = if (index >= activityIds.size) STATUS_COMPLETED else STATUS_ACTIVE
        if (index != session.activeActivityIndex || session.status != normalizedStatus) {
            session = session.copy(
                activeActivityIndex = index,
                hintsUsedForCurrentActivity = 0,
                lastHintTextFa = null,
                status = normalizedStatus,
                updatedAtEpochMillis = maxOf(now(), session.updatedAtEpochMillis + 1L),
            )
            dao.updateSession(session)
        }
        return session
    }

    private fun newSession(
        packId: String,
        contentReleaseId: String,
        contentSchemaVersion: String,
        previousUpdatedAt: Long?,
        startActivityIndex: Int = 0,
    ): PilotSessionEntity {
        val timestamp = maxOf(now(), (previousUpdatedAt ?: 0L) + 1L)
        return PilotSessionEntity(
            sessionId = newId(),
            packId = packId,
            contentReleaseId = contentReleaseId,
            contentSchemaVersion = contentSchemaVersion,
            activeActivityIndex = startActivityIndex,
            correctCount = 0,
            hintsUsedForCurrentActivity = 0,
            lastHintTextFa = null,
            status = STATUS_ACTIVE,
            startedAtEpochMillis = timestamp,
            updatedAtEpochMillis = timestamp,
        )
    }

    private fun ActivityDraftEntity?.toCountSequenceDraft(validObjectIds: List<String>): CountSequenceDraftState {
        if (this == null || draftType != DRAFT_TYPE_COUNT_SEQUENCE_TAPS) return CountSequenceDraftState()
        if (validObjectIds.isEmpty() || validObjectIds.any(String::isBlank) || validObjectIds.distinct().size != validObjectIds.size) {
            return CountSequenceDraftState()
        }
        val selectedIds = runCatching { JSONArray(stateJson).toStringList() }
            .getOrDefault(emptyList())
            .takeIf { values ->
                values.all(String::isNotBlank) &&
                    values.distinct().size == values.size &&
                    validObjectIds.toSet().containsAll(values)
            }
            ?: emptyList()
        if (selectedIds.isEmpty()) return CountSequenceDraftState()
        val lastResult = lastEvaluationResult?.let { value ->
            runCatching { EvaluationResult.valueOf(value) }.getOrNull()
        }?.takeIf { it == EvaluationResult.INCORRECT }
        return CountSequenceDraftState(selectedIds, lastResult)
    }

    private fun ActivityAttemptEntity.toRecordedActivityAttempt(): RecordedActivityAttempt? = runCatching {
        RecordedActivityAttempt(
            response = JSONObject(responseJson).toActivityResponse(),
            result = EvaluationResult.valueOf(evaluationResult),
            hintsUsed = hintsUsed,
            submittedAtEpochMillis = submittedAtEpochMillis,
        )
    }.getOrNull()

    private fun ReviewAttemptEntity.toRecordedActivityAttempt(): RecordedActivityAttempt? = runCatching {
        RecordedActivityAttempt(
            response = JSONObject(responseJson).toActivityResponse(),
            result = EvaluationResult.valueOf(evaluationResult),
            hintsUsed = hintsUsed,
            submittedAtEpochMillis = submittedAtEpochMillis,
        )
    }.getOrNull()

    private fun JSONObject.toActivityResponse(): ActivityResponse = when (getString("type")) {
        "ordered_ids" -> ActivityResponse.OrderedIds(getJSONArray("values").toStringList())
        "numeric_value" -> ActivityResponse.NumericValue(getInt("value"))
        "exact_choice" -> ActivityResponse.ExactChoice(getString("value"))
        "category_assignments" -> {
            val encoded = getJSONObject("assignments")
            val assignments = buildMap {
                val keys = encoded.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, encoded.getString(key))
                }
            }
            ActivityResponse.CategoryAssignments(assignments, getJSONArray("eventTrace").toStringList())
        }
        else -> error("Unknown stored response type")
    }

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).map { getString(it) }

    private fun ActivityResponse.toJson(): JSONObject = when (this) {
        is ActivityResponse.OrderedIds -> JSONObject()
            .put("type", "ordered_ids")
            .put("values", JSONArray(values))
        is ActivityResponse.NumericValue -> JSONObject()
            .put("type", "numeric_value")
            .put("value", value)
        is ActivityResponse.ExactChoice -> JSONObject()
            .put("type", "exact_choice")
            .put("value", value)
        is ActivityResponse.CategoryAssignments -> JSONObject()
            .put("type", "category_assignments")
            .put("assignments", JSONObject(assignments))
            .put("eventTrace", JSONArray(eventTrace))
    }

    companion object {
        private const val DRAFT_TYPE_LESSON_STAGE_MILESTONE = "lesson_stage_milestone"
        const val STATUS_ACTIVE = "ACTIVE"
        const val STATUS_COMPLETED = "COMPLETED"
        const val DRAFT_TYPE_COUNT_SEQUENCE_TAPS = "count_sequence_taps"
        const val DRAFT_TYPE_REVIEW_STATE = "review_activity_state"
        const val DRAFT_TYPE_PAIRING = "pairing_state"
        const val DRAFT_TYPE_DATA_GRID = "data_grid_state"
        const val DRAFT_TYPE_COMBINE = "combine_state"
        const val DRAFT_TYPE_REMOVE = "remove_state"
        const val DRAFT_TYPE_SHAPE_FEATURES = "shape_features_state"
        const val DRAFT_TYPE_CATEGORY_SORT = "category_sort_state"
        val INTERACTION_DRAFT_TYPES = setOf(
            DRAFT_TYPE_PAIRING,
            DRAFT_TYPE_DATA_GRID,
            DRAFT_TYPE_COMBINE,
            DRAFT_TYPE_REMOVE,
            DRAFT_TYPE_SHAPE_FEATURES,
            DRAFT_TYPE_CATEGORY_SORT,
        )
        private const val MAX_DRAFT_JSON_LENGTH = 4_096
    }
}
