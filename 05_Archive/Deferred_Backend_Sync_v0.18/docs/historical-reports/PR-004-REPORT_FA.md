# PR-004 — Backend Foundation & Idempotent Learning Event Ingestion

## هدف
ساخت نخستین برش Backend واقعی برای دریافت شواهد تلاش آموزشی از Outbox اندروید، بدون فعال‌کردن زودهنگام Gateway و بدون محاسبهٔ mastery.

## تغییرات سورس
1. NestJS 12 Modular Monolith با نسخه‌بندی `/v1` و health/readiness endpoints.
2. PostgreSQL pool، transaction helper و migration runner شماره‌دار با advisory lock و SHA-256 checksum.
3. انتقال baseline موجود به migration `0001_initial_schema.sql` و اضافه‌کردن `0002_learning_event_idempotency.sql` برای `idempotency_key` و `payload_sha256`.
4. Auth guard فقط access JWT HS256 با issuer/audience، UUID `sub` و `jti`، `iat` و `exp` و عمر حداکثر ۱۵ دقیقه را می‌پذیرد؛ وضعیت والد باید `active` باشد. Token issuer در این PR وجود ندارد.
5. `POST /v1/sync/events:batch` با parent identity از JWT و child ownership check برای هر رویداد.
6. API در این نسخه فقط `attempt.recorded` را می‌پذیرد. payload دقیق 11 فیلدی، نوع پاسخ nested و شناسه‌های safe-token اعتبارسنجی می‌شوند؛ event typeهای دیگر تا schema/privacy review بعدی رد می‌شوند.
7. Idempotency: event UUID primary key + unique `(parent_id,idempotency_key)` + canonical SHA-256 fingerprint. Exact replay -> `duplicate`; conflicting reuse -> `rejected`.
8. OpenAPI root و نسخهٔ فنی همسان و شامل `AttemptRecordedPayload` بسته است.
9. Android Outbox event type با API به `attempt.recorded` هماهنگ و `LearningEventWireMapper` افزوده شد؛ `childId` فقط از authenticated active-child context می‌آید.
10. Docker Compose Backend/PostgreSQL و GitHub Actions migration/integration workflow اضافه شد.
11. TypeScript Build بعد از `tsc` فایل `.mjs` مشترک policy را صریحاً به `dist` کپی می‌کند؛ برای این مسیر unit test افزوده شد.

## محدودهٔ خارج از PR
- OTP/SMS provider، challenge/verify، token issuance، refresh rotation و revoke.
- Parent/Child CRUD و active-child selection در Android.
- Android authenticated HTTP Gateway؛ Gateway همچنان Disabled است.
- Content APIs، CMS، storage object، skill evidence projection، mastery status و dashboard.

## کنترل‌ها
- Node tests: 8/8 PASS.
- Contract validation: PASS؛ 24 OpenAPI operations و 30 backlog tasks.
- Android foundation static check و Outbox SQLite DDL check: PASS.
- YAML/JSON/TOML parse و OpenAPI mirror: PASS.
- Nest build و PostgreSQL integration در این محیط اجرا نشده‌اند؛ lockfile هم به علت npm registry timeout تولید نشده است.

## ریسک/گیت تحویل
این برش برای review و CI آماده است، نه production. قبل از فعال‌کردن Android Gateway باید lockfile، Nest build، PostgreSQL migrations/integration، Auth/OTP، Child Profile و end-to-end retry/idempotency در CI/device سبز شوند.
