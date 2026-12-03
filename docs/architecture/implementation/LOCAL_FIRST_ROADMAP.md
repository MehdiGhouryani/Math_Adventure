# نقشهٔ راه فنی فعال — Local-First MVP v0.37

آخرین بازبینی: ۴ دسامبر ۲۰۲۶  
کد مبنا: `87138da8c76fdfe77dedb94dd711a462f6c3044d`  
مرجع اولویت: [بک‌لاگ جاری](../../status/CURRENT_BACKLOG.md)  
مرجع شواهد تست: [آخرین QA و Build](../../status/LATEST_QA_AND_BUILD_REPORT.md)

## اصل اولویت

ترتیب اجرا بر پایهٔ پایداری Android، درستی موتور فعالیت، حفظ دادهٔ محلی، دسترس‌پذیری و پوشش محتوای قابل‌تأیید است. Backend، Identity، CMS، Parent، Remote Sync و اقتصاد درون‌برنامه‌ای خارج از دامنهٔ فعال MVP هستند.

## فازهای فنی

| فاز | محدوده | خروجی/وضعیت فعلی | Gate باقی‌مانده |
|---|---|---|---|
| M0 | Build Android و ثبات Room | Contracts #413 و JUnit #413 موفق؛ Lint #413 در حال اجرا؛ Compile/Assemble روی HEAD فعلی هنوز تأیید نشده | PASS کامل Android و Room/Compose/Accessibility Instrumentation روی همان SHA |
| M1 | Learning Graph | ۵۲ Skill و ۲۵ Section بارگذاری و اعتبارسنجی می‌شوند؛ چرخهٔ `CNT-006 ↔ NUM-008` عمداً آشکار و بدون rewrite خودکار باقی است | بازبینی و تصمیم متخصص آموزش |
| M2 | Activity Engine | Prompt/Answer contracts، Renderer whitelist، evaluatorها و مسیرهای فعالیت موجودند؛ Pilot Pack شامل ۴۱ Activity و ۱۰ خانواده Renderer است | رگرسیون Compose/Emulator برای مسیرهای درست، غلط، نامعتبر، Hint، Retry، Reset و Advance |
| M3 | Local Learning Evidence | Attempt، پاسخ صحیح و Hint به‌عنوان شواهد ثبت می‌شوند؛ Mastery/درصد خودکار تولید نمی‌شود | ممیزی صحت aggregation و حفظ سیاست ADR-007 |
| M3.1 | Learner Learning Trail | وضعیت درس از Completionهای Room مشتق می‌شود؛ مسیر توصیفی است و درس‌ها را قفل نمی‌کند | QA روی دادهٔ واقعی و دستگاه |
| M3.2 | Adaptive Learning Support | پیشنهاد اختیاری محدود بر پایهٔ شواهد چندفعالیتی وجود دارد؛ سختی خودکار و تشخیص قطعی فعال نیست | فقط با شواهد کافی، UX تأییدشده و تصمیم مستقل گسترش یابد |
| M4 | Interaction Persistence | Room v5، Activity Draft و Review history/draft موجودند؛ Migration/SQLite checks در مخزن وجود دارند | Force-stop/process-death و restore واقعی روی دستگاه؛ حفظ تمام تاریخچه |
| M5 | Child UX | صفحات Compose، RTL، کنترل‌های لمس، cueهای دیداری، TTS و Reduce Motion پیاده‌سازی شده‌اند | TalkBack focus، contrast، فونت بزرگ، جهت ریاضی، صوت و اندازه‌های واقعی دستگاه |
| M6 | Grade 1 Content Coverage | World 1 دارای ۷ درس، ۴۱ Activity و ۴۹ Stage Draft است؛ ۱۸ از ۵۲ Skill در فهرست فعلی Activity Draft دارند | ممیزی محتوا، Source Trace صفحه‌ای و تأیید آموزگار برای هر فعالیت |
| M7 | Supervised Pilot | هنوز شروع نشده است | قبولی Gate فنی/آموزشی، رضایت سرپرست و پروتکل مشاهده |

## Gate جاری M0

روی کد مبنای `87138da8c76fdfe77dedb94dd711a462f6c3044d`:

- [Contracts / repository checks — Run #413](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47221410593): PASS.
- [Android pilot build — Run #413](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47221410608): JUnit PASS؛ Lint در آخرین بررسی در حال اجرا بود؛ Compile/Assemble هنوز شروع نشده بود.
- Android Run #412 روی SHA نزدیک قبلی، JUnit و Lint را گذراند؛ Compile/Assemble در آخرین بررسی در حال اجرا بود.
- Android Run #407 روی SHA قدیمی‌تر، Debug/Release APK و checksum را تولید و Artifact را بارگذاری کرد؛ این نتیجه به‌جای Build روی HEAD فعلی ثبت نمی‌شود.
- تا پایان Build جاری و Instrumentation روی همان SHA، M0 بسته نمی‌شود.

## کارهای ممنوع تا عبور Gateها

- تغییر Room schema یا Migration بدون ضرورت، ADR، fixture واقعی و تست preservation ممنوع است.
- جابه‌جایی index-based قدیمی به Activity ID پایدار بدون طراحی مهاجرت و حفظ Attempt/Completion/Evidence ممنوع است.
- افزودن Backend، حساب، همگام‌سازی، CMS یا تحلیل ابری بدون تصمیم محصول/ADR ممنوع است.
- تبدیل Completion/ستاره/نشان به ادعای Mastery یا درصد تسلط ممنوع است.
- اضافه‌کردن World 2 به Runtime پیش از Source Trace و تأیید آموزگار ممنوع است.

## ترتیب اجرایی

1. M0 را با نتیجهٔ نهایی Emulator ببند.
2. QA دستگاهی M4/M5 را انجام بده و نتیجه را در Test Matrix ثبت کن.
3. Refactorهای M2/M4 را کوچک و بدون تغییر API عمومی انجام بده؛ ابتدا ViewModel، سپس Repository.
4. ممیزی و تأیید آموزشی M6 را پیش از گسترش Runtime کامل کن.
5. پس از Gate 3 آموزشی، پایلوت کنترل‌شدهٔ M7 را برنامه‌ریزی کن.

## وابستگی‌های Deferred

Parent account/OTP/JWT، PostgreSQL/NestJS، CMS، Outbox/WorkManager، همگام‌سازی دستگاه‌ها، تحلیل ابری، Streak، Wallet/Store و Adaptive Difficulty خودکار در MVP فعال نیستند.
