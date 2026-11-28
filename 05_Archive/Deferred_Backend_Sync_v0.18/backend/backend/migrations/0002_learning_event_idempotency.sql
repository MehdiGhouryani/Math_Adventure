-- Add server-enforced idempotency to append-only learning event ingestion.
-- Existing rows receive a deterministic legacy key so the migration is non-destructive.
ALTER TABLE learning_events
  ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(200),
  ADD COLUMN IF NOT EXISTS payload_sha256 CHAR(64);

UPDATE learning_events
SET idempotency_key = COALESCE(idempotency_key, 'legacy:' || event_id::text),
    payload_sha256 = COALESCE(
      payload_sha256,
      encode(digest(convert_to(payload::text, 'UTF8'), 'sha256'), 'hex')
    )
WHERE idempotency_key IS NULL OR payload_sha256 IS NULL;

ALTER TABLE learning_events
  ALTER COLUMN idempotency_key SET NOT NULL,
  ALTER COLUMN payload_sha256 SET NOT NULL;

DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint WHERE conname = 'learning_events_idempotency_key_length_check'
  ) THEN
    ALTER TABLE learning_events
      ADD CONSTRAINT learning_events_idempotency_key_length_check
      CHECK (length(idempotency_key) BETWEEN 1 AND 200);
  END IF;
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint WHERE conname = 'learning_events_payload_sha256_check'
  ) THEN
    ALTER TABLE learning_events
      ADD CONSTRAINT learning_events_payload_sha256_check
      CHECK (payload_sha256 ~ '^[a-f0-9]{64}$');
  END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS ux_learning_events_parent_idempotency
  ON learning_events(parent_id, idempotency_key);
CREATE INDEX IF NOT EXISTS idx_learning_events_received_at
  ON learning_events(received_at DESC);
