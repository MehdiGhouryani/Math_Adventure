# وضعیت پیاده‌سازی — Math Adventure v0.25.0

## تمرکز نسخه
بهبود دسترس‌پذیری معنایی شش Renderer موجود، بدون افزودن محتوای آموزشی تأییدنشده.

## تغییرات
1. یک helper مستقل pure Kotlin با نام `ActivityAccessibilityText` برای ساخت برچسب‌های معنایی فارسی اضافه شد.
2. در نمایش بصری CountTotal، نقطه‌های تزئینی زیر یک توصیف گروهی قرار می‌گیرند.
3. کارت‌های CompareSets با عنوان گروه و تعداد مهره‌ها توصیف می‌شوند.
4. گروه‌های CombineGroups و عملگر جمع توصیف شنیداری روشن دارند.
5. تصویر RemoveObjects به‌صورت یک عبارت شامل کل، برداشته‌شده و باقی‌مانده ارائه می‌شود.
6. هر مهره CountSequence برچسب شماره و وضعیت شمارش دارد.
7. آزمون متن‌های دسترس‌پذیری به Domain smoke checks و JUnit wrapper افزوده شد.
8. نسخه به `0.25.0` و versionCode به 25 ارتقا یافت.

## ثبات معماری
- Room همچنان v5 است؛ هیچ جدول، ستون یا Migration تازه‌ای اضافه نشده.
- هیچ تغییری در Pilot Pack، Skill Graph، ترتیب یادگیری یا adaptive engine ایجاد نشده.
- SQLite/Room تنها دیتابیس فعال است؛ Backend و Sync همچنان deferred هستند.

## آزمون‌های اجراشده — همه PASS
- `bash android/scripts/test-domain.sh` — PASS؛ شامل Activity Accessibility Text.
- `python scripts/validate_contracts.py` — PASS.
- `python scripts/validate_android_foundation.py` — PASS.
- `python scripts/test_local_sqlite_migrations.py` — PASS؛ SQLite v1 تا v5.

گزارش کامل در `QA_REPORT_V0.25_FA.md` و برنامهٔ تست دستی در `ACCESSIBILITY_QA_CHECKLIST_V0.25_FA.md` قرار دارد.

## موارد تأییدنشده
- Gradle Build، APK، Compose runtime، UI semantics tests و Android Emulator.
- خوانش TalkBack، ترتیب فوکوس، بزرگ‌نمایی فونت، تست لمسی و RTL در دستگاه واقعی.
- تأیید آموزشی Pilot Pack و Skill Graph توسط آموزگار پایه اول.

## نکته مهم
این نسخه بهبود معنایی کد را اضافه می‌کند؛ ادعای دسترس‌پذیری کامل یا تأیید TalkBack ندارد.
