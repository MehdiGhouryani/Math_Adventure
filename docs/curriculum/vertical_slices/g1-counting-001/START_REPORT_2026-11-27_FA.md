# گزارش شروع برنامه توسعه پایه اول — 2026-11-27

## انجام‌شده در این گام
- بسته Fixed Draft002 مجدداً به‌عنوان baseline خوانده شد.
- MA-02 v0.4 و Source Coverage Register برای بخش ۱ و مهارت‌های CNT-001/CNT-002 مبنا قرار گرفتند.
- نقشه اجرایی فازبندی‌شده با Gateهای مستقل تدوین شد.
- مشخصات آموزشی Draft برای هفت مرحله درس `g1-counting-001` نوشته شد.
- Stage Map ماشین‌خوان (غیر Runtime) و Asset Manifest ایجاد شد.
- Component Spec و چک‌لیست پذیرش آموزشی/فنی ثبت شد.
- پروتوتایپ محلی هفت‌مرحله‌ای ساخته و با Playwright در عرض‌های ۳۲۰، ۳۶۰ و ۳۹۰ پیکسل آزموده شد.
- JSON Schema و Validator برای Stage Map ایجاد و اجرا شد.
- اسکرین‌شات QA برای هفت مرحله و نمای موبایل تولید شد.

## نتایج آزمون‌های اجراشده
- `validate_contracts.py`: PASS (چرخه پیش‌نیاز موجود برای بازبینی متخصص حفظ شده است).
- `validate_grade1_curriculum_map.py`: PASS.
- `validate_lesson_stage_maps.py`: PASS.
- `android/scripts/test-domain.sh`: PASS.
- `test_android_doctor.py`: PASS (۵ تست).
- `validate_android_foundation.py`: PASS.
- `test_local_sqlite_migrations.py`: PASS.
- `test_visual_assets.py`: PASS.
- `test_g1_counting_vertical_slice.py`: PASS.

## هنوز انجام نشده
- هیچ‌یک از محتواهای جدید تأیید نهایی آموزشی یا Released نیستند.
- Android Compose به هفت مرحله تبدیل نشده است.
- فایل صوتی تولید نشده است.
- قاب پنج‌خانه‌ای/مدل انگشت به‌عنوان کامپوننت Runtime نهایی نشده است.
- Build/Runtime Android و آزمون دستگاه انجام نشده است.
- هیچ تغییری در Room v5 یا Migrationها انجام نشده است.
- آزمون آموزگار/کودک انجام نشده است.

## Gate بعدی
بازبینی مشخصات درس و پروتوتایپ توسط آموزگار/متخصص پایه اول؛ هم‌زمان بررسی فنی مدل مرحله‌ها و نگاشت Evidence به مدل فعلی، بدون تغییر Room تا اثبات ضرورت.
