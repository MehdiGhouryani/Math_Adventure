package com.mathadventure.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Durable local-first event queue. Delivery is at-least-once; the server must deduplicate
 * by [idempotencyKey]. Payloads contain learning evidence only and no parent/child PII.
 */
@Entity(
    tableName = "outbox_events",
    foreignKeys = [
        ForeignKey(
            entity = ActivityAttemptEntity::class,
            parentColumns = ["attemptId"],
            childColumns = ["attemptId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["idempotencyKey"], unique = true),
        Index(value = ["status", "createdAtEpochMillis"]),
        Index(value = ["status", "leaseExpiresAtEpochMillis"]),
        Index(value = ["attemptId"], unique = true),
    ],
)
data class OutboxEventEntity(
    @PrimaryKey val eventId: String,
    val idempotencyKey: String,
    val attemptId: String,
    val eventType: String,
    val payloadJson: String,
    val status: String,
    val attemptCount: Int,
    val createdAtEpochMillis: Long,
    val leaseOwner: String?,
    val leaseExpiresAtEpochMillis: Long?,
    val lastErrorCode: String?,
    val lastErrorMessage: String?,
    val deliveredAtEpochMillis: Long?,
) {
    companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_IN_FLIGHT = "IN_FLIGHT"
        const val STATUS_DELIVERED = "DELIVERED"
        const val STATUS_DEAD_LETTER = "DEAD_LETTER"
        const val EVENT_ATTEMPT_RECORDED = "attempt.recorded"
    }
}
