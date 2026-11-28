# Math Adventure — نسخه توسعه Android / پایه اول

**نسخه سورس فعلی: v0.29.0** · **وضعیت محصول: پیاده‌سازی پیش‌نویس جهان اول؛ نیازمند بازبینی آموزگار**

Math Adventure یک برنامه بومی Android با Kotlin و Jetpack Compose برای آموزش ریاضی پایه اول، فارسی و RTL است. این نسخه، Pilot قبلی شمارش را به یک بسته محتوایی اجراییِ پیش‌نویس برای جهان اول «باغ شمارش» گسترش می‌دهد و معماری Local-First موجود را حفظ می‌کند.

## محتوای جهان اول

- پنج بخش کاری با صفحات مرجع ۱ تا ۳۵؛ عنوان بخش‌ها داخلی و کاری‌اند و عنوان رسمی فصل کتاب محسوب نمی‌شوند.
- ۷ درس و ۲۷ فعالیت پیش‌نویسِ قابل اجرا.
- پوشش فعالیتی ۱۸ شناسه مهارت هدف: CNT-001 تا CNT-005، DAT-001 تا DAT-002، GEO-001 تا GEO-003، NUM-003، NUM-007، PAT-001، PRO-001، ADD-001، SUB-001 و TOOL-001 تا TOOL-002.
- ۱۰ نوع Renderer در قرارداد ثبت شده و در بسته Runtime استفاده شده‌اند.
- نقشه هفت‌مرحله‌ای یادگیری و ردیابی منبع برای هر درس ذخیره شده است؛ با این حال تمام درس‌ها هنوز هفت تعامل مستقل و کامل برای هر مرحله ندارند.
- وضعیت آموزشی تمام محتوا `draft_requires_educator_review` است. هیچ تأیید معلم یا ادعای تسلط از این نسخه استنباط نمی‌شود.
- چهار جهان دیگر، بخش‌های ۶ تا ۲۵ و ۳۴ مهارت دیگر همچنان در صف برنامه‌ریزی‌اند.

## معماری فعال

- Kotlin + Jetpack Compose + Navigation Compose.
- ذخیره‌سازی Local-First با SQLite / Room v5؛ در این نسخه Schema و Migration پایگاه داده تغییر نکرده‌اند.
- تلاش‌ها، بازیابی Draft شمارش، خلاصه شواهد مهارت، تکمیل درس و Progress سطح بسته از Repository و DAO موجود استفاده می‌کنند.
- Review Mode همچنان از مسیر پیشرفت اصلی مستقل است.
- Backend، حساب والد، Sync، CMS و تولید آنلاین صدا اضافه نشده‌اند.
- صدای فارسی Android TextToSpeech در صورت پشتیبانی دستگاه امتحان می‌شود؛ متن دستور همیشه جایگزین قابل مشاهده دارد.

## راستی‌آزمایی محلی

```bash
python scripts/validate_contracts.py
python scripts/validate_grade1_curriculum_map.py
python scripts/test_android_doctor.py
bash android/scripts/test-domain.sh
python scripts/validate_android_foundation.py
python scripts/test_local_sqlite_migrations.py
python scripts/test_visual_assets.py
python 06_Prototype/test_g1_counting_vertical_slice.py
```

## وضعیت Build و QA

آزمون‌های بالا در محیط فعلی موفق شده‌اند، اما آن‌ها قرارداد محتوا، Domain خالص، منطق مهاجرت SQLite، اتصال ایستای Android و دارایی‌ها را بررسی می‌کنند؛ جایگزین Compile یا اجرای برنامه Android نیستند.

پیش‌بررسی Build در حال حاضر **BLOCKED** است: JDK 21 موجود و Gradle 9.8.2 در پروژه Pin شده است؛ اما `gradle-wrapper.jar` در بسته نیست و `ANDROID_HOME` / `ANDROID_SDK_ROOT` تنظیم نشده‌اند. Android Platform 37 نیز در دسترس نیست. APK ساخته نشده است. اجرای واقعی Compose، تست Room Instrumentation، Emulator، TalkBack، ابعاد صفحه و مقیاس فونت هنوز تأیید نشده‌اند.

جزئیات در `IMPLEMENTATION_STATUS_V0.29_FA.md`، `QA_REPORT_V0.29_FA.md` و `BUILD_REPORT_FA.md` ثبت شده‌اند.
