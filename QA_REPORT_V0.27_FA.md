# گزارش کنترل کیفیت — Math Adventure v0.27.0

## نتیجه

اعتبارسنجی نقشه محتوایی، قراردادهای داده، تست‌های Domain، بررسی ایستای Android و مهاجرت‌های SQLite با موفقیت اجرا شدند. Build واقعی Android در این محیط انجام نشد.

## تست‌های موفق

| فرمان | نتیجه |
|---|---|
| `python scripts/validate_grade1_curriculum_map.py` | PASS — ۵ جهان، ۲۵ بخش، ۵۲ مهارت و ردیابی فعالیت‌های Pilot سازگار |
| `python scripts/validate_contracts.py` | PASS — ۷ فعالیت، ۶ نوع Renderer، ۵۲ مهارت، ۲۵ بخش |
| `python scripts/test_android_doctor.py` | PASS — ۵ سناریو |
| `bash android/scripts/test-domain.sh` | PASS — Accessibility Text، Activity Domain، Content Validator، Learning Trail، Feedback، Adaptive Learning و Learning Engine |
| `python scripts/validate_android_foundation.py` | PASS — بررسی ایستای معماری و اتصال داده‌ها |
| `python scripts/test_local_sqlite_migrations.py` | PASS — مهاجرت v1 تا v5 |
| `bash -n android/scripts/doctor.sh` | PASS — syntax shell |

## هشدار نگه‌داشته‌شده برای بازبینی آموزشی

اعتبارسنجی قرارداد، چرخه پیش‌نیاز زیر را گزارش می‌کند؛ برای جلوگیری از تغییر خودکار منطق آموزشی، اصلاح نشد و به بازبین متخصص ارجاع می‌شود:

`MA-G1-CNT-006 → MA-G1-NUM-008 → MA-G1-CNT-006`

## Build و تست دستگاه

فرمان `./gradlew --offline :app:compileDebugKotlin` اجرا شد اما Wrapper برای دریافت نسخه Gradle به `services.gradle.org` نیاز داشت و DNS این محیط در دسترس نبود. علاوه بر آن Android SDK نصب نیست. بنابراین کامپایل Kotlin/Compose، تولید APK، اجرای Emulator، تست instrumentation و TalkBack روی دستگاه تأیید نشده‌اند.

## حدود پوشش آموزشی

فقط ۷ مهارت از ۵۲ مهارت به فعالیت‌های پیش‌نویس Pilot متصل‌اند؛ ۴۵ مهارت هنوز فعالیت ندارند. Activity Trace مستقیم در Pilot فقط برای بخش‌های ۱، ۲ و ۵ وجود دارد؛ بخش‌های ۳ و ۴ در اولویت تولید قرار دارند. فعالیت‌های فعلی نیز تا بازبینی آموزگار، پیش‌نویس محسوب می‌شوند.
