# Backlog ادامه توسعه — پس از v0.34.0

## P0 — Android Build/Release
1. Wrapper JAR رسمی Gradle 9.8.2 را در Runner شبکه‌دار دریافت و SHA-256 آن را تطبیق بده.
2. Android SDK Platform 37 و Build Tools 37.0.0 را نصب/License کن؛ `ANDROID_HOME` یا `ANDROID_SDK_ROOT` را تنظیم کن.
3. `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug` و `connectedAndroidTest` اجرا شوند.
4. APK را نصب و Home → World 1 → پنج بخش → هفت درس → تمام Stageهای فعالیت‌محور → خروج/Resume → Progress را روی Emulator/device آزمون کن.

## P0 — تأیید آموزشی و Stage Runtime
5. تکمیل نگاشت ساختاری ۳۵ جایگاه فعالیت‌محور در v0.34 انجام شد؛ اجرای Android Runtime برای هر ۴۱ Activity هنوز تأیید نشده است.
6. آموزگار پایه اول، تمام ۴۹ متن روایت/Prompt/Hint/Feedback/Misconception و ۱۴ Activity تازه را از نظر دقت، سطح دشواری، واژگان و هم‌راستایی با کتاب بازبینی کند؛ تا آن زمان Draft.
7. انتقال یادگیری هر درس با زمینه تازه و همان هدف، توسط آموزگار تأیید شود.
8. تست Instrumentation ماندگاری Story/Evidence پس از process recreation روی Runner واقعی اجرا شود.
9. تکمیل و اجرای Compose/Room tests برای PatternChoice، StoryChoice، Counting، Pairing، Tally، Data Grid، Object Manipulation، Geometry و Number Path.

## P1 — تعامل و داده
10. Data Grid عمومی با دسته‌بندی آزاد چندشیئی و خواندن ردیف/ستون کامل شود؛ بخش موجود tally/count editing و category sorting را جداگانه حفظ کند.
11. Room instrumentation برای save/resume، retry، hint، undo، process death و عدم ثبت Attempt تکراری اجرا شود.
12. اجرای کامل مسیر Stage و ثبت وضعیت در ناوبری درس بررسی شود؛ پیوند Activity در Pilot Pack به‌تنهایی Stage state مستقل UI را اثبات نمی‌کند.

## P1 — Accessibility/Device
13. TalkBack، ترتیب فوکوس RTL، Font Scale 1.0/1.3/1.6 و Reduce Motion روی دستگاه واقعی بررسی شوند.
14. 320/360/375/411dp و صفحه بزرگ؛ screenshots واقعی و بررسی overflow/clipping.

## P2 — Educational governance
15. تصمیم متخصص درباره چرخه `CNT-006 ↔ NUM-008`؛ خودکار تغییر نکند.
16. تأیید نهایی Source Trace و وضعیت Draft/Approved برای تمام محتوا؛ PDF کتاب/راهنمای معلم در Baseline موجود نبود، پس Traceهای فعلی باید با نسخه معتبر کتاب تطبیق داده شوند.
17. اجرای GitHub Actions روی مخزن Remote مجاز و دریافت APK artifact؛ Workflow حاضر به‌تنهایی اجرای موفق CI نیست.
