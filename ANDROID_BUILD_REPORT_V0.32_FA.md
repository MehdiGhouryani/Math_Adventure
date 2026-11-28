# گزارش Android Build — v0.32.0

## Toolchain ثبت‌شده

| جزء | مقدار |
|---|---|
| JDK محلی | OpenJDK 21.0.12.1 |
| Gradle Wrapper target | 9.8.2 |
| Android Gradle Plugin | 9.6.0 |
| Kotlin Gradle Plugin | 2.4.20 |
| compileSdk | 37 |
| targetSdk | 36 (بدون تغییر) |
| Build Tools مورد انتظار | 37.0.0 |
| Application ID | `com.mathadventure.app` |
| versionName / versionCode | `0.32.0` / `32` |

## نتیجه محیط واقعی

فرمان `android/scripts/check-build-environment.sh` اجرا شد:

- PASS: JDK 21 detected.
- PASS: Gradle distribution pinned to 9.8.2 with expected SHA-256.
- FAIL: official Gradle Wrapper JAR is missing.
- FAIL: `ANDROID_HOME/ANDROID_SDK_ROOT` unset؛ SDK Platform 37 در دسترس نیست.
- Summary: **2 PASS / 2 FAIL — BUILD ENVIRONMENT: BLOCKED**.

در تلاش‌های قبلی، DNS برای `services.gradle.org` و `dl.google.com` قابل Resolve نبود؛ Wrapper JAR یا SDK جعلی/دستی ساخته نشده است.

## Build outputs

- Gradle dependency resolution: NOT RUN.
- Kotlin/Compose Android compilation: NOT RUN.
- Gradle unit tests: NOT RUN.
- Lint: NOT RUN.
- `assembleDebug`: NOT RUN.
- APK: تولید نشده.

## نتیجه

این تحویل فقط سورس و تست‌های قابل اجرای محلی را ارائه می‌کند. Build موفق Android ادعا نمی‌شود.
