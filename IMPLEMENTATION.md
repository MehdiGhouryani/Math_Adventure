# وضعیت پروژه و راهنمای ادامه — Math Adventure

**آخرین به‌روزرسانی:** ۱۵ دسامبر ۲۰۲۶  
**شاخهٔ کاری اصلی:** `main`  
**Commit ادغام PR #4:** `a600057b3d5c740c57874f685b1edc7d98e00c15`  
**Commit آماده‌سازی مأموریت P0:** `46e34483edc5b825912fc701d706e427883d33cd`

## هدف جاری
تکمیل اصولی اپلیکیشن آموزش ریاضی پایهٔ اول؛ مبتنی بر تحقیق، شواهد آموزشی، تجربهٔ کودک و معیارهای پذیرش قابل‌آزمایش.

## خط مبنای محصول
- Android: Kotlin، Jetpack Compose، Room/SQLite؛ معماری Local-First.
- نسخهٔ منبع: 0.37.0؛ Room schema: v5.
- Pilot فعال: ۷ درس، ۴۱ Activity، ۴۹ Stage و ۱۸ Skill دارای Activity Trace.
- نقشهٔ محتوا: ۵ جهان، ۲۵ بخش و ۵۲ Skill.
- همهٔ محتوای Pilot همچنان Draft است؛ تأیید آموزگار و تطبیق کامل با منبع رسمی ثبت نشده‌اند.
- Candidateها و QA Previewها خارج از Pilot Pack فعال‌اند.

## وضعیت آماده‌سازی AI
- [x] `AGENTS.md` به‌عنوان راهنمای اصلی عامل AI اضافه شد.
- [x] Playbook پایهٔ اول با فازهای P0–P8، پروتکل تحقیق، Gateها و معیارهای پذیرش اضافه شد.
- [x] دفتر شواهد پژوهشی و Benchmark اولیهٔ ۷ محصول آموزشی تکمیل شد.
- [x] PR #4 با روش Squash در `main` ادغام شد؛ ۴۴ فایل مستنداتی/پیکربندی، بدون تغییر سورس Android.
- [x] سیاست توسعه مستقیم روی `main` در `AGENTS.md` و Playbook هماهنگ شد.
- [x] مأموریت اجرایی P0 و Prompt آمادهٔ واگذاری در Playbook دقیق شد.
- [x] گزارش P0 با سیاست main-only و Guard پویا/Fail-Closed هماهنگ شد؛ دستور قدیمی استفاده از Branch حذف شد.
- [x] محدوده، ترتیب اجرا، محدودیت‌ها و معیارهای Gate P0 برای مدل مشخص شد.
- [x] بررسی مبنا و اصلاح دو Assertion انجام شد.
- [ ] Workflow نهایی Android/Emulator هنوز با اجازهٔ مالک اجرا نشده و Gate فنی بسته نیست.
- [ ] تحقیق اختصاصی هر فاز باید پیش از اجرای همان فاز انجام شود؛ Desk Research فعلی جایگزین آن نیست.

## گیت جاری — P0: تثبیت فنی
خط مبنای تاریخی:
- Run [49021942354](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49021942354) روی SHA `aa75c20`.
- Android Build، Lint و Domain JUnit: **PASS**.
- Emulator Instrumentation: **۶ شکست از ۲۱۹ تست**.
- لاگ Runner: `numtests=219` و `Tests run: 219, Failures: 6`.
- ADB offline در Boot موقت بود؛ Emulator بعداً آماده شد و تمام ۲۱۹ تست اجرا شدند. این رخداد علت مستقیم شش شکست نیست.
- گزارش و جزئیات: [P0_INSTRUMENTATION_FAILURE_ANALYSIS_FA.md](docs/quality/P0_INSTRUMENTATION_FAILURE_ANALYSIS_FA.md).

### اجرای P0
- مبنا `5582325dca653d000870c7d9b6a28d1a96c9c441`، بدون تغییر android نسبت به aa75c20. ۲۱۹ @Test در منبع. برای مبنا اجرای push موجود نبود. Contracts روی 46e3448 در Run 49634509740 موفق بود.
- DomainActivityBoardsTest:1879 با LessonScreens:336 همسان شد. یک بازی ثبت‌شده و عدم نمایش شناسه همچنان بررسی می‌شوند.
- GridPatternContinueBoardTest:126–128 (خطوط مبنا) با GridPatternContinueBoard:114–119 همسان شد. ۷ و ۸ انتخابی و ۹ خالی است. برای پیمایش شمارندهٔ بیرون شبکه، ستون میزبان تست مانند درس پیمایش عمودی دارد.
- بررسی اولیه validate_android_instrumentation_contract.py موفق بود، اما خود اعتبارسنج عدد قدیمی را الزام می‌کند. اجرای Android معلق است.
- پس از f0b33b9، در World3NumberGridMirrorVerticalSliceScreenTest:179 و World3Section14RemainingVerticalSlicesTest:202 عنوان به‌جای ردیف پیمایش می‌شد. CountingVerticalSliceStages:144 عمودی و GeometryActivityRenderers:111 افقی است. SymmetryCellActions ابتدا ردیف را در درس و سپس ستون را در شبکه نمایان می‌کند. نمایش و کلیک حفظ شد. صفحه ۸۳ اصلاح و تکمیل هر دو ردیف ۷ ستون ۳، صفحه ۹۸ اصلاح ردیف ۳ ستون ۶ و تکمیل ردیف ۴ ستون ۵. تأیید روی دستگاه باز است.
- اعتبارسنج‌های native_world3_symmetry_preview، native_world3_section14_remaining_previews، activity_prompt_state_isolation و interaction_draft_owner و git diff --check موفق بودند.
- پس از fb91e1a، run-instrumentation-on-emulator.sh و check_instrumentation.py با سه اعتبارسنج android_instrumentation_contract، activity_prompt_state_isolation و interaction_draft_owner هماهنگ شدند. کنترل پویا برای هر رویداد numtests، ترتیب شروع و موفقیت، خلاصه یکتا و کد پایانی را می‌سنجد. خطای adb و tee شکست است. عنوان گزارش طبق android_foundation حفظ شد.
- test_instrumentation_report.py شامل ۲۱ حالت است. بازپخش خطوط شمارش واقعی Job 150788045604 با ۲۱۹ شروع و ۲۱۳ موفق و ۶ شکست به درستی رد شد. نمونه موفق ۲۱۹تایی مصنوعی پذیرفته شد. این اجرای دستگاه نیست.
- ۳۱ تست unittest، bash -n، سه اعتبارسنج بالا، android_build_policy، android_foundation و test_local_sqlite_migrations موفق شدند. مسیر PilotSessionViewModel، PilotProgressRepository، DAO و MathAdventureDatabase بررسی شد. git diff برای src/main خالی است. پیش‌نمایش‌ها خارج از Progress هستند. مهاجرت ۱ تا ۵، حفظ Attempt و جداسازی Draft و Review در SQLite موفق بود. Resume و Completion روی دستگاه باز است.
- Contracts موفق روی f0b33b9 (49635341778)، fb91e1a (49635498875) و [dadb5f0](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49635867880). هر ۲۱۹ @Test حفظ شد. git diff --check موفق بود.
- **کدنویسی P0 آمادهٔ تأیید نهایی؛ Gate باز**. پس از اجازه صریح مالک، android.yml با build_apk و run_instrumentation اجرا شود. Build، Lint، Domain JUnit، ساخت و آپلود APK و اجرای کامل Room، Compose و Accessibility هنوز انجام نشده‌اند. شش تست و شمارنده باید روی دستگاه تأیید شوند. P1 شروع نشده است.

## قواعد ثابت
- `AGENTS.md`، همین فایل و [Playbook](docs/implementation/GRADE1_IMPLEMENTATION_PLAYBOOK_V0.1_FA.md) اسناد کنترلی اصلی‌اند.
- تمام تغییرات عادی مستقیماً روی `main` انجام شوند؛ پیش از هر Commit آخرین HEAD بررسی شود.
- Commitها کوچک و توصیفی باشند. Force Push، بازنویسی تاریخچه و حذف/Reset شاخهٔ مشترک ممنوع است.
- اگر نوشتن مستقیم روی `main` مسدود شد، متوقف شو و مانع را گزارش کن؛ خودسرانه به Branch/PR نرو.
- Build، APK و Emulator نهایی فقط از Workflow دستی و با اجازهٔ مالک اجرا شوند.
- هیچ محتوایی بدون منبع رسمی و بازبینی آموزگار تأییدشده تلقی نشود.
- وضعیت جاری و Next Action فقط در همین فایل نگهداری شوند.
