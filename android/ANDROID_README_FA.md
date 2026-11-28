# Android Source v0.26.0

این بسته سورس مستقل Android و اسکریپت‌های اعتبارسنجی را شامل می‌شود. از ریشهٔ بسته:

```bash
python scripts/validate_contracts.py
python scripts/test_android_doctor.py
bash android/scripts/test-domain.sh
python scripts/validate_android_foundation.py
python scripts/test_local_sqlite_migrations.py
```

پیش‌بررسی محیط واقعی Build:

```bash
cd android
bash scripts/doctor.sh --require-sdk
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

برای Room instrumentation روی Emulator:

```bash
bash scripts/doctor.sh --require-emulator
./gradlew :app:connectedDebugAndroidTest
```

JDK17 حداقل لازم است؛ JDK21 نیز مجاز است. هدف بایت‌کد Java همچنان 17 است. Room v5 و حالت تمرین دوباره مستقل باقی مانده‌اند. پنج سناریوی doctor به‌صورت محلی PASS شده‌اند، اما Android Gradle Build/APK، Compose runtime، Emulator instrumentation و TalkBack هنوز در این محیط اجرا نشده‌اند. جزئیات در `QA_REPORT_V0.26_FA.md` و `BUILD_ENVIRONMENT_READINESS_V0.26_FA.md` است.
