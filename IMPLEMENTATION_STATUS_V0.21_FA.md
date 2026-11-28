# گزارش وضعیت پیاده‌سازی — Math Adventure v0.21.0

## تمرکز نسخه
ساخت «نقشه مسیر یادگیری» کودک‌محور بر اساس تکمیل واقعی درس‌ها و شواهد محلی؛ بدون ورود به حساب والد، Backend، PostgreSQL، CMS یا همگام‌سازی.

## تغییرات اجراشده
1. `LearningTrailBuilder` به‌عنوان منطق خالص و مستقل از UI اضافه شد.
2. وضعیت هر درس از چهار حالت توصیفی تشکیل می‌شود: `UPCOMING`، `CURRENT`، `IN_PROGRESS` و `COMPLETED`.
3. هیچ وضعیت `LOCKED` وجود ندارد؛ همه درس‌ها از ابتدا در دسترس‌اند و نقشه فقط موقعیت فعلی مسیر را نشان می‌دهد.
4. `PilotSessionDao.observeCompletedActivityIds` و Repository متناظر اضافه شد؛ تکمیل‌ها از جدول `completed_activities` خوانده می‌شوند، نه از حدس بر پایه تعداد پاسخ‌ها.
5. ViewModel جریان فعالیت‌های تکمیل‌شده و شواهد مهارت را با `flatMapLatest` به نشست جاری محدود می‌کند.
6. `PilotAppUiState.learningTrail` خلاصه مسیر را از LessonContent، ترتیب Activityها، شناسه‌های واقعاً تکمیل‌شده و شواهد مهارت می‌سازد.
7. نقشه مسیر در صفحه خانه و خلاصه مسیر در صفحه پایان نمایش داده می‌شود.
8. برای هر درس تعداد فعالیت‌های تکمیل‌شده و تعداد مهارت‌هایی که برایشان پاسخ ثبت شده نمایش داده می‌شود؛ هیچ درصد، نمره تسلط یا برچسب قطعی یادگیری تولید نمی‌شود.
9. مهاجرت دیتابیس لازم نبود؛ Room در نسخه ۴ باقی می‌ماند.
10. پنج حالت اصلی مسیر در تست‌های مستقل Kotlin و سه سناریو در JUnit اضافه شد.

## آزمون‌های اجراشده در این محیط
- `bash android/scripts/test-domain.sh` — PASS: ۹ حالت evaluator، ۷ Renderer معتبر، ۱۲ مورد محتوای نامعتبر، Skill Graph/Evidence و ۵ حالت Learning Trail.
- `python scripts/validate_contracts.py` — PASS: ۷ فعالیت، ۵ درس، ۶ Renderer، ۵۲ مهارت، ۲۵ بخش و ۳۸ وظیفه با dependency حل‌شده.
- `python scripts/validate_android_foundation.py` — PASS: بررسی Local-First، Room v4، ViewModel، DAO، trail و آزمون‌ها.
- `python scripts/test_local_sqlite_migrations.py` — PASS: اجرای DDL v1→v4 و حفظ Session/Attempt/Draft.
- JSON/TOML/YAML و checksum/ZIP — کنترل می‌شوند؛ نتیجه نهایی در QA ثبت شده است.

## محدودیت‌ها و موارد تأییدنشده
- Android Gradle Build، APK، Compose Runtime و Room Instrumentation روی Emulator در این محیط اجرا نشده‌اند؛ Gradle bootstrap به‌علت عدم resolve شدن `services.gradle.org` متوقف شد.
- JUnitهای جدید به پروژه اضافه شده‌اند، اما اجرای آن‌ها از Gradle نیازمند محیط SDK/network-enabled است؛ تست معادل مستقل Kotlin اجرا شده است.
- نقشه مسیر از ساختار Pilot Pack فعلی تغذیه می‌شود؛ محتوا همچنان draft است و باید توسط متخصص ریاضی پایه اول بازبینی شود.
- چرخه منبعی Skill Graph (`CNT-006 ↔ NUM-008`) دست‌نخورده باقی مانده است.
- همه lessonها باز هستند؛ این نقشه فقط وضعیت را نشان می‌دهد و قفل‌گذاری یا هدایت اجباری انجام نمی‌دهد.

## مبنای ادامه
`v0.21.0` — تثبیت واقعی Build/Compose در Android Studio یا CI، سپس تست دستگاهی ۳۲۰ تا ۴۱۲dp و TalkBack؛ بعد توسعه Activity Draftهای چندمرحله‌ای فقط برای Rendererهای واقعاً تعاملی.
