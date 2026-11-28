# وضعیت پیاده‌سازی Math Adventure — v0.34.0

## نسخه و دامنه
- Baseline: `MathAdventure_v0.33.0.zip`؛ SHA-256 و CRC قبل از تغییر تأیید شدند.
- Android `versionName=0.34.0`, `versionCode=34`؛ Content Release: `world-1-0.34.0-draft-001`.
- ۷ درس، ۴۱ Activity، ۱۸ Skill ID، ۱۰ خانواده Renderer، ۴۹ Stage؛ Room v5 و Migrationها بدون تغییر.

## تکمیل Stageها
- ۱۴ Activity جدید اضافه شدند؛ ۲۷ Activity قبلی حذف نشدند.
- تمام ۳۵ جایگاه `hands_on`, `visual_representation`, `language_symbol`, `guided_practice`, `learning_transfer` به Activity ID ثبت‌شده وصل‌اند.
- Story Context هفت درس و Learning Evidence هفت درس، بدون Activity و بدون امتیاز باقی می‌مانند و از مسیر Milestone ذخیره Session-scoped نسخهٔ قبل بهره می‌برند.
- نمونه‌های مهم: شمارش نماد پنج و انتقال شمارش به برگ‌ها؛ چهار Activity الگو از تکمیل دیداری تا توصیف کلامی و تمرین؛ برابری نمادی و مقایسه مجموعه‌ها؛ سه تمرین قبل/بعد عدد؛ انتقال ساخت پنج؛ تشخیص نماد + در داستان.
- ۱۴ Activity از Renderer و Skill IDهای موجود استفاده می‌کنند؛ Skill ID تازه‌ای ساخته نشد.

## تغییرات Kotlin/UI/Schema
- `ActivityPrompt.ContinuePattern` فیلدهای اختیاری `questionFa` و `answerLabels` را دریافت می‌کند؛ Repository JSON آن‌ها را parse می‌کند و Renderer برچسب فارسی را نمایش می‌دهد.
- `StoryChoiceBoard` نشانه‌های =، ≠، +، −، >، < را برای visualTypeهای ثبت‌شده نمایش می‌دهد.
- Activity Schema به نسخه 1.1 رسیده و اختیارات جدید ContinuePattern و StoryChoice را مشخص می‌کند.
- دو تست Compose برای انتخاب برچسب فارسی الگو و نمایش/انتخاب رابطه برابر/نابرابر نوشته شد؛ اجرا نشده‌اند.

## ردیابی و قرارداد
- سه Pilot Pack و دو کپی Activity Schema همگام‌اند.
- Curriculum Map به ۴۱ Activity و ردیابی ۱۸ مهارت همگام شد؛ پنج Section دارای ارجاع فعالیت در جهان اول.
- `SEVEN_STAGE_COMPLETION_MATRIX.csv`, `WORLD_1_STAGE_CONTENT_QA_V0.2.csv` و `WORLD_1_TRACEABILITY_MATRIX.csv` از Pilot Pack همگام شدند.
- نگاشت فعالیت برابری به Section 2 و صفحات 8–14 هم‌تراز شد.

## آزمون‌ها
- PASS: `validate_contracts.py` (۴۱ Activity، ۴۹ Stage، تمام ۳۵ پیوند لازم)، `validate_grade1_curriculum_map.py`, `validate_lesson_stage_maps.py`, `validate_world1_stage_content.py`, `validate_android_foundation.py`.
- PASS: `test_local_sqlite_migrations.py`, `test_visual_assets.py`, `test_android_doctor.py` (۵/۵), `06_Prototype/test_g1_counting_vertical_slice.py` (320/360/390px), `android/scripts/test-domain.sh`.
- PASS: JSON parse برای Pilot Packها، Activity Schema و Counting Stage Map.
- هشدار آموزشی: چرخه `MA-G1-CNT-006 ↔ MA-G1-NUM-008` عمداً دست‌نخورده و برای متخصص علامت‌گذاری شد.

## مرزهای تأیید
- تمام ۴۹ متن Stage و Activityها هنوز Draft و نیازمند تأیید آموزگار هستند.
- Build preflight: ۲ PASS (JDK 21، checksum pin Gradle 9.8.2) و ۲ FAIL (Gradle Wrapper JAR رسمی غایب، ANDROID_HOME/ANDROID_SDK_ROOT unset).
- Android compile، APK، Compose/Room instrumentation، Emulator، TalkBack، RTL focus و Font Scale اجرا/تأیید نشده‌اند. Build BLOCKED، Runtime NOT RUN.
