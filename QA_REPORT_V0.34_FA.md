# گزارش QA — v0.34.0

## نتایج PASS اجراشده
- PASS — Pilot Pack و Activity Schema اعتبارسنجی شدند: ۴۱ Activity، ۷ درس، ۱۰ Renderer و ۱۸ Skill ID.
- PASS — ۴۹ Stage بررسی شدند؛ هر ۳۵ Stage فعالیت‌محور به Activity متصل است. تنها ۱۴ Milestone مربوط به Story Context و Learning Evidence بدون Activity باقی می‌مانند.
- PASS — `validate_grade1_curriculum_map.py`: پنج جهان، ۲۵ بخش، ۵۲ مهارت و ارجاع‌های Pilot با Activity/source trace سازگار.
- PASS — `validate_world1_stage_content.py`: ۷ درس، ۴۹ محتوای Draft و ۴۱ Activity؛ فیلدهای Kotlin/Repository/UI وجود دارند.
- PASS — `validate_android_foundation.py`: اتصال pack، ۴۱ Activity، skill graph و Room v5 از نظر static.
- PASS — `validate_lesson_stage_maps.py`: نقشه Counting هفت‌مرحله‌ای.
- PASS — `test_local_sqlite_migrations.py`: مسیر migrationهای v1 تا v5 و جداسازی داده‌ها.
- PASS — `test_visual_assets.py`: ۱۱ WebP بدون اتلاف و PNG لانچر.
- PASS — `test_android_doctor.py`: پنج تست از پنج تست.
- PASS — `06_Prototype/test_g1_counting_vertical_slice.py`: ناوبری هفت‌مرحله‌ای و layout در 320/360/390px؛ این تست Host/Prototype است، نه Android Runtime.
- PASS — `android/scripts/test-domain.sh`: Accessibility text، evaluator (17 cases)، prompt validator (14 valid + 14 invalid)، Learning Trail، Feedback، Adaptive Learning، interactive engines و state machine.
- PASS — JSON parse برای Pilot Pack canonical/runtime، Activity Schema و Counting Stage Map.

## تست‌های نوشته‌شده ولی اجرا‌نشده
- Compose: `patternLanguageStageShowsPersianChoiceLabelsAndReturnsStableAnswerId` و `relationSymbolStageShowsAccessibleEqualityAndInequalityChoices` در `DomainActivityBoardsTest.kt`.
- Room/Compose instrumentation موجود از نسخه‌های قبل نیز در سورس است؛ روی Emulator اجرا نشده است.

## Build و Runtime
- Build preflight واقعی: ۲ PASS / ۲ FAIL.
  - PASS: OpenJDK 21.0.12.1.
  - PASS: Gradle distribution 9.8.2 با SHA-256 pin.
  - FAIL: Gradle Wrapper JAR رسمی غایب.
  - FAIL: متغیر `ANDROID_HOME` و `ANDROID_SDK_ROOT` تنظیم نشده.
- بنابراین Gradle dependency resolution، Kotlin/Compose compilation، unit tests با Gradle، lint، `assembleDebug` و APK اجرا نشده‌اند.
- APK نصب نشده؛ Emulator/Device، process recreation، TalkBack، RTL focus و Font Scale بررسی نشده‌اند.

## نکات کیفیت آموزشی
- هیچ Skill ID تازه‌ای معرفی نشده است.
- پاسخ‌گزینی Pattern/StoryChoice از شناسه پایدار گزینه استفاده می‌کند و برچسب فارسی فقط presentation است.
- مرحلهٔ مقایسه با جفت‌سازی one-to-one و انتقال آن با گروه‌های شمار متفاوت ارائه می‌شود.
- ۴۹ محتوای مرحله همچنان `draft_requires_educator_review` هستند؛ QA فنی معادل تأیید آموزگار نیست.
- چرخه `CNT-006 → NUM-008 → CNT-006` از قبل در Skill Graph وجود دارد و برای بررسی تخصصی حفظ شده است.

## نتیجه
Static/Host/Domain QA: PASS. Android Build: BLOCKED. Android Runtime/Instrumented QA: NOT RUN. نسخه 0.34.0 Release Ready نیست.
