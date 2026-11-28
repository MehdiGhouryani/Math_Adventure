# Room schema snapshots

Room/KSP generates versioned schema JSON files in this directory when an Android Gradle build runs. Do not hand-author generated snapshots.

## Known schema history
- Database v1: sessions, completed activities and attempts.
- Database v2: adds the historical `outbox_events` table and indexes.
- Database v3: removes the deferred Outbox table; learning evidence remains.
- Database v4: adds `activity_drafts` with composite primary key `(sessionId, activityId)`, nullable `lastEvaluationResult`, update-time index and a cascading FK to `pilot_sessions`.
- Database v5: adds independent `review_attempts` and `review_drafts` tables; neither table references the main learning session.

## Release requirement
Android SDK/Gradle was unavailable in the authoring environment, so generated schema JSON snapshots have not been refreshed here. On the first successful Android Gradle/KSP build, generate and review the v5 snapshot, then preserve the historical v1-v4 snapshots from repository history/baseline. Do not treat the Room migration as release-ready until generated schema validation and Android Instrumentation tests pass.
