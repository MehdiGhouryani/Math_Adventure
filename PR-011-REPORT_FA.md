# گزارش PR-011 — Accessible Activity Semantics v0.25.0

## هدف
بهبود فهم محتوای تصویری در TalkBack و صفحه‌خوان‌ها؛ به‌ویژه جایی که مجموعه‌ای از نقطه‌ها/ضربدرها فقط یک مفهوم ریاضی را نشان می‌دهد.

## تغییرات پیاده‌سازی
- اضافه‌شدن `ActivityAccessibilityText` به‌صورت pure Kotlin برای متن‌های توصیفی فارسی.
- `CountTotal`: نمایش معنایی کل مهره‌ها به‌صورت یک مجموعه، نه خواندن تک‌تک نقطه‌های تزئینی.
- `CompareSets`: توصیف هر کارت با نام گروه و تعداد مهره‌ها.
- `CombineGroups`: توصیف دو مجموعه و عملگر «به‌علاوه».
- `RemoveObjects`: توصیف مجموع، تعداد برداشته‌شده و تعداد باقی‌مانده به‌صورت یک عبارت واحد.
- `CountSequence`: حفظ برچسب هر مهره و وضعیت «شمرده شده / هنوز شمرده نشده».
- اعداد برچسب‌ها از رقم فارسی استفاده می‌کنند.
- اضافه‌شدن pure Kotlin smoke checks و JUnit wrapper.

## عدم تغییر دامنه
- بدون تغییر در Pilot Pack، Skill Graph، پاسخ صحیح/غلط یا موتور یادگیری.
- بدون تغییر Room v5 و بدون Migration.
- Backend، هویت والد، PostgreSQL و Sync همچنان deferred هستند.

## QA
- متن‌های معنایی در Domain smoke checks آزمون می‌شوند.
- Contract validation و Android static validation باید اجرا شوند.
- Android Gradle Build، Compose UI semantics tests و TalkBack دستی در این محیط اجرا نشده‌اند؛ محیط Android SDK/Emulator ندارد و DNS برای bootstrap Gradle در دسترس نیست.

## محدودیت
تعریف semantics در Compose به‌تنهایی اثبات نمی‌کند که تجربهٔ صفحه‌خوان روی دستگاه واقعی بی‌نقص است. خوانش واقعی، ترتیب focus، touch target، بزرگ‌نمایی متن و RTL باید بعداً روی دستگاه Android با TalkBack بررسی شود.
