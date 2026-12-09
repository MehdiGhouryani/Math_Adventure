> **ARCHIVED SNAPSHOT — 2026-12-09**  
> This is the preserved historical backlog, not the current priority queue. Some priorities in this snapshot are stale or duplicated. Use the root [IMPLEMENTATION.md](../../../IMPLEMENTATION.md) for current work and status.

---

## پیش‌نمایش فیزیکی QA صفحهٔ ۹۱ — ۹ دسامبر ۲۰۲۶

- هفت مرحلهٔ درس خط‌کش به یک Route داخلی QA متصل شدند؛ درس همچنان فقط فیزیکی است و هیچ Activity Candidate یا Response Renderer ندارد.
- مسیر استفاده از خط‌کش واقعی، یافتن نقطه‌های هم‌عدد، اتصال دورانی بدون ضربدر و مقایسهٔ دو نیمه از نظر تقارن را هدایت می‌کند.
- چک‌لیست نهایی آموزگار کیفی و محلی است؛ Attempt، امتیاز، Room یا Progress نمی‌سازد.
- Validator اختصاصی نبود Activity/Runtime mapping، Source Trace، هفت Stage، مهارت‌های GEO-003/GEO-004 و عدم نشت به Pilot Pack را کنترل می‌کند.

---

## برش QA بومی صفحهٔ چاپی ۸۷ — جمع با چوب‌خط پنج‌تایی — ۹ دسامبر ۲۰۲۶

- چهار Activity صفحهٔ ۸۷ در پیش‌نمایش هفت‌مرحله‌ای بومی قرار گرفتند: ۴+۵=۹، ۳+۴=۷، ۵+۲=۷ و ۳+۵=۸.
- در هر Activity دو گروه دیده می‌شوند، اما کودک فقط یک چوب‌خط مشترک برای مجموع می‌سازد؛ مدل بدون نماد پیش از عبارت + و = می‌آید.
- از DataGridBoard موجود با حالت‌های combined_tally_model و combined_tally_equation استفاده شده است.
- دست‌ورزی واقعی با مداد و مهره‌های دو رنگ برای مهارت NUM-007 از پاسخ دیجیتال جمع جداست؛ این مشاهده نه Attempt دارد و نه امتیاز دیجیتال.
- Route QA-only، سه تست Compose و Validator اختصاصی به مخزن و Contracts CI اضافه شدند. [Contracts #957](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48325118394) روی SHA 416bc10a905e442dd30023f3e2564f3370ec9bc5 **PASS** است؛ Android #957 هنوز در JUnit است.
- Source Trace صفحهٔ ۸۷ تصویری تأیید نشده و تأیید آموزگار ندارد؛ همهٔ Candidateها Draft می‌مانند. Pilot Pack v0.37، ۴۱ Activity، Progress و Room v5 بدون تغییرند.

---

## برش QA بومی صفحهٔ چاپی ۸۶ — جمع با دو دست — ۹ دسامبر ۲۰۲۶

- چهار تمرین ۲+۱، ۲+۳، ۴+۲ و ۵+۳ به مسیر هفت‌مرحله‌ای QA وصل شدند.
- مدل دو دست بدون نماد در مرحلهٔ دیداری نمایش داده می‌شود؛ + و = فقط در مرحلهٔ بعد معرفی می‌شوند.
- برد بومی FingerAdditionBoard بازاستفاده شده؛ دست‌ورزی واقعی پیش از ادامه تأیید می‌شود و Attempt نمی‌سازد.
- تست‌های Compose، خطای پاسخ، قفل Continue، دو سطح Hint، انتقال و Evidence را پوشش می‌دهند.
- [Contracts #957](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48325118394) برای HEAD جاری **PASS**؛ Android #957 هنوز در حال اجراست. Source Trace و تأیید آموزگار صفحهٔ ۸۶ باز مانده‌اند.

---

## پیش‌نمایش بومی QA صفحهٔ ۸۴ — ۹ دسامبر ۲۰۲۶

- دو هدف مستقل صفحهٔ چاپی ۸۴ اجرا شدند: مقایسهٔ ستون‌ها با تعداد مربع‌های هم‌اندازه (CMP-001) و اندازه‌گیری یک جسم با واحدهای غیرمعیار (MEA-002).
- هر هدف چهار Activity Candidate و هفت Stage دارد؛ دست‌ورزی بیرون اپ قبل از ادامه تأیید می‌شود و Attempt تولید نمی‌کند.
- در Stage زبان/قاعده، توضیح مفهومی قبل از تمرین دوم نمایش داده می‌شود. Hintها دو سطح دارند و پاسخ نادرست به‌تنهایی Stage را باز نمی‌کند.
- بردهای `NumberColumnsBoard` و `MeasureLengthBoard` موجود استفاده شدند؛ دو مسیر فقط QA هستند و به Home، Pilot Pack، Progress یا Room متصل نیستند.
- تست‌های Compose و Validator اختصاصی اضافه شدند. [Contracts #937](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48322228381) روی SHA `921093966a4ce8ef0ac529aca6f6aa72426ff04f` **PASS** است؛ Android #937 در JUnit PASS و در مرحلهٔ Lint در حال اجراست.
- صفحهٔ ۸۴ هنوز Draft است؛ بازبینی تصویری مستقیم PDF رسمی همین صفحه، آموزگار و QA نهایی دستگاه/RTL/TalkBack لازم است. هیچ Candidate وارد Runtime نشده است.
- Release فعال v0.37، ۷ درس/۴۱ Activity/۴۹ Stage، Progress و Room v5 بدون تغییرند. فقط `main`.

### اولویت بعدی — Section 13

1. **صفحات ۹۳–۹۸: تفریق با انگشت و داستان «بود، رفت، ماند».** ترتیب مدل فیزیکی، نماد منفی و شواهد سه‌مرحله‌ای را جدا نگه دار.
2. **تکمیل گیت‌های صفحه‌های ۸۴–۹۱.** بازبینی تصویری PDF رسمی چاپ ۱۴۰۵، تأیید آموزگار، QA نهایی RTL/TalkBack و نتیجهٔ Emulator را ثبت کن.
3. **ادامهٔ بخش‌های بعدی.** پیش از ساخت هر برش، صفحهٔ رسمی را تصویری بازبینی و Skill Trace را با نقشهٔ پایهٔ اول تطبیق بده.

صفحهٔ ۹۱ عمداً physical-only است؛ ساخت برد دیجیتال برای کشیدن خط با Tap ممنوع است. همهٔ برش‌های جدید تا بسته‌شدن Source Trace و تأیید آموزگار Draft باقی می‌مانند.

1. **صفحهٔ ۸۸: ده‌خانه‌ای و جمع تا ۱۰.** Candidate موجود را به برد بومی هفت‌مرحله‌ای متصل کن؛ مدل دیداری و عبارت نمادین را جدا نگه دار.
2. **صفحهٔ ۸۹: تقارن عمودی و جدول جادویی.** دو هدف/مهارت را مستقل نگه دار؛ پاسخ شبکه و قاعدهٔ تقارن نباید در یک Evidence ادغام شوند.
3. **صفحهٔ ۹۰: ترکیب‌های عددی و الگوی شبکهٔ سبز.** Candidateهای عددی/الگویی جدا و به ترتیب منبع ساخته شوند.

پیش از هر Release: PDF رسمی چاپ ۱۴۰۵ به‌صورت تصویری بازبینی شود، Source Trace هر Activity بسته شود و تأیید آموزگار و QA دستگاه/RTL/TalkBack ثبت شوند. تا آن زمان همهٔ برش‌های ۸۴، ۸۶ و ۸۷ Draft و QA-only می‌مانند.
---

## پیش‌نمایش QA صفحهٔ ۳۴: ساخت واحد تکرارشونده — ۹ دسامبر ۲۰۲۶

- Candidate موجود `g1-combine-remove-pattern-unit-review-a1` با PAT-001 و Source Trace صفحهٔ ۳۴ در یک مسیر QA بومی قابل اجرا شد؛ کودک واحد «برگ، برگ، ستاره» را از قطعه‌های جداگانه می‌سازد.
- راهنمای تصویری واحد تکرار پنهان است تا پاسخ لو نرود؛ undo و تلاش اصلاحی روی همان PatternConstructionBoard موجود پیاده‌سازی و با تست Compose پوشش داده شدند.
- مسیر فقط QA داخلی است؛ Candidate همچنان Draft و بیرون از StageMap/Review Deck/Pilot Pack باقی می‌ماند. قرارگیری در آموزش اصلی یا مرور اختیاری به بازبینی آموزگار نیاز دارد.
- هیچ Activity فعال، Progress، Release v0.37 یا Room v5 تغییر نکرده است. فقط `main`.

---

## پیش‌نمایش‌های QA بومی صفحات ۳۰ و ۳۳ بخش ۵ — ۹ دسامبر ۲۰۲۶

- صفحهٔ ۳۰: پیش‌نمایش QA از Candidate نخست ADD-001 ساخته شد؛ دو گروه ۲ و ۳ تایی با یک چوب‌خط مشترک برای مجموع. Board موجود `DataGridBoard` در حالت `combined_tally` بازاستفاده شده و تست Compose وجود کنترل مشترک و نبود کنترل‌های جداگانهٔ هر گروه را می‌سنجد.
- صفحهٔ ۳۳: پیش‌نمایش QA مستقل اکنون سه شکل قابل شمارش (دایره، مثلث، مربع) را واقعاً نشان می‌دهد؛ تست Compose نام‌های دسترس‌پذیر شکل‌ها را کنترل می‌کند. انتخاب هر انگشت، پاک‌شدن چوب‌خط قدیمی و بازنمایی مجموعهٔ خالی نیز حفظ شده‌اند.
- هر دو Route فقط داخلی/QA هستند؛ به Home، Pilot Pack، StageMap یا Review Deck متصل نشده‌اند و هیچ Skill Evidence، Attempt یا Progress ثبت نمی‌کنند.
- صفحهٔ ۳۰ با ADD-001 هم‌راستاست اما جایگاه مسیر اصلی/مرور به بازبینی آموزگار نیاز دارد. صفحهٔ ۳۳ نیز هنوز نیازمند تصمیم دربارهٔ Skill scope و جایگاه آموزشی است؛ هیچ Candidate رسمی جدیدی ایجاد نشده است.
- شکست قبلی Emulator از timeout ثابت ۱۲۰۰ ثانیه رخ داد و لاگ تا میانهٔ مجموعهٔ ۱۳۱ تست پیش رفت؛ خطای assertion مشخصی برای تست صفحهٔ ۳۳ در آن اجرا گزارش نشد. مهلت اجرای instrumentation به ۱۸۰۰ ثانیه و timeout خود Job به ۵۰ دقیقه افزایش یافت؛ نتیجهٔ اجرای جدید باید جداگانه تأیید شود.
- Pack فعال ۷ درس/۴۱ Activity/۴۹ Stage، Activityهای قدیمی، Progress، Release v0.37 و Room v5 بدون تغییرند. فقط `main`.

---

## Candidateهای صفحهٔ ۳۰: مجموع دو گروه با یک ردیف چوب‌خط — ۶ دسامبر ۲۰۲۶

- صفحهٔ چاپی ۳۰ می‌پرسد شکل‌های سمت چپ و راست با هم چندتا هستند و پاسخ باید با چوب‌خط نشان داده شود؛ پیش از فعالیت هم شمارش ملموس تا پنج پیشنهاد شده است.
- پنج Candidate مستقل برای جفت‌های ۲+۳، ۳+۲، ۱+۲، ۳+۲ و ۲+۲ ساخته شد؛ هر فعالیت دو گروه را نشان می‌دهد و فقط یک چوب‌خط برای مجموع می‌سازد.
- حالت جدید `data_grid / combined_tally` در Renderer، Schema، answer/structure validator، feedback و تست Compose/Unit افزوده شد؛ حالت‌های پیشین `tally` و `grid` حفظ شده‌اند.
- Candidateها با ADD-001 رسمی بخش ۵ هم‌راستا هستند، اما تا بازبینی آموزگار به StageMap/Review Deck وصل نشده‌اند و در Pilot Pack یا Evidence فعال نیستند.
- Activity فعال a7 همچنان فقط خواندن یک ردیف چوب‌خط است؛ Activity a6 نیز همان بازنمایی چهار انگشت قبلی است. تمرین صفحهٔ ۳۳ برای بستن انگشت و چوب‌خط باقی‌مانده هنوز شکاف جداگانه است.
- Pack، Progress، Release v0.37 و Room v5 بدون تغییرند. فقط `main`.

---

## Candidate ساخت واحد تکرار برای صفحهٔ ۳۴ بخش ۵ — ۶ دسامبر ۲۰۲۶

- صفحهٔ چاپی ۳۴ هم ادامهٔ ردیف‌های الگو و هم رسم بخش تکرارشونده در سمت راست را می‌خواهد؛ Activity فعال a4 فقط ادامهٔ ردیف را می‌سنجد.
- Candidate مستقل `g1-combine-remove-pattern-unit-review-a1` با Skill PAT-001 ساخته شد: سه قطعه به ترتیب در جایگاه‌ها چیده می‌شوند و جواب `leaf|leaf|star` است.
- Renderer با فیلد اختیاری `revealRepeatingUnit` به‌روز شد؛ برای Candidate جدید `false` است تا هایلایت/برچسب واحد پاسخ را لو ندهد؛ مقدار پیش‌فرض `true` برای Activityهای قبلی حفظ شده است.
- Candidate خارج از Pilot Pack و StageMap مانده و پیش از تعیین جایگاه اجباری یا مرور آن به بازبینی آموزگار نیاز دارد.
- تست‌های Unit، Compose، Validator و Page-level Source Trace، پنهان‌بودن پاسخ و عدم نشت Candidate را کنترل می‌کنند. فقط `main`.

---

## Candidateهای شمارش لبه و گوشه برای صفحهٔ ۳۵ بخش ۵ — ۶ دسامبر ۲۰۲۶

- صفحهٔ چاپی ۳۵ C105 تکلیف رسم با خط‌کش، برش با قیچی، رنگ‌کردن لبه‌ها و شمارش گوشه/لبه را دارد؛ راهنمای آموزگار می‌گوید نام شکل‌ها هدف این صفحه نیست.
- دو Candidate مستقل Draft ساخته شد: شمارش ۴ لبه با `shape_question / edges` و شمارش ۳ گوشه با `shape_question / corners`. پرسش‌ها نام شکل را نمی‌خواهند.
- Candidate دیجیتال فقط بخش شمارش دیداری را تمرین می‌دهد و جایگزین کار فیزیکی خط‌کش/قیچی نیست.
- GEO-002 در Skill Graph به Section 5 مرتبط است اما در فهرست رسمی Section 5 در Curriculum Map غایب است؛ Candidateها عمداً به StageMap و Review Deck متصل نشده‌اند و تا تصمیم Skill scope بدون Evidence باقی می‌مانند.
- حالت `edges` در Activity schema، Renderer، feedback، answer/structure validator، Draft persistence و تست‌های Android افزوده شد؛ حالت‌های قدیمی حفظ شده‌اند.
- Activity فعال a5 (ساخت مثلث با نقاط شبکه / GEO-003 و TOOL-002) تغییر نکرده؛ Pack، Progress، Release v0.37 و Room v5 بدون تغییرند. فقط `main`.

---

## بازطراحی Candidate شمارش میله‌ها و مرز NUM-003 در بخش ۳ — ۶ دسامبر ۲۰۲۶

- PDF مستقیم بازبینی شد: صفحهٔ چاپی ۱۸ (PDF فیزیکی ۲۵) شمارش چوب‌کبریت‌های سازندهٔ شکل را می‌خواهد؛ صفحهٔ ۲۳ (فیزیکی ۳۰، بخش ۴) شمارش میله‌ها را مطرح می‌کند و می‌گوید نیازی به واژه‌های «ضلع/رأس» نیست.
- Candidate مستقل `g1-number-build-001-a5-rods-review-a1` با Skill `GEO-002`، پاسخ سه و interaction تازهٔ `shape_question / rods` ساخته شد. متن کودک از واژهٔ «میله» استفاده می‌کند؛ Source Trace صفحات ۱۸ و ۲۳ مفهومی است، نه رونویسی.
- StageMap آینده a5 قدیمی را با Candidate تازه در Review Deck اختیاری جایگزین می‌کند؛ a5 فعال نسخهٔ v0.37 و Attemptهای قبلی حفظ می‌شوند.
- a1 با Skill `NUM-003` نیز از مسیر اجباری StageMap آینده به کارت مرور اختیاری منتقل می‌شود؛ این کار اختلاف Curriculum Map را خودکار اصلاح نمی‌کند.
- Renderer `rods` با تکیه بر ShapeFeatureHighlighter فعلی، Schema، answer/structure validator، feedback، ذخیرهٔ Draft، Android Compose و رگرسیون Unit پوشش داده شد.
- Page-level validator حفظ نسخهٔ قدیمی a1/a5، Skill grouping جدید، SourceTrace Candidate و پرهیز از «ضلع/رأس» در متن کودک را کنترل می‌کند.
- Pack فعال، ۷ درس، ۴۱ Activity، ۴۹ Stage، Release v0.37، Progress و Room v5 بدون تغییرند. فقط `main`.

---

## تکمیل Draft شاهد TOOL-001 برای بخش ۴ — ۶ دسامبر ۲۰۲۶

- Page Register صفحهٔ چاپی ۲۵ را بازنمایی مقدار با انگشت ثبت کرده؛ Curriculum Map بخش ۴ نیز TOOL-001 را در مهارت‌های منبع دارد، اما Pack فعال برای این بخش Activity شاهد TOOL-001 ندارد.
- Candidate مستقل `g1-shapes-data-001-tool-finger-a1` برای نمایش سه انگشت باز و خواندن مقدار سه ساخته شد؛ Source Trace آن هم‌راستایی مفهومی صفحهٔ ۲۵ را ثبت می‌کند، نه بازتولید تمرین کتاب.
- در StageMap آینده، Candidate به‌صورت کارت Review اختیاری وصل می‌شود؛ فقط Attempt این کارت می‌تواند شاهد مستقل TOOL-001 باشد. کارت دسته‌بندی a6 همچنان practice-only و بدون Skill Evidence است.
- Validator صفحه‌ای، Schema، مهارت، پاسخ، صفحهٔ ۲۵، جداسازی Evidence و عدم نشت Candidate به Pack فعال را کنترل می‌کند.
- هیچ Activity فعال، Pilot Skill، Progress، Release v0.37 یا Room v5 تغییر نکرده است. فقط `main`.

---

## ثبت‌نامه تصمیم مرز مهارت‌های بخش‌های ۳ و ۵ — ۶ دسامبر ۲۰۲۶

- ثبت‌نامهٔ تفصیلی در `docs/curriculum/reports/WORLD_1_SKILL_SCOPE_DECISION_REGISTER_V0.1_FA.md` ایجاد شد؛ تفاوت میان نگاشت منبع بخش، Skill واقعی Activity، Source Trace و StageMap Draft را برای درس‌های ساخت مقدار پنج و ترکیب/برداشتن جدا می‌کند.
- خط مبنا با Curriculum Map، Skill Graph، Pilot Pack، CSV ردیابی ۴۱ Activity و Page Register تطبیق داده شد. هیچ Skill ID، Activity ID یا Progress جابه‌جا نشده است.
- یک ناسازگاری مستندی قطعی اصلاح شد: توضیح a6 درس بخش ۳ در README با payload واقعی (DataGrid / DAT-002 / ردیف دانه‌ها) همگام شد.
- یادداشت قدیمی «PDF در دسترس نبود» در Candidateهای SUB-001 بخش ۵، با وضعیت جدید Source Register و مشاهدهٔ صفحات ۲۹–۳۵ جایگزین شد؛ سه Candidate همچنان محتوای اصیل، فقط صفحهٔ ۳۱، بدون نماد تفریق و Draft هستند.
- تصمیم‌های S3-MAP-01، a1 تا a7 و S5-MAP-01، a5 تا a8 باز و `review_required_not_approved` باقی می‌مانند؛ هیچ نگاشت رسمی یا Skill Graph بدون تأیید آموزگار تغییر نمی‌کند.
- **شاخهٔ اجرا فقط `main` است.** Pack `world-1-0.37.0-draft-001`، ۷ درس، ۴۱ Activity، ۴۹ Stage، Progress و Room v5 دست‌نخورده‌اند.

---

## اصلاح Source Trace Candidate ساخت الگو در بخش ۱ — ۶ دسامبر ۲۰۲۶

- Page Register صفحات چاپی ۴ و ۵ (PDF فیزیکی ۱۱ و ۱۲) را به‌ترتیب برای ادامهٔ الگوی شکل‌ها و انتخاب/ادامهٔ دستهٔ دارای الگو ثبت می‌کند.
- Source Trace Candidate مستقل `g1-pattern-build-foundation-a1` و StageMap پیشنهاد Release از بازهٔ قدیمی ۳/۷ به صفحات دقیق‌تر ۴/۵ اصلاح شدند؛ خودِ واحد «برگ، ستاره» و تعامل چیدن چهار جایگاه محتوای اصیل محصول است، نه بازتولید تکلیف کتاب.
- Validator اکنون Source Trace صفحه‌ای، واحد تکرار، دو چرخهٔ پاسخ، گزینهٔ مزاحم، هفت Stage، حفظ Activity قدیمی a2 و جدابودن Candidate از Pack فعال را کنترل می‌کند.
- Candidate فقط Draft است؛ Pilot Pack 0.37، پنج Activity الگو، Progress و Room v5 تغییر نکردند. تأیید آموزگار و QA دستگاهی همچنان بازند.

---

## شروع پیاده‌سازی محتوای تقارن پایه اول — ۶ دسامبر ۲۰۲۶

- زیرساخت فنی `symmetry_complete` / `SymmetryBoard` موجود در `main` بازاستفاده شد؛ Renderer جدید یا تغییر Room لازم نشد.
- درس Draft مستقل `g1-world2-symmetry-001` برای Skill `MA-G1-GEO-004` ساخته شد: چهار Activity در بازنمایی دیداری، زبان ریاضی، تمرین هدایت‌شده و انتقال.
- هر چهار Activity فقط به صفحهٔ چاپی ۴۲ بخش ۶ ارجاع دارند؛ شبکه و مثال‌ها محتوای اصیل محصول‌اند.
- StageMap هفت‌مرحله‌ای و Validator اختصاصی به Contracts CI افزوده شدند؛ ممیزی World 2 از ۱۲/۵۵ به ۱۳/۵۹ Draft رسید.
- خطای کامپایل Unit Test فعلی از Import جاافتادهٔ `assertEquals` بود و در همین برش اصلاح شد؛ نتیجهٔ CI روی SHA جدید باید جداگانه تأیید شود.
- Candidateها خارج از Pilot Pack هستند؛ Release 0.37، ۴۱ Activity فعال، Progress و Room v5 تغییر نکرده‌اند.
- Gateهای باز: بازبینی آموزگار، QA واقعی TalkBack/RTL/اندازهٔ شبکه/Reduce Motion، و تصمیم مستقل Release. هیچ محتوایی تأیید یا Released نشده است.

---

## تکمیل Source Trace بخش ۶ — ۶ دسامبر ۲۰۲۶

- PDF رسمی C105 صفحات چاپی ۳۶–۴۲ (فیزیکی ۴۳–۴۹) بصری بررسی شد؛ گزارش صفحه‌به‌صفحه ایجاد شد.
- Candidateهای ترکیب: a1/a3/a4 ← صفحهٔ ۳۷؛ a2 داستان تصویری ← صفحهٔ ۴۱.
- Candidateهای برداشتن: a1–a4 ← صفحات ۳۸ و ۴۰؛ نتیجهٔ صفر در a4 بسط محصولی است، نه ادعای آموزش صریح صفر در این صفحات.
- Candidateهای الگو: a1–a5 ← صفحهٔ ۳۹؛ مثال‌ها و توالی‌ها محتوای اصیل محصول‌اند.
- صفحهٔ ۴۲ به‌عنوان شکاف طراحی مستقل GEO-004/تقارن/شابلون ثبت شد؛ اندازه‌گیری تا تعیین Skill معتبر متوقف می‌ماند.
- دو Validator اختصاصی اکنون صفحهٔ واقعی هر Candidate و تفکیک محتوای تألیفی از هم‌راستایی مفهومی را کنترل می‌کنند.
- همهٔ Candidateها Draft؛ Pack v0.37، ۷ درس، ۴۱ Activity، Session/Progress و Room v5 دست‌نخورده.

---

## به‌روزرسانی ممیزی درس ساخت مقدار پنج — ۶ دسامبر ۲۰۲۶

- PDF رسمی C105 چاپ شانزدهم ۱۴۰۵ موجود و صفحات چاپی ۱۵–۲۱ بصری بررسی شده‌اند؛ راهنمای معلم هنوز ثبت نشده است.
- مسیر اصلی StageMap موجود، NUM-003 و NUM-007 را هدف اصلی و TOOL-001 را مهارت پشتیبان نگه می‌دارد؛ هندسه و داده در کارت‌های مرور اختیاری باقی می‌مانند.
- a1 و a5 به دلیل Skill Scope/توالی نیازمند داوری‌اند؛ a6 در Pack فعال DataGrid / DAT-002 برای خواندن ردیف دانه‌هاست و به صفحهٔ ۲۱ هم‌راستایی مفهومی دارد. این تکلیف داده‌ای محتوای اصیل محصول است و نباید به‌عنوان رونویسی مستقیم تمرین کتاب معرفی شود.
- این به‌روزرسانی فقط مستندات و Source Note را اصلاح می‌کند؛ Pack فعال، ۴۱ Activity و Room v5 بدون تغییرند.

---

## ممیزی تک‌به‌تک ۴۱ Activity جهان اول — ۶ دسامبر ۲۰۲۶

- فایل GRADE1_ACTIVITY_SOURCE_TRACE_REVIEW_V0.1.csv برای همهٔ Activityهای Pack فعال ساخته شد؛ سؤال، پاسخ، تعامل واقعی، صفحهٔ فعلی، صفحهٔ پیشنهادی و تصمیم باز ثبت شده‌اند.
- موارد نمادمحور زودهنگام، اختلاف Skill scope و Evidence داده/ساخت شکل جداگانه علامت‌گذاری شده‌اند.
- شکست Contracts در اجرای قبلی از KeyError مربوط به runtimeStageId مرحلهٔ language_symbol بود؛ شناسهٔ پایدار به StageMap برگشت.
- Validator جدید، ۳۵ صفحه، ۴۱ Activity، شناسه‌های پایدار StageMap و حفاظت از Pack فعال را کنترل می‌کند.
- Pack 0.37، ۴۱ Activity و Room v5 تغییر نکرده‌اند.

### مرحلهٔ بعد
1. اصلاح Activityهای پرریسک در Candidate/Release Draft بدون تغییر Pack فعال.
2. بازبینی پاسخ‌ها و Evidence در DAT-002 و ساخت شکل.
3. داوری نمادهای = و + با توالی رسمی کتاب.
4. پس از تأیید آموزشی، تست Compose، RTL، TalkBack، صوت و Resume.

---

## تثبیت منبع C105 و شروع تکمیل مرحله‌های آموزشی پایه اول — ۶ دسامبر ۲۰۲۶

**شاخهٔ اجرا: فقط main.** برای این مسیر شاخه یا PR جدید ساخته نمی‌شود.

- PDF اصلی C105، چاپ شانزدهم ۱۴۰۵، در Library پیدا شد؛ SHA-256: 16e8b9fb0fa7d9ccf461aadc4b14963e8ef1a20c1f8596222675a6ab56c6d2f3.
- نگاشت صفحات چاپی ۱–۱۷۵ به PDF فیزیکی ۸–۱۸۲ ثبت شد.
- مرجع Markdown پنج‌جهانی/۲۵بخشی و Crosswalk ۳۰۹ رابطه‌ای Section–Skill ثبت می‌شوند.
- Candidate انتقال مستقل CNT-002 و StageMap V0.3 به درس شمارش افزوده می‌شوند؛ دو Attempt انتقال مستقل می‌مانند.
- Candidate و StageMap جدید Draft-only هستند؛ Pack فعال، ۴۱ Activity، ۴۹ Stage، Release 0.37 و Room v5 دست‌نخورده می‌مانند.

### اولویت‌های باز
| اولویت | کار | شرط بستن |
|---|---|---|
| P0 | Source Trace دقیق Activityهای بخش‌های ۱ تا ۵ | صفحهٔ چاپی دقیق، شاهد واقعی، Skill و دلیل نگاشت |
| P0 | داوری اختلاف‌های بخش‌های ۳ و ۵ | بررسی PDF و تصمیم مستند؛ بدون حذف خودکار Skill |
| P1 | پذیرش آموزشی برش شمارش | تأیید آموزگار برای تفکیک CNT-001/002/003 |
| P1 | تکمیل توالی SUB-001 | تجربهٔ عینی و تمرین هدایت‌شده پیش از انتقال |
| P1 | مرزبندی درس‌های تلفیقی World 1 | Evidence فقط برای Skillهای واقعاً سنجیده‌شده |
| P1 | چرخهٔ CNT-006/NUM-008 | تصمیم متخصص؛ هیچ یال خودکار حذف نشود |
| P2 | Release آینده | تست دستگاه، RTL/TalkBack، Draft/Resume و سازگاری Progress |

---


## تطبیق مستقل Source Skill ↔ Pilot Evidence — ۵ دسامبر ۲۰۲۶

گزارش تشخیصی جدید: `docs/curriculum/reports/WORLD_1_SECTION_SKILL_RECONCILIATION_V0.1_FA.md`.

- اجتماع Skillهای واقعی Activityهای فهرست‌شده در هر بخش با `pilotSkillIds` همان بخش برابر است؛ اختلاف محاسبه‌ای در aggregation مشاهده نشد.
- مقایسهٔ `skillIds` منبع با `pilotSkillIds` در بخش‌های ۱ تا ۵، ۱۸ اختلاف متقارن نشان می‌دهد: ۱۰ Skill فقط در منبع و ۸ Skill فقط در شواهد Pilot.
- ۱۲ مورد از این اختلاف‌ها در بخش‌های ۳ و ۵ متمرکز است. این شمارش، مستقل از ۱۶ مورد ممیز Source-section قبلی است و به دلیل تفاوت معیارها جایگزین آن نمی‌شود.
- موارد نامزد نگاشت نادرست، شکاف شاهد محلی و مهارت میان‌بخشی در گزارش تفکیک شده‌اند؛ هیچ Skill/Activity یا ترتیب Progress تغییر نکرده است.
- اصلاح نگاشت منوط به PDF چاپ جاری، راهنمای معلم و تأیید آموزگار است؛ هر جابه‌جایی Activity نیازمند Content Release و طرح سازگاری Resume خواهد بود.

## آزمون Compose اختصاصی ساخت الگوی سه‌عضوی — ۵ دسامبر ۲۰۲۶

**HEAD کد/تست:** `2664800b1e861a5168cb9218b374090c5d4eb6df`.

- تست `activityPromptRendererRoutesAuthoredPatternConstructionToOrderedBoard` از الگوی سادهٔ چهارجایگاهی به همان الگوی سه‌عضوی World 2 تغییر کرد: شش جایگاه، دو چرخهٔ «برگ، قلب، قلب»، شش انتخاب متوالی از قطعه‌های تکراری و یک Distractor.
- این تست مسیر واقعی `ActivityPromptRenderer` تا `PatternConstructionBoard` را بررسی می‌کند و انتظار پاسخ رشتهٔ کامل را می‌سنجد.
- [Contracts #47446668517](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446668517): **PASS**.
- [Android #47446668482](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446668482): job اصلی Android شامل JUnit، Lint، compile tests، Build و APKها **PASS**؛ Room/Compose/Accessibility instrumentation روی Emulator در حال اجراست.
- [Android #47446247955](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446247955) روی `377f4be`: job اصلی Android **PASS**؛ Emulator instrumentation هنوز در حال اجراست.

**گیت باز:** نتیجهٔ نهایی Emulator برای تست لمس پنل بازخورد، reset راهبرد هنگام تغییر Activity و ساخت شش‌جایگاهی الگو.

## ساخت فعال الگوی تکراری در تمرین هدایت‌شدهٔ World 2 — ۵ دسامبر ۲۰۲۶

**HEAD کد/محتوا:** `377f4be38ed30e969ec776d4d337c7af876a92d7`.

- در Candidate `g1-world2-repeat-pattern-001-a4`، تمرین هدایت‌شده از انتخاب عضو بعدی به ساخت واقعی توالی ارتقا یافت: کودک واحد «برگ، قلب، قلب» را دو بار در شش جایگاه می‌چیند؛ هفت قطعه شامل یک گزینهٔ مزاحم ارائه می‌شود.
- Renderer موجود `continue_pattern` در حالت `constructionLength`/`constructionTiles` استفاده می‌شود؛ نوع پاسخ رشتهٔ کامل و مرتب‌شده است. Activity ID، Skill ID، ترتیب و Stage انتقال تغییر نکردند.
- Stage Map و `LESSON_DESIGN_SPEC` با PatternConstructionBoard، تجربهٔ ساخت، بازخورد، Hint، شواهد، متن صوتی و دسترس‌پذیری همگام شدند.
- Validator اختصاصی Section 6 اکنون دو حالت پاسخ را تفکیک می‌کند: انتخاب عضو بعدی در برابر ساخت کل توالی؛ تعداد قطعه‌ها، واحد تکرار، توالی پاسخ و موجودی قطعه‌ها را بررسی می‌کند.
- [Contracts #47446038182](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446038182) روی `6f0c38f`: **PASS**؛ validator ساخت توالی را گذراند.
- [Contracts #47446093624](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446093624) روی `024be73`: **PASS**؛ مستند طراحی نیز همگام است.
- [Contracts #47446247946](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446247946) روی `377f4be`: **PASS**؛ اصلاح تست Compose و کنترل‌های محتوا تأیید شد.
- [Android #47446247955](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47446247955) روی `377f4be`: در حال اجرا؛ JUnit و Lint در آخرین بررسی عبور کرده‌اند و مرحلهٔ ساخت APK/Emulator هنوز نتیجهٔ نهایی ندارد.

**گیت‌های باز:** اجرای کامل Emulator برای تست لمس «روش پیشنهادی» و تست جدید بسته‌شدن راهبرد با Activity جدید؛ بازبینی آموزگار/منبع رسمی؛ ارزیابی اینکه ساخت شش‌جایگاهی برای سن کودک مناسب است. هیچ Candidate وارد Runtime نشده است.

## تکمیل ممیزی Candidateهای World 2 و اصلاح گیت دسترس‌پذیری — ۵ دسامبر ۲۰۲۶

**HEAD جاری:** `963c9437daee75726d08d4260ff5f27f6ca4421b` روی `main`.

- دامنهٔ ممیز روشن شد: ۱۲ درس فعال Draft شامل ۵۵ Candidate و ۸۴ Stage وجود دارد؛ یک برش قدیمی‌تر با شناسهٔ `g1-world2-combine-remove-001` نیز ۵ Candidate تاریخی دارد، اما وضعیت Candidate آن `superseded` است و نباید با Draftهای فعال جمع زده شود.
- ممیز `scripts/audit_world2_stage_quality.py` اکنون برش superseded را جداگانه از نظر schema، Source Trace، اتصال پنج Activity به Stageها و عدم نشت ID به Runtime/فعال‌های Draft کنترل می‌کند. شمارش فعال همان ۱۲ درس/۵۵ فعالیت باقی مانده است.
- پنج درس ترکیب، برداشتن، ساخت پنج، صفر و ساخت شش/هفت اکنون Hint دوم، بازخورد نادرست و توضیح متمایز و متناسب با تکلیف هر Activity دارند؛ کنترل رگرسیون این یکتایی را بررسی می‌کند.
- دستور کودک و سؤال واقعی Renderer در Candidateهای ترکیب، ترکیب/برداشتن و الگو هم‌راستا شدند؛ کنترل عمومی این هم‌راستایی برای تمام ۱۲ درس فعال اجرا می‌شود.
- کنترل «روش پیشنهادی» اکنون با تغییر محتوای بازخورد Activity جدید به حالت بسته برمی‌گردد؛ تست Compose برای این رفتار اضافه شده و تست لمس قبلی از helper استاندارد `click()` استفاده می‌کند.
- [Contracts #47445207080](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47445207080) روی `963c943`: **PASS**؛ گیت جدید تفکیک Candidate superseded از ۱۲ درس فعال را گذراند.
- [Android #47445207086](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47445207086) روی `963c943`: در حال اجرا؛ JUnit در آخرین بررسی در حال اجرا بود.
- [Android #47444162071](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47444162071) روی `70e2f78`: Build موفق و Emulator instrumentation در حال اجراست؛ هنوز نتیجهٔ تست لمس را نداریم.

**گیت‌های باز:** تکمیل Emulator برای آخرین HEAD؛ بررسی آموزگار و منبع رسمی چاپ جاری؛ بازبینی مستقل اینکه محتوای ترکیب/برداشتن و الگو از نظر بار شناختی و توالی آموزشی مناسب است. هیچ Candidate وارد Runtime نشده است.


## گسترش ممیزی تنوع اهداف در تمام Candidateهای World 2 — ۵ دسامبر ۲۰۲۶

**Commit:** `faa050f1ddbf14d45d7067da0b33e1d9e2d14f5c`.

- Objectiveهای تکراری در چهار درس `g1-world2-combine-001`، `g1-world2-remove-001`، `g1-world2-number-five-001` و `g1-world2-number-six-seven-001` به هدف‌های دقیق‌تر و متناسب با شواهد هر Activity تبدیل شدند.
- در هر چهار درس، تعدادها، interaction، Answer Key، Skill ID، Activity ID و Stage mapping دست‌نخورده باقی ماندند؛ فقط متن Objective دقیق‌تر شد.
- ممیز `audit_world2_stage_quality.py` اکنون برای تمام ۱۲ درس Draft، تکرار عین Objective یا Instruction بین Candidateها را رد می‌کند؛ کنترل اختصاصی دو درس مقایسه نیز تنوع Hint و تطابق سؤال Renderer با دستور کودک را بررسی می‌کند.
- Contracts روی commit `faa050f` در [Run #47431008528](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47431008528) **PASS** شد؛ از جمله مرحلهٔ ممیزی pedagogical specificity برای هر ۱۲ درس.
- Android روی [Run #47431008426](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47431008426) در حال اجراست؛ JUnit در آخرین بررسی در حال اجرا بود. Build/Instrumentation این HEAD هنوز نتیجهٔ نهایی ندارد.

**قید انتشار:** هیچ‌یک از ۵۵ Candidate به Runtime فعال اضافه نشده‌اند؛ ۴۱ Activity canonical، ترتیب آن‌ها، Content Release و Room v5 حفظ شده‌اند. Draft بودن به معنی پذیرش آموزشی نیست.


## پیگیری اجرای محتوای مقایسه‌ای World 2 — ۵ دسامبر ۲۰۲۶

**آخرین تغییرات کاندیدای تألیف:** `ccb07f02113cf9b47a9ec5c67c07d8e01599a809` و کنترل رگرسیون کیفیت در `495f0e4c1b3808924da51eca712eb2861fd7fda0`.

- در درس `g1-world2-compare-six-seven-001` پنج فعالیت از تکرار یک دستور/هدف یکسان خارج شدند: تناظر یک‌به‌یک، کنترل سوگیری جایگاه، پیوند نام عددها، بررسی با شمارش و انتقال به داستان وسایل اردو.
- در درس `g1-world2-length-compare-001` پنج فعالیت به شواهد متمایزتر تقسیم شدند: مقایسهٔ انتهاها، جابه‌جایی جایگاه، تشخیص برابری، تمرین هدایت‌شده و انتقال زمینه‌ای.
- Hint، Feedback و Explanation هر فعالیت با همان تعامل و پاسخ مورد انتظار هماهنگ شدند؛ داده‌های عددی و پاسخ‌های Renderer تغییر نکردند.
- در `scripts/audit_world2_stage_quality.py` کنترل رگرسیون اضافه شد تا تکرار عین دستور، هدف و Hint در این دو درس یا ناهماهنگی متن سؤال Renderer با دستور کودک را رد کند.
- این تغییرات فقط در Candidateهای Draft هستند؛ هیچ Activity به Runtime v0.37 منتقل نشده و شناسه‌ها، ترتیب ۴۱ Activity فعال، Progress، Release و Room v5 دست‌نخورده‌اند.

**شواهد CI:**
- [Contracts #47430539823 روی ccb07f0](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47430539823): **PASS**؛ اعتبارسنجی World 2 Sections 8–10 و ممیزی ۱۲ درس در این اجرا موفق شد.
- [Android #47430539996 روی ccb07f0](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47430539996): در حال اجرا؛ Android Lint در آخرین بررسی در حال اجرا بود.
- [Contracts #47430656036 روی 495f0e4](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47430656036) و [Android #47430656057](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47430656057): در حال اجرا؛ این دو اجرا کنترل جدید رگرسیون کیفیت را نیز شامل می‌شوند.
- [Android #47426922400 روی 340d156](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47426922400): Build/JUnit/Lint/APK موفق؛ Room/Compose/Accessibility instrumentation هنوز در حال اجراست و نتیجهٔ نهایی ندارد.

**گام بعدی:** پس از نتیجهٔ کنترل جدید، همین الگوی ممیزی تنوع هدف/تعامل/بازخورد برای سایر ۱۰ درس Draft اعمال شود؛ سپس بهبودهای قابل‌اثبات وارد نسخهٔ Draft تجمیعی شوند، نه Release فعال.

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

ممیزی تشخیصی فعال World 1 در اجرای Contracts روی commit `a604470`، ۱۲ یافته (۹ high_review، ۳ review)، صفر خطای Trace ساختاری در ممیز هم‌ترازی و یک چرخهٔ Skill Graph گزارش می‌کند. ممیز مستقل Source-section نیز ۱۶ اختلاف ردیابی Skill/Section را در بخش‌های ۳ و ۵ ثبت کرده است؛ این اختلاف‌ها بدون تطبیق منبع رسمی و نظر متخصص خودکار اصلاح نمی‌شوند. هیچ‌یک از این خروجی‌ها به‌تنهایی اثبات خطای آموزشی نیستند و محتوا Draft باقی می‌ماند.

SHA آخرین کدِ مبنای این ممیزی: `0d546a3802e017f36aae7ca09873ddce6401f338`  
شاخهٔ هدف: `main`

این سند مرجع اولویت و ترتیب اجرای کارهای باز است. هدف، زیادکردن قابلیت‌ها نیست؛ هدف، بستن گیت‌ها، رفع بدهی فنیِ قابل‌اندازه‌گیری و تکمیل محتوای قابل‌تأیید است.

## وضعیت اجرای اولویت‌های باز — ۴ دسامبر ۲۰۲۶، پیگیری بعدازظهر

مبنای آخرین بازبینی محتوا: `c8501815a0fee72195b5cf7bb75d1e9111f8d488` روی `main`.

| مورد | کار انجام‌شده در این برش | وضعیت واقعی / گیت باقی‌مانده |
|---|---|---|
| مرزبندی `g1-number-build-001` | هدف اصلی ساخت پنج از تمرین‌های مکمل هندسه و داده در متن درس و دو Stage چندفعالیتی جدا شد. | اصلاح متن و گام‌ها انجام شد؛ تصمیم ساختاری و تأیید منبع/آموزگار باز است. |
| `g1-compare-sets-001` | دستور و Stage با گردش واقعی PairingBoard (انتخاب از گروه اول، جفت در گروه دوم، ثبت مقایسه) هماهنگ شد؛ DataGrid به‌عنوان تمرین مکمل DAT-002 معرفی شد. | اصلاح متن و validator انجام شد؛ بازبینی تلفیق CNT/DAT و منبع/آموزگار باز است. |
| `g1-combine-remove-001` | سه Candidate آموزش/تمرین/انتقال SUB-001 وجود دارد؛ StageMap پیشنهادی انتقال را به یک Activity SUB محدود و PAT/GEO/DAT را از آن جدا می‌کند. | Design Draft خارج از Runtime؛ Release مستقل بعد از ۰٫۳۸، تأیید آموزگار و آزمون Progress لازم است. |
| دست‌ورزی `g1-pattern-001` | Candidate ساخت قطعه‌ای و StageMap هفت‌مرحله‌ای ساخته شده؛ `tapOrderMatters=true` و جایگزینی a2 فقط برای Release آینده تعریف شده است. | Draft خارج از Pack؛ آزمون Emulator روی Candidate، بازبینی آموزگار و تطبیق PDF رسمی باقی است. |
| دست‌ورزی Story Choice | Candidate با جابه‌جایی واقعی دو گروه و سپس انتخاب مدل داستانی آماده و تست Compose آن به سورس افزوده شده است. | Draft خارج از Pack؛ اجرای موفق Emulator و تأیید آموزشی لازم است. |
| `g1-shapes-data-001` | تکمیل همهٔ ردیف‌های چوب‌خط پیش از ثبت پاسخ و سپس دسته‌بندی مستقل سه شیء در متن، Hint، Feedback و validator روشن شد. | اصلاح محتوایی و گیت ایستا انجام شد؛ مشاهدهٔ آموزگار/کودک لازم است. |
| چرخهٔ `CNT-006 ↔ NUM-008` | هیچ یالی خودکار حذف نشده است. | نیازمند تصمیم متخصص برنامه‌درسی؛ باز است. |
| Source Trace و پذیرش آموزشی | هیچ PDF ناسازگار ثالث مبنای تأیید قرار نگرفت. | PDF رسمی چاپ جاری/راهنمای معلم و بازبینی آموزگار هنوز دریافت/تکمیل نشده‌اند؛ کل World 1 Draft می‌ماند. |

**قید انتشار:** شناسه و ترتیب canonical نسخهٔ فعال ۰٫۳۷ (۴۱ Activity / ۴۹ Stage)، هویت Release و Room v5 حفظ شده‌اند. StageMapها و Candidateهای جدید، Design Draft هستند و به Pack/Runtime فعال اضافه نشده‌اند.

**تفسیر ممیزی:** Contracts روی آخرین کد محتوایی `c850181` موفق است، اما ممیزی تشخیصی فعال World 1 هنوز ۱۲ یافته (۹ high-review و ۳ review)، صفر خطای Trace ساختاری و یک چرخهٔ Skill Graph گزارش می‌کند. این اعداد وضعیت Runtime فعال‌اند؛ Candidateهای خارج از Pack آن‌ها را به‌صورت صوری حذف نمی‌کنند.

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

- آخرین SHA کدِ ممیزی‌شده: `0d546a3802e017f36aae7ca09873ddce6401f338` روی `main`.
- [Contracts — Run #47266482587](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47266482587) روی کد `ddf613ec`: **PASS**؛ کنترل عمومی پاسخ‌ها، Skill Union، دارایی‌های Renderer و تمام گیت‌های قبلی موفق شدند.
- [Android — Run #47266482624](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47266482624) روی کد `ddf613ec`: JUnit و Lint **PASS**؛ Assemble در آخرین بررسی در حال اجرا بود.
- [Android — Run #47265568586](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47265568586) روی کد `d1a07edb`: Android Build، JUnit و Lint **PASS**؛ Room/Compose/Accessibility instrumentation روی Emulator در حال اجراست.
- منبع ثالث دانشچی به‌دلیل تناقض فرادادهٔ صفحه (۱۴۰۵) با PDF پیوست (۱۳۹۵) رد شد؛ هیچ Source Trace چاپ جاری بر اساس آن تأیید نمی‌شود.
- PASS قراردادها به معنی تأیید آموزشی نیست؛ World 1 همچنان Draft است.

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

## پیشرفت StageMapهای World 1 — 2026-12-05

چهار شکاف ساختاری PA-01، PA-02، PA-03 و PA-07 اکنون StageMapهای هفت‌مرحله‌ای و Draft قابل‌اعتبارسنجی دارند:

| یافته | طراحی تکمیل‌شده در Draft | گیت باز |
|---|---|---|
| PA-01 — ساخت پنج | تفکیک NUM-003/NUM-007/TOOL-001 از مرور اختیاری GEO/DAT | PDF/راهنمای معلم، آموزگار، UX مرور اختیاری و حفظ cursor در Release آینده |
| PA-02 — ترکیب/برداشتن | آموزش عینی و هدایت‌شدهٔ SUB-001 پیش از انتقال؛ PAT/GEO/DAT در مرور مستقل | بررسی renderer و تعامل واقعی، منبع/آموزگار، پذیرش Candidate و سازگاری Release |
| PA-03 — مقایسهٔ مجموعه‌ها | CNT-005 مسیر اصلی؛ DataGrid/DAT-002 مرور اختیاری مستقل | پذیرش آموزشی، UX مرور و سیاست حفظ Session/Progress |
| PA-07 — شکل‌ها و داده | ترتیب دو Activity مستقل DAT-001، Attempt/Feedback جدا و انتقال DAT-002 | بازبینی آموزگار، آزمون صفحه/دسترس‌پذیری و تأیید منبع |

scripts/validate_lesson_stage_maps.py اکنون Stage/Activity/Skill را هم برای Pilot Pack و هم Candidateهای مجزا بررسی می‌کند. Contracts روی HEAD defd16c، هر پنج StageMap را PASS کرده است.

**وضعیت موارد:** این پیشرفت به معنی بستن PAها یا تأیید آموزشی نیست. همهٔ نقشه‌ها فقط Design Draft خارج از Runtime هستند. P0 منبع و آموزگار، Emulator/TalkBack، و طراحی مهاجرت/Resume برای Release بعدی همچنان باز می‌مانند. Release v0.37، پیشوند ۴۱ Activity، Sessionها، Attemptها و Room v5 بدون تغییرند.

## تکمیل گیت‌های ساخت و دسترس‌پذیری — 2026-12-05

- تست Emulator کنترل پنل بازخورد در 65895591 **97/97 PASS** شد؛ بازشدن راهنمای پیشنهادی و collapse با ورود feedback فعالیت جدید هر دو اجرا و تأیید شدند.
- توالی دو Activity مستقل DAT-001 در shapes/data اکنون در Schema/Validator محدود به mode مشخص است؛ Stage sequence باید دقیقاً با Activity order برابر و `eachRequiresSeparateAttempt=true` باشد. این شرط به توالی‌های تکراری الگو تعمیم داده نمی‌شود.
- تست ساخت قطعه‌ای الگو در Compose از حالت تابع بدون annotation به تست اجرایی تبدیل شد (`@Test` در 8e02db49). گیت تازه‌اش شامل ساخت چهار slot، Undo، semantics و submit است؛ اجرای Android/Emulator این نسخه باز است.
- Contracts روی e275d9b و 8e02db49 PASS؛ Android build روی e275d9b و 8e02db49 PASS؛ instrumentation نسخهٔ e275/defd هنوز در حال اجراست.

**گیت‌های باز:** اجرای تست تازهٔ PatternConstructionBoard، Emulator run روی SHA نهایی، TalkBack/device QA، تأیید PDF رسمی چاپ جاری و آموزگار، و سازگاری Resume در Release آینده. StageMapها هنوز Draft هستند و PA-04/05/07 تأیید آموزشی نهایی ندارند.
## StageMap الگو و اجرای تازهٔ Emulator — 2026-12-05

- StageMap الگو به activityRoles/skillGrouping مجهز شد و تمام فعالیت‌های مسیر با Activity Catalog تطبیق داده شدند؛ Contracts #47516606304 PASS.
- Android main job روی 826cfdd5 PASS؛ Emulator job 145663869873 در حال اجراست. تست فعال‌شدهٔ PatternConstructionBoard تا پایان همان job باز می‌ماند.
- PASS قبلی 97/97 برای feedback accessibility روی 65895591 ثبت شده و به SHAهای بعدی تعمیم داده نمی‌شود.

## وضعیت اجرایی — ۸ دسامبر ۲۰۲۶

- World2: ۱۸ درس / ۸۲ Candidate / ۱۲۶ Stage؛ Renderer اندازه‌گیری واحدمحور و Draftهای صفحات چاپی ۵۵، ۶۶ و ۶۸ ثبت شده‌اند.
- World3: نقشه و Source Review بخش‌های ۱۱ تا ۱۵؛ دو برش Draft در Section11 (برابری/نماد مساوی، عدد ۸ با ۵+۳) با ۹ Activity و ۱۴ Stage.
- گیت بعدی: بازبینی تصویری و آموزگار صفحات ۷۶–۱۰۵؛ سپس تکمیل محتوای صفحه‌محور Section11 و ورود کنترل‌شده به Section12. برای Section12، < نباید پیش از مرحلهٔ صفحهٔ ۸۲ وارد شود.
- Android CI کد برابری: JUnit موفق؛ Lint و تکمیل APK/Emulator در آخرین poll هنوز در حال اجراست.
- Active Runtime و Room v5 ثابت‌اند؛ Draftهای World2/World3 همچنان خارج از Pilot Pack هستند.

## بازبینی تکمیلی Section 11 — 2026-12-08

سه برش Draft این بخش اکنون ثبت شده‌اند: برابری/نماد مساوی (۵ Activity)، ساخت عدد ۸ با ۵+۳ (۴ Activity) و ثبت داده با چوب‌خط (۴ Activity). مجموع ۳ درس، ۱۳ Activity Candidate و ۲۱ Stage است.
- ساخت ۵+۳ به‌طور صریح مهارت پشتیبان NUM-007 را هم پوشش می‌دهد.
- جدول چوب‌خط مهارت DAT-001 و خواندن ردیف/جدول DAT-002 را پوشش می‌دهد.
- صفحهٔ ۷۷ به GEO-003 نگاشت شده، اما تمرین ترسیم با خط‌کش فعلاً فقط در Hands-on فیزیکی باقی می‌ماند؛ هیچ Renderer ترسیم دیجیتال موجود را به‌اشتباه معادل آن قرار نداده‌ایم.
- همهٔ Candidateها Draft-only هستند و Pilot Pack فعال تغییری نکرده است.

### گام بعدی تولید
پس از تأیید آموزگار و QA سه برش Section11، تمرین خط‌کش p77 به‌صورت فیزیکی بازبینی می‌شود؛ سپس Section12 با واژه‌های کمتر/بیشتر، ورود مرحله‌ای > در p80 و < در p82، و عدد ۹ با ۵+۴ تولید می‌شود.


## Section 11 — افزودن الگوی شابلونی

- چهارمین برش Draft `g1-world3-stencil-pattern-001` صفحهٔ ۷۵، PAT-001، چهار Activity با `continue_pattern` موجود؛ مجموع Section11: ۴ درس / ۱۷ Activity / ۲۸ Stage.

## Section 12 — پیش‌نمایش هفت‌مرحله‌ای مقایسهٔ کلامی صفحهٔ ۷۹ — ۹ دسامبر ۲۰۲۶

- برش `g1-world3-compare-language-001` در Candidate و StageMap حفظ شد و مرحلهٔ چهارم صریحاً به «زبان و واژهٔ ریاضی» محدود شد؛ صفحهٔ ۷۹ در این طراحی فقط رابطهٔ بیشتر/کمتر/برابر را با واژه تمرین می‌کند.
- پنج Activity مستقل `a1…a5` با پنج وضعیت ۳↔۴، ۵↔۳، ۴↔۴، ۲↔۵ و ۵↔۴ به پیش‌نمایش Compose QA متصل شدند؛ جفت‌سازی دیداری، انتخاب واژه، بازخورد اصلاحی و دو سطح راهنمای درخواستی دارند.
- Hands-on با مهرهٔ واقعی بیرون از اپ انجام می‌شود؛ تأیید عبور از آن مرحله Attempt یا شاهد مهارت نیست. مرحلهٔ شواهد نیز فقط خلاصهٔ همین اجرای آزمایشی است.
- مسیر ناوبری صرفاً QA است و از Home/Pilot فعال پیوند ندارد. هیچ Activity به Pack فعال اضافه نشد؛ Release v0.37، ۷ درس/۴۱ Activity/۴۹ Stage، Room v5، Progress و Resume ثابت‌اند.
- PDF چاپ جاری و راهنمای آموزگار برای p79 هنوز تطبیق تصویری/تأیید نشده‌اند؛ وضعیت Candidate و StageMap همچنان Draft-only است. پیش از هر تأیید آموزشی، بازبینی منبع لازم است.
- گیت بعدی: PASS شدن validator اختصاصی/Contracts و Compose/Emulator روی SHA نهایی این برش، سپس بازبینی صفحه‌به‌صفحهٔ p80. نماد بیشتر از صفحهٔ ۸۰ و نماد کمتر از صفحهٔ ۸۲ جلوتر نمی‌آیند؛ تولید بعدی نیز Draft/QA باقی می‌ماند تا تطبیق منبع و آموزگار انجام شود.

## Section 12 — پیش‌نمایش هفت‌مرحله‌ای صفحهٔ ۸۰ و مرز معرفی > — ۹ دسامبر ۲۰۲۶

- برش `g1-world3-greater-than-001` در Candidate و StageMap حفظ شد؛ پنج Activity موجود به صفحهٔ ۸۰ وصل‌اند و هر پنج مورد هنوز Draft-only هستند.
- پیش‌نمایش Compose QA از بردهای بومی `PairingBoard`، `EqualitySymbolBoard` و `StoryChoiceBoard` استفاده می‌کند: مقایسهٔ دیداری ۳↔۵، مرور `=` با ۴↔۴، سپس معرفی `>` با ۵↔۳، تمرین ۷↔۴ و انتقال ۶↔۲.
- گزینه‌های نمادی Candidateهای صفحهٔ ۸۰ فقط `greater_than` و `equal` هستند؛ `<` تا صفحهٔ ۸۲ و `≠` خارج از این برش باقی می‌مانند. Hands-on واقعی خارج از اپ است و تأیید عبور از آن Attempt تولید نمی‌کند.
- مسیر ناوبری فقط QA است؛ Home/Pilot/Release و Pack فعال تغییر نکردند. Room v5، ۷ درس/۴۱ Activity/۴۹ Stage، Progress و Resume ثابت‌اند.
- تطبیق تصویری PDF چاپ ۱۴۰۵/راهنمای آموزگار هنوز باز است؛ StageMap و Candidate تأیید آموزشی نشده‌اند. Validator اختصاصی به Contracts افزوده شد؛ Compose/Emulator روی آخرین SHA باید PASS شود.

**گام بعدی صفحه‌محور:** پس از PASS دستگاهی صفحهٔ ۸۰، به صفحهٔ ۸۱ «ساخت عدد ۹ با ۵+۴ و اتصال مقدار به رقم ۹» می‌رویم؛ سپس صفحهٔ ۸۲ نماد `<` را پس از تجربه و > تمرین می‌کند. ترتیب چاپی حفظ می‌شود و هیچ Activity Draft وارد Pilot Pack نمی‌شود.

## Section 12 — پیش‌نمایش هفت‌مرحله‌ای صفحهٔ ۸۱ و ساخت عدد ۹ — ۹ دسامبر ۲۰۲۶

- برش `g1-world3-number-nine-001` در Candidate و StageMap حفظ شد؛ چهار Activity موجود به صفحهٔ ۸۱ وصل‌اند و هر چهار مورد همچنان `design_draft_not_for_production` هستند.
- پیش‌نمایش Compose QA از Rendererهای بومی استفاده می‌کند: `CombineGroupsBoard` برای ۵+۴، `CountTotal` و `NumberOptions` برای شبکهٔ نه‌برگی و رقم ۹، و `CountSequence` برای لمس یکتای نه برگ.
- تمرین شمارش نه‌شیء، Undo و شروع دوباره را تا پیش از تکمیل فراهم می‌کند؛ انتقال نزدیک با ۴+۵ انجام می‌شود. هیچ کامپوننت موازی یا مسیر Runtime جدیدی برای ذخیرهٔ Attempt اضافه نشده است.
- مسیر ناوبری صرفاً QA است؛ Home/Pilot/Release، Pack فعال، Room v5، ۷ درس/۴۱ Activity/۴۹ Stage، Progress و Resume ثابت‌اند.
- تطبیق تصویری PDF چاپ ۱۴۰۵/راهنمای آموزگار برای p81 هنوز باز است؛ StageMap و Candidate تأیید آموزشی نشده‌اند. Validator اختصاصی به Contracts افزوده شده؛ Compose/Emulator روی آخرین SHA باید PASS شود.

**گام بعدی صفحه‌محور:** پس از PASS دستگاهی صفحهٔ ۸۱، صفحهٔ ۸۲ معرفی `<` را پس از تجربهٔ واژگانی و نماد `>` تکمیل می‌کند. ترتیب چاپی حفظ می‌شود و هیچ Activity Draft وارد Pilot Pack نمی‌شود.

## Section 12 — پیش‌نمایش هفت‌مرحله‌ای صفحهٔ ۸۲ و معرفی < — ۹ دسامبر ۲۰۲۶

- برش `g1-world3-less-than-001` در Candidate و StageMap حفظ شد؛ چهار Activity با Source Trace صفحهٔ ۸۲ ثبت شده‌اند و همگی `design_draft_not_for_production` / `page_trace_candidate_unverified` باقی می‌مانند.
- برش Compose از `PairingBoard` برای سه در برابر شش و از `StoryChoiceBoard` برای تمرین‌های نمادی ۴↔۷، ۲↔۸ و ۳↔۵ استفاده می‌کند.
- مرز آموزشی صریح است: Story، Hands-on و Visual Model هیچ نماد مقایسه‌ای نمایش نمی‌دهند؛ پس از جفت‌سازی و بیان رابطه با واژه‌ها، مرحلهٔ چهارم `<` را در کنار `>` معرفی می‌کند. `≠` در این برش وجود ندارد.
- Candidate، StageMap، برچسب‌های مهره و Source Trace هم‌راستا شدند؛ مسیر QA از Home/Pilot جداست و هیچ Activity به Pack فعال وارد نشده است. Release v0.37، ۷ درس/۴۱ Activity/۴۹ Stage، Room v5، Progress و Resume ثابت‌اند.
- Validator اختصاصی صفحهٔ ۸۲ به Contracts افزوده شده است؛ Compose/Emulator و Android CI روی آخرین SHA باید اجرا و تأیید شوند. تطبیق تصویری PDF چاپ ۱۴۰۵/راهنمای آموزگار هنوز باز است.

**گام بعدی صفحه‌محور:** پس از PASS شدن گیت دستگاهی صفحهٔ ۸۲، صفحهٔ ۸۳ (شبکهٔ عددی و تقارن) بر اساس Rendererهای موجود و محدودیت مهارت/صفحه بررسی می‌شود؛ همهٔ کارها تا بازبینی منبع و آموزگار Draft/QA می‌مانند.

## Section 12 — دو برش QA صفحهٔ ۸۳: جدول عددی و تقارن — ۹ دسامبر ۲۰۲۶

- دو درس مستقل Draft برای صفحهٔ چاپی ۸۳ به Compose QA متصل شدند:
  - `g1-world3-number-grid-nine-001`: چهار پازل ۹×۹ با یک خانهٔ خالی در هر جدول، قاعدهٔ یکتایی عددها در ردیف/ستون/مربع ۳×۳ و پاسخ‌های Candidate به ترتیب ۱، ۴، ۴ و ۴.
  - `g1-world3-number-grid-mirror-001`: چهار تمرین شبکهٔ ۷×۷ با محور افقی در ردیف میانی؛ هر پاسخ دقیقاً بازتاب خانه‌های داده‌شده در همان ستون و با فاصلهٔ برابر از محور است.
- برش اول از `NumberGridCompleteBoard` و گزینه‌های عددی موجود استفاده می‌کند. برش دوم مستقیماً از `SymmetryBoard` بومی با برچسب ردیف/ستون TalkBack، Undo و شروع دوباره بهره می‌برد.
- هر درس مسیر هفت‌مرحله‌ای مستقل، Hands-on فیزیکی بدون Attempt، چهار Activity Candidate، دو سطح راهنمای درخواستی و مرور شواهد همان اجرای آزمایشی دارد.
- هر دو مسیر QA-only و خارج از Home/Pilot فعال‌اند؛ Pilot Pack و Release v0.37، ۷ درس/۴۱ Activity/۴۹ Stage، Room v5، Session، Progress و Resume ثابت‌اند.
- StageMap، Component IDs و مستند QA هر درس به برد بومی متصل شده‌اند. Validatorهای اختصاصی به Contracts افزوده شده‌اند تا دادهٔ پازل/مختصات Compose با Candidate یکسان بماند و هیچ Activity به Pack فعال نشت نکند.
- PDF رسمی چاپ ۱۴۰۵/راهنمای آموزگار برای p83 هنوز تصویری تأیید نشده است؛ Source Traceها Draft/unverified باقی می‌مانند. Compose/Emulator و Android CI روی آخرین SHA باید PASS شوند.

**گام بعدی صفحه‌محور:** پس از عبور هر دو برش p83 از Contracts، کامپایل، APK و Emulator، صفحهٔ ۸۴ به دو هدف جداگانهٔ مقایسهٔ ستون‌های عددی و اندازه‌گیری واحدمحور تقسیم و طبق Candidateهای موجود بررسی می‌شود؛ هیچ‌یک به Pilot فعال منتقل نمی‌شود.

