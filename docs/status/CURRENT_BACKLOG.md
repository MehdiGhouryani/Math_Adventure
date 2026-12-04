# بک‌لاگ جاری و نقشهٔ بستن فازها — Math Adventure v0.37

آخرین ممیزی: ۴ دسامبر ۲۰۲۶  

## به‌روزرسانی ممیزی محتوا — ۴ دسامبر ۲۰۲۶

آخرین گزارش تشخیصی: [WORLD_1_CONTENT_AUDIT_V0.4_FA.md](../curriculum/reports/WORLD_1_CONTENT_AUDIT_V0.4_FA.md)

### اولویت‌های باز جدید

| اولویت | کار | شرط بستن |
|---|---|---|
| P0 | بازطراحی مرزهای `g1-number-build-001`، `g1-compare-sets-001` و `g1-combine-remove-001` | هدف اصلی/فرعی و فعالیت‌های هر مهارت روشن؛ بدون حذف Skill یا شکستن Progress |
| P0 | تفکیک تمرین‌های مستقل از Stage انتقال در combine/remove | فقط فعالیت انتقال‌دهندهٔ همان Skill در learning_transfer؛ تمرین‌های دیگر با شواهد مستقل |
| P1 | طراحی دست‌ورزی واقعی برای Pattern و Story Choice | ساخت/جابه‌جایی/چیدمان قابل مشاهده یا فعالیت فیزیکی مستند؛ نه صرف انتخاب گزینه |
| P1 | تکمیل دو فعالیت مستقل Stage داده در shapes-data | گام‌ها، بازخورد و Evidence هر Activity جدا و واضح |
| P1 | حل چرخهٔ `CNT-006 ↔ NUM-008` | تصمیم متخصص برنامه‌درسی و تست بدون چرخه |
| P2 | تطبیق مستقیم Source Trace با PDF رسمی چاپ جاری و راهنمای معلم | شماره صفحه/بخش و Skill تأییدشده؛ اختلاف‌ها با وضعیت نامشخص باقی نمانند |
| P2 | بازبینی آموزگار و پایلوت کودک | تأیید هدف، دشواری، واژگان، Hint، بازخورد و تجربهٔ بصری |

۱۰ یافتهٔ ممیزی ماشینی (۷ high_review، ۳ review) ثبت شده‌اند؛ صفر خطای Trace ساختاری در ممیز هم‌ترازی به معنی تأیید آموزشی نیست. محتوا Draft باقی می‌ماند.

SHA آخرین کدِ مبنای این ممیزی: `87c5f246295095c57db6435f6fda3ff406df682a`  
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

### وضعیت CI روی کد مبنا — ۴ دسامبر ۲۰۲۶

- آخرین SHA کدِ ممیزی‌شده: `87c5f246295095c57db6435f6fda3ff406df682a` روی `main`.
- [Contracts — Run #47262604336](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47262604336): **PASS**؛ Stage copy، Renderer/promptData، مهارت، ترتیب فعالیت‌ها، ممیزی pedagogical و محدودیت متن کودک موفق شدند.
- [Android — Run #47262604684](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47262604684): JUnit، Lint، Assemble، SHA-256، Artifact upload و Room schema registration **PASS**؛ اجرای Room/Compose/Accessibility instrumentation روی Emulator در حال اجراست.
- [Contracts — Run #47262836331](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47262836331) روی HEAD مستندات `88cf379b`: **PASS**.
- [Android — Run #47262836279](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47262836279) روی HEAD مستندات: JUnit **PASS**؛ Lint/Build در حال اجراست.
- PASS قراردادها به معنی تأیید آموزشی نیست؛ World 1 همچنان Draft است. اجرای Instrumentation روی Emulator هنوز Gate جداگانه دارد.

### تغییرات آخرین برش

- کل ردیف هر درس در نقشهٔ یادگیری اکنون محدودهٔ لمس دارد؛ تست Compose عرض هدف لمس را در ۳۶۰dp و RTL بررسی می‌کند.
- قرارداد ایستای نقشه با رفتار واقعی `clickable` هم‌راستا شد؛ فعال‌بودن مسیر غیرقفل‌دار حفظ شده است.
- دو رابطهٔ معتبر Skill Graph برای `CNT-003` در بخش ۱ و `DAT-002` در بخش ۲ اصلاح شد.
- ممیزی Source Trace پس از این اصلاح، ۱۶ هشدار در ۶ Activity را نشان می‌دهد؛ موارد حل‌نشده در گزارش ممیزی ثبت شده‌اند و بدون تأیید منبع/آموزگار بازنویسی نمی‌شوند.
- ۷ درس، ۴۱ Activity، ۴۹ Stage، شناسه‌ها، Content Release و Room v5 حفظ شده‌اند.

## ۳. دو مسیر فازی که باید همگام بمانند

### مسیر فنی Local-First — M0 تا M7

| فاز | محدوده | وضعیت واقعی | Gate باقی‌مانده |
|---|---|---|---|
| M0 | Build، Toolchain و Room | Contracts #413 و Android Run #412 (JUnit/Lint/Build/APK/Room schema) موفق؛ Run #413 JUnit/Lint موفق | شاهد Instrumentation روی Emulator/دستگاه و تأیید کامل Accessibility |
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

5. استخراج تدریجی مسئولیت‌های `PilotSessionViewModel.kt` (حدود ۸۳۱ خط فعلی) به Coordinator/UseCaseهای کوچک؛ API عمومی و رفتار Session حفظ شود.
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
