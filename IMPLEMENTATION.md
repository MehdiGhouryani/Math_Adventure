# وضعیت پروژه و دستور ادامه — Math Adventure

**آخرین به‌روزرسانی:** ۱۶ دسامبر ۲۰۲۶  
**شاخه:** main  
**وضعیت P0:** P0_IMPLEMENTATION_COMPLETE_ANDROID_RELEASE_VERIFICATION_DEFERRED  
**وضعیت P1:** P1_READY_FOR_P2_HUMAN_VALIDATION_PENDING<br>
**وضعیت P2:** P2_READY_FOR_AI_EXECUTION — تحقیق و دستورالعمل آماده؛ پیاده‌سازی هنوز شروع نشده است.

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

## P2 — آمادهٔ تحویل به مدل؛ اجرا هنوز شروع نشده

- [دستورالعمل اجرایی P2](docs/implementation/P2_EXECUTION_GUIDE_V0.1_FA.md) شامل تحقیق کد/معماری، شکاف‌های موجود، منابع رسمی Android، زیرمرحله‌های P2.0 تا P2.8 و Gate پذیرش است.
- ترتیب اجرا: خط مبنا؛ Stage/Activity؛ Renderer/Interaction؛ Persistence/Resume؛ Audio؛ Motion/Accessibility؛ Asset؛ Content Studio/Bundle؛ Integration و گزارش نهایی.
- P2 باید زیرساخت موجود را تکمیل کند؛ نه اینکه آن را از صفر بازنویسی یا محتوای Draft را منتشر کند.
- Room v5 و معماری Local-First حفظ شوند؛ Migration فقط با ضرورت اثبات‌شده، ADR و تست حفظ داده مجاز است.
- Build، Lint، Domain JUnit نهایی، Full Emulator و APK/AAB طبق تصمیم مالک تا P8 موکول‌اند.
- خروجی نهایی P2: `docs/implementation/P2_FINAL_REPORT_FA.md` و وضعیت Gate واقعی در همین فایل.
- پس از تحویل این دستورالعمل به مدل، پیاده‌سازی P2 آغاز می‌شود؛ مدل پس از P2.8 متوقف شود و برای فاز بعدی منتظر دستور بماند.

ترتیب آموزشی همیشه تابع کتاب C105 است؛ جذابیت، گیمینگ، شخصیت، صدا و انیمیشن باید یادگیری را تقویت کنند.

## قواعد ثابت

- همهٔ تغییرات مستقیم روی main؛ پیش از هر Commit آخرین HEAD را بررسی کن.
- Commitها کوچک و توصیفی باشند؛ Force Push و بازنویسی تاریخچه ممنوع است.
- گزارش مالک فشرده باشد؛ شواهد و جزئیات در فایل‌های تخصصی ثبت شوند.
- هرگز Build، Emulator، آزمون کودک یا تأیید آموزگار انسانی را بدون اجرای واقعی PASS اعلام نکن.
- پس از هر مرحله، همین فایل را با وضعیت، شواهد واقعی، ریسک‌ها و Next Action به‌روز کن.
