# گزارش PR-002 تا PR-004 — Android Foundation و Local Progress

## تغییرات
1. Navigation Compose با سه route.
2. PilotSessionViewModel با StateFlow، بارگذاری IO و عملیات coroutine.
3. Room v1 و سه Entity با foreign key/cascade delete.
4. PilotProgressRepository با تراکنش برای عملیات مهم و resume.
5. خواندن packId، contentReleaseId و schemaVersion از Pilot Pack.
6. ذخیره تلاش، پاسخ خام، skill IDs، hint count و وضعیت تکمیل.
7. guard برای فعالیت stale و release/schema mismatch.
8. نمایش خطای ذخیره در صفحه Pilot.

## رفتار داده
- تلاش INCORRECT ثبت می‌شود اما فعالیت را تکمیل نمی‌کند.
- تلاش CORRECT تکمیل یکتای فعالیت را ایجاد می‌کند.
- تکرار ثبت تکمیل، correctCount را دوباره افزایش نمی‌دهد.
- نشست انتشار محتوای جدید از نشست انتشار قبلی جداست.
- هیچ وضعیت mastery یا درصد تسلط تولید نمی‌شود.

## تست
- `android/scripts/test-domain.sh`: PASS.
- `scripts/validate_contracts.py`: PASS.
- Static checks برای TOML، JSON، manifest و wiring: PASS.
- Instrumentation tests نوشته شده‌اند ولی روی Emulator اجرا نشده‌اند.
- Gradle Build اجرا نشده؛ Gradle distribution از services.gradle.org به دلیل DNS قابل دریافت نبود و Android SDK در محیط نصب نیست.

## موارد خارج از PR
DataStore، Outbox، WorkManager، API sync، Auth/OTP، Backend و CMS.
