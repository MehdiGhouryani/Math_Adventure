# مدل و سیاست داده پیشرفت محلی — v0.17

## هدف
ثبت شواهد خام یادگیری در Pilot، بدون انتساب سطح تسلط.

## جداول
- `pilot_sessions`: نشست، pack و content release، فعالیت جاری، تعداد پاسخ‌های درست، hint و timestamps.
- `completed_activities`: کلید مرکب `(sessionId, activityId)` برای جلوگیری از ثبت تکمیل تکراری.
- `activity_attempts`: هر پاسخ ارزیابی‌شده با JSON پاسخ، skill IDs، نتیجه و hint count.

## قواعد
- `CORRECT` و `INCORRECT` ثبت می‌شوند؛ پاسخ `INCOMPLETE` و `INVALID` تلاش ماندگار نیست.
- فقط `CORRECT` می‌تواند فعالیت را تکمیل کند.
- تکرار correct برای همان activity تعداد تکمیل را دوباره افزایش نمی‌دهد.
- هر attempt باید با فعالیت فعال همان session منطبق باشد.
- Resume به همان `packId + contentReleaseId` محدود است.
- session child records با Foreign Key و cascade delete به هم متصل‌اند.
- hint count عقب‌گرد نمی‌کند.

## داده‌های موقت
توالی لمس‌های ناتمام، focus UI و feedback آخرین پاسخ اشتباه ذخیره نمی‌شوند. آخرین hint و شمارنده hint در session ذخیره می‌شوند.

## حریم خصوصی و وضعیت امنیت
- DB فقط روی دستگاه است؛ Sync و حساب کاربر وجود ندارد.
- داده فعلاً رمزنگاری نشده است. `allowBackup=false` از Backup سیستمی جلوگیری می‌کند ولی جایگزین رمزنگاری نیست.
- قبل از اضافه‌شدن شناسه کودک یا ارسال داده به سرور، retention، deletion، consent، access control و encryption باید طراحی و بازبینی شوند.


## افزوده v0.17 — Outbox
- هر ActivityAttempt یک OutboxEvent متناظر با FK و cascade دارد.
- payload از شناسه‌های pack/release/schema، activity، skill، response، correctness و hint count تشکیل می‌شود؛ اطلاعات هویتی والد/کودک در آن نیست.
- statusها: PENDING، IN_FLIGHT، DELIVERED، DEAD_LETTER؛ idempotency key پایدار `attempt:<attemptId>`.
- lease پیش‌فرض ۱۵ دقیقه، حداکثر ۱۰ تلاش موقت، WorkManager exponential backoff از ۳۰ ثانیه.
- این طراحی at-least-once است؛ exactly-once بدون deduplication سمت سرور ادعا نمی‌شود. Gateway در این نسخه disabled است.


## افزونه v0.17 — Outbox
جدول `outbox_events` به نسخه ۲ دیتابیس اضافه شده است. هر Attempt ارزیابی‌شده و رویداد متناظر آن در یک Room transaction ذخیره می‌شوند. کلید `attempt:<attemptId>` برای idempotency پایدار است. رویداد دارای وضعیت‌های PENDING، IN_FLIGHT، DELIVERED و DEAD_LETTER، مالک/انقضای lease و شمارنده تلاش است. حذف Attempt، رویداد متناظر را با FK cascade حذف می‌کند.

Gateway شبکه هنوز Disabled است؛ بنابراین داده‌ها در دستگاه نگهداری می‌شوند و هیچ ارسال سروری انجام نمی‌شود. تحویل شبکه‌ای at-least-once است و Backend باید idempotency را اتمیک اجرا کند.
