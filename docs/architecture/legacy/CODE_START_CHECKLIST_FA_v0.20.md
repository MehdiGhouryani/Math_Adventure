> **ARCHIVED / SUPERSEDED — 2026-12-09**  
> Historical code-start checklist v0.20; its incomplete Build/Room state is superseded by current CI and [IMPLEMENTATION.md](../../../IMPLEMENTATION.md).

---

# چک‌لیست شروع و تثبیت توسعه — Math Adventure v0.20

## محدوده فعال
- [x] Android Native با Kotlin و Jetpack Compose.
- [x] Local-first؛ SQLite از طریق Room v4.
- [x] Backend، PostgreSQL، CMS، OTP/JWT، Parent Identity، Outbox و WorkManager از Build فعال خارج و در Archive نگه‌داری شده‌اند.
- [x] Pilot Pack و Skill Graph نسخه‌دار در assets.
- [x] ۵۲ مهارت و ۲۵ بخش در Skill Graph.
- [x] ۷ فعالیت پیش‌نویس در ۵ درس و شش Renderer whitelist.

## Android Foundation
- [x] Compose shell و Navigation Home/Pilot/Completion.
- [x] ViewModel + StateFlow.
- [x] Pilot Pack loader و اعتبارسنجی محتوا.
- [x] Room Session/CompletedActivity/Attempt/ActivityDraft.
- [x] Resume بر اساس packId/contentReleaseId/schemaVersion.
- [x] Migration 2→3 برای حذف جدول Outbox قدیمی و حفظ شواهد یادگیری.
- [x] Skill Evidence aggregation بدون mastery.
- [ ] اجرای Android Gradle Sync/Build روی JDK 17 و SDK مناسب.
- [ ] اجرای `:app:testDebugUnitTest` و `:app:connectedDebugAndroidTest`.
- [ ] تولید و commit کردن Room schema snapshot توسط KSP.
- [ ] اجرای مسیر دستی شروع/پاسخ غلط/راهنمایی/پاسخ درست/بستن/بازگشایی روی Emulator و دستگاه.

## Learning / Activity Engine
- [x] Activity Renderer Registry با شش type.
- [x] Activity Content Validator برای skill/lesson/section/response/answer options.
- [x] Learning Graph Analyzer و تشخیص چرخه.
- [x] Evidence aggregator و پیشنهاد مرور اختیاری.
- [ ] تست UI مستقل برای هر شش Renderer.
- [ ] ذخیره ورودی نیمه‌کاره فعالیت‌های چندمرحله‌ای.
- [ ] تکمیل پوشش ۲۵ بخش با فعالیت‌های تألیفی و بازبینی متخصص آموزش.

## حریم خصوصی و ایمنی
- [x] MVP فعلی بدون هویت، حساب، شماره تلفن یا داده مکانی است.
- [x] محتوای data-only است و remote code اجرا نمی‌شود.
- [x] mastery threshold و درصد تسلط خودکار وجود ندارد.
- [ ] پیش از هر مطالعه میدانی، رضایت سرپرست و پروتکل آزمون کودک ثبت شود.
- [ ] هرگونه افزودن شبکه/حساب نیازمند threat model و سیاست حذف/نگهداری داده است.

## گام بعدی
1. اجرای Build/Instrumentation واقعی در Android Studio/CI.
2. رفع خطاهای واقعی Compose/Room/KSP پیش از افزودن قابلیت جدید.
3. تکمیل تست شش Renderer و ذخیره draft تعاملات چندمرحله‌ای.
4. بازبینی محتوای Pilot با متخصص ریاضی اول.
