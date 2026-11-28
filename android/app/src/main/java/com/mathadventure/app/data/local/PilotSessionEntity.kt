package com.mathadventure.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pilot_sessions",
    indices = [Index(value = ["packId", "contentReleaseId", "updatedAtEpochMillis"])],
)
data class PilotSessionEntity(
    @PrimaryKey val sessionId: String,
    val packId: String,
    val contentReleaseId: String,
    val contentSchemaVersion: String,
    val activeActivityIndex: Int,
    val correctCount: Int,
    val hintsUsedForCurrentActivity: Int,
    val lastHintTextFa: String?,
    val status: String,
    val startedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
