package com.mathadventure.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface OutboxDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(event: OutboxEventEntity)

    @Query("SELECT * FROM outbox_events WHERE eventId = :eventId LIMIT 1")
    suspend fun getById(eventId: String): OutboxEventEntity?

    @Query("SELECT * FROM outbox_events WHERE attemptId = :attemptId LIMIT 1")
    suspend fun getByAttemptId(attemptId: String): OutboxEventEntity?

    @Query("SELECT * FROM outbox_events ORDER BY createdAtEpochMillis ASC")
    fun observeAll(): Flow<List<OutboxEventEntity>>

    @Query("SELECT COUNT(*) FROM outbox_events WHERE status = 'PENDING'")
    suspend fun countPending(): Int

    @Query("SELECT COUNT(*) FROM outbox_events WHERE status = 'IN_FLIGHT'")
    suspend fun countInFlight(): Int

    @Query("""
        SELECT * FROM outbox_events
        WHERE status = 'PENDING'
           OR (status = 'IN_FLIGHT' AND leaseExpiresAtEpochMillis IS NOT NULL AND leaseExpiresAtEpochMillis <= :nowEpochMillis)
        ORDER BY createdAtEpochMillis ASC
        LIMIT :limit
    """)
    suspend fun findClaimable(nowEpochMillis: Long, limit: Int): List<OutboxEventEntity>

    @Query("""
        UPDATE outbox_events
        SET status = 'IN_FLIGHT', leaseOwner = :leaseOwner, leaseExpiresAtEpochMillis = :leaseExpiresAtEpochMillis
        WHERE eventId = :eventId
          AND (status = 'PENDING' OR (status = 'IN_FLIGHT' AND leaseExpiresAtEpochMillis IS NOT NULL AND leaseExpiresAtEpochMillis <= :nowEpochMillis))
    """)
    suspend fun acquireLease(
        eventId: String,
        leaseOwner: String,
        nowEpochMillis: Long,
        leaseExpiresAtEpochMillis: Long,
    ): Int

    @Query("SELECT * FROM outbox_events WHERE status = 'IN_FLIGHT' AND leaseOwner = :leaseOwner ORDER BY createdAtEpochMillis ASC")
    suspend fun getLeasedByOwner(leaseOwner: String): List<OutboxEventEntity>

    @Transaction
    suspend fun claimBatch(
        leaseOwner: String,
        nowEpochMillis: Long,
        leaseExpiresAtEpochMillis: Long,
        limit: Int,
    ): List<OutboxEventEntity> {
        val candidates = findClaimable(nowEpochMillis, limit)
        candidates.forEach { candidate ->
            acquireLease(candidate.eventId, leaseOwner, nowEpochMillis, leaseExpiresAtEpochMillis)
        }
        return getLeasedByOwner(leaseOwner)
    }

    @Query("""
        UPDATE outbox_events
        SET status = 'DELIVERED', deliveredAtEpochMillis = :deliveredAtEpochMillis,
            leaseOwner = NULL, leaseExpiresAtEpochMillis = NULL, lastErrorCode = NULL, lastErrorMessage = NULL
        WHERE eventId = :eventId AND status = 'IN_FLIGHT' AND leaseOwner = :leaseOwner
    """)
    suspend fun markDelivered(eventId: String, leaseOwner: String, deliveredAtEpochMillis: Long): Int

    @Query("""
        UPDATE outbox_events
        SET status = CASE WHEN attemptCount + 1 >= :maxAttempts THEN 'DEAD_LETTER' ELSE 'PENDING' END,
            attemptCount = attemptCount + 1,
            leaseOwner = NULL, leaseExpiresAtEpochMillis = NULL,
            lastErrorCode = :errorCode, lastErrorMessage = :errorMessage
        WHERE eventId = :eventId AND status = 'IN_FLIGHT' AND leaseOwner = :leaseOwner
    """)
    suspend fun markRetryableFailure(
        eventId: String,
        leaseOwner: String,
        errorCode: String,
        errorMessage: String,
        maxAttempts: Int,
    ): Int

    @Query("""
        UPDATE outbox_events
        SET status = 'DEAD_LETTER', attemptCount = attemptCount + 1,
            leaseOwner = NULL, leaseExpiresAtEpochMillis = NULL,
            lastErrorCode = :errorCode, lastErrorMessage = :errorMessage
        WHERE eventId = :eventId AND status = 'IN_FLIGHT' AND leaseOwner = :leaseOwner
    """)
    suspend fun markPermanentFailure(
        eventId: String,
        leaseOwner: String,
        errorCode: String,
        errorMessage: String,
    ): Int

    @Query("SELECT EXISTS(SELECT 1 FROM outbox_events WHERE status IN ('PENDING', 'IN_FLIGHT'))")
    suspend fun hasUndeliveredEvents(): Boolean
}
