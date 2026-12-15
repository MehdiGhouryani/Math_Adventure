# وضعیت پروژه و راهنمای ادامه — Math Adventure

**آخرین به‌روزرسانی:** ۱۵ دسامبر ۲۰۲۶  
**شاخهٔ آماده‌سازی:** `chore/ai-ready-handoff`  
**PR:** [#4 — AI handoff and repository cleanup](https://github.com/MehdiGhouryani/Math_Adventure/pull/4)  
**مبنای محصول:** `main` · `aa75c20cb0a4ebc6dabfa722d3fd487315de86a2`

## هدف این شاخه
فقط آماده‌سازی ریپازیتوری برای واگذاری راحت و بدون ابهام به مدل AI است؛ نه پیاده‌سازی قابلیت جدید اپ. در این شاخه نباید منطق یا رابط Android تغییر کند.

## خط مبنای فعلی
- Android: Kotlin، Jetpack Compose، Room/SQLite؛ معماری Local-First.
- نسخهٔ منبع: 0.37.0؛ Room schema: v5.
- Pilot فعال: ۷ درس، ۴۱ Activity، ۴۹ Stage و ۱۸ Skill دارای Activity Trace.
- نقشهٔ محتوا: ۵ جهان، ۲۵ بخش و ۵۲ Skill.
- همهٔ محتوای Pilot همچنان Draft است؛ تأیید نهایی آموزگار و تطبیق کامل منبع ثبت نشده.
- Candidateها و QA Previewها خارج از Pilot Pack فعال‌اند.

## وضعیت آماده‌سازی
- [x] یک راهنمای اصلی AI در `AGENTS.md`؛ شامل ترتیب مطالعه، معماری، قواعد داده، UX، محتوا، تست و Git.
- [x] `IMPLEMENTATION.md` به تنها مرجع وضعیت جاری و Next Action تبدیل شد.
- [x] README و نمایه‌های تخصصی مرتب شدند؛ ۱۴ سند ورودی و ۴۰ لینک داخلی بررسی شدند و لینک شکسته‌ای باقی نمانده است.
- [x] نقشهٔ دقیق کد Android، مسیر Assetها و تفکیک Unit/Instrumentation Tests به راهنمای AI اضافه شد.
- [x] دستورهای اعتبارسنجی README با فایل‌های واقعی مخزن تطبیق داده شدند؛ Guard اجرای دستی Android نیز سخت‌گیرانه‌تر شد.
- [x] مستندات AI چندپاره، داشبوردهای قدیمی و فایل‌های صریحاً منسوخ/جایگزین‌شده از درخت فعال حذف شدند؛ تاریخچهٔ Git محفوظ است.
- [x] Android Build و Emulator فقط با اجرای دستی و ورودی‌های پیش‌فرض خاموش انجام می‌شوند.
- [x] Validator در Contracts CI از بازگشت اجرای خودکار Android جلوگیری می‌کند.
- [ ] بازبینی نهایی PR و ادغام فقط با تأیید صریح مالک.

## شواهد فنی موجود
- Contracts CI روی آخرین commit شامل تغییرات راهنما و Guard، Run [49429710004](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49429710004): **PASS** · SHA `fcf7983a06ff1d4f1ec65866d9bb5090d4f6e8a7`.
- آخرین Android/Emulator اجراشده روی `main`: Run [49021942354](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49021942354)، SHA `aa75c20`.
  - Android build، Lint و Domain JUnit: PASS.
  - Emulator instrumentation: **۶ شکست از ۲۱۹ تست**.
  - دو مورد مربوط به Assertion متن/semantics قدیمی؛ چهار مورد مربوط به دسترسی/پیمایش خانه‌های برد شبکه در تست‌های تقارن.
- این شکست‌ها در شاخهٔ آماده‌سازی رفع نشده‌اند؛ چون محدودهٔ فعلی فقط آماده‌سازی ریپو است. هیچ APK یا Emulator در این فرایند اجرا نشده است.

## قاعدهٔ ادامه
مدل AI باید ابتدا `AGENTS.md` و همین فایل را بخواند، سپس فقط اسناد تخصصی مرتبط با درخواست بعدی را باز کند. وضعیت جاری فقط اینجا ثبت شود؛ فایل راهنما یا داشبورد موازی ساخته نشود.

**اقدام بعدی:** بازبینی PR شمارهٔ ۴ و ادغام آن پس از تأیید مالک. پس از ادغام، پیاده‌سازی اپ فقط با مأموریت بعدی مالک شروع می‌شود.
