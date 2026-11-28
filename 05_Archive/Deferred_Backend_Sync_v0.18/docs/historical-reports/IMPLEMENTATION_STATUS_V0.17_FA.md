# وضعیت پیاده‌سازی v0.17

## پیاده‌سازی‌شده در سورس
- Android app: Kotlin + Jetpack Compose + Navigation + ViewModel/StateFlow.
- Pilot content: خواندن بسته JSON نسخه‌دار و allowlist دو renderer.
- Room v2: session/completed/attempt/outbox با migration افزایشی 1→2.
- ثبت Attempt و OutboxEvent در یک Room transaction.
- Outbox state machine: PENDING / IN_FLIGHT / DELIVERED / DEAD_LETTER.
- Lease مالک‌دار ۱۵ دقیقه‌ای و بازیابی lease منقضی‌شده.
- idempotency key پایدار `attempt:<attemptId>` و payload بدون PII والد/کودک.
- حداکثر ۱۰ تلاش موقت؛ خطای دائمی و retryهای تمام‌شده به dead-letter می‌روند.
- WorkManager 2.12.0 با NetworkType.CONNECTED، exponential backoff از ۳۰ ثانیه، APPEND_OR_REPLACE، batch=20 و سقف ۱۰۰ event در هر اجرا.
- Gateway عمداً Disabled تا زمانی که Backend و idempotent endpoint آماده شوند.

## PASSهای واقعاً اجراشده
- Domain smoke: ۹ evaluator cases + HintSequence.
- Product contracts: ۳ activity، ۲ renderer، ۵۲ skill ID، ۲۲ OpenAPI operation، ۳۰ backlog task.
- Android static wiring: PASS؛ ده تست Instrumentation در سورس شناسایی شدند.
- Outbox SQLite DDL smoke: PASS؛ table, indexes, unique keys و cascade delete.
- Kotlin parser smoke: بدون خطای نحوی؛ نه کامپایل کامل Android/Kotlin.

## اجرا نشده / باز
- Android Gradle compile و APK build.
- Unit/Room instrumentation/WorkManager runtime روی Emulator.
- تولید Room schema snapshot نسخه ۲ و بازیابی snapshot نسخه ۱ از build مرجع v0.16.
- HTTP gateway، NestJS API، server-side idempotency و auth.
- آزمون واقعی process death، offline/online، دوباره‌ارسال و dead-letter در دستگاه.

## ریسک‌ها و Gateها
- محیط فعلی Android SDK ندارد؛ Java محلی 21 در برابر JDK هدف 17؛ Gradle wrapper به‌علت DNS از services.gradle.org دریافت نشد.
- DB محلی رمزنگاری نشده؛ پیش از داده حساب/کودک باید threat model، encryption و deletion policy تکمیل شوند.
- content pack هنوز draft و gateway خاموش است.
- **Release gate بسته است** تا Build/Room migration/Instrumentation در CI سبز شوند.
