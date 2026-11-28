# بررسی آمادگی محیط ساخت Android — v0.26

## نتیجهٔ تشخیص محلی

| جزء | وضعیت |
|---|---|
| OpenJDK | 21.0.12 — قابل قبول (حداقل پروژه 17 است) |
| `javac` | نصب و قابل اجرا |
| Android SDK | نصب نیست |
| SDK Platform 37 | موجود نیست |
| Build Tools 37.0.0 | موجود نیست |
| `adb` / Emulator | موجود نیست |
| Gradle 9.8.2 | دریافت نشد؛ DNS دامنهٔ `services.gradle.org` resolve نمی‌شود |
| Kotlin CLI | 1.9.0؛ فقط برای domain smoke test استفاده شد |
| Android Gradle Build / APK | اجرا نشده |

## تصمیم JDK
JDK 17 نسخهٔ pin شدهٔ CI و حداقل موردنیاز AGP 9.6.0 است. JDK 21 محیط نویسندگی با این شرط سازگار است. عدد Java 17 در `compileOptions` نسخهٔ بایت‌کد خروجی است و نباید با نسخهٔ JDK اجراکنندهٔ Gradle یکی گرفته شود.

## فرمان‌های پیش‌بررسی

```bash
cd android
bash scripts/doctor.sh --require-sdk
bash scripts/doctor.sh --require-emulator
```

در محیط بدون Android SDK فقط برای بررسی JDK:

```bash
bash scripts/doctor.sh --allow-missing-sdk
```

این حالت با برچسب `PARTIAL` تمام می‌شود و نباید به‌عنوان آماده‌بودن Build گزارش شود.

## مسیر CI
1. نصب JDK 17.
2. نصب SDK Platform 37، Build Tools 37.0.0 و platform-tools.
3. اجرای `doctor.sh --require-sdk`.
4. اجرای Unit Tests و `assembleDebug`.
5. در job مستقل، نصب Emulator/API 36 و اجرای `doctor.sh --require-emulator`.
6. اجرای `connectedDebugAndroidTest`.

## منابع رسمی برای نسخه‌های ثبت‌شده
- یادداشت رسمی AGP 9.6.0، شامل حداقل JDK 17، API 37 و Gradle 9.8.2: https://developer.android.com/build/releases/agp-9-6-0-release-notes
- یادداشت رسمی Gradle 9.8.2: https://docs.gradle.org/9.8.2/release-notes.html
