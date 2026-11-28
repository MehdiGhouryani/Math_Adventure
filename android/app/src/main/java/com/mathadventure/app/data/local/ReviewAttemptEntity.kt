package com.mathadventure.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A reviewed/practice attempt is deliberately stored outside the main learning session.
 * It never completes a lesson activity or changes the main session cursor.
 */
@Entity(
    tableName = "review_attempts",
    indices = [
        Index(value = ["packId", "contentReleaseId", "activityId", "submittedAtEpochMillis"]),
        Index(value = ["activityId"]),
    ],
)
data class ReviewAttemptEntity(
    @PrimaryKey val attemptId: String,
    val packId: String,
    val contentReleaseId: String,
    val activityId: String,
    val skillIdsJson: String,
    val responseJson: String,
    val evaluationResult: String,
    val hintsUsed: Int,
    val submittedAtEpochMillis: Long,
)
