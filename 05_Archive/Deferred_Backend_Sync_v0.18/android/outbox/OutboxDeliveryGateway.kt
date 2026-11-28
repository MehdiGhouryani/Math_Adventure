package com.mathadventure.app.data.sync

import com.mathadventure.app.data.local.OutboxEventEntity

/** Implemented by the Backend integration PR. */
interface OutboxDeliveryGateway {
    val isConfigured: Boolean
    suspend fun deliver(event: OutboxEventEntity): OutboxDeliveryOutcome
}

sealed interface OutboxDeliveryOutcome {
    object Delivered : OutboxDeliveryOutcome
    data class RetryableFailure(val code: String, val safeMessage: String) : OutboxDeliveryOutcome
    data class PermanentFailure(val code: String, val safeMessage: String) : OutboxDeliveryOutcome
}

/** Safe default until the Backend endpoint and environment configuration exist. */
object DisabledOutboxDeliveryGateway : OutboxDeliveryGateway {
    override val isConfigured: Boolean = false
    override suspend fun deliver(event: OutboxEventEntity): OutboxDeliveryOutcome =
        OutboxDeliveryOutcome.RetryableFailure("BACKEND_NOT_CONFIGURED", "همگام‌سازی هنوز فعال نشده است.")
}
