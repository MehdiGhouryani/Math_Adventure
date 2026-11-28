# بک‌لاگ جاری — پس از v0.37.0

این صفحه خلاصهٔ اولویت‌های زنده است. جزئیات اجرایی، وابستگی‌ها و وضعیت Taskها در فایل [IMPLEMENTATION_BACKLOG.csv](../architecture/implementation/backlog/IMPLEMENTATION_BACKLOG.csv) قرار دارد.

## P0 — Build و Native Runtime
1. Toolchain روی AGP 9.3.3، Gradle 9.7.0، Kotlin 2.4.20، JDK 17، Platform 37 و Build Tools 36.0.0 همگام شده است؛ launcher لینوکس/ویندوز و checksumها باید همگام باقی بمانند.
2. تأیید :app:testDebugUnitTest، :app:compileDebugAndroidTestKotlin و :app:assembleDebug در Android GitHub Actions و دریافت APK قابل بررسی.
3. اجرای Room instrumentation و Compose UI tests روی Emulator/دستگاه؛ بررسی مسیر کامل درس، بازیابی نشست و process recreation.
4. ثبت نتیجهٔ نهایی CI، build logs، آمار تست‌ها و checksum APK در گزارش QA؛ تا PASS شدن هر دو workflow وضعیت Build را در حال بررسی نگه‌دار.

## P0 — بازبینی آموزشی و تجربهٔ کودک
5. بازبینی آموزگار برای ۴۱ Activity، ۴۹ Stage و ۸ تصویر مرحله‌ای؛ وضعیت محتوا تا تأیید صریح Draft بماند.
6. بررسی هدایت‌شده با کودک/آموزگار برای فهم cueهای تصویری، هدف لمس و تمایز تصویر صحنه از پاسخ.
7. اجرای TalkBack، RTL focus، Font Scale، هدف لمسی، contrast، Reduce Motion و ابعاد 320 تا 411dp روی Android واقعی.
8. تطبیق Source Trace با نسخهٔ معتبر کتاب و راهنمای معلم؛ هیچ Mastery threshold یا cycle fix بدون تصمیم متخصص اضافه نشود.

## P1 — تکمیل تعامل
9. بازخورد دیداری مرحله‌ای برای Count، Pattern، Compare، Combine/Remove و Shape/Data بدون افزایش شلوغی UI.
10. آزمایش lifecycle و دسترس‌پذیری TTS فارسی، توقف/ادامه و حالت نبود موتور فارسی.
11. ارزیابی حالت‌های خطا، retry، hint و بازیابی draft برای همهٔ rendererها.

## P2 — کیفیت و تصمیم‌های محصول
12. بررسی تخصصی چرخهٔ MA-G1-CNT-006 ↔ MA-G1-NUM-008 در منبع Skill Graph.
13. طراحی و آزمون انتقال احتمالی نشست‌های index-based قدیمی با شناسهٔ پایدار Activity؛ هیچ دادهٔ تاریخی حذف نشود.
14. گسترش محتوا به خارج از World 1 تنها پس از تأیید محتوا و تثبیت Native QA.
