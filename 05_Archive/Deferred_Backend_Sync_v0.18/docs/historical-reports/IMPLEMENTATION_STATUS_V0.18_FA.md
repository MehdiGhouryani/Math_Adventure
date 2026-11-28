# وضعیت پیاده‌سازی v0.18

| جزء | وضعیت |
|---|---|
| Android Compose / Navigation / ViewModel | سورس از v0.15؛ Build واقعی این محیط تأیید نشده |
| Room local progress + Outbox | پیاده‌سازی شده در سورس؛ مهاجرت/Instrumentation واقعی روی Emulator باز است |
| WorkManager / retry / dead-letter | پیاده‌سازی سورس؛ gateway ارسال شبکه‌ای خاموش |
| Backend NestJS 12 modular monolith | سورس اولیه اضافه شده؛ TypeScript build واقعی اجرا نشده |
| Health / readiness | پیاده‌سازی شده |
| JWT access verifier | HS256، issuer/audience، sub/jti UUID، iat/exp و TTL حداکثر ۱۵ دقیقه؛ token issuer/refresh/revoke وجود ندارد |
| Parent-child ownership | childId به parent فعال محدود می‌شود؛ CRUD و انتخاب کودک انجام نشده |
| Batch event ingestion | endpoint پیاده شده؛ فقط `attempt.recorded` در این نسخه پذیرفته می‌شود |
| Server idempotency | unique `(parent_id,idempotency_key)` + event UUID + SHA-256 fingerprint در SQL/service؛ PostgreSQL CI هنوز اجرا نشده |
| PostgreSQL migrations | checksum/advisory-lock runner و migration 0001/0002 اضافه شده؛ اجرا روی PostgreSQL واقعی باز است |
| OpenAPI | ۲۴ عملیات و schema دقیق AttemptRecordedPayload؛ نسخه root و مستندات همسان |
| Backend CI | workflow build/unit/migration/integration اضافه شده؛ اجرای Remote CI pending |
| npm lockfile | تولید نشده؛ npm registry در محیط ساخت timeout شد |
| CMS | انجام نشده |
| OTP / token issuer / refresh / revoke | انجام نشده |
| Parent/child CRUD | انجام نشده |
| Android HTTP Gateway | mapper آماده است، اما Gateway و child auth context وصل نیستند |
| Skill evidence projection / mastery / parent report | انجام نشده؛ endpoint فعلاً raw append-only attempt evidence ذخیره می‌کند |

## تست‌های اجراشده در محیط حاضر
- Backend Node unit/policy/runtime-copy tests: **۸ از ۸ PASS**.
- `scripts/validate_contracts.py`: PASS؛ ۳ فعالیت Pilot، ۵۲ skill ID، ۲۴ OpenAPI operation و ۳۰ task.
- `scripts/validate_android_foundation.py`: PASS (اعتبارسنجی استاتیک؛ نه کامپایل Android).
- `scripts/test_outbox_schema.py`: PASS؛ DDL و قیود Outbox با SQLite.
- YAML/JSON/TOML parse و تطبیق دو نسخه OpenAPI: PASS.

## موارد اجرا نشده / گیت باز
- Nest TypeScript build و تست Integration با PostgreSQL اجرا نشده‌اند؛ وابستگی‌ها از npm registry دریافت نشدند و Docker/PostgreSQL محلی در دسترس نیستند.
- npm `package-lock.json` تولید نشده؛ پس از دسترسی شبکه باید `npm install`، ثبت lockfile و تغییر CI/Docker به `npm ci` انجام شود.
- Android Gradle build و Room instrumentation نیازمند Android Studio/SDK یا CI هستند.

## مسیر بعدی
1. اجرای backend CI و رفع خطاهای Build/Migration/Integration در محیط شبکه‌دار.
2. Auth Module: OTP adapter، challenge/verify، token issue/refresh/revoke و rate-limit.
3. Parent/Child API و انتخاب پروفایل فعال در Android؛ ذخیره امن token.
4. تکمیل HTTP Gateway و اتصال پاسخ سرور به وضعیت Outbox؛ فقط پس از end-to-end test فعال شود.
5. بعد از آن Content pull / CMS و skill evidence projection.
