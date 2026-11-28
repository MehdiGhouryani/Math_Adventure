# گزارش QA — Math Adventure v0.24.0

## خلاصه نتیجه
چهار بررسی محلی پروژه اجرا شده و همگی موفق‌اند. آزمون‌های اندروید و دستگاه در این محیط اجرا نشده‌اند.

| بررسی | نتیجه | محدوده |
|---|---|---|
| `python scripts/validate_contracts.py` | PASS | ساختار بسته، lesson/activity، rendererها و Skill Graph؛ چرخهٔ منبع به‌صورت warning حفظ می‌شود |
| `bash android/scripts/test-domain.sh` | PASS | Activity evaluator، content validator، Learning Trail، Feedback Engine، Adaptive Learning و Learning Engine |
| `python scripts/validate_android_foundation.py` | PASS | بررسی استاتیک Room v5، DAO/Repository/ViewModel/UI و ۲۲ سناریوی instrumentation تعریف‌شده |
| `python scripts/test_local_sqlite_migrations.py` | PASS | اجرای DDL از v1 تا v5 با SQLite؛ بررسی ایندکس‌ها، draftها و جداسازی مرور از نشست اصلی |

## آزمون‌های مرور
- جدول‌های مستقل `review_attempts` و `review_drafts` ایجاد می‌شوند.
- هر دو جدول فاقد Foreign Key به نشست اصلی هستند.
- حذف نشست اصلی فقط draft وابسته به همان نشست را حذف می‌کند؛ داده‌های مرور باقی می‌مانند.
- پاسخ و draft مرور در مدل SQLite مستقل باقی می‌مانند و شمارش attempt/completion اصلی را تغییر نمی‌دهند.
- تست‌های Room instrumentation برای بازیابی draft CountSequence، تفکیک hint و عدم تأثیر بر progress اصلی به سورس اضافه شده‌اند، اما هنوز اجرا نشده‌اند.

## موارد اجرا نشده یا تأییدنشده
- Gradle Sync و Android Gradle Build.
- تولید یا نصب APK.
- اجرای JUnit با Gradle.
- Room instrumentation روی Emulator یا دستگاه واقعی.
- Compose runtime، تعامل واقعی rendererها، اندازه‌های مختلف صفحه و Font Scale.
- TalkBack و بررسی کامل دسترس‌پذیری.

اسکریپت‌های محلی، کد Kotlin/Compose را compile نمی‌کنند و جایگزین Build یا instrumentation واقعی نیستند. به همین دلیل، از نتیجهٔ آن‌ها نباید موفقیت Build یا تولید APK برداشت شود.

## کیفیت محتوای آموزشی
بسته Pilot با ۷ فعالیت و Skill Graph با ۵۲ مهارت/۲۵ بخش هنوز draft هستند و باید توسط آموزگار پایه اول بررسی و تأیید شوند. چرخهٔ موجود در گراف تغییر داده نشده است. محدودیت نمونه‌های مستقل برای هر مهارت نیز همچنان بر میزان فعال‌شدن پیشنهاد تطبیقی اثر دارد.
