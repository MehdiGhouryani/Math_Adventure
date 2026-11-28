# برنامه ادامه توسعه — وضعیت v0.17

## PR بعدی — Android Build & Runtime Stabilization

**هدف:** اثبات اینکه سورس فعلی واقعاً Build می‌شود و روی Android اجرا می‌گردد.

کارها:
1. نصب JDK 17، Android SDK Platform 37 و Build Tools 37.0.0.
2. اجرای Gradle Sync و `:app:assembleDebug`.
3. اجرای `:app:testDebugUnitTest` و `:app:connectedDebugAndroidTest`.
4. بررسی crash، RTL، Back navigation، چرخش، اندازه‌های مختلف، force-stop و reopen.
5. ذخیره Room schema JSON تولیدشده توسط KSP و commit کردن آن.
6. ثبت خروجی CI، APK debug و گزارش runtime در PR.

معیار پذیرش: Build و چهار سناریوی Room instrumentation در CI/Emulator سبز باشند؛ مسیر سه فعالیت Pilot از شروع تا نتیجه قابل استفاده باشد.

## تکمیل‌شده در v0.17 — Outbox محلی
- جدول Outbox و ثبت پاسخ + event در یک Room transaction.
- WorkManager worker، backoff، retry، lease، idempotency key و dead-letter.
- Gateway شبکه عمداً غیرفعال تا زمان آماده‌شدن Backend.

## ادامه لازم پیش از فعال‌سازی Sync
- Build اندروید، Room migration و Instrumentation باید در CI/Android Studio سبز شوند.
- سپس NestJS endpoint دسته‌ای با idempotency اتمیک و احراز هویت ساخته شود.
- DataStore فقط برای تنظیمات غیرحساس اپ (مثل صدا/دسترسی‌پذیری)؛ نه برای وضعیت پیشرفت.
- تست قطع شبکه، process death، retry و عدم دوباره‌شماری روی Emulator اجرا شود.

## سپس Backend Foundation

- NestJS modular monolith، config validation و health check.
- PostgreSQL migrations و اتصال به OpenAPI `/v1`.
- Endpoint همگام‌سازی idempotent برای attempt events.
- در مرحله بعد fake OTP در محیط dev/test؛ provider واقعی فقط پس از تصمیم بازار/میزبانی.

## خارج از محدوده فعلی

CMS کامل، Parent Dashboard، mastery scoring، پایه‌های دوم تا ششم، real OTP، انتشار عمومی و امکانات هوش مصنوعی آزاد تا زمان عبور از دروازه‌های آموزشی/حقوقی/امنیتی.
