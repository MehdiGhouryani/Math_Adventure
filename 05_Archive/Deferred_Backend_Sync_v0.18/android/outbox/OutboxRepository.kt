package com.mathadventure.app.data.progress

import com.mathadventure.app.data.local.MathAdventureDatabase
import com.mathadventure.app.data.local.OutboxEventEntity
import kotlinx.coroutines.flow.Flow

/**
 * Coordinates leases and delivery state. The server must de-duplicate by idempotencyKey;
 * this client intentionally provides at-least-once delivery, not an exactly-once claim.
 */
class OutboxRepository(
    private val database: MathAdventureDatabase,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private val dao = database.outboxDao()

    fun observeEvents(): Flow<List<OutboxEventEntity>> = dao.observeAll()
    suspend fun pendingCount(): Int = dao.countPending()
    suspend fun hasUndeliveredEvents(): Boolean = dao.hasUndeliveredEvents()

    suspend fun claimBatch(
        leaseOwner: String,
        leaseDurationMillis: Long = DEFAULT_LEASE_DURATION_MILLIS,
        limit: Int = DEFAULT_BATCH_SIZE,
    ): List<OutboxEventEntity> {
        require(leaseOwner.isNotBlank())
        require(leaseDurationMillis > 0)
        require(limit in 1..MAX_BATCH_SIZE)
        val timestamp = now()
        return dao.claimBatch(
            leaseOwner = leaseOwner,
            nowEpochMillis = timestamp,
            leaseExpiresAtEpochMillis = timestamp + leaseDurationMillis,
            limit = limit,
        )
    }

    suspend fun markDelivered(eventId: String, leaseOwner: String): Boolean =
        dao.markDelivered(eventId, leaseOwner, now()) == 1

    suspend fun markRetryableFailure(
        eventId: String,
        leaseOwner: String,
        errorCode: String,
        errorMessage: String,
    ): RetryDisposition {
        val safeCode = errorCode.take(MAX_ERROR_CODE_LENGTH).ifBlank { "UNKNOWN" }
        val safeMessage = errorMessage.take(MAX_ERROR_MESSAGE_LENGTH)
        val event = dao.getById(eventId) ?: return RetryDisposition.NOT_OWNED
        if (event.status != OutboxEventEntity.STATUS_IN_FLIGHT || event.leaseOwner != leaseOwner) {
            return RetryDisposition.NOT_OWNED
        }
        val updated = dao.markRetryableFailure(
            eventId = eventId,
            leaseOwner = leaseOwner,
            errorCode = safeCode,
            errorMessage = safeMessage,
            maxAttempts = MAX_DELIVERY_ATTEMPTS,
        )
        if (updated != 1) return RetryDisposition.NOT_OWNED
        return if (event.attemptCount + 1 >= MAX_DELIVERY_ATTEMPTS) {
            RetryDisposition.MOVED_TO_DEAD_LETTER
        } else {
            RetryDisposition.RETRY
        }
    }

    suspend fun markPermanentFailure(
        eventId: String,
        leaseOwner: String,
        errorCode: String,
        errorMessage: String,
    ): Boolean = dao.markPermanentFailure(
        eventId = eventId,
        leaseOwner = leaseOwner,
        errorCode = errorCode.take(MAX_ERROR_CODE_LENGTH).ifBlank { "PERMANENT_FAILURE" },
        errorMessage = errorMessage.take(MAX_ERROR_MESSAGE_LENGTH),
    ) == 1

    companion object {
        const val MAX_DELIVERY_ATTEMPTS = 10
        const val DEFAULT_BATCH_SIZE = 20
        const val MAX_BATCH_SIZE = 100
        const val DEFAULT_LEASE_DURATION_MILLIS = 15 * 60 * 1000L
        private const val MAX_ERROR_CODE_LENGTH = 80
        private const val MAX_ERROR_MESSAGE_LENGTH = 300
    }
}

enum class RetryDisposition {
    RETRY,
    MOVED_TO_DEAD_LETTER,
    NOT_OWNED,
}
