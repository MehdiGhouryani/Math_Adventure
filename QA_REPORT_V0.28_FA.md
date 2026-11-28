# گزارش کنترل کیفیت — Math Adventure v0.28.0

تاریخ بسته: ۲۷ نوامبر ۲۰۲۶

## نتایج تست‌های اجراشده

| تست | نتیجه | توضیح |
|---|---|---|
| `python scripts/validate_contracts.py` | PASS | ۷ فعالیت، ۶ Renderer، ۵۲ مهارت، ۲۵ بخش؛ هشدار چرخه Skill Graph حفظ شد |
| `python scripts/validate_grade1_curriculum_map.py` | PASS | ۵ جهان، ۲۵ بخش، ۵۲ مهارت و Traceهای Pilot سازگار |
| `python scripts/test_android_doctor.py` | PASS | ۵ سناریوی Doctor؛ JDK 21 حاضر، SDK در محیط واقعی وجود ندارد |
| `bash android/scripts/test-domain.sh` | PASS | Accessibility Text، Domain، Content Validator، Learning Trail، Feedback، Adaptive و Learning Engine |
| `python scripts/validate_android_foundation.py` | PASS | اتصال داده، Room v5، ۷ فعالیت/۵ درس و پایه Local-First |
| `python scripts/test_local_sqlite_migrations.py` | PASS | مهاجرت v1 تا v5 و جداسازی داده مرور |
| `python scripts/test_visual_assets.py` | PASS | ۱۱ تصویر WebP lossless با ابعاد ۵۱۲×۵۱۲ و Alpha، foreground PNG با ابعاد ۴۳۲×۴۳۲، منابع Adaptive Icon و مسیرهای درس بررسی شدند |
| `bash -n android/scripts/doctor.sh` | PASS | نحو Bash معتبر |

## تکمیل اعتبارسنجی بسته بهینه‌شده

- تبدیل ۱۶ تصویر به WebP lossless با مقایسه کامل پیکسل‌های decoded موفق بود؛ ابعاد، حالت رنگ و Alpha تغییر نکردند.
- ۱۱ منبع Runtime فقط یک‌بار در Android resources نگهداری می‌شوند؛ کپی‌های یکسان پوشه تحویل حذف شده‌اند.
- اسکریپت `generate_visual_assets.py` پس از تغییرات اجرا شد و مجموعه تصاویر را مجدداً تولید کرد؛ `test_visual_assets.py` دوباره PASS شد.
- بستهٔ بهینه‌شده شامل گزارش مستقل `ASSET_OPTIMIZATION_REPORT_V0.28_FA.md` است.

## وضعیت build اندروید

- JDK: OpenJDK 21.0.12.1 حاضر؛ حداقل موردنیاز پروژه 17 است.
- Android SDK: متغیرهای `ANDROID_HOME` و `ANDROID_SDK_ROOT` تنظیم نیستند و Platform 37 یافت نشد.
- Gradle: wrapper به Gradle 9.8.2 نیاز دارد؛ توزیع محلی در محیط حاضر موجود نبود.
- `:app:compileDebugKotlin`: اجرا نشد؛ پیش‌نیاز SDK/Gradle فراهم نبود.
- `:app:assembleDebug`: اجرا نشد.
- APK: ساخته و تحویل نشده است؛ نسخه APK را نباید موفق فرض کرد.
- Emulator، Room Instrumentation، TalkBack و screenshots واقعی: اجرا نشدند.

## دامنه تست‌نشده دستگاه

- صفحه‌های ۳۲۰، ۳۶۰/۳۷۵ و ۴۱۱dp و یک اندازه بزرگ‌تر.
- Font Scale تا ۲۰۰٪، کنتراست اندازه‌گیری‌شده، landscape و دستگاه کوچک.
- ترتیب focus و رفتار TalkBack در Compose Runtime.
- عملکرد واقعی ناوبری، collapse/expand و persistence در دستگاه.

## ریسک‌ها و یادداشت‌ها

1. تصاویر جهان‌ها با طراحی اختصاصی Pillow/Vector-style ساخته شده‌اند و در Android منابع مستقل‌اند؛ کیفیت نمایش نهایی باید روی چند density بررسی شود.
2. ماسکات بر مبنای کانسپت قطب‌نما به شش ژست مستقل تقسیم شده است؛ این تصمیم هنری نهایی محسوب نمی‌شود و باید با کودک/والد ارزیابی شود.
3. خطای/چرخه پیش‌نیاز `MA-G1-CNT-006 → MA-G1-NUM-008 → MA-G1-CNT-006` از نسخه قبل باقی است و خودکار اصلاح نشده است.
4. همه محتوا هنوز پیش‌نویس است؛ محتوای ۴۵ مهارت فاقد Activity باقی مانده است.

## جمع‌بندی
تست‌های قابل اجرا در سطح قرارداد، Domain، داده، SQLite و دارایی‌ها موفق‌اند. صحت Build واقعی Android و تجربه runtime هنوز **تأیید نشده** است؛ به همین دلیل APK در این تحویل وجود ندارد.
