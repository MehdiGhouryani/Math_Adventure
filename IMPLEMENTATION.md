# وضعیت پروژه و دستور ادامه — Math Adventure

**آخرین به‌روزرسانی:** ۱۷ دسامبر ۲۰۲۶  
**شاخه:** main  
**وضعیت P0:** P0_IMPLEMENTATION_COMPLETE_ANDROID_RELEASE_VERIFICATION_DEFERRED  
**وضعیت P1:** P1_READY_FOR_P2_HUMAN_VALIDATION_PENDING<br>
**وضعیت P2:** P2_IMPLEMENTATION_COMPLETE_ANDROID_VERIFICATION_DEFERRED<br>
**وضعیت P3:** P3_DESIGN_ACCEPTED_FOR_DEVELOPMENT_RIGHTS_DEFERRED<br>
**وضعیت P4:** P4_COUNTING_PROTOTYPE_SOURCE_AND_VALIDATION_PENDING

## تصمیم‌های مالک

- مرجع کم‌حجم کتاب C105 یعنی [C105_PAGE_GUIDE_FA.md](docs/product/references/C105_PAGE_GUIDE_FA.md) توسط مالک تأیید شده و مبنای کاری P1 است؛ برای ادامه، بارگذاری دوباره PDF لازم نیست.
- اصلاحات و آماده‌سازی فنی P0 برای ادامهٔ توسعه تکمیل‌شده محسوب می‌شوند.
- Build/Lint/Domain JUnit نهایی، اجرای کامل Emulator و تولید APK به P8 (آمادگی انتشار) منتقل شده‌اند. این تست‌ها هنوز در اجرای نهایی PASS نشده‌اند؛ تا P8 آن‌ها را اجرا یا موفق گزارش نکن.
- مدل باید بازبینی آموزشی را خودش در دو گذر انجام دهد: «نقش آموزگار پایه اول» و «منتقد مستقل». نتیجه فقط با برچسب AI_PEDAGOGICAL_REVIEW ثبت شود، نه تأیید آموزگار انسانی.
- بازبینی آموزگار انسانی و آزمون کودک، در صورت عدم دسترسی، پیش‌نیاز انتشار در P4/P8 هستند؛ مانع ادامه P2 نیستند، مشروط بر اینکه محتوای فاقد شاهد از دامنهٔ قابل‌انتشار کنار گذاشته شود.

## خط مبنای محصول

- Android: Kotlin، Jetpack Compose، Room/SQLite؛ معماری Local-First.
- نسخهٔ منبع: 0.37.0؛ Room schema: v5.
- Pilot فعال: ۷ درس، ۴۱ Activity، ۴۹ Stage و ۱۸ Skill دارای Activity Trace.
- نقشهٔ آموزشی: ۵ World داخلی محصول، ۲۵ بخش کتاب و ۵۲ Skill.
- تمام محتوای Pilot فعلاً Draft است؛ هیچ محتوایی صرفاً با وجود در Runtime یا بازبینی AI، Released/تأیید انسانی محسوب نمی‌شود.
- Candidateها و QA Previewها خارج از Pilot Pack فعال‌اند.

## P0 — اصلاحات توسعه تکمیل؛ اعتبارسنجی نهایی به P8 موکول

- شش شکست تاریخی Instrumentation و Guard شمار تست طبق Commitهای P0 اصلاح شدند.
- طبق گزارش ثبت‌شده: ۳۱ تست Python، ۲۱ سناریوی Guard، بررسی‌های SQLite/Static و سه اجرای متوالی Contracts CI موفق بوده‌اند.
- Contracts CIهای اصلاحات P0: [49635341778](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49635341778)، [49635498875](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49635498875)، [49635867880](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49635867880).
- تصمیم مالک: P0 Implementation Gate برای ادامهٔ توسعه بسته است.
- **موکول به P8:** Build، Lint، Domain JUnit، اجرای کامل Room/Compose/Accessibility روی Emulator و ساخت APK. این موارد هنوز PASS نشده‌اند و نباید زودتر اجرا شوند، مگر مالک صریحاً درخواست کند.

## P1 — تحقیق و طراحی؛ داوری AI انجام شد

### خروجی‌های موجود

- [راهنمای تألیفی ۱۷۵ صفحهٔ کتاب C105](docs/product/references/C105_PAGE_GUIDE_FA.md)؛ چاپ شانزدهم ۱۴۰۵، تأییدشده توسط مالک به‌عنوان مرجع کاری.
- [نقشه و ردیابی صفحات/مهارت‌ها](docs/curriculum/production/data/README.md).
- [ممیزی فعال Pilot](docs/curriculum/reports/P1_ACTIVE_PILOT_AUDIT_V0.1_FA.md)، به‌همراه ماتریس‌های CSV برای ۴۹ Stage و ۴۱ Activity.
- [Benchmark محصولات](docs/research/P1_PRODUCT_BENCHMARK_V0.1_FA.md).
- [مشخصات UX کودک](docs/design/P1_CHILD_UX_SPEC_V0.1_FA.md).
- [Game Loop و طراحی شخصیت/صدا/حرکت](docs/design/P1_GAME_LOOP_FA.md).
- [Design System و Prototype](docs/design/P1_DESIGN_SYSTEM_AND_PROTOTYPE_V0.1_FA.md).
- [دستورالعمل اجرایی P1](docs/implementation/P1_EXECUTION_GUIDE_V0.1_FA.md).

### P1.7 · AI_PEDAGOGICAL_REVIEW

مبنا 67f5256، ماتریس مراحل و فعالیت‌ها در e5d8afa و [Contracts موفق](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49655842675). داوری ۱۳ تعارض، ۷ پیوند بی‌شاهد و PA-01 تا PA-07 در نقشه، ممیزی و سند چرخه ثبت شد. check_p1.py تطابق Pack و ترتیب‌پذیری مدل فرضی را تأیید کرد. چرخه واقعی و هشت وابستگی دیرتر مبنای قفل نیستند. همه محتوا Draft و خارج از انتشار است.

### P1.8 · [گزارش نهایی](docs/implementation/P1_FINAL_REPORT_FA.md)

روی fb55f74 [Contracts CI](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49656143837) و کنترل‌های check_p1، validate_world1_page_level_source_trace، validate_contracts، test_stage_activity_order، validate_grade1_curriculum_map و validate_lesson_stage_maps و ۳۱ تست Python گذشتند. ۱۲ پیوند گزارش کنترل شد. دو گذر AI پایان یافت. آزمون کودک و رأی آموزگار انسانی انجام نشده‌اند و پیش از انتشار الزامی‌اند. Gate تحقیق/طراحی P1 بسته است؛ بازبینی انسانی و آزمون کودک پیش از پذیرش/انتشار بعدی باقی می‌مانند. دستورالعمل اجرایی P2 اکنون آمادهٔ تحویل به مدل است.

## P2 · مبنا 95b0f25 · [قرارداد اجرا](docs/implementation/P2_EXECUTION_GUIDE_V0.1_FA.md)

- P2.0 · Contracts CI مبنا، validate_contracts و check_p1 موفق. ۷ درس، ۴۹ مرحله، ۴۱ فعالیت و ۱۸ مهارت. چرخه گراف محفوظ.
- P2.1 · کنترل ترتیب و ۴۹ مرحله موفق. ورود و بازتاب فقط milestone، مکث و ادامه با Draft فعالیت. تست Room گسترش یافت، اجرا در P8.
- P2.2 · تطابق Registry و Schema و ۴۱ پاسخ، تفکیک State و مالک Draft گذشت. تست دامنه ورودی نامعتبر برای P8.
- P2.3 · SQLite، مالک Draft و قرارداد Instrumentation موفق. محافظ تراکنشی و تست پاسخ تکراری، Retry و اختلاف Schema اضافه شد. Room v5 ثابت.
- P2.4 · مسیر Manifest همسان شد. کنترل SHA و پخش دستی، توقف و متن جایگزین. ۸ تست صوت Python و کنترل متن و قرارداد موفق. تأیید دستگاه در P8.
- P2.5 · کنترل ناوبری، Android Foundation و قرارداد تست دستگاه موفق. تست بازیابی و معنا در ۳۲۰dp و ۲۰۰٪ برای P8.
- P2.6 · ۲۰ تصویر و سه حالت رد بررسی شد. نگاشت Kotlin مبنای شناسه و نسخه Pack مبنای ردیابی است. دو نقص اعلان در a6 درس‌های شکل و ترکیب مانع انتشارند.
- P2.7 · ۳۳ تست Python و ۵ تست Node موفق. خروجی قطعی Studio با WAV آزمایشی روی کپی Pack اعتبارسنجی و در مسیر تازه ذخیره شد. releaseReady=false.
- P2.8 · آزمون یکپارچه از داستان تا پاسخ، تلاش مجدد، بازگشایی و Evidence نوشته شد. کنترل‌های Android Foundation، متن و مالکیت گذشت. اجرای دستگاه در P8.
- تست‌های تجمیعی به ۳۵ Python رسید. موارد بازنشسته، تأیید نادرست، نام تکراری، پیوند نمادین و فشرده‌سازی غیرعادی رد شدند. آزمون متن در سکوت برای P8.

[گزارش نهایی P2](docs/implementation/P2_FINAL_REPORT_FA.md) · پایان فنی [2a82be9 با Contracts CI موفق](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49760137377). Pack و Room v5 و قراردادها بدون تغییر. اعتبارسنجی Android در P8 و دو نقص اعلان تصویر برای انتشار بازند.

## P3 · مبنا a45b3ca · ۱۷ دسامبر ۲۰۲۶

- e365a8f · [قرارداد شخصیت، حرکت، صوت و بازی](docs/design/P3_GUIDE_FA.md)، ADR-022، شواهد پژوهش و [نسخه و منشأ ۲۵ فایل](docs/design/assets/P3_INVENTORY.csv). پنج جهان و ده نوع فعالیت. بدون موتور یا صدای جدید.
- f748474 · حذف حرکت مداوم در PlayfulLearningComponents، گذار ۱۸۰ms و حالت ایستای مستقیم، ژست راهنمایی برای خطای PlayfulStateComponents. Pack و Room بدون تغییر.
### آماده‌سازی ورود به P4 · مبنا 5f32b49

- 5adb54d · PilotActivityScreen و LessonExperienceComponents. جداسازی پیمایش و پنل بازخورد با تغییر فعالیت، رفع خواندن پیام اصلاحی هنگام درخواست راهنما، حذف محدودیت دو خط و نگاشت تکراری ژست و متن وابسته به شناسهٔ تمرین.
- bc086cb · test_visual_assets اکنون فقط کمبودهای شناخته‌شدهٔ همین Draft را گزارش و کمبود تازه را رد می‌کند. در نسخهٔ بعد، برای g1-shapes-data-001-a6 دو اعلان bead.teal و token.default و برای g1-combine-remove-001-a6 اعلان token.default با شرح متناسب و مدرک حقوق بررسی شوند. Pack و Room ثابت ماندند.
- روی منابع دریافتی تا bc086cb، پنج تست test_guide_contract و پنج کنترل test_visual_assets، test_navigation_motion، validate_student_text_density، test_stage_activity_order و validate_world1_stage_content گذشتند. چهار جهش نامعتبر روی کپی در حافظه رد شدند. اجرای CI دو کامیت در GitHub دیده نشد. تست تغییر حالت حین گذار در DomainActivityBoardsTest نوشته شده است. اجرا، بررسی دستگاه ضعیف و دسترس‌پذیری واقعی برای P8 باقی است.

### بازبینی شخصیت و صدا · مبنا fb1bd83

- 3f8c924 · اصلاح جای اشاره و جشن در تصاویر، مولد و فهرست. 737fbf3 · [قرارداد ۱.۱](docs/design/P3_GUIDE_FA.md)، حرکت سرنخ و موفقیت، دو صدای کوتاه، گفتار فارسی آفلاین آرام‌تر و محافظ قطع و مرور. قرارداد گفتار، Pack و Room ثابت ماندند.
- هفت تست Python راهنما و پنج کنترل تصویر، ناوبری، متن، ترتیب و اتصال مراحل گذشتند. منطق شش واکنش پیش‌نمایش مستقل با شبیه‌سازی Node و فایل‌های صوتی با بررسی نمونه‌ها آزموده شد. مرورگر محلی اجرا نشد. سه آزمون GuideEventsTest نوشته شده‌اند. Android، پخش واقعی، آزمون کودک و JUnit تأیید نشده‌اند. برای 737fbf3 نتیجهٔ CI هنگام ثبت دیده نشد.
- تصمیم مالک در ۱۷ دسامبر، بررسی حقوق استفاده به بعد موکول شد. مانع آماده‌سازی P4 نیست. انتشار تصاویر همچنان نیازمند بررسی است. با بازخورد مثبت مالک و دستور ادامه، طراحی مبنای توسعهٔ P4 شد.

## P4 · مبنا 794607a · [درس مرجع و آزمون پذیرش](docs/curriculum/production/P4_COUNTING_REFERENCE_FA.md)

- 807880a · اصلاح متن و صدای درخواستی مدل شمارش، دو سرنخ a3، حذف مجموع قابل مشاهده و شنیداری در سؤال قاب و خوشه و جداسازی هدف‌های لمس. 38234d3 · بازتاب اختیاری با نشانه‌های برگشت‌پذیر و بدون ثبت امتیاز. Pack و Room ثابت‌اند.
- ۱۰ تست محلی Python و پنج کنترل تصویر، ناوبری، متن، ترتیب و اتصال مراحل گذشتند. دو نقص قدیمی اعلان تصویر همچنان بازند. CI برای دو کامیت هنگام ثبت دیده نشد. آزمون‌های Android و Room روی دستگاه اجرا نشده‌اند. تأیید آموزگار و مشاهدهٔ کودک انجام نشده است.

### P4 · نسخهٔ دوم تناظر · مبنا 02b13b0

- ed03862 · CountingVerticalSliceScreen و CountingVerticalSliceStages اکنون در مسیر QA هفت گام بدون الزام انتخاب رقم دارند. LeafMarkBoard میان بازتاب و پیش‌نمایش مشترک است. جایگزین a2 ساخت مدل، a4 گفتار، a3 اصلاح جاافتادگی و a5 جفت‌سازی برگ و خانه است. [تصمیم و حدود سنجش](docs/curriculum/production/P4_COUNTING_REFERENCE_FA.md). شناسه‌ها، مسیر کودک، Pack و Room ثابت ماندند.
- ۱۲ تست محلی Python و شش کنترل ایستا شامل پیش‌نمایش شمارش، تصویر، ناوبری، متن، ترتیب و اتصال مراحل گذشتند. مدل مستقل ۷۷۷۶ حالت جفت‌سازی و ۱۲۰ پایان معتبر را بررسی کرد. شش فایل با نسخهٔ GitHub تطبیق داده شد. نتیجهٔ CI هنگام ثبت دیده نشد. GardenStepTest و سناریوی Compose بازیابی و اصلاح نوشته شدند ولی اجرا نشدند.
- Gate P4 باز است. پیش از ورود به Pilot، بازبینی آموزگار، مشاهدهٔ کودک و تأیید نگاشت مهارت و توالی لازم‌اند. سپس قرارداد نسخه‌دار پاسخ، انتقال اصلاحات متن به منبع و آزمون‌های ذخیره و بازگشت لازم‌اند. اعتبارسنجی نهایی Android طبق تصمیم مالک در P8 است. حقوق انتشار و دو نقص قدیمی تصویر بازند.

### P4 · بازیابی پیش‌نمایش · مبنا 7ccc334

- b827c19 · [قرارداد ذخیره](docs/curriculum/production/P4_COUNTING_REFERENCE_FA.md) و GardenDraft، یک جایگاه محلی برای ذخیرهٔ دستی و بازیابی نسخهٔ دوم. مرحله، انتخاب، نشانه‌ها، ترتیب لمس، جفت‌ها و راهنما حفظ می‌شوند. مسیر کودک، پاسخ‌های Pilot و Room دست‌نخورده‌اند.
- هر شش فایل با GitHub مطابقت داشتند. ۱۳ تست Python و شش کنترل ایستا با موفقیت اجرا شدند. CI برای کامیت دیده نشد. آزمون Kotlin برای هفت گام، دادهٔ خراب و نسخهٔ ناسازگار و آزمون Compose ذخیره، خروج و ورود مجدد نوشته شد. اجرا در P8 باقی است.
- اقدام بعدی، مشاهدهٔ درس با کودک و داوری آموزگار دربارهٔ توالی و نگاشت مهارت‌ها پیش از ورود به بستهٔ فعال است. این ذخیره جایگزین قرارداد نسخه‌دار انتشار و Resume در Room نمی‌شود.

## قواعد ثابت

- همهٔ تغییرات مستقیم روی main؛ پیش از هر Commit آخرین HEAD را بررسی کن.
- Commitها کوچک و توصیفی باشند؛ Force Push و بازنویسی تاریخچه ممنوع است.
- گزارش مالک فشرده باشد؛ شواهد و جزئیات در فایل‌های تخصصی ثبت شوند.
- هرگز Build، Emulator، آزمون کودک یا تأیید آموزگار انسانی را بدون اجرای واقعی PASS اعلام نکن.
- پس از هر مرحله، همین فایل را با وضعیت، شواهد واقعی، ریسک‌ها و Next Action به‌روز کن.
