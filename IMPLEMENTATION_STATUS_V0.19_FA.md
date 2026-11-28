# گزارش وضعیت پیاده‌سازی — v0.19.0

## تمرکز نسخه
بازگشت به MVP ساده و کودک‌محور: SQLite/Room و موتور یادگیری/فعالیت. Backend، Identity، PostgreSQL، CMS و Sync از مسیر فعال خارج‌اند و فقط در آرشیو حفظ شده‌اند.

## تغییرات اجراشده
1. Room فعال به نسخه ۳: نشست، فعالیت تکمیل‌شده و تلاش؛ مهاجرت ۲→۳ جدول قدیمی Outbox را حذف می‌کند و داده یادگیری را نگه می‌دارد.
2. `LearningGraphAnalyzer` روی ۵۲ مهارت و ۲۵ بخش اجرا می‌شود؛ خطاهای ساختاری و چرخه پیش‌نیاز گزارش می‌شوند.
3. شش Renderer در allowlist و mapper محتوا پیاده شده‌اند.
4. Pilot Pack نمونه شامل ۷ فعالیت تألیفی/پیش‌نویس در ۵ درس و ۷ مهارت یکتا است.
5. مدل‌های `LessonContent` و `PilotContentPack` از Android Repository جدا شده‌اند تا اعتبارسنجی محتوا مستقل و قابل تست باشد.
6. `ActivityContentValidator` اتصال درس/فعالیت/مهارت/بخش/Renderer/روش پاسخ را بررسی می‌کند و اکنون سازگاری پاسخ را با داده مسئله نیز محاسبه می‌کند: تعداد کل، ترتیب شمارش، عدد قبل/بعد، مقایسه مجموعه‌ها، جمع دو گروه و باقی‌مانده پس از برداشتن.
7. شش شاخه UI در `ActivityPromptRenderer.kt` از پوسته Navigation جدا شده‌اند؛ گزینه‌های عددی و نمایش اشیا از `FlowRow` برای چیدمان منعطف استفاده می‌کنند.
8. `SkillEvidenceAggregator` تلاش‌ها، پاسخ‌های درست، فعالیت‌های دیده‌شده و snapshot راهنمایی را تجمیع می‌کند و status/mastery نمی‌سازد.
9. جریان مشاهده نشست و شواهد با `flatMapLatest` به نشست فعلی محدود شده است؛ hint snapshot تکراری در تلاش مجدد دو بار جمع نمی‌شود.
10. Backend/Auth/PostgreSQL/CMS/Outbox/WorkManager/OpenAPI در آرشیو نگه داشته شده‌اند و از Build فعال خارج‌اند.

## آزمون‌های اجراشده در این محیط
- `python scripts/validate_contracts.py` — PASS: هفت فعالیت، شش نوع Renderer، هفت Skill ID، ۵۲ مهارت، ۲۵ بخش و ۳۸ وظیفه با وابستگی معتبر.
- `bash android/scripts/test-domain.sh` — PASS: ۹ حالت evaluator، مسیر Graph/Evidence، هفت Renderer معتبر و ۱۲ حالت محتوای نامعتبر.
- `python scripts/validate_android_foundation.py` — PASS: مدل Local-First، Room v3، جداسازی Renderer UI و تست‌های تعریف‌شده.
- `python scripts/test_local_sqlite_migrations.py` — PASS: اجرای DDL نسخه‌های قدیمی و حفظ Session/Attempt پس از حذف Outbox.
- Parse همه JSONهای فعال و Version Catalog TOML — PASS.

## آزمون‌های تعریف‌شده اما اجرا‌نشده
- چهار تست JUnit برای `ActivityContentValidator` به مجموعه تست Android اضافه شده‌اند، اما Gradle Test در این محیط اجرا نشده است.
- Android Gradle Build، APK و Room/UI Instrumentation روی Emulator اجرا نشده‌اند؛ Android SDK/Emulator در محیط نویسندگی موجود نیست و دریافت Gradle به‌دلیل محدودیت DNS ممکن نشد.

## محدودیت‌ها و موارد باز
- Pilot Pack و Skill Graph همچنان draft هستند و به تأیید آموزگار/متخصص ریاضی پایه اول نیاز دارند.
- چرخه منبعی `MA-G1-CNT-006 ↔ MA-G1-NUM-008` در گراف حفظ شده؛ مسیرهای وابسته مانند `PAT-004` تا تصمیم صاحب‌نظر آموزشی برای پیشنهاد پیش‌نیاز قابل استفاده نیستند.
- پاسخ نیمه‌کاره CountSequence پس از Force Stop ذخیره نمی‌شود؛ نشست از فعالیت جاری بازیابی می‌شود.
- تست TalkBack، اندازه قلم، لمس واقعی و آزمون کودک/آموزگار انجام نشده است.
- کد Compose در این محیط کامپایل Android نشده؛ تست‌های سبز این گزارش جایگزین Gradle Build نیستند.
