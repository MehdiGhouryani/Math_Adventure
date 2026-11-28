package com.mathadventure.app.data.progress

import com.mathadventure.app.data.local.ActivityAttemptEntity
import com.mathadventure.app.data.local.PilotSessionEntity
import org.json.JSONArray
import org.json.JSONObject

internal object AttemptOutboxPayload {
    fun create(
        eventId: String,
        idempotencyKey: String,
        attempt: ActivityAttemptEntity,
        session: PilotSessionEntity,
    ): String {
        val data = JSONObject()
            .put("attemptId", attempt.attemptId)
            .put("sessionId", session.sessionId)
            .put("packId", session.packId)
            .put("contentReleaseId", session.contentReleaseId)
            .put("contentSchemaVersion", session.contentSchemaVersion)
            .put("activityId", attempt.activityId)
            .put("skillIds", JSONArray(attempt.skillIdsJson))
            .put("response", JSONObject(attempt.responseJson))
            .put("evaluationResult", attempt.evaluationResult)
            .put("hintsUsed", attempt.hintsUsed)
            .put("submittedAtEpochMillis", attempt.submittedAtEpochMillis)

        return JSONObject()
            .put("eventSchemaVersion", 1)
            .put("eventId", eventId)
            .put("idempotencyKey", idempotencyKey)
            .put("eventType", "attempt.recorded")
            .put("occurredAtEpochMillis", attempt.submittedAtEpochMillis)
            .put("data", data)
            .toString()
    }
}
