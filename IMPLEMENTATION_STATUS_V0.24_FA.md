# وضعیت پیاده‌سازی Math Adventure — v0.24.0

## دامنه فعال
MVP کودک‌محور Local-First برای ریاضی پایه اول؛ Android Native با Kotlin و Jetpack Compose، SQLite از طریق Room. Parent Identity/OTP/JWT، Backend/PostgreSQL، CMS و Cloud Sync خارج از محدودهٔ فعال و deferred هستند.

## قابلیت‌های فعال در سورس
- ۷ فعالیت آزمایشی در ۵ درس و ۶ renderer مجاز.
- Learning Trail، Feedback Engine و Adaptive Learning Support محافظه‌کارانه.
- حالت مستقل «تمرین دوباره» برای انتخاب دستی فعالیت‌های انتشار فعلی.
- Room v5 شامل نشست، تکمیل، تلاش و draft اصلی به‌علاوهٔ دو جدول مستقل تلاش‌ها و draftهای مرور.
- draft و تعداد راهنمایی مرور جداگانه بازیابی می‌شوند؛ پاسخ نادرست قبلی می‌تواند feedback را بازسازی کند.
- مرور به مسیر اصلی advance نمی‌کند و داده‌های آن وارد Learning Trail، Skill Evidence یا Adaptive Support اصلی نمی‌شوند.

## مدل داده
- `pilot_sessions`, `completed_activities`, `activity_attempts`, `activity_drafts`: داده‌های مسیر اصلی.
- `review_attempts`: تاریخچهٔ مستقل پاسخ‌های مرور.
- `review_drafts`: state موقت مرور با کلید بسته/انتشار/فعالیت.
- Migration جدید: `4→5`; مهاجرت‌های قدیمی v1→v4 حفظ شده‌اند.

## اصول محصول
هیچ mastery، درصد، رتبه یا قفل مسیر تولید نمی‌شود. مرور آزاد، اختیاری و بدون محدودیت تلاش است. تلاش‌های مرور فعلاً عمداً از شواهد مسیر اصلی جدا هستند.

## اعتبارسنجی اجراشده
- Contract validation — PASS.
- Pure Kotlin domain / feedback / trail / adaptive checks — PASS.
- Android Local-First static validation — PASS.
- SQLite migration and isolation check v1→v5 — PASS.
- Room instrumentation test source — اضافه شده؛ اجرا نشده.

## موارد تأییدنشده
Android Gradle Build/Sync، APK، Compose runtime، Gradle JUnit، Room instrumentation روی Emulator/دستگاه، layout واقعی، TalkBack و بررسی دسترس‌پذیری تأیید نشده‌اند. این محیط Android SDK/Emulator در دسترس نداشت و Gradle bootstrap قبلی نیز به‌دلیل محدودیت DNS انجام نشده بود.

## محدودیت محتوایی
Pilot Pack شامل ۷ فعالیت و Skill Graph شامل ۵۲ skill در ۲۵ بخش است؛ هر دو `draft` و نیازمند بازبینی آموزگار پایه اول‌اند. چرخهٔ منبع `MA-G1-CNT-006 ↔ MA-G1-NUM-008` حفظ و گزارش شده و خودکار اصلاح نشده است.
