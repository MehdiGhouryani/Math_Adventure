# نقطه شروع ادامه پروژه — Math Adventure v0.37.0

## Baseline قطعی

از ZIP کامل `MathAdventure_v0.37.0.zip` ادامه بده. این نسخه مستقیماً از آرشیو ورودی `MathAdventure_v0.36.0.zip` توسعه یافته است.

## وضعیت فنی فعال

- Android version: `0.37.0` / `versionCode=37`.
- Content Release: `world-1-0.37.0-draft-001`.
- ۷ درس، ۴۱ Activity، ۱۸ Skill ID، ۱۰ Renderer، ۴۹ Stage، Room v5.
- StageMap منبع canonical ترتیب Activityها است.
- Sceneهای درس فقط در Lesson Intro/Story Card دیده می‌شوند؛ بوم Activity به Prompt-specific visual سپرده شده است.
- تست domain، قرارداد، Curriculum، Stage Content، Asset، SQLite و Browser prototypes پاس شده‌اند.
- Build واقعی Android به Wrapper JAR رسمی و Android SDK Platform 37 نیاز دارد؛ APK ساخته نشده است.

## اول این فایل‌ها را بخوان
1. `PROJECT_STATE_FA.md`
2. `IMPLEMENTATION_STATUS_V0.37_FA.md`
3. `QA_REPORT_V0.37_FA.md`
4. `ANDROID_BUILD_REPORT_V0.37_FA.md`
5. `CONTENT_RELEASE_MIGRATION_V0.37_FA.md`
6. `08_Implementation_Plan/GRADE1_EXECUTION_ROADMAP_V0.1_FA.md`
7. `09_Content_Production/WORLD_1_SEVEN_STAGE_CONTENT_BOOK_V0.2_FA.md`

## کار بعدی پیشنهادی

فاز بعدی روی «صحت تجربهٔ فعالیت» متمرکز شود: تطبیق Prompt، پاسخ صحیح، تعداد/چیدمان اشیا و دارایی‌های دیداری برای هر یک از ۴۱ Activity؛ ساخت یک ماتریس تصویری و اعتبارسنجی ماشینی آن؛ سپس اجرای Native QA روی دستگاه. بازطراحی گستردهٔ Home/World Map/Results را پس از تثبیت این قرارداد محتوایی آغاز کن.

## احتیاط‌ها

- هیچ‌یک از ۴۹ Stage یا محتوای آموزشی را تأییدشده فرض نکن؛ وضعیت Draft را حفظ کن.
- حلقهٔ Skill Graph `MA-G1-CNT-006 ↔ MA-G1-NUM-008` را خودسرانه اصلاح نکن؛ در منبع برای بررسی آموزگار ثبت شده است.
- Sessionهای v0.36 در Room حذف نشده‌اند؛ اما به علت تغییر ترتیب index-based، v0.37 آن‌ها را خودکار resume نمی‌کند. برای انتقال پیشرفت، ابتدا migration پایدار مبتنی بر activityId طراحی و تست شود.
- هیچ APK، Native Runtime یا دستگاهی را تست‌شده اعلام نکن مگر واقعاً Build/Run شود.
