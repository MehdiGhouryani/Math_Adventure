# گزارش Android Runtime — v0.35.0

**وضعیت: NOT RUN / BLOCKED**

هیچ APK v0.35.0 ساخته یا نصب نشده است. پس موارد زیر تأیید نشده‌اند:
- رندر واقعی `LessonStageProgress`, `MascotGuide`, `StageStoryCard` و Activity prompt جدید در Compose.
- Android Compose UI tests، شامل Pattern/StoryChoice و Journey strip.
- اجرای ۴۱ Activity و ناوبری Stageها روی Emulator/device.
- Room process recreation، pause/resume و restore.
- TalkBack، ترتیب فوکوس RTL، touch target audit روی دستگاه، Font Scale 1.0/1.3/1.6، Reduce Motion، landscape و IME.

Playwright browser prototype test PASS شده است؛ این نتیجه فقط `stage_ux_refresh_v0.35.html` را پوشش می‌دهد و Android Runtime نیست. تصاویر `QA_Screenshots/Stage_UX_v0.35` نیز از همان prototype گرفته شده‌اند.

برای Runtime QA، Android SDK Platform 37، Build Tools 37.0.0، Gradle Wrapper JAR رسمی با checksum معتبر و Emulator/system image موردنیاز است.
