# گزارش QA — Math Adventure v0.26.0

## دامنهٔ نسخه
اصلاح و آزمون اسکریپت پیش‌بررسی محیط Android؛ بدون تغییر محتوای آموزشی، منطق فعالیت‌ها، ساختار Room یا رفتار کودک.

## اصلاح خطای تشخیص JDK
- `doctor.sh` قبلاً به‌اشتباه دقیقاً JDK 17 را می‌خواست.
- اکنون JDK 17 یا بالاتر را قبول می‌کند و وجود `javac` را نیز می‌سنجد.
- JDK 21 نصب‌شده در محیط نویسندگی از جهت حداقل JDK سازگار است؛ هدف بایت‌کد Java همچنان 17 است.

## آزمون‌های اجراشده

| بررسی | نتیجه |
|---|---|
| تست خودکار `doctor.sh` | PASS — پنج سناریو |
| اعتبارسنجی قراردادها و Skill Graph | PASS |
| Kotlin domain smoke tests | PASS |
| Android foundation static validation | PASS |
| SQLite migration v1 تا v5 | PASS |
| Shell syntax check | PASS |

تست‌های doctor شامل JDK مجاز، JDK پایین‌تر از 17، SDK ناقص/غایب، SDK Platform 37 و Build Tools 37، و پیش‌نیاز Emulator هستند. SDKهای تستی در پوشهٔ موقت ساخته می‌شوند و ادعای نصب SDK واقعی نیستند.

## اتصال به CI
- Workflow قراردادها تست‌های Python مربوط به doctor را اجرا می‌کند.
- Workflow Android پس از نصب Platform 37 و Build Tools 37، `doctor.sh --require-sdk` را اجرا می‌کند.
- Workflow مربوط به Room instrumentation علاوه بر SDK، Emulator و تصویر API 36 Google APIs x86_64 را پیش‌بررسی می‌کند.
- JDK CI همچنان روی نسخهٔ 17 pin شده است.

## آنچه هنوز اجرا نشده
- Android Gradle Build و تولید APK.
- Gradle JUnit و Compose Runtime.
- Room instrumentation واقعی روی Emulator.
- تست TalkBack، لمس، ترتیب Focus، font scaling و RTL روی دستگاه واقعی.

## محدودیت محیط نویسندگی
- JDK محلی 21.0.12 است و مطابق شرط حداقل JDK 17 پذیرفته می‌شود.
- Android SDK و Emulator نصب نیستند.
- `./gradlew --version` به‌علت DNS در resolve کردن `services.gradle.org` شکست خورد؛ `container.download` نیز نتوانست distribution را دریافت کند.
- Kotlin CLI موجود 1.9.0 است؛ تست domain فعلی با آن PASS شد، اما Gradle/Kotlin Gradle Plugin نسخهٔ 2.4.20 در این محیط bootstrap و اجرا نشد.

## نتیجه
تشخیص JDK اصلاح شده و preflight محیط قابل‌آزمون است. این نسخه آمادگی واقعی Gradle Build یا تولید APK را اثبات نمی‌کند؛ مانع باقی‌مانده دسترسی به Android SDK و Gradle distribution است.
