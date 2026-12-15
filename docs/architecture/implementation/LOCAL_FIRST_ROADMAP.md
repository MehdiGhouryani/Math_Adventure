# نقشهٔ راه فنی — Local-First MVP v0.37

**آخرین بازبینی:** ۱۵ دسامبر ۲۰۲۶  
**مبنای کد محصول:** `main` · `aa75c20cb0a4ebc6dabfa722d3fd487315de86a2`  
**وضعیت جاری و Next Action:** [IMPLEMENTATION.md](../../../IMPLEMENTATION.md)  
**ماتریس سناریوهای تست:** [TEST_MATRIX.csv](quality/TEST_MATRIX.csv)

این سند نقشهٔ فازها و Gateهای فنی است؛ مرجع وضعیت روزانه، اولویت و اقدام بعدی فقط `IMPLEMENTATION.md` است.

## اصل اولویت

ترتیب اجرا بر پایهٔ پایداری Android، درستی موتور فعالیت، حفظ دادهٔ محلی، دسترس‌پذیری و پوشش محتوای قابل‌تأیید است. Backend، Identity، CMS، Parent، Remote Sync و اقتصاد درون‌برنامه‌ای خارج از دامنهٔ MVP فعال‌اند.

## فازها و Gateها

| فاز | محدوده | وضعیت مستند | Gate باقی‌مانده |
|---|---|---|---|
| M0 | Build Android و ثبات Room | Android job شامل Domain JUnit، Lint، compile تست‌ها، APK و Room schema در Run #49021942354 موفق شد؛ Emulator همان SHA، ۲۱۹ تست را با ۶ شکست به پایان رساند. | رفع ۶ شکست و اجرای موفق Emulator روی SHA جدید؛ تا آن زمان Gate بسته نیست. |
| M1 | Learning Graph | ۵۲ Skill و ۲۵ Section بارگذاری و اعتبارسنجی می‌شوند؛ چرخهٔ `CNT-006 ↔ NUM-008` آشکار است و rewrite خودکار ندارد. | بازبینی و تصمیم متخصص آموزش. |
| M2 | Activity Engine | Prompt/Answer contracts، whitelist و evaluatorها فعال‌اند؛ Pilot شامل ۴۱ Activity و ۱۰ نوع Renderer فعال است؛ Registry از ۲۴ تعریف پشتیبانی می‌کند. | رگرسیون Compose/Emulator برای مسیرهای درست، غلط، نامعتبر، Hint، Retry، Reset و Advance. |
| M3 | Local Learning Evidence | Attempt، صحت پاسخ و Hint به‌عنوان شواهد ثبت می‌شوند؛ Mastery یا درصد خودکار تولید نمی‌شود. | ممیزی aggregation و حفظ سیاست ADR-007. |
| M3.1 | Learner Learning Trail | وضعیت درس از Completionهای Room مشتق می‌شود؛ مسیر توصیفی است و درس‌ها را قفل نمی‌کند. | QA روی دادهٔ واقعی و دستگاه. |
| M3.2 | Adaptive Learning Support | پیشنهاد اختیاری محدود بر پایهٔ شواهد چندفعالیتی وجود دارد؛ سختی خودکار و تشخیص قطعی فعال نیست. | گسترش فقط با شواهد کافی، UX تأییدشده و تصمیم مستقل. |
| M4 | Interaction Persistence | Room v5، Activity Draft و Review history/draft وجود دارند؛ Migration و SQLite checks در مخزن هستند. | Force-stop/process-death و restore واقعی روی دستگاه؛ حفظ تاریخچه. |
| M5 | Child UX | Compose، RTL، کنترل‌های لمس، cueهای دیداری، TTS و Reduce Motion پیاده‌سازی شده‌اند. | TalkBack focus، contrast، فونت بزرگ، جهت ریاضی، صوت و اندازه‌های واقعی دستگاه. |
| M6 | Grade 1 Content Coverage | Runtime World 1 شامل ۷ درس، ۴۱ Activity، ۴۹ Stage و ۱۸ Skill دارای Activity Trace است؛ Candidateها خارج از Runtime هستند. | Source Trace صفحه‌ای و تأیید آموزگار برای هر فعالیت. |
| M7 | Supervised Pilot | آغاز نشده است. | عبور Gateهای فنی/آموزشی، رضایت سرپرست و پروتکل مشاهده. |

## Gate جاری M0

- [Android / Emulator Run #49021942354](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49021942354) روی `aa75c20`.
- Android job: **PASS** — Domain JUnit، Lint، compile تست‌های Android، Debug/unsigned Release APK و ثبت Room schema.
- Emulator job: **FAIL** — ۲۱۹ تست اجرا شد؛ ۶ شکست ثبت شد:
  - ۲ شکست از نوع assertion/scroll در مسیر UI و semantics.
  - ۴ شکست در قابل‌مشاهده‌بودن خانه‌های برد تقارن در تست‌های Compose.
- این نتایج فقط خط مبنای همان SHA هستند؛ هیچ‌یک از شکست‌ها در شاخهٔ آماده‌سازی AI رفع نشده‌اند.
- Contracts CI و Static validators جایگزین Android Emulator و QA دستگاهی نیستند.

## کارهای ممنوع تا عبور Gateها

- تغییر Room schema یا Migration بدون ضرورت، ADR، fixture واقعی و تست preservation ممنوع است.
- تغییر شناسه یا ترتیب Activity بدون برنامهٔ حفظ Attempt/Completion/Evidence ممنوع است.
- افزودن Backend، حساب، همگام‌سازی، CMS یا تحلیل ابری بدون تصمیم محصول/ADR ممنوع است.
- تبدیل Completion/ستاره/نشان به ادعای Mastery یا درصد تسلط ممنوع است.
- افزودن محتوای Candidate به Runtime پیش از Source Trace و تأیید آموزگار ممنوع است.

## ترتیب اجرایی پیشنهادی

1. خطاهای ۶گانهٔ Emulator را در تست و UI ریشه‌یابی و اصلاح کن؛ تست را صرفاً برای سبزشدن حذف یا تضعیف نکن.
2. پس از اصلاح، با اجازهٔ مالک اجرای دستی Emulator را روی SHA جدید انجام بده و نتیجه را در Test Matrix ثبت کن.
3. TalkBack، Switch Access، کنتراست، فونت بزرگ و بازیابی پس از Force Stop را روی دستگاه بررسی کن.
4. ممیزی منبع و تأیید آموزشی World 1 را پیش از گسترش Runtime کامل کن.
5. پس از عبور Gateهای فنی و آموزشی، پایلوت کنترل‌شدهٔ M7 را برنامه‌ریزی کن.

## وابستگی‌های خارج از MVP

Parent account/OTP/JWT، PostgreSQL/NestJS، CMS، Outbox/WorkManager، همگام‌سازی دستگاه‌ها، تحلیل ابری، Streak، Wallet/Store و Adaptive Difficulty خودکار فعال نیستند.
