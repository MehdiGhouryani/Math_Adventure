# نقطه شروع توسعه بعدی — Math Adventure v0.29.0

**آخرین نسخه:** `0.29.0` · **Android versionCode:** `29` · **تاریخ:** ۲۷ نوامبر ۲۰۲۶

## وضعیت کوتاه
- جهان اول: ۵ بخش کاری، ۷ درس، ۲۷ فعالیت Draft و ۱۸ Skill ID دارای Activity.
- ۱۰ renderer در Registry؛ Shared Lesson components، TTS فارسی مشروط، Hint/Feedback/Retry و شواهد به کد متصل شده‌اند.
- Room v5 و Local-First حفظ شده؛ Schema/Migration جدید ایجاد نشده.
- محتوای آموزشی هنوز نیازمند بازبینی آموزگار است.
- تست‌های Contract، Map، Domain، Static Foundation، SQLite و Asset PASS.
- Android Build به دلیل نبود Wrapper JAR رسمی و Android SDK Platform 37 مسدود است؛ APK وجود ندارد.

## فایل‌های انتقال
`IMPLEMENTATION_STATUS_V0.29_FA.md`, `QA_REPORT_V0.29_FA.md`, `WORLD_1_COMPLETION_REPORT_FA.md`, `BUILD_REPORT_FA.md`, `WORLD_1_CONTENT_MAP_FA.md`, `LESSON_CATALOG_V0.29_FA.md`, `COMPONENT_LIBRARY_REPORT_FA.md`, `UPDATED_EXECUTION_BACKLOG_FA.csv`.

## دستور ادامه
ابتدا blocker Build را در محیط Android SDK-enabled حل و `bash android/scripts/check-build-environment.sh` را با Wrapper رسمی معتبر اجرا کن. سپس `:app:compileDebugKotlin`, `:app:testDebugUnitTest`, `:app:assembleDebug` و Room/Compose instrumentation را اجرا کن. پس از آن QA واقعی دستگاه (RTL، Focus/TalkBack، Font Scale، اندازه صفحه و صدا) انجام شود. توسعه تعامل‌های ناقص و بازبینی آموزشی مطابق backlog ادامه یابد.

از نسخه `v0.29.0` ادامه بده؛ نسخه baseline دیگر v0.28.0 نیست. هیچ‌گاه Static PASS را به‌جای Build/Runtime PASS معرفی نکن و هیچ وضعیت Draft را تأییدشده یا Mastery اعلام نکن.
