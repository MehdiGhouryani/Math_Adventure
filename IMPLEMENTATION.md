# Math Adventure — Implementation Control Center

> **مرجع واحد برای ادامهٔ توسعه، وضعیت واقعی، اولویت‌ها و گزارش تحویل**
>
> آخرین ممیزی وضعیت مخزن: ۱۰ دسامبر ۲۰۲۶، ۰۱:۰۵ UTC  
> آخرین commit کد/تست: `31e893ed678fa0699d62516f4265adee85da2136` (فقط افزودن تست دسترس‌پذیری Home و الزام Suite=194؛ بدون تغییر Runtime)  
> HEAD شاخهٔ `main`: `dcf4905b0d9dfcce0c81c5d0eb0606f1e9213df5` (snapshot مستنداتی)؛ آخرین SHA فنی: `31e893ed678fa0699d62516f4265adee85da2136` (تست Home در ۳۲۰dp/RTL/Font Scale=2؛ Suite=194؛ CI در حال اجرا)  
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

## 3. وضعیت CI — snapshot دقیق ۱۰ دسامبر ۲۰۲۶، ۰۱:۰۵ UTC

**HEAD فعلی:** `dcf4905b0d9dfcce0c81c5d0eb0606f1e9213df5` (مستندات). آخرین SHA فنی `31e893ed678fa0699d62516f4265adee85da2136` است و فقط یک تست Compose دسترس‌پذیری Home و guard تعداد تست را اضافه می‌کند؛ Runtime/behavior و محتوای Pilot تغییر نکرده‌اند.

| SHA اجرا | بررسی | نتیجه | شاهد |
|---|---|---|---|
| `52083a6048b0fbee0ebd8b5ec5ee30d98d209068` | Contracts / repository checks | **PASS**؛ شامل کنترل timeout، live logs و الزام دقیق ۱۹۳ تست در همان SHA | [Run 48415144308](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48415144308) |
| `d5ba1092f0620b00b71887add09bcb249487e7d8` | Contracts / repository checks | **PASS** | [Run 48415323575](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48415323575) |
| `52083a6048b0fbee0ebd8b5ec5ee30d98d209068` | Android main job | **PASS**؛ lint، regression suites، compile/assemble، APKها و Snapshotهای Room | [Run 48415144377](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48415144377) |
| `31e893ed678fa0699d62516f4265adee85da2136` | Android pilot build | **In progress**؛ شامل تست جدید Home 320dp / RTL / 2.0x و suite دقیق ۱۹۴ تست | [Run 48417010913](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48417010913) |
| `dcf4905b0d9dfcce0c81c5d0eb0606f1e9213df5` | Contracts / repository checks | **Queued**؛ commit مستنداتی بعدی | [GitHub Actions](https://github.com/MehdiGhouryani/Math_Adventure/actions) |
| `31e893ed678fa0699d62516f4265adee85da2136` | Contracts / repository checks | **Queued/In progress**؛ شامل guard جدید ۱۹۴ تست | [Run 48417010968](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48417010968) |
| `52083a6048b0fbee0ebd8b5ec5ee30d98d209068` | room-instrumentation | **In progress**؛ Emulator در مرحلهٔ نصب packages؛ AndroidJUnitRunner هنوز آغاز نشده | [Run 48415144377](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48415144377) |
| `fc71e234609048bde92086c8d642a0ec868902ba` | Contracts / repository checks | **PASS** | [Run 48415439505](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48415439505) |
| `f49936b91d091af04c18f532fbd380eb5be1f6ef` | Contracts / repository checks | **In progress**؛ commit مستنداتی جاری | [Run 48415544719](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48415544719) |
| `fbdfd84df6efe9cb6cb51af9fb9fb5d629ea3be7` | Contracts / repository checks | **PASS**؛ کنترل timeout/live logging موفق شد؛ این SHA پیش از الزام صریح ۱۹۳ تست بود | [Run 48414939926](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48414939926) |
| `cf497422d3ba94d0a0d6a45e9e2696ea3c36057c` | Contracts / repository checks | **PASS**؛ Validator صفحات p107–p112 و محور مرکزی p109 | [Run 48410473728](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48410473728) |
| `cf497422d3ba94d0a0d6a45e9e2696ea3c36057c` | Android main job | **PASS**؛ lint، compile/assemble، APKها و ثبت Snapshotهای Room | [Android Run 48410473752](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48410473752) |

### اصلاح زیرساخت instrumentation

- کل job مستقل `room-instrumentation` از ۵۵ به **۹۰ دقیقه** افزایش یافته است؛ سقف داخلی Emulator boot برابر ۱۸۰۰ ثانیه و سقف AndroidJUnitRunner برابر ۲۴۰۰ ثانیه باقی مانده است. ۲۰ دقیقه نیز برای setup، نصب APK، upload گزارش و cleanup در نظر گرفته شده است.
- stdout/stderr مربوط به AndroidJUnitRunner با `tee` هم‌زمان در لاگ زندهٔ Actions و فایل `android/app/build/reports/androidTests/manual/room-instrumentation.log` ثبت می‌شود. کد خروجی process از `PIPESTATUS[0]` گرفته می‌شود تا موفقیت `tee` شکست Runner را پنهان نکند.
- در SHA `52083a6...` Runner دقیقاً **۱۹۳ تست** را لازم می‌دانست. از SHA `31e893e...` به بعد، تست Home در ۳۲۰dp/RTL/Font Scale=2 اضافه شد و Runner دقیقاً **۱۹۴ تست** را مطالبه می‌کند. خلاصهٔ `OK (194 tests)` شرط بستن گیت جدید است؛ تعداد کمتر یا بیشتر، خروجی موفق محسوب نمی‌شود و باید عمدی با تغییر Validator به‌روزرسانی شود.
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

- Runner با live logging، حفظ exit code واقعی process و الزام دقیق `OK (193 tests)` آماده است؛ قرارداد این تنظیم‌ها در Contracts کنترل می‌شود.
- روی SHA فنی `52083a6048b0fbee0ebd8b5ec5ee30d98d209068`، Contracts Run `48415144308` با Success کامل شد؛ Validator timeout/live logging، الزام دقیق ۱۹۳ تست و Validator Section16 همگی در آن اجرا شدند.
- Android Run `48415144377` روی SHA `52083a6...`، job ساخت را با Success تکمیل کرد: regression suite، lint، compile/assemble، تولید APK و ثبت Snapshotهای Room موفق‌اند. Artifact APKها نیز در همان Run موجود است.
- job مستقل `room-instrumentation` با شناسهٔ `148702253523` در آخرین بررسی In progress بود و مرحلهٔ نصب packages را اجرا می‌کرد؛ AndroidJUnitRunner هنوز شروع نشده و نتیجهٔ ۱۹۳ تست در دست نیست.
- اجرای instrumentation فقط زمانی موفق محسوب می‌شود که job مستقل Emulator Success شود و گزارش `OK (193 tests)` را نشان دهد. نبود گزارش یا timeout به معنی PASS نیست.

### 15.2 اولویت‌های اجرایی

1. نتیجهٔ Contracts، Android main و به‌ویژه `room-instrumentation` را روی SHA دقیق commit نگهداری بررسی کن. اگر همچنان timeout رخ داد، نام آخرین تست، مدت زمان اجرای آن و گزارش instrumentation را قبل از تغییر منطق تست تحلیل کن.
2. PDF رسمی C105 چاپ ۱۴۰۵ و راهنمای معلم را دریافت و تصاویر p106–p112 را به Page Locator دقیق متصل کن؛ نقش عمومی p106 به‌عنوان لوحهٔ آغازین از راهنمای رشد پشتیبانی می‌شود، اما تصویر دقیق و توصیف صف‌ها هنوز Source Trace نشده‌اند؛ p107–p112 نیز تا تأیید منبع/آموزگار Draft بمانند.
3. Source Trace و کاربرگ‌های مستقل p107–p112 را با آموزگار از نظر انطباق هدف، دقت ریاضی، بار شناختی، خوانایی چاپ و نیاز به ابزار فیزیکی بازبینی کن؛ اختلاف‌های Skill Graph را خودکار حل نکن.
4. فقط پس از Source Trace و تأیید آموزگار، برای Sliceهای تأییدشده Lesson Spec و StageMap بساز. هیچ Candidate وارد Pilot Pack، Home، Runtime یا Release نشود.
5. بستهٔ MVP پایهٔ اول را تثبیت کن؛ توسعهٔ هم‌زمان پایه‌های ۲ تا ۶، Backend و تغییر Schema خارج از این اولویت است.

### 15.3 مرز تغییر این commit

- سقف زمانی اجرای تست Emulator، فیلتر اجرای Android CI برای تغییرات صرفاً مستنداتی، اصلاح هندسی Draft p109، اصلاح Source Notes و اتصال Validator مستقل Section16 به Contracts ثبت شده‌اند. HEAD مستنداتی فعلی `c486e27e9b35cb7538fa9962d6d1eeca5f7bb63c` است؛ آخرین SHA فنی `cf497422d3ba94d0a0d6a45e9e2696ea3c36057c` در Contracts و Android main موفق بوده، اما Emulator در آخرین بررسی In progress بوده است.
- منطق اپ، Activityهای فعال، Rendererها، Pilot Pack، Room v5، Progress، Resume، دادهٔ کودک و محتوای Released تغییر نکرده‌اند؛ اصلاح p109 صرفاً در یک کاربرگ مستقل Draft و اسناد آن است.
- بازبینی ساختاری مستقل (بدون ادعای Source Trace رسمی): p107 دارای دو گروه پنج‌تایی و ۹ جایگاه یکی؛ p108 دو توالی ۰ تا ۱۹؛ p109 شبکهٔ ۱۱×۱۰ با محور دقیقاً مرکزی در ستون ششم و پنج ستون در هر سو؛ p110 دو تکیه‌گاه پنج‌تایی و چهار جایگاه انگشت برای هر جمع‌شونده؛ p111 ده مدل یک‌ده‌تایی+۰ تا ۹ یکی که با پاسخ‌نامهٔ آموزگار تطبیق داده شد؛ p112-A یازده کارت/جایگاه دور صفحه و محور ۰ تا ۱۲؛ p112-B دو میله با انتهای نیمه‌پوشیده و واحدهای هم‌اندازه. این کنترل ساختار/حساب است، نه تأیید منبع یا کیفیت چاپ.
- Validator ساختاری `scripts/validate_world4_section16_printables.py` اکنون به Workflow Contracts متصل شده است تا ظرفیت چوب‌خط، محور ۰–۱۹، محور تقارن، مدل‌های ده‌تایی/یکی، کلید پاسخ، صفحهٔ ساعت و واحد نیمه‌پوشیده را در هر تغییر کنترل کند. نتیجهٔ آن فقط کنترل داخلی است و جای Source Trace/تأیید آموزگار را نمی‌گیرد.
