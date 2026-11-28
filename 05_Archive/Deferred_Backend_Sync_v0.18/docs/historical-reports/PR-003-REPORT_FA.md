# گزارش PR-003 — Outbox و آماده‌سازی همگام‌سازی (v0.17)

## هدف
ثبت پایدار رخدادهای تلاش یادگیری به‌صورت local-first تا پاسخ پذیرفته‌شده در دستگاه حتی پیش از آماده‌شدن Backend، یک رویداد قابل همگام‌سازی داشته باشد.

## تغییرات سورس
- Room Database از نسخه ۱ به ۲ ارتقا یافت؛ migration افزایشی 1→2 جدول `outbox_events` را ایجاد می‌کند و داده‌های قبلی را حفظ می‌کند.
- ثبت `ActivityAttemptEntity` و `OutboxEventEntity` داخل یک `database.withTransaction` انجام می‌شود.
- رویداد `learning.attempt_recorded.v1` شامل session/pack/release/schema/activity/skill/response/result/hints/timestamp است؛ هیچ PII والد یا کودک در payload قرار ندارد.
- idempotency key پایدار از attempt ID مشتق می‌شود: `attempt:<attemptId>`.
- صف دارای وضعیت‌های PENDING، IN_FLIGHT، DELIVERED و DEAD_LETTER است.
- claim batch دارای lease owner و زمان انقضا است؛ lease منقضی‌شده توسط Worker بعدی قابل بازیابی است.
- پاسخ موفق فقط با مالک lease فعلی ACK می‌شود؛ خطای موقت retry و پس از ۱۰ تلاش dead-letter می‌شود؛ خطای دائم مستقیماً dead-letter می‌شود.
- WorkManager با قید شبکه متصل و exponential backoff ۳۰ ثانیه‌ای آماده است.

## محدودیت عمدی
Backend و HTTP gateway هنوز وجود ندارند. `DisabledOutboxDeliveryGateway` به‌طور پیش‌فرض غیرفعال است؛ بنابراین هیچ درخواست شبکه‌ای ساختگی ارسال نمی‌شود و Worker تا فعال‌شدن gateway برنامه‌ریزی نخواهد شد. پس از پیاده‌سازی endpoint در PR Backend باید gateway جایگزین و آزمون idempotency سمت سرور اضافه شود.

## آزمون‌های اضافه‌شده
- تست migration از DB v1 به v2 و حفظ Attempt موجود
- ذخیره اتمیک Attempt + Outbox
- بازیابی lease منقضی‌شده
- رد ACK از مالک غیرمجاز
- retry و انتقال به dead-letter پس از ۱۰ تلاش

## وضعیت تأیید
- Domain smoke tests: قابل اجرا با `android/scripts/test-domain.sh`.
- Contract و static foundation checks: در محیط محلی اجرا می‌شوند.
- Gradle compile، Room instrumentation و WorkManager runtime: در این محیط اجرا نشدند؛ به Android SDK/Gradle distribution نیاز دارند. این تست‌ها باید در Android Studio یا GitHub Actions سبز شوند پیش از انتشار migration v2.
