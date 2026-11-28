# وضعیت پیاده‌سازی Math Adventure — v0.35.0

## نسخه و دامنه
- Baseline: `MathAdventure_v0.34.0.zip`؛ SHA-256 و ZIP CRC پیش از توسعه PASS شدند.
- Android `versionName=0.35.0`, `versionCode=35`; Content Release `world-1-0.35.0-draft-001`.
- ۷ درس، ۴۱ Activity، ۱۸ Skill ID، ۱۰ Renderer، ۴۹ Stage؛ Room v5 و Migrationها بدون تغییر.

## تغییرات UX/UI
- Journey strip فشردهٔ واحد جای دو نوار progress پیشین را در صفحه Activity گرفت.
- وضعیت‌های Story Context، Evidence Summary و fallback مرحلهٔ بدون Activity واضح و مجزا باقی ماند.
- StageStoryCard در صفحه Activity collapse-by-default شد؛ Hook/Prompt کوتاه دیده می‌شود و روایت/Hint با درخواست باز می‌شود.
- فهرست هفت مرحله در Lesson Intro کوتاه شد تا روایت/Prompt همه مراحل تکرار نشوند.
- MascotGuide کوتاه شد؛ کنترل TTS compact اضافه شد و قابلیت mute، lifecycle shutdown، stop on pause و پیام fallback فارسی حفظ شد.
- شمارش: هر شیء پس از انتخاب شمارهٔ ترتیب لمس می‌گیرد؛ semantics نیز ordinal را گزارش می‌کند؛ order-independent selection حفظ شده است.
- Pattern: کارت‌های دیداری با glyphهای معتبر برای tokenهای ساده، شماره گزینه برای ID مرکب و برچسب فارسی؛ Answer ID/evaluator دست‌نخورده.
- Number choice تا ۳ گزینه در عرض مساوی و ارتفاع ۶۰dp چیده می‌شود؛ Prompt vertical gap/padding کاهش یافت.
- Bottom CTA ثابت قبلی حفظ شد.

## پیش‌نمایش
- `06_Prototype/stage_ux_refresh_v0.35.html` افزوده شد.
- `test_stage_ux_refresh_v035.py` مسیر شمارش نامرتب، undo، پاسخ، بازخورد، Pattern choices، داستان بازشونده و ۵ عرض موبایل را تأیید می‌کند.
- ۴ screenshot از preview ایجاد شده‌اند؛ فقط browser UI evidence هستند.

## آزمون‌های انجام‌شده
- PASS: `validate_contracts.py`، `validate_grade1_curriculum_map.py`، `validate_lesson_stage_maps.py`، `validate_world1_stage_content.py`، `validate_android_foundation.py`.
- PASS: SQLite migration checks، visual assets checks، Android Doctor (5/5)، `android/scripts/test-domain.sh`.
- PASS: counting vertical slice prototype test و stage UX refresh Playwright test.
- PASS: JSON parse سه Pilot Pack.
- Kotlin parser probe: هیچ پیام syntax/parser مثل `expecting` مشاهده نشد؛ این probe compile Android نیست و ۳۳۷۱ unresolved-reference ناشی از نبود classpath/Android dependencies گزارش کرد.

## محدودیت‌ها
- Build preflight: JDK 21 و Gradle checksum pin تأیید؛ Wrapper JAR رسمی و Android SDK vars/Platform 37 ناموجود.
- Android compile، assembleDebug، APK، Compose instrumentation، Room instrumentation، Emulator/device، TalkBack، RTL focus، Font Scale و Reduce Motion NOT RUN.
- همهٔ محتوای مرحله Draft؛ usability test کودک/آموزگار انجام نشده.
- v0.35.0 توسعه/preview است؛ Release Ready نیست.
