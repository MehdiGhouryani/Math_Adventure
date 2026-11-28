# وضعیت پیاده‌سازی — Math Adventure v0.26.0

## تمرکز نسخه
قابل‌اعتماد کردن پیش‌بررسی Android Build و اصلاح برداشت اشتباه از الزام JDK.

## تغییرات
1. `android/scripts/doctor.sh` اکنون JDK 17 یا بالاتر را قبول می‌کند؛ JDK 21 دیگر به‌اشتباه ناسازگار گزارش نمی‌شود.
2. وجود `javac`، Android SDK Platform 37 و Build Tools 37.0.0 بررسی می‌شود.
3. حالت `--require-emulator` برای `adb`، باینری Emulator و تصویر API 36 Google APIs x86_64 اضافه شد.
4. حالت `--allow-missing-sdk` برای تشخیص ناقص محیط، بدون ادعای آمادگی Build اضافه شد.
5. پنج تست خودکار Python برای سناریوهای مجاز/نامجاز doctor اضافه شد.
6. Workflow قراردادها تست‌های doctor را اجرا می‌کند؛ Workflow Android قبل از Gradle Build و Emulator تست، پیش‌بررسی سخت‌گیرانه اجرا می‌کند.
7. مستندات Toolchain و QA تصحیح شدند؛ JDK هدف CI برابر 17 است اما اجرای محلی با 17+ مجاز است.
8. نسخه به `0.26.0` و `versionCode` به 26 ارتقا یافت؛ Room v5 و محتوای Pilot تغییر نکردند.

## آزمون‌های اجراشده — PASS
- `python scripts/test_android_doctor.py` — پنج تست PASS.
- `bash android/scripts/doctor.sh --allow-missing-sdk` — وضعیت PARTIAL قابل انتظار؛ JDK 21 و javac تأیید شدند، Android SDK وجود ندارد.
- `bash android/scripts/test-domain.sh` — PASS.
- `python scripts/validate_contracts.py` — PASS؛ چرخهٔ Skill Graph صرفاً هشدار و حفظ شده است.
- `python scripts/validate_android_foundation.py` — PASS.
- `python scripts/test_local_sqlite_migrations.py` — PASS.
- `bash -n android/scripts/doctor.sh` — PASS.

## موارد تأییدنشده
- Android Gradle Build و تولید APK.
- Gradle JUnit، Compose Runtime و Room instrumentation روی Emulator.
- TalkBack و تست دستگاه واقعی.

جزئیات در `QA_REPORT_V0.26_FA.md` و `BUILD_ENVIRONMENT_READINESS_V0.26_FA.md` است.
