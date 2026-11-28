# گزارش وضعیت پیاده‌سازی — Math Adventure v0.20.0

## تمرکز نسخه
تکمیل پایداری تعامل کودک با تمرکز بر ذخیره ورودی نیمه‌کاره؛ بدون افزودن حساب، احراز هویت، Backend یا Sync.

## تغییرات اجراشده
1. Room از v3 به v4 ارتقا یافت و `ActivityDraftEntity` به مدل اضافه شد.
2. Migration 3→4 جدول `activity_drafts`، کلید مرکب `(sessionId, activityId)`، Foreign Key با `ON DELETE CASCADE` و ایندکس زمان را ایجاد می‌کند.
3. `PilotProgressRepository.saveCountSequenceDraft` هر لمس را با کنترل session فعال، activity جاری، عضویت شناسه‌ها و یکتایی ثبت می‌کند.
4. `observeCountSequenceDraft` و `getCountSequenceDraft` وضعیت draft را به ViewModel می‌دهند؛ در `startOrResume` ابتدا از Room خوانده می‌شود و سپس ورودی فعال می‌شود تا لمس سریع باعث overwrite داده قدیمی نشود.
5. پاسخ نادرست کامل‌شده، انتخاب‌های لمس‌شده و `INCORRECT` را نگه می‌دارد تا پس از Force Stop بازخورد بازسازی شود.
6. پاسخ صحیح، ثبت Attempt، ثبت Completion و حذف draft را در یک Room transaction انجام می‌دهد.
7. Reset، Advance، شروع نشست جدید و پاک‌سازی prefix تکمیل‌شده draftهای مرتبط را حذف می‌کنند.
8. draftها در Skill Evidence یا تعداد Attempt وارد نمی‌شوند.
9. اعتبارسنجی بازیابی، شناسه‌های قدیمی/ناشناخته یا state خراب را به‌عنوان ورودی معتبر قبول نمی‌کند.
10. Pilot Pack اجرایی Android با قرارداد canonical ریشه همگام شد؛ Runtime اکنون همان ۷ فعالیت در ۵ درس و ۶ Renderer قرارداد را دریافت می‌کند.
11. نوع `SessionObservation` به `CountSequenceDraftState` اصلاح شد؛ خطای type mismatch و overwrite شدن بازخورد/نتیجه در `startOrResume` رفع شد.

## آزمون‌های اجراشده در این محیط
- `python scripts/validate_contracts.py` — PASS.
- `bash android/scripts/test-domain.sh` — PASS: ۹ حالت evaluator، ۷ prompt معتبر و ۱۲ مورد محتوای نامعتبر.
- `python scripts/validate_android_foundation.py` — PASS: Room v4، DAO/Repository/ViewModel draft path، جداسازی Local-First.
- `python scripts/test_local_sqlite_migrations.py` — PASS: مسیر DDL v1→v2→v3→v4، ایجاد draft، کلید مرکب، حفظ Session/Attempt و cascade.
- Parse فایل‌های فعال JSON/TOML/YAML — PASS.

## تست‌های تعریف‌شده اما اجرا‌نشده
هفت تست Instrumentation مرتبط با draft اضافه شده‌اند: بازیابی draft ناقص بعد از reopen، حفظ پاسخ نادرست، بازیابی واقعی ViewModel و پیام بازخورد پس از reopen، پاک‌شدن draft پس از پاسخ صحیح، رد شناسه ناشناخته/فعالیت قدیمی، پاک‌سازی نشست قبلی و migration v3→v4. این تست‌ها روی Emulator اجرا نشده‌اند.

## موارد تأییدنشده و محدودیت‌ها
- Android Gradle Build، APK و Room Instrumentation در این محیط اجرا نشده‌اند؛ Android SDK/Emulator موجود نیست و دریافت Gradle به محدودیت DNS برخورد می‌کند.
- Snapshot واقعی Room schema باید پس از Gradle Sync/KSP در محیط Android SDK-enabled تولید و commit شود.
- ذخیره draft فعلاً برای CountSequence است؛ برای سایر Rendererها تنها در صورت داشتن تعامل چندمرحله‌ای، draft type جدا و آزمون متناظر اضافه شود.
- Build واقعی و اجرای `PilotContentRepository.loadPack()` روی دستگاه هنوز نیازمند Android SDK/CI است؛ قرارداد canonical و فایل runtime اکنون از نظر byte-level یکسان‌اند.
- Pilot Pack و Skill Graph همچنان draft هستند و نیاز به تأیید متخصص آموزش دارند.
