# سیاست صف همگام‌سازی Outbox

## تضمین‌ها
- پاسخ معتبر، Attempt و Outbox Event در یک تراکنش Room ثبت می‌شوند.
- صف از تحویل at-least-once استفاده می‌کند؛ exactly-once در شبکه وعده داده نمی‌شود.
- endpoint سرور باید `idempotencyKey` را اتمیک ثبت و پاسخ تکراری را بدون درج مجدد پاسخ دهد.
- Worker فقط رویدادهای دارای lease متعلق به خودش را ACK یا آزاد می‌کند.
- قطع برنامه پس از ارسال و قبل از ACK ممکن است همان رویداد را دوباره ارسال کند؛ کلید idempotency از دوباره‌شماری سرور جلوگیری می‌کند.

## وضعیت‌ها
`PENDING → IN_FLIGHT → DELIVERED`

`IN_FLIGHT → PENDING` در خطای موقت؛ `IN_FLIGHT → DEAD_LETTER` در خطای دائم یا پس از ۱۰ تلاش موقت.

Lease پیش‌فرض ۱۵ دقیقه است. پس از انقضا، Worker دیگر می‌تواند رویداد را claim کند. اگر lease هنوز فعال باشد، Worker کار را retry می‌کند تا مالک قبلی تعیین تکلیف شود یا lease منقضی شود.

## زمان‌بندی
WorkManager فقط با `NetworkType.CONNECTED` اجرا می‌شود و exponential backoff آن از ۳۰ ثانیه شروع می‌شود. سیاست `APPEND_OR_REPLACE` مانع گم‌شدن wake-up جدید در زمان اجرای یک Worker می‌شود. هر اجرا حداکثر ۱۰۰ رویداد را در batchهای ۲۰تایی پردازش می‌کند تا اجرای طولانی نامحدود نشود. Scheduler دروازهٔ `isConfigured` را بررسی می‌کند. در نسخه فعلی gateway غیرفعال است؛ رخدادها محلی می‌مانند و هیچ تلاش شبکه‌ای اجرا نمی‌شود.

## امنیت و حریم خصوصی
- payload شامل شناسه‌های محتوایی و شواهد یادگیری است، نه نام/تلفن/ایمیل/شناسه حساب.
- پیام خطا تا ۳۰۰ نویسه و کد تا ۸۰ نویسه محدود می‌شوند.
- هرگونه credential باید در لایه HTTP امن نگهداری شود و هرگز وارد payload یا log نشود.
- هنگام طراحی حذف حساب/پروفایل باید رفتار پاک‌سازی رویدادهای ارسال‌نشده به‌صورت شفاف تعریف شود.

## بازهای قبل از Production
- HTTP gateway و احراز هویت والد
- endpoint idempotent و قرارداد پاسخ batch
- سیاست حفظ/حذف dead-letter و رویدادهای قدیمی
- رمزنگاری/نگهداری داده و سیاست حذف حساب
- migration test از DB v1 و Room instrumentation روی Emulator


## قرارداد Backend در v0.18
- envelope شبکه‌ای هر رویداد شامل `eventId`, `idempotencyKey`, `eventType`, `childId`, `occurredAt`, `payloadVersion`, `payload` است. `parentId` از JWT برداشت می‌شود و از کلاینت پذیرفته نمی‌شود.
- نوع رویداد Pilot به `attempt.recorded` یکسان‌سازی شده است. payload داخلی Outbox هنوز یک envelope محلی شامل `data` است؛ `LearningEventWireMapper` آن را به envelope API تبدیل می‌کند.
- `childId` فقط از context پروفایل کودکِ احراز‌شده به mapper داده می‌شود. چون ورود والد و انتخاب پروفایل کودک هنوز ساخته نشده‌اند، Gateway همچنان Disabled است.
- Backend رویداد را فقط وقتی می‌پذیرد که والد در توکن active باشد و مالک پروفایل کودک فعال باشد.
- کلید یکتای دیتابیس `(parent_id, idempotency_key)` و fingerprint محتوای canonical از replay یکسان جلوگیری می‌کند؛ استفاده متعارض از eventId/key رد می‌شود.
