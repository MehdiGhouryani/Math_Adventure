# Math Adventure Backend

NestJS 12 modular monolith + PostgreSQL. This PR implements the first real server slice: health/readiness, JWT access-token verification (verification only; token issuance/OTP is not implemented), and parent-scoped append-only learning-event batch ingestion with server-side idempotency.

## Prerequisites

- Node.js 26.13.1 (see repository `.nvmrc` and `package.json` engines).
- PostgreSQL 16.16 (supported major line; local Docker Compose uses this patch baseline).

## Local setup

First start the local PostgreSQL service from the repository root using the Compose instructions in `ops/README_LOCAL_DEV_FA.md`. Then from `backend/`:

```bash
cp ../.env.example ../.env
# Set a unique ACCESS_TOKEN_SECRET with at least 32 random bytes.
# If POSTGRES_PASSWORD changes, keep the password in DATABASE_URL in sync.
npm install
npm run build
npm run db:migrate
npm start
```

API:

- `GET /v1/healthz` — liveness.
- `GET /v1/readyz` — PostgreSQL readiness.
- `POST /v1/sync/events:batch` — requires a valid parent access JWT (`sub` UUID, `token_use=access`, issuer and audience as configured).

The auth issuer/OTP module is not implemented in this PR. Tokens must come from the future Auth module. Do not expose a dev-token route in shared environments.

## Event contract

The event envelope requires `eventId`, `idempotencyKey`, `eventType`, `childId`, `occurredAt`, `payloadVersion`, and `payload`. `eventType` is currently restricted to `attempt.recorded`; `session.started`, `hint.used`, `activity.completed` and `session.completed` remain database-reserved but are not accepted by this endpoint yet. The parent identity is always derived from the verified JWT; it is never accepted from the request body. Child ownership is checked against `child_profiles` on every batch ingestion.

`attempt.recorded` payloads are validated against the existing Android Pilot Outbox structure with `additionalProperties=false` semantics, strict nested response shapes and token-like skill/content IDs. The API stores raw evidence only. This PR does not calculate mastery, skill-status snapshots, or dashboard summaries.

Access JWTs must contain a UUID `sub`, UUID `jti`, `token_use=access`, `iat`, `exp` and a lifetime no longer than 15 minutes. A successful event insert returns `accepted`. A byte-equivalent replay with the same event ID and idempotency key returns `duplicate`. Reusing either identity with different content is `rejected`. The database uniqueness constraint is `(parent_id, idempotency_key)` plus the primary key on `event_id`; `payload_sha256` detects conflicting replays.

## Migrations

`migrations/0001_initial_schema.sql` is the repository's `schema_v001.sql` baseline. `0002_learning_event_idempotency.sql` adds server-side idempotency while preserving existing rows.

For an empty database, use `npm run db:migrate`. For a database that was manually provisioned from the old v001 schema and has no `schema_migrations` table, the adoption command checks the expected table set, key columns and `pgcrypto` before recording the baseline. Still take a backup and review the schema before `npm run db:adopt-existing`; never run it against an unknown schema.

Migrations are transaction-wrapped, advisory-locked and checksum-protected. Do not edit an applied migration; add a new numbered migration.

## Test

```bash
npm test
# With a disposable PostgreSQL database already migrated:
DATABASE_URL_TEST=postgresql://... npm run test:integration
```

The integration suite validates authenticated batch ingestion, ownership rejection, exact replay, idempotency conflict handling, token claim policy and unsupported event rejection. It requires a disposable, migrated PostgreSQL database and will skip unless `DATABASE_URL_TEST` is configured.

## Explicit non-goals in this PR

No OTP/SMS provider, refresh-token rotation, parent/child CRUD, CMS, content publishing, storage bucket, skill-evidence projection, analytics or production deployment. The Android client also cannot send events yet because its current anonymous Pilot session has no authenticated `childId`; the mapping and activation remain a separate integration step after parent/child identity is built.
