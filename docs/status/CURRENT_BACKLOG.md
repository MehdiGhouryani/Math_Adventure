# بک‌لاگ جاری و نقشهٔ بستن فازها — Math Adventure v0.37

آخرین ممیزی: ۳ دسامبر ۲۰۲۶  
SHA آخرین کدِ مبنای این ممیزی: `cdacb951ad9e8e63a2b3d781befb28ea07d1e085`  
شاخهٔ هدف: `main`

این سند مرجع اولویت و ترتیب اجرای کارهای باز است. هدف، زیادکردن قابلیت‌ها نیست؛ هدف، بستن گیت‌ها، رفع بدهی فنیِ قابل‌اندازه‌گیری و تکمیل محتوای قابل‌تأیید است.

## ۱. مرجع هر نوع وضعیت

| سند | مسئولیت |
|---|---|
| `CURRENT_BACKLOG.md` | اولویت کارهای باز و ترتیب اجرا |
| `PROJECT_STATE.md` | وضعیت واقعی محصول، تصمیم‌ها و تاریخچه |
| `LATEST_QA_AND_BUILD_REPORT.md` | شواهد تست و CI به تفکیک SHA |
| `LOCAL_FIRST_ROADMAP.md` | فازهای فنی Local-First از M0 تا M7 |
| `GRADE1_EXECUTION_ROADMAP_V0.1_FA.md` | فازهای تولید محتوای پایهٔ اول از ۰ تا ۸ |
| `docs/curriculum/production/backlog/` | وضعیت جزئی بخش‌ها، مهارت‌ها و authoring |
| `ENGAGEMENT_BACKLOG_V0.1_FA.csv` | زیر‌بک‌لاگ قابلیت‌های Engagement |
| `IMPLEMENTATION_BACKLOG.csv` | کاتالوگ تفصیلی نیازمندی‌های تاریخی/فنی؛ وضعیت روز را فقط با این فایل تعیین نکنید |
| `TEST_MATRIX.csv` | سناریوهای آزمون و آخرین شاهد اجرایی |

پیاده‌سازی، اجرای تست، تأیید آموزشی و آمادگی انتشار چهار وضعیت جدا هستند.

## ۲. خط مبنای فعلی

| مورد | وضعیت |
|---|---|
| Android source | `0.37.0` |
| Content Release فعال | `world-1-0.37.0-draft-001` |
| Room | v5؛ بدون Migration در چرخهٔ Engagement اخیر |
| World 1 | ۷ درس، ۴۱ Activity، ۴۹ Stage؛ کل محتوا هنوز Draft و نیازمند بازبینی آموزشی |
| Skill Graph | ۵۲ Skill ID و ۲۵ Section؛ چرخهٔ منبعی `CNT-006 ↔ NUM-008` عمداً برای متخصص حفظ شده |
| World 2 | بسته‌های Candidate برای بخش‌های ۶ تا ۱۰ وجود دارند؛ هیچ‌کدام وارد Runtime v0.37 نشده‌اند |
| شاخه | فقط `main` |

### وضعیت CI روی کد مبنا

- Contracts / repository checks: [Run 47108073332 — PASS](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47108073332).
- Android pilot build: [Run 47108073254](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47108073254).
- Job اصلی Android شامل JUnit، Lint، Compile/Assemble تست‌ها و ساخت Debug/Release APK با موفقیت تمام شده است.
- در آخرین بررسی، Job مستقل `room-instrumentation` هنوز در حال اجرای مجموعهٔ Room/Compose/Accessibility روی Emulator بود؛ بنابراین PASS کامل Android workflow و تأیید نهایی ENG-006/007 هنوز ثبت نمی‌شود.

## ۳. دو مسیر فازی که باید همگام بمانند

### مسیر فنی Local-First — M0 تا M7

| فاز | محدوده | وضعیت واقعی | Gate باقی‌مانده |
|---|---|---|---|
| M0 | Build، Toolchain و Room | Build/JUnit/Lint موفق؛ Emulator در انتظار نتیجه | موفقیت کامل Instrumentation روی همان SHA |
| M1 | Learning Graph | پیاده‌سازی شده؛ چرخهٔ منبعی حفظ شده | بازبینی متخصص و تصمیم مستند، بدون اصلاح خودکار |
| M2 | Activity Engine و Rendererها | هستهٔ Domain/Renderer/Validator پیاده‌سازی شده | اجرای کامل تست‌های Compose/Room و رگرسیون روی Emulator |
| M3 | Local Learning Evidence | شواهد تلاش و پاسخ از Mastery جدا شده | حفظ سیاست بدون درصد/تسلط خودکار |
| M3.1 | Learning Trail | وضعیت درس‌ها از Completion محلی مشتق می‌شود؛ درس‌ها قفل نمی‌شوند | QA دستگاهی و همگامی گزارش با دادهٔ واقعی |
| M3.2 | Adaptive Support | فقط پیشنهاد محدود و اختیاری در Domain؛ سختی خودکار فعال نیست | شواهد چندفعالیتی و بازبینی UX قبل از هر توسعه |
| M4 | Interaction Persistence | Room v5 و Draftهای تعاملی/Review موجودند | Force-stop/process-death واقعی و بازیابی داده روی دستگاه |
| M5 | Child UX و Accessibility | UI بومی، RTL، کنترل‌های لمسی و تست‌های خودکار موجودند | TalkBack focus، contrast، فونت بزرگ، Reduce Motion و TTS روی دستگاه |
| M6 | Grade 1 Content Coverage | ۴۱ Activity/۴۹ Stage Draft؛ ۱۸ از ۵۲ Skill دارای Activity Draft | بازبینی تمام محتوا، Source Trace و تأیید آموزگار |
| M7 | Supervised Pilot | شروع نشده | Gate آموزشی/فنی، رضایت سرپرست و پروتکل مشاهده |

### مسیر محتوای پایهٔ اول — فاز ۰ تا ۸

| فاز | محدوده | وضعیت واقعی |
|---|---|---|
| ۰ | تثبیت ورودی‌ها و baseline | انجام شده؛ چاپ/راهنمای تدریس کامل و تأیید متخصص هنوز محدودیت بیرونی است |
| ۱ | طراحی Vertical Slice درس شمارش | طراحی هفت‌مرحله‌ای و ساختارهای اصلی در مخزن وجود دارند؛ وضعیت Draft حفظ شود |
| ۲ | پیاده‌سازی Android و QA درس مرجع | پیاده‌سازی بومی گسترده انجام شده؛ گیت Emulator و QA دستگاهی باید بسته شود |
| ۳ | بازبینی آموزشی و پایلوت | باز؛ نیازمند آموزگار/متخصص و آزمون کنترل‌شده |
| ۴ | تکمیل World 1 / بخش‌های ۱ تا ۵ | Pack فعلی ۷ درس/۴۱ فعالیت/۴۹ Stage دارد؛ پذیرش آموزشی هنوز انجام نشده |
| ۵ | World 2 / بخش‌های ۶ تا ۱۰ | Candidateهای Draft برای هر پنج بخش ثبت شده‌اند؛ خارج از Runtime و نیازمند Trace/تأیید |
| ۶ | World 3 / بخش‌های ۱۱ تا ۱۵ | شروع نشده؛ وابسته به Gateهای قبلی |
| ۷ | World 4 / بخش‌های ۱۶ تا ۲۰ | شروع نشده؛ وابسته به Gateهای قبلی |
| ۸ | World 5 / بخش‌های ۲۱ تا ۲۵ | شروع نشده؛ وابسته به Gateهای قبلی |

## ۴. اولویت اجرای بعدی

### P0 — بستن گیت پایداری

1. **تکمیل Android Emulator CI روی کد مبنا.** اگر شکست وجود داشت، علت را اصلاح کن؛ Assertion یا پوشش تست را برای سبزشدن حذف/تضعیف نکن.
2. **همگام‌سازی Test Matrix و QA report با نتیجهٔ همان SHA.** تستی که فقط در سورس وجود دارد، اجراشده محسوب نمی‌شود.
3. **بستن QA دستگاهی پایه:** RTL focus، TalkBack، عرض‌های 360/412dp، Font Scale=1.5، contrast، Reduce Motion، TTS و قطع/نبود موتور صوت.
4. **تأیید پایداری داده:** force-stop/process-death، بازیابی Draft، Resume نشست و حفظ Attempt/Completion؛ Room v5 بدون Migration غیرضروری.

### P1 — مرتب‌سازی معماری و تکمیل تجربهٔ موجود

5. استخراج تدریجی مسئولیت‌های `PilotSessionViewModel.kt` (حدود ۷۷۹ خط در baseline) به Coordinator/UseCaseهای کوچک؛ API عمومی و رفتار Session حفظ شود.
6. تفکیک `PilotProgressRepository.kt` (حدود ۶۹۶ خط در baseline) به عملیات Session، Review و Evidence؛ `database.withTransaction` و مرز IO حفظ شوند.
7. ممیزی Compose Stability، کلیدهای Lazy list، derived state و recomposition؛ فقط با اندازه‌گیری و تست تغییر اعمال شود.
8. تکمیل ENG-006/007 پس از نتیجهٔ Emulator: بازخورد کودک‌محور و نشان‌های نقشه، بدون جریمه، قفل درس یا ادعای Mastery.

### P2 — محتوا و انتشار کنترل‌شده

9. ممیزی آموزشی ۴۱ Activity و ۴۹ Stage با ثبت جداگانهٔ Source Trace، صحت سؤال/جواب، Hint، Feedback و Asset.
10. تطبیق اختلاف‌های Section membership در `PRO-002`، `GEO-004`، `CNT-001` و `MEA-002` فقط با سند منبع و نظر متخصص.
11. ادامهٔ World 2 فقط در Candidate/Draft تا دریافت منبع چاپ مشخص و بازبینی آموزگار؛ هیچ Candidate به Pack فعال اضافه نشود.
12. Release checklist، signing، privacy، backup/restore، rollback و پایلوت کودک بعد از تأییدهای محصول/آموزش/فنی/حقوقی.

## ۵. Definition of Done برای هر کار

- مسئله و محدودهٔ تغییر روشن باشد؛ فایل نامرتبط یا قابلیت تکراری اضافه نشود.
- تست Domain/Unit، Contract و Compose/Instrumentation متناسب با تغییر تعریف شود.
- CI روی SHA نهایی سبز شود؛ نتیجهٔ SHA قبلی جایگزین نیست.
- RTL، TalkBack، حداقل اندازهٔ لمس و Reduce Motion بررسی شود.
- هیچ Retry، پاسخ اشتباه یا Hint باعث کسر پاداش نشود.
- Completion از Mastery جدا بماند؛ محتوای Draft به Released ارتقا پیدا نکند.
- هر تغییر داده با Room schema، migration، preservation و test همراه باشد.
- گزارش نهایی شامل SHA، فایل‌ها، تست‌های واقعاً اجراشده، نتیجه و محدودیت‌های باقی‌مانده باشد.

## ۶. موارد خارج از دامنهٔ فعال

Backend، Auth/OTP، حساب والد، CMS، Remote Sync، PostgreSQL، فروشگاه/سکه، Streak روزانه، Leaderboard، گزارش والد و سختی تطبیقی خودکار تا تصویب ADR/نیاز محصولی مستقل Deferred باقی می‌مانند.
