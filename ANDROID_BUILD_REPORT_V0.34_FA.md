# گزارش Android Build — v0.34.0

## Preflight واقعی
خروجی `android/scripts/check-build-environment.sh` در همین نسخه:

- PASS — OpenJDK 21.0.12.1 شناسایی شد.
- PASS — Gradle Distribution روی 9.8.2 pin شده و SHA-256 مورد انتظار تأیید شد.
- FAIL — Gradle Wrapper JAR رسمی 9.8.2 موجود نیست.
- FAIL — `ANDROID_HOME` و `ANDROID_SDK_ROOT` unset هستند.

**نتیجه: BUILD ENVIRONMENT BLOCKED (۲ PASS / ۲ FAIL).**

## کارهای Build
- `:app:testDebugUnitTest`: NOT RUN.
- `:app:lintDebug`: NOT RUN.
- `:app:assembleDebug`: NOT RUN.
- APK: تولید نشده.
- Android/Kotlin/Compose compilation: تأیید نشده.

دلیل توقف: Wrapper JAR رسمی و Android SDK پیکربندی‌شده در محیط حاضر نیستند. از Wrapper JAR ساختگی/غیرقابل‌تأیید یا APK قدیمی استفاده نشده است. `local.properties` و SDK محلی وارد ZIP نمی‌شوند.

این گزارش صرفاً readiness محیط را مشخص می‌کند؛ static validator و host/domain tests معادل Build واقعی نیستند.
