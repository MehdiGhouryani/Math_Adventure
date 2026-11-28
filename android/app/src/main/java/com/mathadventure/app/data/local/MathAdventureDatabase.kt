package com.mathadventure.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PilotSessionEntity::class,
        CompletedActivityEntity::class,
        ActivityAttemptEntity::class,
        ActivityDraftEntity::class,
        ReviewAttemptEntity::class,
        ReviewDraftEntity::class,
    ],
    version = 5,
    exportSchema = true,
)
abstract class MathAdventureDatabase : RoomDatabase() {
    abstract fun pilotSessionDao(): PilotSessionDao

    companion object {
        const val DATABASE_NAME = "math_adventure_local.db"

        /** Legacy v1 -> v2 bridge. v2 existed only to support a now-deferred remote Outbox. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS outbox_events (
                        eventId TEXT NOT NULL,
                        idempotencyKey TEXT NOT NULL,
                        attemptId TEXT NOT NULL,
                        eventType TEXT NOT NULL,
                        payloadJson TEXT NOT NULL,
                        status TEXT NOT NULL,
                        attemptCount INTEGER NOT NULL,
                        createdAtEpochMillis INTEGER NOT NULL,
                        leaseOwner TEXT,
                        leaseExpiresAtEpochMillis INTEGER,
                        lastErrorCode TEXT,
                        lastErrorMessage TEXT,
                        deliveredAtEpochMillis INTEGER,
                        PRIMARY KEY(eventId),
                        FOREIGN KEY(attemptId) REFERENCES activity_attempts(attemptId)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )""".trimIndent(),
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_outbox_events_idempotencyKey ON outbox_events(idempotencyKey)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_outbox_events_status_createdAtEpochMillis ON outbox_events(status, createdAtEpochMillis)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_outbox_events_status_leaseExpiresAtEpochMillis ON outbox_events(status, leaseExpiresAtEpochMillis)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_outbox_events_attemptId ON outbox_events(attemptId)")
            }
        }

        /** v2 -> v3 removes the deferred sync queue but preserves sessions, attempts and completion evidence. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS outbox_events")
            }
        }

        /** v3 -> v4 adds resumable local interaction drafts, scoped to a session and activity. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS activity_drafts (
                        sessionId TEXT NOT NULL,
                        activityId TEXT NOT NULL,
                        draftType TEXT NOT NULL,
                        stateJson TEXT NOT NULL,
                        lastEvaluationResult TEXT,
                        updatedAtEpochMillis INTEGER NOT NULL,
                        PRIMARY KEY(sessionId, activityId),
                        FOREIGN KEY(sessionId) REFERENCES pilot_sessions(sessionId)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )""".trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_activity_drafts_updatedAtEpochMillis " +
                        "ON activity_drafts(updatedAtEpochMillis)",
                )
            }
        }

        /** v4 -> v5 adds isolated review history and resumable review drafts. */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS review_attempts (
                        attemptId TEXT NOT NULL PRIMARY KEY,
                        packId TEXT NOT NULL,
                        contentReleaseId TEXT NOT NULL,
                        activityId TEXT NOT NULL,
                        skillIdsJson TEXT NOT NULL,
                        responseJson TEXT NOT NULL,
                        evaluationResult TEXT NOT NULL,
                        hintsUsed INTEGER NOT NULL,
                        submittedAtEpochMillis INTEGER NOT NULL
                    )""".trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_review_attempts_packId_contentReleaseId_activityId_submittedAtEpochMillis " +
                        "ON review_attempts(packId, contentReleaseId, activityId, submittedAtEpochMillis)",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_review_attempts_activityId ON review_attempts(activityId)")
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS review_drafts (
                        packId TEXT NOT NULL,
                        contentReleaseId TEXT NOT NULL,
                        activityId TEXT NOT NULL,
                        draftType TEXT NOT NULL,
                        stateJson TEXT NOT NULL,
                        lastEvaluationResult TEXT,
                        hintsUsed INTEGER NOT NULL,
                        lastHintTextFa TEXT,
                        updatedAtEpochMillis INTEGER NOT NULL,
                        PRIMARY KEY(packId, contentReleaseId, activityId)
                    )""".trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_review_drafts_updatedAtEpochMillis " +
                        "ON review_drafts(updatedAtEpochMillis)",
                )
            }
        }

        val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
    }
}
