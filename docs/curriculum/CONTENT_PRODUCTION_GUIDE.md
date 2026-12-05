# خط تولید محتوای پایه اول

این پوشه محل طراحی، بازبینی و نسخه‌بندی محتوای اصیل Math Adventure است. محتوای این پوشه تا زمان گذر از Gateهای فنی و آموزشی، Draft است و نباید به‌صورت خودکار در Pilot Pack یا نسخه Released قرار گیرد.

## ورودی‌های مرجع اجباری

1. [مرجع تحلیلی کتاب پایه اول (Markdown)](../product/references/Math_Adventure_Grade1_Textbook_Reference_FA.md) — نمایهٔ جست‌وجوپذیر ۲۵ بخش و صفحات چاپی ۱ تا ۱۷۵.
2. [گزارش آمادگی و منبع V0.3](production/GRADE1_COMPLETION_READINESS_V0.3_FA.md) — تصمیم منبع: کتاب اصلی C105؛ «ریاضی دوست‌داشتنی» منبع آزمایشی مستقل است.
3. [ممیزی مرجع و بازطراحی V0.1](reports/GRADE1_REFERENCE_AND_DESIGN_AUDIT_V0.1_FA.md) — ریسک‌های آموزشی، Trace، هم‌ترازی Skill و اقدام‌های بازطراحی.
4. [برنامه اجرایی V0.2](production/GRADE1_IMPLEMENTATION_PLAN_V0.2_FA.md) — برنامه جاری و Gateهای تولید.

**محدودیت مهم:** Markdown یک مرجع تحلیلی مشتق‌شده است؛ جای PDF اصلی، راهنمای تدریس یا تأیید بصری صفحه را نمی‌گیرد. تا زمانی که PDF مبدأ، شناسنامه و SHA-256 آن ثبت نشده‌اند، Source Trace صفحه‌به‌صفحه قطعی اعلام نشود.

## ترتیب کار

0. **تثبیت منبع و Page Locator:** هویت PDF، چاپ، SHA-256، صفحهٔ چاپی/فیزیکی و نسخهٔ Markdown ثبت شوند.
1. **Crosswalk:** هر ۲۵ بخش با Curriculum Map، Skill Graph، MA-02 Source Register، Lesson/Activityهای موجود تطبیق داده شود. اختلاف‌ها با دلیل و مدرک حل شوند؛ هیچ Activity یا Skill برای سبزشدن Validator خودکار حذف/منتقل نشود.
2. `vertical_slices/g1-counting-001/` — نمونهٔ مرجع اولیه؛ Draft و نیازمند Source/educator review.
3. پذیرش یک Vertical Slice از نظر هدف، تجربه، Evidence، RTL، Accessibility و Renderer.
4. بازطراحی World 1 در Release مستقل؛ حفظ immutable بودن Releaseهای 0.37/0.38 و حفاظت Progress.
5. Inventory و تطبیق Candidateهای موجود World 2 (بخش‌های ۶ تا ۱۰)؛ از تألیف دوبارهٔ محتوای موجود پرهیز شود.
6. World 3، سپس World 4 و World 5؛ هر گروه فقط پس از عبور Gate قبلی و با حفظ جداسازی Pack/Release.

## قرارداد هر Skill و Lesson

- هدف مشاهده‌پذیر و دامنهٔ عددی؛
- Skill ID و پیش‌نیاز تأییدشده؛
- پیوند منبع با چاپ، SHA و صفحهٔ چاپی دقیق؛
- تمایز هدف اصلی از Skill/Activity مکمل؛
- Stage Map هفت‌مرحله‌ای یا دلیل آموزشی Milestone غیرامتیازی؛
- Activity، Renderer و مسیر دسترس‌پذیر جایگزین؛
- پاسخ‌های معتبر، خطاهای رایج، Hint و Feedback؛
- انتقال واقعی همان Skill در موقعیت تازه؛
- Evidence فهم، دقت، استقلال و انتقال؛
- Asset Manifest با مجوز و Alt Text فارسی؛
- بازبینی آموزشی، فنی، RTL، TalkBack و آزمون دستگاه.

## قواعدی که نباید شکسته شوند

- شمارش و عملیات عینی پیش از الزام به نمادگذاری؛
- تمایز مفهوم صفر از نوشتن رقم صفر؛
- معرفی برابری، مقایسه، جمع و تفریق مطابق ترتیب ثبت‌شده در مرجع؛
- معرفی عدد ۱۰ پیش از آموزش رسمی ده‌تایی/یکی؛
- عدم تبدیل شمارش چندتایی به زوج/فرد یا ضرب بدون مدرک؛
- عدم تبدیل آشنایی با ماشین‌حساب به جانشین فهم عدد؛
- عدم سنجش خواندن دقیقه در محتوایی که هدف آن ساعت/گذر زمان است؛
- Drag & Drop تنها روش پاسخ نباشد؛
- Activity مرور چندحوزه‌ای، Evidence انتقال Skill اصلی محسوب نشود.

## Release و Progress

Candidateها تا زمان تصویب آموزشی و طراحی Release مستقل در Pack فعال قرار نگیرند. حفظ Activity ID به‌تنهایی برای Resume کافی نیست؛ ترتیب canonical، activeActivityIndex، Attempt، Draft، Completion، Review و Stage Milestone باید در طرح سازگاری بررسی شوند. Room v5 بدون ADR و ضرورت اثبات‌شده تغییر نکند.


## Working crosswalk outputs

The current machine-readable baseline is in [production/data/README.md](production/data/README.md). Do not treat Map-only or Graph-only links as confirmed errors; adjudicate them with printed-page evidence and a documented decision. The first lesson-specific review is [g1-counting-001/COUNTING_SLICE_GAP_REVIEW_V0.1_FA.md](vertical_slices/g1-counting-001/COUNTING_SLICE_GAP_REVIEW_V0.1_FA.md), with a design-only [STAGE_MAP_V0.2.json](vertical_slices/g1-counting-001/STAGE_MAP_V0.2.json). Neither file changes the active Pilot Pack.
