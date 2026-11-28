package com.mathadventure.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * A resumable, unfinished interaction for one activity in one local session.
 * Only compact, whitelisted renderer state is stored; this is not an answer attempt.
 */
@Entity(
    tableName = "activity_drafts",
    primaryKeys = ["sessionId", "activityId"],
    foreignKeys = [
        ForeignKey(
            entity = PilotSessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["updatedAtEpochMillis"])],
)
data class ActivityDraftEntity(
    val sessionId: String,
    val activityId: String,
    val draftType: String,
    val stateJson: String,
    val lastEvaluationResult: String?,
    val updatedAtEpochMillis: Long,
)
