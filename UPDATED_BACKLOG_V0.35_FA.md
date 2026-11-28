# Backlog ادامه توسعه — پس از v0.35.0

## P0 — Android Build/Runtime
1. دریافت Gradle Wrapper JAR رسمی 9.8.2 و تطبیق checksum مورد تأیید؛ سپس فعال‌سازی ANDROID_HOME/ANDROID_SDK_ROOT و نصب SDK Platform 37 / Build Tools 37.0.0.
2. اجرای `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug` و `connectedAndroidTest`؛ هیچ‌کدام در این نسخه ادعای PASS ندارند.
3. نصب APK واقعی روی Emulator/device و اجرای مسیر Home → World → Section → Lesson → Stage → Activity → Feedback → Result → Progress.
4. اجرای Compose UI testهای موجود Pattern Choice و Story Choice و افزودن تست برای Journey strip، راهنمای بازشونده، CTA ثابت و ترتیب لمس نمایشی.

## P0 — UX تحقیق و تأیید کودک/آموزگار
5. بازبینی ۴۹ Stage و تمام Prompt/Hint/Feedback و ۱۴ Activity تازه توسط آموزگار پایه اول؛ تا آن زمان همه محتوا Draft بمانند.
6. انجام آزمون usability هدایت‌شده با آموزگار/کودک و رضایت والدین/سازمان مربوط؛ بررسی درک نشانگرهای مرحله، کمک‌خواهی و پیام‌های اصلاحی. هیچ کاربر آزمایشی در v0.35 بررسی نشده است.
7. اجرای TalkBack، RTL focus order، Font Scale 1.0/1.3/1.6، Reduce Motion و touch targets واقعی روی Android.

## P1 — تعامل و صفحات مراحل
8. بررسی نمایش evidence summary برای تک‌تک ۱۸ Skill ID بدون استنتاج Mastery یا تولید Attempt مصنوعی.
9. توسعهٔ Data Grid عمومی با خواندن کامل ردیف/ستون و حفظ Tally و Category Sorting فعلی.
10. بررسی ناوبری و وضعیت Stage مستقل در Resume/Process recreation؛ نگاشت Pilot Pack به‌تنهایی اثبات Runtime نیست.
11. ارزیابی تطبیقی تعامل‌ها در 320/360/375/390/411/600+ dp، landscape و large font؛ رفع هر گونه overflow یا تداخل Bottom bar با IME.

## P2 — کیفیت و انتشار
12. تصمیم متخصص درباره چرخه `MA-G1-CNT-006 ↔ MA-G1-NUM-008`؛ خودکار تغییر نکند.
13. تطبیق Source Trace با نسخه معتبر کتاب و راهنمای معلم؛ مستندات Baseline محدودیت منابع را ثبت کرده‌اند.
14. اجرای CI روی مخزن Remote مجاز و تولید Artifact واقعی APK؛ Workflow YAML به‌تنهایی Build نیست.
