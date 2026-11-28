# فهرست بسته تحویل — Math Adventure v0.37.0

این بسته سورس کامل پروژه است که مستقیماً از آرشیو کامل بارگذاری‌شدهٔ `MathAdventure_v0.36.0.zip` ادامه یافته است؛ بستهٔ تحویل Patch-only نیست.

## تغییرات اصلی این بسته
- اجرای فعالیت‌ها براساس ترتیب canonical هفت مرحله در `stageMap`.
- اعتبارسنجی پوشش کامل و یکتای Activityها، تطابق `stageId` و ترتیب `LessonContent.activityIds`.
- حذف صحنهٔ داستانی تکراری از بوم فعالیت؛ Scene در معرفی درس و Story Card باقی است.
- افزودن تست‌های Unit، Kotlin domain checks، Android asset integration و Python/CI contract test.
- ارتقای Android version به 0.37.0 و Content Release به `world-1-0.37.0-draft-001`.

## ساختار پکیج
- `Math_Adventure_Project_v0.37/`: ریشه سورس کامل.
- `android/`: سورس Kotlin / Jetpack Compose و تست‌ها.
- `android/app/src/main/assets/`: Pilot Pack، Curriculum Map و Skill Graph.
- `04_Technical_Documentation/` و `08_Implementation_Plan/`: مستندات فنی و اجرایی Baseline.
- `04_Visual_Assets/`: دارایی‌ها و مراجع طراحی.
- `QA_REPORT_V0.37_FA.md`، `ANDROID_BUILD_REPORT_V0.37_FA.md` و `IMPLEMENTATION_STATUS_V0.37_FA.md`: گزارش‌های این نسخه.
- `CONTENT_RELEASE_MIGRATION_V0.37_FA.md`: توضیح رفتار Sessionهای نسخهٔ قبلی.
- `MANIFEST_SHA256_V0.37.txt`: هش فایل‌های بسته.

## تست و محدودیت
- تست‌های قرارداد، محتوای مرحله، Curriculum، دارایی‌ها، SQLite، Android Foundation static و domain smoke اجرا و PASS شده‌اند.
- Android Gradle/Compose Build به علت نبود Gradle Wrapper JAR رسمی و Android SDK در محیط اجرا نشد؛ APK داخل بسته ارائه نشده است.
- محتوای آموزشی هنوز Draft و نیازمند بررسی آموزگار است.
