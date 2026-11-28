package com.mathadventure.app.data.local

import androidx.room.Entity
import androidx.room.Index

/** Resumable state for an optional review activity; isolated from main-session drafts. */
@Entity(
    tableName = "review_drafts",
    primaryKeys = ["packId", "contentReleaseId", "activityId"],
    indices = [Index(value = ["updatedAtEpochMillis"])],
)
data class ReviewDraftEntity(
    val packId: String,
    val contentReleaseId: String,
    val activityId: String,
    val draftType: String,
    val stateJson: String,
    val lastEvaluationResult: String?,
    val hintsUsed: Int,
    val lastHintTextFa: String?,
    val updatedAtEpochMillis: Long,
)
