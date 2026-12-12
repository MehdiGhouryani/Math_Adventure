package com.mathadventure.app.data.progress

import com.mathadventure.app.core.learning.ActivityResponse
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.core.learning.RecordedActivityAttempt
import com.mathadventure.app.core.learning.NumberTracePoint
import com.mathadventure.app.core.learning.NumberTraceStroke
import com.mathadventure.app.data.local.ActivityAttemptEntity
import com.mathadventure.app.data.local.ActivityDraftEntity
import com.mathadventure.app.data.local.ReviewAttemptEntity
import org.json.JSONArray
import org.json.JSONObject

/** Room/JSON conversions kept outside transactional persistence orchestration. */
internal fun ActivityDraftEntity?.toCountSequenceDraft(validObjectIds: List<String>): CountSequenceDraftState {
        if (this == null || draftType != PilotProgressRepository.DRAFT_TYPE_COUNT_SEQUENCE_TAPS) return CountSequenceDraftState()
        if (validObjectIds.isEmpty() || validObjectIds.any(String::isBlank) || validObjectIds.distinct().size != validObjectIds.size) {
            return CountSequenceDraftState()
        }
        val selectedIds = runCatching { JSONArray(stateJson).toStringList() }
            .getOrNull()
            ?.takeIf { values ->
                values.all(String::isNotBlank) &&
                    values.distinct().size == values.size &&
                    validObjectIds.toSet().containsAll(values)
            }
            ?: return CountSequenceDraftState()
        val lastResult = lastEvaluationResult?.let { value ->
            runCatching { EvaluationResult.valueOf(value) }.getOrNull()
        }?.takeIf { it == EvaluationResult.INCORRECT }
        return CountSequenceDraftState(selectedIds, lastResult, updatedAtEpochMillis)
    }

    internal fun ActivityDraftEntity?.toActivityInteractionDraftState(): ActivityInteractionDraftState? =
        this?.let { row ->
            ActivityInteractionDraftState(
                draftType = row.draftType,
                stateJson = row.stateJson,
                lastEvaluationResult = row.lastEvaluationResult,
                updatedAtEpochMillis = row.updatedAtEpochMillis,
            )
        }

    internal fun ActivityAttemptEntity.toRecordedActivityAttempt(): RecordedActivityAttempt? = runCatching {
        RecordedActivityAttempt(
            response = JSONObject(responseJson).toActivityResponse(),
            result = EvaluationResult.valueOf(evaluationResult),
            hintsUsed = hintsUsed,
            submittedAtEpochMillis = submittedAtEpochMillis,
        )
    }.getOrNull()

    internal fun ReviewAttemptEntity.toRecordedActivityAttempt(): RecordedActivityAttempt? = runCatching {
        RecordedActivityAttempt(
            response = JSONObject(responseJson).toActivityResponse(),
            result = EvaluationResult.valueOf(evaluationResult),
            hintsUsed = hintsUsed,
            submittedAtEpochMillis = submittedAtEpochMillis,
        )
    }.getOrNull()

    internal fun JSONObject.toActivityResponse(): ActivityResponse = when (getString("type")) {
        "ordered_ids" -> ActivityResponse.OrderedIds(getJSONArray("values").toStringList())
        "numeric_value" -> ActivityResponse.NumericValue(getInt("value"))
        "exact_choice" -> ActivityResponse.ExactChoice(getString("value"))
        "number_trace" -> {
            val encodedStrokes = getJSONArray("strokes")
            require(encodedStrokes.length() in 1..2)
            ActivityResponse.NumberTrace(
                (0 until encodedStrokes.length()).map { strokeIndex ->
                    val encodedPoints = encodedStrokes.getJSONArray(strokeIndex)
                    require(encodedPoints.length() in 2..96)
                    NumberTraceStroke(
                        (0 until encodedPoints.length()).map { pointIndex ->
                            val point = encodedPoints.getJSONArray(pointIndex)
                            require(point.length() == 2)
                            NumberTracePoint(point.getDouble(0).toFloat(), point.getDouble(1).toFloat())
                        },
                    )
                },
            )
        }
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

    internal fun JSONArray.toStringList(): List<String> =
        (0 until length()).map { getString(it) }

    internal fun ActivityResponse.toJson(): JSONObject = when (this) {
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
        is ActivityResponse.NumberTrace -> JSONObject()
            .put("type", "number_trace")
            .put("strokes", JSONArray().apply {
                strokes.forEach { stroke ->
                    put(JSONArray().apply {
                        stroke.points.forEach { point ->
                            put(JSONArray().put(point.x.toDouble()).put(point.y.toDouble()))
                        }
                    })
                }
            })
    }
