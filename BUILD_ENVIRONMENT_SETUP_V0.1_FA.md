# آماده‌سازی محیط Build اندروید — Math Adventure

**نسخه مبنا:** v0.28.0 / پیش‌نمایش بومی Compose Draft 0.1  
**وضعیت محیط این بسته:** `blocked_environment`  
**هدف:** فراهم‌کردن پیش‌نیازها برای Compile واقعی Kotlin/Compose، Unit Test و APK؛ بدون تغییر نسخه‌های پین‌شده پروژه.

## ۱. نسخه‌های قطعی پروژه

این نسخه‌ها از فایل‌های واقعی پروژه استخراج شده‌اند؛ نسخه جایگزین یا ارتقای خودکار پیشنهاد نمی‌شود.

| مؤلفه | نسخه/مقدار پروژه | نیاز |
|---|---:|---|
| Android Gradle Plugin | 9.6.0 | دقیقاً پین شده |
| Gradle Wrapper distribution | 9.8.2 `bin` | دقیقاً پین شده |
| Kotlin Gradle Plugin / Compose plugin | 2.4.20 | دقیقاً پین شده |
| KSP | 2.3.14 | دقیقاً پین شده |
| `compileSdk` | 37 | Android SDK Platform 37 لازم است |
| `targetSdk` | 36 | فعلاً provisional؛ تغییرش جزو این کار نیست |
| `minSdk` | 26 | فعلاً provisional؛ تغییرش جزو این کار نیست |
| SDK Build Tools | 37.0.0 | نسخه پیش‌فرض سازگار با AGP 9.6.0 |
| JDK | حداقل 17 | JDK 21 موجود در محیط قبلی از نظر نسخه کافی است |
| Java source/target | 17 | در `app/build.gradle.kts` |

طبق جدول سازگاری رسمی Android Gradle Plugin 9.6.0، Gradle لازم/پیش‌فرض 9.8.2، Build Tools پیش‌فرض 37.0.0، JDK لازم 17 و حداکثر API پشتیبانی‌شده 37 است. این با پیکربندی موجود پروژه هم‌خوان است.

## ۲. مواردی که در بسته موجود نیستند

1. `android/gradle/wrapper/gradle-wrapper.jar` در ZIP وجود ندارد. وجود `gradle-wrapper.properties` به‌تنهایی برای اجرای `gradlew` کافی نیست.
2. Android SDK در محیط فعلی شناسایی نشده است؛ `ANDROID_HOME` و `ANDROID_SDK_ROOT` تنظیم نیستند.
3. بنابراین نه `compileDebugKotlin`، نه `testDebugUnitTest`، نه `assembleDebug` و نه Instrumentation/Compose Runtime هنوز اجرا نشده‌اند.

## ۳. Android SDK packages موردنیاز

حداقل بسته‌های لازم برای Build این پروژه:

```text
platforms;android-37
build-tools;37.0.0
```

برای اتصال دستگاه یا Emulator و اجرای تست‌های واقعی نیز لازم است:

```text
platform-tools
emulator                         # فقط اگر Emulator ساخته/اجرا می‌شود
system-images;android-37;google_apis;x86_64  # نمونه برای میزبان x86_64؛ ABI را مطابق میزبان انتخاب کن
```

`platform-tools` و Emulator برای کامپایل Kotlin لازم نیستند؛ برای نصب APK، logcat، و تست دستگاه لازم‌اند.

### نصب با Android Studio

1. Android Studio را نصب/باز کن.
2. از مسیر **Tools → SDK Manager → SDK Platforms**، پلتفرم **Android API 37** را انتخاب کن.
3. از زبانه **SDK Tools**، **Android SDK Build-Tools 37.0.0** و **Android SDK Platform-Tools** را نصب کن.
4. فقط در صورت نیاز به تست مجازی، Android Emulator و یک System Image مناسب را نصب کن.
5. مسیر SDK را در متغیر `ANDROID_HOME` قرار بده. مسیر نصب وابسته به سیستم‌عامل/انتخاب کاربر است؛ آن را داخل مخزن hard-code نکن.
6. مجوزهای SDK را شخصاً در SDK Manager مرور و قبول کن. این پروژه/اسکریپت هیچ مجوزی را خودکار نمی‌پذیرد.

### نصب با Command-line Tools

پس از نصب رسمی Android SDK Command-line Tools و قرار گرفتن `sdkmanager` در `cmdline-tools/latest/bin`، فرمان نصب بسته‌ها به شکل زیر است:

```bash
sdkmanager "platforms;android-37" "build-tools;37.0.0" "platform-tools"
```

پذیرش License باید توسط صاحب محیط، پس از مرور متن رسمی مجوزها انجام شود؛ این راهنما عمداً `yes | sdkmanager --licenses` یا پذیرش خودکار را اجرا نمی‌کند.

## ۴. Gradle Wrapper — کنترل اصالت

نسخه پین‌شده توزیع در `android/gradle/wrapper/gradle-wrapper.properties` دارای SHA-256 زیر است:

```text
Gradle 9.8.2 bin distribution:
21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607

Gradle 9.8.2 Wrapper JAR:
3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98
```

فقط Wrapper JAR رسمی را از منبع انتشار Gradle تهیه کن و پیش از قرار دادن در `android/gradle/wrapper/gradle-wrapper.jar`، hash آن را با مقدار رسمی بالا مقایسه کن. از کپی تصادفی JAR از مخازن ناشناس یا از Gradle tag بدون تطبیق hash استفاده نکن؛ tag ممکن است JAR هم‌نسخه با checksum انتشار را در خود نداشته باشد.

منبع بررسی checksumها: `https://gradle.org/release-checksums/` و فهرست رسمی توزیع‌ها در `https://services.gradle.org/distributions/`.

## ۵. بررسی غیرمخرب محیط

از ریشه پروژه اجرا کن:

```bash
bash android/scripts/check-build-environment.sh
```

اسکریپت فقط نسخه‌ها، مسیرها، وجود packageها و checksum Wrapper را بررسی می‌کند. هیچ فایل پروژه را تغییر نمی‌دهد، چیزی دانلود نمی‌کند و License را قبول نمی‌کند.

نتیجه مورد انتظار پس از آماده‌سازی:

```text
BUILD ENVIRONMENT: READY FOR GRADLE BUILD
```

## ۶. ترتیب آزمون Build پس از آماده‌سازی

```bash
cd android
bash gradlew --version
bash gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug
```

سپس مسیر APK را بررسی کن:

```text
android/app/build/outputs/apk/debug/app-debug.apk
```

برای QA روی دستگاه/Emulator:

```bash
bash gradlew :app:connectedDebugAndroidTest
```

`connectedDebugAndroidTest` فقط وقتی اجرا می‌شود که دستگاه/Emulator متصل و ADB قابل‌دسترسی باشد.

## ۷. قواعد حفظ معماری در این مرحله

- Room v5 و Migrationهای v1 تا v5 در این گام تغییر نمی‌کنند.
- Preview هفت‌مرحله‌ای Draft همچنان از Progress و Room جدا است.
- `targetSdk=36` و `minSdk=26` به‌صورت خودکار تغییر نمی‌کنند.
- `local.properties`، مسیر SDK و فایل‌های محلی ماشین توسعه را به مخزن commit نکن.
- Build موفق، به‌تنهایی تأیید آموزشی، تأیید کودک یا مجوز انتشار محتوای Draft نیست.

## ۸. وضعیت واقعی هنگام تهیه راهنما

در محیط ساخت این بسته:

- OpenJDK 21 موجود بود.
- Android SDK و متغیرهای محیطی آن موجود/تنظیم نبودند.
- Wrapper JAR داخل بسته نبود.
- دسترسی شبکه/DNS محیط ساخت به `services.gradle.org` برقرار نشد؛ بنابراین JAR رسمی را نتوانستم دریافت و به checksum تطبیق دهم.
- هیچ SDK license پذیرفته نشد.

بنابراین این سند پیش‌نیازها و رویه را دقیق می‌کند، اما ادعای Build موفق ندارد.

## منابع رسمی

- Android Gradle Plugin 9.6.0 release notes and compatibility matrix: https://developer.android.com/build/releases/agp-9-6-0-release-notes
- Android SDK Command-line Tools: https://developer.android.com/tools
- Gradle official release checksums: https://gradle.org/release-checksums/
- Gradle official distribution repository: https://services.gradle.org/distributions/
- Gradle Wrapper documentation: https://docs.gradle.org/current/userguide/gradle_wrapper.html
