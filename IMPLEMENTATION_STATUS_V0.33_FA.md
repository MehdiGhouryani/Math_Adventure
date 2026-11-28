# وضعیت پیاده‌سازی Math Adventure — v0.33.0

## محدوده و نسخه
- ادامه مستقیم v0.32.0؛ Android `versionName=0.33.0`, `versionCode=33`.
- Content Release: `world-1-0.33.0-draft-001` در سه کپی Pilot Pack همگام است.
- ۷ درس، ۲۷ Activity ID، ۱۸ Skill ID و ۱۰ خانواده Renderer حفظ شده‌اند.
- Room v5 و تمام Schema/Migrationهای موجود بدون تغییر مانده‌اند.

## تغییرات قابل مشاهده
1. کارت Story Context در صفحه معرفی درس با Hook، روایت، متن صوتی اختیاری، Prompt کودک و Hint درخواستی نمایش داده می‌شود.
2. دکمه «من آماده‌ام؛ شروع کنیم» شروع Session را به یک کنش روشن کودک تبدیل می‌کند.
3. پس از ساخت Session، Milestone مرحله `story_context=acknowledged` ثبت می‌شود.
4. در پایان هر درس، Learning Evidence شامل روایت، Prompt تأمل و شواهد Attemptهای واقعی نمایش داده می‌شود.
5. دکمه «شواهد را دیدم؛ ادامهٔ ماجراجویی» Milestone مرحله `learning_evidence=reviewed` را ثبت می‌کند.
6. Milestoneها در جدول موجود `activity_drafts` با کلید مصنوعی namespace‌شده و نوع `lesson_stage_milestone` نگهداری می‌شوند؛ با Activity Draftهای واقعی تداخل ندارند و در شروع Session جدید پاک‌سازی می‌شوند.
7. Milestoneها Attempt، پاسخ درست، امتیاز یا Mastery تولید نمی‌کنند.

## مرزهای تکمیل
- این نسخه فقط دو نوع Stage بدون Activity را به Milestoneهای قابل تعامل/ذخیره مجهز می‌کند؛ ۱۴ جایگاه فاقد Activity مستقل به‌طور کامل حل نشده‌اند.
- ۴۹ محتوای مرحله همچنان `draft_requires_educator_review` هستند.
- تست Instrumentation ماندگاری Milestone اضافه شده ولی در محیط فعلی اجرا نشده است.
- Android Build، APK، Emulator، Compose/Room instrumentation و Accessibility runtime تأیید نشده‌اند.

## آزمون‌های اجراشده
- PASS: `validate_world1_stage_content.py`, `validate_contracts.py`, `validate_grade1_curriculum_map.py`, `validate_lesson_stage_maps.py`, `test_local_sqlite_migrations.py`, `test_visual_assets.py`, `scripts/test_android_doctor.py` (5/5), `06_Prototype/test_g1_counting_vertical_slice.py` (320/360/390px), `android/scripts/test-domain.sh`, JSON parse.
- ZIP comparison against v0.32.0: 379 unchanged, 15 modified, 6 added, 0 removed (400 files in delivered project).
- Android foundation static validator ابتدا به‌دلیل عدم همگامی `VERSION.txt` FAIL شد؛ پس از همگام‌سازی نسخه دوباره اجرا می‌شود.
- Build/Runtime: BLOCKED / NOT RUN؛ هیچ APK ادعا یا بسته‌بندی نشده است.
