# وضعیت پیاده‌سازی — Math Adventure v0.27.0

## تمرکز نسخه
ورود نقشه کامل منبع‌محور پایه اول به پروژه و اپ، و مرتب‌سازی تجربه خانه/نقشه همراه با دارایی‌های وکتوری ساده.

## تغییرات
1. `grade1_curriculum_map.v1.json` از MA-02 v0.4 ساخته شد: ۵ جهان، ۲۵ بخش، ۵۲ مهارت، صفحات چاپی، نگاشت مهارت و پیش‌نیازها.
2. وضعیت پوشش از Activity Trace واقعی بسته Pilot محاسبه شد: ۵ درس/۷ فعالیت و ۷ مهارت دارای Activity Draft؛ ۴۵ مهارت بدون فعالیت. فقط بخش‌های ۱، ۲ و ۵ Activity Trace مستقیم دارند.
3. دو CSV برای صف تولید در سطح بخش و مهارت اضافه شد.
4. صفحه نقشه یادگیری پایه اول به Navigation و Compose افزوده شد؛ همه ۲۵ بخش قابل مشاهده‌اند و وضعیت تولید صادقانه نمایش داده می‌شود.
5. خانه کودک بازچینی شد تا کارت Pilot و CTA اصلی واضح‌تر باشند و نقشه کامل جداگانه در دسترس باشد.
6. راهنمای قطب‌نما و مهره‌های آموزشی با Canvas وکتوری رسم می‌شوند؛ توکن‌های رنگی کمکی به Design Palette اضافه شدند.
7. اسکریپت `validate_grade1_curriculum_map.py` ردیابی ۲۵ بخش/۵۲ مهارت/فعالیت‌های Pilot را بررسی می‌کند و به CI اضافه شد.
8. Room همچنان v5 است؛ هیچ Migration یا تغییر در evaluator/feedback/adaptive rules انجام نشده است.

## آزمون‌های اجراشده — PASS
- `python scripts/validate_grade1_curriculum_map.py` — PASS؛ ۵ جهان، ۲۵ بخش، ۵۲ مهارت و ردیابی Pilot سازگارند.
- `python scripts/validate_contracts.py` — PASS؛ ۷ فعالیت و ۶ Renderer معتبر، ۵۲ مهارت و ۲۵ بخش ردیابی‌شده.
- `python scripts/test_android_doctor.py` — PASS؛ ۵ سناریوی محیط ساخت.
- `bash android/scripts/test-domain.sh` — PASS؛ متن دسترس‌پذیری، Domain، Content Validator، Learning Trail، Feedback، Adaptive Learning و Learning Engine.
- `python scripts/validate_android_foundation.py` — PASS؛ بررسی ایستای اتصال Pilot، Room v5، Skill Graph و نقشه محتوایی.
- `python scripts/test_local_sqlite_migrations.py` — PASS؛ مهاجرت v1 تا v5 و جداسازی داده مرور.
- `bash -n android/scripts/doctor.sh` — PASS.

## موارد تأییدنشده
- تلاش برای اجرای `./gradlew --offline :app:compileDebugKotlin` به علت نبود Android SDK و نیاز Wrapper به دریافت Gradle از `services.gradle.org` ناموفق ماند؛ دسترسی DNS به سرویس برقرار نشد. در نتیجه Android Gradle Build و APK در این محیط تأیید نشده‌اند.
- Compose Runtime، Android instrumentation، Emulator و TalkBack روی دستگاه اجرا نشده‌اند.
- اندازه واقعی اهداف لمس، بزرگ‌نمایی متن و کنتراست باید در دستگاه سنجیده شود.
- ماسکات Canvas نسخه پیاده‌سازی اولیه است؛ انتخاب نهایی ماسکات A/B/C هنوز نیازمند آزمون کودک/والد است.
- محتوای ۴۵ مهارت هنوز تولید نشده و ۷ مهارت فعلی هم Draft هستند؛ آموزگار باید آن‌ها را بازبینی کند.

## منبع و محدودیت محتوا
نقشه بر MA-02 v0.4 استوار است. عنوان بخش‌ها عنوان کاری پروژه‌اند؛ مرز جلدها و کامل‌بودن کل سال تحصیلی از این نقشه به‌تنهایی نتیجه‌گیری نمی‌شود. راهنمای تدریس/تأیید متخصص هنوز باز است.
