# QA Report — Math Adventure v0.18

تاریخ: ۲۷ نوامبر ۲۰۲۶

## PASS — اجراشده در محیط حاضر
| آزمون | نتیجه | دامنه |
|---|---|---|
| Node built-in test runner | PASS — 8/8 | event envelope، idempotency، PII key guard، strict attempt schema، conflict classification، runtime `.mjs` copy |
| Product/Contract validator | PASS | 3 Pilot activities، دو renderer، 3 skill IDs در Pilot، 52 skill IDs، 24 OpenAPI operations و 30 backlog tasks |
| Android foundation static validator | PASS | pack/release binding، 4 Room entities، resume/stale guard، 10 Instrumentation tests declared، Outbox/WorkManager wiring |
| Outbox SQLite schema check | PASS | DDL migration، 4 index، unique idempotency/attempt constraints، cascade delete |
| YAML/JSON/TOML parsing | PASS | OpenAPI، GitHub Actions workflow، Docker Compose و تمام فایل‌های JSON/TOML |
| OpenAPI mirror | PASS | `contracts/openapi.yaml` و `04_Technical_Documentation/contracts/openapi.yaml` byte-identical |
| TypeScript syntax transpile | PASS — 14 فایل | بررسی نحوی با TypeScript سراسری 5.8.3؛ **type-check کامل نیست** |
| JavaScript syntax | PASS | تمام فایل‌های `.mjs` در backend/src، backend/scripts و backend/test |

## Static/code review checks
- `backend/src/sync/event-policy.mjs` فقط event نوع `attempt.recorded` را برای ingestion فعال می‌کند.
- payload باید دقیقاً 11 فیلد شناخته‌شده داشته باشد؛ `additionalProperties` عملاً رد می‌شود و responseهای عددی/انتخاب/ترتیب schema مستقل دارند.
- `occurredAt` باید timestamp دارای timezone باشد.
- JWT باید HS256، issuer/audience، UUID `sub`/`jti`، `iat`/`exp` و TTL حداکثر 900 ثانیه داشته باشد؛ parent status در DB بررسی می‌شود.
- parentId از body پذیرفته نمی‌شود؛ ownership هر childId در هر batch کنترل می‌شود.
- migration 0002 با baseline ایجادکننده pgcrypto سازگار است؛ adoption legacy schema جدول‌ها، ستون‌های کلیدی و pgcrypto را بررسی می‌کند.
- build script فایل `event-policy.mjs` را پس از `tsc` به `dist` کپی می‌کند و test مستقل آن را بررسی کرد.
- root `.env.example` تنها template محیطی است؛ نمونهٔ تکراری ناقص `ops/.env.example` حذف شد.

## NOT RUN — محیط فاقد پیش‌نیاز
| آزمون | علت |
|---|---|
| `npm install` / package-lock | اتصال npm registry timeout شد |
| TypeScript full type-check | با TypeScript 6.0.3 پروژه اجرا نشد؛ transpile نحوی بالا جایگزین type-check نیست |
| Nest `npm run build` | وابستگی‌های Nest نصب نشده‌اند |
| PostgreSQL migrations | Docker/PostgreSQL binaries در این محیط موجود نیستند |
| `npm run test:integration` | نیازمند Build backend و PostgreSQL واقعی |
| Android Gradle Build / APK | Android SDK و Gradle distribution دریافت نشد |
| Room Instrumentation روی Emulator | Emulator/adb/SDK در دسترس نیست |

## گیت‌های باز
1. Generate/commit `backend/package-lock.json` و سپس استفاده از `npm ci` در CI/Docker.
2. اجرای backend workflow روی runner شبکه‌دار و رفع واقعی Build/Migration/Integration.
3. Security review مستقل JWT issuer/refresh/revoke، OTP rate limits و secrets.
4. Android Build/Instrumentation روی Android Studio/CI.
5. Auth/Parent/Child implementation و اتصال end-to-end؛ تا آن زمان Gateway خاموش بماند.

**نتیجه:** سورس برش Backend و قرارداد ingestion آماده بازبینی و اجرای CI است؛ اما Build/runtime واقعی و Production readiness تأیید نشده‌اند.
