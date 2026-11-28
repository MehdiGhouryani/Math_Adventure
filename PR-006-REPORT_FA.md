# گزارش PR-006 — Persist & Resume Activity Drafts

## هدف
جلوگیری از حذف ورودی نیمه‌کاره کودک در تعامل چندلمسی CountSequence، بدون استفاده از حساب یا Backend.

## تغییرات
- Room v4 و Entity جدید `ActivityDraftEntity`.
- Migration 3→4 با جدول draft، کلید مرکب و FK آبشاری.
- DAO برای observe/get/upsert/delete draftها.
- Repository برای ذخیره، اعتبارسنجی، بازیابی و پاک‌سازی draft.
- ViewModel برای ذخیره هر tap، بازیابی قبل از فعال‌شدن ورودی و حفظ بازخورد پاسخ نادرست.
- پاسخ صحیح به‌صورت اتمیک draft را حذف می‌کند.
- تست‌های Instrumentation و SQLite DDL گسترش یافته‌اند؛ یک تست ViewModel نیز بازیابی feedback نادرست پس از reopen را پوشش می‌دهد.
- Pilot Pack داخل Android با قرارداد canonical ریشه همگام شد تا هر ۷ فعالیت/۵ درس/۶ Renderer واقعاً در Runtime موجود باشند.
- باگ type mismatch در SessionObservation و overwrite شدن state بازیابی‌شده در startOrResume اصلاح شد.

## تصمیم‌های رفتاری
- Draft پاسخ نهایی نیست و در attempt count یا Skill Evidence وارد نمی‌شود.
- پاسخ ناقص فقط انتخاب‌های کودک را ذخیره می‌کند.
- پاسخ نادرست کامل‌شده، انتخاب‌ها و نتیجه INCORRECT را تا Reset حفظ می‌کند.
- پاسخ صحیح، draft را در همان تراکنش حذف می‌کند.
- Reset/Advance/شروع نشست جدید draft مرتبط را پاک می‌کند.
- فقط CountSequence در این نسخه draft دارد؛ سایر Rendererها هنوز draft خودکار ندارند.

## نتایج قابل اثبات در محیط فعلی
- SQLite DDL v1→v4: PASS.
- کلید مرکب و cascade: PASS.
- Pure Kotlin/domain/content checks: PASS.
- Android local-first static checks: PASS.

## موارد باز
Android Gradle Build، Room Instrumentation، Room schema export و آزمون Force Stop واقعی هنوز باید در Android Studio/CI اجرا شوند.
