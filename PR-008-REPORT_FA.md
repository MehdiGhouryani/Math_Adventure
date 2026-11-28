# گزارش PR-008 — Feedback Engine & Persistent Feedback

## دامنه
- افزودن FeedbackEngine خالص برای تمام Promptهای Pilot.
- حفظ متن feedback تألیفی و افزودن راهبرد scaffold متناسب با Renderer.
- ثبت/خواندن آخرین attempt از DAO و Repository.
- بازسازی FeedbackPresentation پس از process death.
- نمایش دو لایه بازخورد در Compose.
- تست مستقل Kotlin و JUnit/Instrumentation جدید.

## تصمیم‌های داده
Room v4 حفظ شد؛ از ستون تازه یا Migration غیرضروری پرهیز شد. پاسخ JSON موجود در activity_attempts منبع بازسازی بازخورد است.

## کنترل‌ها
- Domain feedback tests — PASS.
- Content/contract checks — PASS.
- Android Local-First static check — PASS.
- SQLite migration script — PASS.
- Android Build/Emulator/Instrumentation — اجرا نشده و نیازمند محیط SDK است.

## موارد باز
- اجرای JUnit و Instrumentation روی Android.
- تست دستی UI و TalkBack.
- بازبینی متن‌های راهبردی با آموزگار.
