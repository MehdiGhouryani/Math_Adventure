# گزارش QA — Math Adventure v0.32.0

## نتیجه کلی

- ممیزی Baseline: ZIP v0.31.0 و SHA مبنا تأیید شد.
- ۷ درس، ۲۷ Activity ID، ۱۸ Skill ID و ۴۹ Stage Slot حفظ شدند.
- ۴۹ Stage Slot دارای محتوای نویسندگی کامل (Hook، روایت، Prompt، Hint، بازخورد دوطرفه، Misconception، Pedagogy، Interaction، Evidence و Accessibility) هستند.
- تمام محتواها Draft و نیازمند بازبینی آموزگار باقی مانده‌اند.

## آزمون‌های اجراشده

| آزمون | نتیجه |
|---|---|
| `scripts/validate_world1_stage_content.py` | PASS — ۷ درس، ۴۹ رکورد، ۲۷ فعالیت یکتا، Skill ID معتبر، Promptهای مرحله‌ویژه، Draft حفظ شد |
| `scripts/validate_contracts.py` | PASS — ۲۷ فعالیت، ۴۹ Stage، ۱۰ Renderer و ۱۸ مهارت |
| `scripts/validate_grade1_curriculum_map.py` | PASS — ۵ جهان، ۲۵ بخش، ۵۲ مهارت |
| `scripts/validate_android_foundation.py` | PASS — اعتبارسنجی ایستا؛ Compile نیست |
| `android/scripts/test-domain.sh` | PASS — Accessibility text، evaluator، content validator، trail، feedback، adaptive، engines و state machine |
| `scripts/test_android_doctor.py` | PASS — پنج تست اسکریپت |
| `scripts/test_local_sqlite_migrations.py` | PASS — Migration v1→v5 و جداسازی Review |
| `scripts/test_visual_assets.py` | PASS — ۱۱ تصویر WebP و launcher icon |
| `06_Prototype/test_g1_counting_vertical_slice.py` | PASS — تست Host/Prototype هفت مرحله و اندازه‌های 320/360/390px؛ Android Runtime نیست |
| `scripts/validate_native_counting_preview.py` | PASS — Static validation فقط |
| `scripts/validate_lesson_stage_maps.py` | PASS — JSON Schema نقشه موجود |
| `python -m json.tool pilot_pack_01.sample.json` | PASS — JSON معتبر |

## Build/Runtime

`android/scripts/check-build-environment.sh`: **۲ PASS / ۲ FAIL — BLOCKED**.

- JDK 21: PASS.
- Gradle 9.8.2 distribution pin: PASS.
- Gradle Wrapper JAR رسمی: FAIL، موجود نیست و DNS دریافت را ممکن نکرد.
- Android SDK/Platform 37: FAIL، `ANDROID_HOME/ANDROID_SDK_ROOT` تنظیم نیست.

`assembleDebug`، APK، Android compile، Compose UI tests، Room instrumentation، Emulator، TalkBack، Font Scale و Screenshots واقعی: **NOT RUN**.

## یافته‌های باز

1. ۱۴ Stage هنوز Activity مستقل ندارند؛ محتوای آن‌ها نوشته شده اما اجرا نشده.
2. محتواها باید توسط آموزگار پایه اول بازبینی شوند.
3. Host/Prototype test و Static validation جایگزین تست Compose/Android نیستند.
4. چرخه `CNT-006 ↔ NUM-008` حفظ و برای تصمیم متخصص باز گذاشته شد.
