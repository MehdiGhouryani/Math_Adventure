# Manifest تغییر فایل‌ها — v0.30.0

مبنای مقایسه: فایل کامل `MathAdventure_v0.29.0.zip` با پوشه `Math_Adventure_Project_v0.29/`؛ مقایسه در سطح مسیر نسبی و SHA-256 انجام شده است.

- تعداد فایل Baseline: 353
- تعداد فایل نسخه کاری نهایی پیش‌بینی‌شده: 367
- فایل افزوده: 14
- فایل حذف‌شده: 0
- فایل موجود تغییر‌یافته: 21
- در ZIP مبنا `.git` وجود نداشت؛ بنابراین این گزارش مقایسه فایل‌به‌فایل است و ادعای commit/history ندارد.
- فایل‌های Cache/Build، `local.properties` و `gradle-wrapper.jar` وارد خروجی نشدند؛ Wrapper JAR با اسکریپت رسمی و checksum در محیط شبکه‌دار/CI دریافت می‌شود.

## فایل‌های افزوده
- `ANDROID_RUNTIME_REPORT_V0.30_FA.md`
- `BUILD_REPORT_V0.30_FA.md`
- `COMPONENT_CATALOG_V0.30_FA.md`
- `FILE_CHANGE_MANIFEST_V0.30_FA.md`
- `IMPLEMENTATION_STATUS_V0.30_FA.md`
- `INTERACTION_COMPLETION_REPORT_FA.md`
- `MANIFEST_SHA256_V0.30.txt`
- `QA_REPORT_V0.30_FA.md`
- `WORLD_1_COMPLETION_REPORT_V0.30_FA.md`
- `WORLD_1_TRACEABILITY_MATRIX.csv`
- `android/app/src/androidTest/java/com/mathadventure/app/ui/DomainActivityBoardsTest.kt`
- `android/app/src/main/java/com/mathadventure/app/core/learning/InteractiveActivityEngines.kt`
- `android/app/src/test/InteractiveActivityEngineChecks.kt`
- `android/scripts/bootstrap-gradle-wrapper.sh`

## فایل‌های حذف‌شده
- هیچ فایل سورس/Asset از نسخه مبنا حذف نشده است.

## فایل‌های موجود تغییر‌یافته
- `.github/workflows/android.yml`
- `CHANGELOG_FA.md`
- `DELIVERY_CONTENTS_FA.md`
- `MANIFEST_SHA256.txt`
- `NEXT_CHAT_HANDOFF_FA.md`
- `PROJECT_STATE_FA.md`
- `README.md`
- `UPDATED_EXECUTION_BACKLOG_FA.csv`
- `VERSION.txt`
- `android/app/build.gradle.kts`
- `android/app/src/androidTest/java/com/mathadventure/app/data/progress/PilotProgressPersistenceTest.kt`
- `android/app/src/main/java/com/mathadventure/app/data/progress/PilotProgressRepository.kt`
- `android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotSessionViewModel.kt`
- `android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt`
- `android/app/src/main/java/com/mathadventure/app/ui/DomainActivityRenderers.kt`
- `android/app/src/main/java/com/mathadventure/app/ui/LessonExperienceComponents.kt`
- `android/app/src/main/java/com/mathadventure/app/ui/MathAdventureApp.kt`
- `android/app/src/test/ActivityAnswerEvaluatorChecks.kt`
- `android/gradle/libs.versions.toml`
- `android/scripts/test-domain.sh`
- `scripts/validate_android_foundation.py`

## کنترل بسته‌بندی
- مسیرهای نسبی پروژه حفظ شده‌اند؛ تنها نام پوشه ریشه از `Math_Adventure_Project_v0.29` به `Math_Adventure_Project_v0.30` تغییر کرده است.
- Room v5، assets قبلی و فایل‌های Gradle موجود حفظ شده‌اند؛ Wrapper JAR چون در مبنا وجود نداشت و دریافت رسمی از این محیط ممکن نشد، جعل/جایگزین نشده است.
- `MANIFEST_SHA256_V0.30.txt` تمام فایل‌های نهایی را (به‌جز خود فایل manifest برای جلوگیری از recursion) با SHA-256 فهرست می‌کند.
