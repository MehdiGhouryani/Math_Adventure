# Build Environment Report — v0.30.0

## پیکربندی مورد انتظار
- Gradle Wrapper: 9.8.2
- Gradle binary distribution SHA-256: `21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607`
- Gradle Wrapper JAR SHA-256 رسمی: `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`
- منبع checksum رسمی: `https://gradle.org/release-checksums/`؛ راهنمای Gradle نیز توصیه می‌کند Wrapper JAR با SHA-256 منتشرشده جداگانه تطبیق داده شود.
- Android Gradle Plugin: 9.6.0 (نسخه‌سازگاری رسمی آن Gradle 9.8.2، Build Tools 37.0.0 و JDK 17 را ثبت می‌کند).
- Kotlin Gradle Plugin: 2.4.20
- JDK requirement: 17+
- Compile SDK: Android 37
- Build Tools: 37.0.0

## نتیجه محیط فعلی
خروجی واقعی `bash android/scripts/check-build-environment.sh`:

```text
PASS  JDK 21 detected
PASS  Gradle distribution is pinned to 9.8.2 with the expected SHA-256
FAIL  Missing Gradle Wrapper JAR; expected official Gradle 9.8.2 JAR
FAIL  ANDROID_HOME/ANDROID_SDK_ROOT is unset
Summary: 2 PASS, 2 FAIL, 0 WARN
BUILD ENVIRONMENT: BLOCKED
```

- `gradle` executable محلی نصب نیست.
- `android/gradle/wrapper/gradle-wrapper.jar` در این محیط/ZIP نصب نشده است.
- Android SDK Platform 37 و Build Tools 37.0.0 در دسترس نیستند.
- DNS محیط به `services.gradle.org` و `dl.google.com` دسترسی نداشت؛ Wrapper JAR/SDK از اینترنت دانلود نشدند.
- `local.properties` به بسته اضافه نشده است.
- هیچ Wrapper جعلی یا JAR بدون checksum وارد پروژه نشده است.
- APK تولید نشده است.

## Bootstrap رسمی و CI
اسکریپت `android/scripts/bootstrap-gradle-wrapper.sh` JAR را از `https://services.gradle.org/distributions/gradle-9.8.2-wrapper.jar` می‌گیرد و فقط در صورت تطابق با checksum رسمی Gradle نصب می‌کند. Workflow `.github/workflows/android.yml` در Runner دارای شبکه، SDK 37 و Build Tools 37.0.0 را نصب کرده و سپس unit tests و `assembleDebug` را اجرا می‌کند؛ job دوم Emulator API 36 را برای تست‌های connected نصب می‌کند.

Workflow فقط به فایل پروژه افزوده شده است. ZIP ورودی `.git` و `remote` نداشت؛ جست‌وجوی مخزن‌های GitHub متصل برای `Math Adventure` و `MathAdventure` هم نتیجه‌ای نداد؛ بنابراین dispatch و آپلود Artifact از اینجا انجام نشده است. هیچ CI status یا APK تأییدشده‌ای گزارش نمی‌شود.

## مراجع رسمی تطبیق نسخه
- Gradle release checksums: `https://gradle.org/release-checksums/`
- Gradle build security / Wrapper checksum: `https://docs.gradle.org/current/userguide/securing_build_tool.html`
- Android Gradle Plugin 9.6.0 compatibility: `https://developer.android.com/build/releases/agp-9-6-0-release-notes`

## نتیجه
**BUILD BLOCKED / APK NOT GENERATED.** برای Build تکرارپذیر، ZIP را در Runner شبکه‌دار با Java 17+ قرار دهید و Workflow `Android pilot build` را اجرا کنید؛ سپس خروجی Artifact و build logs را به نسخه الصاق نمایید.
