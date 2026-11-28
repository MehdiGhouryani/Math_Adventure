
# خط مبنای ابزارها — Math Adventure v0.37

خط مبنای فعال فقط ابزارهای Android و اسکریپت‌های محلی است. Backend/Node/PostgreSQL/WorkManager در مسیر فعال نیستند.

| جزء | نسخهٔ پین‌شده | دلیل و محدودهٔ سازگاری |
|---|---:|---|
| Android Gradle Plugin | **9.3.3** | انتشار پایدار فعلی در شاخهٔ AGP 9.3؛ پشتیبانی از API 37 و Build Tools 36.0.0 |
| Gradle | **9.7.0** | نسخهٔ سازگار با AGP 9.3 و بالاترین نسخهٔ پشتیبانی‌شدهٔ کامل KGP 2.4.20 |
| JDK در CI | **17** | حداقل runtime موردنیاز AGP 9.x؛ CI روی Temurin 17 ثابت شده است |
| Kotlin / Compose compiler plugin | **2.4.20** | محدودهٔ سازگاری کامل تا AGP 9.3.1 و Gradle 9.7.0 |
| KSP | **2.3.14** | پردازش annotationهای Room |
| Compose BOM | **2026.09.00** | هماهنگ‌سازی کتابخانه‌های Compose |
| Activity Compose | **1.13.0** | Android entry point |
| Navigation Compose | **2.10.2** | Home/Pilot/Completion |
| Lifecycle | **2.11.1** | ViewModel و StateFlow collection |
| Room | **2.8.5** | SQLite persistence محلی، Schema v5 و KSP |
| Kotlin Coroutines | **1.11.0** | coroutine و Flow |
| AndroidX Test JUnit | **1.3.0** | تست Instrumentation |
| AndroidX Test Runner | **1.7.0** | اجرای تست دستگاه |
| Android compileSdk | **37** (platforms;android-37.0) | API هدف کامپایل؛ حداکثر API پشتیبانی‌شده توسط AGP 9.3 |
| Android Build Tools | **36.0.0** | نسخهٔ پیش‌فرض AGP 9.3 |
| Android targetSdk | **36** | موقت؛ پیش از انتشار بازبینی شود |
| Android minSdk | **26** | موقت؛ مطابق پروفایل دستگاه هدف بازبینی شود |
| Java bytecode target | **17** | هدف کامپایل؛ مستقل از JDK اجراکنندهٔ Gradle |

## دلیل انتخاب

در تاریخ 2026-11-28، پین com.android.application:9.6.0 از Google Maven قابل resolve نبود؛ 9.6.0 هنوز نسخهٔ پایدار نبود. AGP پایدار 9.3.3 در مخزن Google منتشر شده و از API 37 پشتیبانی می‌کند. ماتریس رسمی Kotlin Gradle Plugin 2.4.20، Gradle 9.7.0 و AGP تا 9.3.1 را در محدودهٔ پشتیبانی کامل اعلام می‌کند؛ بنابراین برای سازگاری patch-level در شاخهٔ AGP 9.3 از 9.3.3 همراه Gradle 9.7.0 استفاده می‌شود. حداقل Gradle موردنیاز AGP 9.3 برابر 9.5 است و Gradle 9.7.0 از آن بالاتر است.

هر دو launcher سفارشی Linux (android/gradlew) و Windows (android/gradlew.bat) توزیع Gradle 9.7.0 را با checksum رسمی یکسان دریافت/اجرا می‌کنند. فایل gradle-wrapper.properties نیز همین URL و distributionSha256Sum را پین می‌کند؛ CI صحت Wrapper JAR رسمی را جداگانه بررسی می‌کند. اسکریپت static validation هم نسخه، checksum و مجوز اجرایی launcher لینوکس را کنترل می‌کند.

## پیش‌نیازها و فرمان‌های Build

Linux / macOS با Bash:

```bash
cd android
bash scripts/doctor.sh --require-sdk
./gradlew --no-daemon :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:assembleDebug
```

Room instrumentation روی Emulator:

```bash
bash scripts/doctor.sh --require-emulator
./gradlew :app:connectedDebugAndroidTest
```

Windows PowerShell:

```powershell
cd android
.\gradlew.bat --no-daemon :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:assembleDebug
```

doctor.sh نسخهٔ Java را به‌صورت حداقل 17 بررسی می‌کند، وجود javac، Android SDK Platform 37.0، Build Tools 36.0.0 و در حالت Emulator ابزار adb، باینری Emulator و System Image مشخص‌شده را کنترل می‌کند. برای بررسی صرف JDK در محیط فاقد SDK می‌توان --allow-missing-sdk را به‌کار برد؛ این حالت آمادگی Build اندروید را تأیید نمی‌کند.

## وضعیت محیط نویسندگی و CI

- CI روی Ubuntu با Temurin JDK 17، Android SDK Platform 37.0 و Build Tools 36.0.0 اجرا می‌شود.
- Toolchain و plugin resolution اکنون تا اجرای taskهای Gradle پیش می‌رود؛ نتیجهٔ نهایی testDebugUnitTest، کامپایل androidTest، assembleDebug و Room instrumentation فقط پس از اجرای موفق GitHub Actions ثبت می‌شود.
- نصب SDK/Emulator و اجرای Build به‌صورت محلی از محیط ویرایش مخزن انجام نشده است؛ وضعیت رسمی اجرای Native از GitHub Actions خوانده می‌شود.

## منابع رسمی

- AGP 9.3 release notes: https://developer.android.com/build/releases/agp-9-3-0-release-notes
- AGP compatibility table: https://developer.android.com/build/releases/about-agp
- Kotlin Gradle compatibility: https://kotlinlang.org/docs/gradle-configure-project.html
- Gradle 9.7.0 release notes: https://docs.gradle.org/9.7.0/release-notes.html
- Gradle distribution / wrapper checksums: https://gradle.org/release-checksums/
- Android SDK command line tools: https://developer.android.com/tools

ارتقای نسخه‌ها فقط با تغییر کنترل‌شده و پس از Build، unit tests و instrumentation انجام شود.
