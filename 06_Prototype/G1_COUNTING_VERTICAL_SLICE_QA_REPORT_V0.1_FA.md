# گزارش QA پروتوتایپ Vertical Slice شمارش — v0.1

**تاریخ:** ۲۷ نوامبر ۲۰۲۶  
**هدف:** آزمون منطق و جریان پروتوتایپ HTML هفت‌مرحله‌ای؛ نه آزمون Android Runtime.

## نتیجه

<badge>متن فایل</badge>

**PASS — پروتوتایپ مرورگر**

موارد زیر با Playwright + Chromium اجرا و بررسی شدند:

- پیمایش از داستان تا شواهد در هفت مرحله.
- جلوگیری از عبور از مرحله تجربه عینی پیش از لمس همه اشیا.
- پذیرش ترتیب‌های متفاوت لمس در مجموعه چهار مهره.
- نگاشت چهار شیء به چهار خانه پر از قاب پنج‌خانه‌ای.
- جلوگیری از عبور مرحله نماد پس از انتخاب اشتباه؛ پذیرش گزینه درست.
- بازشدن دو سطح Hint به ترتیب و بدون از دست‌رفتن پیشرفت.
- الزام به تکمیل لمس سه مهره و سپس انتخاب تعداد کل در تمرین هدایت‌شده.
- الزام به لمس پنج برگ و سپس انتخاب تعداد کل در مرحله انتقال.
- نمایش مرحله شواهد بدون درصد یا اعلام خودکار تسلط.
- بارگذاری واقعی تصویرهای محلی ماسکات/جهان در تست مرورگر.
- نبود خطای JavaScript در اجرای سناریو.
- نبود overflow افقی در عرض‌های ۳۲۰، ۳۶۰ و ۳۹۰ پیکسل در تمام مرحله‌ها.

## تصاویر QA

در `QA_Screenshots/G1_Counting/`:

- `stage-01-story.png`
- `stage-02-hands-on.png`
- `stage-03-visual-model.png`
- `stage-04-symbol.png`
- `stage-05-guided-practice.png`
- `stage-06-transfer.png`
- `stage-07-evidence.png`
- `mobile-stage-01.png`
- `g1_counting_7_stage_contact_sheet.png` — نمای یک‌جای هفت صفحه و موبایل

## آزمون‌های ساختار محتوا و پروژه

| آزمون | نتیجه |
|---|---|
| `scripts/validate_contracts.py` | PASS؛ یک Cycle موجود Skill Graph عمداً برای بررسی متخصص حفظ شده است |
| `scripts/validate_grade1_curriculum_map.py` | PASS؛ ۵ جهان، ۲۵ بخش، ۵۲ مهارت و Traceهای Pilot |
| `scripts/validate_lesson_stage_maps.py` | PASS؛ هفت مرحله و دو Skill ID معتبر |
| `android/scripts/test-domain.sh` | PASS؛ Activity Domain، Content Validator، Learning Trail، Feedback و Adaptive Learning |
| `scripts/test_android_doctor.py` | PASS؛ پنج تست محیط ساخت/SDK با Fixture در اجرای مستقل؛ اجرای گروهی اولیه یک‌بار timeout شد و اجرای مستقل مجدد موفق بود |
| `scripts/validate_android_foundation.py` | PASS؛ Static Foundation و Room v5 |
| `scripts/test_local_sqlite_migrations.py` | PASS؛ مهاجرت‌های v1 تا v5 و جداسازی Review |
| `scripts/test_visual_assets.py` | PASS؛ دارایی‌های WebP/PNG موجود |
| `06_Prototype/test_g1_counting_vertical_slice.py` | PASS؛ منطق و Responsive Prototype |

## وضعیت محیط Android

- JDK 21 و `javac` موجودند؛ Kotlin CLI نسخه 1.9.0 موجود است.
- `ANDROID_SDK_ROOT` و `ANDROID_HOME` تنظیم نشده‌اند و Doctor واقعی نتیجه `PARTIAL` داد.
- `android/gradle/wrapper/gradle-wrapper.jar` داخل بسته وجود ندارد.
- بنابراین Gradle Build، Compile Kotlin/Compose، APK، Emulator و Room Instrumentation در این مرحله اجرا نشده‌اند.

## محدودیت‌ها

- این QA، Kotlin/Compose را Build یا اجرا نمی‌کند.
- پروتوتایپ HTML داده‌ها را در Room یا فایل ذخیره نمی‌کند.
- صوت فارسی هنوز تولید نشده و فقط در Asset Manifest تعریف شده است.
- `FiveFrame` و `FingerModel` در این نمونه وبی‌اند؛ کامپوننت Compose نهایی محسوب نمی‌شوند.
- TalkBack واقعی Android، دسترس‌پذیری سیستم‌عامل، فونت و RTL روی دستگاه آزموده نشده‌اند.
- متن داستان، راهنما و بازخورد هنوز Draft است؛ تأیید آموزگار/متخصص و آزمون کودک انجام نشده است.
- هیچ Skill به وضعیت Mastered/Released ارتقا داده نشده است.

## تصمیم QA

پروتوتایپ برای **بازبینی طراحی و تعامل** آماده است. اجازه انتشار محتوایی یا ادعای تکمیل Vertical Slice نهایی صادر نمی‌کند. گام بعد: بازبینی آموزگار، سپس پیاده‌سازی Compose و Build واقعی Android.
