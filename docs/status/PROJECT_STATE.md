# وضعیت رسمی پروژه — Math Adventure v0.37.0

آخرین به‌روزرسانی: 2026-11-30

## وضعیت جاری — Phase 5 Release Hardening و Sprint بصری گام ۲

**آخرین Commit کد:** `a3a0590e85ee014aba6fb415dc526081ce2341d1`  
**Branch:** `main` · **نسخهٔ Android:** `0.37.0`

### گیت گام ۱ — تأییدشده
- Run #93، Commit `783c110ef6b4b2ee7c292a4646b5a251e735b21b`: [Android pilot build](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46426278949) و [Contracts](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46426278812) هر دو PASS شدند.
- Android Job و Room Instrumentation هر دو PASS؛ AndroidJUnitRunner برابر **38/38 تست PASS** ثبت کرد. Lint، کامپایل AndroidTest، ساخت Debug و unsigned Release APK، checksum و Room schema registration نیز موفق بودند.

### گام ۲ — هسته شمارش در Pilot تولیدی
- مرجع تولیدی: `PilotActivityScreen` + `ActivityPromptRenderer` + `ui/activities/CountingActivityRenderers.kt` + `pilot_pack_01.sample.json`. مسیر Preview مستقل جایگزین مسیر Pilot نشده است.
- **a1 / a5:** مهره‌ها و برگ‌ها از `TactileMathToken` استفاده می‌کنند؛ شمارهٔ ترتیب لمس با رقم فارسی روی شیء ظاهر می‌شود و `CountProgressTray` سینی شمارش را هم‌زمان پر می‌کند. لمس همچنان مسیر اصلی و کافی تکمیل است.
- **a2:** پنج برگ در بوم باغچه با بردار برگ لایه‌دار، رنگ/سایهٔ گیاهی و حالت بررسی/برجسته‌سازی قابل لمس نمایش داده می‌شوند. لمس برگ فقط حالت بررسی را عوض می‌کند و پاسخ عددی را ارسال نمی‌کند.
- **a3:** سه مهره در خوشهٔ دیداری خلوت با هدف لمسی بزرگ نمایش داده می‌شوند؛ گزینه‌های عددی فارسی همچنان دکمه‌های لمسی ۶۰dp هستند.
- **a4:** قاب چوبی پنج‌خانه با مرزبندی روشن، پرشدن پله‌ای در حالت عادی و نمایش مستقیم در `LocalReduceMotion=true` ساخته شد؛ تعداد خانه‌های پر به فارسی و در semantics قابل فهم است.
- **PilotActivityScreen:** وضعیت عادی/لمس به `idle/point`، Hint به `hint`، پاسخ نادرست به `surprise` همراه Gentle Shake ملایم موجود، پاسخ درست به `success` و انتقال `a5` به `celebrate` متصل شد. `WorldStageProgressBar` مسیر تولیدی همچنان حفظ شده است.
- برگ و مهره از نظر شکل، رنگ، سایه و بافت بصری متمایزند. همهٔ حرکت‌ها از Motion مشترک تبعیت می‌کنند؛ در Reduce Motion پرشدن قاب مستقیم و Bounce متوقف می‌شود.
- Drag اضافه یا اجباری نشده؛ هیچ Streak، جان، سکه، فروشگاه، Loot Box یا Leaderboard ساخته نشده است.
- `ActivityAnswerEvaluator`، `ActivityRendererRegistry`، قراردادهای `contracts/`، پاسخ‌های Pilot Pack، Room v5 و Migrationها بدون تغییر شکستنده باقی مانده‌اند.

### تست و CI گام ۲
- چهار تست Compose به `DomainActivityBoardsTest` افزوده شد:
  1. `countingSequenceShowsPersianTapOrderAndProgressForBeadsAndLeavesWithReduceMotion`
  2. `fiveFrameFillsImmediatelyWithReduceMotionAndKeepsNumberChoiceTappable`
  3. `subitizingClusterUsesLargePersianNumberChoicesOnProductionPromptPath`
  4. `gardenLeafInspectionDoesNotConsumeAnswerAndNumberChoiceStillSubmits`
- Validator Android Foundation اکنون کامپوننت‌های جدید `CountProgressTray`، `GardenCountTotalBoard`، `SubitizingDotsBoard`، `FiveFrameBoard` و سیاست Bounce/Reduce Motion را کنترل می‌کند.
- Contracts Run #95 روی Commit `a3a0590`: [PASS](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46464924524).
- Android Job در Run #95: **PASS کامل** — JUnit، Lint، کامپایل AndroidTest، Debug/unsigned Release APK، checksum هر دو APK، Artifact و KSP Room schema registration موفق شدند. [Run 46464924409](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46464924409).
- Job دوم `room-instrumentation` در Run #95 هنوز در حال اجرای تست‌های Room/Compose/Accessibility روی Emulator است؛ نتیجه و تعداد نهایی تست‌ها تا پایان آن اعلام نمی‌شود. خط مبنای تأییدشدهٔ Step 1 برابر 38/38 بود.
- محتوای آموزشی ۷ درس، ۴۱ Activity و ۴۹ Stage همچنان Draft و نیازمند تأیید آموزگار است. APK Release unsigned است و Tag انتشار ساخته نشده است.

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
