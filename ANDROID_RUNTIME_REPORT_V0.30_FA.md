# Android Runtime Report — v0.30.0

## وضعیت اجرا
هیچ APK برای نسخه 0.30.0 ساخته نشده؛ بنابراین این گزارش نتیجه اجرای برنامه روی Emulator یا دستگاه واقعی نیست.

| مسیر/ویژگی | نتیجه |
|---|---|
| Home → World 1 → Section → Lesson → Activity → Result | NOT RUN |
| ورود و پیمایش پنج بخش جهان اول | NOT RUN روی Android؛ قرارداد و ناوبری به‌صورت Static بررسی شده |
| اجرای هفت درس | NOT RUN روی Android |
| Pairing / Tally / Data Grid / Combine / Remove / Geometry | منطق Domain تست شده؛ Compose UI tests نوشته شده‌اند اما اجرا نشده‌اند |
| بستن/بازکردن برنامه و Resume در Room | تست Instrumentation نوشته شده؛ در Emulator اجرا نشده |
| Review isolation | تست Repository/Room نوشته شده؛ اجرا نشده |
| TalkBack و ترتیب Focus RTL | NOT RUN |
| Font Scale 1.0، 1.3، 1.6 | NOT RUN |
| عرض‌های 320، 360، 375، 411dp و صفحه بزرگ | NOT RUN روی Android؛ فقط Vertical Slice محلی/Prototype مستقل 320/360/390 را بررسی کرده |
| TTS فارسی و توقف Lifecycle | سورس پیاده‌سازی موجود؛ دستگاه واقعی و موتور fa-IR آزموده نشده |
| انیمیشن/Reduce Motion | Runtime measurement انجام نشده |

## محدودیت‌های محیط
JDK 21 حاضر است. Gradle Wrapper JAR و Android SDK Platform 37 غایب‌اند و `ANDROID_HOME` تنظیم نیست. دسترسی DNS برای دریافت Wrapper/SDK نیز برقرار نبود؛ دستور `assembleDebug` اجرا نشد.

## شواهد
- هیچ Screenshot ساختگی یا تصویر شبیه‌سازی‌شده به‌عنوان اجرای واقعی ثبت نشده است.
- فایل‌های Compose UI test در `android/app/src/androidTest/java/com/mathadventure/app/ui/DomainActivityBoardsTest.kt` هستند.
- تست‌های Persistence در `android/app/src/androidTest/java/com/mathadventure/app/data/progress/PilotProgressPersistenceTest.kt` هستند.

**نتیجه: Android Runtime QA NOT VERIFIED.**
