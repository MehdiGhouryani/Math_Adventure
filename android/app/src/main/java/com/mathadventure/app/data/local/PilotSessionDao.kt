package com.mathadventure.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PilotSessionDao {
    @Query("SELECT * FROM pilot_sessions WHERE packId = :packId AND contentReleaseId = :contentReleaseId ORDER BY updatedAtEpochMillis DESC LIMIT 1")
    fun observeLatestSession(packId: String, contentReleaseId: String): Flow<PilotSessionEntity?>

    @Query("SELECT * FROM pilot_sessions WHERE packId = :packId AND contentReleaseId = :contentReleaseId ORDER BY updatedAtEpochMillis DESC LIMIT 1")
    suspend fun getLatestSession(packId: String, contentReleaseId: String): PilotSessionEntity?

    @Query("SELECT * FROM pilot_sessions WHERE sessionId = :sessionId LIMIT 1")
    suspend fun getSession(sessionId: String): PilotSessionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSession(session: PilotSessionEntity)

    @Update
    suspend fun updateSession(session: PilotSessionEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM completed_activities WHERE sessionId = :sessionId AND activityId = :activityId)")
    suspend fun isActivityCompleted(sessionId: String, activityId: String): Boolean

    @Query("SELECT activityId FROM completed_activities WHERE sessionId = :sessionId ORDER BY completedAtEpochMillis")
    suspend fun getCompletedActivityIds(sessionId: String): List<String>

    @Query("SELECT activityId FROM completed_activities WHERE sessionId = :sessionId ORDER BY completedAtEpochMillis")
    fun observeCompletedActivityIds(sessionId: String): Flow<List<String>>

    @Query("SELECT DISTINCT ca.activityId FROM completed_activities ca INNER JOIN pilot_sessions ps ON ps.sessionId = ca.sessionId WHERE ps.packId = :packId AND ps.contentReleaseId = :contentReleaseId ORDER BY ca.activityId")
    suspend fun getCompletedActivityIdsForPack(packId: String, contentReleaseId: String): List<String>

    @Query("SELECT DISTINCT ca.activityId FROM completed_activities ca INNER JOIN pilot_sessions ps ON ps.sessionId = ca.sessionId WHERE ps.packId = :packId AND ps.contentReleaseId = :contentReleaseId ORDER BY ca.activityId")
    fun observeCompletedActivityIdsForPack(packId: String, contentReleaseId: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletedActivity(completed: CompletedActivityEntity): Long

    @Query("SELECT COUNT(*) FROM activity_attempts WHERE sessionId = :sessionId")
    suspend fun countAttempts(sessionId: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAttempt(attempt: ActivityAttemptEntity)

    @Query("SELECT * FROM activity_attempts WHERE sessionId = :sessionId ORDER BY submittedAtEpochMillis")
    fun observeAttempts(sessionId: String): Flow<List<ActivityAttemptEntity>>

    @Query("SELECT aa.* FROM activity_attempts aa INNER JOIN pilot_sessions ps ON ps.sessionId = aa.sessionId WHERE ps.packId = :packId AND ps.contentReleaseId = :contentReleaseId ORDER BY aa.submittedAtEpochMillis")
    fun observeAttemptsForPack(packId: String, contentReleaseId: String): Flow<List<ActivityAttemptEntity>>

    @Query("SELECT * FROM activity_attempts WHERE sessionId = :sessionId AND activityId = :activityId ORDER BY submittedAtEpochMillis DESC LIMIT 1")
    fun observeLatestAttempt(sessionId: String, activityId: String): Flow<ActivityAttemptEntity?>

    @Query("SELECT * FROM activity_attempts WHERE sessionId = :sessionId AND activityId = :activityId ORDER BY submittedAtEpochMillis DESC LIMIT 1")
    suspend fun getLatestAttempt(sessionId: String, activityId: String): ActivityAttemptEntity?

    @Query("SELECT * FROM activity_drafts WHERE sessionId = :sessionId AND activityId = :activityId LIMIT 1")
    fun observeActivityDraft(sessionId: String, activityId: String): Flow<ActivityDraftEntity?>

    @Query("SELECT * FROM activity_drafts WHERE sessionId = :sessionId AND activityId = :activityId LIMIT 1")
    suspend fun getActivityDraft(sessionId: String, activityId: String): ActivityDraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivityDraft(draft: ActivityDraftEntity)

    @Query("DELETE FROM activity_drafts WHERE sessionId = :sessionId AND activityId = :activityId")
    suspend fun deleteActivityDraft(sessionId: String, activityId: String)

    @Query("DELETE FROM activity_drafts WHERE sessionId = :sessionId")
    suspend fun deleteDraftsForSession(sessionId: String)


    @Query("SELECT * FROM review_attempts WHERE packId = :packId AND contentReleaseId = :contentReleaseId AND activityId = :activityId ORDER BY submittedAtEpochMillis DESC LIMIT 1")
    suspend fun getLatestReviewAttempt(packId: String, contentReleaseId: String, activityId: String): ReviewAttemptEntity?

    @Query("SELECT COUNT(*) FROM review_attempts WHERE packId = :packId AND contentReleaseId = :contentReleaseId AND activityId = :activityId")
    suspend fun countReviewAttempts(packId: String, contentReleaseId: String, activityId: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReviewAttempt(attempt: ReviewAttemptEntity)

    @Query("SELECT * FROM review_drafts WHERE packId = :packId AND contentReleaseId = :contentReleaseId AND activityId = :activityId LIMIT 1")
    suspend fun getReviewDraft(packId: String, contentReleaseId: String, activityId: String): ReviewDraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReviewDraft(draft: ReviewDraftEntity)

    @Query("DELETE FROM review_drafts WHERE packId = :packId AND contentReleaseId = :contentReleaseId AND activityId = :activityId")
    suspend fun deleteReviewDraft(packId: String, contentReleaseId: String, activityId: String)
}
