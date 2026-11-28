# PR-007 — Learner-Facing Learning Trail

## هدف
نمایش یک نقشه واقعی از ۵ درس Pilot بدون قفل‌کردن محتوا، بدون حساب و بدون محاسبه درصد یا mastery.

## پیاده‌سازی
- افزودن `LearningTrailBuilder` و مدل‌های state/summary.
- تشخیص چهار وضعیت درس از شناسه فعالیت‌های تکمیل‌شده و index فعالیت جاری.
- خواندن Completion از DAO مستقل؛ پاسخ اشتباه به‌عنوان تکمیل شمرده نمی‌شود.
- اتصال flow تکمیل و evidence به SessionObservation و `PilotAppUiState`.
- نمایش نقشه در Home و خلاصه در Completion.
- نمایش شواهد به زبان factual: «برای n مهارت، نمونه پاسخ ثبت شده است».
- افزودن پنج تست dependency-free و سه تست JUnit.

## تصمیم‌های حفظ‌شده
- SQLite/Room تنها دیتابیس فعال است؛ Room v4 تغییر نکرد.
- Backend/Auth/PostgreSQL/CMS/Sync در مسیر فعال باقی نمی‌مانند.
- هیچ Lesson قفل نمی‌شود.
- شواهد پاسخ، وضعیت mastery یا توانایی قطعی کودک نیستند.

## تست‌ها
- Learning domain script: PASS.
- Contract validation: PASS.
- Android local-first static validation: PASS.
- SQLite migration exercise: PASS.
- Gradle/Emulator: اجرا نشده به‌دلیل DNS `services.gradle.org` و نبود Android SDK/Emulator در محیط.

## ریسک/پیگیری
تست Compose و JUnit روی Android runner باید پیش از ادعای Build سبز اجرا شود. Pilot Pack و Skill Graph نیز draft هستند.
