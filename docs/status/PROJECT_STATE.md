# وضعیت رسمی پروژه — Math Adventure v0.37.0

آخرین به‌روزرسانی: 2026-11-30

## وضعیت جاری — گام ۳: تعمیم تجربهٔ باغچه به رندرها و مسیر World 1

**آخرین Commit کد/تست:** 5b0585d3d5ffa90e143a5cb8b7e88df93512c7bf روی main.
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
