# گزارش Android Build — v0.37.0

## پیش‌پرواز واقعی محیط

دستور اجراشده: `bash android/scripts/check-build-environment.sh`

| بررسی | نتیجه | جزئیات |
|---|---|---|
| JDK | PASS | OpenJDK 21.0.12.1 |
| Gradle distribution | PASS | نسخه 9.8.2 و SHA-256 pin مورد انتظار |
| Official Gradle Wrapper JAR | FAIL | فایل رسمی Wrapper JAR در پروژه موجود نیست |
| Android SDK environment | FAIL | `ANDROID_HOME` و `ANDROID_SDK_ROOT` هر دو unset هستند |

نتیجه: **۲ PASS / ۲ FAIL — BUILD ENVIRONMENT: BLOCKED**

## تست‌های قابل اجرا در این محیط

- `bash android/scripts/test-domain.sh`: PASS؛ شامل evaluator، feedback، interaction، content validator، learning trail و تست جدید `LessonActivityOrdering`.
- `scripts/validate_android_foundation.py`: PASS؛ بررسی ایستای معماری و پیکربندی.
- `scripts/test_stage_activity_order.py`: PASS؛ ۷ درس / ۴۱ فعالیت و پیوند یکتای StageMap.
- Contract، Stage Content، Curriculum، Student Text Density، SQLite و Visual Assets: PASS.
- Prototypeهای Browser برای v0.36، v0.35 و Counting Vertical Slice: PASS.

## موارد اجرا نشده

- Gradle dependency resolution و Kotlin/Compose Android compilation
- `:app:testDebugUnitTest` و `:app:lintDebug`
- `:app:assembleDebug` و تولید APK
- Compose UI و Android Instrumentation روی Emulator/دستگاه
- Room instrumentation و بررسی Native Runtime

هیچ APK برای v0.37.0 تولید نشده و Build موفق ادعا نمی‌شود. تست domain با `kotlinc` جایگزین کامپایل کامل Android نیست.
