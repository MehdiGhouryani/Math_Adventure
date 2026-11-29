# وضعیت رسمی پروژه — Math Adventure v0.37.0

آخرین به‌روزرسانی: 2026-11-29

## وضعیت فاز ۲

**بسته‌شدن فنی: PASS**

- Branch فعال: `main`
- Baseline کد اعتبارسنجی‌شده: `4522dc09230861b10b86afff4ebc4ef5117f384f`
- Contracts / Repository Checks: PASS — [Run 46280245100](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46280245100)
- Android Build، JVM Unit Tests و AndroidTest Compilation: PASS
- Room + Compose Instrumentation روی Emulator: **35/35 PASS** — [Run 46280245128](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46280245128)
- APK Debug تولید و Artifact آن ذخیره شده است. SHA-256:
  `1da9a1015dc9756eb974235760ed9e7acf0ccfc14cf1815f24da22adc5416cc0`

جزئیات کامل CI، Toolchain، ممیزی Room، Source Set تست‌ها و موارد باز در [گزارش QA و Build](LATEST_QA_AND_BUILD_REPORT.md) آمده است.

## خط مبنای محصول

- نسخهٔ Android: 0.37.0؛ versionCode=37.
- Content Release: `world-1-0.37.0-draft-001`.
- دامنهٔ فعال: World 1، پنج بخش، ۷ درس، ۴۱ Activity، ۱۸ Skill ID پایلوت، ۱۰ Renderer، ۴۹ Stage و Room v5.
- پلتفرم: Android Native با Kotlin و Jetpack Compose؛ ذخیره‌سازی Local-First از طریق Room/SQLite.
- Parent/Auth، Backend، PostgreSQL، CMS و Remote Sync در دامنهٔ فعال MVP نیستند.

## Toolchain تأییدشده

AGP 9.3.3، Gradle 9.7.0، Kotlin 2.4.20، KSP 2.3.14، JDK 17، SDK Platform 37، Build Tools 36.0.0 و Room 2.8.5. Gradle Wrapper رسمی، checksum و launcher در CI بررسی می‌شوند.

## وضعیت داده و Runtime

- Room schema نسخهٔ ۵ است؛ Session، Attempt، Completion، Interaction Draft و Review Draft در جداول محلی مستقل نگهداری می‌شوند.
- عملیات چندجدولی Repository تراکنشی‌اند؛ مسیر Migration از v1 تا v5 در تست‌های SQLite و Android Instrumentation بررسی شده است.
- بازیابی Session، Draft و Feedback پس از بازشدن مجدد دیتابیس تست شده است.
- Snapshotهای JSON نسخه‌دار Room هنوز در `android/app/schemas/` ثبت نشده‌اند؛ پیش از تغییر بعدی Schema در فاز ۳ باید تولید و بازبینی شوند.
- نشست‌های قدیمی index-based نسخهٔ v0.36 حذف نشده‌اند؛ انتقال با شناسهٔ پایدار Activity همچنان تصمیم/کار مستقل است.

## آمادگی ورود به فاز ۳

فاز ۲ از نظر Toolchain، Build، Contracts، JVM Tests و Emulator Instrumentation بسته شده است. ورود به فاز ۳ امکان‌پذیر است؛ اما این موارد همچنان باز هستند و نباید با PASS شدن CI اشتباه گرفته شوند:

1. تولید و ثبت Room schema snapshots و افزودن پوشش Migration مبتنی بر Snapshot.
2. ادغام یا حذف ساختاری harness قدیمی `*Checks.kt` پس از انتقال کامل تست‌های لازم به JUnit.
3. اجرای TalkBack، RTL focus، Font Scale، Contrast، Reduce Motion و تست lifecycle روی دستگاه واقعی.
4. بازبینی آموزگار برای محتوای Draft شامل ۴۱ Activity و ۴۹ Stage و آزمون هدایت‌شده با کودک/آموزگار.
5. بررسی انتقال نشست‌های قدیمی index-based با Activity ID پایدار؛ بدون حذف دادهٔ تاریخی.

## محدودیت‌های آموزشی و انتشار

- تمام ۴۹ محتوای Stage و محتوای آموزشی World 1 همچنان Draft و نیازمند بازبینی آموزگارند.
- چرخهٔ Skill Graph یعنی MA-G1-CNT-006 ↔ MA-G1-NUM-008 عمداً بدون اصلاح نگه داشته شده و نیازمند تصمیم متخصص آموزش است.
- آزمون force-stop واقعی سیستم‌عامل و تأیید کامل دسترس‌پذیری روی دستگاه فیزیکی هنوز انجام نشده است.

**تصمیم:** تیم می‌تواند وارد فاز ۳ شود؛ اما وضعیت «آمادهٔ انتشار عمومی» هنوز صادر نشده است.
