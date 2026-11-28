# نقشه راه فعال توسعه — Local-First MVP v0.21

## اصل اولویت
هر کاری که مستقیماً کیفیت تجربه یادگیری کودک، درستی موتور فعالیت، پوشش محتوای پایه اول، پایداری محلی و دسترس‌پذیری را بالا نبرد، در اولویت پایین‌تر است. Backend/Identity/CMS/Parent/Remote Sync فعلاً Deferred هستند.

| مرحله | محدوده | خروجی قابل قبول | دروازه پذیرش |
|---|---|---|---|
| M0 | Build Android و ثبات Room | APK Debug و schema Room تولیدشده | Gradle Sync، assembleDebug و connectedDebugAndroidTest سبز |
| M1 | Learning Graph | تحلیل ۵۲ مهارت/۲۵ بخش و برنامه پیش‌نیاز | duplicate/missing/cycle report؛ مسیرهای مستقل قابل برنامه‌ریزی؛ چرخه منبعی آشکار |
| M2 | Activity Engine | شش renderer و evaluator مستقل از UI | هر Renderer با correct/incorrect/invalid/hints تست واحد داشته باشد؛ اعتبارسنج معناشناختی prompt/answer قبل از نمایش اجرا شود |
| M3 | Local Learning Evidence | گزارش شواهد هر skill | تلاش‌ها، پاسخ صحیح، activityها و hints بدون percentage/mastery |
| M3.1 | Learner Learning Trail | نقشه ۵ درس و وضعیت هر درس | وضعیت از Completionهای Room؛ بدون قفل و بدون mastery |
| M4 | Interaction Persistence | ذخیره draft ورودی‌های چندمرحله‌ای | force-stop در میانه CountSequence/تعامل چندلمسی به همان وضعیت برگردد |
| M5 | Child UX | صفحات واقعی، RTL، صوت و دسترس‌پذیری | TalkBack، touch targets، 320/360/375/412dp و خطایابی UI |
| M6 | Grade 1 Content Coverage | نگاشت و فعالیت‌های تألیفی برای کل محتوای تأییدشده | Source trace، بازبینی متخصص آموزش، content validation و pilot |
| M7 | Supervised Pilot | آزمون محدود با رضایت سرپرست | مشکلات فهم دستور، خطای تعامل، دشواری و زمان انجام ثبت شوند؛ بدون ضبط شناسایی‌پذیر پیش‌فرض |

## کار بعدی بلافاصله
1. اجرای Build و Instrumentation در Android Studio/CI.
2. رفع هر خطای کامپایل واقعی؛ از افزودن قابلیت جدید تا سبزشدن Build خودداری شود.
3. اجرای چهار JUnit تست Content Validator و سپس تست UI/ViewModel برای هفت فعالیت فعلی در CI/Emulator.
4. اضافه‌کردن ذخیره draft پاسخ‌های چندمرحله‌ای.
5. توسعه rendererهای بعدی فقط بر اساس نیازهای کتاب و طراحی تأییدشده.

## کارهای متوقف‌شده
- Parent account/OTP/JWT.
- PostgreSQL و NestJS.
- CMS وب و workflow انتشار مرکزی.
- Outbox و WorkManager.
- همگام‌سازی دستگاه‌ها و تحلیل ابری.

این موارد حذف تاریخی نشده‌اند؛ برای مراجعه در `Git history (the deferred implementation is outside the active tree)` نگه داشته شده‌اند.


## افزوده v0.23 — Adaptive Support
| مرحله | محدوده | خروجی قابل قبول | دروازه پذیرش |
|---|---|---|---|
| M3.2 | Adaptive Learning Support | یادآوری اختیاری بر پایه شواهد مستقل چندفعالیتی | یک خطا یا retryهای یک Activity کافی نباشد؛ پاسخ صحیح مستقل پیشنهاد را پنهان کند؛ گراف پیش‌نویس برای prerequisite استفاده نشود |

این قابلیت در Pilot فعلی معمولاً خاموش می‌ماند، چون برای بیشتر مهارت‌ها تنوع Activity مستقل وجود ندارد.
