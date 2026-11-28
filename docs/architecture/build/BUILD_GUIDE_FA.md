
# راهنمای Build محلی — Windows و Linux

## پیش‌نیازهای ثابت پروژه

- JDK 17 یا بالاتر.
- Android SDK Command-line Tools، Platform 37.0 (platforms;android-37.0)، Build Tools 36.0.0 و Platform Tools.
- Gradle 9.7.0؛ نسخه و checksum توزیع در هر دو launcher، gradle-wrapper.properties و validatorهای مخزن همگام هستند.
- ANDROID_HOME یا ANDROID_SDK_ROOT به مسیر SDK اشاره کند. local.properties دستگاه شخصی را به Git/ZIP اضافه نکنید.

## Linux (Bash)

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME="$HOME/Android/Sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$JAVA_HOME/bin:$PATH"

cd Math_Adventure/android
sdkmanager --licenses
sdkmanager "platforms;android-37.0" "build-tools;36.0.0" "platform-tools"
bash scripts/bootstrap-gradle-wrapper.sh
bash scripts/check-build-environment.sh
./gradlew --version
./gradlew --no-daemon :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:assembleDebug
```

برای Emulator:

```bash
sdkmanager "emulator" "system-images;android-36;google_apis;x86_64"
bash scripts/doctor.sh --require-emulator
./gradlew --no-daemon :app:connectedDebugAndroidTest
```

## Windows PowerShell

1. JDK 17 یا بالاتر و Android Studio/Command-line Tools نصب شوند.
2. متغیرهای JAVA_HOME، ANDROID_HOME و ANDROID_SDK_ROOT را تنظیم و platform-tools و cmdline-tools\latest\bin را به PATH اضافه کنید.
3. در PowerShell:

```powershell
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" --licenses
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" "platforms;android-37.0" "build-tools;36.0.0" "platform-tools"
```

4. از پوشه android:

```powershell
.\gradlew.bat --version
.\gradlew.bat --no-daemon :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin :app:assembleDebug
```

برای Instrumentation، Emulator با API 36 و Google APIs را در Android Studio اجرا و سپس :app:connectedDebugAndroidTest را اجرا کنید.

## خروجی و کنترل

APK مورد انتظار:
android/app/build/outputs/apk/debug/app-debug.apk

پس از Build واقعی:

```bash
sha256sum app/build/outputs/apk/debug/app-debug.apk
```

نام package com.mathadventure.app و versionName=0.37.0 / versionCode=37 در Gradle ثبت شده‌اند. تا اجرای موفق فرمان‌ها، APK/Build موفق گزارش نشود.
