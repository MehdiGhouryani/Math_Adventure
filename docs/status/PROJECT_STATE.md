# وضعیت رسمی پروژه — Math Adventure v0.37.0

آخرین به‌روزرسانی: 2026-11-30

## وضعیت جاری — Phase 5 Release Hardening / گیت نهایی Phase 4

**آخرین SHA تولیدکنندهٔ Artifact و Build موفق پایه:** `7974680dd4d05abe9e5d9ccccca342dc30dcfad1`  
**Commit سخت‌سازی instrumentation و همگام‌سازی اولیهٔ وضعیت:** `5696a607ba0ba5b681a7eab6072a04cb15e02457`  
**Commit آخرین هماهنگ‌سازی QA:** `b484239b6352e4ea8bcf029ef263c0ac417fa54b`  
**نسخه:** Android `0.37.0` / `versionCode=37`  
**وضعیت:** سخت‌سازی و Build انتشار موفق؛ تست Android Emulator هنوز در حال اجراست. هیچ RC tag ساخته نشده است.

- **CI پس از ارتقای Node 24:** Contracts [Run 46353689525](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46353689525) شکست خورد؛ همهٔ کنترل‌ها تا Android foundation static PASS بودند و شکست از assertion قدیمی `gradle/actions/setup-gradle@v4` در validator ناشی شد، نه از کد Android. Android [Run 46353689624](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46353689624) هنگام آخرین مشاهده در JUnit بود. validator در این commit اصلاح می‌شود و اجرای تازه لازم است.
- **Android job:** PASS — [Run 46352122365](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46352122365). JUnit، Lint برای Debug/Release، کامپایل AndroidTest، Debug APK، Release APK با R8 و Resource Shrinking، checksumها، آپلود Artifact و ثبت KSP/Room schema همگی موفق شدند.
- **Android instrumentation:** اجرای قدیمی روی SHA `2c2ab47b3ba3a3e1b5f380c9ef0ed2f0323dcc71` در [Run 46351500882](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46351500882) با **۳۶/۳۶ تست PASS** کامل شد. اجرای جدید روی SHA سخت‌سازی/Node24 باید روی آخرین `main` هم موفق شود.
- **Artifact:** `math-adventure-android-apks` — [دانلود از اجرای CI](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46352122365). شامل Debug APK، Release unsigned APK و فایل‌های SHA-256 است.
- **Release:** R8 minification و resource shrinking فعال است؛ Lint خطاهای بحرانی را fail می‌کند. APK انتشار unsigned است و امضای Play/انتشار عمومی انجام نشده است.
- **KSP:** مرحلهٔ ثبت Snapshot واقعی Room موفق شد؛ Artifact این run روی SHA بالا ساخته شده است. آخرین HEAD باید پیش از Tag مجدداً کنترل شود تا push خودکار احتمالی schema از قلم نیفتد.
- **گیت Phase 4:** اصلاحات RTL، TalkBack semantics، کنترل‌های لمسی و Font Scale در کد ثبت شده‌اند؛ تأیید اجرای نهایی آن‌ها به تکمیل همین Emulator suite وابسته است.
- **محتوا:** ۷ درس، ۴۱ Activity و ۴۹ Stage هنوز Draft هستند و نیازمند تأیید آموزگارند؛ Build موفق به معنی تأیید آموزشی نیست.

### آخرین تغییرات Release Engineering
- Build type انتشار با `isMinifyEnabled=true` و `isShrinkResources=true`.
- فایل `android/app/proguard-rules.pro` برای Room/annotations اضافه شد؛ قواعد serializer reflection بدون وابستگی واقعی اضافه نشدند.
- اکشن‌های GitHub به نسخه‌های دارای Node 24 ارتقا یافتند تا هشدار deprecated شدن Node 20 برطرف شود.
- CI اکنون `lintDebug`، `lintRelease`، `assembleDebug`، `assembleRelease` و کامپایل AndroidTest را اجرا می‌کند.
- فقط پس از PASS شدن Contracts، تمام jobهای Android و Emulator روی آخرین SHA، Tag `v1.0.0-mvp-rc1` مجاز است.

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
