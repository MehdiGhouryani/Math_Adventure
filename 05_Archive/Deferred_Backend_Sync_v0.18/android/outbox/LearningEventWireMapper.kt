package com.mathadventure.app.data.sync

import com.mathadventure.app.data.local.OutboxEventEntity
import org.json.JSONObject
import java.time.Instant

/**
 * Maps the durable local Outbox envelope to the server LearningEvent contract.
 * childId is supplied by the authenticated active-child context; it is never
 * copied from the event payload or trusted from arbitrary UI input.
 */
object LearningEventWireMapper {
    fun toJson(event: OutboxEventEntity, authenticatedChildId: String): JSONObject {
        require(authenticatedChildId.isNotBlank()) { "An authenticated child profile is required before sync" }
        val localEnvelope = JSONObject(event.payloadJson)
        val payload = localEnvelope.optJSONObject("data")
            ?: error("Outbox event is missing the data payload")
        val payloadVersion = localEnvelope.optInt("eventSchemaVersion", -1)
        require(payloadVersion == 1) { "Unsupported local event schema version" }
        require(localEnvelope.optString("eventId") == event.eventId) { "Outbox event identity mismatch" }
        require(localEnvelope.optString("idempotencyKey") == event.idempotencyKey) { "Outbox idempotency identity mismatch" }
        require(localEnvelope.optString("eventType") == event.eventType) { "Outbox event type mismatch" }
        val occurredAtMillis = localEnvelope.optLong("occurredAtEpochMillis", -1L)
        require(occurredAtMillis >= 0L) { "Outbox event timestamp is invalid" }
        return JSONObject()
            .put("eventId", event.eventId)
            .put("idempotencyKey", event.idempotencyKey)
            .put("eventType", event.eventType)
            .put("childId", authenticatedChildId)
            .put("occurredAt", Instant.ofEpochMilli(occurredAtMillis).toString())
            .put("payloadVersion", payloadVersion)
            .put("payload", payload)
    }
}
