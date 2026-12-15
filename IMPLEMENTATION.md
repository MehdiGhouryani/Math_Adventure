# وضعیت پروژه و راهنمای ادامه — Math Adventure

**آخرین به‌روزرسانی:** ۱۵ دسامبر ۲۰۲۶  
**شاخهٔ آماده‌سازی:** `chore/ai-ready-handoff`  
**PR:** [#4 — Grade 1 AI handoff, research and implementation playbook](https://github.com/MehdiGhouryani/Math_Adventure/pull/4)  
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
- [x] README و نمایه‌های تخصصی مرتب شدند؛ ۱۶ سند ورودی و ۴۵ لینک داخلی بررسی شدند و لینک شکسته‌ای باقی نمانده است.
- [x] نقشهٔ دقیق کد Android، مسیر Assetها و تفکیک Unit/Instrumentation Tests به راهنمای AI اضافه شد.
- [x] دستورهای اعتبارسنجی README با فایل‌های واقعی مخزن تطبیق داده شدند؛ CSV ماتریس تست نیز ۷ ستونی و بدون وضعیت قدیمی ۲۰۴ تست است.
- [x] نقشهٔ فازهای فنی M0–M7 حفظ و با آخرین خط مبنای Android به‌روز شد؛ ممیزی UX مورخ ۱۰–۱۲ دسامبر به مسیر تخصصی Design منتقل شد.
- [x] ۲۴ فایل مستنداتی منسوخ/جایگزین‌شده از درخت فعال حذف شدند؛ یک ممیزی UX جابه‌جا و نقشهٔ فنی فعال حفظ شد؛ تاریخچهٔ Git محفوظ است.
- [x] Android Build و Emulator فقط با اجرای دستی و ورودی‌های پیش‌فرض خاموش انجام می‌شوند.
- [x] Validator در Contracts CI از بازگشت اجرای خودکار Android جلوگیری می‌کند.
- [x] دستورالعمل جامع پایهٔ اول در [GRADE1_IMPLEMENTATION_PLAYBOOK_V0.1_FA.md](docs/implementation/GRADE1_IMPLEMENTATION_PLAYBOOK_V0.1_FA.md) ایجاد شد؛ فازهای P0–P8، پروتکل تحقیق، Gateها، تولید محتوا، UX، شخصیت، صدا، انیمیشن، گیمیفیکیشن، QA و Prompt مدل کدنویس را پوشش می‌دهد.
- [x] [دفتر شواهد پژوهشی](docs/research/LEARNING_SCIENCE_EVIDENCE_REGISTER_FA.md) با IES، UDL، راهنمای طراحی کودک، دسترس‌پذیری، حریم خصوصی و Benchmark اولیهٔ ۷ محصول گسترش یافت.
- [x] Playbook به AGENTS، README و نمایهٔ معماری متصل شد؛ CI تغییرات docs/implementation و docs/research را نیز بررسی می‌کند.
- [x] ۱۴ لینک داخلی اسناد اصلی بررسی شدند؛ لینک شکسته‌ای یافت نشد.
- [ ] تحقیق اختصاصی هر فاز هنوز انجام نشده؛ مرور فعلی Desk Research اولیه است و آزمون عملی رقبا/کودک محسوب نمی‌شود.
- [x] بازبینی نهایی انجام شد؛ PR #4 برای Review آماده است و هنوز ادغام نشده.
- [x] PR #4 شامل ۴۳ فایل مستنداتی/پیکربندی است؛ هیچ فایل android/app/src/ تغییر نکرده و شاخه نسبت به main عقب نیست.
- [ ] ادغام فقط پس از تأیید صریح مالک.

## شواهد فنی موجود
- Contracts CI روی HEAD نهایی این بسته، Run [49438316255](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49438316255): **PASS** · SHA `2de81a570f82d544bd920f978aac580b5357466b`.
- نقشهٔ Android با درخت واقعی منبع تطبیق داده شد؛ فایل‌های root `ui/` و تفاوت مسیر فایل با Kotlin package در راهنمای AI صریح شدند.
- آخرین Android/Emulator اجراشده روی `main`: Run [49021942354](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49021942354)، SHA `aa75c20`.
  - Android build، Lint و Domain JUnit: PASS.
  - Emulator instrumentation: **۶ شکست از ۲۱۹ تست**.
  - گزارش ریشه‌یابی [P0_INSTRUMENTATION_FAILURE_ANALYSIS_FA.md](docs/quality/P0_INSTRUMENTATION_FAILURE_ANALYSIS_FA.md) ثبت شد: ۲ Assertion با Copy/semantics فعلی ناسازگارند؛ ۴ شکست Symmetry به احتمال زیاد از پیمایش عمودی‌ـ‌افقی ناقص در Test Helper ناشی می‌شوند.
- ADB offline در Boot موقت بود؛ Emulator بالا آمد، APKها نصب شدند و هر ۲۱۹ تست اجرا شدند.
- Guard اسکریپت Instrumentation انتظار ۲۱۳ تست دارد، درحالی‌که Runner عدد ۲۱۹ را اعلام کرده؛ پس از رفع شش شکست نیز باید اصلاح شود.
- فعلاً فقط تحلیل و مستندسازی انجام شده؛ هیچ کد Android یا تستی تغییر نکرده و P0 هنوز Gate را نگذرانده است.
- این شکست‌ها در شاخهٔ آماده‌سازی رفع نشده‌اند؛ چون محدودهٔ فعلی فقط آماده‌سازی ریپو است. هیچ APK یا Emulator در این فرایند اجرا نشده است.

## قاعدهٔ ادامه
مدل AI باید ابتدا `AGENTS.md` و همین فایل را بخواند، سپس فقط اسناد تخصصی مرتبط با درخواست بعدی را باز کند. وضعیت جاری فقط اینجا ثبت شود؛ فایل راهنما یا داشبورد موازی ساخته نشود.

**اقدام بعدی:** بررسی و تأیید PR شمارهٔ ۴ توسط مالک؛ ادغام بدون تأیید صریح انجام نمی‌شود. تحقیق اولیهٔ P0 اکنون در گزارش تخصصی ثبت شده است. پس از ادغام، اصلاح حداقلی چهار دستهٔ مشخص‌شده، اجرای مجدد ۲۱۹ تست و عبور از Gate P0 انجام می‌شود؛ سپس P1 و P2. تحقیق اختصاصی هر فاز پیش از کدنویسی همان فاز تکمیل خواهد شد.
