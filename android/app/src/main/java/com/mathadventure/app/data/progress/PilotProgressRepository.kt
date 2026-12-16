package com.mathadventure.app.data.progress

import androidx.room.withTransaction
import com.mathadventure.app.core.learning.ActivityResponse
import com.mathadventure.app.core.learning.RecordedActivityAttempt
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.tapSequenceObjectIds
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.core.learning.SkillEvidenceRecord
import com.mathadventure.app.data.local.ActivityAttemptEntity
import com.mathadventure.app.data.local.ActivityDraftEntity
import com.mathadventure.app.data.local.CompletedActivityEntity
import com.mathadventure.app.data.local.MathAdventureDatabase
import com.mathadventure.app.data.local.PilotSessionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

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
    private val reviewRepository = PilotReviewRepository(database, now, newId)

    fun observeLatestSession(packId: String, contentReleaseId: String): Flow<PilotSessionEntity?> =
        dao.observeLatestSession(packId, contentReleaseId)

    private suspend fun currentSession(sessionId: String): PilotSessionEntity {
        val session = checkNotNull(dao.getSession(sessionId))
        check(dao.getLatestSession(session.packId, session.contentReleaseId)?.sessionId == sessionId) {
            "Superseded session"
        }
        return session
    }

    suspend fun recordLessonStageMilestone(
        sessionId: String,
        lessonId: String,
        stageId: String,
        milestone: String,
    ) = database.withTransaction {
        require(lessonId.isNotBlank())
        require(stageId in setOf("story_context", "learning_evidence"))
        require(milestone == if (stageId == "story_context") "acknowledged" else "reviewed")
        val session = currentSession(sessionId)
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

    /** Observes draft metadata as well as renderer state so stale attempts can be distinguished from a retry. */
    fun observeActivityDraftState(sessionId: String, activityId: String): Flow<ActivityInteractionDraftState?> =
        dao.observeActivityDraft(sessionId, activityId).map { it.toActivityInteractionDraftState() }

    suspend fun getActivityDraftState(sessionId: String, activityId: String): ActivityInteractionDraftState? =
        dao.getActivityDraft(sessionId, activityId).toActivityInteractionDraftState()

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
        val session = currentSession(sessionId)
        check(session.status == STATUS_ACTIVE) { "Cannot save a draft in a completed session" }
        check(session.activeActivityIndex in activityIds.indices)
        check(activityIds[session.activeActivityIndex] == activityId) {
            "Draft activity does not match the active session activity"
        }
        if (dao.isActivityCompleted(sessionId, activityId)) return@withTransaction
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

    /**
     * Review persistence is implemented by its own release-scoped repository.
     * These methods remain as a compatibility facade for existing ViewModel and test callers.
     */
    suspend fun getReviewDraft(
        packId: String,
        contentReleaseId: String,
        task: ActivityTask,
    ): ReviewDraftState = reviewRepository.getReviewDraft(packId, contentReleaseId, task)

    suspend fun saveReviewDraft(
        packId: String,
        contentReleaseId: String,
        task: ActivityTask,
        selectedObjectIds: List<String>,
        lastEvaluationResult: EvaluationResult?,
        hintsUsed: Int,
        lastHintTextFa: String?,
    ) = reviewRepository.saveReviewDraft(
        packId, contentReleaseId, task, selectedObjectIds, lastEvaluationResult, hintsUsed, lastHintTextFa,
    )

    suspend fun saveReviewInteractionDraft(
        packId: String,
        contentReleaseId: String,
        task: ActivityTask,
        draftType: String,
        compactState: String,
    ) = reviewRepository.saveReviewInteractionDraft(packId, contentReleaseId, task, draftType, compactState)

    suspend fun recordReviewAttempt(
        packId: String,
        contentReleaseId: String,
        task: ActivityTask,
        response: ActivityResponse,
        result: EvaluationResult,
        hintsUsed: Int,
        lastHintTextFa: String?,
    ) = reviewRepository.recordReviewAttempt(
        packId, contentReleaseId, task, response, result, hintsUsed, lastHintTextFa,
    )

    suspend fun getReviewAttemptCount(packId: String, contentReleaseId: String, activityId: String): Int =
        reviewRepository.getReviewAttemptCount(packId, contentReleaseId, activityId)

    suspend fun getLatestReviewAttempt(
        packId: String,
        contentReleaseId: String,
        activityId: String,
    ): RecordedActivityAttempt? = reviewRepository.getLatestReviewAttempt(packId, contentReleaseId, activityId)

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

        val session = currentSession(sessionId)
        check(session.status == STATUS_ACTIVE) { "Cannot save a draft in a completed session" }
        check(session.activeActivityIndex in activityIds.indices) { "Session activity index is out of range" }
        check(activityIds[session.activeActivityIndex] == activityId) {
            "Draft activity does not match the active session activity"
        }
        if (dao.isActivityCompleted(sessionId, activityId)) return@withTransaction

        // Keep an empty draft row on reset: its timestamp records that the learner has
        // explicitly started a retry and prevents an older incorrect attempt from resurfacing.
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

    /** Marks a retry boundary without discarding any existing renderer-specific draft. */
    suspend fun markRetryStarted(
        sessionId: String,
        activityIds: List<String>,
        activityId: String,
    ) = database.withTransaction {
        require(activityIds.isNotEmpty() && activityIds.distinct().size == activityIds.size)
        val session = currentSession(sessionId)
        check(session.status == STATUS_ACTIVE) { "Cannot start a retry in a completed session" }
        check(session.activeActivityIndex in activityIds.indices)
        check(activityIds[session.activeActivityIndex] == activityId) {
            "Retry activity does not match the active session activity"
        }
        if (dao.isActivityCompleted(sessionId, activityId)) return@withTransaction
        val timestamp = maxOf(now(), session.updatedAtEpochMillis + 1L)
        val existing = dao.getActivityDraft(sessionId, activityId)
        dao.upsertActivityDraft(
            existing?.copy(
                lastEvaluationResult = null,
                updatedAtEpochMillis = timestamp,
            ) ?: ActivityDraftEntity(
                sessionId = sessionId,
                activityId = activityId,
                draftType = DRAFT_TYPE_RETRY_MARKER,
                stateJson = "{}",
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
        dao.observeAttempts(sessionId).map { rows -> rows.toSkillEvidenceMap() }

    fun observeSkillEvidenceForPack(packId: String, contentReleaseId: String): Flow<Map<String, SkillEvidenceRecord>> =
        dao.observeAttemptsForPack(packId, contentReleaseId).map { rows -> rows.toSkillEvidenceMap() }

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
        val session = currentSession(sessionId)
        check(session.status == STATUS_ACTIVE) { "Cannot record an attempt in a completed session" }
        check(session.activeActivityIndex in activityIds.indices) { "Session activity index is out of range" }
        check(activityIds[session.activeActivityIndex] == task.activityId) {
            "Attempt activity does not match the active session activity"
        }
        if (dao.isActivityCompleted(sessionId, task.activityId)) return@withTransaction session
        val tapSequenceIds = task.prompt.tapSequenceObjectIds()
        val tapSequenceResponse = if (tapSequenceIds != null) {
            response as? ActivityResponse.OrderedIds
                ?: error("Tap-sequence activity requires an ordered ID response")
        } else null
        tapSequenceResponse?.let { ordered ->
            check(ordered.values.size == tapSequenceIds!!.size) {
                "Tap-sequence response must contain every prompt item exactly once"
            }
            check(ordered.values.distinct().size == ordered.values.size &&
                ordered.values.toSet() == tapSequenceIds!!.toSet()
            ) { "Tap-sequence response contains duplicate or unknown IDs" }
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
        } else if (tapSequenceIds != null && tapSequenceResponse != null) {
            // Preserve the submitted incorrect selection and its feedback across process death.
            dao.upsertActivityDraft(
                ActivityDraftEntity(
                    sessionId = sessionId,
                    activityId = task.activityId,
                    draftType = DRAFT_TYPE_COUNT_SEQUENCE_TAPS,
                    stateJson = JSONArray(tapSequenceResponse.values).toString(),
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

    suspend fun setHintsUsed(sessionId: String, count: Int, hintTextFa: String, expectedIndex: Int? = null): PilotSessionEntity = database.withTransaction {
        require(count > 0)
        require(hintTextFa.isNotBlank())
        val session = currentSession(sessionId)
        check(session.status == STATUS_ACTIVE)
        if (expectedIndex != null && session.activeActivityIndex != expectedIndex) return@withTransaction session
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
        val session = currentSession(sessionId)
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


    companion object {
        private const val DRAFT_TYPE_LESSON_STAGE_MILESTONE = "lesson_stage_milestone"
        const val STATUS_ACTIVE = "ACTIVE"
        const val STATUS_COMPLETED = "COMPLETED"
        const val DRAFT_TYPE_COUNT_SEQUENCE_TAPS = ProgressDraftContract.COUNT_SEQUENCE_TAPS
        const val DRAFT_TYPE_RETRY_MARKER = "retry_marker"
        const val DRAFT_TYPE_REVIEW_STATE = ProgressDraftContract.REVIEW_STATE
        const val DRAFT_TYPE_PAIRING = ProgressDraftContract.PAIRING
        const val DRAFT_TYPE_DATA_GRID = ProgressDraftContract.DATA_GRID
        const val DRAFT_TYPE_COMBINE = ProgressDraftContract.COMBINE
        const val DRAFT_TYPE_REMOVE = ProgressDraftContract.REMOVE
        const val DRAFT_TYPE_SHAPE_FEATURES = ProgressDraftContract.SHAPE_FEATURES
        const val DRAFT_TYPE_CATEGORY_SORT = ProgressDraftContract.CATEGORY_SORT
        const val DRAFT_TYPE_NUMBER_TRACE = ProgressDraftContract.NUMBER_TRACE
        val INTERACTION_DRAFT_TYPES = ProgressDraftContract.INTERACTION_DRAFT_TYPES
        internal const val MAX_DRAFT_JSON_LENGTH = ProgressDraftContract.MAX_JSON_LENGTH
    }
}
