# Interaction Engine Report — v0.31.0

## Data Sorting جدید

- `SortItem` و `SortCategory` از Pilot Pack خوانده می‌شوند.
- `DataSortingEngine` مستقل از Compose است و selection, assignment, move, undo, reset, response, validation, encode/restore را مدیریت می‌کند.
- هر شیء در هر لحظه یک دسته دارد؛ انتقال مجدد، تخصیص قبلی را جایگزین می‌کند و شیء تکثیر نمی‌شود.
- شناسه‌ها با الفبای ASCII امن برای قالب compact محدود شده‌اند.
- Draft v2 تاریخچه Undo (حداکثر ۴۰ تغییر) و رویدادهای اخیر (حداکثر ۱۰۰) را حفظ می‌کند؛ نسخه v1 هم برای سازگاری خوانده می‌شود.
- `ActivityAnswerEvaluator` پاسخ `CategoryAssignments` را با نگاشت مورد انتظار مقایسه می‌کند.
- ViewModel پاسخ را به Attempt تبدیل می‌کند و Draft از طریق `DRAFT_TYPE_CATEGORY_SORT` در Room v5 نگهداری می‌شود.

## State machine

`ActivityInteractionStateMachine` وضعیت‌های Initial, InProgress, AwaitingValidation, Correct, Incorrect, HintShown, RetryAvailable, Completed و Paused را مدیریت می‌کند. رویداد Complete فقط پس از پاسخ صحیح ثبت‌شده فعال است. این State Machine Mastery یا Evidence policy تازه‌ای تعریف نمی‌کند.

## خانواده‌های موجود

Pairing، Tally، Object Manipulation (Combine/Remove)، Geometry، Pattern، Number Path و Counting از نسخه قبلی حفظ شده‌اند. تست‌های Domain این موتورهای pure را پاس کردند.

## محدودیت‌ها

- Data Sorting فعلی از Tap-to-select/Tap-to-target استفاده می‌کند؛ Drag & Drop پیاده‌سازی نشده و مسیر Tap جایگزین کامل آن است.
- Data Grid عمومی هنوز ساخت/انتقال آزاد تمام itemهای منفرد به همه انواع جدول را پوشش نمی‌دهد؛ فعالیت دسته‌بندی چندشیئی در `category_sort` توسعه یافته.
- Compose UI tests و Room Instrumentation در این محیط اجرا نشده‌اند.
