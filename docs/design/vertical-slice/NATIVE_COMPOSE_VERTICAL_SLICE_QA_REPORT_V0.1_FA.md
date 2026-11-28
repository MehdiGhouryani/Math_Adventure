# گزارش QA — پیش‌نمایش بومی Compose درس شمارش

**وضعیت:** `PARTIAL — static/domain checks pass; Android build blocked`

## موارد PASS

- مسیر مستقل پیش‌نمایش در NavHost و دکمه ورود از Home تعریف شده است.
- هفت عنوان مرحله با `STAGE_MAP_V0.1.json` تطبیق داده می‌شوند.
- شمارش چهار مهره، تمرین سه مهره و انتقال پنج برگ از Domain evaluator استفاده می‌کنند.
- ترتیب لمس آزاد است؛ لمس مجدد توکن پس از ثبت غیرفعال می‌شود.
- تمرین هدایت‌شده و انتقال تا تکمیل لمس همه اشیا، گزینه تعداد را نمایش نمی‌دهند.
- انتخاب اشتباه، پیام غیرسرزنشگر دارد و امکان انتخاب مجدد باقی می‌ماند.
- پس از انتخاب درست، گزینه‌ها قفل می‌شوند.
- دو سطح Hint تدریجی‌اند.
- شواهد CNT-001 و CNT-002 جدا نمایش داده می‌شوند؛ شمار Hint و انتخاب‌های نادرست نیز در همین اجرای نمایشی محاسبه می‌شوند.
- هیچ امتیاز، زمان‌سنج، جان یا آستانه Mastery اضافه نشده است.
- پیش‌نمایش به Room/Progress متصل نیست و با Pilot جاری تداخل ندارد.

## آزمون‌های اجراشده

| آزمون | نتیجه |
|---|---|
| `scripts/validate_native_counting_preview.py` | PASS (Static source/route/Stage Map/ID/layout-contract check) |
| `android/scripts/test-domain.sh` | PASS (شامل ۷ assertion جدید مربوط به Vertical Slice) |
| `scripts/validate_contracts.py` | PASS |
| `scripts/validate_grade1_curriculum_map.py` | PASS |
| `scripts/validate_lesson_stage_maps.py` | PASS |
| `scripts/validate_android_foundation.py` | PASS |
| `scripts/test_local_sqlite_migrations.py` | PASS |
| `scripts/test_visual_assets.py` | PASS |
| `scripts/test_android_doctor.py` | PASS (۵ تست محیط و سناریوهای SDK/Emulator/JDK) |
| `python -m compileall -q scripts 06_Prototype` | PASS (Python syntax) |
| `bash -n android/scripts/doctor.sh` | PASS (Shell syntax) |
| `06_Prototype/test_g1_counting_vertical_slice.py` | PASS (HTML prototype only) |

## مانع تأیید کامل

`android/scripts/doctor.sh --require-sdk` نتیجه FAIL داد:

- JDK 21: PASS
- javac: PASS
- Kotlin CLI: PASS
- Android SDK: FAIL — یافت نشد
- Gradle Wrapper JAR: MISSING

اجرای مستقل محیط واقعی `doctor.sh --require-sdk` همچنان FAIL است، چون SDK روی میزبان وجود ندارد؛ این با PASS شدن پنج تست شبیه‌سازی‌شدهٔ Doctor تناقضی ندارد. فایل `gradle-wrapper.jar` نیز داخل بسته موجود نیست.

در نتیجه این موارد هنوز آزموده نشده‌اند:

- کامپایل Kotlin/Compose
- اجرای اپ و ناوبری واقعی در Android
- TalkBack و فوکوس واقعی
- Room instrumentation
- اندازه‌گیری چیدمان روی دستگاه و screenshot واقعی Android

## موارد باز محتوایی/UX

- صوت فارسی تولید نشده؛ کنترل صوت در این Draft وجود ندارد.
- واژگان، متن داستان، راهنما و بازخورد نیازمند تأیید آموزگار است.
- FingerModel فعلی شکل برداری ساده‌ای از انگشت‌هاست و باید با آزمون کودک بررسی بصری شود.
- داده‌های مرحله ۷ فقط داخل حافظه همین صفحه هستند و بعد از خروج ذخیره نمی‌شوند.
- این QA تأیید آموزشی، تأیید دسترس‌پذیری نهایی یا Release محسوب نمی‌شود.

## افزوده QA محیط Build — ۲۷ نوامبر ۲۰۲۶

- تست مستقل Android Doctor: پنج تست از پنج تست PASS شدند.
- اسکریپت `android/scripts/check-build-environment.sh` اجرا شد: JDK 21 و pin توزیع Gradle 9.8.2 PASS؛ Wrapper JAR موجود نیست و `ANDROID_HOME`/`ANDROID_SDK_ROOT` تنظیم نشده‌اند؛ خروجی مورد انتظار در این محیط `BLOCKED` است.
- `bash -n android/scripts/check-build-environment.sh` PASS.
- نصب Android SDK یا پذیرش License صورت نگرفت؛ دریافت Wrapper رسمی نیز به‌دلیل عدم دسترسی DNS به مخزن Gradle ممکن نشد.
- نتیجه: کد Compose هنوز Gradle-compiled یا روی دستگاه اجرا نشده است؛ تست‌های Static/Domain را نباید Build/Runtime QA تلقی کرد.
- راهنمای محیط: `BUILD_ENVIRONMENT_SETUP_V0.1_FA.md`.
