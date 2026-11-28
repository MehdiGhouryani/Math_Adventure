# PR-004 — Backend Foundation & Idempotent Learning Event Ingestion

## Scope delivered in source

- NestJS 12 modular monolith foundation with versioned `/v1` prefix.
- Health and PostgreSQL readiness endpoints.
- HS256 JWT access-token verification with explicit `iss`, `aud`, `sub` UUID, `jti` UUID, `iat`, `exp`, `token_use=access` and a maximum 15-minute token lifetime. Token issuance, OTP, refresh and logout are intentionally not implemented here.
- Authenticated `POST /v1/sync/events:batch`.
- Parent identity comes only from verified JWT; each event's child ID is checked against active child ownership.
- Maximum 100 events per batch, 512 KiB request body and 16 KiB per payload. This release accepts only `attempt.recorded`; unknown payload keys, unsupported response shapes and PII-like field names are rejected.
- Server-side atomic idempotency: event primary key + unique `(parent_id, idempotency_key)` plus a canonical SHA-256 payload fingerprint.
- Per-event result statuses: accepted, duplicate, rejected. A replay with the same identity and content is duplicate; conflicting reuse is rejected.
- Checksum-protected, advisory-locked PostgreSQL migration runner. Migration 0001 is the existing v001 SQL baseline; migration 0002 adds idempotency columns and indexes without deleting prior rows.
- Android local event type normalized to `attempt.recorded`; a wire mapper requires childId from authenticated profile context, not payload.
- Docker Compose local backend service and PostgreSQL 16.16 baseline; GitHub Actions integration workflow.

## Source truth / integration boundary

Android Pilot currently starts without a signed-in parent or linked child profile. Its wire mapper accepts an authenticated `childId`, but the app does not yet store/resolve that context. The server endpoint is implemented and can be tested with issued JWTs, but end-to-end Android upload is not enabled. The auth token issuer and child-profile creation/selection need to be implemented before setting the Android gateway `isConfigured=true`.

Only `attempt.recorded` is accepted by the ingestion endpoint in this PR. Other database event types remain reserved for later versioned contracts and are rejected by this endpoint until their payload schemas and privacy review are complete. The endpoint currently stores raw append-only evidence only; it does not infer mastery or create skill-status snapshots.

## Toolchain

- NestJS packages pinned to 12.6.3; Nest 12 supports Node 20.19+ or 22.12+ at runtime. Nest CLI generation requires Node 22.22.3+, 24.15+, or 26+; repository `.nvmrc` is set to 26.13.1.
- PostgreSQL local baseline pinned to 16.16 (supported major line).
- node-postgres `pg` 8.23.1.

Direct package versions are pinned in `backend/package.json`. `package-lock.json` could not be generated in this environment because npm registry access timed out; the CI workflow and Dockerfile currently use `npm install`. Generate and commit a lockfile in a network-enabled environment, then switch CI and Docker builds to `npm ci`.

## Verification status

- Pure event-contract and idempotency tests: executed locally with Node test runner (8 tests, PASS). Repository contract/static checks also PASS.
- Static validation: OpenAPI syntax, SQL migration references, Nest source import paths, and workflow configuration reviewed.
- Nest TypeScript build and PostgreSQL integration tests: not executed in this environment because dependencies could not be fetched and Docker/PostgreSQL binaries are unavailable. CI workflow is supplied to run these against a real PostgreSQL 16.16 service.
