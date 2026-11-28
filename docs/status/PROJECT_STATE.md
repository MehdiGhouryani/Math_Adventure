# وضعیت رسمی پروژه — Math Adventure v0.37.0

## خط مبنا
- نسخهٔ Android: 0.37.0؛ versionCode=37.
- Content Release: world-1-0.37.0-draft-001.
- دامنهٔ فعال: World 1، پنج بخش، ۷ درس، ۴۱ Activity، ۱۸ Skill ID پایلوت، ۱۰ Renderer، ۴۹ Stage و Room v5.
- پلتفرم: Android Native با Kotlin و Jetpack Compose؛ ذخیره‌سازی محلی SQLite از طریق Room.
- دامنهٔ MVP عمداً Local-First و Child-First است؛ Parent/Auth، Backend، PostgreSQL، CMS و Remote Sync در مسیر فعال نیستند.

## تغییر اصلی v0.37
StageMap هفت‌مرحله‌ای مرجع canonical ترتیب Activityهای هر درس است. Repository فعالیت‌ها را پس از Decode بر اساس توالی StageMap مرتب می‌کند؛ ترتیب خام JSON به‌تنهایی منبع اجرای درس نیست. Validator پوشش کامل و بدون تکرار، تطابق مالکیت Stage و ترتیب درس را کنترل می‌کند.

## وضعیت داده و تجربه
- شناسه‌های Skill و Activity، evaluatorها و Room schema v5 حفظ شده‌اند.
- نشست‌های قدیمی v0.36 در Room حذف نشده‌اند؛ اما به‌علت تغییر ترتیب index-based، v0.37 آن نشست‌ها را خودکار resume نمی‌کند. هر راهکار انتقال باید بر اساس Activity ID طراحی و جداگانه آزموده شود.
- تجربهٔ کودک در مراحل ابتدایی بصری و کم‌متن است؛ توضیح کامل در مدل محتوا/semantics باقی می‌ماند و صوت اختیاری است.
- تصویرهای داستانی در معرفی درس و Story Card استفاده می‌شوند؛ بوم فعالیت بر محرک اختصاصی همان Activity متمرکز می‌ماند.
- چرخهٔ منبعی Skill Graph یعنی MA-G1-CNT-006 ↔ MA-G1-NUM-008 عمداً بدون اصلاح نگه داشته شده و نیازمند تصمیم متخصص آموزش است.

## محدودیت‌های انتشار
- تمام ۴۹ محتوای Stage و محتوای آموزشی World 1 همچنان Draft و نیازمند بازبینی آموزگارند.
- بازبینی با کودک/آموزگار، TalkBack واقعی، RTL focus، مقیاس فونت، دسترس‌پذیری و عملکرد روی دستگاه واقعی تکمیل نشده است.
- Android Build در محیط نویسندگی Blocked است: Gradle Wrapper JAR رسمی حاضر نیست و ANDROID_HOME/ANDROID_SDK_ROOT تنظیم نشده‌اند. بنابراین APK یا موفقیت Native Runtime ادعا نمی‌شود.

جزئیات آزمون‌ها و محدودیت محیط در [گزارش جامع QA و Build](LATEST_QA_AND_BUILD_REPORT.md)، و اولویت اقدام‌ها در [بک‌لاگ جاری](CURRENT_BACKLOG.md) نگهداری می‌شود.
