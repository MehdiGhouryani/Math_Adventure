# وضعیت رسمی پروژه — Math Adventure v0.37.0

آخرین به‌روزرسانی: 2026-11-30

## وضعیت فاز ۴ — Accessibility، UX فارسی و متن دانش‌آموز

**وضعیت: پیاده‌سازی در `main` ثبت شده؛ گیت نهایی Android/Emulator هنوز در حال اجراست و فاز هنوز قطعی بسته اعلام نمی‌شود.**

- آخرین Commit کد/UI: `b888ca118ba5c13700ed58d52b858100bed0e78e`؛ همهٔ تغییرات مستقیم روی `main` و بدون Branch/PR ثبت شده‌اند.
- Contracts روی همین SHA: **PASS** — [Run 46351293856](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46351293856).
- Android روی همین SHA: [Run 46351293731](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46351293731) — آخرین مشاهده: job اصلی در JUnit در حال اجرا؛ Build و Emulator برای همین SHA هنوز تأیید نشده‌اند.
- اجرای نزدیک قبلی روی `08fd077aff5c745245c55a6cfdb9f25fa673cfe3`: JUnit، AndroidTest compile، Debug APK، checksum، upload و KSP schema registration همگی PASS؛ job جداگانهٔ Emulator در آخرین مشاهده هنوز در حال assemble تست بود.
- اصلاح assertion قدیمی رجیستری از عدد ثابت ۱۰ به مجموعهٔ دقیق ۱۳ شناسهٔ Renderer؛ JUnit جدید برای متن‌های Accessibility اضافه شد.
- بردهای شمارش، ترکیب/برداشتن، جفت‌سازی، دسته‌بندی و هندسه: contentDescription فارسی برای کنترل‌های سفارشی، stateDescription برای انتخاب/پرشدن، حذف شناسه‌های داخلی انگلیسی از گفتار، و ارقام فارسی برای شماره‌ها/مختصات.
- دکمه‌های افزایش/کاهش جدول نام مستقل و وابسته به ردیف دارند؛ کنترل‌های راهنما/داستان/بازگشت حداقل ۴۸dp و CTAهای اصلی حداقل ۵۶dp هستند.
- صفحات Home، Pilot، Lesson، نقشهٔ درس، مرور و وضعیت خطا برای رشد ارتفاع و Font Scale بزرگ سازگارتر شدند؛ محتوای طولانی در صفحهٔ خطا scroll می‌شود.
- RTL سراسری در `MainActivity` از قبل برقرار بود و حفظ شد. Instrumentation عرض ۳۶۰dp، RTL و Font Scale=۱٫۵ را بررسی می‌کند؛ اجرای Emulator آن هنوز pending است.
- Pilot sample: ۷ درس، ۴۱ Activity، ۴۹ Stage؛ ۴۰۱ فیلد کودک‌نما بررسی شد، حداکثر طول نهایی ۶۷ نویسه و رقم ASCII صفر. JSON معتبر و ساختار/Schema حفظ شده‌اند.
- `validate_student_text_density.py` اکنون حد ۸۰ نویسه، منع ارقام ASCII و شمار ۷/۴۱/۴۹ را enforce می‌کند؛ Contracts روی HEAD فعلی PASS است.
- Room v5، database version و Migrationها تغییر نکردند. آزمون میدانی TalkBack، RTL focus، contrast و Reduce Motion هنوز در backlog است.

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
