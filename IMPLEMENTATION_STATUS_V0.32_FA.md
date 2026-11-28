# وضعیت پیاده‌سازی Math Adventure — v0.32.0

- نسخه محصول/Android: `0.32.0` / `versionCode=32`.
- Baseline مستقیم: `MathAdventure_v0.31.0.zip`؛ SHA-256 مبنا پیش از استخراج کنترل شد.
- محدوده: جهان اول، ۵ بخش، ۷ درس، ۲۷ Activity ID، ۱۸ Skill ID و ۱۰ خانواده Renderer.
- Content Release: `world-1-0.32.0-draft-001` برای جلوگیری از Resume روی محتوای نسخه قبلی.
- Room v5، Schema، Migration و Mastery Policy بدون تغییر.

## محتوای هفت‌مرحله‌ای

برای تمام ۴۹ جایگاه (۷ درس × ۷ مرحله) محتوای اختصاصی در Pilot Pack اضافه شد:

- عنوان Hook و روایت کوتاه زمینه‌مند برای هر درس/مرحله.
- دعوت به عمل کودک، Hint درخواستی، بازخورد موفقیت و بازخورد اصلاحی.
- سوءبرداشت محتمل و اصل آموزشی مرحله.
- طرح تعامل، متن صوتی، طرح شواهد و ملاحظات دسترس‌پذیری.
- زمینه انتقال برای هر درس با تغییر شیء/موقعیت و حفظ هدف ریاضی.

محتوا اصیل و Draft است؛ از متن یا تصویر صفحه کتاب کپی نشده است. همه ۴۹ مرحله همچنان `draft_requires_educator_review` هستند. این تغییر محتوای طراحی را کامل‌تر می‌کند، اما ۱۴ جایگاه بدون فعالیت مستقل را به Runtime تعاملی تبدیل نمی‌کند.

## تغییرات Runtime

1. `LessonStageContent` و `PilotContentRepository` فیلدهای جدید محتوای مرحله را بارگذاری می‌کنند.
2. صفحه معرفی درس، روایت و دعوت به عمل هر هفت مرحله را نمایش می‌دهد؛ وضعیت اتصال Activity همچنان صریح است.
3. کارت روایت مرحله در صفحه فعالیت، عنوان، روایت، دعوت به عمل، صوت اختیاری و Hint درخواستی را نمایش می‌دهد.
4. بازخورد راهنمای ماسکات از پیام موفقیت/اصلاح متناسب با مرحله استفاده می‌کند.
5. صفحه تکمیل درس، روایت مرحله Evidence را همراه با خلاصه Attemptهای موجود نشان می‌دهد.
6. قرارداد Pilot Pack در سه کپی مرجع همگام شد؛ Room v5 و ذخیره‌سازی تغییر نکرد.

## پوشش و وضعیت

- ۷ درس / ۲۷ فعالیت / ۱۸ مهارت حفظ شده‌اند.
- ۴۹/۴۹ جایگاه محتوای طراحی‌شده کامل از نظر فیلدهای نویسندگی هستند.
- ۲۱ جایگاه به Activity ID موجود متصل‌اند؛ Runtime هنوز روی Android تأیید نشده.
- ۱۴ جایگاه بدون Activity مستقل باقی‌اند؛ این کمبود در ماتریس حفظ شده.
- Story فقط ورود/زمینه‌سازی است؛ Evidence فقط Attemptهای واقعی را مرور می‌کند.

## تست‌ها

PASS: Domain suite، content stage validator، contracts، curriculum map، static Android Foundation، Android Doctor unit tests، SQLite migrations، assets، counting vertical slice static/host QA و lesson stage map schema.

Build environment: **2 PASS / 2 FAIL — BLOCKED**. JDK 21 و pin توزیع Gradle PASS؛ Wrapper JAR رسمی و Android SDK Platform 37 موجود نیستند. Android compile، `assembleDebug`، APK، Compose instrumentation، Room instrumentation و دستگاه واقعی NOT RUN.

## وضعیت انتشار

این نسخه برای ادامه توسعه محتوایی/فنی بسته‌بندی می‌شود؛ **Release Ready یا Android Runtime Verified نیست**. تأیید آموزگار و تکمیل Runtime برای ۱۴ Stage همچنان لازم است.
