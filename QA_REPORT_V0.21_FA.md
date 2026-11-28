# QA Report — Math Adventure v0.21.0

## نتایج اجراشده
| بررسی | نتیجه | جزئیات |
|---|---|---|
| Pure Kotlin domain | PASS | evaluator + hint sequence |
| Content validator | PASS | ۷ Renderer معتبر + ۱۲ محتوای نامعتبر |
| Learning Graph & Evidence | PASS | cycle surfaced؛ evidence بدون mastery |
| Learning Trail | PASS | ۵ حالت، countها، evidence و شناسه ناشناخته |
| Contract validation | PASS | ۷ فعالیت / ۵ درس / ۶ Renderer / ۵۲ مهارت / ۲۵ بخش |
| Android local-first static | PASS | DAO/Repository/ViewModel/UI و scope محلی |
| SQLite migration exercise | PASS | DDL v1→v4، cascade و حفظ داده‌ها |

## تست‌های اضافه‌شده ولی اجرا‌نشده
- `LearningTrailBuilderTest`: سه JUnit.
- Android Room/Compose integration test روی Emulator.
- Android Gradle Build / APK.

## محدودیت محیط
`./gradlew --version` تلاش شد؛ Gradle bootstrap به خطای DNS ختم شد:
`Could not resolve host: services.gradle.org`.
در این محیط Android SDK، adb و Emulator نیز موجود نیستند. بنابراین هیچ ادعای Build/Runtime Compose یا Instrumentation PASS داده نمی‌شود.

## بررسی رفتاری مدل Trail
- بدون نشست: همه درس‌ها `UPCOMING`.
- فعالیت جاری در یک درس: آن درس `CURRENT`.
- بخشی از فعالیت‌های درس تکمیل شده و فعالیت جاری در درس دیگر: `IN_PROGRESS`.
- تمام فعالیت‌های یک درس در جدول Completion موجود است: `COMPLETED`.
- شناسه‌های قدیمی/ناشناخته از انتشار قبلی در شمارش فعلی نادیده گرفته می‌شوند.
- هیچ درس قفل نمی‌شود.

## نکته آموزشی
«پاسخ ثبت‌شده» و «فعالیت تکمیل‌شده» فقط شاهد رویداد هستند؛ سیستم درصد تسلط، رتبه، سطح یادگیری یا وضعیت پایدار کودک تعیین نمی‌کند.
