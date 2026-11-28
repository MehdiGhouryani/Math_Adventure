# گام‌های بعدی — Math Adventure v0.17

## Gate A — Build و دیتابیس Android (اولویت فوری)
1. در Android Studio، JDK 17، Android SDK Platform 37 و Build Tools 37.0.0 نصب شوند.
2. نسخه مرجع v0.16 در یک checkout جدا Build شود تا Room schema snapshot نسخه ۱ از مسیر KSP تولید و ذخیره گردد.
3. v0.17 با `:app:assembleDebug` و `:app:testDebugUnitTest` Build شود.
4. `:app:connectedDebugAndroidTest` روی Emulator API 36 اجرا شود؛ به‌ویژه migration v1→v2 و پنج تست جدید Outbox.
5. Room schema v1/v2 را در `android/app/schemas/` commit و تمام migrationها را با `MigrationTestHelper` یا تست معادل معتبر تأیید کن.
6. RTL، Back, rotate, force-stop/reopen و لمس‌های کودک را روی دستگاه/Emulator بازبینی کن.

## Gate B — Backend Sync
1. NestJS modular monolith و PostgreSQL migration.
2. endpoint batch برای event type `learning.attempt_recorded.v1`.
3. ثبت idempotency key به‌صورت اتمیک با unique constraint؛ درخواست تکراری نباید attempt دوم بسازد.
4. نتیجه per-event: delivered / retryable / permanent، با status code و code machine-readable.
5. auth والد و ownership را پیش از sync دادهٔ پروفایل فعال کن.
6. HTTP gateway را جایگزین `DisabledOutboxDeliveryGateway` کن و فقط پس از تست end-to-end آن را فعال کن.

## Gate C — آزمون‌های Offline/Sync
- قطع شبکه پیش از ارسال و هنگام ارسال.
- process death پس از ارسال و قبل از ACK.
- lease expiry و claim توسط Worker جدید.
- دوباره‌ارسال همان idempotency key و جلوگیری از double count در سرور.
- retry تا ۱۰ بار، permanent failure و مشاهده dead-letter.
- event جدید حین اجرای Worker (APPEND_OR_REPLACE).

## خارج از این مرحله
CMS کامل، OTP واقعی، داشبورد والد، mastery scoring، پایه‌های ۲ تا ۶، قابلیت‌های AI آزاد و انتشار عمومی.
