# فهرست بسته تحویل — Math Adventure v0.30.0

این بسته، سورس کامل پروژه Native Android است که مستقیماً از بسته کامل `MathAdventure_v0.29.0.zip` ادامه یافته؛ Patch نیست.

## ساختار پکیج
- پوشه ریشه پروژه: `Math_Adventure_Project_v0.30/`.
- مبنا: `MathAdventure_v0.29.0.zip`؛ هیچ فایل کاری از `v0.28.0` به‌عنوان مبنا استفاده نشده است.

## سورس و Runtime
- `android/`: سورس Kotlin/Jetpack Compose، پیکربندی Android، wrapper scripts و properties.
- `android/app/src/main/assets/`: Pilot Pack جهان اول، Curriculum Map و Skill Graph.
- `android/app/src/main/res/drawable-nodpi/`: دارایی‌های موجود ۶ ژست ماسکات، ۵ تصویر جهان و foreground PNG لانچر؛ دارایی‌های Baseline حفظ شده‌اند.
- `contracts/` و `04_Technical_Documentation/contracts/`: قرارداد canonical و snapshot همگام Pilot Pack.
- `08_Implementation_Plan/backlog/`: backlogهای بخش/مهارت همگام‌شده با Runtime activities.

## مستندات نسخه
- `CHANGELOG_FA.md`
- `IMPLEMENTATION_STATUS_V0.30_FA.md`
- `QA_REPORT_V0.30_FA.md`
- `WORLD_1_COMPLETION_REPORT_V0.30_FA.md`
- `WORLD_1_COMPLETION_REPORT_FA.md` (نسخه قبلی، برای سابقه)
- `WORLD_1_CONTENT_MAP_FA.md`
- `LESSON_CATALOG_V0.29_FA.md` (کاتالوگ مبنای نگه‌داری‌شده)
- `COMPONENT_LIBRARY_REPORT_FA.md`
- `COMPONENT_CATALOG_V0.30_FA.md`
- `UPDATED_SOURCE_COVERAGE_V0.29_FA.md` (ردیابی مبنا)
- `ASSET_MANIFEST_V0.29_FA.md` (دارایی‌های Runtime تغییر نکرده‌اند)
- `BUILD_REPORT_V0.30_FA.md`
- `UPDATED_EXECUTION_BACKLOG_FA.csv`
- `WORLD_1_TRACEABILITY_MATRIX.csv`
- `ANDROID_RUNTIME_REPORT_V0.30_FA.md`
- `INTERACTION_COMPLETION_REPORT_FA.md`
- `FILE_CHANGE_MANIFEST_V0.30_FA.md`
- `MANIFEST_SHA256_V0.30.txt`
- `MANIFEST_SHA256_V0.29.txt` (تاریخی)

## دامنه نسخه
۵ بخش، ۷ درس، ۲۷ فعالیت و ۱۸ Skill ID در جهان اول؛ تمام محتوا Draft و نیازمند بازبینی آموزگار است. چهار جهان دیگر در Scope این Release نیستند.

## Build
JDK 21 و Gradle 9.8.2 distribution pin بررسی شده‌اند. Wrapper JAR و Android SDK Platform 37 در محیط موجود نیستند؛ بنابراین APK ساخته نشده و Build واقعی هنوز تأیید نشده است. Workflow آماده شده اما روی GitHub اجرا نشده؛ جست‌وجوی repositoryهای متصل با نام `Math Adventure` و `MathAdventure` نتیجه‌ای نداشت. جزئیات: `BUILD_REPORT_V0.30_FA.md` و `QA_REPORT_V0.30_FA.md`.

**نسخه سورس:** 0.30.0 / `versionCode 30`.
