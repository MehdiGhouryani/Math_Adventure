package com.mathadventure.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "completed_activities",
    primaryKeys = ["sessionId", "activityId"],
    foreignKeys = [
        ForeignKey(
            entity = PilotSessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["sessionId"])],
)
data class CompletedActivityEntity(
    val sessionId: String,
    val activityId: String,
    val completedAtEpochMillis: Long,
)
