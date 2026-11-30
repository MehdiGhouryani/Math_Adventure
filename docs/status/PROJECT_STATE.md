# وضعیت رسمی پروژه — Math Adventure v0.37.0

آخرین به‌روزرسانی: 2026-11-30

## وضعیت فاز ۴ — Accessibility، UX فارسی و متن دانش‌آموز

**وضعیت: پیاده‌سازی روی `main` ثبت شده؛ گیت نهایی CI هنوز تأیید نشده است.**

- Commit پیاده‌سازی: `4781fbf5c235f5cf8566d0c050a13f6d9644073c`؛ بدون Branch یا PR.
- اجرای قبلی روی `b302c867b2e2fdb621ecf1a0de7d71881aec03a2`: Contracts PASS؛ Android به‌علت assertion قدیمی تعداد Rendererها (۱۰ به‌جای رجیستری ۱۳تایی) در JUnit شکست خورد.
- برای HEAD پیاده‌سازی `4781fbf` هنوز اجرای جدید Actions ثبت نشده و Combined Status خالی است؛ بنابراین JUnit، Build و Emulator روی این HEAD فعلاً NOT VERIFIED هستند.
- رجیستری تست اکنون به‌جای شمارش ثابت، مجموعهٔ دقیق ۱۳ شناسهٔ Renderer را کنترل می‌کند. تست JUnit جدید برای برچسب‌های فارسی Accessibility افزوده شد.
- تخته‌های شمارش، ترکیب/برداشتن، جفت‌سازی، دسته‌بندی و هندسه: برچسب فارسی برای هدف‌های تعاملی، وضعیت انتخاب/پرشدن و حذف شناسه‌های داخلی انگلیسی از گفتار دانش‌آموز.
- دکمه‌های افزایش/کاهش جدول اکنون نام فارسی وابسته به ردیف دارند؛ مختصات نقاط و شماره‌های گزینه/جفت با ارقام فارسی ارائه می‌شوند.
- کنترل‌های راهنما/داستان حداقل ۴۸dp؛ CTAهای اصلی حداقل ۵۶dp. صفحه‌های Home، Pilot، نقشهٔ درس و حالت خطا برای رشد ارتفاع و متن بزرگ سازگارتر شدند.
- RTL سراسری از قبل در `MainActivity` برقرار بود و حفظ شد. تست Instrumentation تازه، عرض ۳۶۰dp و Font Scale برابر ۱٫۵ را برای کنترل‌های شمارش بررسی می‌کند؛ اجرای آن هنوز منتظر CI است.
- متن‌های کودک‌نما در Pilot sample بازنویسی شدند: ۷ درس، ۴۱ Activity و ۴۹ Stage حفظ شده‌اند؛ ۴۰۱ فیلد قابل‌نمایش دانش‌آموزی بازبینی شد، طول هیچ‌کدام از ۸۰ نویسه بیشتر نیست و رقم لاتین باقی نمانده است.
- `validate_student_text_density.py` اکنون همین حدود، ارقام فارسی و شمار پوشش ۷/۴۱/۴۹ را نیز کنترل می‌کند. Schema و فیلدهای ساختاری تغییر نکرده‌اند.
- Room v5 و Migrationها دست‌نخورده‌اند. تأیید دستی TalkBack، RTL focus و font scaling روی دستگاه واقعی همچنان در backlog است.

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
- TalkBack و semantics بردهای تعاملی در کد تقویت شده‌اند؛ تست Instrumentation برای Font Scale=۱٫۵ و عرض ۳۶۰dp اضافه شده اما تا اجرای CI/دستگاه واقعی تأیید نشده است. RTL focus، Reduce Motion و contrast هنوز نیازمند آزمون میدانی‌اند.
- force-stop واقعی سیستم‌عامل و process-death خارج از بازگشایی دیتابیس به‌صورت مستقل آزموده نشده‌اند.

**یادداشت تاریخی:** متن بخش‌های Phase 3 در ادامه، snapshot وضعیت 2026-11-29 را حفظ می‌کند. وضعیت جاری Phase 4 در ابتدای این فایل ثبت شده است.
