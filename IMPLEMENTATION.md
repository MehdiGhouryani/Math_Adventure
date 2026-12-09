# Math Adventure — Implementation Control Center

> **مرجع واحد برای ادامهٔ توسعه، وضعیت واقعی، اولویت‌ها و گزارش تحویل**
>
> آخرین ممیزی: ۹ دسامبر ۲۰۲۶  
> کد مبنای ممیزی: `4b9030949169d6b204cf52fde7f2423c31fbdb1e`  
> شاخهٔ توسعه: `main` — تغییرات مستقیم روی همین شاخه؛ بدون branch/PR مگر با تصمیم صریح مالک پروژه.

این فایل مرجع اجرایی روزانه است. برای دانستن «الان کجاییم؟»، «چه چیزی مهم‌تر است؟»، «چه چیزی ممنوع است؟» و «کار بعدی چیست؟» ابتدا همین فایل را بخوان. اسناد فنی/آموزشی پایین‌دست جزئیات تخصصی را نگه می‌دارند؛ وضعیت جاری و اولویت اجرا را از این فایل بگیر.

---

## 1. هدف و محدوده

تکمیل تجربهٔ بومی، آفلاین و کودک‌محور آموزش ریاضی پایهٔ اول بر اساس منبع رسمی C105، چاپ شانزدهم ۱۴۰۵:

- ۵ جهان، ۲۵ بخش و ۵۲ مهارت رسمی.
- هر درس با مسیر آموزشی هفت‌مرحله‌ای، Activityهای سنجش‌پذیر و شواهد یادگیری مستقل.
- کیفیت Native Android، پایداری دادهٔ محلی، RTL، دسترس‌پذیری و محتوای قابل‌ردیابی.
- محتوای تألیفی محصول باید از بازتولید عین صفحهٔ کتاب جدا باشد؛ PDF و تصاویر کتاب وارد Git یا Android assets نمی‌شوند.

**شرط انتشار:** موفقیت فنی به‌تنهایی مجوز آموزشی/انتشار نیست. هیچ Candidate تا بسته‌شدن Source Trace صفحه‌ای، بازبینی PDF رسمی و تأیید آموزگار از Draft به محتوای Approved/Released ارتقا پیدا نمی‌کند.

## 2. خط مبنای واقعی در زمان ممیزی

| حوزه | وضعیت تأییدشده |
|---|---|
| Android | Kotlin + Jetpack Compose، اپ بومی |
| داده | SQLite از طریق Room، Schema v5 |
| شبکه و هویت | Backend، PostgreSQL، حساب والد/کودک، OTP/JWT، Sync و Analytics در MVP فعال نیستند |
| Pilot Pack فعال | `world-1-0.37.0-draft-001` |
| محتوای فعال Runtime | ۷ درس، ۴۱ Activity، ۴۹ Stage، ۱۸ Skill دارای Activity Trace |
| دامنهٔ نقشهٔ برنامه | ۵۲ Skill و ۲۵ Section در Skill Graph/Curriculum Map |
| Renderer | ۱۰ نوع Renderer در Pilot Pack فعلی؛ Registry در کد ۲۴ شناسهٔ Renderer را whitelist می‌کند |
| وضعیت آموزش | محتوای Pilot و Candidateهای جدید Draft؛ تأییدشده/Released آموزشی صفر |
| منبع رسمی | `aval-riazi-1405.pdf`، چاپ ۱۶؛ SHA-256 ثبت‌شده: `16e8b9fb0fa7d9ccf461aadc4b14963e8ef1a20c1f8596222675a6ab56c6d2f3` |
| گراف پیش‌نیاز | چرخهٔ منبعی `MA-G1-CNT-006 ↔ MA-G1-NUM-008` عمداً حذف یا اصلاح خودکار نمی‌شود |

**مرز ثابت:** Pilot Pack فعال، ترتیب و شناسه‌های ۴۱ Activity، Release v0.37، Session/Progress/Resume و Room v5 بدون ADR و برنامهٔ مهاجرت مستقل تغییر نمی‌کنند.

## 3. وضعیت CI — آخرین شاهد واقعی

کد مبنا: `4b9030949169d6b204cf52fde7f2423c31fbdb1e`

| بررسی | نتیجه | شاهد |
|---|---|---|
| Contracts / repository checks | **PASS** | [Run #1000](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48334495739) |
| Android main job | **PASS** | [Android Run #1000](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48334495533) |
| Room/Compose/Accessibility instrumentation روی Emulator | در زمان ممیزی **In progress** | همان Android Run #1000، job مستقل `room-instrumentation` |

Android main job روی همین SHA شامل JUnit، Android Lint، کامپایل تست‌های Android، ساخت Debug و minified unsigned Release APK، تولید SHA-256، بارگذاری Artifact و ثبت Room schema با KSP بوده و موفق شده است. **تا PASS شدن job جداگانهٔ Emulator، کل Android workflow را سبز/کامل اعلام نکن.**

## 4. پیاده‌سازی‌های Native QA فعلی

صفحات ۸۴ تا ۹۱ در مجموع **۱۰ مسیر QA بومی** دارند: ۹ مسیر با Activity Candidate و یک مسیر فیزیکی بدون Activity دیجیتال. این‌ها به‌هیچ‌وجه Runtime یا محتوای Released نیستند.

| صفحه | مسیر QA | مرز اصلی |
|---:|---|---|
| ۸۴ | مقایسهٔ ستون‌ها؛ اندازه‌گیری طول با واحد غیرمعیار | دو هدف مستقل CMP-001 و MEA-002 |
| ۸۶ | جمع با دو دست | مدل دیداری پیش از + و = |
| ۸۷ | جمع با چوب‌خط | یک چوب‌خط مشترک برای مجموع؛ دست‌ورزی NUM-007 از امتیاز دیجیتال جدا |
| ۸۸ | جمع ده‌خانه‌ای | استفاده از برد موجود؛ بدون آموزش ارزش مکانی دهگان/یکان |
| ۸۹ | تقارن عمودی؛ جدول جادویی | دو درس/مهارت مستقل؛ ادغام نشوند |
| ۹۰ | ترکیب‌های عددی ۷ تا ۱۰؛ الگوی شبکه‌ای سبز | دو درس مستقل؛ هرکدام چهار Activity Candidate |
| ۹۱ | کار با خط‌کش واقعی | هفت Stage فیزیکی؛ چک‌لیست کیفی آموزگار؛ بدون Activity، Attempt یا امتیاز دیجیتال |

برای همهٔ این مسیرها: Routeها QA داخلی‌اند؛ Candidate/StageMapها Draft هستند؛ هیچ‌کدام نباید Home/Pilot Pack فعال را تغییر دهند یا در Room، Progress، Resume یا Skill Mastery داده بنویسند. بازبینی تصویری مستقیم PDF چاپ ۱۴۰۵ و تأیید آموزگار هنوز گیت باز است.

### کارهای بعدی محتوای World 3

- **صفحات ۹۳ و ۹۴:** Candidate، StageMap و Validator پایه از قبل در مخزن موجودند؛ اما در کد مبنای بالا، Native Compose preview آن‌ها هنوز پیاده‌سازی/ثبت نشده است. صفحهٔ ۹۳ تفریق با انگشت و معرفی تدریجی نماد −/= است. صفحهٔ ۹۴ داستان مستقل سه قاب «بودند، رفتند، ماندند» است. این دو هدف را در یک درس یا Evidence ادغام نکن.
- **صفحات ۹۵ تا ۹۸:** Candidate/StageMapهای Section 14 موجودند؛ ابتدا منبع و مرز Physical-only را بررسی کن، سپس Native QA لازم را طراحی کن.
- **Section 15، صفحات ۹۹ تا ۱۰۵:** برنامه و Draftهای محتوایی موجودند؛ نسبت‌دادن فعالیت به صفحهٔ خاص تا بازبینی بصری PDF قطعی نیست.

## 5. تصمیم‌ها و خط قرمزهای حیاتی

1. **Local-first:** هیچ Backend، PostgreSQL، CMS، OTP/JWT، هویت کودک/والد، Sync یا Analytics ابری بدون تصمیم محصول و ADR جدید وارد MVP نشود.
2. **Room v5:** تغییر Schema/Migration فقط با ضرورت روشن، ADR، fixture واقعی و تست Preservation؛ هیچ حذف یا rewrite دادهٔ قبلی مجاز نیست.
3. **Immutable release:** تغییر Prompt، Answer، Renderer، ترتیب یا شناسهٔ محتوا در Release منتشرشده، نیازمند Content Release جدید است. Prefix canonical فعلی ۴۱ Activity و Resume/Attempt/Completion/Draft/Review باید حفظ شود.
4. **Draft isolation:** Candidate و QA preview به Pilot Pack، Home، Review Library یا Skill Evidence فعال راه پیدا نکند. Previewهای فیزیکی هیچ Attempt دیجیتال تولید نکنند.
5. **Evidence ≠ Mastery:** Attempt، پاسخ درست/نادرست، فعالیت دیده‌شده و Hint شواهد خام هستند؛ درصد تسلط، تشخیص قطعی کودک، قفل سطح یا برچسب Mastery خودکار نساز.
6. **Skill Graph:** چرخهٔ CNT-006/NUM-008 و اختلاف‌های Curriculum Map/Skill Graph را خودکار اصلاح نکن؛ تصمیم با متخصص آموزش است.
7. **Source trace:** هویت PDF و SHA به‌تنهایی تأیید محتوای یک Activity نیست. چاپ، شماره صفحه، Page Locator، هدف آموزشی، Skill و caveatهای هر Candidate باید مستقل باشند.
8. **Physical vs digital:** ابزار فیزیکی مانند خط‌کش، قیچی، مهره و انگشت با شبیه‌سازی Tap جایگزین نشود. اگر سنجش دیجیتال معادل معتبر ندارد، برش Physical-only باقی بماند.
9. **Child privacy:** دادهٔ هویتی، مکان، مخاطبین، تصویر، صدای ضبط‌شده یا تاریخ تولد دقیق جمع‌آوری نشود. هر گسترش نیازمند threat model و retention/deletion policy است.
10. **Accessibility:** RTL، ترتیب صحیح عبارت ریاضی، TalkBack semantics، target حداقل ۴۸dp، فونت بزرگ، عرض ۳۲۰dp به بالا، Reduce Motion و مسیر بدون Drag اجباری باید آزموده شوند.
11. **Fail closed:** Renderer/interaction ناشناخته یا Candidate نامعتبر باید رد شود؛ هیچ fallback مبهمی پاسخ یا Progress را ثبت نکند.
12. **Git workflow:** توسعهٔ عادی مستقیم روی `main` و commitهای کوچک، قابل‌بررسی و دارای پیام روشن. SHA و Runهای CI را ثبت کن؛ از ادعای PASS بدون شاهد همان SHA خودداری کن.

## 6. ریسک‌ها و Gateهای باز

| اولویت | ریسک/مانع | شرط بستن |
|---|---|---|
| P0 | نتیجهٔ Room/Compose/Accessibility instrumentation در Run #1000 | نتیجهٔ نهایی job Emulator، گزارش تست و SHA دقیق ثبت شود |
| P0 | Source Trace صفحه‌ای و تأیید آموزشی Draftها | مشاهدهٔ مستقیم صفحهٔ PDF چاپ ۱۴۰۵، ثبت Page Locator و تأیید آموزگار |
| P0 | حفاظت Release/Room | هیچ Candidate وارد Pack v0.37 نشود؛ Migration و Progress بدون تست دست‌کاری نشوند |
| P1 | چرخهٔ CNT-006/NUM-008 | تصمیم مکتوب متخصص آموزش؛ تا آن زمان هشدار حفظ شود |
| P1 | QA واقعی دسترس‌پذیری | TalkBack، RTL، فونت ۱٫۳/۲، دستگاه‌های واقعی و اندازه‌های مختلف ثبت شوند |
| P1 | پوشش ۵۲ مهارت / ۲۵ بخش | Crosswalk و Source Trace هر Activity؛ شکاف‌ها به‌صورت صریح باز بمانند |
| P1 | کیفیت ابزار تولید محتوا و صوت | ابزار محلی مطابق ADR-020؛ بدون افزودن CMS یا سرویس ابری |

## 7. ترتیب اجرایی بعدی

1. نتیجهٔ نهایی Android #1000 را دریافت و فقط خطاهای واقعی همان SHA را رفع کن.
2. صفحات ۹۳ و ۹۴ را به دو Native QA preview مستقل وصل کن؛ بردهای موجود را reuse کن، نماد −/= را مرحله‌ای معرفی کن و تست‌های Compose/Validator/Runtime isolation را اضافه کن.
3. صفحات ۹۵ تا ۹۸ را بر اساس ترتیب منبع بررسی کن؛ بخش‌های Physical-only را با Activity دیجیتال جعلی پر نکن.
4. بازبینی تصویری منبع، Skill Trace و تأیید آموزگار را برای هر Slice جدا ثبت کن.
5. پس از پوشش محتوایی و Gateهای آموزشی، طرح Release مستقل بعد از v0.37 را بررسی کن؛ پیش از آن Pilot Pack فعال را تغییر نده.
6. QA دستگاهی Room/Resume، TalkBack، RTL و Font Scale را اجرا و نتیجه را در گزارش QA با SHA ثبت کن.
7. پس از بستن Gateهای فنی و آموزشی، پایلوت کنترل‌شده با رضایت سرپرست و پروتکل مشاهده برنامه‌ریزی شود.

## 8. شیوهٔ اجرای هر مأموریت

برای هر تغییر، همین توالی را رعایت کن:

1. خواندن این فایل و وضعیت HEAD/CI؛ یافتن قرارداد، مرجع و فایل‌های مرتبط.
2. تعریف دامنه و معیار پذیرش؛ بررسی اینکه آیا رفتار قبلی، Release یا دادهٔ کاربر تحت تأثیر است.
3. کوچک‌ترین پیاده‌سازی قابل‌تست؛ reuse برد/Renderer موجود قبل از ساخت نوع تازه.
4. اصلاح Candidate/StageMap/Source Trace، تست و Validator در همان تغییر.
5. اجرای Contracts، JUnit، Lint، Build و Emulator متناسب با تغییر.
6. بررسی diff و جست‌وجوی Runtime leakage/دادهٔ ناخواسته.
7. ثبت commit SHA، Run ID، PASS/FAIL واقعی، گیت‌های باز و یک Next Action در بخش ۹.

## 9. گزارش تغییرات و تحویل بین گفتگوها

| تاریخ | تغییر/تصمیم | شاهد | وضعیت |
|---|---|---|---|
| 2026-12-09 | ممیزی وضعیت مخزن و تثبیت این Control Center؛ مرزهای Release، Room، Privacy و Draft isolation مستند شدند | HEAD ممیزی: `4b903094`; Contracts #1000 PASS؛ Android main job #1000 PASS؛ Emulator job در زمان ثبت In progress | ادامه با بستن Emulator و سپس Native QA صفحات ۹۳/۹۴ |

**قانون نگهداری:** هر تغییر مهم باید در همین فایل ثبت شود. فایل‌های `PROJECT_STATE.md` و `LATEST_QA_AND_BUILD_REPORT.md` فقط snapshot/شواهد تکمیلی‌اند؛ `CURRENT_BACKLOG.md` فایل راهنمای سازگاری به همین مرجع است. فهرست‌های CSV مفصل یا گزارش‌های قدیمی، وضعیت جاری یا اولویت نهایی را تعیین نمی‌کنند.

## 10. مراجع تخصصی

- معماری جاری و لایه‌ها: `docs/architecture/MA-05-Local-First-Architecture-FA-v0.1.md`
- تصمیم‌های معماری: `docs/architecture/adr/ADR_REGISTER_FA.md`
- گیت‌های فنی M0–M7: `docs/architecture/implementation/LOCAL_FIRST_ROADMAP.md`
- ماتریس تست: `docs/architecture/implementation/quality/TEST_MATRIX.csv`
- آمادگی تکمیل پایه اول: `docs/curriculum/production/GRADE1_COMPLETION_READINESS_V0.4_FA.md`
- برنامهٔ اجرایی World 3: `docs/curriculum/production/WORLD_3_EXECUTION_PLAN_V0.1_FA.md`
- منبع، چاپ و Page Locator: `docs/product/MA-02-Source-Coverage-Register-FA-v0.4.md` و `docs/product/references/SOURCE_REGISTER_FA.md`
- قرارداد Activity/StageMap: `contracts/activity.schema.json` و `contracts/lesson-stage-map.schema.json`
- Pilot Pack تنها: `android/app/src/main/assets/pilot_pack_01.sample.json`
