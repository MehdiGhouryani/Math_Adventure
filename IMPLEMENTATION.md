# Math Adventure — Implementation Control Center

> **مرجع واحد برای ادامهٔ توسعه، وضعیت واقعی، اولویت‌ها و گزارش تحویل**
>
> آخرین ممیزی وضعیت مخزن: ۱۰ دسامبر ۲۰۲۶  
> آخرین commit کد/تست: `d09b20bce2ed32a363490f64423c5208fcad839a` (تست Home در ۳۲۰dp/RTL/Font Scale=2 و حذف ستارهٔ تزئینی از semantics؛ بدون تغییر Pilot/Runtime)  
> HEAD شاخهٔ `main`: `d09b20bce2ed32a363490f64423c5208fcad839a` (تغییر فنی UI و تست؛ CI در حال اجرا)  
> خط مبنای Pilot/Runtime: `957b9ff39e7220f0b46dae9c220e9ee1636c0f0a`  
> شاخهٔ توسعه: `main` — تغییرات مستقیم روی همین شاخه؛ بدون branch/PR مگر با تصمیم صریح مالک پروژه.

این فایل مرجع اجرایی روزانه است. برای دانستن «الان کجاییم؟»، «چه چیزی مهم‌تر است؟»، «چه چیزی ممنوع است؟» و «کار بعدی چیست؟» ابتدا همین فایل را بخوان. اسناد فنی/آموزشی پایین‌دست جزئیات تخصصی را نگه می‌دارند؛ وضعیت جاری و اولویت اجرا را از این فایل بگیر.

**یادداشت وضعیت:** بخش‌های ۱۰ تا ۱۴ سوابق مرحله‌ای‌اند؛ برای وضعیت جاری و ترتیب اقدام، بخش ۱۵ را مرجع بگیر. نتیجهٔ CI را فقط به SHA دقیق همان Run نسبت بده.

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

## 3. وضعیت CI — snapshot ۱۰ دسامبر ۲۰۲۶

**HEAD فعلی:** `d09b20bce2ed32a363490f64423c5208fcad839a`. این commit ستارهٔ تزئینی Home را از semantics صفحه‌خوان حذف می‌کند و تست دسترس‌پذیری عرض ۳۲۰dp را نگه می‌دارد؛ Pilot Pack، Activityها، Room و رفتار پیشرفت تغییر نکرده‌اند.

| SHA اجرا | بررسی | وضعیت و شاهد |
|---|---|---|
| `d09b20bce2ed32a363490f64423c5208fcad839a` | Android pilot build | **In progress**؛ [Run 48417346430](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48417346430) |
| `d09b20bce2ed32a363490f64423c5208fcad839a` | Contracts / repository checks | **In progress**؛ [Run 48417346359](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48417346359) |
| `31e893ed678fa0699d62516f4265adee85da2136` | Contracts / repository checks | **PASS**؛ شامل guard دقیق ۱۹۴ تست و کنترل Section16؛ [Run 48417010968](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48417010968) |
| `31e893ed678fa0699d62516f4265adee85da2136` | Android main job | Regression tests، lint، کامپایل AndroidTest و Assemble موفق؛ KSP/Room snapshot در حال اجرا در آخرین بررسی؛ [Run 48417010913](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48417010913) |
| `52083a6048b0fbee0ebd8b5ec5ee30d98d209068` | Contracts / Android main | **PASS**؛ آن SHA هنوز suite ۱۹۳‌تایی داشت؛ [Contracts 48415144308](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48415144308)، [Android 48415144377](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48415144377) |

### تغییر تعداد تست‌ها

- SHAهای قبل از `31e893e...` مجموعهٔ instrumentation را دقیقاً روی **۱۹۳ تست** قفل می‌کردند.
- از SHA `31e893e...` به بعد، تست Compose جدید Home در عرض ۳۲۰dp، RTL و Font Scale=2 اضافه شد و Runner دقیقاً **۱۹۴ تست** را مطالبه می‌کند. این تست دکمهٔ شروع، نقشهٔ یادگیری، انتخاب تمرین و حداقل ارتفاع ۴۸dp دو هدف ناوبری را بررسی می‌کند.
- SHA `d09b20b...` همان تست را گسترش می‌دهد تا ستارهٔ تزئینی بالای Home در درخت semantics ادغام‌شده پیدا نشود؛ تعداد تست‌ها همچنان ۱۹۴ است.
- نتیجهٔ `OK (194 tests)` فقط پس از پایان موفق job Emulator روی SHA جدید قابل اعلام است؛ کامپایل و lint به‌تنهایی PASS instrumentation نیست.
### اصلاح زیرساخت instrumentation

- کل job مستقل `room-instrumentation` از ۵۵ به **۹۰ دقیقه** افزایش یافته است؛ سقف داخلی Emulator boot برابر ۱۸۰۰ ثانیه و سقف AndroidJUnitRunner برابر ۲۴۰۰ ثانیه باقی مانده است. ۲۰ دقیقه نیز برای setup، نصب APK، upload گزارش و cleanup در نظر گرفته شده است.
- stdout/stderr مربوط به AndroidJUnitRunner با `tee` هم‌زمان در لاگ زندهٔ Actions و فایل `android/app/build/reports/androidTests/manual/room-instrumentation.log` ثبت می‌شود. کد خروجی process از `PIPESTATUS[0]` گرفته می‌شود تا موفقیت `tee` شکست Runner را پنهان نکند.
- در SHA `52083a6...` Runner دقیقاً **۱۹۳ تست** را لازم می‌دانست. از SHA `31e893e...` به بعد، تست Home در ۳۲۰dp/RTL/Font Scale=2 اضافه شد و Runner دقیقاً **۱۹۴ تست** را مطالبه می‌کند. SHA `d09b20b...` همان تست را با شرط عدم اعلام ستارهٔ تزئینی گسترش می‌دهد. خلاصهٔ `OK (194 tests)` شرط بستن گیت جدید است.
- کنترل ثابت این قرارداد در `scripts/validate_android_instrumentation_contract.py` و Workflow Contracts متصل شده است. اجرای Contracts روی SHA `52083a6...` با Success کامل شد؛ گام Validator، بودجهٔ زمانی و guard دقیق ۱۹۳ تست را پوشش داد.
- Run `48414815468` روی SHA `4f293...` به‌علت رشتهٔ اشتباه در خود Validator pipeline شکست خورد، نه به‌علت تست Android. شرط در commitهای بعدی اصلاح شد و اجرای Contracts روی `fbdfd84...` موفق شد.
- هیچ تستی حذف، skip یا کوتاه نشده است. اجرای قبلی روی SHA `207212...` با سقف ۱۸۰۰ ثانیه پس از ۱۷۴ تست از ۱۹۳ تست timeout شد؛ آن رخداد شکست assertion نبود.

**قاعدهٔ گزارش:** Contracts PASS، Android main PASS یا تولید APK به‌تنهایی PASS instrumentation نیست. این گیت فقط با Success در job مستقل Emulator و خلاصهٔ صریح `OK (194 tests)` بسته می‌شود.

---

## 4. پیاده‌سازی‌های Native QA فعلی

صفحات ۸۴ تا ۹۱ در مجموع **۱۰ مسیر QA بومی** دارند: ۹ مسیر با Activity Candidate و یک مسیر فیزیکی بدون Activity دیجیتال. علاوه بر آن، مسیرهای مستقل صفحات ۹۳ و ۹۴ و چهار مسیر Native QA صفحات ۹۵، ۹۶ (دو درس) و ۹۸ نیز اضافه شده‌اند. همهٔ این مسیرها QA-only، Draft و خارج از Pilot/Runtime هستند.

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

- **صفحات ۹۳ و ۹۴:** هر دو Native QA preview مستقل دارند؛ صفحهٔ ۹۳ مدل انگشتی و معرفی مرحله‌ای −/= را حفظ می‌کند و صفحهٔ ۹۴ برد سه‌قاب «بودند، رفتند، ماندند» دارد. چهار Activity Candidate هر درس و هفت Stage مستقل هستند؛ هر دو خارج از Pilot/Runtime می‌مانند.
- **صفحات ۹۵ تا ۹۸:** چهار Native QA preview مستقل اکنون در Kotlin/Compose ثبت شده‌اند: جمع دو گروه p95، تفریق p96، اندازه‌گیری با گیره‌های هم‌اندازه p96 و تقارن شابلونی p98. چهار درس هرکدام چهار Activity Candidate و هفت Stage دارند؛ p97 جمع سه‌جزئی همچنان Physical-only است. جدول شگفت‌انگیز p95 دیجیتالی نشده و محور عمودی p98 فرض اولیه است. همه Draft-only هستند.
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
| P0 | نتیجهٔ Room/Compose/Accessibility instrumentation در Android Run #1007 | نتیجهٔ نهایی job Emulator، گزارش تست و SHA دقیق ثبت شود |
| P0 | Source Trace صفحه‌ای و تأیید آموزشی Draftها | مشاهدهٔ مستقیم صفحهٔ PDF چاپ ۱۴۰۵، ثبت Page Locator و تأیید آموزگار |
| P0 | حفاظت Release/Room | هیچ Candidate وارد Pack v0.37 نشود؛ Migration و Progress بدون تست دست‌کاری نشوند |
| P1 | چرخهٔ CNT-006/NUM-008 | تصمیم مکتوب متخصص آموزش؛ تا آن زمان هشدار حفظ شود |
| P1 | QA واقعی دسترس‌پذیری | TalkBack، RTL، فونت ۱٫۳/۲، دستگاه‌های واقعی و اندازه‌های مختلف ثبت شوند |
| P1 | پوشش ۵۲ مهارت / ۲۵ بخش | Crosswalk و Source Trace هر Activity؛ شکاف‌ها به‌صورت صریح باز بمانند |
| P1 | کیفیت ابزار تولید محتوا و صوت | ابزار محلی مطابق ADR-020؛ بدون افزودن CMS یا سرویس ابری |

## 7. ترتیب اجرایی بعدی

1. Android Run #1007 را تا پایان Emulator instrumentation دنبال کن؛ اگر failure ثبت شد، تست/رفتار واقعی را اصلاح کن و هیچ تستی را حذف یا تضعیف نکن.
2. چهار پیش‌نمایش Native QA صفحات ۹۵، ۹۶ تفریق، ۹۶ اندازه‌گیری و ۹۸ را با Validator اختصاصی و تست‌های کامل Compose نگه دار؛ p97 Physical-only و جدول شگفت‌انگیز p95 بدون منبع تصویری دیجیتالی نشوند.
3. Source Trace تصویری مستقیم PDF چاپ ۱۴۰۵ و راهنمای معلم را برای صفحات ۹۳ تا ۹۸ تکمیل کن؛ محور p98 تا آن زمان فرض اولیه بماند.
4. بخش ۱۵ (صفحات ۹۹ تا ۱۰۵) را منبع‌محور و صفحه‌به‌صفحه ادامه بده؛ هر مهارت و هر برش Candidate باید مهارت، انتقال، بازخورد و Evidence مستقل داشته باشد.
5. آزمون آموزگار/کودک، TalkBack، RTL، Reduce Motion، فونت بزرگ و عرض‌های کوچک را جدا از تست فنی CI ثبت کن.
6. فقط پس از تکمیل منبع، Gate آموزشی، QA و برنامهٔ حفظ Progress، طرح Release مستقل بعد از v0.37 را بررسی کن؛ Pilot Pack و Room v5 اکنون تغییر نمی‌کنند.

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
| 2026-12-09 | پیاده‌سازی چهار Native QA preview برای صفحات ۹۵، ۹۶ تفریق، ۹۶ اندازه‌گیری و ۹۸ تقارن؛ Validator و مستندات تحویل به‌روز شدند | کد اجراشده: `957b9ff39e7220f0b46dae9c220e9ee1636c0f0a`; Contracts #1007 PASS؛ Android main #1007 PASS؛ Emulator instrumentation در حال اجرا | بستن Emulator و سپس Source Trace رسمی/تأیید آموزگار برای صفحات ۹۳–۹۸ و ادامه Section15 |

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

## 8. آخرین تحویل Section 15 — ۹ دسامبر ۲۰۲۶

- دو کاربرگ مستقل چاپ‌پذیر A4 برای صفحه‌های ۱۰۰ و ۱۰۱ در `docs/curriculum/vertical_slices/world-3-section-15/printables/draft-independent/` اضافه شده‌اند.
- p100: مجموعهٔ ۱۷تایی برای مقایسهٔ دسته‌بندی با هدف ۴ و ۵، با قاب جدا برای دسته‌های کامل و باقی‌مانده.
- p101: قاب سه بستهٔ ده‌واحدی، ناحیهٔ مستقل باقی‌مانده و چک‌لیست مشاهدهٔ کیفی آموزگار؛ مواد واقعی چینه/چوب‌بستنی همچنان اصل تجربه‌اند.
- این فایل‌ها مستقل، Draft و غیرمرتبط با بازسازی صفحهٔ کتاب‌اند. PDF رسمی چاپ ۱۴۰۵ و تأیید آموزگار پیش‌نیاز استفاده/انتشار است.
- هیچ کد Android، Pilot Pack، Activity، Attempt، Progress، Renderer، Room v5 یا Release تغییر نکرده است.
- آخرین بررسی Run #1007: Contracts PASS؛ Android main job PASS؛ job مستقل Emulator هنوز In progress و لاگ آن از GitHub با 404 قابل دریافت نبود. هیچ نتیجهٔ نهایی Emulator ادعا نمی‌شود.

### Next actions

1. نتیجهٔ نهایی job `room-instrumentation` در Run #1007 را از GitHub Actions بررسی کن؛ تا خروجی صریح موفقیت، PASS اعلام نکن.
2. PDF رسمی چاپ ۱۴۰۵ را بازیابی و تصاویر صفحات ۹۹ تا ۱۰۵ را با StageMapها تطبیق بده؛ اگر فایل در دسترس نیست، این گیت را باز نگه دار.
3. دو کاربرگ مستقل p100/p101 را با آموزگار از نظر صحت آموزشی، زمان اجرا، خوانایی چاپ و دسترس‌پذیری بازبینی کن؛ پس از اصلاح، آزمون کاربردپذیری با کودک و ثبت شواهد کیفی انجام شود.
4. تنها پس از Source Trace و تأیید آموزگار، نسخهٔ منطبق و نهایی را بساز؛ Candidateها همچنان خارج از Pilot/Runtime بمانند.
5. سپس سراغ صفحهٔ ۱۰۲ (جدول ده‌تایی/یکی) برو؛ جهت ستون‌ها و بازنمایی‌ها را از تصویر رسمی بخوان، نه حدس RTL.

## 9. Section 15 — صفحهٔ ۱۰۲ و تحویل Draftهای چاپی

- اکنون سه کاربرگ مستقل A4 چاپ‌پذیر در `docs/curriculum/vertical_slices/world-3-section-15/printables/draft-independent/` ثبت شده‌اند: p100 گروه‌بندی با هدف ۴/۵؛ p101 ساخت بسته‌های ده‌تایی و ثبت باقی‌مانده؛ p102 جدول خنثی ده‌تایی/یکی با دو جایگاه A/B و برچسب جداشدنی.
- p102 جهت ستون‌ها را حدس نمی‌زند. آموزگار پس از تطبیق PDF رسمی باید برچسب «ده‌تایی» و «یکی» را در محل صحیح قرار دهد. تنها مثال عددی به‌کاررفته ۱۰ = یک ده‌تایی + صفر یکی است.
- هر سه فایل مستقل و Draft هستند، نه بازسازی صفحات کتاب و نه محتوای Approved/Released. تطبیق تصویری PDF رسمی چاپ ۱۴۰۵ و تأیید آموزگار پیش‌نیاز استفادهٔ رسمی است.
- سه فایل در Section 15 README، Asset/Component Plan و Asset Manifest ثبت شده‌اند. هیچ Activity، Attempt، Progress، Renderer، Pilot Pack، Android Runtime، Room v5 یا Release تغییر نکرده است.
- پس از هر آخرین push مستنداتی، نتیجهٔ CI را برای SHA دقیق HEAD بررسی کن. Runهای قبلی با job اصلی Android موفق اما Emulator instrumentation باز، نمی‌توانند PASS کل Android را ثابت کنند.

### Next actions

1. CI جدید روی آخرین HEAD را تا اتمام Contracts، Android build و Emulator پیگیری کن؛ فقط نتیجهٔ صریح تست instrumentation قابل قبول است.
2. PDF رسمی چاپ شانزدهم ۱۴۰۵ را بازیابی و تصاویر p99–p105 را با Sliceها و کاربرگ‌های p100–p102 تطبیق بده.
3. سه کاربرگ p100–p102 را با آموزگار از نظر صحت آموزشی، زمان اجرا، خوانایی چاپ، دسترس‌پذیری و احتمال سوءبرداشت بازبینی کن.
4. تنها پس از Source Trace و تأیید آموزگار، نسخه‌های نهایی را تثبیت کن؛ Draftها همچنان خارج از Pilot/Runtime بمانند.
5. پس از تأیید p102، سراغ یکی از درس‌های مستقل p103 برو؛ جدول منطقی ۶×۶ و «ده و چند» دو Slice مجزا باقی بمانند.

## 10. Section 15 — صفحهٔ ۱۰۳ و اصلاح Emulator regression test

### محتوای مستقل Draft

- p103 / NUM-008: کاربرگ ۹ مدلی «یک ده‌تایی + ۱ تا ۹ یکی»، با فضای نوشتن رقم و نام عدد.
- p103 / PAT-002 + DAT-002: دو جدول منطقی ۶×۶ کاملاً مستقل؛ A برای شروع هدایت‌شده و B چالشی/اختیاری. قانون این کاربرگ: ۱ تا ۶ در هر ردیف، ستون و کادر ۲×۳ تکرار نشود. دو جدول پاسخ یکتا دارند؛ پاسخ‌نامهٔ آموزگار جداست.
- فایل‌ها در Asset Manifest، Asset/Component Plan، Section 15 README و Lesson Specs ثبت شده‌اند. هیچ فایل یا عددی از جدول کتاب کپی نشده است.
- همهٔ p100–p103 printables مستقل و Draft هستند؛ PDF رسمی چاپ ۱۴۰۵ و تأیید آموزگار گیت‌های بازند. یک PDF ثانویهٔ در دسترس شناسنامهٔ چاپ ۱۳۹۵ داشت و برای Source Trace جاری کنار گذاشته شد.

### Emulator / Pairing test root cause

- Run #1007 job `148561622045` در نهایت failure شد. لاگ `adb` نشان داد اتصال daemon روی port 5037 برقرار نبوده و چندین بار adb exit code 1 داده است.
- یک شکست مشخص Compose نیز در `World3CompareLanguageVerticalSliceScreenTest.incompletePairingCannotBeSubmittedAndAnUndonePairCanBeRebuilt` خط 117 رخ داد. تست ابتدا سه جفت ساخته و سپس با اولین action «اصلاح» جفت اول را حذف کرده بود؛ اما برای بازسازی، جفت سوم را لمس می‌کرد که هنوز pair بود. دکمهٔ «ثبت مقایسه» به‌درستی Disabled ماند. این خطای ترتیب/هدف در خود سناریوی تست بود.
- تست در commit `207212cc4af79c45bb4313f05fa9224cc5642089` اصلاح شد تا همان جفت اولِ واقعاً حذف‌شده دوباره ساخته شود. Contracts روی آن commit (`48385611394`) PASS شد؛ Android main job در Run `48385611504` PASS شد؛ Emulator job `148597189604` در آخرین بررسی هنوز در حال اجرا بود.
- Runهای جدید برای HEAD `ba72ecc2297dd224ee07ef4653e1f253f885dd67`: Contracts `48386569808` و Android `48386569707` شروع شده‌اند. پس از هر push مستنداتی، نتیجه باید برای HEAD جدید دوباره بررسی شود.

### Next actions

1. Runهای Contracts/Android روی آخرین HEAD را تا نتیجه نهایی بررسی کن؛ به‌ویژه `room-instrumentation` و خروجی صریح `OK (N tests)`.
2. اگر instrumentation روی commit اصلاح تست مجدداً به خطای ADB رسید، مسئله را جدا از خطای assertion بررسی کن؛ از long polling loop در GitHub Actions استفاده نکن.
3. PDF رسمی چاپ ۱۴۰۵ و راهنمای معلم را بازیابی و تصاویر p99–p105 را با StageMap و کاربرگ‌های مستقل تطبیق بده.
4. سه کاربرگ p100–p102 و دو مسیر p103 را با آموزگار از نظر دقت آموزشی، بار شناختی، زمان اجرا، خوانایی چاپ و دسترس‌پذیری بازبینی کن.
5. فقط پس از Source Trace و تأیید آموزگار دربارهٔ Candidateها تصمیم بگیر؛ هیچ‌کدام به Pilot/Runtime منتقل نشوند.
6. پس از بستن گیت p103، به دو Slice مستقل صفحهٔ ۱۰۴ برو: الگوی کناره، تقارن و برآورد بلندی درخت باید سه هدف مجزا بمانند. 

## 11. Section 15 — صفحهٔ ۱۰۴، سه کاربرگ مستقل

- سه کاربرگ A4 مستقل برای سه هدف مجزای صفحهٔ ۱۰۴ اضافه شده‌اند: الگوی تکراری حاشیه؛ تکمیل نیمهٔ قرینه؛ برآورد بلندی درخت با واحد آدمک.
- الگوها و شکل‌ها تألیفی و تک‌رنگ‌اند؛ ترتیب یا شکل‌های نمونهٔ کتاب کپی نشده‌اند. برای تقارن، شبکهٔ ۸×۸ با محور میانی و نیمهٔ مرجع مستقل استفاده می‌شود. برای بلندی، واحدهای آدمکی هم‌اندازه از خط پایه چیده می‌شوند و نتیجه تقریبی است.
- سه فایل در Section15 Asset Manifest، Asset/Component Plan، README و سه Lesson Spec جداگانه ثبت شده‌اند. همه Draft و خارج از Pilot/Runtime/Release هستند.
- Source trace: راهنمای ثانویهٔ صفحه ۱۰۴ (https://moallemekelas.ir/tamrin-safhe-104-riazi-avval/) اهداف عمومی را نشان می‌دهد، اما PDF رسمی چاپ ۱۴۰۵/راهنمای معلم برای تطبیق دقیق هنوز در دسترس نیست. هیچ مقدار یا شکل دقیق کتاب از این راهنما به‌عنوان منبع رسمی پذیرفته نشده است.

### CI checkpoint

- آخرین HEAD پیش از ثبت مستندات صفحهٔ ۱۰۴: `a4099c9ee92c43ad3e8321c6606184409173f628`؛ Android Run `48388168074` در زمان بررسی Queued بود.
- Android main job در Run `48386569707` موفق شد؛ Contracts Run `48386569808` نیز PASS بود؛ Emulator job `148600016875` در آخرین بررسی In progress بود.
- روی commit اصلاح سناریوی Compose pairing (`207212cc4af79c45bb4313f05fa9224cc5642089`)، Contracts `48385611394` PASS و Android main `48385611504` PASS شدند، اما Emulator `148597189604` همچنان باز بود.
- Run #1007 Emulator با failure بسته شد: ADB daemon روی port 5037 در اتصال مشکل داشت و سناریوی تست pairing پس از حذف جفت اول، به‌اشتباه سعی می‌کرد جفت سومِ هنوز موجود را بازسازی کند. تست اصلاح شده تا همان جفت حذف‌شده را دوباره ایجاد کند؛ instrumentation پس از اصلاح هنوز PASS نهایی ندارد.

### Next actions

1. CI روی HEAD جدید پس از تغییرات صفحهٔ ۱۰۴ را برای SHA دقیق بررسی کن؛ نتیجهٔ قدیمی را به HEAD فعلی تعمیم نده.
2. نتیجهٔ instrumentation پس از اصلاح Pairing test را تا پایان بررسی کن؛ فقط `OK (N tests)`/success صریح کافی است.
3. PDF رسمی چاپ ۱۴۰۵ و راهنمای معلم را بازیابی و تصاویر p99–p105 را تطبیق بده.
4. سه کاربرگ p104 را با آموزگار از نظر دقت آموزشی، بار شناختی، خوانایی چاپ و دسترس‌پذیری بازبینی کن.
5. پس از p104 به صفحهٔ ۱۰۵ برو: وصل نقاط با خط‌کش واقعی و شناخت شکل‌ها دو هدف فیزیکی/کلامی جدا هستند؛ نقطه‌ها/شماره‌های کتاب را از روی حدس وارد نکن. 

## 12. Section 15 — صفحهٔ ۱۰۴ و ۱۰۵

### صفحهٔ ۱۰۴
- سه کاربرگ چاپ‌پذیر مستقل ساخته شده‌اند: الگوی تکراری حاشیه با سه نوار تازه؛ تکمیل نیمهٔ قرینه در شبکهٔ ۸×۸؛ برآورد بلندی درخت با شش واحد آدمکی هم‌اندازه.
- این سه هدف مستقل و جدا مانده‌اند. مثال‌ها و شکل‌ها تألیفی‌اند، نه بازسازی صفحهٔ چاپی. نتیجهٔ ارتفاع تقریبی است و هیچ واحد استانداردی ادعا نشده.

### صفحهٔ ۱۰۵
- یک کاربرگ مستقل با نقطه‌های هم‌شمارهٔ تألیفی برای ساخت مثلث، مربع و مستطیل اضافه شده است. کودک نقطه‌های هر شماره را با خط‌کش واقعی وصل می‌کند و سپس نام شکل و تعداد ضلع/گوشه را جداگانه ثبت می‌کند.
- نقطه‌ها/شماره‌ها/چیدمان از کتاب کپی نشده‌اند. خط‌کش فیزیکی لازم است؛ تعامل Tap/Drag دیجیتال جای آن نیست.

### Source trace and release gate
- راهنماهای ثانویهٔ p104 و p105 (https://moallemekelas.ir/tamrin-safhe-104-riazi-avval/ و https://moallemekelas.ir/tamrin-safhe-105-riazi-avval/) فقط برای شناسایی هدف‌های کلی استفاده شده‌اند؛ مثال‌ها، شکل‌ها و نقطه‌های آن‌ها بازسازی نشده‌اند. PDF رسمی چاپ ۱۴۰۵/راهنمای معلم و تأیید آموزگار همچنان پیش‌نیاز محتوای Approved/Released هستند.
- همهٔ کاربرگ‌های p100–p105 مستقل و Draft هستند؛ صفحهٔ ۹۹ تصویر زمینه‌ساز است و Slice سنجشی مستقل ندارد.

### Current QA checkpoint
- آخرین HEAD ثبت‌شده پیش از مستندسازی این بخش `c5f6f2c3809ba7d86ef022306b72e89cc0ca9d94` است. Contracts Run `48388830252` برای آن در زمان بررسی Queued بود؛ Android Run `48388168074` برای HEAD پیشین `a4099c9ee92c43ad3e8321c6606184409173f628` نیز Queued باقی مانده بود.
- آخرین Android main success ثبت‌شده Run `48386569707` بود و Contracts `48386569808` PASS بودند؛ job Emulator `148600016875` هنوز In progress بود. روی commit اصلاح تست pairing `207212cc4af79c45bb4313f05fa9224cc5642089`، Contracts `48385611394` PASS و Android main `48385611504` PASS بودند، اما Emulator `148597189604` هنوز نتیجه نهایی نداشت.
- Run #1007 Emulator failure شد: ADB daemon روی port 5037 در اتصال مشکل داشت و سناریوی Compose pairing پس از حذف جفت اول، به‌اشتباه جفت سوم را برای بازسازی لمس می‌کرد. تست اصلاح شد تا همان جفت حذف‌شده را بازسازی کند؛ نتیجهٔ نهایی instrumentation پس از اصلاح هنوز موجود نیست.

### Next actions

1. CI روی HEAD جدید مستندات را بررسی کن؛ نتیجهٔ قبلی را به HEAD جدید تعمیم نده.
2. نتیجهٔ instrumentation پس از اصلاح Pairing test را تا پایان بررسی کن؛ موفقیت فقط با status صریح success/`OK (N tests)` ثبت شود.
3. PDF رسمی چاپ ۱۴۰۵ و راهنمای معلم را بازیابی و تصاویر p99–p105 را تطبیق بده.
4. کاربرگ‌های p100–p105 را با آموزگار از نظر دقت آموزشی، بار شناختی، خوانایی چاپ، دسترس‌پذیری و زمان اجرا بازبینی کن.
5. پس از Source Trace/تأیید آموزشی، فقط در صورت توجیه واقعی سراغ هرگونه Renderer/Runtime برو؛ Candidateها تا آن زمان خارج از Pilot/Release بمانند. 

## 13. Section 15 — تکمیل کاربرگ‌های مستقل تا صفحهٔ ۱۰۵

- تا p105 برای صفحات ۱۰۰ تا ۱۰۵، کاربرگ‌های مستقل Draft ثبت شده‌اند. p99 فقط تصویر زمینه‌ساز است و برش سنجشی مستقل ندارد.
- p104 سه ابزار مجزا دارد: الگوی تکراری حاشیه با سه نوار تک‌رنگ؛ شبکهٔ ۸×۸ برای نیمهٔ قرینه؛ برآورد بلندی درخت با شش آدمک هم‌اندازه و نتیجهٔ تقریبی.
- p105 یک برگهٔ نقطه‌به‌نقطهٔ مستقل دارد: ۳ نقطهٔ شمارهٔ ۱ برای مثلث، ۴ نقطهٔ شمارهٔ ۲ برای مربع، ۴ نقطهٔ شمارهٔ ۳ برای مستطیل. خط‌کش واقعی استفاده می‌شود و نام شکل/ضلع/گوشه جدا ثبت می‌شوند. نقطه‌ها و شماره‌ها بازسازی کتاب نیستند.
- همهٔ این کاربرگ‌ها در Manifest، Section15 README و مشخصات درس مرتبط ثبت شده‌اند؛ همه Draft و خارج از Pilot/Runtime/Release هستند.
- راهنماهای ثانویه p104/p105 فقط برای شناسایی هدف‌های کلی استفاده شدند؛ PDF رسمی چاپ ۱۴۰۵/راهنمای معلم و تطبیق تصویری صفحات ۹۹ تا ۱۰۵ هنوز Gate باز هستند.

### آخرین CI checkpoint

- آخرین commit دارای تغییر کد اپ/تست همچنان `207212cc4af79c45bb4313f05fa9224cc5642089` است؛ این commit فقط سناریوی تست Pairing را اصلاح کرد و Runtime را تغییر نداد.
- آخرین Contracts PASS ثبت‌شده روی commit `35e0703389e3c7d4a2106c3ca47e5b46202dccad`، Run `48396961591` است.
- روی HEAD `44a505623fec0fd447fbaba6a16b5084a27c3b02` هر دو Workflow در آخرین بررسی Queued بودند: Contracts Run `48399250110` و Android Run `48399250048`. Android Run شامل سقف ۲۴۰۰ ثانیه و timeout job برابر ۵۵ دقیقه است؛ نتیجهٔ instrumentation و خلاصهٔ `OK (193 tests)` هنوز ثبت نشده است.
- شکست قبلی Run `48385611504` از نوع timeout اجرایی پس از ۱۷۴ تست از ۱۹۳ تست بود؛ این Run شاهد شکست assertion نیست. خطای ADB و خطای سناریوی Pairing در Run #1007 سابقهٔ جداگانه‌اند.
- در این دور هیچ کد Android، Renderer، Pilot Pack، Activity فعال، Attempt، Progress، Room v5 یا Release تغییر نکرده است.

## 14. World 4 / Section 16 — وضعیت صفحات ۱۰۶ تا ۱۱۲

- مرور صفحه‌به‌صفحه در `docs/curriculum/vertical_slices/world-4-section-16/PAGE_LEVEL_SOURCE_REVIEW_V0.1_FA.md` و نمایه، Asset Plan و Manifest ثبت شده‌اند.
- هشت Slice نامزد از صفحات ۱۰۷ تا ۱۱۲ تفکیک شده‌اند: p107 چوب‌خط/گروه‌های پنج‌تایی تا ده‌تایی؛ p108 خط اعداد ۰–۱۹؛ p109-A تقارن و p109-B جدول ۹×۹؛ p110 جمع با روش «پنج روی شانه»؛ p111 تطبیق عددهای ۱۰–۱۹ با مدل ده‌تایی/یکی؛ p112-A ترتیب عددهای صفحهٔ ساعت و p112-B مقایسهٔ طول.
- p106 طبق راهنمای رسمی عمومی رشد نقش لوحهٔ تصویری آغازین Section16 را دارد که در آموزش صفحات ۱۰۷–۱۱۲ به آن بازمی‌گردند؛ بنابراین context-only و بدون Activity مستقل است. توصیف صف‌های حیاط مدرسه از راهنمای ثانویه می‌آید و جزئیات تصویر تا مشاهدهٔ PDF رسمی ۱۴۰۵ تأیید نشده است.
- کاربرگ مستقل p107 دو گروه پنج‌تایی و جایگاه یکی‌ها دارد. مثال کارشدهٔ ۱۵ و تمرین‌های ۱۱–۱۴ در راهنمای ثانویه جداگانه آمده‌اند و لزوماً تناقض ندارند؛ کاربرگ ۱۱–۱۹ یک تمرین مستقل است و صفحهٔ رسمی را بازسازی نمی‌کند.
- کاربرگ مستقل p108 محور ۰ تا ۱۹ با گام‌های یکی‌یکی دارد؛ عدد هدف را آموزگار انتخاب می‌کند.
- کاربرگ مستقل p109-A تقارن از شبکهٔ ۱۱×۱۰ و نیمهٔ مرجع تألیفی استفاده می‌کند؛ خط محور اکنون از مرکز خانهٔ ستون ششم می‌گذرد و پنج ستون در هر سوی آن قرار دارد. Validator این هندسه را کنترل می‌کند. برای p109-B راهنمای ثانویه قاعدهٔ ردیف/ستون/مربع پررنگ را گزارش می‌کند؛ مرز دقیق ناحیه‌ها و خانه‌های آغازین هنوز با PDF رسمی تأیید نشده‌اند، بنابراین جدول و پاسخ‌نامه‌ای ساخته نشده و Sudoku متعارف فرض نمی‌شود.
- کاربرگ مستقل p110 روش «پنج روی شانه» را با دو تکیه‌گاه پنج‌تایی و ۰ تا ۴ انگشت باقی‌مانده برای هر جمع‌شونده تمرین می‌دهد؛ ابتدا شمارش انگشتی و سپس محاسبه با ساختن ده، برای جمع‌های انتخاب‌شدهٔ آموزگار در بازهٔ ۱۱ تا ۱۴. این تفسیر هنوز به PDF رسمی متصل نشده است.
- کاربرگ مستقل p111 کارت‌های عدد ۱۰ تا ۱۹ را با مدل‌های به‌هم‌ریختهٔ «یک ده‌تایی + صفر تا ۹ یکی» تطبیق می‌دهد؛ پاسخ‌نامهٔ آموزگار فایل جداگانه دارد.
- کاربرگ p112-A توالی عددها روی صفحهٔ ساعت را با ۱۲ در بالا و ۱ تا ۱۱ پیرامون صفحه بررسی می‌کند و آن را با محور خطی ۰ تا ۱۲ مقایسه می‌کند؛ این فعالیت آموزش ساعت‌خوانی یا نمایش زمان نیست.
- کاربرگ p112-B مقایسهٔ طول با واحدهای غیرمعیار را تمرین می‌دهد و واحد انتهاییِ نیمه‌پوشیده را در شمارش لحاظ می‌کند؛ تا وقتی منبع رسمی نگفته، سانتی‌متر یا واحد استاندارد اضافه نکن.
- تغییرات p110 تا p112 در CHANGELOG، README، Manifest، Asset Plan و نمایهٔ برنامه ثبت شده‌اند. راهنماهای ثانویه فقط سرنخ‌اند و منبع رسمی C105 محسوب نمی‌شوند.
- تعارض‌های Map/Graph برای ADD-002، MEA-001، MEA-004، PAT-002 و PRO-002 بازند. چرخهٔ CNT-006/NUM-008 فقط با تصمیم متخصص برنامهٔ درسی حل می‌شود.
- PDF رسمی C105 چاپ شانزدهم ۱۴۰۵ و راهنمای معلم هنوز برای صفحات ۱۰۶–۱۱۲ مستقیماً بررسی تصویری نشده‌اند و در درخت Git پروژه موجود نیستند. همهٔ کاربرگ‌ها Draft-only هستند.
- در این بخش هیچ Activity، StageMap، Renderer، Attempt، Progress، Mastery، تغییر Room v5، Pilot Pack یا Release جدیدی ایجاد نشده است.

## 15. گیت جاری و ترتیب اجرای بعدی

### 15.1 وضعیت فعلی اجرای Emulator

**Snapshot: ۱۰ دسامبر ۲۰۲۶ — پس از اصلاح چهار تست Compose بخش ۶**

- HEAD فعلی `main`: `2ec60dac4586bec37fbd1cc8b6d6648bae0beee2`. چهار فایل تست Preview بخش ۶ در commitهای `42949bdf`، `454aa5ed`، `e7b876a8` و `b073a775` اصلاح شدند؛ helper پیمایش شرطی `scrollIntoViewIfNeeded()` در commit `5777cadd` اضافه و در هر چهار تست استفاده شد. Validator ایستای دسترس‌پذیری در `b645eae0` نیز این تعامل‌ها را کنترل می‌کند.
- Build اصلی Android برای SHA کد قبلی `8a402abe...` در Run [48584243130](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48584243130) موفق بود (JUnit، Lint، compile AndroidTest، APKهای Debug/Release، checksum و Room/KSP). اما Job Emulator همان Run **Failure** شد؛ بنابراین کل Android workflow موفق نیست.
- Run `48584243130` تعداد دقیق ۱۹۸ تست را شروع و ۱۳ failure ثبت کرد. چهار failure مربوط به هر چهار Preview بخش ۶ بودند: تست‌ها `performScrollTo()` را پیش از کلیک دکمهٔ «ادامه ماجراجویی» اجرا می‌کردند، درحالی‌که این دکمه داخل `Scaffold.bottomBar` و بیرون از ناحیهٔ scroll قرار دارد. در stack trace این چهار مورد، خطای محتوایی یا پاسخ ریاضی گزارش نشد.
- ۹ failure دیگر در همان Run در تست‌های قدیمی‌تر World 3/Section 14 رخ دادند (از جمله feedback پیدا نشده، شرط ادامهٔ مرحلهٔ فیزیکی برآورده‌نشده، asset پشتیبانی‌نشدهٔ `grid.point` و یک تست JUnit با امضای نامعتبر). این موارد بیرون از چهار Preview بخش ۶ هستند و نیازمند triage مستقل‌اند.
- پس از اجرای تست‌ها، همان Run با `INSTRUMENTATION_ABORTED: System has crashed` پایان یافت و خلاصهٔ موفق `OK (198 tests)` تولید نکرد. در اجرای دیگری روی SHA `aa3b61fc...`، Emulator پس از چند بار `adb: device offline` و بازیابی، حدود تست ۳۴ مجدداً پیام System has crashed ثبت کرد: [Run 48590632130](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48590632130).
- برای رفع خطای scroll، helper `scrollIntoViewIfNeeded()` ابتدا نمایش‌پذیری گره را بررسی می‌کند و فقط اگر خارج از viewport باشد `performScrollTo()` اجرا می‌کند؛ footer ثابت بدون scroll مستقیم کلیک می‌شود. این تغییر صرفاً در test source است و رفتار UI یا شرط‌های آموزشی را عوض نمی‌کند.
- اجرای تازه روی SHA `2ec60dac...`: Android [Run 48599086786](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48599086786) و Contracts [Run 48599086682](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48599086682) در آخرین snapshot `in_progress` بودند.
- suite دستگاه دقیقاً **۱۹۸ تست** باقی مانده است؛ هیچ تست حذف یا skip نشده. فقط گزارش `OK (198 tests)` همراه با Success در Job Emulator گیت را می‌بندد.
### 15.2 اولویت‌های اجرایی

1. Runهای جدید `48599086786` و `48599086682` را روی SHA `2ec60dac...` بررسی کن؛ اول تأیید کن چهار تست بخش ۶ از خطای footer/scroll عبور می‌کنند، سپس شکست‌های قدیمی World 3 و crash زیرساخت Emulator را مستقل از آن‌ها triage کن. هیچ Assertion یا exact-count guard را برای سبز کردن CI حذف یا تضعیف نکن.
2. پس از نتیجهٔ دستگاه، QA دستی روی دستگاه واقعی برای TalkBack، ترتیب فوکوس RTL، اندازهٔ هدف لمسی، Font Scale و Reduce Motion را برای چهار Preview انجام و نتیجه را ثبت کن. PASS شبیه‌ساز به‌تنهایی جای این بازبینی را نمی‌گیرد.
3. PDF رسمی C105 چاپ شانزدهم ۱۴۰۵ و راهنمای معلم را برای صفحات ۳۸، ۳۹ و ۴۲ تصویری تطبیق بده؛ به‌ویژه A4 درس باقی‌مانده (۲−۲=۰) به‌عنوان بسط محصولی، مثال‌های تألیفی الگو، و شبکه/پاسخ‌های تألیفی تقارن را با ادعای محتوای مستقیم کتاب یکی نکن.
4. هر چهار Candidate بخش ۶ را جداگانه با آموزگار از نظر هدف، واژگان، دقت ریاضی، بار شناختی، Hint/Feedback و کاربردپذیری بازبینی کن؛ تصمیم و اصلاحات برای هر Candidate مستقل ثبت شود.
5. تا بسته‌شدن منبع، آموزگار، دسترس‌پذیری و تصمیم Release، Candidateها Draft/QA-only بمانند و به Home، Pilot Pack، Attempt، Progress، Skill Evidence یا Mastery متصل نشوند. توسعهٔ پایه‌های ۲ تا ۶، Backend و تغییر غیرضروری Room schema خارج از این اولویت است.

### 15.3 مرز تغییر این commit

- پس از ثبت چهار Preview بومی QA برای درس‌های ترکیب، برداشتن، الگو و تقارن در بخش‌های ۱۷ تا ۲۰، HEAD مستندات فعلی `10c845e6002712cb7dfea5b6bec6dbfedd1c9ddb` است. Contracts روی همین HEAD در Run `48584404984` موفق شده؛ Build اصلی Android روی SHA کد `8a402abe24e0942ac8d070273804d075270fd486` در Run `48584243130` موفق است، اما Emulator با ۱۹۸ تست در آخرین snapshot هنوز `in_progress` است.
- منطق اپ، Activityهای فعال، Rendererها، Pilot Pack، Room v5، Progress، Resume، دادهٔ کودک و محتوای Released تغییر نکرده‌اند؛ اصلاح p109 صرفاً در یک کاربرگ مستقل Draft و اسناد آن است.
- بازبینی ساختاری مستقل (بدون ادعای Source Trace رسمی): p107 دارای دو گروه پنج‌تایی و ۹ جایگاه یکی؛ p108 دو توالی ۰ تا ۱۹؛ p109 شبکهٔ ۱۱×۱۰ با محور دقیقاً مرکزی در ستون ششم و پنج ستون در هر سو؛ p110 دو تکیه‌گاه پنج‌تایی و چهار جایگاه انگشت برای هر جمع‌شونده؛ p111 ده مدل یک‌ده‌تایی+۰ تا ۹ یکی که با پاسخ‌نامهٔ آموزگار تطبیق داده شد؛ p112-A یازده کارت/جایگاه دور صفحه و محور ۰ تا ۱۲؛ p112-B دو میله با انتهای نیمه‌پوشیده و واحدهای هم‌اندازه. این کنترل ساختار/حساب است، نه تأیید منبع یا کیفیت چاپ.
- Validator ساختاری `scripts/validate_world4_section16_printables.py` اکنون به Workflow Contracts متصل شده است تا ظرفیت چوب‌خط، محور ۰–۱۹، محور تقارن، مدل‌های ده‌تایی/یکی، کلید پاسخ، صفحهٔ ساعت و واحد نیمه‌پوشیده را در هر تغییر کنترل کند. نتیجهٔ آن فقط کنترل داخلی است و جای Source Trace/تأیید آموزگار را نمی‌گیرد.

## 16. نقشهٔ دیداری و تکمیل مرحله‌ای پایهٔ اول — ۱۰ دسامبر ۲۰۲۶

- Blueprint فارسی طراحی برای پنج جهان، ۲۵ بخش و ۵۲ مهارت در `docs/design/GRADE1_VISUAL_STAGE_BLUEPRINT_V0.1_FA.md` اضافه شد.
- نقشهٔ تصویری SVG پنج جهان و مسیر هفت‌مرحله‌ای هر درس در `docs/design/assets/grade1-five-worlds-and-seven-stages-v0.1.svg` ثبت شد.
- وضعیت منبع کاتالوگ `grade1_curriculum_map.v1.json` بدون تغییر باقی ماند: ۷ درس، ۴۱ Activity، ۴۹ رکورد Stage؛ ۱۸ مهارت دارای فعالیت Draft از ۵۲ مهارت؛ ۵ بخش دارای فعالیت Draft از ۲۵ بخش؛ محتوای Approved/Released صفر.
- جهان‌های ۲ تا ۵ در نقشهٔ فعلی همچنان Planned هستند. پیش‌نمایش‌های Native QA و کاربرگ‌های مستقل Draft به‌عنوان درس فعال یا محتوای تأییدشده معرفی نمی‌شوند.
- هیچ تغییری در Pilot Pack، شناسه و ترتیب ۴۱ Activity، StageMapهای Runtime، Renderer، Room v5، Progress، Resume یا دادهٔ کودک انجام نشد. هیچ Candidateی به مسیر عادی دانش‌آموز اضافه نشد.
- اعتبارسنجی محتوای موجود از طریق CI Contracts روی SHA مستندات جاری موفق بود: Run [48417520664](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48417520664).
- آخرین اجرای Android موجود برای SHA فنی `d09b20bce2ed32a363490f64423c5208fcad839a`: job اصلی Android موفق بود، اما job مستقل Emulator در Run [48417346430](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48417346430) با exit code 124 متوقف شد. لاگ تا تست ۱۸۷ از ۱۹۴ پیش رفته بود؛ این لاگ شکست assertion مشخصی را اثبات نمی‌کند و PASS نهایی Emulator نیز نیست.
- Gate بعدی: تثبیت زمان اجرای instrumentation/Emulator و گرفتن نتیجهٔ صریح `OK (194 tests)`؛ سپس Source Trace صفحه‌به‌صفحه، راهنمای معلم و تأیید آموزگار پیش از هر انتقال Candidate به Runtime/Release.

## 17. پیش‌نمایش بومی QA برای درس ترکیب گروه‌ها — ۱۰ دسامبر ۲۰۲۶

- صفحهٔ Compose مستقل `World2CombineVerticalSliceScreen.kt` برای Candidate درس `g1-world2-combine-001` اضافه شد. مسیر اختصاصی `WORLD2_COMBINE_VERTICAL_SLICE` فقط route داخلی QA است؛ از Home، نقشهٔ دانش‌آموز یا مسیر Pilot قابل انتخاب نیست.
- صفحه هر هفت مرحلهٔ StageMap را نشان می‌دهد: داستان؛ دست‌ورزی واقعی؛ بازنمایی دیداری؛ زبان/بیان نتیجه؛ تمرین هدایت‌شده؛ انتقال فیزیکی؛ مرور شواهد.
- چهار Candidate موجود حفظ شده‌اند: A1 ترکیب ۲+۱ با برگ، A2 تشخیص داستان پیوستن در برابر برداشتن، A3 ترکیب ۱+۲، A4 ترکیب ۱+۳. نماد جمع و الگوریتم جمع آموزش داده نمی‌شود.
- بردهای موجود `CombineGroupsBoard` و `StoryChoiceBoard` بازاستفاده شده‌اند. Undo/بازگردانی و بازنشانی برد ترکیب حفظ می‌شود؛ راهنمایی تمرین هدایت‌شده دو سطح دارد.
- مرحله‌های دست‌ورزی و انتقال با ابزار واقعی خارج از اپ هستند؛ دکمهٔ تأیید فقط یادآوری محلی در پیش‌نمایش است و Attempt، Progress یا Skill Evidence تولید نمی‌کند. مرور مرحلهٔ هفتم شواهد را جدا نشان می‌دهد و برچسب تسلط/نمرهٔ نهایی نمی‌سازد.
- تست Compose مستقل در `World2CombineVerticalSliceScreenTest.kt` مسیر هفت مرحله، گیت دست‌ورزی/انتقال، تعامل ترکیب، StoryChoice، پاسخ‌ها و راهنمایی دو سطحی را طی می‌کند.
- Validator اختصاصی `scripts/validate_native_world2_section06_combine_preview.py` به Contracts Workflow وصل شد؛ آن Validator هفت‌مرحله، Skill/Activity/Source Trace، پاسخ‌های جمع، تفکیک فعالیت فیزیکی، عدم دسترسی به Room و عدم نشت Candidate به Pack فعال را کنترل می‌کند. Contracts Run روی SHA `b59ed7649b13e4f534e5cf8153da0e2c6ff0bd4f` موفق شد: [Run 48572498408](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48572498408).
- تست instrumentation از ۱۹۴ به **۱۹۵** افزایش یافت و exact-count guard در `run-instrumentation-on-emulator.sh` و `validate_android_instrumentation_contract.py` هم‌زمان اصلاح شد.
- اجرای Android روی SHA `b59ed764...` یک خطای کامپایل مشخص در import غیرضروری `mergeDescendants` نشان داد؛ import حذف شده و اصلاح در SHA `4641c4dda9e18f8971555e0ef356d34d2131019d` ثبت شد. اجرای تازهٔ Contracts و Android برای همین SHA در حال شروع است: [Contracts 48572891986](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48572891986) و [Android 48572891865](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48572891865). تا پایان موفق Android/JUnit/Emulator، PASS ساخت یا instrumentation اعلام نمی‌شود.
- Pilot Pack `world-1-0.37.0-draft-001`، ۴۱ Activity فعال، StageMapهای Runtime، Rendererهای موجود، Room v5، Progress، Resume و شناسه‌های محتوای منتشرشده تغییر نکردند. Candidate بخش ۶ همچنان `design_draft_not_for_production` است و تأیید آموزگار/منبع هنوز Gate باز است.

### اقدام بعدی World 2

1. نتیجهٔ اجرای SHA `4641c4d...` را بررسی کن؛ به‌ویژه compile Kotlin، تست JUnit و suite مستقل Emulator با خلاصهٔ صریح `OK (195 tests)`.
2. اگر build و instrumentation موفق شدند، Native QA پیش‌نمایش درس برداشتن/باقی‌ماندهٔ بخش ۶ را بر پایهٔ Candidate موجود بساز؛ بدون نماد تفریق زودهنگام.
3. سپس پیش‌نمایش الگو و تقارن بخش ۶ و بعد از آن پیش‌نمایش‌های صفحه‌محور بخش‌های ۷ تا ۱۰ را با همین مرز Draft/QA توسعه بده.
4. هیچ‌یک از Previewها تا Source Trace/تأیید آموزشی/QA دسترس‌پذیری و تصمیم Release مستقل به Home/Pilot/Progress اضافه نشوند.

## ۱۸. پیش‌نمایش بومی QA برای درس برداشتن و یافتن باقی‌مانده — ۱۰ دسامبر ۲۰۲۶

**Candidate:** g1-world2-remove-001 · **Section:** 6 · **Skill:** MA-G1-SUB-001 · **Status:** Draft / QA-only

- صفحهٔ Compose مستقل World2RemoveVerticalSliceScreen.kt هر هفت Stage نقشهٔ درس را اجرا می‌کند. مسیر WORLD2_REMOVE_VERTICAL_SLICE فقط برای QA داخلی ثبت شده و در Home، نقشهٔ دانش‌آموز یا مسیر Pilot ورودی ندارد.
- چهار Activity موجود به‌ترتیب با RemoveObjectsBoard پوشش داده می‌شوند: A1 پنج برگ، برداشتن دو و باقی‌ماندن سه؛ A2 چهار مهره، برداشتن یک و باقی‌ماندن سه؛ A3 سه نشانگر، برداشتن دو و باقی‌ماندن یک؛ A4 دو برگ، برداشتن هر دو و باقی‌ماندن صفر.
- مرحلهٔ Hands-on با اشیای واقعی بیرون از اپ انجام می‌شود و هیچ Attempt دیجیتال ایجاد نمی‌کند. A2 فقط بیان نتیجه با اشیا و واژه‌هاست؛ نماد رسمی تفریق و الگوریتم آن در این Preview آموزش داده نمی‌شود.
- صفر در A4 صرفاً **بسط محصولی برای نمایش مجموعهٔ خالی** است. صفحات چاپی ۳۸ و ۴۰ با مفهوم برداشتن و ثبت مقدار باقی‌مانده هم‌راستا هستند، اما این صفحات درس مستقل صفر یا مثال ۲−۲ را مستقیماً آموزش نمی‌دهند.
- برچسب‌های RemoveObjectsBoard اکنون نام شیء را می‌پذیرند؛ مقدار پیش‌فرض «مهره» رفتار قبلی درس‌های دیگر را نگه می‌دارد. نام «برگ» و «نشانگر» نیز در متن و semantics صفحه‌خوان همگام است.
- تست Compose در World2RemoveVerticalSliceScreenTest.kt مسیر هفت مرحله و هر چهار مقدار پاسخ را طی می‌کند؛ scripts/validate_native_world2_section06_remove_preview.py نیز StageMap، Candidate، پاسخ حسابی، صفحه‌ردیابی، جدایی Runtime و مرز ادعای صفر را کنترل می‌کند. Validator به Contracts Workflow وصل شده است.
- با افزودن یک تست Compose، suite مورد انتظار Emulator از ۱۹۵ به **۱۹۶ تست** رسیده و exact-count guard در runner و validator متناظر به‌روزرسانی شده است.
- هیچ Candidateی به Pilot Pack فعال اضافه نشده؛ Release world-1-0.37.0-draft-001، ۴۱ Activity فعال، Room v5، Progress و Resume بدون تغییرند. محتوای Candidate و Preview همچنان Draft/QA-only است.
- در زمان ثبت این یادداشت، Build اصلی Android روی SHA قبلی 4641c4dda9e18f8971555e0ef356d34d2131019d موفق شده بود، اما Emulator همان اجرا هنوز در حال آزمون بود. SHA فعلی با Preview جدید باید جداگانه در Contracts، Gradle، Lint و Emulator تأیید شود.

### ادامهٔ اجرایی

1. CI روی HEAD جدید را تا پایان Android build و Emulator دنبال کن؛ انتظار دقیق OK (196 tests) است.
2. پس از تأیید فنی، Previewهای Draft دو درس الگو و تقارن بخش ۶ را مستقل بساز؛ بدون اتصال به Home یا Pilot.
3. بازبینی PDF منبع و تأیید آموزگار برای هر چهار Candidate، به‌ویژه گیت صریح بسط صفر در A4، پیش از هر تصمیم انتشار الزامی است.

## ۱۹. پیش‌نمایش بومی QA برای درس الگوی تکراری — ۱۰ دسامبر ۲۰۲۶

**Candidate:** g1-world2-repeat-pattern-001 · **Section:** 6 · **Skill:** MA-G1-PAT-001 · **Status:** Draft / QA-only

- صفحهٔ Compose مستقل World2RepeatPatternVerticalSliceScreen.kt هفت Stage نقشه را دنبال می‌کند؛ Story و Evidence بدون Activity می‌مانند، و دست‌ورزی مرحلهٔ دوم با کارت‌های فیزیکی قلب/برگ بیرون از اپ انجام می‌شود.
- پنج Candidate موجود حفظ شده‌اند: A1 ادامهٔ الگوی دوتایی قلب/برگ؛ A2 ادامهٔ واحد سه‌تایی برگ/ستاره/ستاره؛ A3 توصیف کلامی ترتیب ستاره/قلب/برگ؛ A4 ساخت فعال دو چرخهٔ برگ/قلب/قلب در شش جایگاه؛ A5 انتقال به واحد دوتایی قلب/ستاره.
- بردهای PatternStrip، PatternChoiceBoard و PatternConstructionBoard بازاستفاده می‌شوند. A4 ترتیب شش قطعه را با Tap می‌سازد و قابلیت بازگرداندن قطعه/شروع دوبارهٔ برد حفظ می‌شود؛ دو سطح Hint نیز در راهنمایی هدایت‌شده فعال‌اند.
- هر پنج Candidate محتوای اصیل محصول‌اند و فقط از نظر مفهوم الگوی تکراری به صفحهٔ چاپی ۳۹ بخش ۶ ردیابی می‌شوند؛ مثال‌های دیجیتال رونویسی کتاب نیستند. راهنمای تدریس معلم و تأیید آموزگار همچنان Gate باز است.
- مسیر WORLD2_REPEAT_PATTERN_VERTICAL_SLICE فقط QA داخلی است و در Home، نقشهٔ دانش‌آموز یا Pilot ورودی ندارد. صفحه از Room، Progress، Attempt و Skill Evidence تولیدی استفاده نمی‌کند؛ مرور پایانی صرفاً وضعیت محلی پیش‌نمایش است و Mastery Promotion ندارد.
- تست Compose مستقل در World2RepeatPatternVerticalSliceScreenTest.kt مسیر هفت مرحله، هر پنج Activity، انتخاب گزینه، ساخت شش‌جایگاهی و راهنمایی دو سطحی را طی می‌کند. Validator scripts/validate_native_world2_section06_pattern_preview.py به Contracts Workflow متصل شده است.
- با افزودن یک تست دستگاهی، شمارندهٔ دقیق Emulator از ۱۹۶ به **۱۹۷ تست** افزایش یافت و runner/validator متناظر هماهنگ شدند.
- در آخرین بررسی، Contracts روی SHA قبلی 348794655fd4137c80e29f88b536f59f0aa43fb2 PASS شده بود و Android build همان SHA نیز موفق شده بود؛ Job مستقل Emulator هنوز در حال اجرا بود. این نتیجه جایگزین CI نسخهٔ تازهٔ Preview الگو نیست.
- هیچ Candidateی به Pilot Pack فعال اضافه نشده؛ Release world-1-0.37.0-draft-001، ۴۱ Activity فعال، Room v5، Progress و Resume بدون تغییرند.

### ادامهٔ اجرایی

1. Contracts و Android/Emulator روی HEAD جدید را کامل کن؛ انتظار دقیق OK (197 tests) است.
2. Preview مستقل تقارن بخش ۶ در بخش ۲۰ افزوده شد؛ PAT-001 و GEO-004 در مهارت، تمرین و شواهد از هم جدا مانده‌اند.
3. تأیید آموزگار، بازبینی منبع چاپی صفحهٔ ۳۹ و QA دسترس‌پذیری TalkBack/RTL پیش‌شرط هر تصمیم انتشار باقی می‌مانند.

## ۲۰. پیش‌نمایش بومی QA برای درس تقارن نسبت به محور عمودی — ۱۰ دسامبر ۲۰۲۶

**Candidate:** g1-world2-symmetry-001 · **Section:** 6 · **Skill:** MA-G1-GEO-004 · **Status:** Draft / QA-only

- صفحهٔ Compose مستقل World2SymmetryVerticalSliceScreen.kt هفت Stage نقشهٔ درس را دنبال می‌کند. مرحلهٔ داستان و مرور شواهد Activity نیستند و مرحلهٔ دوم با کاغذ/شابلون بیرون از اپ انجام می‌شود.
- چهار Candidate موجود حفظ شده‌اند: دو خانهٔ آینه‌ای در A1، یک خانه در A2، سه خانه در A3 و سه خانه در چیدمان تازهٔ A4. همهٔ تمرین‌ها در شبکهٔ ۵×۵ با محور عمودی ستون سوم (axisIndex=2) اجرا می‌شوند.
- برد موجود SymmetryBoard بازاستفاده شده است؛ انتخاب خانه‌ها یکتا است و Undo/Reset موجود حفظ شده است. برچسب هر خانهٔ قابل انتخاب، سطر و ستون را برای TalkBack اعلام می‌کند. راهنمایی‌ها دو سطح دارند.
- Validator اختصاصی scripts/validate_native_world2_section06_symmetry_preview.py، محاسبهٔ دقیق بازتاب خانه‌ها حول ستون ۲ را با Candidateها تطبیق می‌دهد و پیوند Skill/Stage، منبع صفحهٔ چاپی ۴۲ و جدایی Runtime را کنترل می‌کند.
- تست Compose مستقل World2SymmetryVerticalSliceScreenTest.kt مسیر هفت مرحله و چهار مجموعهٔ بازتاب را طی می‌کند؛ Validator به Contracts Workflow متصل شده است.
- مسیر WORLD2_SYMMETRY_VERTICAL_SLICE فقط QA داخلی است و از Home، نقشهٔ دانش‌آموز یا Pilot قابل انتخاب نیست. صفحه هیچ Room، Attempt، Progress یا Skill Evidence تولیدی نمی‌نویسد؛ مرور نهایی نیز Mastery Promotion ندارد.
- با افزودن یک تست دستگاهی دیگر، شمارندهٔ دقیق Emulator از ۱۹۷ به **۱۹۸ تست** افزایش یافته و runner/validator متناظر هماهنگ شده‌اند.
- همهٔ چهار Activity همچنان original_product_content با Source Trace به صفحهٔ چاپی ۴۲ هستند؛ شبکه، مثال‌ها و پاسخ‌ها تألیف محصول‌اند، نه بازتولید تصویر یا تمرین کتاب. تأیید آموزگار و راهنمای تدریس هنوز Gateهای بازند.
- Pilot Pack world-1-0.37.0-draft-001، ۴۱ Activity فعال، Room v5، Progress و Resume دست‌نخورده‌اند. Candidate و Preview در وضعیت Draft/QA-only باقی می‌مانند.

### ادامهٔ اجرایی

1. Contracts، Android build/Lint و Emulator را روی HEAD جدید کامل کن؛ انتظار دقیق OK (198 tests) است.
2. QA واقعی TalkBack، RTL، اندازهٔ هدف لمسی و Reduce Motion را برای برد ۵×۵ انجام بده.
3. PDF رسمی صفحهٔ ۴۲ و راهنمای تدریس را با آموزگار بازبینی کن؛ تا تأیید GEO-004 این Slice وارد Runtime/Release نشود.
## ۲۱. قرارداد ایستای دسترس‌پذیری برای چهار پیش‌نمایش بخش ۶ — ۱۰ دسامبر ۲۰۲۶

- Validator جدید `scripts/validate_native_world2_section06_accessibility.py` به Contracts CI متصل شد تا قراردادهای منبع UI را از بازگشت رگرسیون محافظت کند.
- اندازهٔ هدف‌های اصلی لمس کنترل می‌شود: مهره‌های ترکیب و اشیای برداشتن/بازگرداندن حداقل ۴۸dp، خانه‌های تقارن ۴۸×۴۸dp، قطعه‌های الگو ۵۸dp، جایگاه‌های ساخت ۶۰dp و گزینه‌های الگو حداقل ۶۴dp. کنترل‌های پوستهٔ درس نیز حداقل ارتفاع ۴۸dp دارند.
- نام محلی اشیا/گزینه‌ها، نقش Button، وضعیت انتخاب/قرارگیری، مختصات سطر و ستون تقارن و برچسب کنترل‌های داستان/راهنما نیز در منبع بررسی می‌شوند.
- Contracts Run `48590650948` روی SHA `2d5d39b3...` با Success تمام شد؛ مرحلهٔ جدید `Validate touch-target and TalkBack source contracts for World 2 Section 6 previews` نیز PASS شد.
- این Validator **کنترل ایستای منبع** است؛ TalkBack واقعی، RTL روی دستگاه، Font Scale دوبرابر، کنتراست و آزمون کاربر همچنان Gateهای مستقل‌اند. شمار تست‌های instrumentation تغییر نکرده و دقیقاً ۱۹۸ است.
- هیچ محتوای Runtime، Pilot Pack، Activity فعال، Room v5، Progress، Resume یا Release در این مرحله تغییر نکرده است.
## ۲۲. اصلاح تعامل و پیمایش تست‌های چهار پیش‌نمایش بخش ۶ — ۱۰ دسامبر ۲۰۲۶

- گزارش نهایی Emulator Run `48584243130` نشان داد هر چهار تست هفت‌مرحله‌ای جدید در خط نخست کلیک Continue با `Semantic Node has no parent layout with a Scroll SemanticsAction` شکست می‌خورند. علت، scroll اجباری روی دکمهٔ ثابت «ادامه ماجراجویی» در `Scaffold.bottomBar` بود؛ ناحیهٔ scroll فقط محتوای مرکزی صفحه است.
- هر چهار فایل `World2*VerticalSliceScreenTest.kt` به helper `scrollIntoViewIfNeeded()` منتقل شدند. این helper ابتدا `assertIsDisplayed()` را امتحان می‌کند و فقط برای گرهٔ خارج از viewport، `performScrollTo()` را اجرا می‌کند؛ footer ثابت مستقیماً کلیک می‌شود.
- Validator ایستای `scripts/validate_native_world2_section06_accessibility.py` وجود کلیک مستقیم Continue و منع `performScrollTo()` روی footer را برای هر چهار فایل تست کنترل می‌کند.
- suite همچنان دقیقاً ۱۹۸ تست دارد. تغییر فقط در test source و Validator است؛ UI، Candidateها، StageMap، Pilot Pack و داده‌های Runtime تغییر نکرده‌اند.
- Build/Contracts روی SHA `2ec60dac4586bec37fbd1cc8b6d6648bae0beee2` در Runهای `48599086786` و `48599086682` در آخرین بررسی در حال اجرا بودند؛ نتیجهٔ Emulator پس از اصلاح هنوز تأیید نشده است.
- failureهای دیگر Run قبلی (World 3/Section 14) و crash خود Android System در Emulator جدا از این اصلاح باقی می‌مانند و نباید به‌عنوان شکست چهار درس بخش ۶ تفسیر شوند.
