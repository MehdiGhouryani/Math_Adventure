# گزارش Android Runtime — v0.31.0

وضعیت Runtime در این محیط: **BLOCKED / NOT RUN**.

| مورد | نتیجه |
|---|---|
| APK v0.31.0 | موجود نیست؛ Build اجرا نشد |
| نصب روی Emulator/Device | انجام نشد |
| Home → World 1 → Section → Lesson → Activity → Result → Progress | اجرا نشد |
| Resume بعد از force-stop | اجرا نشد |
| Room v5 instrumentation | اجرا نشد |
| Compose UI tests | اجرا نشد |
| TalkBack/Focus | بررسی واقعی نشد |
| RTL/Font Scale 1.0/1.3/1.6 | روی دستگاه بررسی نشد |
| ابعاد 320/360/375/411dp و صفحه بزرگ | روی Emulator/Device بررسی نشد |
| Runtime screenshots | تولید نشد؛ screenshot ساختگی/نمونه‌ای وارد گزارش نشده است |

## تست‌های آماده اجرا

- `DomainActivityBoardsTest`: پنج سناریوی قبلی به‌علاوه تست انتقال سه شیء بین دسته‌ها با Tap (۶ تست UI).
- `PilotProgressPersistenceTest`: سناریوی ذخیره و بازگشت Draft دسته‌بندی همراه Undo پس از بستن و بازکردن DB اضافه شد؛ کل سورس Android Instrumentation در پروژه وجود دارد.
- دستور اجرا در Android SDK/Emulator آماده: `cd android && ./gradlew :app:connectedDebugAndroidTest`.

وجود تست در سورس برابر اجرای آن نیست. در این نسخه APK و screenshots واقعی تحویل نمی‌شود چون Build و Emulator در دسترس نبودند.
