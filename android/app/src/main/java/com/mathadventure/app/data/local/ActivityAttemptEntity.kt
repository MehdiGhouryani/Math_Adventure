package com.mathadventure.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_attempts",
    foreignKeys = [
        ForeignKey(
            entity = PilotSessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["sessionId", "submittedAtEpochMillis"]), Index(value = ["activityId"])],
)
data class ActivityAttemptEntity(
    @PrimaryKey val attemptId: String,
    val sessionId: String,
    val activityId: String,
    val skillIdsJson: String,
    val responseJson: String,
    val evaluationResult: String,
    val hintsUsed: Int,
    val submittedAtEpochMillis: Long,
)
