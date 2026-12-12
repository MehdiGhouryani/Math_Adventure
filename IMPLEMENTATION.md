# Math Adventure — Implementation Control Center

> **مرجع واحد برای ادامهٔ توسعه، وضعیت واقعی، اولویت‌ها و گزارش تحویل**
>
> آخرین ممیزی وضعیت مخزن: ۱۲ دسامبر ۲۰۲۶  
> آخرین commit اصلاح UX: `0b1efb46e84bd8cafc79745ca514aef41847a672`  
> آخرین commit تست UI/RTL: `0b1efb46e84bd8cafc79745ca514aef41847a672`  
> آخرین commit کد/HEAD: `2f6cbec12c39c0b8942e2560cb14805de1129432`  
> Pilot/Runtime baseline: Release v0.37 · ۷ درس · ۴۱ Activity · ۴۹ Stage · Room v5  
> شاخهٔ توسعه: `main` — تغییرات مستقیم روی همین شاخه؛ بدون branch/PR مگر با تصمیم صریح مالک پروژه.

این فایل مرجع اجرایی روزانه است. برای دانستن «الان کجاییم؟»، «چه چیزی مهم‌تر است؟»، «چه چیزی ممنوع است؟» و «کار بعدی چیست؟» ابتدا همین فایل را بخوان. اسناد فنی/آموزشی پایین‌دست جزئیات تخصصی را نگه می‌دارند؛ وضعیت جاری و اولویت اجرا را از این فایل بگیر.

**یادداشت وضعیت:** وضعیت جاری CI در بخش ۳ و آخرین تحویل UX در بخش ۳۴ ثبت می‌شود؛ بخش‌های ۱۰ تا ۳۳ سوابق مرحله‌ای‌اند. نتیجهٔ CI را فقط به SHA دقیق همان Run نسبت بده.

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

## 3. وضعیت CI — snapshot ۱۲ دسامبر ۲۰۲۶

**آخرین SHA اصلاح UX و تست‌ها:** `0b1efb46e84bd8cafc79745ca514aef41847a672`
**آخرین SHA کد/HEAD:** `0b1efb46e84bd8cafc79745ca514aef41847a672`
**Contracts:** [Run 48923732592](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923732592) **PASS** روی HEAD فعلی.
**Android:** [Run 48923732514](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923732514)؛ Domain JUnit و Lint **PASS**، کامپایل تست و ساخت APK در حال اجراست.
**Emulator:** [Run 48923063620](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923063620) روی SHA `78d853e...`؛ Android main **PASS** و instrumentation در حال اجراست.

| SHA اجرا | بررسی | وضعیت و شاهد |
|---|---|---|
| `0b1efb46e84bd8cafc79745ca514aef41847a672` | Contracts / repository checks | **PASS**؛ [Run 48923732592](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923732592). |
| `0b1efb46e84bd8cafc79745ca514aef41847a672` | Android pilot build | **In progress**؛ [Run 48923732514](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923732514)؛ Domain JUnit و Lint PASS؛ compile/APK هنوز در حال اجراست. |
| `78d853eeeb0fcaa2c950d1a5607f868e09b1bc34` | Contracts / repository checks | **PASS**؛ [Run 48923063677](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923063677). |
| `78d853eeeb0fcaa2c950d1a5607f868e09b1bc34` | Android pilot build | **Android main PASS**؛ [Run 48923063620](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923063620)؛ Lint، compile tests، Debug/Release APK، SHA-256، upload و Room KSP موفق؛ Emulator instrumentation در حال اجراست. |
| `ee90e9b5f1418ca822f1dae879406e581bd0318e` | Contracts / repository checks | **PASS**؛ [Run 48912109618](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48912109618). |
| `ee90e9b5f1418ca822f1dae879406e581bd0318e` | Android pilot build | **Emulator FAIL**؛ [Run 48912109670](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48912109670)؛ ۵ مورد از ۲۰۴ تست UI در سه پیش‌نمایش شکست خوردند؛ این SHA پیش از اصلاح nested scrolling بود. |
| `66f35d68833b60b72a881332623978f7b304e4d7` | Contracts / repository checks | **PASS**؛ [Run 48911332023](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48911332023). |
| `66f35d68833b60b72a881332623978f7b304e4d7` | Android pilot build | **In progress**؛ [Run 48911332029](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48911332029). |
| `0e5bcf8eb18f4f5c46ddcd49e939e18d6fac7e24` | Contracts / repository checks | **PASS**؛ [Run 48911135289](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48911135289). |
| `d98ede006cde9bc07fc5ac686010d95143f45778` | Contracts / repository checks | **PASS**؛ [Run 48635034519](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48635034519)؛ گزارش وضعیت و Changelog نیز معتبرند. |
| `148d717c4cf972684f696876121e357fdc25da03` | Contracts / repository checks | **PASS**؛ [Run 48633755237](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48633755237)؛ guard متن خنثی گام‌های بدون امتیاز موفق شد. |
| `148d717c4cf972684f696876121e357fdc25da03` | Android pilot build | **Android main PASS**؛ [Run 48633755383](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48633755383)؛ JUnit، Lint، Compose test compile، ساخت/آپلود Debug و unsigned Release APK، SHA-256 و KSP Room موفق. Job مجزای Emulator تازه در مرحلهٔ نصب پکیج‌هاست. |
| `7cbeab75754c9cd0cf20bb656d6d0ef53fc2d201` | Android pilot build | **Android main PASS**؛ [Run 48631685244](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48631685244)؛ job Emulator همان SHA در اجرای instrumentation است. |

**قاعدهٔ گزارش:** Contracts یا Android main به‌تنهایی PASS کامل محصول نیست. گیت Emulator فقط با خلاصهٔ صریح `OK (204 tests)` روی SHA مربوطه بسته می‌شود.

### قرارداد و شمار تست‌ها

- مجموعهٔ فعلی دقیقاً **۲۰۴ تست instrumentation** دارد؛ تست صفحهٔ پایان درس موجود بازنویسی شد و تعداد تست‌ها افزایش نیافت.
- تست پایان درس، عرض ۳۲۰dp، RTL و Font Scale=2.0 را بررسی می‌کند؛ پرسش تأمل حفظ شده و دو اقدام پایین صفحه بدون اسکرول به محتوای اصلی قابل لمس‌اند.
- Runner از ۲۴۰۰ به **۳۰۰۰ ثانیه** افزایش یافت و exact-count guard از ۱۹۸ به **۲۰۴** همگام شد.
- job مستقل Emulator از ۹۰ به **۱۱۰ دقیقه** افزایش یافت؛ بودجه شامل ۱۸۰۰ ثانیه boot، ۳۰۰۰ ثانیه آزمون و ۲۰ دقیقه برای setup/reporting است.
- خروجی Runner همچنان با `tee` در لاگ زنده و فایل گزارش ثبت می‌شود و exit code اصلی ADB حفظ می‌گردد.

**قاعدهٔ گزارش:** تنها Success در job Emulator همراه خلاصهٔ صریح `OK (204 tests)` روی SHA جاری، گیت instrumentation را می‌بندد. Build یا Contracts به‌تنهایی PASS کل را ثابت نمی‌کند.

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
| P0 | Room/Compose/Accessibility instrumentation روی SHA `3bcaa36...` | Success در job Emulator و خلاصهٔ `OK (204 tests)` در [Run 48615281579](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48615281579) ثبت شود |
| P0 | Source Trace صفحه‌ای و تأیید آموزشی Draftها | مشاهدهٔ مستقیم صفحهٔ PDF چاپ ۱۴۰۵، ثبت Page Locator و تأیید آموزگار |
| P0 | حفاظت Release/Room | هیچ Candidate وارد Pack v0.37 نشود؛ Migration و Progress بدون تست دست‌کاری نشوند |
| P1 | چرخهٔ CNT-006/NUM-008 | تصمیم مکتوب متخصص آموزش؛ تا آن زمان هشدار حفظ شود |
| P1 | QA واقعی دسترس‌پذیری | TalkBack، RTL، فونت ۱٫۳/۲، دستگاه‌های واقعی و اندازه‌های مختلف ثبت شوند |
| P1 | پوشش ۵۲ مهارت / ۲۵ بخش | Crosswalk و Source Trace هر Activity؛ شکاف‌ها به‌صورت صریح باز بمانند |
| P1 | کیفیت ابزار تولید محتوا و صوت | ابزار محلی مطابق ADR-020؛ بدون افزودن CMS یا سرویس ابری |

## 7. ترتیب اجرایی بعدی — UX و تکمیل تجربه در اولویت

**اصل اجرا:** خروجی اصلی هر چرخه باید بهبود قابل مشاهده در تجربهٔ کودک باشد: مرحلهٔ آموزشی کامل‌تر، تعامل طبیعی‌تر، بازی دیداری جذاب‌تر، رابط ساده‌تر یا باگ رفع‌شده. تست، Validator، CI و مستندسازی ابزار اطمینان از همین خروجی‌اند؛ خودشان هدف چرخه محسوب نمی‌شوند.

1. **ممیزی تجربهٔ هفت‌مرحله‌ای:** هر ۷ درس فعال و Candidateهای در صف را مرحله‌به‌مرحله بررسی کن؛ برای Story، Hands-on، Visual Representation، Language/Symbol، Guided Practice، Transfer و Evidence مشخص کن کودک چه می‌بیند، چه کاری انجام می‌دهد، چه بازخوردی می‌گیرد و چه چیزی هنوز ناقص/صرفاً متنی/تکراری است.
2. **تکمیل یک Vertical Slice مرجع:** یک درس پایه را از ورود به داستان تا مرور پایانی با صحنهٔ اختصاصی، ابزار دیداری، تعامل قابل لمس، بازخورد و انتقال کامل کن؛ پس از تثبیت الگو، اجزای قابل استفاده را به درس‌های دیگر تعمیم بده. اولویت با تکمیل تجربهٔ موجود است، نه افزودن فعالیت‌های پراکنده.
3. **تکمیل بصری هر Stage:** Story باید موقعیت و شخصیت قابل فهم داشته باشد؛ Hands-on و Transfer باید مواد و گام‌های واقعی را تصویری و روشن نشان دهند؛ Visual باید برد اختصاصی مفهوم داشته باشد؛ Language/Symbol نماد را در زمان درست و تدریجی معرفی کند؛ Guided Practice راهنمایی مرحله‌ای و تلاش دوباره داشته باشد؛ Evidence یک مرور تصویری صادقانه از کار کودک باشد.
4. **گیمینگ معنادار:** از مأموریت و روایت، شخصیت راهنما، جمع‌آوری/ساختن، کشف، پیشرفت دیداری، انیمیشن‌های کوتاه و جشن موفقیت استفاده کن؛ امتیاز، ستاره یا حرکت تزئینی را جایگزین یادگیری نکن. زمان‌سنج، تنبیه، قفل بی‌دلیل، Drag اجباری و بازخورد شرم‌آور ممنوع‌اند.
5. **بهبود UI/UX و رفع باگ در همان مسیر:** تراکم متن و اجزای هم‌زمان را کم کن؛ در هر صفحه یک اقدام اصلی، دستور کوتاه، سلسله‌مراتب دیداری روشن، فارسی/RTL درست، هدف لمس حداقل ۴۸dp، اسکرول قابل پیش‌بینی و وضعیت‌های واضح حفظ شود. باگ‌های لمس، ناوبری، وضعیت، بازیابی، چیدمان و انیمیشن هم‌زمان با کار همان صفحه رفع شوند.
6. **گسترش به درس‌ها و جهان‌های باقی‌مانده:** پس از تثبیت Vertical Slice مرجع، Stageهای ناقص را با ترتیب برنامهٔ درسی تکمیل کن. Candidateهای فاقد Source Trace تصویری/تأیید آموزگار Draft می‌مانند و بدون مجوز وارد Pilot Pack نمی‌شوند.
7. **QA متناسب با تغییر، نه به‌جای آن:** برای هر برش، تست مسیر واقعی کودک، RTL، عرض ۳۲۰dp، فونت بزرگ، Reduce Motion و semantics را اجرا کن؛ سپس Contracts، JUnit، Lint، Build و Emulator را متناسب با ریسک اجرا کن. هیچ تستی برای سبزکردن CI حذف یا Skip نشود. TalkBack/دستگاه واقعی و مشاهدهٔ کودک/والد گیت‌های مستقل باقی می‌مانند.

**قاعدهٔ انتخاب کار بعدی:** اگر یک باگ یا نقص دیداری/تعامل مستقیم در مسیر کودک وجود دارد، آن را پیش از توسعهٔ تست‌های صرفاً زیرساختی یا مستندسازی غیرضروری اصلاح کن؛ مگر آنکه زیرساخت مانع اجرای همان اصلاح باشد.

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
| 2026-12-10 | Contracts و static guards برای UX اصلاح‌شده PASS شدند | [Run 48615281608](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48615281608) و [Run 48615609535](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48615609535) | PASS؛ Android build و Emulator همچنان باز |
| 2026-12-10 | ساده‌سازی پایان درس، CTA ثابت، تست ۳۲۰dp/RTL/فونت ۲ برابر؛ همگام‌سازی Runner با ۲۰۴ تست | UI/test: `e77a0e9`؛ guard: `3bcaa36`؛ [Contracts 48615281608](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48615281608)، [Android 48615281579](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48615281579) | CI در حال اجرا؛ TalkBack و کاربر واقعی باز |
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

**Snapshot: ۱۰ دسامبر ۲۰۲۶ — آخرین اصلاحات instrumentation**

- HEAD فعلی `main`: `abc8380057108e858ec12adace18dd57f3e63e50`. این commitها اصلاح‌های Renderer و تست‌های موجود World 3/Section 14 را ثبت کرده‌اند؛ SHA دقیق آخرین تغییرات را باید مبنای اجرای CI همان HEAD گرفت.
- Run قبلی `48584243130` روی ۱۹۸ تست، ۱۳ failure ثبت کرد و در نهایت با `INSTRUMENTATION_ABORTED: System has crashed` پایان یافت. چهار failure اول مربوط به اسکرول اجباری روی footer ثابت تست‌های World 2 Section 6 بود؛ بقیه در تست‌های قدیمی World 3/Section 14 بودند.
- اصلاح‌های ثبت‌شده در HEAD: renderer بومی `grid.point`؛ بستن متد تست مستقل صفحهٔ ۹۸؛ اسکرول معادلهٔ صفحهٔ ۹۴؛ جست‌وجوی substring در خلاصهٔ صفحه‌های ۸۷ و ۹۱؛ انتخاب پاسخ ۶ در تست صفحهٔ ۸۸؛ و assertهای تشخیصی تعداد خانه‌های آینه‌ای صفحهٔ ۸۳ و ۹ برگ صفحهٔ ۸۱.
- `scripts/validate_android_foundation.py` وجود شاخهٔ `grid.point -> Canvas(modifier = modifier)` را کنترل می‌کند تا شناسهٔ داراییِ قابل‌استفاده بدون Renderer به کد برنگردد.
- چهار تست بخش ۶ همچنان از helper `scrollIntoViewIfNeeded()` استفاده می‌کنند و footer ثابت را مستقیم کلیک می‌کنند. این اصلاح صرفاً در instrumentation source است.
- اجرای Android main روی SHA `2ec60dac...` در Run [48599086786](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48599086786) PASS شد، اما Emulator همان اجرا در آخرین بررسی In progress بود و خلاصهٔ نهایی ۱۹۸ تست در دسترس نبود.
- آخرین HEAD فعلی در Run Contracts [48601197567](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48601197567) و Android [48601197545](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48601197545) هنوز Queued است؛ هیچ نتیجهٔ PASS برای این HEAD اعلام نمی‌شود.
- شمار exact instrumentation هنوز **۱۹۸ تست** است. فقط گزارش `OK (198 tests)` همراه با Success در Job Emulator گیت دستگاهی را می‌بندد؛ خطاها/Assertionها نباید حذف یا تضعیف شوند.

### 15.2 اولویت‌های اجرایی

1. Contracts و Android main را روی HEAD `abc838...` اجرا و تأیید کن؛ بعد Job Emulator همان SHA را تا گزارش instrumentation کامل دنبال کن. در صورت شکست، گزارش جدید را با فهرست ۱۳ failure Run قبلی مقایسه کن و فقط ایرادهای باز را اصلاح کن.
2. به‌ویژه assertهای تشخیصی صفحهٔ ۸۳ و ۸۱ باید نتیجهٔ واقعی شمارش سلول‌ها/برگ‌ها را روشن کنند؛ اگر تعداد کامل است اما Continue قفل می‌ماند، evaluator و state transition را اصلاح کن، نه اینکه assertion را حذف کنی.
3. PDF رسمی C105 چاپ شانزدهم ۱۴۰۵ و راهنمای معلم را برای صفحات ۳۸، ۳۹ و ۴۲ تصویری تطبیق بده. A4 درس باقی‌مانده (۲−۲=۰) بسط محصولی است؛ الگوها و شبکه‌های تقارن نیز مثال‌های تألیفی‌اند، نه رونویسی کتاب.
4. QA عملی TalkBack، ترتیب فوکوس RTL، اندازهٔ هدف لمسی، Font Scale بزرگ، Reduce Motion و مشاهدهٔ کودک روی دستگاه واقعی را انجام بده؛ Validator استاتیک/Emulator جای این گیت‌ها را نمی‌گیرند.
5. هر چهار Candidate را جداگانه با آموزگار بازبینی کن. تا تکمیل منبع، تأیید آموزشی، دسترس‌پذیری و تصمیم انتشار، هر چهار مورد Draft/QA-only بمانند.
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
## ۲۳. اصلاح‌های تکمیلی QA برای تست‌های قدیمی World 3 و Section 14 — ۱۰ دسامبر ۲۰۲۶

- Run `48584243130` ۱۳ failure ثبت کرده بود. پس از اصلاح چهار failure اسکرول Section 6، ۹ مورد باقی‌مانده در تست‌های قدیمی شناسایی شدند؛ بخش مهمی از علت‌ها، selector ناقص، شرط مرحلهٔ دیجیتالِ تکمیل‌نشده، امضای نامعتبر متد JUnit و Renderer نداشتن asset بودند.
- `CountingObjectToken` اکنون `grid.point` را با Canvas رسم می‌کند؛ Validator Foundation وجود همین Renderer را enforce می‌کند. تست صفحهٔ ۹۴ سه‌قاب دیگر نباید به خطای `Unsupported counting object asset` برخورد کند.
- تست‌های صفحهٔ ۹۸ اکنون دو متد مستقل دارند؛ تست صفحهٔ ۸۸ پاسخ A4 یعنی ۶ را پیش از تکمیل گیت نوشتن فیزیکی انتخاب می‌کند؛ تست‌های صفحهٔ ۸۷ و ۹۱ از substring برای متن‌های داخل کارت استفاده می‌کنند.
- تست صفحهٔ ۹۴ معادلهٔ Stage چهارم را به‌صورت scroll-aware می‌سنجد. تست تقارن صفحهٔ ۸۳ و شمارش صفحهٔ ۸۱ نیز تعداد انتخاب/برگ‌ها را مستقیماً assert می‌کنند تا state و evaluator قابل تشخیص باشند.
- شمار instrumentation تغییر نکرده و ۱۹۸ است. نتیجهٔ این اصلاح‌ها تنها پس از Build، Contracts و اجرای موفق Emulator روی HEAD `abc838...` قابل تأیید است؛ Runهای `48601197545` و `48601197567` در آخرین snapshot هنوز Queued بودند.
- هیچ Candidate آموزشی، Activity فعال، Pilot Pack، Room v5، Progress، Resume یا Release در این اصلاحات تغییر نکرده است.

## 30. یکدست‌سازی زبان Home و صفحهٔ پایان مسیر — ۱۰ دسامبر ۲۰۲۶

- Home: متن دکمهٔ مرور «انتخاب بازی» شد؛ پس از تکمیل همهٔ درس‌ها CTA «بازی دوباره» است. حالت خالی باغ و توصیف پیشرفت راهنما نیز از «فعالیت/تمرین» به «بازی» تغییر کردند.
- متن مأموریت سه‌گانه و توضیح نشان پایان درس در `LearningEngagementBuilder` با «بازی» یکدست شد؛ محاسبهٔ تعداد تکمیل‌ها/نشان‌ها و داده‌های منبع ثابت ماند.
- متن توضیح نشان در کارت پیشرفت ساده شد. `CompletionScreen` تعداد پاسخ‌های درست را به شکل کودک‌فهم نمایش می‌دهد، CTA مرور با «بازی» هماهنگ شد و جملهٔ فنی تسلط/پیشرفت پایدار به جملهٔ کوتاه دربارهٔ همان نوبت تغییر یافت.
- دو تست موجود در `DomainActivityBoardsTest` تقویت شدند؛ هیچ متد تستی اضافه/حذف نشد و suite دقیقاً ۲۰۴ است. تست Home و Review در RTL، ۳۲۰dp و فونت بزرگ اجرا می‌شود؛ Review حداقل ارتفاع لمس ۴۸dp را نیز assert می‌کند.
- Static contract جدید copy Home، mission/badges، Review و Completion را enforce می‌کند.
- Contracts [Run 48627524951](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48627524951) روی SHA `e183a74...` **PASS** شد. دو اجرای بعدی به‌دلیل mismatch در رشته‌های static guard (نه UI/Kotlin) Fail شدند و در `e5338e9` و `de17996` اصلاح شدند. Contracts روی guard نهایی در [Run 48628456792](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48628456792) **PASS** شد. Android [Run 48627525020](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48627525020) job اصلی را **PASS** کرده: محیط، JUnit دامنه، Lint، کامپایل تست‌های Compose، ساخت/آپلود APKهای Debug و unsigned Release و SHA-256. Job مجزای Emulator هنوز در مرحلهٔ نصب پکیج‌هاست. Android تازه [Run 48628457059](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48628457059) JUnit دامنه را PASS کرده و در Lint است.

## 29. یکدست‌سازی زبان کتابخانهٔ مرور — ۱۰ دسامبر ۲۰۲۶

- توضیح کتابخانه، توصیف راهنمای تصویری، حالت خالی، شمار بازی‌های هر درس و برچسب هر ردیف با واژهٔ کودک‌محور «بازی» یکدست شدند.
- تست موجود `reviewLibraryUsesChildFacingGameLanguageForEmptyAndAvailableGames` در RTL، حالت خالی، نمایش یک بازی، شمار و نام ردیف و callback انتخاب را بررسی می‌کند.
- شمار instrumentation همان ۲۰۴ است؛ تست موجود گسترش یافت و تست جدیدی اضافه نشد. Static contract نیز نبود اصطلاح‌های قدیمی را برای Review Library enforce می‌کند.
- کد: `428d9fc...`؛ تست: `3c78aeb...`؛ guard: `c85e06a...`. Android [Run 48626515869](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626515869) و Contracts [Run 48626515984](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626515984) هنوز در حال اجرا هستند؛ هر دو روی SHA تست `3c78aeb...` هستند و guard commit بعدی هنوز پوشش CI تأییدشده ندارد.

## 28. یکدست‌سازی زبان کودک‌محور صفحهٔ بازی — ۱۰ دسامبر ۲۰۲۶

- CTA پاسخ درست از «فعالیت بعدی» به «بازی بعدی» تغییر کرد؛ حالت توقف و بازگشت به‌ترتیب «بازی متوقف شده است» و «ادامهٔ بازی» شدند.
- عنوان مرور و متن‌های صفحه‌خوان ماسکات نیز با واژهٔ «بازی» هماهنگ شدند.
- `validate_android_foundation.py` متن‌های جدید را enforce می‌کند و همچنان بررسی می‌کند که Resume در Compose، ViewModel را همگام کند.
- هیچ تغییر منطقی در Pause/Resume، Hint، Feedback، Answer Evaluation، Progress، Activity IDs، Pack v0.37 یا Room v5 ایجاد نشد. شمار instrumentation همان ۲۰۴ است.
- Android روی کد جدید در [Run 48626086555](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626086555) در حال اجراست.

## 27. یکدست‌سازی واژگان کودک‌محور در نقشه — ۱۰ دسامبر ۲۰۲۶

- شمار پیشرفت باغ، تعداد بازی‌های هر جهان، شمار تکمیل هر بخش و هر درس در مسیر به «بازی» تغییر کرد؛ متن صفحه‌خوان نیز همین واژه را اعلام می‌کند.
- تست Compose موجود در RTL، stateDescription پیشرفت، تعداد بازی جهان و نبود واژه‌های «تمرین» و «فعالیت» در متن کودک‌محور نقشه را بررسی می‌کند.
- تعداد instrumentation همان ۲۰۴ است؛ تست جدید اضافه نشده و هیچ تستی حذف یا skip نشده است.
- فقط متن و semantics تغییر کردند؛ محاسبات، Activity IDها، ترتیب درس، منبع محتوایی، Pilot Pack، Progress، Resume و Room v5 دست‌نخورده‌اند.
- Android تازه روی SHA `7d653a6...` در [Run 48625627100](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48625627100) در حال اجراست.

## 26. ساده‌سازی متن مسیر یادگیری کودک — ۱۰ دسامبر ۲۰۲۶

- شمار تکمیل در `LearningTrailCard` و `LessonTrailRow` با واژهٔ قابل‌فهم‌تر «بازی» نمایش داده می‌شود؛ متن فنی «فعالیت» از این خلاصه حذف شد.
- جملهٔ خام «برای n مهارت، نمونه پاسخ ثبت شده است» از ردیف کودک حذف شد تا شمار شواهد داخلی با مفهوم تسلط اشتباه نشود و بار خواندن کم بماند.
- `skillsWithEvidence` و Attempt/SkillEvidence در مدل و محاسبه حذف نشده‌اند؛ فقط در نمای کودک نمایش داده نمی‌شوند. طراحی معماری مسیر یادگیری نیز با این مرز همگام شد.
- تست Compose موجود در RTL/فونت ۱٫۵، درس دارای evidence را در مسیر فشرده می‌سازد و نبود متن خام شواهد را بررسی می‌کند. شمار suite همچنان ۲۰۴ است.
- Pilot Pack، Activity IDها، پاسخ‌ها، ارزیابی، Room v5، Progress و Resume بدون تغییرند.
- CI روی SHA `5417acc`: Contracts [Run 48617799660](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617799660) و Android [Run 48617799427](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617799427) در زمان ثبت در حال اجرا هستند.

## 25. خلاصه‌سازی کارت پاداش در Home — ۱۰ دسامبر ۲۰۲۶

- Home اکنون `LearningEngagementCard` را در حالت compact نمایش می‌دهد: عنوان و ستاره‌ها در نمای اولیه باقی می‌مانند؛ مأموریت و مجموعهٔ نشان‌ها فقط با «جزئیات» باز می‌شوند.
- کارت در حالت expanded همان جزئیات قبلی را نشان می‌دهد؛ هیچ مأموریت، نشان یا دادهٔ پیشرفت حذف نشده است.
- semantics صفحه‌خوان با حالت نمایشی هماهنگ است: در حالت بسته فقط خلاصه و راه بازکردن جزئیات اعلام می‌شود؛ در حالت باز شرح ستاره، مأموریت و نشان‌ها خوانده می‌شود. دکمه وضعیت باز/بسته دارد.
- تست RTL با Font Scale=1.5 اکنون باز/بسته‌شدن جزئیات و توضیح دسترس‌پذیری را بررسی می‌کند. تعداد instrumentation افزایش پیدا نکرده و همچنان ۲۰۴ تست مورد انتظار است.
- وضعیت CI برای SHA `60a3965...`: Contracts و Android هر دو در حال اجرا هستند؛ [Contracts 48617507159](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617507159)، [Android 48617507047](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617507047).
- Pilot Pack، Activityها، منطق پاسخ، Progress، Resume و Room v5 تغییر نکردند.

## 24. ممیزی و اصلاح UX — ۱۰ دسامبر ۲۰۲۶

- ممیزی ایستای صفحه‌های Home، Curriculum Map، Lesson Intro، Pilot Activity، Lesson Complete و Review Library در `docs/status/UX_AUDIT_2026-12-10.md` ثبت شد.
- Lesson Complete اکنون متن کوتاه‌تر کودک‌فهم، ماسکات کوچک‌تر، خلاصهٔ تأمل یکپارچه و CTA ثابت `بریم بازی بعدی!` دارد؛ بازگشت به خانه نیز در نوار ثابت پایین قابل دسترسی است.
- تست Compose موجود در عرض ۳۲۰dp، RTL و Font Scale=2.0 بازنویسی شد تا سؤال تأمل، CTA ثابت و دکمهٔ خانه را بررسی کند.
- متن فنیِ یادداشت نگهداری تلاش‌ها حذف شد؛ callback قبلی `onContinue` و ثبت milestone مربوط به `learning_evidence` در Navigation حفظ شده است.
- Runner با ۲۰۴ تست واقعی و timeout سه‌هزارثانیه‌ای هماهنگ شد؛ job مستقل Emulator اکنون ۱۱۰ دقیقه است. CI تازه روی SHA `3bcaa36...` در بخش ۳ ثبت شده و هنوز در آخرین snapshot In progress است.
- Pilot Pack، Activity IDها، جواب‌ها، Room v5، Progress، Resume و محتوای آموزشی فعال تغییر نکردند.
- گیت‌های باز: TalkBack و Switch Access واقعی، کنتراست/دستگاه، مشاهدهٔ کودک و والد، انتخاب نهایی ماسکات و تأیید آموزشی Candidateها.

## 31. تکمیل دسترس‌پذیری نوار مراحل — ۱۰ دسامبر ۲۰۲۶

- متن‌های TalkBack در `WorldStageProgressBar` از «فعالیت» به «بازی» تغییر کردند؛ وضعیت گام کامل، بدون بازی مستقل، بدون امتیاز و کار با ابزار واقعی کودک‌فهم شد.
- گام `evidence_summary` در نمای کودک با عنوان «مرور یادگیری» نمایش داده می‌شود؛ متن فنی «شواهد یادگیری/ارزیابی مستقل» از این semantics حذف شد.
- مراحل عینی به‌جای اصطلاح فنی Attempt، عبارت «بدون ثبت پاسخ در برنامه» را اعلام می‌کنند. عنوان مرحلهٔ مرور در Header صفحهٔ Pilot هم با همان متن هماهنگ شده است.
- تست موجود `unscoredStagesAreNotMarkedAsDigitallyCompletedWhenProgressMovesForward` گسترش یافت: شمار بازی جاری، آشنایی با درس، کار با ابزار واقعی و مرحلهٔ مرور یادگیری را assert می‌کند.
- تست تازه‌ای اضافه نشد؛ instrumentation همان ۲۰۴ تست است. هیچ منطق تکمیل، Activity ID، پاسخ، Progress، Resume، Pilot Pack یا Room v5 تغییر نکرد.
- متن گام‌های بدون امتیاز عمداً ادعای «انجام شد» نمی‌کند؛ صفحه‌خوان صرفاً نوع گام را می‌گوید (مثلاً «گام کار با ابزار واقعی» یا «گام آشنایی با درس»). این کار از نسبت‌دادن شواهد تأییدنشده به کودک جلوگیری می‌کند.
- Contracts روی guard نهایی `148d717...` **PASS** شد: [Run 48633755237](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48633755237). Android روی همین SHA در [Run 48633755383](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48633755383) نیز Main PASS است؛ Emulator تازه در حال نصب پکیج‌هاست. Android قبلی روی SHA `7cbeab7...` در [Run 48631685244](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48631685244) هم Main PASS دارد؛ Emulator آن همچنان در instrumentation است.
- این مرحله با Compose semantics و static contracts بررسی شده است؛ تست دستی TalkBack/Switch Access یا QA بصری ادعا نمی‌شود.

## 32. اصلاح بازخورد کودک‌محور و بردهای تقارن Responsive — ۱۲ دسامبر ۲۰۲۶

- پاسخ صحیح تمرین اول الگوی تکراری دیگر بلافاصله کودک را به پرسش دوم نمی‌برد؛ بازخورد درست روی صفحه می‌ماند و دکمهٔ روشن «تمرین بعدی» مرحلهٔ فرعی را با انتخاب کودک عوض می‌کند. تست موجود این مکث و اقدام را پوشش می‌دهد.
- برد مشترک تقارن سلول‌های واقعی ۴۸×۴۸dp را حفظ می‌کند؛ شبکه‌های ۷×۷ و بزرگ‌تر در عرض کم به‌صورت افقی پیمایش می‌شوند. wrapperهای عرض ثابت ۳۶۰dp از پیش‌نمایش‌های صفحه‌های ۸۳/۸۹ و Section14 حذف شدند تا خود برد مسئول پیمایش باشد.
- تست موجود صفحهٔ ۸۹ اکنون در RTL و عرض ۳۲۰dp اجرا می‌شود و سلول انتهایی سمت راست را از طریق پیمایش افقی بررسی می‌کند؛ خود نوار پیمایش و شبکه هر دو LTR هستند تا جهت جدول در رابط فارسی پایدار بماند.
- شمارش نه برگ در صفحهٔ ۸۱ اکنون فقط یک برچسب پیشرفت دارد. دو Hint شمارش با دستور «از هر برگ می‌توان شروع کرد» هماهنگ شدند و تست موجود هر دو Hint و قفل‌ماندن Continue را بررسی می‌کند.
- وضعیت‌های دست‌ورزی و نوشتن ۱۰ در خلاصهٔ صفحهٔ ۸۸ از هم جدا نمایش داده می‌شوند؛ مرحلهٔ انتقال نیز روشن می‌گوید نوشتن ۱۰ یک‌بار دیگر و پس از بازی‌های دیداری تکرار می‌شود.
- برچسب پیشرفت تکراری صفحهٔ ۸۹ حذف شد؛ شمار انتخاب فقط از برد مشترک خوانده می‌شود.
- Lint روی SHA `2548304...` خطای `UnusedBoxWithConstraintsScope` گرفت؛ علت، باقی‌ماندن scope غیرضروری در برد تقارن بود. در SHA `66f35d6...` آن wrapper به `Box` تبدیل شد و استفادهٔ مستقل BoxWithConstraints در Renderer دیگر حفظ شد.
- اصلاحات فقط UI، متن راهنما و تست‌های موجودند؛ تست جدیدی اضافه/حذف نشده و شمار suite همان ۲۰۴ است. Pilot Pack v0.37، ۴۱ Activity فعال، Stage/Activity IDها، Answer Evaluation، Room v5، Progress، Resume و محتوای آموزشی تغییر نکردند.
- Contracts [Run 48912109618](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48912109618) روی SHA `ee90e9b...` **PASS** شد. Android [Run 48912109670](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48912109670) روی همان SHA هنوز در حال اجراست؛ PASS نهایی Android/Emulator هنوز ادعا نمی‌شود.

## 34. رفع nested scrolling در شمارش و تکمیل هدف لمس صفحهٔ ۹۰ — ۱۲ دسامبر ۲۰۲۶

- در `ActivityPromptRenderer`، نمایش ثابت `CountSequence` از `LazyVerticalGrid` داخلی به `FlowRow` دوستونه تغییر کرد؛ اسکرول عمودی فقط در اختیار `LessonStageScaffold` است. این کار از گیرکردن لمس در اسکرول تو‌در‌توی صفحهٔ ۸۱ جلوگیری می‌کند و ارتفاع شبکهٔ ۹تایی را نیز کمتر می‌کند.
- تست‌های موجود صفحهٔ ۸۳ و ۹۸ پیش از لمس خانه‌ها، اسکرول عمودی صفحه را تا عنوان «محور تقارن» انجام می‌دهند؛ سپس پیمایش افقی شبکه فقط برای محور X استفاده می‌شود.
- در `GridPatternContinueBoard` صفحهٔ ۹۰، مربع دیداری همچنان ۲۹×۳۵dp است اما Box تعاملی/دسترس‌پذیری ۴۸×۴۸dp دارد. تست موجود اکنون در عرض ۳۲۰dp اجرا می‌شود، ستون‌های خارج از دید را اسکرول می‌کند و حداقل عرض/ارتفاع لمس را assert می‌کند. Static contract همین حداقل ۴۸dp را enforce می‌کند.
- صفحهٔ ۹۰ همچنان Candidate/StageMap از نوع Draft است و به Pilot Pack فعال اضافه نشده است؛ Release v0.37، ۷ درس، ۴۱ Activity، ۴۹ Stage، Room v5، Progress و Resume بدون تغییرند.
- شمار instrumentation همان ۲۰۴ است؛ تست جدید اضافه یا حذف نشده و سناریوهای موجود گسترش یافته‌اند.
- Contracts [Run 48923063677](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923063677) روی SHA `78d853e...` **PASS** شد. Android main روی همین SHA **PASS** شد و Emulator [Run 48923063620](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923063620) در حال اجرای ۲۰۴ تست است.
- اصلاح لمس ۴۸dp صفحهٔ ۹۰ در SHA `0b1efb4...` با Contracts [Run 48923732592](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923732592) **PASS** شد؛ Android [Run 48923732514](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923732514) تا این snapshot، Domain JUnit و Lint را PASS کرده و در مرحلهٔ compile/APK است.
- Emulator قبلی روی SHA `ee90e9b...` پنج failure داشت؛ این نتیجه قبل از اصلاح nested scrolling ثبت شد. نتیجهٔ جدید باید جداگانه بررسی شود؛ PASS نهایی Emulator هنوز ادعا نمی‌شود.

## 35. تکمیل تست مسیرهای انتخابی Renderer — ۱۲ دسامبر ۲۰۲۶

- تست‌های موجود `DomainActivityBoardsTest` از فراخوانی مستقیم Board به مسیر واقعی `ActivityPromptRenderer` ارتقا یافتند: ShapeQuestion (گوشه/میله/لبه)، CategorySort چندشیء و NumberNeighbor.
- تست‌ها اکنون callbackهای واقعی renderer را assert می‌کنند: پاسخ عددی، پاسخ انتخابی، ذخیرهٔ Draft و بازسازی assignmentها. تست‌های StoryChoice و Pattern construction از قبل مسیر Renderer را پوشش می‌دادند.
- تعداد تست‌های instrumentation تغییر نکرده و همچنان ۲۰۴ است؛ هیچ تستی skip یا حذف نشده. ردیف ماتریس کیفیت از Pending به Partial تغییر کرد؛ اجرای کامل روی Emulator هنوز گیت نهایی است.
- این تغییرات قرارداد پاسخ، محتوای Pilot Pack، Room، Progress و Resume را تغییر نمی‌دهند.

## 36. بستن پوشش تعامل شمارش و جلوگیری از شمارش تکراری — ۱۲ دسامبر ۲۰۲۶

- تست موجود CountSequence اکنون مسیر کامل‌تر لمس مهره و برگ را از ActivityPromptRenderer بررسی می‌کند: لمس اول، غیرفعال‌شدن همان شیء برای جلوگیری از شمارش دوباره، رسیدن به ۴ از ۴، Undo و Reset.
- محدودهٔ دسترس‌پذیر لمس و سینی پیشرفت برای هر دو نوع مهره و برگ assert می‌شوند.
- تعداد تست‌ها همچنان ۲۰۴ است؛ تست تازه‌ای اضافه یا حذف نشده. ماتریس کیفیت از Pending به Source coverage extended تغییر کرد؛ PASS نهایی منوط به اجرای Emulator است.

## 37. تکمیل پوشش همهٔ شاخه‌های Feedback Engine — ۱۲ دسامبر ۲۰۲۶

- چهار شاخهٔ بدون regression assertion به تست موجود FeedbackEngineTest اضافه شد: MeasureLength، NumberGridComplete، NumberColumns و SymmetryComplete.
- هر چهار مورد علاوه بر نوع Feedback، یک قطعه از راهبرد اختصاصی خود را assert می‌کنند؛ بنابراین پوشش تستی موتور از ۱۸ به ۲۲ نوع Prompt می‌رسد.
- آزمون همان JUnit موجود گسترش یافت؛ تعداد @Test و suite instrumentation همان ۲۰۴ باقی می‌ماند.
- متن بازخورد تألیفی، Retry برای پاسخ نادرست، موفقیت بدون Retry و وضعیت‌های گذرای incomplete/invalid همچنان در همان آزمون کنترل می‌شوند.
- هیچ تغییر Runtime، Pilot Pack، Answer Evaluation، Room، Progress یا Resume انجام نشده است؛ فقط تست دامنه و اسناد کیفیت به‌روزرسانی شدند.
- اجرای Gradle/CI روی Commit جدید لازم است؛ تا آن زمان این پوشش Source-level است و PASS جدید ادعا نمی‌شود.

## 38. جلوگیری از برگشت شکاف پوشش Feedback Engine — ۱۲ دسامبر ۲۰۲۶

- Static validator اکنون مجموعهٔ شاخه‌های واقعی `is ActivityPrompt.*` در `FeedbackEngine` را استخراج و با Promptهای استفاده‌شده در `FeedbackEngineTest` مقایسه می‌کند.
- هر ۲۲ شاخه باید در تست دامنه حضور داشته باشند؛ افزودن شاخهٔ جدید بدون به‌روزرسانی تست و inventory قرارداد، CI را متوقف می‌کند.
- دو مدل کمکی `LengthSortItem` و `NumberColumnItem` از شمارش Prompt branchها کنار گذاشته می‌شوند.
- این گارد فقط قرارداد QA است؛ منطق Runtime و محتوای کودک تغییر نمی‌کند.

## 39. رفع بازیابی بازخورد منقضی پس از شروع تلاش مجدد — ۱۲ دسامبر ۲۰۲۶

- ریشهٔ ایراد: Observer و `startOrResume` آخرین Attempt نادرست را بدون مقایسه با زمان Draft دوباره اعمال می‌کردند؛ در نتیجه پس از Retry/Reset، Room می‌توانست بازخورد قبلی را روی صفحه بازگرداند.
- `CountSequenceDraftState` اکنون timestamp را نگه می‌دارد و یک Draft معتبر با آرایهٔ خالی `[]` به‌عنوان مرز Reset/Retry حفظ می‌شود.
- Observer و بازیابی Session، زمان Draft را با `submittedAtEpochMillis` آخرین Attempt مقایسه می‌کنند؛ Draft تازه‌تر با `lastEvaluationResult = null` بازخورد قبلی را منقضی می‌کند.
- انتخاب «دوباره تلاش کن» برای فعالیت شمارشی همان انتخاب فعلی را با timestamp تازه ذخیره می‌کند؛ Reset نیز Draft خالی را نگه می‌دارد. برای فعالیت‌های بدون Draft اختصاصی، `markRetryStarted` از `retry_marker` در همان جدول استفاده می‌کند و اگر Draft تعاملی وجود داشته باشد آن را حفظ می‌کند. Room v5 و Schema بدون migration تغییر نکردند.
- تست موجود بازیابی Feedback گسترش یافت: بازگشت بازخورد نادرست، Retry، Reset، بستن/بازکردن DB، بازیابی وضعیت Retry و شروع انتخاب تازه را در یک تست پوشش می‌دهد؛ تعداد `@Test` و instrumentation همچنان ۲۰۴ است.
- Contracts و اجرای Android/Emulator روی Commit جدید باید قبل از اعلام PASS بررسی شوند.

## 40. یکسان‌سازی مرز Retry در حالت مرور مستقل — ۱۲ دسامبر ۲۰۲۶

- همان مشکل بازگشت Feedback قدیمی در Review mode نیز وجود داشت؛ چون مرور از جدول مستقل `review_drafts` استفاده می‌کند.
- `ReviewDraftState` اکنون timestamp ذخیره‌شده را حمل می‌کند و `startReview` پاسخ نادرست قبلی را فقط وقتی بازیابی می‌کند که Draft تازه‌تر، شروع Retry را نشان ندهد.
- ذخیرهٔ Draft مرور timestamp را از آخرین Attempt جلوتر می‌برد؛ تغییر تعامل پس از پاسخ اشتباه، `lastEvaluationResult` را تهی می‌کند. درخواست Hint همچنان نتیجهٔ نادرست را نگه می‌دارد.
- انتخاب Retry در حالت مرور نیز وضعیت را در `review_drafts` ثبت می‌کند؛ هیچ داده‌ای به جدول پیشرفت اصلی منتقل نمی‌شود.
- تست موجود استقلال Review و Session اصلی، timestamp و حذف Feedback منقضی را بررسی می‌کند؛ تعداد تست‌ها افزایش نیافته است.


## 41. بازتنظیم رسمی تمرکز محصول — UX، تجربهٔ بصری و گیمینگ — ۱۲ دسامبر ۲۰۲۶

این بخش اولویت‌های اجرایی قبلی را شفاف می‌کند و در صورت تعارض، بر فهرست‌های قدیمی‌تر QA-first مقدم است.

### هدف اصلی

Math Adventure باید یک تجربهٔ بومی، کودک‌فهم و بازی‌محور برای یادگیری ریاضی پایهٔ اول باشد. موفقیت چرخه با کیفیت تجربهٔ کودک سنجیده می‌شود، نه تعداد تست‌ها، Validatorها، commitها یا فایل‌های مستندات.

### قرارداد تکمیل هر مرحله

| Stage | تجربه‌ای که باید برای کودک کامل باشد |
|---|---|
| Story / موقعیت | صحنهٔ متناسب با مفهوم، شخصیت/اتفاق روشن، دعوت کوتاه به کشف و صوت اختیاری؛ بدون دیوار متن |
| Hands-on | نمایش تصویری ابزار و مواد واقعی، گام‌های کوتاه و قابل تقلید؛ اگر کار فیزیکی است، اپ نباید انجام آن را جعل یا امتیازدهی کند |
| Visual Representation | برد اختصاصی مفهوم با اشیای واضح و تعامل طبیعی؛ کودک باید بتواند اثر انتخاب/حرکت خود را فوراً ببیند |
| Language / Symbol | گذار تدریجی از شیء و تصویر به واژه/نماد؛ نماد پیش از آمادگی مفهومی نمایش داده نشود |
| Guided Practice | سؤال روشن، حمایت مرحله‌ای، Hint اختیاری، Undo/Retry و بازخوردی که راه فکر بعدی را نشان دهد |
| Transfer | همان مهارت در زمینه/اشیای تازه؛ اگر انتقال فیزیکی است، راهنمای تصویری و دستور قابل اجرا داشته باشد |
| Evidence / Review | مرور دیداریِ کارهای همین مسیر و قدم بعدی؛ بدون ادعای Mastery، نمره یا شاهدی که واقعاً ثبت نشده است |

هر هفت مرحله باید از نظر هدف، تصویر، تعامل و متن با هم سازگار باشند؛ اما نباید هفت صفحهٔ تکراری با یک قالب ثابت شوند.

### معیارهای مشترک UI و Gameplay

- هر صفحه یک هدف و اقدام اصلی قابل تشخیص داشته باشد؛ متن دستور کوتاه و مکمل تصویر باشد.
- تصویر باید مفهوم/زمینه را توضیح دهد، نه پاسخ را لو بدهد؛ نوشته و عدد آموزشی داخل فایل تصویر raster نشود.
- تعامل‌های معنادار مانند Tap، Pair، Sort، Build، Trace و Drag فقط وقتی استفاده شوند که با هدف آموزشی سازگار باشند؛ برای Drag جایگزین Tap/دکمه فراهم باشد.
- بازخورد خطا آرام، مشخص و آموزشی باشد؛ موفقیت با حرکت/صدا/ماسکات کوتاه و قابل خاموش‌سازی جشن گرفته شود.
- انیمیشن تزئینی، امتیازدهی بی‌پشتوانه، زمان‌سنج، فشار سرعت، قفل بی‌دلیل و تکرار متن/نشانگر حذف شوند.
- RTL، خوانایی فارسی، ۴۸dp هدف لمس، عرض ۳۲۰dp، Font Scale بزرگ، TalkBack و Reduce Motion بخشی از طراحی اولیه‌اند، نه اصلاح انتهای کار.
- تصویر و تعامل هر درس باید هویت و اشیای متناسب با همان مفهوم داشته باشد؛ استفادهٔ تکراری از یک صحنهٔ عمومی فقط وقتی پذیرفته است که زمینه واقعاً مشترک باشد.

### ترتیب واقعی تحویل

1. ممیزی تصویری/تعامل تمام Stageهای ۷ درس فعال و ثبت Gapها با شناسهٔ درس و Stage.
2. انتخاب یک درس مرجع و تکمیل End-to-End هفت مرحله، با اولویت صحنه، تعامل، بازخورد و انتقال.
3. استخراج Component/Boardهای قابل استفادهٔ مجدد از همان برش؛ سپس تکمیل Stageهای ناقص سایر درس‌ها.
4. تکمیل Candidateهای World 2 تا 5 به ترتیب برنامهٔ درسی، با حفظ Source Trace و تأیید آموزشی.
5. رفع باگ و polish UI در هر چرخه؛ QA فنی و دسترس‌پذیری به‌عنوان گیت پشتیبان.

### خط قرمزهای محصول

- هدف، افزودن فیچرهای نامرتبط نیست؛ هر قابلیت تازه باید شکاف مشخص یک Stage یا تعامل آموزشی موجود را ببندد.
- Pilot Pack، Activity IDها، پاسخ‌ها، Progress/Resume و Room بدون نیاز و تصمیم معماری مستقل تغییر نمی‌کنند.
- Stage فیزیکی باید فیزیکی باقی بماند؛ تصویرسازی آن مجاز است اما جای تجربهٔ واقعی را با سنجش دیجیتال جعلی نمی‌گیرد.
- Candidate بدون Source Trace قابل اتکا و تأیید آموزگار Draft می‌ماند؛ ظاهر جذاب به‌تنهایی مجوز انتشار آموزشی نیست.
- تغییرات زیرساختی/QA فقط وقتی اولویت می‌گیرند که برای تحویل یا پایداری تجربهٔ کودک لازم باشند.

### پیشرفت اجرایی — مرور دیداری پایان درس

- صفحهٔ پایان درس اکنون شواهد واقعی همان درس را از طریق `activitiesSeen` با فعالیت‌های همان درس فیلتر می‌کند؛ شواهد مهارت مشترک از درس‌های دیگر به این صفحه نشت نمی‌کند.
- کارت داستان ورودی هر درس به‌جای دعوت عمومی، `hookTitleFa` اختصاصی همان درس را روی تصویر نشان می‌دهد؛ روایت کامل همچنان اختیاری و بازشونده است تا صفحهٔ شروع شلوغ نشود.
- مرور کودک‌محور بر اساس عنوان حوزه و دستورهای کودک‌فهم فعالیت‌های واقعاً امتحان‌شده ساخته می‌شود؛ شناسهٔ Skill، شمار خام تلاش، نمره یا ادعای Mastery نمایش داده نمی‌شود.
- اگر برای یک حوزه شاهد ثبت‌شده‌ای وجود نداشته باشد، پیام خنثی و صادقانه نمایش داده می‌شود و هیچ فعالیتی به‌عنوان انجام‌شده جعل نمی‌شود.
- سه تست Compose برای نمایش فقط فعالیت ثبت‌شده، پنهان‌ماندن شناسهٔ داخلی، حالت بدون شواهد و عنوان مأموریت اختصاصی افزوده شدند؛ Contracts [Run 48933084386](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48933084386) و Android main [Run 48933084395](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48933084395) **PASS** هستند؛ Emulator هنوز در حال اجراست.

### ممیزی ۴۹ Stage و شکاف‌های دست‌ورزی World 1

- Snapshot فعال: ۷ درس، ۴۱ Activity و ۴۹ Stage؛ هر یک از هفت Stage در هر درس تعریف شده است.
- **RED-07 — `g1-pattern-001/hands_on`:** تعامل فعال `continue_pattern` فقط انتخاب گزینه است. Candidate مستقل `g1-pattern-build-foundation-a1` با `PatternConstructionBoard` چهار جایگاه مرتب، قطعهٔ مزاحم، Tap، Undo/Reset و پاسخ ترتیبی را تعریف کرده است.
- **RED-08 — `g1-combine-remove-001/hands_on`:** تعامل فعال `StoryChoiceBoard` فقط انتخاب مدل است. Candidate مستقل `g1-combine-remove-story-manipulation-a1` از پشتیبانی موجود `combineManipulation` و `CombineGroupsBoard` استفاده می‌کند: انتقال واقعی دو مهره و یک مهره به سینی مشترک، سپس انتخاب مدل داستان.
- پشتیبانی فنی Candidate پیوستن از قبل در Model، Parser، Renderer و Validator وجود دارد؛ `PatternConstructionBoard` نیز موجود و آزموده‌شده است. شکاف اصلی، QA کامل Candidate و تصمیم Release/تأیید آموزشی است، نه ساخت Renderer موازی.
- هر دو Candidate `design_draft_not_for_production` / `draft_requires_educator_review` باقی می‌مانند؛ به Pilot Pack v0.37 یا ترتیب canonical ۴۱ Activity اضافه نمی‌شوند. ID و Progress نسخه‌های قدیمی حفظ می‌شوند.
- گام بعدی: پیش‌نمایش QA مستقل برای هر Candidate، تست RTL/Font Scale/TalkBack/Reduce Motion و ذخیره/بازیابی Draft؛ سپس تأیید آموزگار و پیشنهاد ادغام در Release بعد از ۰٫۳۸. تا آن زمان Stage فعلی با ادعای دست‌ورزی واقعی برچسب نمی‌خورد.

### اولین مأموریت پس از این بازتنظیم

ممیزی کامل هفت Stage در هفت درس فعال و تهیهٔ Gap Matrix با چهار ستون «آنچه کودک می‌بیند / کاری که انجام می‌دهد / بازخورد / نقص فعلی»؛ سپس شروع Vertical Slice مرجع از Story تا Evidence. این ممیزی باید به تصمیم و تغییر UI/Gameplay منجر شود، نه صرفاً سند جدید.

## 42. ممیزی کامل UX هفت درس فعال و اصلاح دو مانع تعامل — ۱۲ دسامبر ۲۰۲۶

- ممیزی کامل ۴۹ Stage در هفت درس فعال انجام شد و ماتریس اقدام در `docs/design/ACTIVE_LESSONS_STAGE_UX_GAP_MATRIX_V0.1_FA.md` ثبت شد؛ سند شامل تجربهٔ فعلی، ریسک شناختی/UX و اقدام پیشنهادی برای هر Stage است.
- یافته‌های پرریسک: دست‌ورزی الگو و ترکیب/برداشتن در Runtime فعلی انتخاب‌محور است نه جابه‌جایی واقعی قطعه؛ Stage دست‌ورزی درس ساخت پنج و تمرین هدایت‌شدهٔ آن دو هدف ناهمگون را کنار هم می‌آورند؛ انتقال ترکیب/برداشتن چهار فعالیت ناهمگون دارد و برای SUB-001 تمرین هدایت‌شدهٔ پیشین وجود ندارد.
- این یافته‌ها با محدودیت Release فعلی اجرا نمی‌شوند: Activity ID، ترتیب canonical ۴۱ فعالیت، Room v5، Progress/Resume و Releaseهای موجود ثابت می‌مانند. هر اصلاح آموزشی/ساختاری نیازمند تأیید آموزگار، Source Trace و Release مستقل است.
- **UX-01 — سؤال تکراری همسایهٔ عدد:** `ActivityPromptRenderer` هم سؤال را بالای برد نشان می‌داد و هم `NumberPathBoard` همان سؤال را تکرار می‌کرد. Renderer اکنون فقط Board را رندر می‌کند و تست Compose تعداد سؤال را دقیقاً یک‌بار assert می‌کند.
- **A11Y/UX-02 — شبکهٔ تقارن ۷×۷ در صفحهٔ باریک:** شبکه برای حفظ هدف لمس ۴۸dp به پیمایش افقی نیاز دارد، اما راهنمای حرکت و هدف semantics مشخصی نداشت. راهنمای کشیدن افقی فقط وقتی عرض viewport از عرض شبکه کمتر است نمایش داده می‌شود؛ شبکه نام دسترس‌پذیر مستقل دارد.
- تست‌های صفحه‌های QA ۸۳ و ۹۸ به‌جای اتکا به `performScrollTo` برای پیمایش افقی، swipe واقعی روی viewport شبکه را شبیه‌سازی می‌کنند؛ این تغییر باید با Emulator CI تأیید شود.
- تمام تغییرات این چرخه در شاخهٔ `ux/child-first-refinement` نگهداری می‌شوند تا پیش از تأیید CI وارد `main` نشوند.
- **وضعیت فعلی:** کد و تست‌ها ثبت شده‌اند؛ Android build/Emulator CI هنوز تأیید نشده است. PASS ادعا نمی‌شود.
- گام بعدی: تکمیل PR CI، سپس بازبینی Home و نقشهٔ یادگیری و اصلاح دیداری Stageهای چندفعالیتی بدون تغییر ترتیب/شناسه.


## 43. فشرده‌سازی تجربهٔ پایان درس و جزئیات شواهد بازشونده — ۱۲ دسامبر ۲۰۲۶

- صفحهٔ پایان درس بازچینی شد: راهنمای تصویری کوچک‌تر و کنار پیام تبریک/عنوان درس/تعداد بازی قرار گرفت؛ نوار هفت‌مرحله‌ای بلند از این صفحه برداشته شد تا صفحه به تکرار مسیر آموزشی تبدیل نشود.
- خلاصهٔ مرحله‌ها به یک جملهٔ خنثی دربارهٔ تعداد مرحله‌های مسیر تبدیل شد؛ ادعای «همهٔ مرحله‌ها تکمیل شد» عمداً نمایش داده نمی‌شود، چون ثبت مرحلهٔ `learning_evidence` هنگام اقدام ادامه انجام می‌شود.
- متن تعداد بازی‌ها از «با موفقیت انجام دادی» به «انجام دادی» تغییر کرد تا تکمیل فعالیت با ادعای تسلط یا صحت همهٔ پاسخ‌ها اشتباه نشود.
- کارت «ردّ بازی‌های تو» اکنون در حالت پیش‌فرض بسته است؛ تعداد فعالیت‌های ثبت‌شده خلاصه می‌شود و جزئیات حوزه/فعالیت فقط با کنش آشکار کودک باز می‌شود. حالت بدون شواهد نیز فقط پس از بازکردن جزئیات پیام خنثی را نشان می‌دهد.
- CTA اصلی «بریم بازی بعدی!» و «بازگشت به خانه» همچنان در bottom bar ثابت و بیرون از اسکرول باقی مانده‌اند.
- تست‌های Compose به‌روزرسانی شدند تا جمع‌وجور بودن صفحه، بازشدن جزئیات، نمایش فقط فعالیت‌های واقعاً ثبت‌شده، عدم نمایش Skill ID و عدم جعل شواهد را بررسی کنند؛ تست ۳۲۰dp، RTL، Font Scale دوبرابر و Reduce Motion حفظ شده است.
- خطای CI قبلی در تست‌های شبکهٔ تقارن، ناشی از import نشدن extensionهای `swipeLeft` و `swipeRight` بود؛ هر دو import به فایل‌های تست اضافه شدند. اجرای بعدی یک import جاافتادهٔ `stateDescription` در صفحهٔ پایان درس را نیز آشکار کرد؛ import افزوده شد. کارت جزئیات با `animateContentSizeForMotion` به تنظیم Reduce Motion احترام می‌گذارد. Domain JUnit در اجرای فعلی PASS شده و Android Lint/compile روی HEAD جدید در حال اجراست.
- **وضعیت اعتبارسنجی:** PR CI برای آخرین تغییرات دوباره اجرا شده است؛ تا پایان Android lint، compile تست‌ها و ساخت APKها، PASS نهایی اعلام نمی‌شود.
- گام بعدی پس از CI: ممیزی Home و نقشهٔ یادگیری در اندازه‌های ۳۲۰/۳۶۰dp، سپس یکپارچه‌سازی بردها و پیام‌های بازخورد با حفظ رفتار و داده‌های قبلی.


## 44. بستهٔ یکپارچه‌سازی Home، Progress، Curriculum Map و Review Library — ۱۲ دسامبر ۲۰۲۶

- **Home:** تزئین ستارهٔ مستقل حذف شد؛ فاصله‌گذاری صفحه و ارتفاع تصویر جهان کاهش یافت و Hero از نظر عمودی فشرده‌تر شد، بدون حذف تصویر اصلی یا CTA شروع/ادامه.
- **Progress:** کارت پاداش‌ها و کارت مسیر یادگیری در Home به یک سطح واحد تبدیل شدند. خلاصهٔ ستاره‌ها کنار عنوان مسیر دیده می‌شود؛ مأموریت سه قدم نخست و نشان‌ها همراه با فهرست کامل درس‌ها فقط با بازکردن جزئیات نمایش داده می‌شوند. منطق و دادهٔ پاداش تغییری نکرده است.
- **Review Library:** فعالیت‌ها همچنان بر اساس درس گروه‌بندی می‌شوند، اما فقط گروه نخست در شروع باز است؛ بازکردن یک درس، گروه قبلی را می‌بندد. عنوان گروه تعداد بازی‌ها را نشان می‌دهد و state/contentDescription دسترس‌پذیر برای باز/بسته بودن اضافه شده است.
- **Curriculum Map:** جهان‌های بعدی به‌صورت خلاصهٔ بسته نمایش داده می‌شوند و فقط با درخواست کودک باز می‌شوند؛ وضعیت هر جهان همچنان «در راه» و غیرقابل‌بازی باقی می‌ماند. مسیر جهان فعال و وضعیت Progress دست‌نخورده‌اند.
- **تست‌های Compose:** آزمون کتابخانهٔ بازی اکنون دو درس را پوشش می‌دهد و بررسی می‌کند که فقط گروه انتخاب‌شده باز باشد؛ آزمون نقشه پنهان‌بودن جهان‌های بعدی و باز/بسته‌شدن آن‌ها را می‌سنجد؛ آزمون مسیر یادگیری وجود خلاصهٔ ستاره‌ها و جزئیات مأموریت/نشان را در همان کارت بررسی می‌کند.
- **قراردادهای حفظ‌شده:** هیچ Activity/Lesson/Skill ID، ترتیب canonical، Pilot Pack، Room schema، Progress/Resume یا محتوای آموزشی تغییر نکرده است. این دور فقط نمایش و نحوهٔ پیمایش اطلاعات موجود را اصلاح می‌کند.
- **اعتبارسنجی:** یک شکست اولیهٔ Contracts ناشی از تطبیق دقیق متن فراخوانی `LearningTrailCard` در validator بود؛ فراخوانی به فرم مورد انتظار validator بازگردانده شد. اجرای CI روی HEAD جدید باید نتیجهٔ نهایی را تأیید کند؛ Emulator عمداً هنوز اجرا نشده است.
- گام بعدی پس از تأیید Contracts و build غیر Emulator: ادامهٔ پیاده‌سازی گسترده در Stageهای تعاملی و یکپارچه‌سازی بازخورد بردها؛ سپس یک دور Emulator جامع برای مجموعهٔ تغییرات.


## 45. حذف اقدام‌های بی‌دسترس از نوار فعالیت و اولویت‌دهی به Retry — ۱۲ دسامبر ۲۰۲۶

- در Pilot Activity، دکمهٔ راهنمایی فقط زمانی نمایش داده می‌شود که Hint استفاده‌نشده وجود داشته باشد؛ برچسب «راهنمایی ۰/۰» یا دکمهٔ غیرفعالِ راهنمایی دیگر به کودک نشان داده نمی‌شود.
- پس از تمام‌شدن Hintها، در پاسخ نادرست فقط اقدام «دوباره تلاش کن» باقی می‌ماند و تمام عرض را می‌گیرد؛ مسیر Retry نامحدود و بدون جریمه حفظ شده است.
- اگر فعالیت نه Hint در دسترس داشته باشد، نه بازخورد/راهنمایی جاری و نه پاسخ صحیح/نادرست، Bottom Bar خالی رندر نمی‌شود و فضای بیشتری برای بوم بازی باقی می‌ماند.
- پنل بازخورد برای وضعیت‌های ناقص/نامعتبر حتی بدون CTA نیز قابل نمایش می‌ماند؛ کاربر می‌تواند خود برد را اصلاح کند و پاسخ را دوباره بفرستد.
- منطق Evaluation، FeedbackEngine، تعداد Hintهای تألیفی، دادهٔ تلاش و شواهد تغییر نکرده‌اند.
- دو تست Compose جدید رفتار Hintهای تمام‌شده، حفظ Retry، نمایش Hint موجود و ادامه پس از پاسخ صحیح را پوشش می‌دهند.
- Contracts برای commit قبلی بستهٔ Home/Map/Review و Android main (Domain JUnit، Lint، کامپایل Compose، Debug/Release APK و Artifact upload) موفق بوده‌اند؛ اجرای CI برای این اصلاح تازه در حال انجام است. Emulator هنوز اجرا نشده است.

## 46. جداسازی وضعیت محلی بردها بر اساس Activity ID — ۱۲ دسامبر ۲۰۲۶

- یک ActivityPromptStateScope پیرامون ActivityPromptRenderer قرار می‌گیرد و زیر key(activityId) تمام stateهای محلی Compose درخت برد را scope می‌کند؛ stateful rendererها دیگر صرفاً به برابری متن سؤال/پارامترهای Prompt برای هویت صفحه متکی نیستند.
- این اصلاح از انتقال ناخواستهٔ انتخاب‌ها/گام‌های محلی یک فعالیت به فعالیت بعدی با Prompt مشابه جلوگیری می‌کند؛ برای نمونه، NumberBondsBoard با تغییر Activity ID و پاک‌شدن Draft به حالت شروع همان فعالیت برمی‌گردد.
- امضای ActivityPromptRenderer تغییر نکرده است؛ Pilot Activity و همهٔ vertical-slice previewهای دارای Activity ID، Renderer را با ActivityPromptStateScope و شناسهٔ واقعی همان فعالیت فراخوانی می‌کنند.
- Draftهای ذخیره‌شدهٔ همان Activity همچنان از ViewModel/Repository بازسازی می‌شوند؛ کلید جدید فقط مرز state بین دو Activity را مشخص می‌کند و persistence را جایگزین نمی‌کند.
- تست Compose موجود NumberBondsBoardTest گسترش یافت: پس از تکمیل یک برد، همان Prompt با Activity ID جدید و Draft خالی باید از ردیف نخست شروع شود. تعداد متدهای تست افزایش نیافت.
- Contracts و Android CI برای تغییرات فعلی دوباره در حال اجرا هستند؛ تا پایان build و instrumentation روی HEAD نهایی، PASS جدید ادعا نمی‌شود.
## 47. اصلاح مسیر دیداری NumberPath و آزمون شبکهٔ تقارن در عرض باریک — ۱۲ دسامبر ۲۰۲۶

- در NumberPathBoard، ردپا دیگر تمام سنگ‌های قبل از مقصد را روشن نمی‌کند؛ فقط خانه‌های میان عدد راهنما و انتخاب فعلی روشن می‌شوند. سنگ شروع با وضعیت «عدد راهنما» و مقصد با وضعیت «انتخاب‌شده» متمایز می‌مانند.
- این منطق برای حرکت رو به جلو و عقب یکسان است؛ هیچ پاسخ، گزینه، رابطهٔ قبل/بعد، ارزیابی یا Attempt تغییر نکرده است.
- تست Compose موجود NumberPath اکنون هر دو جهت را بررسی می‌کند: انتخاب ۵ از ۳ و انتخاب ۳ از ۵؛ سنگ میانی باید روشن و سنگ خارج از مسیر باید دست‌نخورده بماند.
- تست پیش‌نمایش تقارن ۷×۷ در عرض ۳۲۰dp گسترش یافت: راهنمای پیمایش افقی باید دیده شود، ظرف شبکه باید Scroll action دسترس‌پذیر داشته باشد و خانهٔ داده‌شده حداقل ۴۸dp باقی بماند.
- این تغییرها صرفاً اصلاح بازنمایی/دسترس‌پذیری‌اند و هیچ محتوای آموزشی، شناسه، ترتیب یا قرارداد Progress را تغییر نمی‌دهند.
## 48. تکمیل صفحهٔ پایان کل مسیر و جلوگیری از نمایش شواهد درس آخر به‌عنوان خلاصهٔ کل — ۱۲ دسامبر ۲۰۲۶

- CompletionScreen از نوار Stage درس آخر استفاده نمی‌کند؛ آن نوار در پایان کل Pilot فقط ۷ Stage آخرین درس را نشان می‌داد و با پیشرفت کل مسیر اشتباه گرفته می‌شد. کارت LearningTrailCard اکنون منبع واحد خلاصهٔ ۷ درس و همهٔ بازی‌هاست.
- سرصفحهٔ پایان مسیر فشرده شد: ماسکات ۸۸dp، پیام تبریک و شمار پاسخ‌های درست در یک ردیف قرار دارند؛ CTA شروع دوباره، مرور بازی و خانه حفظ شدند و حداقل ارتفاع اهداف لمسی ۴۸dp است.
- narrative مرحلهٔ شواهد آخرین درس از CompletionScreen حذف شد؛ آن متن فقط دربارهٔ درس ترکیب/برداشتن بود و نمایش آن در پایان کل Pilot می‌توانست به‌اشتباه خلاصهٔ همهٔ درس‌ها تلقی شود. صفحهٔ پایان هر درس همچنان شواهد همان درس را نمایش می‌دهد.
- تست Compose جدید در ۳۲۰dp، RTL و Font Scale ۱٫۵ خلاصهٔ سراسری مسیر، نبود متن شواهد درس آخر و دسترسی به هر سه CTA را بررسی می‌کند. شمار مورد انتظار instrumentation از ۲۰۹ به ۲۱۰ رسیده است.
- هیچ شناسه، محتوای Pilot Pack، ترتیب فعالیت، پاسخ، ارزیابی، Attempt، Progress/Resume یا Room schema تغییر نکرده است.
## 49. نمایش جایگاه فعالیت درون مرحله‌های چندبخشی — ۱۲ دسامبر ۲۰۲۶

- در نوار پیشرفت هفت‌گانه، وقتی مرحله بیش از یک Activity دارد، برچسب دیداری «بازی x از y در این گام» زیر مسیر نمایش داده می‌شود؛ برای مرحله‌های تک‌فعالیتی چیزی اضافه نمی‌شود.
- این نشانه برای مرحله‌های چندبخشی درس ۵ و ۶ و مرحلهٔ انتقال درس ۷، کودک را از جابه‌جایی بین فعالیت‌های مستقل آگاه می‌کند، بدون اینکه نقش «اصلی/مکمل» را از روی ترتیب حدس بزنیم.
- تست موجود نوار پیشرفت گسترش یافت: دو Activity در یک Stage، فعالیت دوم (۲ از ۲)، عرض ۳۲۰dp، RTL، Font Scale ۱٫۵ و Reduce Motion.
- هیچ عنوان/شناسه/ترتیب محتوایی، پاسخ، Skill Evidence، Attempt، Progress یا Persistence تغییر نکرده است.