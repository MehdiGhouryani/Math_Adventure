# آخرین QA و گزارش Build — ۱۲ دسامبر ۲۰۲۶

## Snapshot صفحهٔ پایان کل Pilot — ۱۲ دسامبر ۲۰۲۶

**کد بررسی‌شده پیش از به‌روزرسانی QA:** `acd1b6ad13f9d628d45422a49816b09bab6f64a2`.
- CompletionScreen اکنون پیشرفت سراسری LearningTrail را نشان می‌دهد و نوار هفت‌مرحله‌ای آخرین درس و narrative اختصاصی همان درس را از صفحهٔ پایان کل مسیر حذف کرده است.
- تست جدید Compose در ۳۲۰dp، RTL و Font Scale ۱٫۵، خلاصهٔ کل مسیر و سه CTA را بررسی می‌کند؛ شمار instrumentation مورد انتظار ۲۱۰ است.
- Contracts و Android CI برای HEAD فوق در صف اجرا هستند: [Contracts 48982999984](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48982999984)، [Android 48982999996](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48982999996).
- اجرای قبلی Android روی commit `4418d39...`، Domain JUnit و Android Lint را **PASS** کرده و کامپایل تست‌های Android/ساخت APK در حال اجرا بوده است؛ این نتیجه جایگزین اجرای HEAD فعلی نیست.
- Emulator روی HEAD نهایی هنوز PASS نشده و PR #3 همچنان Draft و بدون Merge به main است.

---

## Snapshot اصلاحات تکمیلی — ۱۲ دسامبر ۲۰۲۶

**کد بررسی‌شده در این Snapshot:** `2cf37079b31fd7d238791a06eacefde87a2f054c`؛ گزارش QA و مستندات نیز در همین شاخه ثبت می‌شوند.
- NumberPath: ردپا فقط سنگ‌های بین نقطهٔ شروع و مقصد انتخاب‌شده را روشن می‌کند؛ تست Compose مسیر رو به جلو و عقب را بررسی می‌کند.
- Symmetry: تست ۳۲۰dp راهنمای پیمایش افقی، Scroll action دسترس‌پذیر و هدف لمسی حداقل ۴۸dp را assert می‌کند.
- Contracts روی HEAD فعلی `2cf37079...` **PASS**؛ [Run 48982324562](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48982324562).
- Android CI روی HEAD فعلی در مرحلهٔ Domain JUnit است؛ [Run 48982324599](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48982324599). پس از آن Lint، کامپایل تست‌های Compose، ساخت APK و Emulator باید روی HEAD نهایی PASS شوند.
- PR #3 همچنان Draft و بدون Merge به main است.

---

## Snapshot تازهٔ شاخهٔ UX — ۱۲ دسامبر ۲۰۲۶

**HEAD زمان ثبت Snapshot اولیه:** `6b0057ea54b35651d5d41f872f86d0eed4271dca` (گزارش QA سپس با commit `9133227...` ثبت شد).
**PR:** [#3 — child-first UX refinement](https://github.com/MehdiGhouryani/Math_Adventure/pull/3)؛ Draft و بدون Merge به main.
**Instrumentation مورد انتظار:** ۲۰۹ تست؛ دو متد Compose جدید به DomainActivityBoardsTest اضافه شده‌اند و تست موجود NumberBondsBoardTest برای تغییر Activity ID گسترش یافته است.

| کنترل | وضعیت |
|---|---|
| Contracts روی HEAD فعلی | **PASS**؛ [Run 48981247140](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48981247140). |
| Android main روی HEAD فعلی | Domain JUnit **PASS**؛ Android Lint در حال اجراست؛ [Run 48981247118](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48981247118). سپس کامپایل تست‌های Android و ساخت Debug/unsigned Release APK اجرا می‌شود. |
| Android main روی کد `241c609...` | Domain JUnit **PASS**؛ Lint در حال اجرا؛ [Run 48981040955](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48981040955). |
| آخرین Android main کاملاً موفق | روی HEAD قدیمی‌تر `645c0f7...`؛ [Run 48978969485](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48978969485)؛ JUnit، Lint، تست‌کامپایل، Debug/Release APK، SHA-256 و upload موفق. این نتیجه جایگزین اعتبارسنجی HEAD فعلی نیست. |
| Emulator روی HEAD فعلی | هنوز در انتظار اتمام Android main؛ instrumentation نهایی PASS نشده است. |

### تغییرات این Snapshot
- Home/Progress یکپارچه‌تر و فشرده‌تر شده؛ جهان‌های آینده و گروه‌های کتابخانهٔ بازی بازشونده‌اند.
- Hint استفاده‌شده/غیرقابل‌دسترس دیگر CTA غیرفعال تولید نمی‌کند؛ در پاسخ نادرست پس از اتمام Hintها Retry تمام‌عرض باقی می‌ماند.
- ActivityPromptStateScope با Activity ID واقعی پیرامون بردها قرار گرفته تا وضعیت محلی بازی قبلی به بازی بعدی با Prompt مشابه نشت نکند؛ Draft همان فعالیت همچنان از مسیر موجود بازیابی می‌شود.
- هیچ Lesson/Activity/Skill ID، ترتیب canonical، Pilot Pack، Room schema، Progress/Resume یا منطق Evaluation تغییر نکرده است.

**گیت انتشار:** تا PASS شدن Android main و Room/Compose/accessibility instrumentation روی HEAD نهایی، این بسته آمادهٔ Merge/Release اعلام نمی‌شود.

---


**آخرین HEAD کد/تست:** `15240556ee85dd091fccd5357cc30f3c3c632584`  
**آخرین تغییر تست/UX:** `15240556ee85dd091fccd5357cc30f3c3c632584`  
**Instrumentation:** ۲۰۷ تست؛ سه تست Compose جدید به suite افزوده شده است.

## Snapshot فعلی CI

| کنترل | وضعیت |
|---|---|
| Contracts روی HEAD کد/تست `15240556...` | **PASS**؛ [Run 48933084386](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48933084386). Contracts پس از sync اسناد در [Run 48933853476](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48933853476) در حال اجراست. |
| Android main روی HEAD کد/تست `15240556...` | **PASS**؛ [Run 48933084395](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48933084395)؛ Domain JUnit، Lint، کامپایل تست‌های Android، APKهای Debug/unsigned Release، SHA-256، upload و Room KSP موفق. |
| Emulator روی HEAD کد/تست | Job جداگانه در [Run 48933084395](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48933084395) در حال آماده‌سازی APKهای instrumentation است؛ `OK (207 tests)` هنوز گزارش نشده. |

## تغییرات UX در HEAD فعلی

- پایان درس: مرور کودک‌محور بر اساس مهارت/حوزه و فقط فعالیت‌هایی که واقعاً در همان درس امتحان شده‌اند؛ هیچ Skill ID یا شمار خام تلاش نمایش داده نمی‌شود.
- داستان ورودی: تیتر عمومی با `hookTitleFa` اختصاصی هر درس جایگزین شد؛ متن داستان و Hint همچنان با درخواست کودک باز می‌شوند.
- سه تست Compose جدید، دو مسیر شواهد مثبت/منفی و عنوان اختصاصی Story را پوشش می‌دهند.
- Pilot Pack v0.37، ترتیب canonical ۴۱ Activity، Room v5، Progress و Resume تغییر نکرده‌اند.

## Snapshot تأییدشده

| کنترل | وضعیت |
|---|---|
| Contracts روی آخرین HEAD مستندات `a803e34...` | **PASS**؛ [Run 48930998391](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48930998391). |
| Contracts روی آخرین commit کد/تست `3c15a34...` | **PASS**؛ [Run 48930923085](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48930923085). |
| Android main روی `65b287f...` | Domain JUnit و Lint **PASS**؛ [Run 48930532737](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48930532737) در Compile تست‌های Android و ساخت APKهاست. |
| Android main روی آخرین commit کد/تست `3c15a34...` | [Run 48930923101](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48930923101)؛ Domain JUnit در حال اجراست. |
| Android main روی `da57f4f...` | **PASS**؛ [Run 48929907990](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48929907990)؛ JUnit، Lint، Compose test compile، APK، SHA-256، upload و Room KSP موفق. |
| Emulator روی `da57f4f...` | [Run 48929907990](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48929907990) در حال اجرای Room/Compose/Accessibility instrumentation است؛ نتیجهٔ نهایی `OK (204 tests)` هنوز تأیید نشده است. |

## تکمیل و سخت‌سازی Feedback/Retry — ۱۲ دسامبر ۲۰۲۶

- چهار مسیر MeasureLength، NumberGridComplete، NumberColumns و SymmetryComplete به تست دامنهٔ موجود اضافه شدند؛ پوشش از ۱۸ به ۲۲ شاخه رسید.
- گارد Static برابری inventory شاخه‌های واقعی Engine و تست‌ها را enforce می‌کند.
- ریشهٔ بازگشت Feedback قدیمی پس از Retry شناسایی و اصلاح شد: timestamp آخرین Draft با `submittedAtEpochMillis` Attempt مقایسه می‌شود.
- Reset شمارش با Draft خالی ثبت می‌شود؛ فعالیت‌های بدون Draft اختصاصی از `retry_marker` استفاده می‌کنند و payload تعاملی موجود حفظ می‌شود.
- Review مستقل نیز timestamp و Retry marker مخصوص خود را دارد؛ Hint-only update نتیجهٔ نادرست را حفظ می‌کند.
- تست‌های موجود برای Retry، Reset، CountTotal، Review و بازیابی انتخاب جزئی پس از بازگشایی DB گسترش یافتند؛ `@Test` جدید اضافه نشده و instrumentation همچنان ۲۰۴ تست است.
- Contracts روی commit کد/تست `3c15a34...` و HEAD مستندات `a803e34...` **PASS**؛ Android/Emulator نهایی همچنان در انتظار نتیجه است.

## اصلاحات ثبت‌شده در این چرخه

- CountSequence دیگر LazyVerticalGrid تو‌در‌تو ندارد؛ FlowRow ثابت داخل اسکرول عمودی درس استفاده می‌شود.
- تست‌های صفحهٔ ۸۳ و ۹۸ پیش از انتخاب خانه‌ها، Lesson را به برد تقارن اسکرول می‌کنند.
- صفحهٔ ۹۰ هدف لمس ۴۸×۴۸dp دارد، در حالی که مربع دیداری فشرده باقی مانده است؛ تست ۳۲۰dp و پیمایش ستون‌های بیرون viewport اضافه شده است.
- تست‌های موجود مسیر واقعی ActivityPromptRenderer را برای CategorySort، ShapeQuestion و NumberNeighbor بررسی می‌کنند.
- CountSequence test اکنون لمس تکراری، تکمیل ۴/۴، Undo و Reset را بررسی می‌کند.
- هیچ تستی اضافه/حذف یا skip نشده؛ تعداد instrumentation همچنان ۲۰۴ است.

**محدودیت نتیجه:** اجرای Contracts و Android main موفق، معادل PASS نهایی Emulator یا تأیید دستی TalkBack نیست. تا دریافت `OK (204 tests)`، گیت Runtime باز می‌ماند.

---
## دسترس‌پذیری نوار مراحل و زبان کودک‌محور

- شمار مرحلهٔ جاری در TalkBack با واژهٔ «بازی» خوانده می‌شود.
- وضعیت‌های آشنایی با درس، کار با ابزار واقعی، گام بدون بازی و گام بدون امتیاز عبارت کوتاه و دقیق دارند.
- گام `evidence_summary` در UI و semantics با عنوان «مرور یادگیری» نمایش داده می‌شود؛ واژه‌های فنی «شواهد یادگیری» و «ارزیابی مستقل» در این بخش برای کودک خوانده نمی‌شوند.
- گام‌های بدون امتیاز با متن خنثی توصیف می‌شوند؛ صفحه‌خوان ادعا نمی‌کند کار فیزیکی یا آشنایی انجام شده، چون برای آن‌ها شاهد دیجیتال وجود ندارد.
- عنوان مرحلهٔ مرور در Header صفحهٔ Pilot هم با همین متن همگام است.
- تست Compose موجود در RTL گسترش یافت؛ suite دقیقاً ۲۰۴ تست باقی مانده است.
- Contracts [Run 48633755237](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48633755237) روی guard نهایی **PASS**؛ Contracts روی گزارش‌های sync‌شده [Run 48635034519](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48635034519) نیز **PASS** شد. Android [Run 48633755383](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48633755383) Main PASS است؛ Emulator در نصب پکیج‌هاست.

## اصلاح UX ثبت‌شده

- پایان درس خلوت‌تر شد: ماسکات کوچک‌تر، عنوان کوتاه، شمار بازی‌ها با زبان کودک‌فهم، یک کارت مشترک برای روایت و سؤال تأمل.
- یادداشت انتزاعی دربارهٔ ذخیره‌سازی تلاش‌ها حذف شد.
- دکمهٔ اصلی `بریم بازی بعدی!` و دکمهٔ «بازگشت به خانه» در نوار ثابت پایین قرار گرفتند.
- callback قبلی همچنان milestone مرحلهٔ `learning_evidence` را ثبت می‌کند؛ منطق Session، Progress و Room تغییر نکرد.
- تست Compose صفحه در ۳۲۰dp، RTL و Font Scale=2.0، متن تأمل و دسترسی مستقیم به هر دو اقدام پایین صفحه را بررسی می‌کند.

## یکدست‌سازی Home، مأموریت‌ها و پایان مسیر

- Home: «انتخاب بازی»، «بازی دوباره» و متن حالت خالی با زبان یکدست بازی هماهنگ شدند.
- متن مأموریت سه‌گانه، توضیح نشان پایان درس و توضیح پیشرفت Home از «فعالیت» به «بازی» تغییر کردند.
- CompletionScreen شمار پاسخ‌های درست را ساده‌تر نشان می‌دهد و caveat فنی Mastery به توضیح کوتاه و قابل‌فهم همان نوبت تبدیل شد.
- تست‌های Home و Review در همان متدهای موجود تقویت شدند؛ suite دقیقاً ۲۰۴ تست باقی مانده است. Review در ۳۲۰dp/RTL/فونت ۱٫۵ و با هدف لمس ۴۸dp آزموده می‌شود.
- Contracts [Run 48628456792](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48628456792) روی guard نهایی `de17996...` **PASS** شد. دو اجرای قبلی به‌علت literalهای اشتباه در static validator شکست خورده بودند؛ هر دو اصلاح شدند و نسخهٔ نهایی سبز است.
- Android [Run 48627525020](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48627525020) روی تست‌های UX، job اصلی را کامل PASS کرده: محیط، JUnit دامنه، Lint، کامپایل تست‌های Compose، ساخت Debug و unsigned Release APK، SHA-256 و Upload.
- Job جداگانهٔ Emulator در همین Run هنوز در مرحلهٔ نصب پکیج‌های Emulator است؛ بنابراین PASS کامل Room/Compose instrumentation هنوز تأیید نشده.
- Android تازه [Run 48628457059](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48628457059) روی guard نهایی `de17996...`، JUnit دامنه را PASS کرده و در Lint است.

## زبان کودک‌محور کتابخانهٔ مرور

- متن توضیحی، حالت خالی، شمار هر درس و برچسب هر بازی با واژهٔ «بازی» یکدست شدند.
- تست موجود در RTL ابتدا حالت خالی را می‌سنجد، سپس یک بازی واقعی‌نما را نمایش داده و شمار، برچسب ردیف و callback انتخاب را بررسی می‌کند.
- شمار تست‌ها ۲۰۴ باقی ماند. Static guard عبارت‌های قدیمی «تمرین» را در copy این صفحه رد می‌کند.
- کد `428d9fc...` و تست `3c78aeb...` در Android [Run 48626515869](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626515869) قرار دارند؛ JUnit دامنه PASS و Lint در حال اجراست.
- Contracts [Run 48626515984](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626515984) روی SHA تست `3c78aeb...` **PASS** شد؛ همچنین Contracts [Run 48626555875](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626555875) روی guard جدید `c85e06a...` نیز **PASS** شد.
- Android روی guard جدید در [Run 48626555778](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626555778): JUnit دامنه PASS و Lint در حال اجراست.
- Contracts [Run 48626764193](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626764193) روی docs HEAD `0b75bd2...` **PASS** شد.

## زبان کودک‌محور صفحهٔ بازی

- CTA پس از پاسخ درست اکنون «بازی بعدی» است؛ وضعیت مکث و اقدام بازگشت نیز «بازی متوقف شده است» و «ادامهٔ بازی» را نشان می‌دهند.
- عنوان مرور و توضیحات صفحه‌خوان ماسکات نیز با همین واژه هماهنگ شدند.
- `validate_android_foundation.py` متن‌های کودک‌محور و callback همگام با ViewModel را کنترل می‌کند.
- هیچ تستی اضافه/حذف یا skip نشده؛ شمار suite همان ۲۰۴ است. Android برای کد جدید در [Run 48626086555](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626086555) هنوز در حال اجراست.

## یکدست‌سازی متن نقشهٔ یادگیری

- شمار پیشرفت باغ، تعداد بازی‌های جهان، شمار تکمیل هر بخش و هر درس در مسیر به «بازی» تغییر کرد.
- stateDescription صفحه‌خوان هم از «تمرین» به «بازی» تغییر یافت.
- تست نقشه در RTL، stateDescription و حذف متن‌های «تمرین/فعالیت» را assert می‌کند؛ suite همچنان ۲۰۴ تست است.
- هیچ دادهٔ Progress، Activity ID، محتوای آموزشی یا منطق محاسبه تغییر نکرد.

## خلاصه‌سازی Home

- کارت پاداش در Home به حالت compact تغییر کرده است؛ شمار ستاره‌ها در نمای اولیه باقی می‌ماند و مأموریت/نشان‌ها با دکمهٔ «جزئیات» باز می‌شوند.
- توضیح صفحه‌خوان در حالت بسته فقط خلاصهٔ ستاره‌ها و راه بازکردن جزئیات را اعلام می‌کند؛ در حالت باز، تمام جزئیات را می‌خواند.
- تست RTL/Font Scale=1.5 حالت خلاصه/بازشده و stateDescription دکمه را بررسی می‌کند؛ تعداد تست‌ها همچنان ۲۰۴ است.

## ساده‌سازی متن مسیر یادگیری

- شمار تکمیل در کارت مسیر یادگیری با واژهٔ «بازی» نمایش داده می‌شود.
- عبارت خام شمارش شواهد مهارت از ردیف‌های کودک حذف شد؛ مدل داخلی/دادهٔ Attempt و SkillEvidence حذف نشده است.
- تست Compose در RTL یک Lesson دارای evidence را بررسی می‌کند و نبود این عبارت فنی را assert می‌کند؛ شمار suite ۲۰۴ باقی مانده است.

## اصلاح گیت Emulator

- شمارندهٔ Runner و Validator از ۱۹۸ به ۲۰۴ به‌روزرسانی شد.
- timeout داخلی Runner از ۲۴۰۰ به ۳۰۰۰ ثانیه افزایش یافت؛ timeout job از ۹۰ به ۱۱۰ دقیقه رسید.
- Contracts روی SHA اول به‌علت انتظار متن قدیمی CTA متوقف شد؛ static validator در SHA `3bcaa36...` اصلاح شد و اجرای تازه PASS شد. برای اصلاح Home، CI جدید روی SHA `60a3965...` در حال اجراست.
- گیت تنها با Success در job Emulator و خلاصهٔ صریح `OK (204 tests)` بسته می‌شود.

## گیت‌های UX باز

- بررسی واقعی TalkBack، Switch Access، کنتراست، دستگاه‌های کوچک و فونت بزرگ.
- آزمون مشاهده‌ای کوتاه با کودک و والد؛ بدون ثبت اطلاعات هویتی غیرضروری.
- انتخاب نهایی ماسکات و اعتبارسنجی متن‌ها با کاربر واقعی.
- Source Trace و تأیید آموزگار برای هر محتوای آموزشی Draft قبل از انتشار.

---
## سوابق قبلی

---
## به‌روزرسانی Native QA بخش ۱۴ — ۹ دسامبر ۲۰۲۶

- چهار Native QA screen برای صفحات چاپی ۹۵، ۹۶ تفریق، ۹۶ اندازه‌گیری و ۹۸ تقارن با شابلون روی main ثبت شده‌اند؛ Candidateها و StageMapها Draft-only هستند.
- ۱۶ Activity Candidate و ۲۸ Stage (چهار مسیر هفت‌مرحله‌ای) در این چهار پیش‌نمایش نمایش داده می‌شوند؛ صفحهٔ ۹۷ Physical-only و جدول شگفت‌انگیز p95 بدون دیجیتالی‌سازی باقی مانده است.
- بردهای CombineGroupsBoard، RemoveObjectsBoard، MeasureLengthBoard و SymmetryBoard بازاستفاده شده‌اند. Room v5، Pilot v0.37، ۴۱ Activity فعال، Progress و Resume تغییر نکرده‌اند.
- Contracts #1007، Run `48375906149`: **PASS**. Android #1007، Run `48375905833`: job اصلی **PASS**؛ job مستقل Emulator با شناسهٔ `148561622045` هنوز در حال اجراست و نتیجهٔ آن باز است.
- گیت آموزشی باز: PDF رسمی چاپ ۱۴۰۵ باید تصویری تطبیق شود؛ محور عمودی p98 فرض اولیه است؛ هیچ Candidate جدیدی تأیید یا Released نشده است.

## برش‌های Native QA صفحات ۸۴ تا ۹۱

۱۰ مسیر QA بومی ثبت شده‌اند: مقایسهٔ ستون‌ها و اندازه‌گیری صفحهٔ ۸۴ (دو مسیر)، جمع انگشتی صفحهٔ ۸۶، جمع چوب‌خط صفحهٔ ۸۷، جمع ده‌خانه‌ای صفحهٔ ۸۸، تقارن و جدول جادویی صفحهٔ ۸۹، ترکیب عدد و الگوی سبز صفحهٔ ۹۰، و ابزار فیزیکی خط‌کش صفحهٔ ۹۱. ۹ مسیر Activity-based هر کدام چهار Candidate دارند؛ صفحهٔ ۹۱ Physical-only است.

همهٔ مسیرها Draft/QA-only هستند، به Home یا Pilot Pack وصل نشده‌اند و در Room/Progress/Resume/Skill Mastery چیزی ثبت نمی‌کنند. بازبینی تصویری مستقیم PDF چاپ ۱۴۰۵، QA دستگاهی و تأیید آموزگار هنوز گیت‌های بازند.

## طراحی بعدی

Candidate و StageMap صفحات ۹۳ و ۹۴ در مخزن موجود است، اما Native Compose preview آن‌ها در SHA بالا وجود ندارد. این دو مسیر باید مستقل پیاده شوند: تفریق با انگشت (صفحهٔ ۹۳) و داستان سه‌قاب «بودند، رفتند، ماندند» (صفحهٔ ۹۴).

**Runtime حفاظت‌شده:** ۷ درس/۴۱ Activity/۴۹ Stage، Release v0.37 و Room v5 تغییر نکرده‌اند. PASS فنی، تأیید آموزشی یا مجوز Release نیست.

---

## گزارش‌های تاریخی

## پیش‌نمایش‌های QA بومی صفحات ۸۴، ۸۶ و ۸۷ — 2026-12-09

**SHA کد ارزیابی‌شده:** `416bc10a905e442dd30023f3e2564f3370ec9bc5`  
**Contracts:** [Run #957](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48325118394) — **PASS**  
**Android:** [Run #957](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48325118401) — JUnit **PASS**؛ Android Lint در آخرین بررسی در حال اجرا بود. ساخت APK، checksum و Room schema registration هنوز روی این SHA نهایی تأیید نشده‌اند.

### صفحهٔ ۸۴ — مقایسهٔ ستون‌ها و اندازه‌گیری طول

- دو مسیر مستقل هفت‌مرحله‌ای با چهار Activity Candidate در هر مسیر به Compose QA وصل شدند.
- Boardهای موجود `NumberColumnsBoard` و `MeasureLengthBoard` استفاده شده‌اند؛ قواعد مقایسه و اندازه‌گیری پیش از تمرین مربوطه نمایش داده می‌شوند.
- دست‌ورزی واقعی پیش از ادامه تأیید می‌شود و Attempt دیجیتال تولید نمی‌کند.

### صفحهٔ ۸۶ — جمع با دو دست

- چهار Activity شامل ۲+۱، ۲+۳، ۴+۲ و ۵+۳ به مسیر هفت‌مرحله‌ای وصل شدند.
- `FingerAdditionBoard` و `FingerAdditionHand` موجود استفاده شده‌اند.
- مدل دیداری بدون نماد است؛ + و = فقط در مرحلهٔ بعد معرفی می‌شوند. تست Compose ترتیب نماد و قفل پاسخ را بررسی می‌کند.

### صفحهٔ ۸۷ — جمع با چوب‌خط

- چهار Activity شامل ۴+۵، ۳+۴، ۵+۲ و ۳+۵ به مسیر هفت‌مرحله‌ای وصل شدند.
- `DataGridBoard` موجود در حالت‌های `combined_tally_model` و `combined_tally_equation` استفاده شده است؛ دو گروه فقط یک چوب‌خط مشترک دارند.
- جمع دیجیتال ADD-002/EQ-001 از دست‌ورزی فیزیکی تجزیهٔ عدد با مهره‌های دو رنگ (NUM-007) جدا نگه داشته شده است؛ مشاهدهٔ فیزیکی Attempt یا امتیاز دیجیتال تولید نمی‌کند.
- تست‌های Compose، مدل بدون نماد، چهار پاسخ، Hint تدریجی و قفل انتقال تا تأیید دست‌ورزی فیزیکی را می‌سنجند.

### مرزهای فنی و انتشار

- Validatorهای اختصاصی هر سه صفحه روی SHA کد فوق PASS شده‌اند؛ تست‌های تمام گیت‌های Contracts نیز سبز هستند.
- همهٔ Candidateها و StageMapها Draft و QA-only هستند؛ هیچ Route به Home/Pilot Pack وصل نشده و هیچ داده‌ای در Room، Progress، Resume یا Skill Mastery نوشته نمی‌شود.
- Pack فعال World 1 همچنان ۷ درس/۴۱ Activity/۴۹ Stage، Release v0.37 و Room v5 است.

**گیت‌های باز:** تکمیل Android Lint/APK/checksum/Room snapshot و Emulator روی SHA نهایی؛ بازبینی تصویری مستقیم PDF رسمی چاپ ۱۴۰۵ برای صفحات هدف؛ تأیید آموزگار؛ تست دستگاه/RTL/TalkBack/Font Scale. Contracts PASS به‌تنهایی تأیید آموزشی یا مجوز Release نیست.

---

## برش بومی QA صفحهٔ ۸۴ — 2026-12-09

**HEAD:** `921093966a4ce8ef0ac529aca6f6aa72426ff04f`  
**Contracts:** [Run #937](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48322228381) — **PASS**  
**Android:** [Run #937](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48322228449) — JUnit **PASS**؛ Android Lint در حال اجرا هنگام ثبت گزارش.

- دو مسیر مستقل بومی برای CMP-001 و MEA-002 ایجاد شدند؛ هر کدام هفت Stage و چهار Candidate Activity دارند.
- مرحلهٔ Hands-on نیازمند تأیید انجام تمرین فیزیکی است و Attempt دیجیتال ثبت نمی‌کند.
- مرحلهٔ Math Language قاعدهٔ مفهومی را پیش از Activity دوم نمایش می‌دهد؛ تست Compose متن هر دو قاعده را assert می‌کند.
- Boardهای موجود بازاستفاده شدند؛ پاسخ درست/نادرست، دو سطح Hint و صفحهٔ مرور شواهد محلی تست می‌شوند.
- Validator صفحهٔ ۸۴ اتصال Candidate/StageMap/Compose/Navigation و جدایی از Pilot Pack را کنترل می‌کند.
- دو Route به Home متصل نیستند و هیچ داده‌ای در Room، Progress، Resume یا Skill Mastery ثبت نمی‌کنند.

**گیت‌های باز:** Android Lint/APK و Emulator روی همین SHA؛ بازبینی تصویری مستقیم PDF چاپ هدف؛ تأیید آموزگار؛ تست دستگاه/RTL/TalkBack/Font Scale. Candidateها Draft می‌مانند. Runtime v0.37، ۴۱ Activity، ۴۹ Stage و Room v5 تغییر نکرده‌اند.

---

## تست Compose شش‌جایگاهی برای PatternConstructionBoard — 2026-12-05

**HEAD:** `2664800b1e861a5168cb9218b374090c5d4eb6df`  
**Contracts:** [Run #47446668517](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446668517) — **PASS**  
**Android:** [Run #47446668482](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446668482) — job اصلی **PASS**؛ Emulator instrumentation در حال اجراست.

- تست Compose موجود اکنون دقیقاً تعامل Candidate مربوط به World 2 را اجرا می‌کند: واحد سه‌عضوی، شش جایگاه، دو چرخه، قطعه‌های تکراری و پاسخ کامل `leaf|heart|heart|leaf|heart|heart`.
- job اصلی Android روی همین SHA شامل JUnit، Lint، compile Android tests، assemble Debug و minified Release APK و Room schema registration موفق شده است.
- [Android #47446247955](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446247955) روی `377f4be`: Build اصلی **PASS**؛ Emulator هنوز در حال اجراست.

تأیید Emulator و آزمون‌های دسترس‌پذیری هنوز گیت نهایی‌اند. این تست Compose به‌تنهایی جایگزین آزمون روی Emulator و بازبینی آموزگار/کودک نیست.

---
## ارتقای تمرین الگوی World 2 به ساخت واقعی توالی و رفع خطای تست — 2026-12-05

**HEAD:** `377f4be38ed30e969ec776d4d337c7af876a92d7`  
**Contracts:** [Run #47446247946](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446247946) — **PASS**  
**Android:** [Run #47446247955](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446247955) — در حال اجرا؛ JUnit و Lint عبور کرده‌اند، ساخت APK/Emulator هنوز نهایی نشده است.

- Activity `g1-world2-repeat-pattern-001-a4` از انتخاب یک گزینه به ساخت کل توالی شش‌قطعه‌ای «برگ، قلب، قلب، برگ، قلب، قلب» تغییر کرد؛ پاسخ مورد انتظار و Hint/Feedback با همین تعامل هم‌راستا شدند.
- `STAGE_MAP_V0.1.json` و `LESSON_DESIGN_SPEC_V0.1_FA.md` مرحلهٔ guided_practice را به `PatternConstructionBoard` متصل می‌کنند؛ مرحلهٔ hands_on همچنان تجربهٔ فیزیکی خارج از اپ و بدون Attempt است.
- `validate_world2_section06_pattern_vertical_slice.py` اعتبارسنجی جداگانهٔ انتخاب عضو بعدی و ساخت توالی کامل را انجام می‌دهد؛ کنترل قطعه‌های لازم و ترتیب پاسخ نیز اضافه شد.
- [Contracts #47446038182](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446038182) روی `6f0c38f` و [#47446093624](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446093624) روی `024be73`: **PASS**.
- Android runهای `47446093537` و `47445534670` در مرحلهٔ Compile به‌علت import ناموجود `assertDoesNotExist` شکست خوردند؛ در `377f4be` با `assertCountEquals(0)` جایگزین شد. [Android #47446247955](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446247955) این اصلاح را دوباره کامپایل می‌کند.

قید انتشار حفظ شده: ۱۲ درس فعال Draft/۵۵ Candidate/۸۴ Stage، یک بستهٔ ۵ فعالیتی superseded خارج از شمارش فعال، Runtime World 1 با ۴۱ Activity، Release v0.37 و Room v5 بدون تغییر.

---
## اصلاح دامنهٔ ممیزی World 2 و رگرسیون بازخورد — 2026-12-05

**HEAD جاری:** `963c9437daee75726d08d4260ff5f27f6ca4421b`  
**Contracts:** [Run #47445207080](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47445207080) — **PASS**  
**Android:** [Run #47445207086](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47445207086) — **در حال اجرا**؛ JUnit در آخرین بررسی فعال بود.

- اصلاح شمارش: ۱۲ درس فعال Draft / ۵۵ Candidate / ۸۴ Stage؛ یک برش ۵ فعالیتی `g1-world2-combine-remove-001` به‌صورت superseded نگهداری شده است. این برش قبلاً به‌اشتباه به‌عنوان درس Draft فعال وارد شمارش شد و Contracts آن وضعیت را رد کرد؛ گیت اصلاح‌شده اکنون آن را جداگانه schema/source/link-check می‌کند و از آمار فعال کنار می‌گذارد.
- پنج درس World 2، Hint دوم و بازخورد نادرست و Explanation مخصوص تکلیف دریافت کردند؛ کنترل کیفیت یکتایی هر سه فیلد را بررسی می‌کند.
- سه بستهٔ Candidate دارای اختلاف متن دستور با سؤال Renderer اصلاح شدند. ممیز برای تمام ۱۲ درس فعال تطابق `instruction.textFa` با `promptData.questionFa` را هرجا سؤال Renderer وجود دارد کنترل می‌کند.
- پنل راهبرد بازخورد با تغییر داده‌های بازخورد Activity جدید به‌صورت خودکار بسته می‌شود؛ تست Compose اختصاصی برای این رفتار افزوده شده است.
- [Contracts #47444775215](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47444775215) روی `90bd15d`: **PASS**؛ کنترل هماهنگی Renderer/Instruction را گذراند.
- [Contracts #47445207080](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47445207080) روی `963c943`: **PASS**؛ کنترل superseded isolation و شمارش اصلاح‌شده را گذراند.
- [Android #47444162071](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47444162071) روی `70e2f78`: job اصلی Android **PASS**؛ Emulator instrumentation هنوز در حال اجراست.

**حفظ قراردادها:** Release فعال `world-1-0.37.0-draft-001`، ۴۱ Activity canonical، Progress، شناسه‌ها و Room v5 تغییر نکرده‌اند. Candidateهای World 2 همچنان خارج از Runtime و نیازمند تأیید آموزشی هستند.

---

## بازبینی دوم محتوای Candidateهای World 2 — 2026-12-05

**HEAD:** `faa050f1ddbf14d45d7067da0b33e1d9e2d14f5c`  
**Contracts:** [Run #47431008528](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47431008528) — **PASS**

- Objectiveهای تکراری در چهار درس ترکیب، برداشتن، ساخت پنج، و ساخت شش/هفت تفکیک و دقیق‌تر شدند؛ هیچ دادهٔ تعامل یا پاسخ تغییر نکرد.
- ممیز کیفیت World 2 برای هر ۱۲ درس، یکتایی متن Objective و دستور کودک را کنترل می‌کند. کنترل‌های اختصاصی درس مقایسهٔ مجموعه‌های ۶/۷ و مقایسهٔ طول، یکتایی Hint و هماهنگی متن سؤال Renderer با دستور را نیز بررسی می‌کنند.
- [Android #47431008426](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47431008426): در حال اجرا؛ JUnit در آخرین بررسی در حال اجرا بود. نتیجهٔ نهایی Build، Lint، APK و Emulator برای این HEAD هنوز ثبت نشده است.
- Android runهای پیشین روی commitهای `ccb07f0` و `495f0e4`، job اصلی Build/JUnit/Lint/APK را با موفقیت گذرانده‌اند؛ jobهای جداگانهٔ Emulator در زمان آخرین بررسی هنوز تکمیل نشده بودند.

این تغییرات صرفاً Candidateهای خارج از Runtime را دقیق‌تر می‌کنند. پذیرش آموزگار، بررسی صفحه‌به‌صفحهٔ منبع و آزمون کودک/دستگاه همچنان گیت‌های مستقل هستند.

---

## اجرای تکمیلی تألیف و گیت کیفیت World 2 — 2026-12-05

**HEAD کد/محتوا:** `495f0e4c1b3808924da51eca712eb2861fd7fda0`  
**Content Release فعال:** `world-1-0.37.0-draft-001` / **Room:** v5

- دو Candidate در درس مقایسهٔ مجموعه‌های ۶ و ۷ و مقایسهٔ طول بازنویسی شدند تا هدف، دستور کودک، راهنمایی و بازخورد هر Activity شاهد متمایزتری داشته باشد.
- کنترل جدید `audit_world2_stage_quality.py` تکرار عین Objective، Instruction و Hint را برای این دو درس رد می‌کند و متن سؤال Renderer را با دستور کودک تطبیق می‌دهد.
- [Contracts #47430539823](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47430539823) روی `ccb07f0`: **PASS**؛ همهٔ مراحل Contracts از جمله اعتبارسنجی Sections 8–10 و ممیزی pedagogical specificity دوازده درس موفق شدند.
- [Android #47430539996](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47430539996) روی `ccb07f0`: در آخرین بررسی در حال اجرا بود؛ نتیجهٔ نهایی اعلام نشده است.
- [Contracts #47430656036](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47430656036) و [Android #47430656057](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47430656057) روی `495f0e4`: در حال اجرا؛ نتیجهٔ نهایی کنترل رگرسیون جدید هنوز ثبت نشده است.
- [Android #47426922400](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47426922400) روی `340d156`: مراحل Build/JUnit/Lint/APK موفق‌اند؛ Emulator instrumentation هنوز در حال اجراست.

این برش هیچ Candidate را وارد Runtime نکرده است. نتیجهٔ Contracts، سلامت ساختاری و گیت‌های ماشینی را نشان می‌دهد و جایگزین بررسی PDF صفحه‌به‌صفحه، راهنمای معلم، بازبینی آموزگار یا آزمون کودک نیست. تمام Candidateهای World 2 همچنان Draft هستند.

---
## کنترل نسخهٔ منبع درسی — 2026-12-04

**کد مبنا:** `0d546a3802e017f36aae7ca09873ddce6401f338`  
**Contracts:** [Run #47266482587](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47266482587) — **PASS**

- صفحهٔ دانلود ثالث، نسخهٔ ریاضی اول ۱۴۰۵–۱۴۰۶ را معرفی می‌کند، اما PDF متصل در شناسنامه خود چاپ شانزدهم ۱۳۹۵ را ثبت می‌کند؛ فایل برای تطبیق چاپ جاری رد شد.
- Source Trace هیچ‌یک از ۴۱ فعالیت بر اساس این PDF تأیید نشده است. وضعیت `NOT_VERIFIED_AGAINST_1405_1406_TEXTBOOK` حفظ می‌شود.
- [Android #47266482624](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47266482624): JUnit/Lint PASS؛ Assemble در آخرین بررسی در حال اجرا. [Android #47265568586](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47265568586): Build/JUnit/Lint PASS؛ Emulator instrumentation هنوز در حال اجراست.
- محتوای World 1 Draft باقی می‌ماند؛ هیچ صفحه/فعالیتی بر مبنای PDF ۱۳۹۵ تأیید یا منتشر نمی‌شود.

---

## ممیزی تطابق شیء، متن و دارایی‌های Renderer — 2026-12-04

**کد مبنا:** `ddf613ec8ab5e9e78fdd706788463b29a1544db8`  
**Content Release:** `world-1-0.37.0-draft-001` / **Room:** v5

- در compare-sets، متن «گل/دانه» با برگ/مهرهٔ واقعی Renderer هماهنگ شد.
- در number-build، فعالیت ۳+۲ و انتقال ۱+۴ اکنون با مهرهٔ واقعی و Manifest دارایی سازگارند.
- Validator تمام assetId/itemAssetIdهای promptData را با Manifest و دارایی‌های داخلی Renderer تطبیق می‌دهد؛ اسکن ۴۱ Activity هیچ مغایرتی باقی نگذاشت.
- [Contracts #47266482587](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47266482587): **PASS**.
- [Android #47266482624](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47266482624): JUnit **PASS**؛ Lint/Build در حال اجرا. [Android #47265568586](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47265568586): Build/JUnit/Lint **PASS**؛ Emulator instrumentation هنوز در حال اجراست.
- هیچ Activity جابه‌جا یا حذف نشده؛ شناسه‌ها، ۷ درس/۴۱ Activity/۴۹ Stage، Content Release و Room v5 حفظ شده‌اند. PA-01 تا PA-08 و تأیید آموزشی بازند.

---

## ممیزی پاسخ‌های محاسبه‌پذیر و اصلاح انتقال الگو — 2026-12-04

**کد مبنا:** `d1a07edbea1dd394333804c4560082c00d58549e`  
**Content Release:** `world-1-0.37.0-draft-001` / **Room:** v5

- [Contracts #47265568625](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47265568625): **PASS**؛ کنترل عمومی پاسخ‌های محاسبه‌پذیر برای انواع فعالیت، گزینه‌های پاسخ و Skill Union درس.
- در `g1-combine-remove-001-a4`، سؤال «چه چیزی تکرار می‌شود؟» با Answer Key عضو بعدی هم‌خوان نبود؛ اکنون دستور می‌پرسد چه شکلی پس از ردیف می‌آید و Stage چهار کارت مستقل را تفکیک می‌کند.
- فعالیت `g1-pattern-001-a4` یک سؤال توصیف واحد تکرار است، نه پیش‌بینی عضو بعدی؛ validator این دو الگوی پاسخ را جداگانه بررسی می‌کند.
- [Android #47265568586](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47265568586): JUnit **PASS**؛ Lint در آخرین بررسی در حال اجراست. [Android #47265186519](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47265186519) روی کد UI: JUnit/Lint **PASS**؛ Assemble در حال اجرا بود. Emulator instrumentation هنوز نتیجهٔ نهایی ندارد.
- هیچ Activity جابه‌جا یا حذف نشده؛ شناسه‌ها، ۷ درس/۴۱ Activity/۴۹ Stage، Content Release و Room v5 حفظ شده‌اند. PA-01 تا PA-08 و تأیید آموزشی بازند.

---

# گزارش جاری QA و Build — Math Adventure v0.37.0 / Phase 5

تاریخ ممیزی: 2026-12-04

## پیگیری ممیزی معنایی World 1 — 2026-12-04

**آخرین کد محتوایی آزموده‌شده:** `87c5f246295095c57db6435f6fda3ff406df682a`  
**HEAD مستندات:** `88cf379bc4267cb5073cda2a41571490e8d04fc8`  
**Content Release:** `world-1-0.37.0-draft-001` / **Room:** v5

- [Contracts #47262604336](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47262604336): **PASS** روی کد 87c5؛ کنترل‌های semantic alignment، Stage Activity link، Renderer/promptData، محدودیت متن و Source Trace موفق شدند.
- [Android #47262604684](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47262604684): JUnit، Lint، Compile/Assemble، Debug/Release APK، SHA-256، Artifact upload و Room schema registration **PASS**؛ Room/Compose/Accessibility instrumentation روی Emulator در حال اجراست.
- [Contracts #47262836331](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47262836331) روی HEAD مستندات 88cf: **PASS**.
- [Android #47262836279](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47262836279) روی HEAD مستندات: JUnit **PASS**؛ Lint و مراحل بعدی Build هنوز در حال اجرا هستند.
- اصلاحات محتوایی در گزارش `WORLD_1_CONTENT_AUDIT_V0.4_FA.md` ثبت شده‌اند. PA-01 تا PA-07 و تأیید آموزگار باز هستند.
- Instrumentation روی Emulator هنوز نتیجهٔ نهایی ندارد؛ هیچ تأیید آموزشی یا انتشار محتوایی اعلام نمی‌شود.

---

## ممیزی محتوایی World 1 — 2026-12-04

**آخرین تغییر کدِ بررسی‌شده:** `464e6f5648c72ea1ea263479753affec8f5a625f`  
**آخرین HEAD مستندات در زمان ثبت:** `26f669be639e0fe2aee6d38c802c2daeb6abcef7`  
**Content Release:** `world-1-0.37.0-draft-001` / **Room:** v5

- [Contracts Run #47261153212](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47261153212) روی کد `464e6f56`: **PASS**؛ اعتبارسنجی Pilot Pack، ۴۹ Stage، runtime activity order، ممیزی pedagogical alignment، Source Trace و کنترل‌های Android foundation موفق شدند.
- ممیز آموزشی: ۱۰ یافته (۷ high_review، ۳ review)، صفر خطای Trace در ممیزی هم‌ترازی، یک چرخهٔ پیش‌نیاز. جزئیات در `WORLD_1_CONTENT_AUDIT_V0.4_FA.md`.
- [Contracts Run #47261233273](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47261233273) روی SHA مستندات `e97c8df7`: **PASS**.
- [Android Run #47261153121](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47261153121) روی کد `464e6f56`: JUnit **PASS**؛ Lint در آخرین بررسی در حال اجرا بود؛ Assemble، APK، SHA-256 و Room schema هنوز در همان اجرا نهایی نشده بودند.
- [Android Run #47261233276](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47261233276) روی HEAD گزارش `e97c8df7`: JUnit **PASS**؛ Lint در آخرین بررسی در حال اجرا بود.
- اجرای Instrumentation روی Emulator/دستگاه و آزمون کودک هنوز شاهد مستقل ندارند.
- اصلاحات Stage copy و validatorهای جدید در کد `464e6f56` قرار دارند؛ گزارش ممیزی و مستندات وضعیت پس از آن تغییر مستنداتی‌اند.

**محدودیت:** PASS قراردادها به معنی تأیید آموزشی یا تأیید منبع رسمی نیست. World 1 همچنان Draft است؛ PA-01 تا PA-07 و چرخهٔ Skill Graph باز هستند.

## آخرین گیت CI روی کد مبنا — 2026-12-04

**HEAD مستندات:** `8829a5a54883fbb1d71f19e21e347e9e78c4df0b`  
**آخرین SHA کدِ آزموده‌شده:** `bc179975c32175e9066a3451a1bd81d721a7435b`  
**شاخه:** `main`  
**نسخه:** Android 0.37.0 / Content Release `world-1-0.37.0-draft-001` / Room v5

- [Contracts / repository checks — Run #413](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47221410593): **PASS** روی SHA `87138da8`.
- [Android pilot build — Run #412](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47221039895): **PASS** در JUnit، Lint، Compile/Assemble، ساخت Debug/Release APK، تولید SHA-256، بارگذاری Artifact و ثبت Room schema روی SHA کد `bc179975`.
- [Android Run #413](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47221410608) روی SHA مستندات `87138da8`: JUnit و Lint PASS؛ Compile/Assemble در آخرین بررسی در حال اجرا بود.
- اجرای Instrumentation واقعی روی Emulator/دستگاه هنوز شاهد مستقل ندارد؛ گیت M0/Accessibility کامل بسته نشده است.
- نقشهٔ یادگیری: کل ردیف درس tappable است؛ تست Compose هدف ۳۶۰dp، RTL و Reduce Motion را پوشش می‌دهد.
- دو رابطهٔ Skill Graph برای `CNT-003`/بخش ۱ و `DAT-002`/بخش ۲ اصلاح شدند. ممیزی Source Trace همچنان ۱۶ هشدار در ۶ Activity دارد؛ جزئیات و تصمیم محافظه‌کارانه در `WORLD_1_ACTIVITY_AUDIT_V0.3.md` ثبت شده است.
- ۷ درس، ۴۱ Activity، ۴۹ Stage، شناسه‌های پایدار، Content Release فعال و Room v5 حفظ شده‌اند.
- تمام محتوای ۴۱ Activity و ۴۹ Stage همچنان Draft است؛ PASS فنی به معنی تأیید آموزشی نیست.

---

## اولین برش محتوایی دنیای ۲ — بخش ۷: نمادهای ۱ و ۲ — 2026-12-01

- Lesson Design Spec، Stage Map و پنج Activity Candidate برای `g1-world2-number-symbols-1-2-001` ایجاد شدند.
- Skillهای این درس `NUM-001` و `TOOL-001` هستند؛ عضویت هر دو در Section 7 و Skill Graph تأیید شد. `CNT-001` به‌علت اختلاف Section membership وارد این درس نشده است.
- قرارداد Renderer: متن سؤال `symbol_match` مقدار هدف را افشا نمی‌کند؛ تعداد از نمایش دیداری اشیا برداشت می‌شود و کودک نماد متناظر را انتخاب می‌کند.
- دو Compose test برای سؤال‌های مقدار ۱ و ۲ در `DomainActivityBoardsTest.kt` اضافه شدند.
- `scripts/validate_world2_section07_numeral_vertical_slice.py` به Contracts Workflow متصل شد؛ Schema، Trace و منطق پاسخ بررسی می‌شوند.
- بررسی ساختاری دستی: ۷ Stage و پنج Candidate؛ اتصال دقیق Stageها، Skillها، Source Trace و پاسخ‌ها سازگار است. این بررسی جای اجرای Schema/CI را نمی‌گیرد.
- Candidateها فقط انتخاب نماد را پوشش می‌دهند؛ نوشتن آزاد رقم و مسیر عددی در بخش ۷ هنوز پوشش داده نشده‌اند.
- Release فعال v0.37 و Room v5 دست‌نخورده‌اند؛ Candidateها Runtime نشده‌اند.
- **CI روی HEAD جدید هنوز تأیید نشده است.**

---

## دومین برش محتوایی دنیای ۲ — الگوی تکراری — 2026-12-01

- Lesson Design Spec، Stage Map و پنج Activity Candidate برای `g1-world2-repeat-pattern-001` ایجاد شدند.
- Skill هدف `MA-G1-PAT-001` است؛ در نگاشت Section 6 در Curriculum Map و Skill Graph وجود دارد.
- Candidateها از `continue_pattern` و PatternStrip/PatternChoiceBoard/RepeatUnitHighlighter موجود استفاده می‌کنند؛ تغییر Runtime/Renderer/Room schema صورت نگرفته است.
- `scripts/validate_world2_section06_pattern_vertical_slice.py` به Contracts Workflow متصل شد؛ چرخهٔ هر الگو و جواب مورد انتظار را بررسی می‌کند.
- `validate_lesson_stage_maps.py` اکنون همهٔ Stage Mapها را به‌صورت بازگشتی پیدا می‌کند تا مسیرهای nested نیز اعتبارسنجی شوند.
- بررسی ساختاری دستی: ۷ Stage، ۵ Candidate، همهٔ Activityها با Stage درست پیوند خورده‌اند؛ هر الگوی sequence با repeatingUnit اعلام‌شده سازگار است و پاسخ بعدی با چرخه تطبیق دارد. این بررسی جای اجرای validator و CI را نمی‌گیرد.
- محتوای الگوها اصیل اپ و فقط در سطح کلی بخش ۶ / صفحات چاپی ۳۶ تا ۴۲ Trace شده است؛ PDF صفحه‌به‌صفحه و راهنمای معلم بررسی نشده‌اند.
- Release v0.37 و Runtime دست‌نخورده‌اند؛ Candidateها هنوز فعال نشده‌اند.
- **CI روی HEAD جدید هنوز تأیید نشده است.**

---

## اولین برش محتوایی دنیای ۲ — بخش ۶ — 2026-12-01

- Lesson Design Spec، Stage Map هفت‌مرحله‌ای و پنج Activity Candidate برای `g1-world2-combine-remove-001` ایجاد شدند.
- Activityها با Rendererهای موجود `combine_groups`, `story_choice`, `count_objects/finger-model`, `remove_objects` طراحی شده‌اند؛ هیچ کد Runtime/Room schema جدیدی ایجاد نشده است.
- `scripts/validate_world2_section06_vertical_slice.py` از `jsonschema==4.25.1` استفاده می‌کند و در Contracts Workflow اجرا خواهد شد. **نتیجهٔ CI روی HEAD جدید هنوز در دسترس/تأیید نشده است.**
- بررسی ساختاری فایل‌های ذخیره‌شده نشان می‌دهد ۷ Stage و ۵ Candidate وجود دارند؛ شناسه‌ها یکتا هستند، هر Activity دقیقاً یک‌بار به Stage درست وصل شده، Skill IDها در Skill Graph موجودند و پاسخ‌های عددی با Prompt هم‌خوان‌اند. این بررسی دستی/ساختاری جای اجرای JSON Schema validator و CI را نمی‌گیرد.
- Release v0.37 و Pilot Pack فعال دست‌نخورده‌اند؛ هیچ Candidate وارد Runtime نشده است.
- منبع موجود در این گام فقط Source Coverage Register بخش ۶ است؛ PDF صفحه‌به‌صفحه و راهنمای معلم بررسی نشده‌اند. محتوای مثال‌ها به‌عنوان تألیف اصیل اپ ثبت شده است.

### اختلاف‌های ردیابی نیازمند بازبینی
- `PRO-002`: Section 6 در Curriculum Map/Source Register آمده ولی در `relatedSections` Skill Graph نیست.
- `GEO-004`: Section 9 در Curriculum Map آمده ولی در Skill Graph نیست.
- `CNT-001`: Section 7 در Curriculum Map آمده ولی در Skill Graph نیست.
- `MEA-002`: Sections 8 و 10 در Curriculum Map آمده‌اند ولی در Skill Graph نیستند.
- گراف به‌صورت خودکار تغییر داده نشد؛ این موارد باید با منبع و نظر متخصص آموزش حل شوند.
- اختلاف پوشش مفهومی نیز باز است: Source Coverage بخش ۶ اندازه‌گیری و ساخت/تکمیل شکل ساده را می‌گوید، اما Map مهارت MEA برای بخش ۶ ندارد و GEO-004 در Graph تعریف تقارن دارد؛ این موارد بدون PDF/راهنمای معلم و تأیید آموزگار اصلاح نمی‌شوند.

---

## تصمیم معماری و برنامهٔ محتوای World 2 — 2026-12-01

- ADR-019 ثبت شد: یک Pack تجمیعی برای کل پایهٔ اول؛ Pack هدف `g1-grade-1-pack` و Release پیشنهادی `grade1-0.38.0-draft-001`.
- برنامهٔ World 2 شامل بخش‌های ۶ تا ۱۰، ۱۹ Skill ID و سناریوی اولیهٔ ۹ درس نوشته شد؛ ۹ درس هنوز پیشنهاد طراحی‌اند و باید با صفحات کتاب/راهنمای معلم و آموزگار تأیید شوند.
- فهرست canonical هر ۴۱ Activity موجود World 1 برای کنترل prefix Release جدید ثبت شد.
- `scripts/test_world1_release_prefix.py` با ۴۱ شناسهٔ canonical به Contracts Workflow متصل شد؛ این validator ترتیب فعلی را در برابر تغییرهای ناخواسته کنترل می‌کند. نتیجهٔ اجرای CI روی HEAD جدید هنوز تأیید نشده است.
- هیچ Activity/درس World 2 به Pack یا Runtime فعلی افزوده نشده؛ فایل فعال هنوز `pilot_pack_01.sample.json` با Release v0.37 است.
- Session/Attemptهای Release قدیمی حذف یا خودکار منتقل نمی‌شوند؛ Room v5 بدون تغییر می‌ماند.
- این اسناد طراحی‌اند؛ CI/Android build یا QA جدیدی را اثبات نمی‌کنند.

---

## پولیش بصری دنیای ۱ — 2026-12-01

- هفت تصویر صحنهٔ درس و یک تصویر جشن موجود نگه داشته شدند؛ ۱۱ Cue برداری Compose جایگزین Emojiهای Visual-first شدند.
- توضیح کامل semantics و متن‌های کودک‌محور حفظ شدند. تست Compose و contract check مربوط افزوده شدند.
- گزارش پذیرش v0.37 ثبت می‌کند: ۷ درس / ۴۱ Activity / ۴۹ Stage؛ ۳۵ جایگاه فعالیت‌محور و ۱۴ جایگاه Story/Evidence بدون Activity مستقل.
- CI، اجرای Compose/Instrumentation روی Android و بازبینی آموزگار/کودک برای HEAD فعلی هنوز تأیید نشده‌اند.

---

## آماده‌سازی مسیر چندجهانی و دنیای ۲ — 2026-12-01

- SHA کد: `d004908d87b9da0f5b4427131e93bc78786fddaa`.
- شرط World 1-only در `CurriculumSectionRow` حذف شد؛ نمایش درس‌های Activity-backed دیگر به بخش‌های ۱ تا ۵ محدود نیست.
- عنوان و پیام‌های مسیر پیشرفت عمومی شدند؛ تست Compose برای بخش ۶ و قرارداد ایستای Curriculum اضافه شدند.
- این تغییر فقط مسیر نمایش/ناوبری نقشه را آماده می‌کند و **به معنی ایجاد محتوای دنیای ۲ نیست**.
- تصمیم معماری Pack در ADR-019 ثبت شد؛ Runtime همچنان `pilot_pack_01.sample.json` و Release v0.37 را می‌خواند. تولید محتوای World 2 هنوز آغاز نشده است.
- CI روی SHA جدید هنوز بررسی نشده و هیچ نتیجهٔ PASS برای این HEAD ثبت نمی‌شود.

---

## G2 — Retry، وضعیت‌های مشترک و Navigation Motion — 2026-12-01

### وضعیت کد
- آخرین SHA کد G2 پیش از ثبت مستندات: `3ebb950a4a8187b96025b3a568778b57bd8414f0` روی `main`.
- Retry اولیهٔ Pilot اکنون بارگذاری محتوا و normalize کردن Session را مجدداً انجام می‌دهد؛ observer قدیمی لغو و observer تازه ساخته می‌شود.
- سه state مشترک Loading/Empty/Error در Home، صفحهٔ Pilot و Review Library متصل شده‌اند.
- Navigation Compose با جهت‌های Start/End برای مسیر forward و pop و با غیرفعال‌سازی همهٔ انیمیشن‌ها در Reduce Motion تنظیم شده است.
- یک تست Instrumentation برای recovery از خطای موقت loader، سه تست Compose برای stateهای جدید و یک contract check برای جهت RTL/Reduce Motion اضافه شده‌اند.

### وضعیت تأیید
- روی SHA پایهٔ پیش از G2 یعنی `b9ade45fc1eeff7966a76ca6da57acb65ffb549f`، Android job در Run [46639492183](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46639492183) شامل JUnit، Lint، Debug/Release Build، checksum و artifact upload **PASS** بود.
- در آخرین بررسی همان Run، job مربوط به Room/Compose/Accessibility instrumentation هنوز `in_progress` بود.
- Contracts Run پایه نیز PASS گزارش شده بود؛ اما هیچ‌یک از این اجراها، تغییرات G2 را شامل نمی‌شدند.
- **نتیجهٔ CI روی SHA کد G2 هنوز تأیید نشده است.** تست‌ها و validatorها در repository ثبت شده‌اند، ولی تا دریافت نتیجهٔ همان HEAD هیچ PASS کلی برای G2 یا Release Candidate اعلام نمی‌شود.

### مرز تغییرات
- Room v5، schemaها، migrationها، ActivityAnswerEvaluator و قراردادهای پاسخ تغییر نکرده‌اند.
- این تغییرات مستقیماً روی `main` اعمال شدند؛ branch و PR جدیدی ایجاد نشد.
- QA واقعی TalkBack، contrast، focus در RTL و رفتار روی دستگاه هدف همچنان جداگانه لازم است.

---

## آخرین گیت قطعی و Sprint یکپارچه UI/UX — 2026-11-30

### Run #102 — بستن گام ۳ دنیای ۱
- SHA پایه: `6c7e7fcc61a1d85228dcd63f394de87b0b44607b`.
- Android و `room-instrumentation`: **PASS**؛ لاگ نهایی Emulator صریحاً `OK (46 tests)` و `ANDROID INSTRUMENTATION SUMMARY: OK (46 tests)` را ثبت کرد.
- Android Lint، Gradle JUnit، Build و ساخت Debug و unsigned Release APK: **PASS**.
- Contracts: **PASS** — [Run #102](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46478690285).
- نتیجه: گیت گام ۳ بسته شد و این baseline با 46/46 قطعی است.

### Sprint UI/UX گام ۱ — کد روی main
- HEAD ثبت‌شده در زمان تهیه گزارش: `6ae717c80db92f331e9e2cf99b48d249f4dd16c3`.
- CTA سه‌بعدی مشترک `Tactile3DButton` با لبهٔ پایین تیره، حداقل 56dp، semantics و انیمیشن لمس سازگار با Reduce Motion.
- Home با یک اقدام اصلی شروع/ادامه، صحنهٔ باغ شمارش و Mascot؛ مرور/نقشه و پیش‌نمایش کم‌اولویت شدند.
- Curriculum World 1 به مسیر سینوسی واقعی با خط اتصال منحنی، گره‌های دایره‌ای قابل لمس، حالت‌های شکوفا/فعال/قفل و مسکات کنار گرهٔ فعال تبدیل شد.
- Pilot Activity دارای سربرگ ثابت خروج/پیشرفت، بوم مرکزی اسکرول‌پذیر، متن دستور + TTS و پنل بازخورد پایین همراه CTA ثابت است.
- LessonScreens، ReviewLibrary و LearningProgress از CTA مشترک، فاصله/قاب همسان، کلیدهای پایدار و گروه‌بندی memoize استفاده می‌کنند.
- سه تست Compose تازه: `tactilePrimaryButtonIsReadableAndTapAccessibleAt360RtlFontScaleWithReduceMotion`، `pilotBottomFeedbackPanelStaysReadableAt360RtlFontScaleWithReduceMotion`، `windingGardenPathKeepsCircularNodesAccessibleInRtlWithReduceMotion`. هر کدام دقیقاً یک `setContent` دارند و RTL/360dp/FontScale 1.5/Reduce Motion را پوشش می‌دهند.

### CI روی HEAD کد
- Contracts Run #110: **PASS** — [46494203565](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46494203565).
- Android Run #110: [46494203079](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46494203079) هنگام ثبت این گزارش **در حال اجرا** بود؛ نتیجهٔ Lint، Build و Emulator هنوز قطعی نشده است.
- Run #102 برابر 46/46 است؛ تعداد تست‌های Run #110 تا زمان دریافت لاگ نهایی اعلام نمی‌شود.

### کنترل‌های عدم شکست و QA میدانی
- `ActivityAnswerEvaluator`، `ActivityRendererRegistry`، `contracts/` و Room v5/Migrations دست‌نخورده‌اند.
- Tap باقی مانده است؛ Drag اجباری نشده و هیچ مکانیک Streak/Lives/Currency/Store/Loot Box/Leaderboard افزوده نشده است.
- بررسی واقعی TalkBack، RTL focus، contrast، 360dp و Font Scale 1.5 روی دستگاه‌های هدف و بازبینی آموزگار همچنان QA میدانی لازم دارد.

---

## نتیجهٔ CI و QA — گام‌های ۱ و ۲

### گیت گام ۱ — Run #93
- Commit: `783c110ef6b4b2ee7c292a4646b5a251e735b21b`.
- Contracts: **PASS** — [Run 46426278812](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46426278812).
- Android + Room Instrumentation: **PASS** — [Run 46426278949](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46426278949).
- AndroidJUnitRunner: **38/38 تست PASS**؛ JUnit، Lint، کامپایل AndroidTest، Debug و unsigned Release APK، checksum و Room schema registration همگی موفق بودند.

### گام ۲ — آخرین Commit کد
- Commit: `a3a0590e85ee014aba6fb415dc526081ce2341d1` روی `main`.
- Contracts: **PASS** — [Run 46464924524](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46464924524).
- Android Job در [Run 46464924409](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46464924409): **PASS کامل** — JUnit، Lint، کامپایل AndroidTest، Debug/unsigned Release APK، SHA-256، Artifact و KSP Room schema registration موفق شدند.
- Gradle JUnit: **PASS**.
- Android Lint: **PASS**.
- کامپایل AndroidTest: **PASS**.
- Debug و unsigned Release APK: **PASS**؛ هر دو SHA-256 تولید و Artifact `math-adventure-android-apks` آپلود شد.
- KSP Room schema registration: **PASS**؛ نسخه و Snapshot Room v5 تغییر نکرد.
- پس از رفع خطای setContent تکراری، Run #97 روی Commit 610b20b در Android و Contracts کامل PASS شد؛ Emulator با 42/42 تست PASS ثبت کرد. Android Run #97: https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46470883732 ؛ Contracts Run #97: https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46470883694.
- چهار تست Compose برای Tap-to-Count مهره/برگ، پنج‌خانه در Reduce Motion، خوشه Subitizing با انتخاب عدد، و بررسی برگ بدون مصرف پاسخ افزوده شده‌اند.
- گیت پایهٔ Step 2 اکنون قطعی است: 42/42 PASS روی Emulator؛ خطای تست با یک setContent و تعویض state مهره/برگ اصلاح شد.

### ممیزی رفتار مسیر تولیدی
- `a1` و `a5` از مسیر واقعی `ActivityPrompt.CountSequence` و همان `onTapObject` در Pilot استفاده می‌کنند؛ Tap برای تکمیل کافی است و سینی شمارش با ترتیب لمس فارسی پر می‌شود.
- `a2`، `a3` و `a4` از مسیر واقعی `ActivityPrompt.CountTotal` رندر می‌شوند؛ بوم بررسی برگ از انتخاب عدد مجزا است.
- گزینه‌های عددی حداقل 60dp هستند؛ Tokenها حداقل 48dp و برگ‌های باغچه 56dp حداقل دارند.
- Reduce Motion برای Five Frame پرشدن مستقیم دارد؛ Bounce و انیمیشن پله‌ای به حرکت اجباری تبدیل نمی‌شوند.
- پاسخ‌ها و semantics فارسی حفظ شده‌اند؛ Drag هیچ‌گاه جایگزین Tap نشده است.
- `ActivityAnswerEvaluator`، `ActivityRendererRegistry`، `contracts/` و Room v5 تغییر نکرده‌اند.

## گام ۳ — تعمیم رندرها و صفحات World 1

- Arithmetic: گروه‌های رنگی، شمارندهٔ فارسی و تغییر اندازهٔ نرم هنگام تغییر تعداد.
- Number Path: سنگ‌فرش باغچه‌ای، ردپای روشن تا انتخاب و نشانگر کاراکتر.
- Pairing: اتصال دیداری جفت‌ها با خط رابط، نشان مرکزی و Spring.
- Pattern: واحد تکرار برجسته، جای خالی دارای هاله و گزینهٔ منتخب با Spring.
- Data Sorting: بازخورد آیتم و سبد مقصد هنگام دسته‌بندی.
- Geometry: تأکید واضح‌تر ضلع و گوشهٔ انتخابی روی Canvas.
- Story Choice: نمادهای بزرگ‌تر، رنگ‌بندی دیداری و متن کمکی کوتاه.
- Home: قاب یکپارچهٔ تصاویر با گوشه‌های گرد و سایه.
- Curriculum Map: مسیر باغچه‌ای World 1 با گره‌های کامل/فعال/قفل.
- Lesson Intro/Complete/Completion: Mascot و WorldStageProgressBar متصل به دادهٔ واقعی درس.

### چهار تست Compose جدید — هر تست با یک setContent
1. numberPathGardenStonesIlluminateTrailAndRemainTapAccessibleWithReduceMotion
2. pairingBoardShowsAccessibleSpringConnectorAfterTapPairingWithReduceMotion
3. patternMissingSlotHintGlowAndSpringChoiceRemainAccessibleWithReduceMotion
4. curriculumAdventurePathShowsBloomingActiveAndLockedNodesWithReduceMotion

CI همین commit پیش از اعلام PASS بررسی می‌شود؛ آزمون TalkBack/contrast و Font Scaleهای دیگر در QA باقی می‌مانند.

## Phase 5 — Release hardening

- Release با `isMinifyEnabled=true` و `isShrinkResources=true` ساخته شد.
- ProGuard/R8 برای Room و annotationها تنظیم شد؛ serializer reflection ناموجود فرض نشده است.
- Lint با `abortOnError=true` و `checkReleaseBuilds=true` فعال است. `xmlReport` و `htmlReport` به علت deprecated بودن گزینه‌ها حذف می‌شوند؛ Gradle Lint همچنان گزارش‌ها را به‌صورت پیش‌فرض تولید می‌کند.
- اکشن‌های GitHub به نسخه‌های سازگار با Node 24 ارتقا یافته‌اند.
- APK انتشار unsigned است و signing/Play publishing هنوز انجام نشده است.

## Phase 4 — UX فارسی و Accessibility

- commit پیاده‌سازی کد/UI: `b888ca118ba5c13700ed58d52b858100bed0e78e`.
- ۷ درس، ۴۱ Activity، ۴۹ Stage؛ حداکثر متن کودک‌نما ۶۷ نویسه و ارقام ASCII صفر.
- semantics فارسی، کنترل لمسی حداقل ۴۸dp، CTA حداقل ۵۶dp، RTL و Font Scale=۱٫۵.
- Emulator suite روی commit `735c731...`: ۳۶/۳۶ PASS. آزمون میدانی با کاربر TalkBack/contrast/Reduce Motion همچنان جداگانه توصیه می‌شود.

---
## سوابق تاریخی QA و Room
## Room Schema v5

مسیر ثبت‌شده:
`android/app/schemas/com.mathadventure.app.data.local.MathAdventureDatabase/5.json`

- database version: 5
- identity hash: `a51351fb0e2bc45f5fb5b079b01ee3f6`
- شش Entity: `pilot_sessions`, `completed_activities`, `activity_attempts`, `activity_drafts`, `review_attempts`, `review_drafts`.
- هیچ تغییر نسخه یا ساختار پایگاه داده ایجاد نشد؛ Snapshot از Room/KSP واقعی تولید شد.
- Schema JSONهای v1-v4 در history فعلی Git وجود نداشتند. آن‌ها به‌صورت دستی یا تخمینی ساخته نشدند. Migrationهای قدیمی همچنان با تست‌های SQLite/Instrumentation بررسی می‌شوند.

## تست‌ها و Source Set

- ۱۹ فایل `*Test.kt` در مسیر استاندارد `src/test/java/...` وجود دارد.
- مجموع ۳۸ annotation از نوع `@Test` در این فایل‌ها شمارش شد.
- ۱۰ فایل `*Checks.kt` حذف و توابع legacy آن‌ها در wrapperهای JUnit منتقل شدند.
- هیچ `Checks.kt` قدیمی در مخزن باقی نمانده است.
- `android/scripts/test-domain.sh` اجرای استاندارد Gradle JUnit را فراخوانی می‌کند.
- AndroidTest source set: ۳۵ تست؛ ۲ کاتالوگ محتوا، ۲۵ Progress/Room/Migration/Review و ۸ برد تعاملی Compose.

## Refactor انجام‌شده

| فایل قدیمی | خروجی ساختاری |
|---|---|
| `ui/MathAdventureApp.kt` | wrapper پایدار + `ui/navigation/MathAdventureNavigation.kt` + شش Screen/Component زیر `ui/screens/` |
| `ui/DomainActivityRenderers.kt` | ۸ Renderer تخصصی زیر `ui/activities/` |
| `ui/CountingVerticalSliceScreen.kt` | `CountingVerticalSliceScreen.kt`، `CountingVerticalSliceStages.kt`، `CountingVerticalSliceBoards.kt` |
| `presentation/pilot/PilotSessionViewModel.kt` | `PilotAppUiState.kt` استخراج شد؛ ViewModel باقی‌مانده ~۷۷۹ خط و نیازمند استخراج UseCase/Coordinator بیشتر است |
| `data/progress/PilotProgressRepository.kt` | `ProgressDraftModels.kt`، `ProgressPersistenceMappers.kt`، `ProgressEvidenceMapper.kt`؛ Repository باقی‌مانده ~۶۹۶ خط و نیازمند تفکیک بیشتر است |
| `data/content/ActivityContentValidator.kt` | `ActivityAnswerOptionsValidator.kt` و `ActivityPromptStructureValidator.kt` |

### Data / I/O و Compose

- Pilot content pack و Skill Graph پس از parse cache می‌شوند؛ فراخوانی اولیه همچنان در مسیر IO است.
- Room query/transactionهای suspend در مسیرهای فعلی IO حفظ شده‌اند.
- `database.withTransaction` در عملیات چندجدولی Repository حذف یا تضعیف نشده است.
- `HomeScreen` مدل مشتق‌شدهٔ Learning Trail را با `remember` نگه می‌دارد.
- بهینه‌سازی جامع `@Immutable`/`@Stable`، Lazy keys و Stability هنوز کامل نشده و در Backlog باقی است.

## موارد باز و محدودیت‌های QA

1. تکمیل extraction در `PilotSessionViewModel` و `PilotProgressRepository`.
2. بررسی خطر نشست‌های قدیمی index-based و طراحی مهاجرت به Activity ID پایدار بدون حذف تاریخچه.
3. اجرای TalkBack، RTL focus، Font Scale بزرگ، contrast، Reduce Motion و آزمایش واقعی 360dp روی دستگاه.
4. بازبینی آموزگار برای ۴۱ Activity و ۴۹ Stage؛ همهٔ محتواها Draft باقی مانده‌اند.
5. بررسی چرخهٔ Skill Graph `MA-G1-CNT-006 ↔ MA-G1-NUM-008` با متخصص آموزش؛ چرخه عمداً دست‌کاری نشده است.
6. آزمون force-stop/process-death واقعی روی دستگاه مستقل از تست بازگشایی DB.

**گیت Phase 3:** Android/Emulator و Contracts در commitهای ثبت‌شده PASS هستند؛ اجرای مجدد هر دو Workflow روی HEAD نهایی که شامل Snapshot و گزارش وضعیت است، شرط آخر قبل از تأیید نهایی و ورود به فاز ۴ خواهد بود.

- Push نهایی مستندات از مسیر GitHub Contents API ثبت شد تا رویداد عادی push روی main نیز فعال شود؛ نتیجهٔ Workflow پس از این commit بررسی می‌شود.

 
## برش Number Writing — وضعیت Draft

قابلیت ردگیری هدایت‌شدهٔ رقم‌های ۱ و ۲ از نظر مدل دامنه، UI، ارزیاب هندسی و ذخیره‌سازی به مخزن اضافه شده است. گیت‌های باقی‌مانده: اجرای Contracts و Android CI، تست روی Emulator/دستگاه واقعی با RTL و اندازه‌نمایش‌های مختلف، بازبینی آموزگار برای مسیرهای رقم و تکمیل بررسی منبع PDF/راهنمای معلم. تا آن زمان این دو Activity در Runtime نیستند و شاهد آن‌ها معادل نوشتن مستقل یا mastery محسوب نمی‌شود.

## پیگیری UI-01 تا UI-03 مرجع P05/P06

- در UI جاری Home، دو کاشی بدون عنوان P05 با CTAهای «نقشه یادگیری» و «انتخاب تمرین» جایگزین شده‌اند؛ تست Compose مسیر هر دو را لمس و callback را بررسی می‌کند.
- glyphهای نقشه/مرور به شکل Canvas هستند و دیگر مربع placeholder وجود ندارد.
- گره‌های درس سه نشان گل/جوانه/برگ مستقل از رنگ و stateDescription فارسی دارند؛ تست Compose هر سه نشان را بررسی می‌کند.
- وضعیت این سه مورد در Issue Register تا پایان اجرای Emulator «منتظر CI» باقی می‌ماند؛ تصاویر P05/P06 مرجع هنوز به‌روزرسانی نشده‌اند.

## اصلاحات پس از Emulator روی 0eac921

- تست Emulator تعداد ۹۰ تست را اجرا کرد؛ سه شکست شامل state toggle بازخورد و دو اختلاف رقم فارسی/لاتین در fixtureهای LearningTrail بود.
- PilotBottomFeedbackPanel اکنون از TextButton استاندارد با stateDescription پویا استفاده می‌کند.
- fixtureهای LearningTrail برای تطابق با متن رابط، از toPersianDigits() استفاده می‌کنند.
- وضعیت موارد تا پاس‌شدن Emulator مجدد باز می‌ماند.

## همگام‌سازی validator با کنترل راهبرد بازخورد

- پس از جایگزینی toggleable با TextButton، Contracts یک الزام قدیمی و ناسازگار دربارهٔ حضور toggleable را گزارش کرد.
- validator اکنون TextButton، callback یکتای تغییر وضعیت و semantics نام/وضعیت را الزام می‌کند و هم‌زمان هر مسیر کلیک یا semantics دوم را رد می‌کند.
- این تغییر فقط قرارداد ایستا را با کنترل نهایی همگام می‌کند؛ تأیید رفتاری هنوز وابسته به Emulator است.

## گیت Android/Emulator روی `d8ebaf1` — 2026-12-04

- Android lint: **PASS**.
- Compile Android tests و ساخت APKهای Debug و minified Release: **PASS**.
- Room/Compose/Accessibility instrumentation: **95/96 PASS**؛ یک شکست مشخص در stateDescription دکمهٔ «روش پیشنهادی» در `pilotBottomFeedbackPanelStaysReadableAt360RtlFontScaleWithReduceMotion`.
- تست تعاملی Story Choice (`storyChoiceRequiresMovingBothGroupsBeforeChoosingTheStoryModel`) در همین اجرا **PASS** شد.
- Contracts روی `d8ebaf1`: **PASS**؛ ۳۳ گام workflow موفق، شامل ۲۴ تست Python و اعتبارسنجی نقشهٔ مرحله.

## اصلاح هدفمند پنل بازخورد — منتظر اجرای مجدد Emulator

- مقدار stateDescription اکنون در مرحلهٔ Composition محاسبه و به semantics modifier داده می‌شود؛ تست علاوه بر باز شدن، بسته شدن مجدد و پنهان شدن متن راهنما را نیز بررسی می‌کند.
- تا PASS شدن workflow جدید Emulator، مورد دسترس‌پذیری بسته تلقی نمی‌شود.
## اجرای کامل Android روی `9ef4db0` — 2026-12-04

- Gradle JUnit: **PASS**.
- Android lint: **PASS**.
- Compile Android tests و ساخت APKهای Debug و minified Release: **PASS**؛ فایل‌های APK و SHA-256 تولید شدند.
- ثبت KSP-generated Room schema snapshot: **PASS**.
- Emulator instrumentation: **95/96 PASS**؛ تنها شکست `pilotBottomFeedbackPanelStaysReadableAt360RtlFontScaleWithReduceMotion` بود. گزارش Semantics نشان داد پس از فعال‌سازی کنترل، وضعیت و متن دکمه همچنان حالت بسته را نشان می‌دهند.
- Contracts/repository checks: **PASS**؛ همهٔ گیت‌های محتوایی و فنی workflow موفق شدند.

## اصلاح بعدی پنل بازخورد — منتظر Emulator

- کنترل راهنما اکنون یک Row بومی با یک مسیر `clickable(role = Role.Button)` است؛ نام و شرح وضعیت در درخت semantics همان کنترل نگهداری می‌شوند.
- تست بازشدن با لمس واقعی و بسته‌شدن با کنش accessibility را جداگانه بررسی می‌کند و متن‌های «دیدن روش»/«کمتر» را نیز کنترل می‌کند.
- تا موفقیت Emulator روی commit جدید، این مورد بسته تلقی نمی‌شود.
## پیگیری Android Run #523 و اصلاح محتوای مقایسه — 2026-12-04

- روی commit `60d4a03`، Contracts **PASS** شد؛ Android Gradle JUnit **PASS** و lint در زمان ثبت این گزارش در حال اجرا بود. نتیجهٔ نهایی Emulator هنوز ثبت نشده بود.
- اجرای قبلی روی `9ef4db0`، JUnit/Lint/Build/APK/Room schema را گذراند اما Emulator با ۹۵/۹۶ تست و همان شکست پنل «روش پیشنهادی» پایان یافت.
- اصلاح بعدی پنل با یک Row بومی و یک مسیر clickable، تست مستقل لمس واقعی و accessibility action را اضافه کرده است؛ نتیجهٔ آن فقط پس از Emulator روی SHA نهایی تأیید می‌شود.
- بازبینی محتوایی جداگانه، دستور مبهم hands_on در `g1-compare-sets-001-a1` را با گردش‌کار واقعی PairingBoard هماهنگ کرد. این تغییر فقط متن/validator است و Progress را جابه‌جا نمی‌کند.
## ریزاصلاح پس از Contracts Run #524

- validator جدید تطبیق متن hands_on با CTA واقعی `PairingBoard` را بررسی کرد. متن Stage از عبارت کلی «مقایسه را ثبت کن» به نام دقیق دکمهٔ «ثبت مقایسه» تغییر یافت تا راهنمای کودک با کنترل دیداری یکسان باشد.
- اجرای دوبارهٔ Contracts و Android روی SHA جدید هنوز باید تأیید شود.
## اصلاحات پس از گیت‌های `38e8d1c`

- Contracts گیت متن دانش‌آموزی را اجرا کرد و سه متن جدید را به‌دلیل عبور از ۸۰ نویسه رد کرد؛ متن‌ها کوتاه شدند، بدون حذف ترتیب انتخاب مهره/جفت و ثبت.
- Android روی commit قبلی به‌دلیل unresolved reference برای helper `click()` در تست Compose متوقف شد؛ ورودی لمسی تست به توالی `down/up` تغییر یافت. اجرای مجدد روی SHA جدید لازم است.
## تکمیل محتوایی بعد از `bf5cc73`

- درس `g1-number-build-001` در objective، نقش هدف اصلی ساخت پنج و تمرین‌های مکمل هندسه/داده را صریح می‌کند.
- در دو Stage چندفعالیتی، کار اصلی و مکمل به گام‌های جدا و پرسش‌های شماره‌دار تبدیل شدند؛ Evidence Plan مستقل باقی ماند.
- validator اکنون این تمایز را به‌عنوان شرط پایداری متن کنترل می‌کند. اجرای Contracts/Android روی SHA جدید هنوز لازم است.
## بازبینی مستقل StageMap تفریق — طراحی بستهٔ مرور خارج از Stage انتقال

- StageMap پیشنهادی اکنون انتقال SUB-001 را به یک Activity محدود می‌کند؛ Activityهای PAT/GEO/DAT در بستهٔ مرور مستقل اختیاری قرار دارند و دیگر به `transfer.activityIds` متصل نیستند.
- Schema و تست ساختاری، عدم هم‌پوشانی، یکتایی و Skill evidence مستقل را کنترل می‌کنند.
- این فقط طرح Draft است و هنوز Runtime UI/Navigation برای نمایش کارت‌های مرور پیاده نشده است؛ Pack فعال و ترتیب Releaseها ثابت‌اند.
## اصلاح محتوایی تکمیلی درس shapes-data

- دستور DataGrid/چوب‌خط اکنون شرط تکمیل همهٔ ردیف‌ها را که برای فعال شدن ثبت پاسخ لازم است توضیح می‌دهد؛ هدف پرسش همچنان تعداد ردیف پرنده‌ها باقی است.
- دسته‌بندی سه شیء در Activity بعدی و شواهد آن جداست. validator این جدایی و دادهٔ واقعی Renderer را کنترل می‌کند.
## گیت زیرساختی Emulator — اجرای `65ee73c`

- Android build/lint/JUnit و تولید APK موفق بودند.
- Emulator به‌علت ناپایداری system image در نصب APK متوقف شد: `Broken pipe (32)`، `Cannot access system provider: settings` و `StorageManager.getVolumes()` روی null. `AndroidJUnitRunner` اجرا نشد؛ این مورد شکست assertion اپ نیست.

## اصلاح CI Emulator روی TCG

- preflight اکنون Settings Provider و Binder serviceهای activity/package/mount را قبل از نصب APK می‌سنجد؛ در نصب ناموفق diagnostics و خطاهای system_server ثبت می‌شود.
- در صورت ناپایداری سرویس‌ها، recovery با reboot خود Emulator انجام می‌شود؛ resource budget نیز به ۲ core/۳GB RAM/۷۶۸MB heap افزایش یافت.
- تست‌ها و assertionها حذف یا تضعیف نشده‌اند؛ CI روی SHA جدید باید این رفتار بازیابی را تأیید کند.
## برش بعدی محتوا — StageMap ساخت الگو

- Candidate `g1-pattern-build-foundation-a1` اکنون یک StageMap هفت‌مرحله‌ای برای Release پس از ۰٫۳۸ دارد. فعالیت a2 فعلی فقط در Releaseهای قدیمی باقی می‌ماند؛ Candidate با ID مستقل جایگزین آن می‌شود.
- قاعدهٔ ترتیب در StageMap schema اکنون Boolean است؛ ترتیب ساخت در Candidate true ثبت شده است.
- تست قراردادی Schema و اتصال Stage/Activity/Skill را بررسی می‌کند. Candidate و StageMap همچنان Draft و نیازمند تأیید منبع/آموزگارند.
## وضعیت تجمیعی پس از StageMap الگو — ۴ دسامبر ۲۰۲۶

**HEAD محتوا:** `c8501815a0fee72195b5cf7bb75d1e9111f8d488`.

- Contracts/Repository checks Run #531: **PASS**.
- Android Run #531: JUnit **PASS**؛ lint، compile تست‌ها، assemble Debug/Release، SHA-256 و Room KSP schema registration **PASS**.
- Room/Compose/Accessibility instrumentation Run #531: هنگام ثبت گزارش هنوز در حال اجرا بود؛ نتیجهٔ تست روی Emulator تأیید نشده است.
- Emulator TCG recovery در commit `19b5d89` تقویت شد؛ preflight اکنون Settings Provider و Binder serviceهای package/activity/mount را کنترل می‌کند و برای خرابی system service diagnostics و reboot recovery دارد. تا موفقیت AndroidJUnitRunner، این اصلاح زیرساختی نیز تأیید نهایی رفتاری ندارد.

### وضعیت اصلاحات محتوایی

- compare-sets: دستور PairingBoard و هدف اصلی مقایسه با تمرین مکمل DataGrid هماهنگ شدند.
- number-build: هدف ساخت پنج از تمرین مکمل هندسه/داده تفکیک متنی شد.
- shapes-data: تکمیل همهٔ ردیف‌های چوب‌خط قبل از دسته‌بندی مستقل صریح شد.
- combine/remove: StageMap Draft انتقال را فقط به SUB-001 محدود می‌کند و PAT/GEO/DAT را در review deck اختیاری خارج از Stage قرار می‌دهد.
- pattern: Candidate ساخت مرتب قطعه‌ها و StageMap هفت‌مرحله‌ای post-0.38 آماده است؛ Activity قدیمی a2 فقط در Releaseهای قبلی می‌ماند.
- Story Choice: Candidate جابه‌جایی واقعی دو گروه و Compose test وجود دارد؛ خارج از Pack فعال است.

ممیزی خودکار فعال World 1 همچنان ۱۲ یافته تشخیصی (۹ high-review، ۳ review)، صفر خطای Trace ساختاری و یک چرخهٔ Skill Graph نشان می‌دهد. Candidateهای خارج از Pack، هشدارهای Runtime فعال را به‌صورت صوری حذف نمی‌کنند. تأیید منبع و آموزگار نیز هنوز دریافت نشده است.


## اصلاح دسترس‌پذیری کنترل «روش پیشنهادی» — 2026-12-04

**کد مبنا:** `a604470186eb0bdd88894c6a0b0c8c51a23c47b1`  
**Contracts:** [Run #47426542236](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47426542236) — **PASS**  
**Android:** [Run #47426542242](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47426542242) — در زمان ثبت این یادداشت در حال اجرا؛ نتیجهٔ نهایی Emulator هنوز تأیید نشده است.

- کنترل «روش پیشنهادی» در پنل بازخورد به یک هدف قابل لمس با semantics صریح نام و وضعیت باز/بسته تغییر کرد؛ modifier کلیک پیش از semantics قرار گرفت تا stateDescription روی همان گره تعاملی قابل مشاهده باشد.
- قرارداد ایستای مخزن و تست Compose موجود حفظ شدند؛ تست حذف یا تضعیف نشد.
- ممیزی هم‌زمان World 1: ۱۲ یافتهٔ تشخیصی (۹ high-review، ۳ review)، صفر خطای Trace ساختاری و یک چرخهٔ Skill Graph. ممیز Source-section مستقل ۱۶ اختلاف Skill/Section در بخش‌های ۳ و ۵ نشان می‌دهد. این اختلاف‌ها برای تطبیق منبع/نظر متخصص باز می‌مانند.
- Android build در اجرای قبلی موفق شده بود؛ اجرای جدید برای تأیید JUnit و Emulator در انتظار نتیجه است.

## StageMap و مرزبندی شواهد World 1 — 2026-12-05

**HEAD بررسی‌شده:** defd16c68521bbc9933ce6307f97101da7874def  
**Contracts:** [Run #47515352643](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47515352643) — **PASS**  
**Android build:** [Run #47515352634](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47515352634) — job اصلی **PASS**؛ Room/Compose/Accessibility instrumentation جداگانه هنوز در حال اجراست.

- پنج StageMap هفت‌مرحله‌ای در همان Contracts اجرا و PASS شدند: pattern construction (۱ Skill)، compare sets (۲ Skill)، number build (۷ Skill)، shapes/data (۶ Skill) و combine/remove (۸ Skill).
- PA-01 / g1-number-build-001: مسیر اصلی به NUM-003، NUM-007 و TOOL-001 محدود شده؛ GEO/DAT در سه کارت مرور مستقل و اختیاری تعریف شده‌اند.
- PA-03 / g1-compare-sets-001: مسیر اصلی فقط CNT-005 را می‌سنجد؛ DataGrid/DAT-002 به مرور اختیاری جدا منتقل شده و پاسخ آن شاهد مقایسه نیست.
- PA-02 / g1-combine-remove-001: Candidateهای تفریق عینی/هدایت‌شده/انتقال در StageMap با Activityهای فعلی پیوند داده شده‌اند؛ PRO/ADD/SUB/TOOL مسیر اصلی و PAT/GEO/DAT مرور مستقل‌اند.
- PA-07 / g1-shapes-data-001: دو Activity دادهٔ DAT-001 در تمرین هدایت‌شده به ترتیب صریح و Attempt/Feedback مستقل ثبت شده‌اند؛ DAT-002 انتقال دادهٔ جداست.
- Validator از این پس Pilot Pack و دو نوع Candidate را در یک کاتالوگ شناسهٔ یکتا می‌خواند و یکتایی Activity، Stage واقعی، تطبیق Skill نقش با دادهٔ Activity، جدایی Evidence اصلی از Review و عدم‌هم‌پوشانی کارت‌ها را کنترل می‌کند.
- Android job اصلی روی همین SHA شامل Gradle JUnit، Lint، compile tests، Debug/Release APK، SHA-256، upload و Room KSP schema registration را با موفقیت گذرانده است. آزمون Emulator روی همین SHA در job جدا در حال اجراست.
- تست دسترس‌پذیری کنترل «روش پیشنهادی» در commit 65895591 با performScrollTo() پیش از کلیک اصلاح شد؛ Emulator run #47514032923 با 97/97 تست PASS شد و هر دو regression پنل بازخورد در لاگ نهایی دیده می‌شوند.

**قید انتشار:** تمام StageMapها design_draft_not_for_production هستند. هیچ Activity به Pack فعال اضافه، حذف یا جابه‌جا نشده؛ ۷ درس/۴۱ Activity/۴۹ Stage، Content Release v0.37، Session/Progress و Room v5 حفظ شده‌اند. PDF رسمی چاپ شانزدهم و راهنمای معلم در این ممیزی مستقلاً صفحه‌به‌صفحه بررسی نشده‌اند؛ تأیید آموزگار و QA دستگاهی هنوز باز است.

## تکمیل نتایج Emulator و گیت ترتیب فعالیت — 2026-12-05

- اجرای [Android Emulator #47514032923](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47514032923) روی commit `65895591c30409e419a53d2bba4ccb563d6ee663` با **PASS — 97 tests** تمام شد. لاگ صریحاً هر دو تست `pilotBottomFeedbackPanelStaysReadableAt360RtlFontScaleWithReduceMotion` و `expandedFeedbackStrategyCollapsesWhenNewActivityFeedbackArrives` را دارد.
- [Contracts #47515962497](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47515962497) روی `e275d9b96e466e7554a5e972cf4e75e03ba5526b` **PASS** شد؛ قاعدهٔ sequence فقط به تعامل `sequential_independent_data_tasks` محدود شده تا توالی تکراری Patternها را نشکند. ترتیب Stage، تطبیق با Activity IDs و الزام Attempt مستقل در Schema، Validator و Unit Test کنترل می‌شوند.
- تست Compose ساخت الگو که پیش‌تر در فایل بود اما `@Test` نداشت، در commit `8e02db49c429f4bb27e3ff1fb7ea54963dd81e1e` فعال شد. این تست ساخت ۴ جایگاه، Undo، semantics جایگاه‌ها و ارسال توالی صحیح را اجرا می‌کند؛ Restore Draft نیز تست مستقل دارد.
- Contracts روی `8e02db49` [Run #47516218940](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47516218940) **PASS** است. Android run #47516218885 job اصلی **PASS** شده و instrumentation job #145662729677 در حال راه‌اندازی Emulator است؛ نتیجه تست تازه هنوز نهایی نیست.
- Android job اصلی روی `e275d9b` PASS شده است؛ Emulator suite همان SHA در job جداگانه هنوز in progress است. 97/97 روی commit 658 فقط برای پوشش همان commit گزارش می‌شود و به runهای بعدی تعمیم داده نمی‌شود.

**وضعیت انتشار:** همهٔ StageMapها Draft-only هستند. ۷ درس/۴۱ Activity/۴۹ Stage، Content Release v0.37، Session/Progress و Room v5 تغییر نکرده‌اند. PA-04 تا زمان اجرای تست تازهٔ ساخت الگو و بررسی RTL/TalkBack روی دستگاه بسته نمی‌شود.
## آخرین گیت StageMap الگو و اجرای Emulator — 2026-12-05

- StageMap `g1-pattern-001` با schemaVersion 1.1، skillGrouping و activityRoles برای تمام Activityهای مسیر به‌روز شد؛ هر Activity به Skill و Runtime Stage منبع خود وصل است.
- Contracts [Run #47516606304](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47516606304) روی `826cfdd5dc4191fe0f943f48d047fd7392cccb4a` **PASS**؛ StageMap pattern نیز با کاتالوگ Candidate/Pack اعتبارسنجی شده است.
- Android main job در [Run #47516606308](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47516606308) **PASS** شده و job Emulator با شناسهٔ `145663869873` تازه شروع شده است. تست `PatternConstructionBoard` که در `8e02db49` با `@Test` فعال شد هنوز منتظر نتیجهٔ instrumentation است.
- نتیجهٔ 97/97 تست روی commit 65895591 فقط برای همان SHA معتبر است؛ اجرای جدید با تست اضافهٔ PatternConstructionBoard باید جداگانه PASS شود.

**قید انتشار:** StageMap الگو و سایر StageMapها Draft-only هستند. ۷ درس/۴۱ Activity/۴۹ Stage، Content Release v0.37 و Room v5 بدون تغییرند.

## گزارش QA — 2026-12-08 (World 3 entry)

- Contracts run `47931651076` برای HEAD `92e9051318fcc5cd1976ad05e47a1712e811bc74`: **PASS**؛ validator اختصاصی World3، audit عمومی StageMap و سایر قراردادهای موجود عبور کردند.
- Android JUnit run `47931351705` روی کد UI برابری: **PASS**؛ Lint در آخرین poll در حال اجرا بود. APKهای Debug/Release و Emulator instrumentation هنوز نباید PASS فرض شوند تا مرحله‌های آن‌ها صریحاً سبز شوند.
- تست‌های Compose Board برای RTL، انتخاب = با TalkBack label و گزینهٔ کلامی نابرابر ثبت شده‌اند؛ اجرا روی Emulator pending است.
- World2 و World3 Candidateها Draft-only هستند؛ Pilot Pack و Room schema v5 تغییر نکرده‌اند.

## افزوده‌شدن برش چوب‌خط — 2026-12-08

- World 3 Section11: ۳ Draft lesson / ۱۳ Candidate Activities / ۲۱ Stages.
- سومین درس `g1-world3-data-tally-001` از `DataGridBoard` موجود بهره می‌برد؛ ۴ Activity با صفحهٔ چاپی ۷۶ و مهارت‌های DAT-001/DAT-002.
- مهارت‌های پشتیبان: NUM-007 برای ساخت عدد ۸ با ۵+۳؛ GEO-003 در نقشهٔ Section11 برای تمرین صفحهٔ ۷۷ که فعلاً فیزیکی است.
- Contracts برای HEAD قبل از به‌روزرسانی مهارت‌های پشتیبان PASS بود؛ اجرای جدید پس از این commit باید نتیجهٔ نهایی را تأیید کند. Android: JUnit و Build/Room Snapshot موفق در اجرای کد قبلی؛ Emulator instrumentation هنوز آخرین مرحلهٔ مستقل است.


## 2026-12-08 — PAT-001 added to World3 Section11

- Added four page-traced Draft Activities in `g1-world3-stencil-pattern-001`; uses existing `continue_pattern` renderer, no Kotlin/runtime changes.
- Section11 total now 4 Draft lessons, 17 Activities, 28 Stages; Curriculum Map and Crosswalk include PAT-001.
- Contracts and World3 validator must be re-run against this commit; Android UI behavior itself is unchanged.

## تحویل Draft مستقل بخش ۱۵ — ۹ دسامبر ۲۰۲۶

- دو کاربرگ چاپ‌پذیر A4 به‌صورت HTML در مسیر `docs/curriculum/vertical_slices/world-3-section-15/printables/draft-independent/` افزوده شدند: گروه‌بندی با ۱۷ مهره و هدف‌های ۴/۵ در صفحهٔ ۱۰۰؛ قاب ساخت بسته‌های ده‌تایی و ثبت باقی‌مانده در صفحهٔ ۱۰۱.
- این دو فایل مستقل و Draft هستند؛ بازسازی کتاب نیستند و برای استفادهٔ رسمی/کلاسی تأیید نشده‌اند. PDF رسمی چاپ ۱۴۰۵ و بازبینی آموزگار همچنان Gate باز است.
- Manifest، Asset/Component Plan و README بخش ۱۵ به‌روزرسانی شدند. هیچ کد Android، Pilot Pack، Activity، Attempt، Progress، Renderer، Room v5 یا Release تغییر نکرده است.
- این تغییرات مستنداتی پس از اجرای Android #1007 ایجاد شده‌اند؛ بنابراین Run #1007 فقط برای کد اجرایی `957b9ff39e7220f0b46dae9c220e9ee1636c0f0a` شاهد است و این مستندات جدید هنوز CI مستقل ندارند.
- در آخرین بررسی مجدد، job `room-instrumentation` شناسهٔ `148561622045` همچنان `in_progress` بود. دانلود لاگ این job از GitHub با پاسخ 404 مواجه شد؛ هیچ PASS/FAIL یا تعداد تستی برای Emulator ادعا نمی‌شود.

### اصلاح وضعیت CI پس از Push مستندات — ۹ دسامبر ۲۰۲۶

پس از آخرین commit مستندات (`525dad432cc7ca96358e59c8cedea8c2ce535f65`)، اجرای جدید Contracts با شناسهٔ `48380928979` آغاز شده و در آخرین بررسی `in_progress` است. اجرای Android جدیدی برای این HEAD در فهرست Push مشاهده نشد؛ بنابراین Android Run #1007 همچنان صرفاً شاهد کد اجرایی `957b9ff39e7220f0b46dae9c220e9ee1636c0f0a` است و job Emulator آن نیز هنوز `in_progress` گزارش می‌شود. هیچ‌یک از این دو اجرای باز، PASS فرض نمی‌شود.

## تحویل Draft مستقل صفحهٔ ۱۰۲ و وضعیت CI — ۹ دسامبر ۲۰۲۶

- کاربرگ مستقل A4 صفحهٔ ۱۰۲ در `printables/draft-independent/p102-tens-ones-neutral-mat.html` اضافه شد: دو جایگاه خنثی A/B، برچسب‌های جداشدنی «ده‌تایی» و «یکی»، مدل دقیق ده واحد و کارت‌های ۱۰ و صفر. جهت چپ/راست به‌صورت عمدی حدس زده نشده و باید آموزگار پس از مشاهدهٔ PDF رسمی برچسب‌ها را در محل صحیح قرار دهد.
- این فایل فقط مثال روشن ۱۰ = یک ده‌تایی + صفر یکی را پوشش می‌دهد؛ مستقل، Draft و غیرمرتبط با بازسازی صفحهٔ کتاب است. Source Trace تصویری و بازبینی آموزگار همچنان Gate باز هستند.
- سه کاربرگ مستقل p100/p101/p102 اکنون در Manifest، Asset/Component Plan و README بخش ۱۵ ثبت شده‌اند. هیچ کد Android، Pilot Pack، Activity، Attempt، Progress، Renderer، Room v5 یا Release تغییر نکرده است.
- CI روی HEAD قبلی مستندات `dd4e1291ae1dc1c24651777f54955612bf7490fa`: Contracts Run `48381525972` و Android Run `48381526012` در لحظهٔ ثبت این گزارش `in_progress` بودند. وضعیت نهایی آن‌ها باید با HEAD آخرین commit دوباره بررسی شود.
- در اجرای قبلی Android Run `48381013847`، job اصلی Android **success** بود اما `room-instrumentation` شناسهٔ `148579653977` همچنان `in_progress` بود. Run #1007 نیز از قبل با instrumentation باز مانده است؛ هیچ Emulator PASS ادعا نمی‌شود.

## تکمیل بخش ۱۵ — صفحات ۱۰۲ و ۱۰۳ و اصلاح تست Emulator — ۹ دسامبر ۲۰۲۶

### محتوای مستقل Draft
- صفحهٔ ۱۰۲: کاربرگ خنثی ده‌تایی/یکی با جایگاه‌های A/B و برچسب جداشدنی؛ جهت ستون‌ها حدس زده نمی‌شود.
- صفحهٔ ۱۰۳، Slice اول: ۹ مدل تألیفی یک ده‌تایی + ۱ تا ۹ یکی برای Candidate مهارت NUM-008، با پاسخ عددی و نوشتاری.
- صفحهٔ ۱۰۳، Slice دوم: دو جدول منطقی ۶×۶ مستقل (A هدایت‌شده و B چالشی) با قانون تعریف‌شده برای خود کاربرگ؛ پاسخ‌نامهٔ جداگانهٔ آموزگار. هر دو جدول با پاسخ یکتا کنترل شده‌اند.
- سه فایل p103 در Asset Manifest، Asset/Component Plan، README و مشخصات دو Lesson مستقل ثبت شده‌اند. هیچ‌یک بازسازی کتاب نیستند.

### Source Trace صفحهٔ ۱۰۳
- راهنمای ثانویهٔ چاپ ۱۴۰۵ (`https://moallemekelas.ir/tamrin-safhe-103-riazi-avval/`) وجود تمرین ده‌تایی/یکی و دو جدول ۶×۶ و راهبرد حدس/بررسی را گزارش می‌کند؛ منبع رسمی نیست.
- PDF ثانویه‌ای که قابل بازشدن بود، در شناسنامه نام کتاب ریاضی اول سال ۱۳۹۵ و چاپ شانزدهم ۱۳۹۵ را اعلام می‌کرد؛ برای تطبیق چاپ ۱۴۰۵ رد شد. PDF رسمی چاپ شانزدهم ۱۴۰۵ و راهنمای معلم هنوز تصویری تطبیق نشده‌اند.

### نتیجهٔ شکست Emulator قدیمی و اصلاح تست
- Run #1007، job `148561622045`، در نهایت **failure** شد. لاگ چندین خطای راه‌اندازی ADB روی port 5037 داشت. همچنین تست `incompletePairingCannotBeSubmittedAndAnUndonePairCanBeRebuilt` در خط ۱۱۷، پس از حذف اولین جفت با دکمهٔ نخست «اصلاح»، اشتباهاً برای ساخت مجدد جفت سوم (که هنوز متصل بود) تلاش می‌کرد؛ بنابراین دکمهٔ «ثبت مقایسه» به‌درستی Disabled ماند. اجرای اسکریپت instrumentation با exit code 124 متوقف شد.
- تست اصلاح شد تا پس از حذف اولین جفت، همان جفت اول را دوباره بسازد. commit اصلاح تست: `207212cc4af79c45bb4313f05fa9224cc5642089`.
- اجرای CI روی آن commit: Contracts Run `48385611394` PASS؛ Android main job در Run `48385611504` PASS؛ Emulator job `148597189604` در آخرین بررسی هنوز در حال اجرا بود. این نتیجهٔ Android به اجرای بعدی/HEAD جدید تعمیم داده نمی‌شود.
- آخرین HEAD مستندات/کاربرگ‌ها در زمان این ثبت: `ba72ecc2297dd224ee07ef4653e1f253f885dd67`. برای آن HEAD، Contracts Run `48386569808` و Android Run `48386569707` شروع شده‌اند و در آخرین بررسی هنوز در حال اجرا هستند.

### حفاظت Runtime
Pilot Pack، Activityهای فعال، Room v5، Progress، Resume و Release هیچ تغییری نکرده‌اند. تعداد محتوای آموزشی Approved همچنان صفر است. همهٔ p100–p103 printables مستقل و Draft باقی می‌مانند.

## تکمیل مستقل صفحهٔ ۱۰۴ — ۹ دسامبر ۲۰۲۶

- سه کاربرگ چاپ‌پذیر مستقل ساخته و در Manifest/README/Asset Plan/سه مشخصات درس ثبت شدند: الگوی تکراری حاشیه با سه نوار تازه؛ نیمهٔ قرینه در شبکهٔ ۸×۸ با محور میانی؛ برآورد بلندی درخت با شش کارت آدمک هم‌اندازه.
- این سه هدف مستقل باقی می‌مانند و با هم ادغام نشده‌اند. همهٔ نمونه‌ها مستقل و Draft هستند، نه بازسازی صفحهٔ کتاب. نتیجهٔ ارتفاع تقریبی است و هیچ اندازهٔ استاندارد یا مقدار عددی به کتاب نسبت داده نشده است.
- راهنمای ثانویهٔ صفحه ۱۰۴ (https://moallemekelas.ir/tamrin-safhe-104-riazi-avval/) فقط برای شناخت کلی سه هدف استفاده شد؛ نقوش و شکل‌های مثال آن کپی نشده‌اند. PDF رسمی چاپ ۱۴۰۵/راهنمای معلم و تطبیق دقیق تصاویر هنوز گیت باز است.
- اصلاح ریز کیفیت: نوار C کاربرگ الگو با ۱۲ خانه تنظیم شد تا پس از هشت شکل داده‌شده واقعاً چهار جای خالی برای ادامه داشته باشد.
- آخرین HEAD بررسی‌شده پیش از ثبت این گزارش: a4099c9ee92c43ad3e8321c6606184409173f628. Android Run 48388168074 (job 148604259527) برای این HEAD هنوز Queued بود. اجرای قبلی Run 48386569808 Contracts PASS و 48386569707 Android main PASS داشت، اما Emulator 148600016875 هنوز In progress بود. روی commit اصلاح تست pairing (207212cc4af79c45bb4313f05fa9224cc5642089) نیز Contracts 48385611394 PASS و Android main 48385611504 PASS بود، ولی Emulator 148597189604 هنوز در حال اجرا بود.
- Run #1007 Emulator 148561622045 نهایتاً Failure شد: خطاهای اتصال ADB روی port 5037 و یک assertion نامعتبر در تست pairing داشت. تست در commit 207212cc4af79c45bb4313f05fa9224cc5642089 اصلاح شده است؛ هنوز نتیجهٔ قطعی instrumentation بعد از اصلاح دریافت نشده است.
- هیچ کد Android، Pilot Pack، Activity، Attempt، Progress، Renderer، Room v5 یا Release تغییر نکرده است. تأیید آموزشی همچنان صفر است.

## تحویل‌های مستقل بخش ۱۵ — صفحات ۱۰۴ و ۱۰۵ — ۹ دسامبر ۲۰۲۶

### صفحهٔ ۱۰۴
- سه کاربرگ مستقل چاپ‌پذیر اضافه شد: نوارهای الگوی تکراری تک‌رنگ؛ شبکهٔ ۸×۸ برای کامل‌کردن نیمهٔ قرینه؛ برآورد بلندی درخت با شش واحد آدمکی هم‌اندازه.
- این سه هدف جدا هستند. نمونه‌ها تألیفی‌اند، از کتاب کپی نشده‌اند و Draft باقی می‌مانند. ارتفاع با واحد غیرمعیار به‌صورت تقریبی بیان می‌شود.
- راهنمای ثانویهٔ صفحه ۱۰۴ (https://moallemekelas.ir/tamrin-safhe-104-riazi-avval/) اهداف عمومی را توضیح می‌دهد؛ منبع رسمی نیست و مثال‌های خودش در کاربرگ‌ها بازسازی نشده‌اند.

### صفحهٔ ۱۰۵
- کاربرگ مستقل با ۳ گروه نقطهٔ هم‌شماره برای ساخت مثلث، مربع و مستطیل اضافه شد. کودک با خط‌کش واقعی وصل می‌کند و سپس نام شکل و شمارش ضلع/گوشه را جدا ثبت می‌کند.
- نقطه‌ها/شماره‌ها/چیدمان این کاربرگ تألیفی است، نه بازسازی صفحهٔ چاپی. راهنمای ثانویه (https://moallemekelas.ir/tamrin-safhe-105-riazi-avval/) فقط برای شناسایی هدف کلی استفاده شده است.
- خط‌کش فیزیکی ضروری است و شبیه‌سازی دیجیتال جای آن نیست.

### حفاظت و QA
- همهٔ کاربرگ‌های p100–p105 مستقل و Draft هستند؛ PDF رسمی چاپ ۱۴۰۵/راهنمای معلم و بازبینی آموزگار هنوز Gate باز است. صفحهٔ ۹۹ همچنان تصویر زمینه‌ساز است و برش سنجشی مستقل ندارد.
- آخرین HEAD ثبت‌شده: `c5f6f2c3809ba7d86ef022306b72e89cc0ca9d94`. اجرای Contracts Run `48388830252` برای آن در زمان بررسی Queued بود. Android Run `48388168074` برای HEAD پیشین `a4099c9ee92c43ad3e8321c6606184409173f628` نیز Queued باقی مانده بود.
- آخرین Android main job موفق ثبت‌شده Run `48386569707` بود و Contracts `48386569808` PASS بودند؛ اما job Emulator `148600016875` هنوز In progress بود. روی commit اصلاح تست pairing `207212cc4af79c45bb4313f05fa9224cc5642089` نیز Contracts `48385611394` PASS و Android main `48385611504` PASS بود، ولی Emulator `148597189604` نتیجهٔ نهایی نداشت.
- Run #1007 Emulator `148561622045` نهایتاً Failure شد: خطای اتصال ADB روی port 5037 و خطای ترتیب در سناریوی Compose pairing. تست pairing اصلاح شده تا همان جفت حذف‌شده را بازسازی کند؛ هنوز PASS قطعی instrumentation بعد از اصلاح دریافت نشده است.
- هیچ کد Android، Pilot Pack، Activity، Attempt، Progress، Renderer، Room v5 یا Release تغییر نکرده است. محتوای Approved همچنان صفر است.

## تکمیل بخش ۱۵ تا صفحهٔ ۱۰۵ — وضعیت نهایی این دور — ۹ دسامبر ۲۰۲۶

### تحویل‌های مستقل
- p104: سه کاربرگ مستقل برای الگوی تکراری حاشیه، نیمهٔ قرینه و برآورد بلندی درخت با شش واحد آدمکی هم‌اندازه. نوار C چهار جای ادامه دارد؛ الگوها تک‌رنگ و مستقل‌اند. برآورد ارتفاع تقریبی است.
- p105: کاربرگ مستقل با ۳ نقطهٔ شمارهٔ ۱، ۴ نقطهٔ شمارهٔ ۲ و ۴ نقطهٔ شمارهٔ ۳. اتصال با خط‌کش واقعی انجام می‌شود؛ سپس نام مثلث/مربع/مستطیل و تعداد ضلع و گوشه جدا ثبت می‌شود. در گروه‌های چهار نقطه‌ای دستور اتصال دور شکل و اجتناب از قطر وسط روشن شده است.
- p100–p105 کاربرگ‌ها مستقل و Draft هستند؛ صفحهٔ ۹۹ تصویر زمینه‌ساز است و Slice سنجشی مستقل ندارد. همهٔ فایل‌های جدید در Manifest و اسناد مرتبط ثبت شده‌اند.

### Source trace
- راهنماهای ثانویهٔ چاپ ۱۴۰۵ برای p104 و p105 فقط برای شناسایی هدف‌های کلی استفاده شدند: https://moallemekelas.ir/tamrin-safhe-104-riazi-avval/ و https://moallemekelas.ir/tamrin-safhe-105-riazi-avval/. هیچ نقوش، نقطه، عدد یا چیدمان دقیق کتاب از آن‌ها کپی نشده است.
- PDF رسمی چاپ شانزدهم ۱۴۰۵ و راهنمای معلم هنوز تصویری تطبیق نشده‌اند؛ گیت Source Trace و بازبینی آموزگار باز می‌ماند.

### CI checkpoint
- آخرین HEAD بررسی‌شده پیش از این گزارش: `0807039d19670942ce14f0f9394d7b971c973a26`. روی آن Contracts Run `48389300648` و Android Run `48389300521` هر دو `queued` بودند.
- آخرین Contracts PASS ثبت‌شده Run `48386569808` بود. Android main job در Run `48386569707` success شد؛ job مستقل Emulator `148600016875` در آخرین وضعیت باقی‌مانده `in_progress` بود. روی commit اصلاح Pairing test `207212cc4af79c45bb4313f05fa9224cc5642089` Contracts `48385611394` PASS و Android main `48385611504` PASS شدند، اما Emulator `148597189604` نتیجهٔ نهایی قابل‌دسترسی ندارد.
- Emulator Run #1007، job `148561622045` نهایتاً Failure شد: خطای اتصال ADB به port 5037 و assertion ناشی از خطای ترتیب خود تست Pairing. تست در commit `207212cc4af79c45bb4313f05fa9224cc5642089` اصلاح شد؛ هنوز PASS صریح instrumentation پس از اصلاح ثبت نشده است. دانلود لاگ برخی jobهای در حال اجرا با 404 مواجه می‌شود.

### Runtime protection
هیچ کد Android، Renderer، Pilot Pack، Activity فعال، Attempt، Progress، Room v5 یا Release در این دور تغییر نکرده است. محتوای Approved همچنان صفر است.

## آغاز Section 16 و کاربرگ مستقل p107 — ۹ دسامبر ۲۰۲۶

- ممیزی صفحه‌به‌صفحهٔ Section16 برای چاپی ۱۰۶ تا ۱۱۲ در docs/curriculum/vertical_slices/world-4-section-16/ ثبت شد. هشت Slice نامزد در صفحات ۱۰۷ تا ۱۱۲ شناسایی شدند؛ صفحهٔ ۱۰۶ تا مشاهدهٔ مستقیم PDF بدون نسبت‌دادن محتوا نامعلوم باقی ماند.
- اختلاف‌های Curriculum Map/Skill Graph برای ADD-002، MEA-001، MEA-004، PAT-002 و PRO-002 مستند شدند. چرخهٔ CNT-006 و NUM-008 همچنان نیازمند تصمیم متخصص است؛ هیچ Skill یا edge خودکار اضافه یا حذف نشد.
- یک کاربرگ مستقل Draft برای مفهوم چوب‌خط/گروه‌های پنج‌تایی/یک ده‌تایی در p107 افزوده شد. دو قاب پنج‌تایی، محل یکی‌های باقی‌مانده و جدول خنثی A/B دارد؛ آموزگار مجموعهٔ واقعی را انتخاب می‌کند و کاربرگ هیچ عدد/چیدمان مشخصی از صفحهٔ کتاب را بازسازی نمی‌کند.
- در راهنمای ثانویهٔ p107 بین مثال ۱۵ و گزارش FAQ برای تمرین‌های ۱۱ تا ۱۴ اختلاف وجود دارد؛ این اختلاف در سند ممیزی ثبت شده و مقدار ثابت کتاب در کاربرگ تثبیت نشده است.
- PDF رسمی چاپ ۱۴۰۵ و راهنمای معلم هنوز برای صفحات ۱۰۶ تا ۱۱۲ تصویری تطبیق نشده‌اند. همهٔ محتوای تازه Draft و خارج از Pilot/Runtime/Release است.
- هیچ Android code، Activity، StageMap، Renderer، Attempt، Progress، Room v5 یا Release در این مرحله تغییر نکرده است.

## تکمیل کاربرگ مستقل صفحهٔ ۱۰۸ — ۹ دسامبر ۲۰۲۶

- کاربرگ چاپ‌پذیر مستقل `docs/curriculum/vertical_slices/world-4-section-16/printables/draft-independent/p108-number-line-0-19-independent.html` اضافه شد. محور تألیفی ۰ تا ۱۹ با گام‌های یکی‌یکی دارد؛ آموزگار عدد هدف را شفاهی انتخاب می‌کند تا نمونهٔ خاص صفحهٔ کتاب بازسازی نشود.
- این Slice از کاربرگ p107 (چوب‌خط/گروه‌های پنج‌تایی/ده‌تایی) جداست. هر دو در Manifest و اسناد Section16 ثبت شده‌اند و Draft-only هستند.
- محتوای p108 به راهنمای ثانویه به‌عنوان سرنخ سطح هدف متکی است؛ شکل و تمرین دقیق صفحهٔ رسمی هنوز تصویری تطبیق نشده است.
- هیچ Activity، StageMap، Android Runtime، Renderer، Pilot Pack، Attempt، Progress، Room v5 یا Release در این مرحله ساخته/تغییر داده نشده است.

## تکمیل مستقل p109-A — تقارن — ۹ دسامبر ۲۰۲۶

- کاربرگ چاپ‌پذیر مستقل `p109-mirror-symmetry-independent.html` در بستهٔ Section16 اضافه شد: شبکهٔ ۱۰×۱۰ تألیفی با نیمهٔ مرجع و محور میانی؛ کودک نیمهٔ دیگر را با حفظ فاصلهٔ مساوی از محور کامل می‌کند.
- این برگه به Manifest، Asset/Component Plan، README بخش ۱۶ و نمایهٔ Curriculum افزوده شد. مستقل و Draft است و شکل صفحهٔ کتاب را بازسازی نمی‌کند.
- Slice مستقل p109-B (جدول شگفت‌انگیز ۹×۹) هنوز بدون قانون/پاسخ‌نامه باقی است؛ قانون و ناحیه‌بندی باید از PDF رسمی و راهنمای معلم استخراج شود و Sudoku متعارف فرض نمی‌شود.
- هیچ Activity، StageMap، Android Runtime، Renderer، Attempt، Progress، Room v5، Pilot Pack یا Release در این مرحله تغییر نکرده است.

## Snapshot مرحله‌های چندفعالیتی — ۱۲ دسامبر ۲۰۲۶

**HEAD کد در این Snapshot:** `a044a70e39da0fd03cd3645ca40dd4085ecc1d08`.
- نوار پیشرفت فقط در Stageهای دارای بیش از یک Activity، جایگاه جاری «بازی x از y در این گام» را نمایش می‌دهد؛ مرحله‌های تک‌فعالیتی بدون تغییرند.
- تست موجود در ۳۲۰dp، RTL، Font Scale ۱٫۵ و Reduce Motion دو فعالیت هم‌مرحله و موقعیت دوم را بررسی می‌کند.
- تست این تغییر روی HEAD فعلی در صف اجراست: [Android 48983804873](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48983804873)، [Contracts 48983804919](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48983804919).
- Build قبلی روی Commit `4418d39...`، Domain JUnit، Lint، کامپایل تست‌های Android و ساخت APKهای Debug/Release را PASS کرد؛ این نتیجه برای تغییر جدید تضمین نیست.
- اجرای اعتبارسنجی روی HEAD نهایی PR یعنی `296a66b...` نیز در صف است: [Android 48983943645](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48983943645)، [Contracts 48983943652](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48983943652).
- Emulator روی HEAD فعلی هنوز PASS نشده است؛ PR #3 همچنان Draft و بدون Merge به main است.

---
