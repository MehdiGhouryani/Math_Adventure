# راهنمای Build محلی — Windows و Linux

## پیش‌نیازهای ثابت پروژه

- JDK 17 یا بالاتر؛ نسخه محیطی v0.31 برابر JDK 21 است.
- Android SDK Command-line Tools، Platform 37، Build Tools 37.0.0 و Platform Tools.
- Wrapper توزیع Gradle 9.8.2؛ checksum توزیع در `android/gradle/wrapper/gradle-wrapper.properties` ثابت شده است.
- `ANDROID_HOME` یا `ANDROID_SDK_ROOT` به مسیر SDK اشاره کند. `local.properties` دستگاه شخصی را به Git/ZIP اضافه نکنید.

## Linux (Bash)

```bash
export JAVA_HOME=/path/to/jdk-21
export ANDROID_HOME="$HOME/Android/Sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$JAVA_HOME/bin:$PATH"

cd Math_Adventure_Project_v0.31/android
sdkmanager --licenses
sdkmanager "platforms;android-37" "build-tools;37.0.0" "platform-tools"
bash scripts/bootstrap-gradle-wrapper.sh
bash scripts/check-build-environment.sh
./gradlew --version
./gradlew --no-daemon :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

برای Emulator:

```bash
sdkmanager "emulator" "system-images;android-36;google_apis;x86_64"
./gradlew --no-daemon :app:connectedDebugAndroidTest
```

## Windows PowerShell

1. JDK 21 و Android Studio/Command-line Tools نصب شوند.
2. `$env:JAVA_HOME`، `$env:ANDROID_HOME` و `$env:ANDROID_SDK_ROOT` را تنظیم و `platform-tools` و `cmdline-tools\latestin` را به PATH اضافه کنید.
3. در PowerShell:

```powershell
& "$env:ANDROID_HOME\cmdline-tools\latestin\sdkmanager.bat" --licenses
& "$env:ANDROID_HOME\cmdline-tools\latestin\sdkmanager.bat" "platforms;android-37" "build-tools;37.0.0" "platform-tools"
```

4. برای Wrapper رسمی، Git Bash نصب کنید و از ریشه پروژه اجرا کنید:

```bash
bash android/scripts/bootstrap-gradle-wrapper.sh
```

5. از پوشه `android`:

```powershell
.\gradlew.bat --version
.\gradlew.bat --no-daemon :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

برای Instrumentation، Emulator سازگار را در Android Studio اجرا و سپس `:app:connectedDebugAndroidTest` را اجرا کنید.

## خروجی و کنترل

APK مورد انتظار:
`android/app/build/outputs/apk/debug/app-debug.apk`

پس از Build واقعی:

```bash
sha256sum app/build/outputs/apk/debug/app-debug.apk
```

نام package `com.mathadventure.app` و `versionName=0.31.0` / `versionCode=31` در Gradle ثبت شده‌اند. تا اجرای موفق فرمان‌ها، APK/Build موفق گزارش نشود.
