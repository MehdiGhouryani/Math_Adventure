# خط مبنای ابزارها — Math Adventure v0.37

خط مبنای فعال فقط ابزارهای Android و اسکریپت‌های محلی است. Backend/Node/PostgreSQL/WorkManager در مسیر فعال نیستند.

| جزء | نسخهٔ پین‌شده | توضیح |
|---|---:|---|
| Android Gradle Plugin | 9.6.0 | پشتیبانی تا API 37؛ حداقل JDK برابر 17 |
| Gradle | 9.8.2 | نسخهٔ پیش‌فرض سازگار معرفی‌شده در یادداشت AGP 9.6.0؛ دریافت از طریق bootstrap دارای SHA-256 |
| JDK در CI | 17 | نسخهٔ تکرارپذیر CI؛ اجرای محلی با JDK 17 یا بالاتر پذیرفته می‌شود |
| Kotlin / Compose compiler plugin | 2.4.20 | نسخهٔ ثبت‌شده در Version Catalog |
| KSP | 2.3.14 | پردازش annotationهای Room |
| Compose BOM | 2026.09.00 | هماهنگ‌سازی کتابخانه‌های Compose |
| Activity Compose | 1.13.0 | Android entry point |
| Navigation Compose | 2.10.2 | Home/Pilot/Completion |
| Lifecycle | 2.11.1 | ViewModel و StateFlow collection |
| Room | 2.8.5 | SQLite persistence محلی، Schema v5 |
| Kotlin Coroutines | 1.11.0 | coroutine و Flow |
| AndroidX Test JUnit | 1.3.0 | تست Instrumentation |
| AndroidX Test Runner | 1.7.0 | اجرای تست دستگاه |
| Android compileSdk | 37 | پلتفرم موردنیاز برای Build |
| Android Build Tools | 37.0.0 | ابزارهای Build |
| Android targetSdk | 36 | موقت؛ پیش از انتشار بازبینی شود |
| Android minSdk | 26 | موقت؛ مطابق پروفایل دستگاه هدف بازبینی شود |
| Java bytecode target | 17 | هدف کامپایل؛ مستقل از نسخهٔ JDK اجراکنندهٔ Gradle |

**نکتهٔ JDK:** عدد ۱۷ در `compileOptions` هدف بایت‌کد است، نه الزام به نصب دقیق JDK 17. AGP 9.6 حداقل JDK 17 می‌خواهد؛ بنابراین JDK 21 نیز برای اجرای Gradle در این پروژه مجاز است. CI روی JDK 17 pin شده تا محیط آن تکرارپذیر بماند.

## پیش‌نیازهای Build

```bash
cd android
bash scripts/doctor.sh --require-sdk
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

برای اجرای Room instrumentation روی Emulator:

```bash
bash scripts/doctor.sh --require-emulator
./gradlew :app:connectedDebugAndroidTest
```

`doctor.sh` نسخهٔ Java را به‌صورت حداقل 17 بررسی می‌کند، وجود `javac`، Android SDK Platform 37.0 (`platforms;android-37.0`)، Build Tools 37.0.0 و در حالت Emulator ابزار `adb`، باینری Emulator و System Image مشخص‌شده را کنترل می‌کند. برای بررسی صرف JDK در محیط فاقد SDK می‌توان `--allow-missing-sdk` را به‌کار برد؛ این حالت آمادگی Build اندروید را تأیید نمی‌کند.

## وضعیت محیط نویسندگی v0.26

- OpenJDK 21.0.12 و `javac` نصب هستند؛ نسخهٔ 21 با حداقل JDK 17 سازگار است.
- Android SDK، Platform 37، Build Tools و Emulator نصب نیستند.
- resolve کردن `services.gradle.org` از این محیط به‌علت خطای DNS ممکن نشد؛ دریافت Gradle bootstrap نیز انجام نشد.
- در نتیجه Android Gradle Build، APK، Compose Runtime، Room Instrumentation و TalkBack هنوز اجرا نشده‌اند.
- پنج تست خود اسکریپت doctor با SDK ساختگی/ایزوله اجرا و PASS شدند؛ این تست‌ها جایگزین نصب SDK یا اجرای Gradle نیستند.

## منابع رسمی
- AGP 9.6.0 release notes: https://developer.android.com/build/releases/agp-9-6-0-release-notes
- Gradle 9.8.2 release notes: https://docs.gradle.org/9.8.2/release-notes.html
- Gradle releases: https://gradle.org/releases/
- Android SDK command line tools: https://developer.android.com/tools
- Kotlin/KSP/Room release references are pinned in `android/gradle/libs.versions.toml`.

ارتقای نسخه‌ها فقط با تغییر کنترل‌شده و پس از Build، unit tests و instrumentation انجام شود.
