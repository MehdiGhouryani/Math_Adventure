# گزارش PR-005 — تکمیل Learning/Activity Engine و اعتبارسنج محتوا

## خلاصه
این تغییر، v0.19 Local-First را از نظر موتور محتوا و لایه نمایش فعالیت‌ها منظم‌تر و قابل آزمون‌تر می‌کند. تمرکز روی کودک و اجرای محلی باقی مانده است؛ هیچ Backend، هویت والد یا Sync جدیدی فعال نشده است.

## تغییرات اصلی

1. انتقال مدل‌های `LessonContent` و `PilotContentPack` به `ContentModels.kt` مستقل از Android API.
2. تکمیل `ActivityContentValidator` برای کنترل عنوان/دستور/بازخورد/راهنمایی، ارتباط lesson/activity/skill/section، محدوده پایه و سازگاری پاسخ با مقدارهای prompt.
3. پوشش معنایی هفت نوع prompt شامل CountSequence، CountTotal، ContinuePattern، CompareSets، NumberNeighbor، CombineGroups و RemoveObjects.
4. افزودن ۷ سناریوی محتوای معتبر و ۱۲ سناریوی محتوای نامعتبر در تست‌های مستقل Kotlin.
5. افزودن ۴ تست JUnit برای Content Validator در Gradle test source.
6. استخراج شاخه‌های UI فعالیت به `ActivityPromptRenderer.kt`؛ فایل Navigation دیگر جزئیات rendererها را در خود نگه نمی‌دارد.
7. استفاده از `FlowRow` برای گزینه‌های عددی و چیدمان چندسطره در موبایل باریک.
8. به‌روزرسانی کنترل استاتیک برای اطمینان از حضور تمام Rendererها و تست‌های محتوا.

## آزمون‌ها

- `python scripts/validate_contracts.py` — PASS
- `bash android/scripts/test-domain.sh` — PASS
- `python scripts/validate_android_foundation.py` — PASS
- `python scripts/test_local_sqlite_migrations.py` — PASS
- Parse فایل‌های JSON فعال و TOML — PASS

## محدودیت
Android Gradle Build، JUnit از طریق Gradle، Room Instrumentation و UI/TalkBack در این محیط اجرا نشده‌اند؛ بنابراین کامپایل و رفتار runtime اندروید همچنان نیازمند Android Studio یا CI است.

## تصمیمات خارج از دامنه
PostgreSQL، NestJS، CMS، Parent Identity/OTP/JWT، Outbox و WorkManager همچنان Deferred و در آرشیو هستند.
