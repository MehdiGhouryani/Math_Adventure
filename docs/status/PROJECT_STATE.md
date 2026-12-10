# وضعیت جاری پروژه — ۱۰ دسامبر ۲۰۲۶

**مرجع اجرایی:** [IMPLEMENTATION.md](../../IMPLEMENTATION.md)
**آخرین SHA UX/guard:** `de179966c32cac9af391a140a56eb4e179fe35fd`
**آخرین مستندات اجرایی:** به‌روزرسانی UX/QA در همین زنجیرهٔ commit روی `main`
**اصلاح UX:** `e77a0e9e26cdef3d6c29eb3aab4e2271fd5c21e8`
**Runtime فعال:** World 1، هفت درس، ۴۱ Activity، ۴۹ Stage، ۱۸ Skill دارای Activity Trace.
**Content Release:** `world-1-0.37.0-draft-001` · **Room:** v5
**دامنهٔ هدف:** پنج جهان، ۲۵ بخش و ۵۲ مهارت.

## آخرین وضعیت CI

- Contracts برای SHA `5417acc...`: **PASS**؛ [Run 48617799660](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617799660).
- Android Run [48617799427](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617799427) روی SHA `5417acc...`: job اصلی PASS؛ job Emulator هنوز In progress است.
- Android روی کد/تست UX `4dc5009...`: [Run 48627525020](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48627525020)؛ job اصلی PASS شامل JUnit، Lint، Compose test compile، ساخت/آپلود Debug و unsigned Release APK و SHA-256؛ Emulator job هنوز در مرحلهٔ نصب پکیج‌هاست.
- Android روی guard نهایی `de17996...`: [Run 48628457059](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48628457059)؛ JUnit دامنه PASS و Android Lint در حال اجراست.
- Contracts روی guard `e183a74...`: [Run 48627524951](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48627524951) **PASS** شد.
- دو اجرای قدیمی Contracts به‌علت literalهای نادرست static guard شکست خورده بودند؛ هر دو در `e5338e9...` و `de17996...` اصلاح شدند و Contracts نهایی روی `de17996...` PASS است.
- Contracts روی guard نهایی `de17996...`: [Run 48628456792](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48628456792) **PASS** شد.
- Contracts روی SHA تست `3c78aeb...`: [Run 48626515984](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626515984) **PASS** شد.
- Contracts روی guard UX `c85e06a...`: [Run 48626555875](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626555875) **PASS** شد.
- Contracts روی docs HEAD `0b75bd2...`: [Run 48626764193](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626764193) **PASS** شد.
- کارت پاداش Home فشرده و بازشونده شده؛ test RTL/Font Scale=1.5 باز/بسته‌شدن جزئیات و semantics را بررسی می‌کند.
- مسیر یادگیری تعداد «بازی» را نشان می‌دهد و عبارت خام Skill Evidence را از نمای کودک پنهان می‌کند؛ مدل داخلی حفظ شده است.
- نقشهٔ یادگیری نیز در شمار پیشرفت باغ، جهان، بخش و درس از واژهٔ یکدست «بازی» استفاده می‌کند؛ stateDescription و تست RTL به‌روز شدند.
- صفحهٔ بازی نیز CTA بعدی، حالت مکث/ادامه، عنوان مرور و توضیحات ماسکات را با واژهٔ «بازی» یکدست می‌کند؛ static guard از callback مکث نیز محافظت می‌کند.
- کتابخانه مرور در empty state، توضیح، شمار درس و عنوان ردیف با «بازی» یکدست است؛ تست RTL عرض ۳۲۰dp/فونت ۱٫۵ و لمس ۴۸dp را هم کنترل می‌کند.
- Home، مأموریت/نشان‌ها و CompletionScreen نیز برای «انتخاب بازی»، «بازی دوباره»، شمار بازی و متن کوتاه‌تر پایان مسیر اصلاح شدند.
- suite مورد انتظار Emulator دقیقاً ۲۰۴ تست است؛ Runner=۳۰۰۰ ثانیه و job=۱۱۰ دقیقه.
- خروجی قبلی روی SHA `493d297...`، تست ۲۰۲ از ۲۰۴ را تا سقف ۲۴۰۰ ثانیه اجرا کرد و با exit 124 متوقف شد؛ assertion failure مشخصی در آن اجرا گزارش نشد. CI تازه باید مستقل ارزیابی شود.

## آخرین تغییر UX

- صفحهٔ پایان درس خلوت و کودک‌فهم شد؛ شمار بازی‌ها، روایت/پرسش تأمل و نوار ثابت با CTA بعدی و بازگشت به خانه دارد.
- شمارش مسیر یادگیری با واژهٔ «بازی» یکدست شد و شمار خام شواهد مهارت از ردیف‌های کودک حذف شد.
- کارت پاداش Home اکنون در حالت خلاصه نمایش داده می‌شود؛ جزئیات مأموریت و نشان‌ها به‌درخواست باز می‌شوند.
- تست پایان درس در ۳۲۰dp، RTL و فونت ۲ برابر بازنویسی شد.
- یادداشت فنی دربارهٔ ذخیره‌شدن تلاش‌ها حذف شد؛ callback ثبت milestone حفظ است.
- هیچ Pilot Pack، Activity ID، پاسخ، Progress، Resume، Room v5 یا محتوای Released تغییر نکرد.

## گیت‌های باز

- موفقیت نهایی Emulator و `OK (204 tests)`.
- TalkBack/Switch Access واقعی، کنتراست و آزمون دستگاه کوچک/فونت بزرگ.
- آزمون کاربردپذیری با کودک و والد.
- Source Trace تصویری و تأیید آموزگار برای محتواهای Draft؛ هیچ Candidate جدیدی وارد Runtime نشده است.

---
## سوابق تاریخی

---

### برش QA فیزیکی صفحهٔ چاپی ۹۱ — World 3 / Section 13

- پیش‌نمایش بومی هفت‌مرحله‌ای برای درس کار با خط‌کش واقعی اضافه شد؛ از StageMap موجود تبعیت می‌کند و هیچ Activity Candidate یا Runtime mapping ندارد.
- مسیر یادگیری: مشاهدهٔ نمونه، پیدا کردن نقطه‌های هم‌عدد، ثابت نگه‌داشتن خط‌کش، اتصال دورانی بدون خط ضربدری، تمرین هدایت‌شده و مقایسهٔ جداگانهٔ دو نیمه از نظر تقارن.
- مرحلهٔ Evidence فقط چک‌لیست کیفی آموزگار است؛ هیچ Attempt، نمره، Mastery یا ذخیرهٔ Room/Progress ایجاد نمی‌شود.
- Route فقط QA داخلی است؛ Candidate یا صفحهٔ ابزار فیزیکی وارد Pilot Pack نشده است.
- بازبینی PDF رسمی چاپ ۱۴۰۵ و تأیید آموزگار همچنان باز است.


### برش QA صفحهٔ چاپی ۸۷ — World 3 / Section 13

- پیش‌نمایش بومی هفت‌مرحله‌ای برای جمع با چوب‌خط ساخته شد؛ چهار Candidate صفحهٔ ۸۷ به مسیر دیداری، معرفی نماد، تمرین هدایت‌شده و انتقال متصل‌اند.
- هر تمرین دو گروه را نشان می‌دهد اما فقط یک چوب‌خط مشترک برای مجموع دارد. Stage اول مدل بدون نماد است؛ + و = از Activity بعدی وارد می‌شوند.
- برد موجود `DataGridBoard` در حالت‌های `combined_tally_model` و `combined_tally_equation` بازاستفاده شده؛ برد/Renderer موازی ساخته نشده است.
- دست‌ورزی چوب‌خط و تجزیهٔ عدد با مهره‌های دو رنگ در Hands-on و Transfer فیزیکی باقی می‌ماند. مشاهدهٔ NUM-007 از پاسخ دیجیتال ADD-002/EQ-001 جداست و Attempt/Progress دیجیتال جدا تولید نمی‌کند.
- صفحهٔ QA در Navigation داخلی است و از Home/Pilot Pack قابل شروع نیست. هیچ داده‌ای در Room، Progress، Resume یا Skill Mastery نوشته نمی‌شود.
- تست‌های Compose برای چهار مجموع، چوب‌خط مشترک، ورود مرحله‌ای نمادها، دو سطح Hint و الزام تأیید دست‌ورزی حضوری اضافه شده‌اند.
- Validator اختصاصی Candidate، StageMap، دادهٔ Compose، پاسخ، Source Trace، Navigation، تست‌ها و عدم نشت به Pack فعال را کنترل می‌کند.

### برش QA صفحهٔ چاپی ۸۶ — World 3 / Section 13

- پیش‌نمایش بومی هفت‌مرحله‌ای جمع با دو دست و چهار Activity ساخته شد: ۲+۱، ۲+۳، ۴+۲ و ۵+۳.
- `FingerAdditionBoard` و `FingerAdditionHand` موجود استفاده شده‌اند. ابتدا مدل انگشتی بدون نماد است؛ نمایش + و = از مرحلهٔ بعد آغاز می‌شود.
- دست‌ورزی فیزیکی قبل از ادامه تأیید می‌شود و Attempt دیجیتال ایجاد نمی‌کند. دو سطح Hint، Feedback و مرور شواهد محلی وجود دارند.
- Route فقط QA است؛ Candidateها خارج از Pilot Pack و Runtime باقی مانده‌اند.

### برش QA صفحهٔ چاپی ۸۴ — World 3 / Section 12

- دو مسیر بومی مستقل ساخته شد: مقایسهٔ بلندی ستون‌های عددی (CMP-001) و اندازه‌گیری طول با واحدهای غیرمعیار (MEA-002).
- هر مسیر چهار Activity Candidate، هفت Stage، تمرین دست‌ورزی تأییدشونده، بازنمایی دیداری، توضیح قاعده، Hint تدریجی، Feedback و مرور شواهد محلی دارد.
- بردهای موجود `NumberColumnsBoard` و `MeasureLengthBoard` بازاستفاده شده‌اند؛ Candidate component IDs با UI واقعی تطبیق داده شده‌اند.
- دو Route صرفاً QA هستند و از Home/Pilot Pack قابل شروع نیستند. هیچ Room، Attempt، Skill Mastery یا Progress پایدار نوشته نمی‌شود.

### شواهد CI روی SHA کد فعلی

- [Contracts #957](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48325118394) — **PASS**؛ شامل Validatorهای صفحات ۸۴، ۸۶ و ۸۷ و کنترل عدم نشت Draft به Runtime.
- [Android #957](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48325118401) — در حال اجرا؛ آخرین مرحلهٔ مشاهده‌شده JUnit است. Lint، ساخت APKها، checksumها و instrumentation هنوز روی همین SHA تأیید نشده‌اند.

**محدودیت انتشار:** Candidateهای صفحات ۸۴، ۸۶ و ۸۷ همچنان `design_draft_not_for_production` هستند. Source Traceهای صفحه‌ای این برش‌ها هنوز نیازمند تطبیق تصویری مستقیم PDF رسمی چاپ ۱۴۰۵ و تأیید آموزگارند. PASS فنی، پذیرش آموزشی یا مجوز Release نیست.

**حفظ Runtime:** Pilot Pack فعال v0.37، هفت درس/۴۱ Activity/۴۹ Stage، Progress، Resume و Room v5 بدون تغییر مانده‌اند. همهٔ تغییرات مستقیم روی `main` هستند.

---

# وضعیت رسمی پروژه — Math Adventure v0.37.0

آخرین به‌روزرسانی: 2026-12-09

### Candidateهای صفحهٔ ۳۰: مجموع دو گروه با یک ردیف چوب‌خط — 2026-12-06

- برای صفحهٔ چاپی ۳۰، پنج Candidate مستقل ساخته شد که دو گروه را نمایش می‌دهند و فقط یک چوب‌خط برای مجموع آن‌ها می‌سازند.
- حالت `data_grid / combined_tally` چوب‌خط مشترک را از چوب‌خط‌های ردیف‌به‌ردیف جدا می‌کند؛ مقدار پیش‌فرض حالت‌های `tally` و `grid` حفظ شده است.
- Candidateها به ADD-001 رسمی Section 5 هم‌راستا هستند، اما فقط Draft و خارج از StageMap/Review Deck و Pilot Pack هستند تا آموزگار جایگاه آموزشی را تعیین کند.
- صفحهٔ ۳۳ همچنان شکاف مستقل است: بستن دلخواه انگشتان متناسب با تعداد شکل‌ها و ثبت چوب‌خطِ انگشتان باقی‌مانده؛ Activity فعال a6 فقط نمایش ایستای چهار انگشت است.
- Pack فعال، ۷ درس/۴۱ Activity/۴۹ Stage، Progress و Room v5 بدون تغییرند.

### Candidate ساخت واحد تکرار برای صفحهٔ ۳۴ بخش ۵ — 2026-12-06

- برای فاصلهٔ میان ادامهٔ الگو در Activity قدیمی a4 و تکلیف رسم واحد تکرار در صفحهٔ ۳۴، Candidate مستقل PAT-001 با چیدن سه قطعه در جایگاه‌ها ساخته شد.
- فیلد `revealRepeatingUnit:false` باعث می‌شود راهنمای تصویری خودکار واحد پاسخ را نشان ندهد؛ مقدار پیش‌فرض `true` برای حفظ رفتار Activityهای قدیمی است.
- Candidate در Draft Catalog ثبت شده اما به StageMap/Review Deck یا Pilot Pack وصل نشده است؛ جایگاهش به‌عنوان مرور مستقل یا هدف اصلی PAT-001 به تصمیم آموزگار وابسته است.
- پاسخ ساخت، پنهان‌بودن راهنمای واحد، Source Trace صفحهٔ ۳۴ و جدابودن Candidate از Pack با تست‌ها و validatorها کنترل می‌شود.

### Candidateهای شمارش لبه و گوشه برای صفحهٔ ۳۵ بخش ۵ — 2026-12-06

- PDF مستقیم صفحهٔ چاپی ۳۵ (PDF فیزیکی ۴۲) نشان می‌دهد رسم/برش شکل‌ها با خط‌کش و قیچی، رنگ‌کردن لبه‌ها و شمارش گوشه/لبه مطرح است؛ نام شکل‌ها هدف صفحه نیست.
- Candidateهای `g1-combine-remove-geo-edges-review-a1` و `g1-combine-remove-geo-corners-review-a1` فقط بخش شمارش ویژگی‌های شکل را با متن کودک‌فهم پوشش می‌دهند.
- Skill Graph، GEO-002 را به Section 5 مرتبط می‌داند؛ Curriculum Map رسمی آن را در `section[5].skillIds` ندارد. Candidateها به StageMap یا Skill Evidence متصل نشده‌اند تا تصمیم رسمی گرفته شود.
- حالت `edges` در Schema/Renderer/feedback/validatorها و تست‌های Android اضافه شد؛ حالت قدیمی `sides` دست‌نخورده است.
- تمرین دیجیتال جایگزین قیچی/خط‌کش و مهارت ایمنی نیست. Pack فعال، ۷ درس/۴۱ Activity/۴۹ Stage، Progress و Room v5 تغییر نکرده‌اند. فقط `main`.

### بازطراحی Candidate شمارش میله‌ها و مرز NUM-003 در بخش ۳ — 2026-12-06

- PDF رسمی C105 صفحات چاپی ۱۸ و ۲۳ مستقیماً بررسی شد: صفحهٔ ۱۸ ساخت شکل با چوب‌کبریت و شمارش آن را دارد؛ صفحهٔ ۲۳ شمارش میله‌های سازنده را مطرح می‌کند و نیاز به واژه‌های رسمی ضلع/رأس را رد می‌کند.
- Candidate جدید `g1-number-build-001-a5-rods-review-a1` برای GEO-002 و با interaction `rods` ساخته شد؛ فقط Draft و خارج از Pack فعال است.
- StageMap پیشنهادی a1/NUM-003 را به مرور اختیاری می‌برد و Candidate تازهٔ rods را به کارت مستقل GEO-002 وصل می‌کند. فعالیت‌های قدیمی a1 و a5 و تاریخچهٔ Release v0.37 حفظ می‌شوند.
- حالت `rods` در Schema، Renderer موجود، feedback، validatorهای ساختاری/پاسخ، Draft persistence و تست‌های Android پوشش داده شد؛ renderer جدید لازم نشد.
- هیچ Skill رسمی، Pilot Pack، Progress یا Room v5 تغییر نکرده است. فقط `main`.

### Candidate اختیاری بازنمایی انگشتی TOOL-001 برای بخش ۴ — 2026-12-06

- برای شکاف شاهد محلی TOOL-001 در Section 4، Candidate مستقل `g1-shapes-data-001-tool-finger-a1` با نمایش سه انگشت و Source Trace مفهومی به صفحهٔ چاپی ۲۵ ساخته شد.
- Candidate در StageMap آینده یک کارت Review اختیاری است؛ فقط پاسخ خودش شاهد TOOL-001 می‌شود و شرط تکمیل یا انتقال نیست.
- Category Sort قدیمی a6 همچنان practice-only و بدون Skill Evidence باقی می‌ماند؛ Candidate جدید جایگزین آن نیست.
- Validator بخش ۴، Candidate را Draft-only، خارج از Pilot Pack، محدود به TOOL-001 و صفحهٔ ۲۵ کنترل می‌کند.
- Pack فعال، ۷ درس/۴۱ Activity/۴۹ Stage، Content Release v0.37، Progress و Room v5 تغییر نکردند. کار فقط روی `main`.

### ثبت‌نامه تصمیم مرز مهارت‌های بخش‌های ۳ و ۵ — 2026-12-06

- گزارش `WORLD_1_SKILL_SCOPE_DECISION_REGISTER_V0.1_FA.md` برای تصمیم‌های باز Source Skill ↔ Activity Evidence ایجاد شد.
- ناسازگاری مستند a6 در README ساخت مقدار پنج اصلاح شد: Payload و StageMap جاری آن را DataGrid / DAT-002 نشان می‌دهند؛ توضیح قدیمی دسته‌بندی حذف شد.
- یادداشت کهنهٔ Candidateهای SUB-001 دربارهٔ در دسترس نبودن PDF، با وضعیت ثبت/بررسی صفحات C105 همگام شد؛ محتوای Candidateها فقط Draft و فقط صفحهٔ ۳۱ هستند.
- هیچ Curriculum Map، Skill Graph، Pack، Progress، Activity ID یا Room Schema تغییر نکرده است. تمام تصمیم‌های آموزشی بازند.
- همهٔ تغییرات در `main` ثبت می‌شوند؛ شاخه یا PR جدیدی ایجاد نشده است.

### اصلاح Source Trace الگوی بخش ۱ — 2026-12-06

- Candidate ساخت واقعی الگو در `g1-pattern-build-001` از صفحات کاری ۳/۷ به صفحات چاپی ۴/۵ تغییر ردیابی داد؛ Page Register صفحهٔ ۴ را ادامهٔ الگوی شکل‌ها و صفحهٔ ۵ را انتخاب/ادامهٔ ترتیب الگو ثبت می‌کند.
- تعامل چیدن چهار جایگاه با واحد «برگ، ستاره» محتوای اصیل محصول باقی می‌ماند و به تمرین مشخص کتاب نسبت داده نمی‌شود.
- Validator اختصاصی Source Trace، جواب ترتیبی، مرحله‌های هفت‌گانه، عدم نشت به Pack و حفظ Activity قدیمی `g1-pattern-001-a2` را کنترل می‌کند.
- Pack و Progress فعال بدون تغییرند؛ Candidate برای بازبینی آموزگار و QA دستگاهی Draft باقی می‌ماند.

### برش محتوایی GEO-004 / تقارن — 2026-12-06

- برای صفحهٔ چاپی ۴۲ بخش ۶، یک درس مستقل Draft با شناسهٔ `g1-world2-symmetry-001` و هدف `MA-G1-GEO-004` ایجاد شد.
- چهار Activity اصیل محصول از مدل `SymmetryComplete` و Renderer موجود `SymmetryBoard` استفاده می‌کنند؛ هر چهار مورد Source Trace دقیق به صفحهٔ ۴۲ دارند.
- StageMap هفت‌مرحله‌ای، نقش Activityها و Skill grouping ثبت شده‌اند. Validator اختصاصی، محاسبهٔ خانه‌های آینه‌ای، Source Trace و عدم نشت به Pilot Pack را کنترل می‌کند.
- ممیزی Candidateهای World 2 اکنون ۱۳ درس Draft / ۵۹ Activity / ۹۱ Stage را می‌شمارد؛ این عدد، پوشش فعال Runtime نیست.
- Import جاافتادهٔ `assertEquals` در تست Unit مربوط به اعتبارسنجی تقارن اصلاح شد؛ نتیجهٔ CI روی Commit جدید باید ثبت شود.
- Runtime همچنان ۷ درس / ۴۱ Activity / ۴۹ Stage، Content Release `world-1-0.37.0-draft-001` و Room v5 است. تأیید آموزگار و QA دستگاهی باز هستند.

### ممیزی صفحه‌به‌صفحهٔ بخش ۶ — 2026-12-06

- PDF رسمی C105 چاپ شانزدهم، صفحات چاپی ۳۶–۴۲ (PDF فیزیکی ۴۳–۴۹) بصری بررسی شد.
- Candidateهای ترکیب به صفحهٔ ۳۷/داستان به ۴۱، برداشتن به ۳۸ و ۴۰، و الگو به ۳۹ ردیابی شدند؛ همه همچنان Draft و محتوای اصیل محصول‌اند.
- Candidate نتیجهٔ صفر در درس برداشتن به‌عنوان بسط محصولی علامت‌گذاری شد؛ صفحهٔ ۴۲ به‌عنوان شکاف مستقل GEO-004/شابلون و اندازه‌گیری به‌عنوان تصمیم باز ثبت شد.
- CI Contracts و Android برای HEAD قبلی `522bde7` موفق بودند؛ نتیجهٔ کامیت‌های Source Trace جدید پس از اجرای مجدد CI ثبت خواهد شد.
- Pack v0.37، ۷ درس، ۴۱ Activity و Room v5 بدون تغییرند.


### StageMapهای World 1 و گیت شواهد — 2026-12-05

- چهار StageMap هفت‌مرحله‌ای برای PA-01، PA-02، PA-03 و PA-07 اضافه/بازطراحی شدند؛ Candidateها همچنان Draft و خارج از Runtime هستند.
- مسیر ساخت پنج مهارت‌های NUM-003/NUM-007/TOOL-001 را از مرور GEO/DAT جدا می‌کند؛ مقایسهٔ مجموعه‌ها CNT-005 را از DataGrid/DAT-002 جدا می‌کند؛ ترکیب/برداشتن آموزش SUB-001 را پیش از انتقال قرار می‌دهد؛ shapes-data Attemptهای چوب‌خط و دسته‌بندی را مستقل نگه می‌دارد.
- Validator مشترک اکنون از Pilot Pack و Candidate Catalog استفاده می‌کند و Stage واقعی Activity، Skill IDs، uniqueness و عدم‌هم‌پوشانی Evidence/Review را کنترل می‌کند.
- Contracts [Run #47515352643](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47515352643) روی defd16c **PASS**؛ Android job اصلی [Run #47515352634](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47515352634) **PASS** (JUnit/Lint/Compile/Debug+Release APK/Room KSP). Emulator instrumentation همچنان در حال اجراست و PASS محسوب نمی‌شود.
- Source PDF چاپ جاری و راهنمای معلم مستقلاً بررسی نشده‌اند؛ تأیید آموزگار، TalkBack/دستگاه واقعی و طراحی سازگاری Resume در Release بعدی باز است.
- Runtime بدون تغییر: ۷ درس، ۴۱ Activity، ۴۹ Stage، Content Release v0.37 و Room v5.

### پیگیری ممیزی معنایی و حفاظت Progress — 2026-12-04

- آخرین کد ممیزی‌شده: `0d546a3802e017f36aae7ca09873ddce6401f338`؛ گزارش به‌روزشده: `WORLD_1_CONTENT_AUDIT_V0.4_FA.md`.
- ناهماهنگی دستور Activity انتقال الگو با توالی ستاره/قلب، سؤال Stage بازنمایی چهار انگشت در combine/remove و سؤال نماد پیوستن دانه‌ها اصلاح شد. دو Activity مستقل چوب‌خط/دسته‌بندی در shapes-data در متن و Evidence Plan تفکیک شدند.
- Hintها و اصلاح‌خطاهای بلند کوتاه شدند؛ Contracts روی کد 87c5 PASS است.
- بررسی Progress نشان داد Stage Map ترتیب canonical فعالیت‌ها را می‌سازد و activeActivityIndex مکان‌نمای عددی در این ترتیب است. Attempts/Completed/Drafts با Activity ID ذخیره می‌شوند، اما Resume فقط با حفظ ID امن نمی‌شود؛ بازآرایی نیازمند Content Release جدید و مهاجرت cursor بر اساس Completed Activity IDs است.
- هیچ Activity جابه‌جا یا حذف نشد؛ شناسه‌ها، ۷ درس، ۴۱ Activity، ۴۹ Stage، Content Release فعال و Room v5 حفظ شدند.
- PA-01 تا PA-07، به‌ویژه مرزبندی number-build، compare-sets و combine-remove، همچنان نیازمند تصمیم آموزشی و طرح سازگاری Progress هستند.
- [Contracts #47262604336](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47262604336) PASS؛ [Android #47262604684](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47262604684) در JUnit/Lint/Build/Artifact/Room schema PASS و Instrumentation روی Emulator در حال اجراست.


- در فعالیت `g1-combine-remove-001-a4`، متن دستور با پاسخ واقعی «عضو بعدی الگو» هماهنگ شد؛ Stage انتقال اکنون چهار کارت مستقل را صریحاً از هم جدا می‌کند.
- اعتبارسنجی عمومی پاسخ از دادهٔ تعامل برای ۱۰ نوع فعالیت اضافه شد؛ پاسخ‌های محاسبه‌شده، گزینه‌های پاسخ و Skill Union سطح درس کنترل می‌شوند. تفاوت «نام‌گذاری واحد تکرار» و «پیش‌بینی عضو بعدی» نیز به‌درستی لحاظ شده است.
- [Contracts #47265568625](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47265568625) روی کد `d1a07edb` PASS؛ [Android #47265568586](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47265568586) در JUnit PASS و Lint در حال اجراست. Instrumentation هنوز نهایی نشده است.


- تطبیق شیء واقعی Renderer با متن کودک در compare-set و number-build انجام شد: برگ/مهره در تصویر، instruction، Hint، Feedback و Manifest یکسان شدند. انتقال ۱+۴ نیز اکنون در تمام متن‌ها مهره را توصیف می‌کند.
- اعتبارسنجی عمومی Asset Reference اضافه شد؛ در اسکن فعلی ۴۱ Activity هیچ داراییِ غیرقابل‌حل یا Manifest بلااستفاده‌ای باقی نماند.
- [Contracts #47266482587](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47266482587) روی `ddf613ec` PASS؛ [Android #47266482624](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47266482624) در JUnit PASS و Lint در حال اجراست. Emulator instrumentation هنوز نهایی نشده است.


- بررسی منبع ثالث نشان داد صفحهٔ دانلود ریاضی اولِ دانشچی سال ۱۴۰۵–۱۴۰۶ را ادعا می‌کند، اما PDF پیوندشده در شناسنامه چاپ شانزدهم ۱۳۹۵ دارد؛ فایل رد شد و Source Trace چاپ جاری همچنان تأییدنشده است.
- [Contracts #47266482587](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47266482587) روی کد `ddf613ec` PASS؛ [Android #47266482624](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47266482624) در JUnit/Lint PASS و Assemble در حال اجراست. Emulator instrumentation هنوز نهایی نشده است.

### تکمیل محتوایی و Candidateهای ساختاری — 2026-12-04

- در `g1-compare-sets-001-a1`، متن Activity و Stage با گردش واقعی PairingBoard هماهنگ شد: انتخاب مهره از گروه اول، جفت متناظر از گروه دوم و ثبت مقایسه. هدف مقایسه از تمرین مکمل DataGrid/DAT-002 جداست.
- در `g1-number-build-001`، هدف اصلی ساخت پنج و تمرین‌های مکمل هندسه/داده در objective و Stageهای چندفعالیتی روشن شدند؛ هیچ Activity یا Skill جابه‌جا نشد.
- در `g1-shapes-data-001/guided_practice`، شرط تکمیل چوب‌خط همهٔ ردیف‌ها قبل از ثبت پاسخ صریح شد؛ دسته‌بندی سه شیء Activity مستقل بعدی و Evidence جدا دارد.
- برای `g1-combine-remove-001`، StageMap پیشنهادی post-0.38 انتقال SUB-001 را به یک Activity محدود می‌کند؛ کارت‌های PAT/GEO/DAT در بستهٔ مرور مستقل و اختیاری خارج از هفت Stage ثبت شده‌اند.
- برای `g1-pattern-001`، Candidate `g1-pattern-build-foundation-a1` و StageMap هفت‌مرحله‌ای post-0.38 اضافه شده‌اند؛ فعالیت قدیمی a2 فقط در Releaseهای قبلی محفوظ می‌ماند و Candidate با ID جدید جایگزین آن می‌شود.
- Candidate دست‌ورزی Story Choice با جابه‌جایی واقعی مهره‌های دو گروه پیش از انتخاب مدل داستانی آماده است؛ همچنان خارج از Pack فعال می‌ماند.
- در این برش، هیچ Candidate به Runtime فعال اضافه نشده؛ Release ID و ترتیب canonical ۴۱ Activity، Room v5 و تاریخچهٔ Sessionها حفظ شده‌اند. World 1 همچنان Draft و نیازمند آموزگار است.

### CI روی commit `c850181`

- Contracts/Repository checks #531: **PASS**.
- Android JUnit، Lint، Compile tests، Debug/Release Assemble، SHA-256 و KSP Room schema registration: **PASS**.
- Room/Compose/Accessibility instrumentation: در زمان آخرین ثبت هنوز در حال اجرا بود؛ هیچ نتیجهٔ Emulator به‌عنوان PASS گزارش نشده است.
- Android Emulator TCG readiness/recovery در commit `19b5d89` تقویت شده است؛ job #530 و #531 جداگانه باید با نتیجهٔ تست instrumentation بسته شوند.
### ممیزی عمیق محتوای World 1 — 2026-12-04

- کل بستهٔ پایه اول (۷ درس، ۴۱ فعالیت، ۴۹ Stage) در سطح هدف، Skill، Renderer، promptData، answerKey، Hint، Feedback، Transfer و Evidence بازبینی شد.
- اصلاحات محتوایی انجام‌شده: هماهنگی شمارش با GardenCountTotalBoard، تطبیق دقیق BEFORE/AFTER در درس همسایهٔ عدد، اصلاح سؤال‌های شناسایی شکل و شمارش گوشه، شفاف‌سازی دو فعالیت داده، تغییر واقعی نمادهای فعالیت انتقال الگو و اصلاح سؤال انتقال ۱+۴ برای ساخت پنج.
- متن عمومی Transfer از Stageهای غیرانتقالی حذف شد. دو Stage انتخاب‌محور (الگو و story_choice در ترکیب/برداشتن) به‌عنوان دست‌ورزی فیزیکی معرفی نمی‌شوند؛ شکاف طراحی آن‌ها باز است.
- ممیز آموزشی ۱۰ یافته ثبت کرد: ۷ high_review، ۳ review، صفر خطای Trace ساختاری و یک چرخهٔ پیش‌نیاز `MA-G1-CNT-006 ↔ MA-G1-NUM-008`. سه درس دارای گسترهٔ مهارتی بالا: number-build، shapes-data و combine-remove.
- PA-01 تا PA-07 در گزارش `docs/curriculum/reports/WORLD_1_CONTENT_AUDIT_V0.4_FA.md` ثبت شده‌اند. PA-01 تا PA-03 نیازمند تصمیم ساختاری‌اند؛ تغییر مالکیت Activity بدون طرح حفظ Progress/Resume مجاز نیست.
- Contracts [Run #47261153212](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47261153212) PASS روی کد `464e6f56`. Android Run #47261153121: JUnit PASS؛ Lint/Assemble در آخرین بررسی در حال اجرا. Contracts #47261233273 روی HEAD گزارش `e97c8df7` PASS؛ Android #47261233276 هنوز در حال اجراست.
- Content Release فعال `world-1-0.37.0-draft-001`، Room v5، شناسه‌ها و سابقهٔ پیشرفت تغییر نکردند. تأیید آموزگار، تطبیق PDF/راهنمای معلم، آزمون کودک و Instrumentation هنوز انجام نشده‌اند؛ انتشار آموزشی مجاز نیست.

### اصلاحات محتوایی و مسیر یادگیری Home — 2026-12-04

- در درس `g1-counting-001` متن تجربه، روایت، سؤال کودک، Hint و Feedback مراحل بازنمایی دیداری، نماد، تمرین هدایت‌شده و انتقال با فعالیت واقعی هماهنگ شد.
- مرحلهٔ تشخیص سریع سه مهره اکنون بدون لمس تک‌تک اشیا پاسخ داده می‌شود؛ انتقال پنج برگ همچنان تناظر یک‌به‌یک را با لمس یکتای پنج برگ می‌سنجد.
- ۱۲ مجموعهٔ ناهماهنگ `componentIds` در نقشهٔ Stageهای چهار درس با کامپوننت‌های واقعی فعالیت‌های متصل هم‌راستا شد. Validator تطابق Skill، Activity stageId و Component را برای تمام ۳۵ Stage فعالیت‌محور کنترل می‌کند.
- CTA صفحهٔ Home از اولین درس ناتمام شروع می‌کند؛ جلسهٔ فعال ادامه می‌یابد و پس از تکمیل همهٔ درس‌ها گزینهٔ تمرین دوباره نمایش داده می‌شود. تست مسیر پیشنهاد درس اضافه شد.
- تعداد درس/فعالیت/مرحله، شناسه‌ها، Content Release فعال و Room v5 حفظ شدند؛ هیچ محتوای Draft به Released ارتقا نیافت.
- Contracts [Run #406](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47218885803) روی SHA `6d58165b26adbf5feb8e4a07ace336be50f75708` PASS شد. در Android [Run #406](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47218885894)، JUnit PASS و Lint/Assemble در حال اجرا بود؛ PASS کامل Build هنوز ثبت نشده است.


### Refactor ساختاری Progress — 2026-12-03

- Commit `638c7f6b358bd65ede5bd9b8cdc40b719e6fdee8` منطق Review persistence را به `PilotReviewRepository` جدا کرد.
- `PilotProgressRepository` به‌عنوان facade سازگار با مصرف‌کننده‌های فعلی حفظ شده؛ Session persistence در همان Repository باقی مانده و هنوز نیازمند تفکیک بعدی است.
- قراردادهای type/size مربوط به interaction draft در `ProgressDraftContract` یکپارچه شده‌اند.
- هیچ Entity، جدول، Migration یا نسخهٔ Room تغییر نکرده است.
- Contracts در اجرای اولیه به‌علت validator وابسته به محل ثابت قدیمی شکست خورد؛ validator در Commit اصلاح بعدی، محل واقعی قرارداد مشترک و اتصال facade را جداگانه کنترل می‌کند. تا عبور دوبارهٔ Contracts، این refactor تأییدشده محسوب نمی‌شود.


## نمای لحظه‌ای و گیت CI — 2026-12-04

- آخرین SHA کدِ بررسی‌شده: `87138da8c76fdfe77dedb94dd711a462f6c3044d` روی `main`.
- Contracts: [Run #413](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47221410593) — PASS.
- Android: [Run #412](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47221039895) روی SHA کد `bc179975` — JUnit، Lint، Compile/Assemble، Debug/Release APK، SHA-256، Artifact upload و Room schema registration همگی PASS شدند.
- Android [Run #413](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47221410608) روی SHA مستندات `87138da8` — JUnit و Lint PASS؛ Compile/Assemble در آخرین بررسی در حال اجرا بود.
- Instrumentation واقعی روی Emulator/دستگاه هنوز جداگانه تأیید نشده است؛ بنابراین PASS کامل M0/Accessibility اعلام نمی‌شود.
- Room v5 و Content Release فعال `world-1-0.37.0-draft-001` بدون تغییر مانده‌اند. محتوای World 1 همچنان Draft و نیازمند بازبینی آموزگار است.
- ممیزی Source Trace، ۱۶ هشدار در ۶ Activity را ثبت کرده است؛ دو رابطهٔ Skill Graph برای CNT-003/Section 1 و DAT-002/Section 2 اصلاح شدند. تصمیم دربارهٔ ۶ Activity باز به بررسی منبع/آموزگار موکول است.
- نقشهٔ یادگیری اکنون کل ردیف درس را به‌عنوان محدودهٔ لمس ارائه می‌کند؛ قرارداد ایستا و تست Compose مربوط به این رفتار به‌روز شدند.

### تکمیل چرخهٔ Engagement — ENG-006 و ENG-007 — 2026-12-03

- **ENG-006 — بازخورد کودک‌محور:** `FeedbackEngine` برای ۱۵ نوع Prompt پوشش تستی صریح دارد؛ راهبردهای Count/MakeQuantity/Compare/Combine/Remove نام فارسی شیء متناظر با Asset را به‌کار می‌برند. پاسخ اشتباه همچنان قابل Retry است و هیچ ستاره یا Completionی کم نمی‌شود.
- در `FeedbackPanel(compactStudent=true)` و پنل پایین Pilot، پیام اصلی/Hint قابل مشاهده است و راهبرد طولانی تا درخواست کودک بسته می‌ماند. دکمهٔ نمایش/بستن راهبرد حداقل ۴۸dp، semantics باز/بسته و اسکرول پنل با viewport حداکثر ۱۳۲dp حفظ شده‌اند.
- تست‌های Compose برای باز/بسته شدن راهبرد و حالت ۳۶۰dp، RTL، Font Scale=1.5 و Reduce Motion اضافه/به‌روزرسانی شده‌اند.
- **ENG-007 — نشان در نقشه:** `LearningEngagementBuilder` از `uiState.learningTrail` همان Pack/Release استفاده می‌کند. شناسهٔ نشان به `AdventureLessonPath` می‌رسد؛ فقط گرهٔ درسی که تمام Activityهایش تکمیل شده باشند نشان ستاره‌ای می‌گیرد و TalkBack این وضعیت را اعلام می‌کند.
- گره‌های درس همچنان `clickable(enabled = true)` هستند؛ نشان یا ترتیب پیشرفت هیچ درسی را قفل نمی‌کند. تست Compose دریافت نشان و بازماندن درس‌های بعدی را بررسی می‌کند.
- Room همچنان v5 است؛ هیچ جدول/ستون/Migration جدیدی اضافه نشده است. منطق Completion، ارزیابی پاسخ و Release محتوایی تغییر نکرده‌اند.
- وضعیت backlog برای ENG-006 و ENG-007 به `implemented_unverified` تغییر کرده است؛ این وضعیت تا موفقیت کامل تست‌های Emulator روی آخرین SHA حفظ می‌شود.

### اولین برش محتوایی دنیای ۲ — بخش ۷ — 2026-12-01

- درس Draft `g1-world2-number-symbols-1-2-001` با ۷ Stage و پنج Activity Candidate ساخته شد؛ مهارت‌ها `MA-G1-NUM-001` و `MA-G1-TOOL-001` هستند.
- پنج Candidate از CountTotal در حالت symbol_match و DataGrid tally استفاده می‌کنند؛ هیچ Renderer/Asset جدیدی اضافه نشده است.
- متن سؤال `symbol_match` مقدار هدف را افشا نمی‌کند؛ کودک از روی نمایش دیداری اشیا نماد درست را انتخاب می‌کند. دو Compose test برای مقدارهای ۱ و ۲، نمایش مدل دیداری را بررسی می‌کنند.
- `scripts/validate_world2_section07_numeral_vertical_slice.py` به Contracts Workflow متصل شد.
- این برش انتخاب نماد را پوشش می‌دهد؛ نوشتن دست‌خطی رقم و الگو/مسیر عددی بخش ۷ هنوز خارج از دامنه‌اند.
- PDF صفحه‌به‌صفحه و راهنمای تدریس بررسی نشده‌اند؛ Candidateها همچنان Draft و خارج از Runtime v0.37 هستند.

### دومین برش محتوایی دنیای ۲ — الگوی تکراری — 2026-12-01

- درس Draft `g1-world2-repeat-pattern-001` با هفت Stage و پنج Activity Candidate ساخته شد؛ تنها Skill هدف `MA-G1-PAT-001` است.
- Rendererهای فعلی `continue_pattern` و اجزای PatternStrip/PatternChoiceBoard/RepeatUnitHighlighter استفاده شده‌اند؛ Renderer یا asset جدید لازم نیست.
- Spec، Stage Map و Candidateها در مسیر `docs/curriculum/vertical_slices/world-2-section-06/g1-world2-repeat-pattern-001/` ثبت شدند.
- validator اختصاصی `scripts/validate_world2_section06_pattern_vertical_slice.py` به Contracts Workflow وصل شد؛ sequence/repeatingUnit و answer key را کنترل می‌کند.
- `validate_lesson_stage_maps.py` برای کشف Stage Mapهای تو‌در‌تو recursive شد.
- مثال‌ها در سطح Source Coverage بخش ۶ / صفحات ۳۶ تا ۴۲ Trace شده‌اند؛ بازبینی صفحه‌به‌صفحه و آموزگار باقی است.
- Release فعال v0.37 و Room v5 بدون تغییرند؛ Candidateها Runtime نشده‌اند و اجرای CI روی HEAD جدید هنوز تأیید نشده است.

### اولین برش محتوایی دنیای ۲ — بخش ۶ — 2026-12-01

- درس Draft `g1-world2-combine-remove-001` با ۷ Stage و ۵ Activity Candidate نوشته شد؛ مهارت‌ها: `MA-G1-ADD-001`, `MA-G1-SUB-001`, `MA-G1-PRO-001`.
- Rendererهای فعلی `combine_groups`, `story_choice`, `count_objects/finger-model`, `remove_objects` بازاستفاده شده‌اند؛ Renderer و Room schema جدیدی ایجاد نشد.
- Spec، Stage Map و Candidateها در مسیر `docs/curriculum/vertical_slices/world-2-section-06/g1-world2-combine-remove-001/` ثبت شدند.
- اعتبارسنج `scripts/validate_world2_section06_vertical_slice.py` به Contracts Workflow متصل شده است؛ اجرای CI روی HEAD جدید هنوز تأیید نشده است.
- محتوای مثال‌ها اصیل اپ و فقط در سطح کلی بخش ۶ / صفحات ۳۶ تا ۴۲ Trace شده‌اند؛ صفحه‌به‌صفحه و راهنمای تدریس هنوز بررسی نشده‌اند.
- ناهماهنگی Section membership در چهار Skill ID بین Curriculum Map و Skill Graph ثبت شد. `PRO-002` از این درس حذف است تا اختلاف منبع بدون تأیید اصلاح نشود.
- در تطبیق Source Coverage با Skill Map بخش ۶، دو گپ باز ثبت شد: «اندازه‌گیری» در Source Coverage آمده ولی Skill MEA به بخش ۶ متصل نیست؛ «ساخت/تکمیل شکل» نیز لزوماً با هدف GEO-004 (تقارن) یکسان نیست. تا تأیید آموزگار هیچ Skill ID/دامنه‌ای حدس زده نمی‌شود.
- هیچ‌یک از پنج Candidate به Pack اجرایی اضافه نشده‌اند؛ Release فعال `world-1-0.37.0-draft-001` و Room v5 بدون تغییرند.

### تصمیم معماری محتوای دنیای ۲ — 2026-12-01

- ADR-019 ثبت شد: برای مسیر فعلی، یک Pack تجمیعی برای کل پایهٔ اول انتخاب شده است؛ Pack هدف `g1-grade-1-pack` و Release پیشنهادی `grade1-0.38.0-draft-001` است.
- Release فعلی v0.37 دست‌نخورده می‌ماند؛ ۴۱ Activity فعلی World 1 باید prefix ثابت و دقیق Release بعدی باشند.
- Release قدیمی و Session/Attemptهای آن حذف یا خودکار منتقل نمی‌شوند؛ انتقال نیازمند Migration مستقل و تست است. Room v5 فعلاً تغییر نمی‌کند.
- برنامهٔ تولید World 2 با ۵ بخش، ۱۹ Skill ID و سناریوی اولیهٔ ۹ درس نوشته شد؛ ۹ درس پیشنهاد طراحی‌اند، نه تعداد تأییدشدهٔ کتاب.
- `scripts/test_world1_release_prefix.py` به Contracts Workflow وصل شد تا ۴۱ Activity و ترتیب canonical دنیای ۱ قبل از افزودن محتوای جدید ثابت بمانند؛ نتیجهٔ اجرای CI روی HEAD فعلی هنوز تأیید نشده است.
- Release جدید و Activityهای World 2 هنوز در Runtime ساخته نشده‌اند.

### پولیش بصری دنیای ۱ — 2026-12-01

- هفت تصویر اختصاصی درس و تصویر جشن حفظ شدند؛ Cueهای Emoji در حالت Visual-first با ۱۱ نشانهٔ برداری Compose جایگزین شدند.
- متن کوتاه کودک و توضیح کامل semantics حفظ شدند؛ تست Compose برای تمام Cueها و contract check در Text Density اضافه شد.
- گزارش پذیرش از v0.31 به وضعیت واقعی v0.37 به‌روز شد: ۷ درس، ۴۱ Activity، ۴۹ Stage، ۳۵ جایگاه Activity-linked و ۱۴ جایگاه Story/Evidence بدون Activity مستقل.
- بازطراحی بزرگ دنیای ۱ انجام نشد؛ بازبینی آموزگار، QA دستگاهی و CI روی HEAD جدید همچنان باز هستند.

### آماده‌سازی مسیر چندجهانی و دنیای ۲ — 2026-12-01

- آخرین SHA کد روی `main`: `d004908d87b9da0f5b4427131e93bc78786fddaa`.
- محدودیت سخت‌کدشدهٔ `sectionNumber in 1..5` از `CurriculumSectionRow` حذف شد؛ نمایش درس‌های دارای Activity اکنون برای هر بخش بر اساس داده انجام می‌شود.
- مسیر پیشرفت با عنوان و پیام‌های عمومی از وابستگی متنی به «باغچه» خارج شد تا برای جهان‌های بعدی قابل استفاده باشد.
- تست Compose برای نمایش و بازکردن یک درس نمونه در بخش ۶ و قرارداد ایستا در `validate_grade1_curriculum_map.py` اضافه شدند.
- **دنیای ۲ هنوز محتوا/Activity اجرایی ندارد.** ADR-019 تصمیم Pack تجمیعی پایهٔ اول را برای Release بعدی ثبت کرده است؛ `PilotContentRepository` فعلاً همچنان asset v0.37 را بارگذاری می‌کند. برنامهٔ تولید و مبنای prefix نسخهٔ ۰٫۳۷ در `docs/curriculum/production/WORLD_2_EXECUTION_PLAN_V0.1_FA.md` و `CONTENT_RELEASE_MIGRATION_V0.38_FA.md` ثبت شده‌اند.
- CI روی HEAD جدید و اجرای Android هنوز تأیید نشده است.

### G2 — Retry، وضعیت‌های مشترک و Navigation Motion — 2026-12-01

- SHA پایهٔ تغییرات G2: `3ebb950a4a8187b96025b3a568778b57bd8414f0`؛ پس از آن پولیش بصری دنیای ۱ روی `main` انجام شد.
- `PilotSessionViewModel.retryInitialLoad()` بارگذاری محتوا و normalize کردن Session را دوباره انجام می‌دهد؛ با Mutex از Retry هم‌زمان جلوگیری می‌شود و observer قبلی قبل از شروع observer جدید لغو و join می‌شود.
- `PlayfulLoadingState`، `PlayfulEmptyState` و `PlayfulErrorState` در Home، صفحهٔ خطای Pilot و Review Library متصل شدند. دکمهٔ Retry فقط جایی ظاهر می‌شود که عملیات واقعی Retry در اختیار صفحه است.
- Navigation Compose 2.10.2 در مسیر forward از `SlideDirection.Start` و در pop از `SlideDirection.End` استفاده می‌کند؛ `LocalReduceMotion` هر چهار transition را به حالت بدون انیمیشن می‌برد.
- تست‌های اضافه‌شده: `pilotContentInitializationCanRecoverAfterTransientLoadFailure`، سه تست Compose برای حالت‌های loading/empty/error و `scripts/test_navigation_motion.py` برای حفظ قرارداد RTL/Reduce Motion.
- این تغییرات مستقیماً روی `main` هستند؛ شاخه یا PR جدیدی ایجاد نشد. Room v5 و قراردادهای پاسخ/ارزیابی تغییری نکرده‌اند.
- **CI روی HEAD جدید هنوز تأیید نشده است.** آخرین اجرای قابل مشاهده روی SHA پایهٔ `b9ade45`، Android build job موفق داشت؛ job شبیه‌ساز در آخرین بررسی `in_progress` بود. این وضعیت، نتیجهٔ کد جدید G2 را اثبات نمی‌کند.


### گیت قطعی پیش از Sprint UI/UX — Run #102
- Android workflow: [Run #102 / 46478689875](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46478689875) روی `6c7e7fcc61a1d85228dcd63f394de87b0b44607b` — **PASS**.
- جاب‌های `android` و `room-instrumentation` هر دو **PASS**؛ Android Lint، JUnit، Debug/unsigned Release Build و ساخت APKها موفق شدند.
- خروجی نهایی Emulator: `OK (46 tests)` و `ANDROID INSTRUMENTATION SUMMARY: OK (46 tests)`.
- Contracts workflow: [Run #102 / 46478690285](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46478690285) روی همان SHA — **PASS**.
- این نتیجه، گیت بسته‌شدن گام ۳ دنیای ۱ است؛ ۴۶/۴۶ متعلق به همان SHA پایه است و نباید با شمار تست‌های افزوده‌شده در Sprint بعدی اشتباه شود.

### Sprint یکپارچه UI/UX — گام ۱
- `Tactile3DButton`: CTA مشترک با لبهٔ پایینی تیره، حداقل ارتفاع 56dp، semantics فارسی و فشرده‌شدن فنری؛ در `LocalReduceMotion` جابه‌جایی لمس صفر است.
- Home: صحنهٔ باغ شمارش، راهنمای متحرک و یک CTA واضح شروع/ادامه؛ نقشه و مرور در ردیف ثانویه و پیش‌نمایش کم‌اولویت‌تر قرار گرفت.
- Curriculum World 1: مسیر سینوسی چپ/راست با خط منحنی پیوسته و گره‌های دایره‌ای؛ تکمیل‌شده/فعال/قفل‌شده با ظاهر و TalkBack مستقل؛ مسکات کنار گام فعال؛ Tap برای ورود، گره قفل غیرفعال و بازخورد فشردن گره با Reduce Motion سازگار است.
- Pilot Activity: سربرگ خروج و پیشرفت ثابت، بوم مرکزی اسکرول‌پذیر با متن کوتاه دستور و TTS، و پنل Hint/Feedback پایین همراه CTA ثابت؛ برد در زیر پنل پوشانده نمی‌شود.
- Lesson Intro/Complete/Completion از CTA فشاری مشترک استفاده می‌کنند؛ Review Library گروه‌بندی memoize و آیتم‌ها با کلید پایدار رندر می‌شوند؛ Learning Progress قاب، گوشه‌ها و کلید ردیف‌ها همسان شدند.
- بهینه‌سازی‌های Compose با `remember` و کلیدهای پایدار در Home/Curriculum/Pilot/Review/Progress انجام شد؛ رفتار Tap و مسیرهای پاسخ دست‌نخورده‌اند.

### تست‌های افزوده‌شده در Sprint UI/UX
- `tactilePrimaryButtonIsReadableAndTapAccessibleAt360RtlFontScaleWithReduceMotion`
- `pilotBottomFeedbackPanelStaysReadableAt360RtlFontScaleWithReduceMotion`
- `windingGardenPathKeepsCircularNodesAccessibleInRtlWithReduceMotion`
- هر سه تست با عرض 360dp، RTL، Font Scale=1.5 و `LocalReduceMotion=true` اجرا می‌شوند؛ ممیزی سورس نشان داد هر یک دقیقاً یک `setContent` دارد.
- کلاس `DomainActivityBoardsTest` اکنون 22 تست Compose دارد؛ 3 تست جدید این Sprint به مجموعه افزوده شده‌اند.

### CI آخرین کد هنگام ثبت این گزارش
- HEAD کد: `6ae717c80db92f331e9e2cf99b48d249f4dd16c3` روی `main`.
- Contracts: [Run #110 / 46494203565](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46494203565) — **PASS**.
- Android: [Run #110 / 46494203079](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46494203079) — هنگام ثبت این گزارش هنوز `in_progress` بود؛ نتیجهٔ نهایی Lint/Build/Emulator را باید از همان Run بخوانید. تا پایان آن هیچ PASS کلی برای HEAD کد ادعا نمی‌شود.

### مرزهای معماری و محصول
- `ActivityAnswerEvaluator`، `ActivityRendererRegistry`، `contracts/` و Room v5/Migrations تغییر نکردند.
- Tap همچنان برای تعامل و تکمیل کافی است؛ Drag اجباری یا جایگزین Tap نشده است.
- هیچ Streak، جان، سکه/ارز، فروشگاه، Loot Box یا Leaderboard اضافه نشده است.
- World 1 و محتوا همچنان Draft و نیازمند بازبینی آموزگارند؛ پیاده‌سازی UI به معنی تأیید محتوای آموزشی یا آزمون کاربر واقعی نیست.

## سابقهٔ گام ۳ — تعمیم تجربهٔ باغچه به رندرها و مسیر World 1

**Commit کد/تست گام ۳ (تاریخی):** 5b0585d3d5ffa90e143a5cb8b7e88df93512c7bf روی main.
**گیت پایهٔ گام ۲:** Run #97 روی 610b20be6a7443ed4fcbfe6cdb413238fa65dec5 — Android PASS، Contracts PASS، Emulator با 42/42 PASS.

### گیت قطعی گام ۲
- Android Run #97: https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46470883732 — Jobهای android و room-instrumentation هر دو PASS.
- Contracts Run #97: https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46470883694 — PASS.
- لاگ نهایی Emulator: OK (42 tests) و ANDROID INSTRUMENTATION SUMMARY: OK (42 tests).
- تست شمارش مهره/برگ با یک setContent و تعویض state در همان Compose root تثبیت شد.

### پیاده‌سازی گام ۳
- Arithmetic: تغییر اندازهٔ نرم گروه/سینی هنگام افزودن و برداشتن، رنگ متمایز گروه اول/دوم و شمارندهٔ فارسی؛ Tap و Undo حفظ شده‌اند.
- Number Path: خانه‌ها به سنگ‌فرش‌های باغچه‌ای تبدیل شدند؛ مسیر تا عدد انتخابی روشن می‌شود و نشانگر کاراکتر روی سنگ منتخب حرکت مقیاس‌دار دارد.
- Pairing: اتصال دیداری با خط رابط و نشان مرکزی بین دو عضو جفت؛ حالت جفت‌شده و انتخاب‌شده با Spring برجسته می‌شود.
- Pattern: واحد تکرار برجسته، جای خالی دارای Hint Glow و گزینهٔ منتخب با فرود فنری.
- Data Sorting: آیتم منتخب و سبد مقصد بازخورد مقیاس/رنگ می‌گیرند؛ شمارش فارسی دسته‌ها حفظ شد.
- Geometry: ضلع انتخابی ضخیم‌تر و گوشه با هاله/نقطهٔ مرکزی روی Canvas برجسته می‌شود.
- Story Choice: قاب گزینه‌ها بزرگ‌تر، نماد بر اساس نوع روایت رنگ‌بندی‌شده و متن کمکی کوتاه افزوده شد.
- Home: تصاویر در قاب یکپارچهٔ گرد با حاشیه و سایهٔ نرم قرار گرفتند.
- Curriculum Map: فهرست خشک درس‌ها با مسیر باغچه‌ای جایگزین شد؛ گره‌های تکمیل‌شده/فعال/قفل‌شده و شکوفایی بدون امتیاز/ارز.
- Lesson Intro/Complete/Completion: AnimatedMascotView و WorldStageProgressBar به دادهٔ واقعی Stage/Activity متصل شدند.

### Motion، Tap و دسترس‌پذیری
- انتقال‌ها از mathAdventureMotionSpec و LocalReduceMotion استفاده می‌کنند؛ Reduce Motion به انیمیشن طولانی یا اجباری وابسته نیست.
- Tap مسیر کافی تعامل باقی ماند؛ Drag اجباری یا جایگزین Tap نشد.
- چهار تست Compose گام ۳ اضافه شدند؛ هر تست دقیقاً یک بار setContent فراخوانی می‌کند.
- ActivityAnswerEvaluator، ActivityRendererRegistry، contracts/ و Room v5/Migrations دست‌نخورده باقی ماندند.
- هیچ Streak، جان، سکه/ارز، فروشگاه، Loot Box یا Leaderboard اضافه نشده است.
- محتوای World 1 همچنان Draft و نیازمند بازبینی آموزگار است.

### کامیت‌های مستقیم گام ۳ روی main
- dbbbd708c888e6fe1545fb50512fd85f7fd45934 — Arithmetic / Number Path / Pairing.
- 3183aa7c8c93135b55c47d0ee3c1d07151d4ee51 — Pattern / Data Sorting / Geometry / Story Choice.
- ae76cf4eb155f58c749809e8a5ac10b769ae16df — Home / Curriculum Map / Lesson Screens / Navigation.
- 5b0585d3d5ffa90e143a5cb8b7e88df93512c7bf — چهار تست Compose و تکمیل بازخورد Number Path.
- نتیجهٔ CI مربوط به HEAD نهایی این گام باید پس از اجرای Workflow ثبت شود.

### سخت‌سازی انتشار
- `isMinifyEnabled=true` و `isShrinkResources=true` در Release.
- قواعد ProGuard/R8 برای Room و annotationها؛ بدون keep rule بی‌دلیل برای serializerهای غایب.
- Lint با `abortOnError=true` و `checkReleaseBuilds=true`؛ Warningها فعلاً مانع Build نیستند.
- اکشن‌های checkout/setup-java/setup-python/upload-artifact/setup-gradle روی نسخه‌های سازگار با Node 24.
## نتیجهٔ گیت فاز ۳ (CI و Room)

**وضعیت: CI روی commit کد و Emulator موفق؛ اجرای نهایی روی commit مستندات در حال انتظار پس از push این گزارش است.**

- Branch فعال: `main`
- Commit تولید و ثبت Room Schema v5: `2666648da61f070e8ac22eaa908040187e99e67f`
- فایل Snapshot واقعی: `android/app/schemas/com.mathadventure.app.data.local.MathAdventureDatabase/5.json`
- Room version: `5`؛ هیچ تغییر schema یا migration جدیدی ایجاد نشده است.
- Contracts run: [46288025017](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46288025017) — PASS روی commit کد `601f97e0fe4cc407ab6462829e3095a62517373e`.
- Android run: [46288024969](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46288024969) — هر دو job PASS؛ Android/JUnit/Build و Room Emulator.
- AndroidJUnitRunner: `OK (35 tests)`; خلاصهٔ رسمی: `ANDROID INSTRUMENTATION SUMMARY: OK (35 tests)`.
- Android Job: JUnit، `compileDebugAndroidTestKotlin`، `assembleDebug`، APK checksum، KSP snapshot registration و artifact upload همگی PASS.
- اجرای KSP با `--no-build-cache --rerun-tasks` باعث تولید واقعی Snapshot شد؛ فایل JSON از cache یا به‌صورت دستی ساخته نشده است.
- Artifact APK SHA-256:
  `0e5d874e0405943e08af8810b1335806055c6931b581f5b55e513c5702ec0267`.

GitHub Actions با `GITHUB_TOKEN`، push خودکار Snapshot را به‌عنوان رویداد جدید اجرا نکرد؛ به همین دلیل پس از این commit مستندات، هر دو Workflow باید روی HEAD نهایی دوباره PASS شوند. تا تأیید همان HEAD، گیت نهایی فاز ۳ به‌صورت مشروط ثبت می‌شود.

## خط مبنای محصول

- نسخهٔ Android: 0.37.0؛ versionCode=37.
- Content Release: `world-1-0.37.0-draft-001`.
- دامنهٔ فعال: World 1، پنج بخش، ۷ درس، ۴۱ Activity، ۱۸ Skill ID پایلوت، ۱۳ Renderer و ۴۹ Stage.
- پلتفرم: Android Native با Kotlin و Jetpack Compose؛ ذخیره‌سازی Local-First از طریق Room/SQLite.
- Parent/Auth، Backend، PostgreSQL، CMS و Remote Sync در دامنهٔ فعال MVP نیستند.

## Toolchain تأییدشده

AGP 9.3.3، Gradle 9.7.0، Kotlin 2.4.20، KSP 2.3.14، JDK 17، SDK Platform 37، Build Tools 36.0.0 و Room 2.8.5.

## تغییرات ساختاری Phase 3 که انجام شده‌اند

- `MathAdventureApp.kt` به wrapper پایدار تبدیل و Navigation/Screenها به `ui/navigation/` و `ui/screens/` منتقل شدند.
- `DomainActivityRenderers.kt` حذف و ۸ فایل Renderer تخصصی زیر `ui/activities/` ساخته شدند.
- `CountingVerticalSliceScreen.kt` به Screen، Stage components و Board components تفکیک شد.
- قواعد Answer و Prompt از `ActivityContentValidator.kt` به دو validator مسئولیت‌محور منتقل شدند.
- `PilotAppUiState` از ViewModel استخراج شد؛ مدل‌های Draft و mapperهای Room/JSON و mapper تجمیع Evidence از Progress Repository جدا شدند.
- ۱۰ فایل legacy `*Checks.kt` حذف و سناریوهای آن‌ها به ۱۰ کلاس JUnit منتقل شدند. اکنون ۱۹ فایل JUnit و ۳۸ متد `@Test` در source set استاندارد وجود دارد؛ هیچ `Checks.kt` قدیمی باقی نمانده است.
- `android/scripts/test-domain.sh` اکنون تنها `:app:testDebugUnitTest` را اجرا می‌کند.
- بستهٔ Pilot و Skill Graph در حافظه cache می‌شوند؛ بارگذاری آن‌ها در مسیر `Dispatchers.IO` باقی مانده است. Trail مشتق‌شدهٔ Home با `remember` memoize می‌شود.

## موارد Phase 3 که هنوز کامل بسته نشده‌اند

- `PilotSessionViewModel.kt` هنوز حدود ۷۷۹ خط دارد؛ استخراج کامل Coordinator/UseCaseها و کوچک‌سازی بیشتر ViewModel باقی است.
- `PilotProgressRepository.kt` پس از استخراج مدل‌ها و mapperها هنوز حدود ۶۹۶ خط دارد؛ تفکیک بیشتر عملیات Review/Session/Statistics به کلاس‌های تک‌مسئولیتی باقی است. تمام عملیات multi-table همچنان در `database.withTransaction` حفظ شده‌اند.
- بهینه‌سازی Compose در این مرحله محدود به جداسازی فایل‌ها و memoizationهای مشخص‌شده است؛ ممیزی کامل Stability، Lazy keys و recomposition هنوز انجام نشده است.
- Schema JSON تاریخی v1-v4 در Git history یا baseline موجود نبود؛ فقط Snapshot واقعی v5 ثبت شد. فایل‌های قدیمی ساختگی تولید نشده‌اند. مسیر Migration v1→v5 همچنان در تست‌های SQLite و Instrumentation پوشش دارد.

## محدودیت‌ها و ریسک‌های باز

- نشست‌های قدیمی index-based نسخهٔ v0.36 به‌صورت خودکار به Activity ID پایدار منتقل نشده‌اند؛ تصمیم و تست مهاجرت بدون حذف سابقه لازم است.
- تمام ۴۹ Stage و محتوای ۴۱ Activity همچنان Draft و نیازمند بازبینی آموزگار هستند.
- چرخهٔ Skill Graph یعنی `MA-G1-CNT-006 ↔ MA-G1-NUM-008` عمداً بدون اصلاح مانده و نیازمند تصمیم متخصص آموزش است.
- TalkBack و semantics بردهای تعاملی در کد تقویت شده‌اند؛ تست Instrumentation برای Font Scale=۱٫۵، RTL و عرض ۳۶۰dp اضافه شده اما اجرای Emulator/دستگاه واقعی هنوز تأیید نهایی نشده است. RTL focus، Reduce Motion و contrast هنوز نیازمند آزمون میدانی‌اند.
- force-stop واقعی سیستم‌عامل و process-death خارج از بازگشایی دیتابیس به‌صورت مستقل آزموده نشده‌اند.

**یادداشت تاریخی:** متن بخش‌های Phase 3 در ادامه، snapshot وضعیت 2026-11-29 را حفظ می‌کند. وضعیت جاری Phase 4 در ابتدای این فایل ثبت شده است.

 
## آخرین تغییر — برش آزمایشی ردگیری رقم ۱ و ۲

- قرارداد مستقل `TraceNumber / NumberTrace` و Renderer جدید `trace_number` اضافه شد.
- بوم لمسی دارای مسیر راهنما، ثبت حرکت، بازگردانی، پاک‌کردن و ارسال پاسخ است؛ مختصات نرمال‌شده در RTL آینه نمی‌شوند.
- پاسخ‌های نهایی به‌صورت ساختاریافته ثبت می‌شوند؛ پیش‌نویس در جدول موجود Room v5 ذخیره می‌شود. هیچ Migration جدیدی تعریف نشده است.
- دو Activity جدید فقط Candidate هستند؛ Runtime فعال همچنان `world-1-0.37.0-draft-001` است.
- شکل مسیرها نمونهٔ تألیفی اولیه است و پیش از استفادهٔ آموزشی باید توسط آموزگار تأیید شود. این قابلیت تشخیص دست‌خط آزاد نیست.

### تکمیل بصری مقدارهای ۶ و ۷ — 2026-12-03

- برد `FivePlusBoard` برای حفظ ساختار «پنج‌تایی پایه + یک/دو واحد اضافه» در A3/A4 درس Draft `g1-world2-number-six-seven-001` اضافه شد.
- عدد کل روی برد چاپ نمی‌شود؛ انتخاب ۶ یا ۷ از گزینه‌های پاسخ انجام می‌شود. توصیف فارسی قاب پایه و هر واحد اضافه برای TalkBack نگهداری می‌شود.
- `five-plus` در JSON Schema، `ActivityPromptVisualContract` و `ActivityPromptStructureValidator` ثبت شده و فقط مقدارهای ۶/۷ را می‌پذیرد.
- مسیر `CountingBoard` در Preview نیز همین ساختار را بازاستفاده می‌کند؛ تست واحد ۶/۷ و تست UI برای یک/دو واحد اضافه اضافه شده‌اند.
- این تغییر فقط فنی و Draft-only است؛ Source Trace صفحه‌به‌صفحه، بازبینی آموزگار و آزمون کودک/مربی هنوز پیش از Runtime الزامی‌اند.
- Release فعال World 1 `world-1-0.37.0-draft-001` و ۴۱ Activity آن تغییر نکرده‌اند.


### نقشهٔ رسمی ارتقای تجربهٔ کودک — 2026-12-03

- پیشنهاد ۱۷ موردی مالک محصول ممیزی شد؛ تصمیم‌ها و معیارهای پذیرش در `docs/product/MATH_ADVENTURE_ENGAGEMENT_ROADMAP_V0.1_FA.md` ثبت شده‌اند.
- ADR-021 پذیرفته شد: یک ستاره برای هر Activity یکتای تکمیل‌شده در Pack/Release، یک مأموریت بی‌زمان سه Activity، و یک نشان برای هر Lesson تکمیل‌شده.
- پاداش‌ها از Completionهای موجود Room و `LearningTrailSummary` مشتق می‌شوند؛ Room v5 و Local-First حفظ می‌شوند. Coins/Store، Daily Challenge، Profile/Personalization و Parent Report در نسخهٔ نخست Deferred هستند.
- اولین پیاده‌سازی: `LearningEngagementBuilder`، کارت Engagement صفحهٔ Home، سیاست واکنش ماسکات و تست‌های Unit/Compose/Room برای یکتایی پاداش بین Sessionها به سورس افزوده شدند؛ اجرای CI روی SHA نهایی باید تأیید شود.
- ماسکات شش pose و Feedback Engine/Review Mode/Learning Trail موجودند؛ چرخهٔ بعدی آن‌ها را بهبود می‌دهد، نه اینکه از صفر بازنویسی کند.

## نتایج آزمون دسترس‌پذیری و ساخت الگو — 2026-12-05

- Android Emulator run #47514032923 روی commit 65895591 با 97/97 تست موفق شد؛ تست بازشدن راهنمای پیشنهادی و بسته‌شدن آن هنگام تغییر Activity در لاگ ثبت شده است.
- قید ترتیب و Attempt مستقل فقط به Stage نوع `sequential_independent_data_tasks` محدود شده؛ Pattern sequences با تکرار عناصر بدون قید یکتایی باقی می‌مانند.
- تست PatternConstructionBoard که annotation نداشت، در 8e02db49 به تست اجرایی تبدیل شد؛ ساخت چهار slot، Undo، دسترس‌پذیری و ثبت توالی بررسی می‌شوند. اجرای Emulator این نسخه هنوز در انتظار است.
- Contracts روی e275d9b و 8e02db49 PASS هستند؛ Android job اصلی روی e275d9b و 8e02db49 PASS، و Android job 8e instrumentation را به مرحلهٔ setup رسانده است.
- PA-04/05 هنوز به‌عنوان Draft باقی‌اند؛ Renderer و تست Compose وجود دارند ولی انتشار Activity جدید به Runtime مجاز نیست تا منبع، آموزگار و آزمون دستگاهی تأیید شوند.
## StageMap الگو و وضعیت Emulator — 2026-12-05

- `g1-pattern-001` StageMap دارای Skill Grouping و Activity Roles صریح است؛ Contracts #47516606304 PASS.
- Android main build on 826cfdd5 PASS؛ Emulator job 145663869873 در حال اجرا؛ تست ساخت الگو پس از فعال‌سازی annotation منتظر اجرای نهایی است.
- Emulator feedback accessibility قبلاً روی 65895591 با 97/97 PASS شده؛ این نتیجه فقط همان SHA را پوشش می‌دهد.

## وضعیت دنیای ۲ و ورود به دنیای ۳ — 2026-12-08

- World 2 اکنون ۱۸ درس Draft، ۸۲ Activity Candidate و ۱۲۶ Stage دارد؛ سه برش اندازه‌گیری/تقارن صفحه‌محور و Renderer typed اندازه‌گیری ثبت شده‌اند.
- World 3 (Sections 11–15) با منبع C105، چاپ شانزدهم ۱۴۰۵، صفحه‌به‌صفحه طرح‌ریزی شد. ترتیب نمادها تثبیت است: = در Section11؛ > در صفحهٔ ۸۰ و < در صفحهٔ ۸۲؛ + در صفحهٔ ۸۶؛ − در صفحهٔ ۹۳؛ ده‌تایی/یکی در صفحهٔ ۱۰۲.
- دو درس ابتدایی Section11 به‌صورت Draft ساخته شد: برابری/نماد مساوی (۵ Activity) و عدد ۸ با ساخت ۵+۳ (۴ Activity). مجموع جدید: ۲ درس، ۹ Candidate و ۱۴ Stage.
- Renderer `equality_symbol` در Schema، Registry، Parser، validatorهای ساختار/پاسخ و Compose Board افزوده شده است؛ برچسب TalkBack «نماد مساوی» و عبارت کلامی نابرابر استفاده می‌شود.
- Contracts و Validatorهای World2/World3 روی commit `92e9051318fcc5cd1976ad05e47a1712e811bc74` PASS شده‌اند؛ Android JUnit روی کد UI همین سری PASS است، Lint/APK/Emulator هنوز pending در آخرین بررسی.
- Runtime فعال دست‌نخورده است: World1 release `world-1-0.37.0-draft-001`، ۷ درس/۴۱ Activity/۴۹ Stage، Room v5 و Progress. هیچ Draft به Release اضافه نشده است.
- همهٔ تغییرات مستقیم روی `main` ثبت شده‌اند؛ branch یا PR جدیدی ایجاد نشده است.

### ادامهٔ کار
گام محتوایی بعدی: بستن Section11 (چوب‌خط/داده و فعالیت خط‌کش صفحه‌های ۷۶–۷۷) پس از بازبینی تصویری، سپس Section12 با ترتیب دقیق معرفی > و بعد < و عدد ۹=۵+۴. جمع + و تفریق − تا قبل از رسیدن به صفحات معرفی‌شان جلو آورده نشوند.

## بازبینی تکمیلی Section 11 — 2026-12-08

سه برش Draft این بخش اکنون ثبت شده‌اند: برابری/نماد مساوی (۵ Activity)، ساخت عدد ۸ با ۵+۳ (۴ Activity) و ثبت داده با چوب‌خط (۴ Activity). مجموع ۳ درس، ۱۳ Activity Candidate و ۲۱ Stage است.
- ساخت ۵+۳ به‌طور صریح مهارت پشتیبان NUM-007 را هم پوشش می‌دهد.
- جدول چوب‌خط مهارت DAT-001 و خواندن ردیف/جدول DAT-002 را پوشش می‌دهد.
- صفحهٔ ۷۷ به GEO-003 نگاشت شده، اما تمرین ترسیم با خط‌کش فعلاً فقط در Hands-on فیزیکی باقی می‌ماند؛ هیچ Renderer ترسیم دیجیتال موجود را به‌اشتباه معادل آن قرار نداده‌ایم.
- همهٔ Candidateها Draft-only هستند و Pilot Pack فعال تغییری نکرده است.

### نگاشت مهارت
Section11 در Curriculum Map اکنون NUM-007 را برای ساخت ۵+۳ و GEO-003 را برای ترسیم شکل با خط‌کش نیز دارد. در World3 data tally، DAT-002 به‌عنوان Skill پشتیبان کنار DAT-001 ثبت شد.


## تکمیل پوشش PAT-001 در Section 11 — 2026-12-08

- صفحهٔ چاپی ۷۵ علاوه بر تمرین نماد مساوی، هدف مستقل ادامهٔ الگو با شابلون دارد. برش `g1-world3-stencil-pattern-001` با چهار Candidate و Renderer موجود `continue_pattern` اضافه شد.
- World3 Section11 اکنون چهار درس Draft / ۱۷ Activity Candidate / ۲۸ Stage دارد؛ مهارت PAT-001 به Section11 در Curriculum Map و Crosswalk وصل شد.

### تحویل بعدی بخش ۱۵ — ۹ دسامبر ۲۰۲۶

- دو کاربرگ مستقل HTML چاپ‌پذیر برای صفحه‌های ۱۰۰ و ۱۰۱ در `docs/curriculum/vertical_slices/world-3-section-15/printables/draft-independent/` اضافه شده‌اند.
- هر دو صرفاً Draft مستقل برای مرور اولیه‌اند؛ نه بازسازی کتاب‌اند و نه محتوای Approved/Released. تطبیق تصویری PDF رسمی چاپ ۱۴۰۵ و بازبینی آموزگار همچنان ضروری است.
- تغییرات صرفاً مستندات و مواد چاپی مستقل‌اند؛ Pilot Pack، Android Runtime، Room v5، Progress و Release دست‌نخورده‌اند.
- Android Run #1007 همچنان فقط برای SHA کد `957b9ff39e7220f0b46dae9c220e9ee1636c0f0a` شاهد است. job Emulator `148561622045` در آخرین بررسی هنوز In progress بود و لاگ آن با پاسخ 404 قابل دریافت نبود؛ نتیجهٔ نهایی اعلام نمی‌شود.

### اصلاح وضعیت CI پس از Push مستندات — ۹ دسامبر ۲۰۲۶

پس از آخرین commit مستندات (`525dad432cc7ca96358e59c8cedea8c2ce535f65`)، اجرای جدید Contracts با شناسهٔ `48380928979` آغاز شده و در آخرین بررسی `in_progress` است. اجرای Android جدیدی برای این HEAD در فهرست Push مشاهده نشد؛ بنابراین Android Run #1007 همچنان صرفاً شاهد کد اجرایی `957b9ff39e7220f0b46dae9c220e9ee1636c0f0a` است و job Emulator آن نیز هنوز `in_progress` گزارش می‌شود. هیچ‌یک از این دو اجرای باز، PASS فرض نمی‌شود.

### تحویل بعدی Section 15 — صفحهٔ ۱۰۲ — ۹ دسامبر ۲۰۲۶

- سومین کاربرگ مستقل A4 برای صفحهٔ ۱۰۲ در `docs/curriculum/vertical_slices/world-3-section-15/printables/draft-independent/p102-tens-ones-neutral-mat.html` اضافه شد.
- جدول دو جایگاه A/B و برچسب‌های جداشدنی ده‌تایی/یکی دارد؛ جای دقیق ستون‌ها تا بازبینی PDF رسمی تعیین نمی‌شود. تنها مثال آن ۱۰ = یک ده‌تایی + صفر یکی است.
- سه کاربرگ p100 تا p102 مستقل و Draft هستند؛ هیچ‌کدام بازسازی کتاب یا محتوای Approved/Released نیستند. تطبیق تصویری PDF رسمی چاپ ۱۴۰۵ و بازبینی آموزگار همچنان Gate باز است.
- هیچ کد Android، Pilot Pack، Room v5، Progress یا Release تغییر نکرده است.
- اجرای CI روی HEAD قبلی مستندات `dd4e1291ae1dc1c24651777f54955612bf7490fa` هنگام ثبت گزارش در حال اجرا بود: Contracts Run `48381525972` و Android Run `48381526012`. اجرای قبلی Android Run `48381013847` job اصلی موفق داشت، ولی instrumentation `148579653977` همچنان باز بود. نتیجهٔ نهایی Emulator تأیید نشده است.

### به‌روزرسانی بخش ۱۵ و CI — ۹ دسامبر ۲۰۲۶

- سه کاربرگ مستقل p100 تا p102 ثبت شده‌اند. برای صفحهٔ ۱۰۳ نیز یک کاربرگ «یک ده‌تایی + ۱ تا ۹ یکی»، دو جدول منطقی ۶×۶ تألیفی و پاسخ‌نامهٔ آموزگار اضافه شده‌اند.
- دو جدول ۶×۶ مستقل، با قانون مشخص در خود برگه و پاسخ یکتا ساخته شده‌اند؛ از داده‌های کتاب رونویسی نشده‌اند. همهٔ این فایل‌ها Draft و خارج از Pilot/Runtime هستند.
- PDF رسمی چاپ ۱۴۰۵ هنوز تصویری تطبیق نشده است. منبع ثانویهٔ صفحه ۱۰۳ صرفاً برای کشف دامنه به کار رفته؛ PDF ثانویهٔ در دسترس در شناسنامه چاپ ۱۳۹۵ داشت و برای Source Trace جاری کنار گذاشته شد.
- Run #1007 Emulator (`148561622045`) اکنون Failure است: لاگ دارای خطاهای اتصال ADB به port 5037 است و تست pairing نیز پس از حذف جفت اول، اشتباهاً جفت سومِ هنوز موجود را دوباره انتخاب می‌کرد. تست در commit `207212cc4af79c45bb4313f05fa9224cc5642089` اصلاح شد تا همان جفت حذف‌شده بازسازی شود.
- روی commit اصلاح تست، Contracts Run `48385611394` PASS و Android main Run `48385611504` PASS شدند؛ Emulator `148597189604` در آخرین بررسی هنوز در حال اجرا بود.
- روی HEAD مستندات/کاربرگ‌ها `ba72ecc2297dd224ee07ef4653e1f253f885dd67`، Contracts Run `48386569808` و Android Run `48386569707` شروع شده‌اند؛ نتیجهٔ نهایی در زمان ثبت این وضعیت هنوز معلوم نیست.
- Pilot Pack، Android Runtime، Room v5، Progress، Resume و Release بدون تغییرند؛ محتوای Approved همچنان صفر است.

### تحویل مستقل صفحهٔ ۱۰۴ — ۹ دسامبر ۲۰۲۶

- سه کاربرگ مستقل A4 برای الگوی تکراری حاشیه، تکمیل نیمهٔ قرینه و برآورد بلندی درخت با واحد آدمک اضافه و در Manifest/README/Asset Plan/سه مشخصات درس ثبت شدند.
- محتوا مستقل و Draft است؛ شکل‌ها و توالی‌های مثال کتاب کپی نشده‌اند. برای بلندی، واحدهای هم‌اندازه از خط پایه چیده می‌شوند و نتیجه تقریبی است.
- راهنمای ثانویهٔ چاپ ۱۴۰۵ فقط سه هدف کلی را گزارش می‌کند؛ PDF رسمی چاپ ۱۴۰۵/راهنمای معلم و تطبیق تصویری همچنان گیت باز است.
- Run روی HEAD پیش از گزارش، Android `48388168074` (job `148604259527`) در وضعیت Queued بود. Run قبلی Contracts `48386569808` PASS و Android main `48386569707` PASS بود، ولی Emulator `148600016875` هنوز In progress بود. روی commit اصلاح تست pairing `207212cc4af79c45bb4313f05fa9224cc5642089` نیز Contracts `48385611394` PASS و Android main `48385611504` PASS بود، اما Emulator `148597189604` هنوز در حال اجرا بود.
- Run #1007 Emulator `148561622045` نهایتاً Failure شد؛ لاگ خطای اتصال ADB به port 5037 و یک ترتیب نادرست در سناریوی Compose pairing را نشان داد. سناریوی تست در commit `207212cc4af79c45bb4313f05fa9224cc5642089` اصلاح شده است؛ نتیجهٔ instrumentation پس از اصلاح هنوز قطعی نیست.
- هیچ کد Android، Pilot Pack، Room v5، Progress، Renderer یا Release تغییر نکرده است؛ Approved آموزشی همچنان صفر است.

### تحویل‌های صفحهٔ ۱۰۴ و ۱۰۵ — ۹ دسامبر ۲۰۲۶

- سه کاربرگ مستقل Draft برای سه هدف مجزای صفحهٔ ۱۰۴ ثبت شد: الگوی تکراری، نیمهٔ قرینه و برآورد بلندی درخت با واحد آدمک. نقوش و شکل‌ها تألیفی‌اند؛ برآورد ارتفاع تقریبی است.
- برای صفحهٔ ۱۰۵ یک کاربرگ مستقل با نقطه‌های هم‌شمارهٔ تألیفی، اتصال با خط‌کش واقعی و ثبت جداگانهٔ نام شکل/ضلع/گوشه اضافه شد. این برگه جایگزین ابزار فیزیکی یا بازسازی صفحهٔ کتاب نیست.
- همهٔ این کاربرگ‌ها مستقل و Draft هستند. راهنماهای ثانویهٔ صفحات ۱۰۴ و ۱۰۵ صرفاً برای کشف هدف عمومی استفاده شده‌اند؛ PDF رسمی چاپ ۱۴۰۵/راهنمای معلم و بازبینی آموزگار هنوز Gate باز است.
- آخرین HEAD ثبت‌شده `c5f6f2c3809ba7d86ef022306b72e89cc0ca9d94`؛ Contracts Run `48388830252` برای آن در زمان بررسی Queued بود. Android Run `48388168074` برای HEAD پیشین `a4099c9ee92c43ad3e8321c6606184409173f628` نیز Queued باقی مانده بود.
- آخرین Android main success ثبت‌شده Run `48386569707` و Contracts PASS در Run `48386569808` بود؛ Emulator `148600016875` هنوز In progress بود. روی commit اصلاح تست pairing `207212cc4af79c45bb4313f05fa9224cc5642089` نیز Contracts و Android main موفق شدند، اما Emulator `148597189604` هنوز نتیجه نهایی نداشت.
- Run #1007 Emulator `148561622045` نهایتاً Failure شد: خطای ADB و خطای ترتیب در تست Pairing. سناریوی تست در commit `207212cc4af79c45bb4313f05fa9224cc5642089` اصلاح شده است؛ PASS نهایی instrumentation پس از اصلاح هنوز ثبت نشده.
- هیچ کد Android، Pilot Pack، Room v5، Progress، Renderer یا Release تغییر نکرده است؛ Approved آموزشی همچنان صفر است.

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
