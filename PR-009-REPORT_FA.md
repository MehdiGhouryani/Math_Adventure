# گزارش PR-009 — Adaptive Learning Support v0.23.0

## خروجی
- افزودن `AdaptiveLearningEngine` به‌صورت pure Kotlin و مستقل از Compose.
- گسترش `SkillEvidenceRecord` با تعداد تلاش‌های نادرست، Activity IDهای دارای پاسخ نادرست و snapshot آخرین نتیجه/تعداد hint.
- ساخت یادآوری اختیاری برای فعالیت جاری بر اساس چند شاهد مستقل؛ بدون mastery، درصد، تشخیص یا قفل مسیر.
- اتصال نتیجه موتور به `PilotAppUiState` و نمایش کارت `AdaptiveSupportCard` در صفحه فعالیت.
- استفاده از روابط prerequisite فقط در Skill Graph با وضعیت approved/published؛ گراف فعلی draft است و از رابطه‌هایش برای تصمیم تطبیقی استفاده نمی‌شود.
- افزودن تست‌های مستقل برای یک خطا، تکرار در یک Activity، کمبود تعداد تلاش، خطاهای چندزمینه‌ای، بهبود مستقل، موفقیت با hint، گراف draft، چرخه و مهارت نامرتبط.
- به‌روزرسانی static validator و JUnit wrapper.

## داده و پایداری
- بدون Migration؛ Room همچنان v4 است.
- هیچ تغییری در Pilot Pack یا ترتیب هفت فعالیت ایجاد نشد.
- Backend، حساب والد و PostgreSQL به مسیر فعال بازگردانده نشدند.

## کنترل‌ها
- `bash android/scripts/test-domain.sh` — PASS؛ شامل Adaptive Learning.
- `python scripts/validate_contracts.py` — PASS.
- `python scripts/validate_android_foundation.py` — PASS.
- `python scripts/test_local_sqlite_migrations.py` — PASS.
- Android Gradle Build و Emulator — اجرا نشده؛ محدودیت SDK/DNS قبلی پابرجاست.

## محدودیت فعلی Pilot
محتوای فعلی برای بیشتر مهارت‌ها تنها یک Activity ID مستقل دارد؛ بنابراین موتور در این Pilot معمولاً یادآوری تولید نمی‌کند. برای فعال شدن رفتار تطبیقی، باید در بسته‌های محتوایی بعدی چند فعالیت متفاوت و معتبر برای یک مهارت تعریف شود. این محدودیت با افزودن داده مصنوعی یا تفسیر یک خطا دور زده نشده است.
