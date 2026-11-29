package com.mathadventure.app.data.progress

import com.mathadventure.app.core.learning.ActivityAttemptEvidence
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.core.learning.SkillEvidenceAggregator
import com.mathadventure.app.core.learning.SkillEvidenceRecord
import com.mathadventure.app.data.local.ActivityAttemptEntity
import org.json.JSONArray

/** Translates ordered Room attempt rows into the domain evidence aggregation input. */
internal fun List<ActivityAttemptEntity>.toSkillEvidenceMap(): Map<String, SkillEvidenceRecord> =
    SkillEvidenceAggregator.aggregate(
        map { row ->
            ActivityAttemptEvidence(
                activityId = row.activityId,
                skillIds = JSONArray(row.skillIdsJson).let { array ->
                    (0 until array.length()).map { index -> array.getString(index) }
                },
                evaluationResult = EvaluationResult.valueOf(row.evaluationResult),
                hintsUsed = row.hintsUsed,
            )
        },
    )
