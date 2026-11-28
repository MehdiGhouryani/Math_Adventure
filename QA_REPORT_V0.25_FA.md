# گزارش QA — Math Adventure v0.25.0

## دامنه
برچسب‌های معنایی فارسی برای محتوای تصویری Activity Prompt Renderer اضافه شده‌اند. هیچ محتوای آموزشی، پاسخ صحیح/غلط، سیاست پیشرفت یا مدل ذخیره‌سازی تغییر نکرده است.

## آزمون‌های محلی اجراشده

| بررسی | پروژه کامل | سورس مستقل Android |
|---|---:|---:|
| Contract validation | PASS | PASS* |
| Kotlin domain smoke tests، شامل Accessibility Text | PASS | PASS |
| Android Local-First static validation | PASS | PASS |
| SQLite migration v1→v5 | PASS | PASS |

`*` در بسته مستقل، cross-check سند MA-02 و backlog کامل اجرا نمی‌شود چون آن اسناد در بسته سورس مستقل قرار ندارند. در پروژه کامل هر دو بررسی اجرا و تأیید شدند.

## جزئیات دامنهٔ آزمون
- ۷ فعالیت Pilot و ۶ نوع Renderer اعتبارسنجی شدند.
- متن‌های accessibility با اعداد فارسی، برچسب گروه‌ها، شماره مهره و وضعیت شمارش بررسی شدند.
- برچسب RemoveObjects عمداً تعداد باقی‌مانده را اعلام نمی‌کند تا پاسخ فعالیت را افشا نکند.
- چرخهٔ منبع Skill Graph یعنی `MA-G1-CNT-006 ↔ MA-G1-NUM-008` به‌عنوان هشدار حفظ شده و خودکار اصلاح نشده است.
- migrationهای SQLite از v1 تا v5 با SQLite اجرا شدند؛ مهاجرت Room v4→v5 در instrumentation واقعی دستگاه اجرا نشده است.

## موارد تأییدنشده / اجرا نشده
- Android Gradle Build و تولید APK.
- Gradle JUnit؛ JUnit wrapper مربوط به helper اضافه شده، اما آزمون از مسیر Gradle اجرا نشده است.
- Compose runtime و semantics tree واقعی.
- Android Emulator، دستگاه فیزیکی، TalkBack، ترتیب فوکوس و رفتار بزرگ‌نمایی فونت.
- تست لمسی واقعی و بررسی چیدمان RTL در اندازه‌های مختلف.

## علت محدودیت محیط
- `ANDROID_SDK_ROOT` و `ANDROID_HOME` تنظیم نشده و Android SDK/Emulator در محیط نصب نیست.
- `android/scripts/doctor.sh` این نبود را گزارش کرد.
- `java` نصب‌شده JDK 21 است، درحالی‌که toolchain پروژه JDK 17 را pin کرده است.
- تلاش `./gradlew --version` به‌علت خطای DNS در resolve کردن `services.gradle.org` ناموفق بود.

## نتیجه
چهار بررسی محلی روی پروژه کامل و سورس مستقل PASS شدند. این نتایج compile/build شدن برنامه یا تأیید تجربهٔ واقعی TalkBack را اثبات نمی‌کنند. پیش از هر انتشار یا تحویل APK، Build روی CI/Android Studio با JDK 17 و تست دستگاه لازم است.
