# نقشهٔ راه فنی فعال — Local-First MVP v0.37

آخرین بازبینی: ۹ دسامبر ۲۰۲۶  
کد مبنای ممیزی جاری: `4b9030949169d6b204cf52fde7f2423c31fbdb1e`  
مرجع اولویت: [بک‌لاگ جاری](../../status/CURRENT_BACKLOG.md)  
مرجع شواهد تست: [آخرین QA و Build](../../status/LATEST_QA_AND_BUILD_REPORT.md)

## اصل اولویت

ترتیب اجرا بر پایهٔ پایداری Android، درستی موتور فعالیت، حفظ دادهٔ محلی، دسترس‌پذیری و پوشش محتوای قابل‌تأیید است. Backend، Identity، CMS، Parent، Remote Sync و اقتصاد درون‌برنامه‌ای خارج از دامنهٔ فعال MVP هستند.

## فازهای فنی

| فاز | محدوده | خروجی/وضعیت فعلی | Gate باقی‌مانده |
|---|---|---|---|
| M0 | Build Android و ثبات Room | Contracts #1000 PASS؛ Android #1000 job اصلی (JUnit/Lint/Compile/APK/Checksum/Room schema) PASS | Room/Compose/Accessibility instrumentation همان SHA در زمان ممیزی In progress؛ تا PASS نشود Gate کامل نیست |
| M1 | Learning Graph | ۵۲ Skill و ۲۵ Section بارگذاری و اعتبارسنجی می‌شوند؛ چرخهٔ `CNT-006 ↔ NUM-008` عمداً آشکار و بدون rewrite خودکار باقی است | بازبینی و تصمیم متخصص آموزش |
| M2 | Activity Engine | Prompt/Answer contracts، whitelist و evaluatorها فعال‌اند؛ Pilot Pack شامل ۴۱ Activity و ۱۰ Renderer ID فعال است (Registry: ۲۴ ID) | رگرسیون Compose/Emulator برای مسیرهای درست، غلط، نامعتبر، Hint، Retry، Reset و Advance |
| M3 | Local Learning Evidence | Attempt، پاسخ صحیح و Hint به‌عنوان شواهد ثبت می‌شوند؛ Mastery/درصد خودکار تولید نمی‌شود | ممیزی صحت aggregation و حفظ سیاست ADR-007 |
| M3.1 | Learner Learning Trail | وضعیت درس از Completionهای Room مشتق می‌شود؛ مسیر توصیفی است و درس‌ها را قفل نمی‌کند | QA روی دادهٔ واقعی و دستگاه |
| M3.2 | Adaptive Learning Support | پیشنهاد اختیاری محدود بر پایهٔ شواهد چندفعالیتی وجود دارد؛ سختی خودکار و تشخیص قطعی فعال نیست | فقط با شواهد کافی، UX تأییدشده و تصمیم مستقل گسترش یابد |
| M4 | Interaction Persistence | Room v5، Activity Draft و Review history/draft موجودند؛ Migration/SQLite checks در مخزن وجود دارند | Force-stop/process-death و restore واقعی روی دستگاه؛ حفظ تمام تاریخچه |
| M5 | Child UX | صفحات Compose، RTL، کنترل‌های لمس، cueهای دیداری، TTS و Reduce Motion پیاده‌سازی شده‌اند | TalkBack focus، contrast، فونت بزرگ، جهت ریاضی، صوت و اندازه‌های واقعی دستگاه |
| M6 | Grade 1 Content Coverage | Runtime World 1 دارای ۷ درس/۴۱ Activity/۴۹ Stage و ۱۸ Skill دارای Activity Trace است؛ ۱۰ مسیر Native QA صفحات ۸۴–۹۱ خارج از Runtime قرار دارند | ممیزی محتوا، Source Trace صفحه‌ای و تأیید آموزگار برای هر فعالیت |
| M7 | Supervised Pilot | هنوز شروع نشده است | قبولی Gate فنی/آموزشی، رضایت سرپرست و پروتکل مشاهده |

## Gate جاری M0

- [Contracts / repository checks — Run #1000](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48334495739) روی `4b903094`: **PASS**.
- [Android pilot build — Run #1000](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48334495533): job اصلی **PASS**؛ JUnit، Lint، compile Android tests، Debug/Release APK، SHA-256، Artifact upload و Room schema registration موفق‌اند.
- job مستقل `room-instrumentation` در همان Run هنگام ممیزی هنوز **In progress** بود. فقط نتیجهٔ نهایی Emulator می‌تواند Gate را ببندد.
- وضعیت جاری و Next Action در [IMPLEMENTATION.md](../../IMPLEMENTATION.md) مرجع اصلی است؛ این سند فقط مدل فنی M0–M7 را تفصیل می‌دهد.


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
