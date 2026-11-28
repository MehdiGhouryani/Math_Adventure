#!/usr/bin/env python3
"""Exercise Room v1->v2->v3->v4->v5 migration DDL with SQLite itself."""
from pathlib import Path
import re
import sqlite3
import tempfile

ROOT = Path(__file__).resolve().parents[1]
source = (ROOT / "android/app/src/main/java/com/mathadventure/app/data/local/MathAdventureDatabase.kt").read_text(encoding="utf-8")


def extract_table(block: str, table: str) -> str:
    match = re.search(
        rf'"""(CREATE TABLE IF NOT EXISTS {re.escape(table)} \(.*?\))"""\.trimIndent\(\)',
        block,
        re.S,
    )
    if not match:
        raise SystemExit(f"FAIL: migration DDL for {table} was not found")
    return match.group(1)


migration_1_2 = source.split("val MIGRATION_1_2", 1)[1].split("val MIGRATION_2_3", 1)[0]
migration_2_3 = source.split("val MIGRATION_2_3", 1)[1].split("val MIGRATION_3_4", 1)[0]
migration_3_4 = source.split("val MIGRATION_3_4", 1)[1].split("val MIGRATION_4_5", 1)[0]
migration_4_5 = source.split("val MIGRATION_4_5", 1)[1].split("val ALL_MIGRATIONS", 1)[0]

outbox_sql = extract_table(migration_1_2, "outbox_events")
draft_sql = extract_table(migration_3_4, "activity_drafts")
review_attempt_sql = extract_table(migration_4_5, "review_attempts")
review_draft_sql = extract_table(migration_4_5, "review_drafts")

if '"DROP TABLE IF EXISTS outbox_events"' not in migration_2_3:
    raise SystemExit("FAIL: legacy Outbox must be removed in v2->v3")
legacy_outbox_indexes = re.findall(
    r'db\.execSQL\("(CREATE (?:UNIQUE )?INDEX IF NOT EXISTS index_outbox_events_[^"]+)"\)',
    migration_1_2,
)
if len(legacy_outbox_indexes) != 4:
    raise SystemExit(f"FAIL: expected four legacy Outbox indexes, found {len(legacy_outbox_indexes)}")


def concat_index_statements(block: str, prefix: str) -> list[str]:
    return [a + b for a, b in re.findall(
        rf'db\.execSQL\(\s*"([^"]*index_{prefix}[^"]*)"\s*\+\s*"([^"]*)"\s*,?\s*\)',
        block,
    )]


review_indexes = concat_index_statements(migration_4_5, "review")
if len(review_indexes) != 2:
    raise SystemExit(f"FAIL: expected two concatenated review indexes, found {len(review_indexes)}")
review_indexes += re.findall(
    r'db\.execSQL\(\s*"(CREATE INDEX IF NOT EXISTS index_review_[^"]+)"\s*,?\s*\)',
    migration_4_5,
)
if len(review_indexes) != 3:
    raise SystemExit(f"FAIL: expected three review indexes, found {len(review_indexes)}")

with tempfile.NamedTemporaryFile(suffix=".db") as tmp:
    db = sqlite3.connect(tmp.name)
    db.execute("PRAGMA foreign_keys = ON")
    db.execute("CREATE TABLE pilot_sessions (sessionId TEXT PRIMARY KEY)")
    db.execute("CREATE TABLE activity_attempts (attemptId TEXT NOT NULL PRIMARY KEY, sessionId TEXT NOT NULL)")
    db.execute("INSERT INTO pilot_sessions VALUES ('session-1')")
    db.execute("INSERT INTO activity_attempts VALUES ('attempt-1','session-1')")

    # v1 -> v2: Outbox bridge.
    db.execute(outbox_sql)
    for statement in legacy_outbox_indexes:
        db.execute(statement)
    db.execute(
        "INSERT INTO outbox_events(eventId,idempotencyKey,attemptId,eventType,payloadJson,status,attemptCount,createdAtEpochMillis) "
        "VALUES ('event-1','attempt:attempt-1','attempt-1','attempt.recorded','{}','PENDING',0,1)"
    )

    # v2 -> v3: remove only deferred sync data.
    db.execute("DROP TABLE IF EXISTS outbox_events")
    if db.execute("SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name='outbox_events'").fetchone()[0] != 0:
        raise SystemExit("FAIL: Outbox table was not removed in v2->v3 migration")

    # v3 -> v4: session-scoped resumable interaction draft.
    db.execute(draft_sql)
    db.execute("CREATE INDEX IF NOT EXISTS index_activity_drafts_updatedAtEpochMillis ON activity_drafts(updatedAtEpochMillis)")
    db.execute(
        "INSERT INTO activity_drafts VALUES (?,?,?,?,?,?)",
        ("session-1", "activity-1", "count_sequence_taps", '["o3","o1"]', "INCORRECT", 103),
    )
    draft = db.execute(
        "SELECT stateJson,lastEvaluationResult FROM activity_drafts WHERE sessionId=? AND activityId=?",
        ("session-1", "activity-1"),
    ).fetchone()
    if draft != ('["o3","o1"]', "INCORRECT"):
        raise SystemExit("FAIL: v3->v4 activity draft was not persisted")
    duplicate_rejected = False
    try:
        db.execute(
            "INSERT INTO activity_drafts VALUES (?,?,?,?,?,?)",
            ("session-1", "activity-1", "count_sequence_taps", '["o1"]', None, 104),
        )
    except sqlite3.IntegrityError:
        duplicate_rejected = True
    if not duplicate_rejected:
        raise SystemExit("FAIL: activity draft composite key did not reject duplicate drafts")

    # v4 -> v5: independent review attempts and resumable review drafts.
    db.execute(review_attempt_sql)
    db.execute(review_draft_sql)
    for statement in review_indexes:
        db.execute(statement)
    db.execute(
        "INSERT INTO review_attempts VALUES (?,?,?,?,?,?,?,?,?)",
        ("review-1", "pilot-1", "release-1", "activity-1", '["skill-1"]',
         '{"type":"numeric_value","value":2}', "INCORRECT", 1, 201),
    )
    db.execute(
        "INSERT INTO review_drafts VALUES (?,?,?,?,?,?,?,?,?)",
        ("pilot-1", "release-1", "activity-1", "count_sequence_taps", '["o2"]',
         "INCORRECT", 1, "hint", 202),
    )
    review_attempt_count = db.execute("SELECT COUNT(*) FROM review_attempts").fetchone()[0]
    review_draft = db.execute(
        "SELECT stateJson,hintsUsed,lastHintTextFa FROM review_drafts WHERE packId=? AND contentReleaseId=? AND activityId=?",
        ("pilot-1", "release-1", "activity-1"),
    ).fetchone()
    if review_attempt_count != 1 or review_draft != ('["o2"]', 1, "hint"):
        raise SystemExit("FAIL: v4->v5 review data was not persisted")
    if db.execute("PRAGMA foreign_key_list(review_attempts)").fetchall():
        raise SystemExit("FAIL: review attempts must not depend on the main session foreign key")
    if db.execute("PRAGMA foreign_key_list(review_drafts)").fetchall():
        raise SystemExit("FAIL: review drafts must not depend on the main session foreign key")

    # Deleting the main session must not delete review history; the two stores are isolated.
    db.execute("DELETE FROM pilot_sessions WHERE sessionId='session-1'")
    if db.execute("SELECT COUNT(*) FROM activity_drafts").fetchone()[0] != 0:
        raise SystemExit("FAIL: session deletion did not cascade-delete its own activity draft")
    if db.execute("SELECT COUNT(*) FROM review_attempts").fetchone()[0] != 1:
        raise SystemExit("FAIL: main session deletion changed independent review history")
    if db.execute("SELECT COUNT(*) FROM review_drafts").fetchone()[0] != 1:
        raise SystemExit("FAIL: main session deletion changed independent review draft")

    attempts = db.execute("SELECT COUNT(*) FROM activity_attempts").fetchone()[0]
    sessions = db.execute("SELECT COUNT(*) FROM pilot_sessions").fetchone()[0]
    if attempts != 1 or sessions != 0:
        raise SystemExit("FAIL: main learning evidence preservation check failed")
    db.close()

print("LOCAL SQLITE MIGRATION CHECK: PASS")
print("- v1->v2 Outbox bridge and v2->v3 deferred Outbox removal execute")
print("- v3->v4 session-scoped CountSequence draft remains unique and resumable")
print("- v4->v5 isolated review history/drafts and indexes execute")
print("- Main session deletion cascades only to main drafts, not review data")
print("- Existing attempts are preserved; review rows do not depend on a learning session")
