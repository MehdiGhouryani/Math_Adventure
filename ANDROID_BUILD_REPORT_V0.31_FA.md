# گزارش Android Build — v0.31.0

## Toolchain ثبت‌شده در پروژه

| جزء | مقدار |
|---|---|
| JDK محلی | OpenJDK 21.0.12.1 |
| Gradle Wrapper target | 9.8.2 |
| Android Gradle Plugin | 9.6.0 |
| Kotlin Gradle Plugin | 2.4.20 |
| compileSdk | 37 |
| targetSdk | 36 (بدون تغییر؛ سیاست انتشار باید جداگانه بررسی شود) |
| Build Tools | 37.0.0 مورد انتظار |
| Application ID | `com.mathadventure.app` |
| versionName / versionCode | `0.31.0` / `31` |

نسخه‌های ثبت‌شده تغییر نکردند. Wrapper properties همچنان توزیع Gradle 9.8.2 را با `distributionSha256Sum=21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607` Pin می‌کند. Wrapper JAR checksum مورد انتظار در bootstrap script: `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`.

## نتیجه محیط واقعی

`android/scripts/check-build-environment.sh`:

- PASS: JDK 21
- PASS: Gradle 9.8.2 URL + distribution SHA pin
- FAIL: `gradle-wrapper.jar` موجود نیست
- FAIL: `ANDROID_HOME/ANDROID_SDK_ROOT` unset؛ Platform 37 و Build Tools قابل بررسی/دسترسی نیستند
- Summary: **2 PASS / 2 FAIL — BUILD ENVIRONMENT: BLOCKED**.

اسکریپت رسمی پروژه `android/scripts/bootstrap-gradle-wrapper.sh` اجرا شد، ولی دریافت Wrapper از `https://services.gradle.org/distributions/gradle-9.8.2-wrapper.jar` با خطای واقعی `curl: (6) Could not resolve host: services.gradle.org` شکست خورد. `dl.google.com` نیز از این محیط resolve نشد. هیچ Wrapper JAR یا SDK ساختگی اضافه نشد.

## Build outputs

- Gradle dependency resolution: NOT RUN.
- Kotlin/Compose Android compilation: NOT RUN.
- Gradle unit tests: NOT RUN.
- Lint: NOT RUN.
- `assembleDebug`: NOT RUN.
- APK: تولید نشده.

## CI

`.github/workflows/android.yml` موجود است و مراحل Setup JDK، نصب SDK 37، دریافت/اعتبارسنجی Wrapper، اجرای Unit Tests، assembleDebug، upload APK و Room instrumentation با Emulator را تعریف می‌کند. GitHub repository متصل/قابل‌دسترسی برای این بسته پیدا نشد و Workflow اجرا یا Dispatch نشده است.

## نتیجه

**هیچ Build موفق Android ادعا نمی‌شود.** برای اجرای واقعی باید پروژه در محیطی با DNS/دسترسی به Gradle و Google SDK یا Repository مجاز CI قرار گیرد؛ سپس build instructions را اجرا کنید.
