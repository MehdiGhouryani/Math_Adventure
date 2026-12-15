# وضعیت پروژه و راهنمای ادامه — Math Adventure

**آخرین به‌روزرسانی:** ۱۶ دسامبر ۲۰۲۶  
**شاخهٔ کاری اصلی:** `main`  
**Commit ادغام PR #4:** `a600057b3d5c740c57874f685b1edc7d98e00c15`  
**Commit آماده‌سازی مأموریت P0:** `46e34483edc5b825912fc701d706e427883d33cd`
**Commit تکمیل معیارهای P1:** `d1461cece6ae19536bcdfde56aaf9d3606f3b956`
**Commit آخرین بازبینی دستورالعمل P1:** `cb5a27fcdecdd1b29dec0f333724220bb7a71a56`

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
- [x] اصلاحات کدنویسی شش شکست تاریخی و Guard شمار تست طبق گزارش مدل روی `main` ثبت شد؛ سه اجرای Contracts CI متوالی موفق‌اند.
- [x] بخش P1 در Playbook به سند اجرایی مستقل و دقیق متصل شد: `docs/implementation/P1_EXECUTION_GUIDE_V0.1_FA.md`.
- [x] دستورالعمل P1 شامل ۹ زیرمرحله، احراز نسخهٔ کتاب، ممیزی ۴۹ Stage/۴۱ Activity، Benchmark عملی حداقل ۳ محصول، UX کودک، Game Loop، شخصیت/صدا/حرکت، Design System، Prototype و Gateهای مستقل است.
- [x] `AGENTS.md` به‌روزرسانی شد تا مدل در هر کار P1 ملزم به خواندن دستورالعمل تخصصی باشد.
- [ ] گزارش کدنویسی P0 هنوز با Build/Lint/Domain JUnit و اجرای کامل Emulator تأیید نشده است؛ اجازهٔ صریح مالک برای Workflow نهایی دریافت نشده.
- [x] اجرای P1 در محدودهٔ ممیزی و طراحی مستقل آغاز شد.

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
- اصلاحات کدنویسی P0 طبق گزارش مدل انجام شده‌اند: دو Assertion، پیمایش تقارن و Guard پویا؛ ۳۱ تست Python و ۲۱ سناریوی Guard و بررسی‌های SQLite/Static گزارش شده‌اند. Contracts CI روی f0b33b9، fb91e1a و dadb5f0 موفق بوده است. این‌ها جای اجرای Android Runtime را نمی‌گیرند.
- **P0 هنوز Gate نهایی را نگذرانده است.** Build، Lint، Domain JUnit، ساخت/آپلود APK و اجرای کامل Room، Compose و Accessibility روی Emulator هنوز تأیید نشده‌اند. پیش از اجازهٔ صریح مالک هیچ Workflow نهایی اجرا نشود. پس از اجازه، هر دو ورودی `build_apk=true` و `run_instrumentation=true` طبق درخواست مالک اجرا و تمام شکست‌های احتمالی پیگیری شوند.
- **P1 در محدودهٔ طراحی مستقل مجاز است.** کارهای تحقیق، ممیزی Read-only و طراحی نیازمند اجرای Workflow دستی Android نیستند. P0 همچنان برای تغییر Runtime و ورود به P2 باز می‌ماند. مرجع اجرایی: [P1 Execution Guide](docs/implementation/P1_EXECUTION_GUIDE_V0.1_FA.md).
- هویت هدف کتاب در `GRADE1_COMPLETION_READINESS_V0.4_FA.md` به‌صورت C105، چاپ شانزدهم ۱۴۰۵، ۱۸۵ صفحهٔ فیزیکی و SHA-256 ثبت شده است؛ گزارش قدیمی Source Identity با V0.4 superseded شده. بااین‌حال PDF باینری در Git نیست و مدل اجرایی باید دسترسی واقعی خود به `aval-riazi-1405.pdf` را بررسی کند؛ اگر در محیطش موجود نبود، لینک رسمی C105 را امتحان و در صورت عدم دسترسی از مالک فایل بخواهد. راهنمای معلم هنوز دریافت نشده. PDF ثالث چاپ ۱۳۹۵ منبع معتبر این پروژه نیست.
- ترتیب ۲۵ بخش/صفحهٔ کتاب مرجع است؛ پنج World دسته‌بندی داخلی اپ و هفت Stage قالب کارکردی درون هر درس‌اند. تغییر ترتیب یا معرفی زودهنگام نماد ممنوع است.
- P1 باید همهٔ Pilot فعال را ممیزی کند، PA-01 تا PA-07 را تعیین تکلیف کند، حداقل سه اپ مرتبط را عملی Benchmark کند و Design System/Prototype/UX Spec قابل اجرا تحویل دهد. اگر مدل به دستگاه/نسخهٔ نصب‌شدهٔ رقبا یا کودک/متخصص دسترسی ندارد، محدودیت و اقدام لازم را صریح ثبت کند؛ مشاهده یا تأیید ساختگی ممنوع است. گیمینگ، شخصیت، صدا و انیمیشن باید هدفمند، کنترل‌پذیر و دسترس‌پذیر باشند.

## قواعد ثابت
- `AGENTS.md`، همین فایل و [Playbook](docs/implementation/GRADE1_IMPLEMENTATION_PLAYBOOK_V0.1_FA.md) اسناد کنترلی اصلی‌اند؛ [P1 Execution Guide](docs/implementation/P1_EXECUTION_GUIDE_V0.1_FA.md) قرارداد تخصصی اجرای P1 است.
- تمام تغییرات عادی مستقیماً روی `main` انجام شوند؛ پیش از هر Commit آخرین HEAD بررسی شود.
- Commitها کوچک و توصیفی باشند. Force Push، بازنویسی تاریخچه و حذف/Reset شاخهٔ مشترک ممنوع است.
- اگر نوشتن مستقیم روی `main` مسدود شد، متوقف شو و مانع را گزارش کن؛ خودسرانه به Branch/PR نرو.
- Build، APK و Emulator نهایی فقط از Workflow دستی و با اجازهٔ مالک اجرا شوند.
- هیچ محتوایی بدون منبع رسمی و بازبینی آموزگار تأییدشده تلقی نشود.
- وضعیت جاری و Next Action فقط در همین فایل نگهداری شوند.

## اجرای P1 · ۱۶ دسامبر ۲۰۲۶
مبنای مشترک تمام CSVها و نمونه‌ها ddb1de0aa36bbc9412d6e27dc72d164a54731d57، نسخه ۰٫۱، نویسنده Codex، پیش‌نویس بدون بازبین انسانی. P0_ANDROID_VERIFICATION_PENDING. برای مبنا push یا dispatch ثبت نشد. Contracts پیشین 49632743670 موفق بود.
- P1.0 · [P1_SCOPE](docs/curriculum/reports/P1_SCOPE.csv) از Pack و Navigation، ۷ درس، ۴۱ فعالیت، ۴۹ مرحله با ۳۵ فعالیت‌محور، ۱۸ مهارت و ۱۰ تعامل. ۵۴ فایل نامزد، ۶۳ نقشه شامل نسخه‌ها و ۳۳ مسیر QA جداست. UI Review نسخه ۰٫۳۶ و Blueprint معیار طراحی‌اند. مرجع شمارش Pack ۰٫۳۷ است. بعدی احراز PDF.
- P1.1 · [نقشه](docs/curriculum/production/data/README.md) با آزمون پوشش ۱۷۵ صفحه، ۲۵ بخش، ۵۲ مهارت و ۴۱ فعالیت. سه پیوند خارج بخش. PDF درخواست شد، Gate A باز. بعدی ممیزی.
- P1.2 · [ممیزی](docs/curriculum/reports/P1_ACTIVE_PILOT_AUDIT_V0.1_FA.md) برای ۴۹ مرحله و ۴۱ فعالیت. ۱۰ اصلاح محدود، ۱۷ بازطراحی، ۷ تفکیک و ۷ تعویق. validate_contracts و test_stage_activity_order موفق، چرخه و رأی آموزگار باز. بعدی پژوهش و مشاهده.
- P1.3 · [Benchmark](docs/research/P1_PRODUCT_BENCHMARK_V0.1_FA.md) و دفتر شواهد. سه اجرای وب، هفت مرور اسنادی. صدا و Resume رقبا تأیید نشد. بعدی مسیر کودک.
- P1.4 · [مسیر کودک](docs/design/P1_CHILD_UX_SPEC_V0.1_FA.md) از ۸ مسیر اصلی Navigation، حالت‌های داخلی و ۸ سناریو. استقلال کودک سنجیده نشده. بعدی بازی، حرکت و صوت.
- P1.5 · [بازی و صوت](docs/design/P1_GAME_LOOP_FA.md) شش تصویر بازبینی شد، Point و Celebrate از نظر بصری با نام‌ها ناسازگارند. بازبین هنری لازم است. بعدی نمونه مستقل.
- P1.6 · [نمونه و توکن‌ها](docs/design/P1_DESIGN_SYSTEM_AND_PROTOTYPE_V0.1_FA.md)، Playwright روی Chromium 131 در سه پیکربندی موفق. ارزیابی دستگاه و انسان باز. بعدی ارزیابی سناریوها.
- P1.7 · [ارزیابی و ۹ کار](docs/design/P1_DESIGN_SYSTEM_AND_PROTOTYPE_V0.1_FA.md) آزمون جهت LTR در RTL، بازیابی و خاموشی در سه اجرا موفق. آزمون کودک انجام نشده، رأی آموزگار باز. بعدی Gate.

### سابقهٔ Gate در P1.8 پیش از دریافت فایل

- **P1_BLOCKED** به دلیل نبود بازخوانی چاپ هدف و رأی تخصصی. P0_ANDROID_VERIFICATION_PENDING مستقل است. هیچ تغییر Android، Room، Pilot Pack، Progress یا اجرای Build و Emulator انجام نشد. P2 شروع نشده است.
- **A باز**. [کنترل قابل تکرار](docs/curriculum/reports/check_p1.py) با Python 3.10+ روی ۷ درس، ۴۹ مرحله، ۴۱ فعالیت، ۲۵ بخش، ۱۷۵ صفحه، ۵۲ مهارت و سه تعارض موفق بود. NOT_REVIEWED_IN_CURRENT_RUN برای PDF. هیچ صفحه یا واژه و نمادی از این اجرا تأیید نگرفت. PA-01 تا 07 تصمیم طراحی دارند، تأیید آموزگار ندارند.
- **B شواهد طراحی گردآوری شد**. سه تعامل واقعی با وب، هفت مرور اسنادی، سفر کودک و قواعد دسترسی ثبت شدند. مشاهده شنیداری، ادامه رقبا و دستگاه Android در محدوده مشاهده نبودند.
- **C باز**. طرح اولیه، حلقه تعاملی و آزمون مرورگر موفق، آزمون انسانی انجام نشده است. بازبینی آموزگار و UX لازم است. برنامه رضایت و ارزیابی کودک برای P4 و P8 در سند نمونه است.
- **کنترل‌ها**. validate_grade1_curriculum_map، validate_lesson_stage_maps، test_visual_assets، سه آزمون test_curriculum_source_trace_audit و git diff --check موفق. Contracts به ترتیب P1.0 تا P1.7 موفق روی 31530cb/49642370487، 81d2cd7/49642639507، fc02db0/49642965909، e4fc644/49643531851، 82b8825/49643702994، 38ea3dc/49643897436، 68ab0fa/49644503020، 4bea980/49644768092.
- P1.8 · اقدام بعدی در همین فاز، دریافت PDF چاپ ۱۴۰۵ و راهنمای معلم، تطبیق تصویر صفحه‌ها و اخذ رأی مستند متخصص روی ماتریس و نمونه. پس از رفع تعارض‌ها Gate دوباره ارزیابی شود.

### وضعیت جاری پس از دریافت منبع P1.8 · ۱۶ دسامبر ۲۰۲۶

- فایل کاربر با SHA-256 ثبت‌شده در V0.4، اندازه و ۱۸۵ صفحه یکسان است. شناسنامهٔ صفحهٔ ۳ چاپ شانزدهم ۱۴۰۵ را تأیید می‌کند. مانع دسترسی به کتاب رفع شد. [مرجع تألیفی ۱۷۵ صفحه](docs/product/references/C105_PAGE_GUIDE_FA.md) از روی متن و مرور تصویری ثبت شد. مرجع اولیه در 1332368 ثبت شد.
- [نقشه](docs/curriculum/production/data/README.md) و [ممیزی](docs/curriculum/reports/P1_ACTIVE_PILOT_AUDIT_V0.1_FA.md) جای ارقام تاریخی منبع را می‌گیرند. ۱۷۵ شرح صفحه، ۱۶۶ پیوند جزئی و ۷ پیوند فاقد شاهد روشن از ۱۷۳ رابطهٔ بخش و مهارت. ۱۳ تعارض و ۲۸ همخوانی جزئی در ۴۱ فعالیت. شماره‌های بخش ۳ و شرح ۱۵ تا ۱۸ اصلاح شد. ۸۳ محور افقی و ۹۸ محور عمودی دارد، بدون تأیید تمرین‌های تألیفی.
- check_p1، validate_world1_page_level_source_trace، validate_native_finger_tally_preview، validate_grade1_curriculum_map، validate_lesson_stage_maps، validate_contracts، ۳۱ unittest و git diff --check موفق. اخطار چرخهٔ CNT-006 و NUM-008 پابرجاست.
- **P1_BLOCKED** به دلیل تعارض‌های آموزشی حل‌نشده، هفت پیوند بی‌شاهد و نبود بازبینی انسانی. بعدی داوری موارد با آموزگار و راهنمای معلم چاپ متناظر، به‌ویژه CMP-002، زمان نمادها و پیش‌نیاز ده‌تایی. آزمون کودک انجام نشده است. P0_ANDROID_VERIFICATION_PENDING. تغییری در Android و دادهٔ فعال ایجاد نشد. P2 شروع نشد.
