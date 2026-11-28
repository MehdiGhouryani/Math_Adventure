# گزارش PR-010 — Activity Review Mode v0.24.0

## خلاصه
افزودن مسیر «تمرین دوباره» برای انتخاب و اجرای مستقل فعالیت‌های موجود، همراه با ذخیره‌سازی جداگانهٔ تلاش‌ها و draftهای مرور.

## پیاده‌سازی
- اضافه‌شدن `ReviewAttemptEntity` و `ReviewDraftEntity`.
- ارتقای Room از نسخهٔ ۴ به ۵ با Migration `4→5` و سه ایندکس مرور.
- توسعهٔ `PilotSessionDao` و `PilotProgressRepository` برای خواندن/نوشتن تاریخچه و draft مرور.
- افزودن حالت `reviewActivityId` به `PilotSessionViewModel` و بازیابی hint، draft و بازخورد پاسخ نادرست.
- استفادهٔ مجدد از renderer، evaluator و Feedback Engine موجود.
- افزودن ورودی «تمرین دوباره» به خانه، صفحهٔ انتخاب فعالیت و دکمهٔ مرور در صفحهٔ پایان مسیر.
- جلوگیری صریح از advance کردن نشست اصلی هنگام مرور.
- افزودن سناریوهای Room instrumentation برای بازیابی draft و اثبات جداسازی پیشرفت.

## اصول حفظ‌شده
- مرور به session، completion، main attempts یا main drafts وصل نیست.
- تلاش‌های مرور به شواهد Skill، Trail یا Adaptive Learning مسیر اصلی افزوده نمی‌شوند.
- هیچ قفل، امتیاز، سطح تسلط یا محدودیت retry اضافه نشده است.
- Room v1→v4 و سوابق قبلی حفظ شده‌اند.

## آزمون‌ها
- `python scripts/validate_contracts.py` — PASS.
- `bash android/scripts/test-domain.sh` — PASS.
- `python scripts/validate_android_foundation.py` — PASS.
- `python scripts/test_local_sqlite_migrations.py` — PASS؛ شامل اجرای DDL از v1 تا v5 و آزمون جداسازی جدول‌های مرور.
- آزمون‌های Room instrumentation برای migration و مرور به سورس افزوده شده‌اند؛ اجرای آن‌ها در این محیط انجام نشده است.

## محدودیت اعتبارسنجی
Android Gradle Build/Sync، تولید APK، Compose Runtime، JUnit از طریق Gradle، Room instrumentation روی Emulator/دستگاه و TalkBack اجرا یا تأیید نشده‌اند. بنابراین این گزارش ادعای Build موفق یا APK تولیدشده ندارد.

## وضعیت محتوا
بستهٔ ۷ فعالیتی و Skill Graph همچنان draft هستند و به تأیید آموزگار پایه اول نیاز دارند.
