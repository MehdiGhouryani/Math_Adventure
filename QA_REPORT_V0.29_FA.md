# گزارش QA — Math Adventure v0.29.0

تاریخ: ۲۷ نوامبر ۲۰۲۶

## نتایج اجراشده

| تست | نتیجه واقعی | محدوده |
|---|---|---|
| `python scripts/validate_contracts.py` | PASS | ۲۷ فعالیت، ۷ درس، ۱۸ Skill ID، ۱۰ Renderer، Schema و duplicate checks، ۵۲ مهارت و ۲۵ بخش؛ چرخه Skill Graph فقط گزارش شد و دست‌نخورده ماند. |
| `python scripts/validate_grade1_curriculum_map.py` | PASS | ۵ جهان، ۲۵ بخش، ۵۲ مهارت و backlinkهای فعالیت/Trace همگام. |
| `python scripts/test_android_doctor.py` | PASS | ۵ سناریوی Mocked doctor؛ این تست‌ها وجود واقعی SDK را اثبات نمی‌کنند. |
| `bash android/scripts/test-domain.sh` | PASS | Accessibility text، ۱۷ evaluator case، ۱۴ valid prompt، ۱۴ invalid content، Learning Trail، Feedback، Adaptive Learning و Learning Engine. |
| `python scripts/validate_android_foundation.py` | PASS | اتصال ایستای Local-First، Room v5، ۲۷ فعالیت، ۷ درس، Registry و wiring اصلی. Compile واقعی نیست. |
| `python scripts/test_local_sqlite_migrations.py` | PASS | منطق migration v1 تا v5 و جداسازی داده Review در SQLite test harness. |
| `python scripts/test_visual_assets.py` | PASS | ۱۱ WebP و PNG launcher، مسیر intro/completion و asset references. |
| `python 06_Prototype/test_g1_counting_vertical_slice.py` | PASS | Stage metadata، ترتیب مستقل شمارش، unique tap، hint/transfer/evidence و سناریوهای عرض 320/360/390 در test harness. دستگاه واقعی نیست. |
| `bash android/scripts/check-build-environment.sh` | BLOCKED | JDK و Gradle pin PASS؛ Wrapper JAR و Android SDK متغیرها FAIL. |
| `bash android/scripts/doctor.sh` | FAIL (محیط) | JDK/javac/Kotlin CLI PASS؛ Android SDK FAIL. |

## Build

- JDK: OpenJDK 21.0.12.1 موجود.
- Kotlin CLI: kotlinc-jvm 1.9.0 موجود؛ فقط تست‌های Domain مستقل از Compose با آن اجرا شده‌اند.
- Gradle distribution: 9.8.2 در properties pin شده و hash توزیع مطابق انتظار است.
- `android/gradle/wrapper/gradle-wrapper.jar`: موجود نیست؛ JAR ساختگی/جایگزین تولید نشده است.
- `ANDROID_HOME` و `ANDROID_SDK_ROOT`: تنظیم نشده‌اند.
- `platforms/android-37/android.jar`: در دسترس نیست.
- `:app:compileDebugKotlin`, `assembleDebug`, APK و tests Instrumentation: اجرا نشدند.

## QA UI/Accessibility

- Compose source و semantics فارسی بررسی ایستا شده‌اند.
- Prototype test harness ابعاد 320/360/390 را بررسی می‌کند؛ این به معنی Screenshot یا Layout QA روی دستگاه Android نیست.
- عرض 375/411dp، تبلت/صفحه بزرگ، Font Scale بزرگ در Compose Runtime، Landscape، TalkBack واقعی، ترتیب Focus واقعی و Reduce Motion در دستگاه آزموده نشده‌اند.
- AudioInstruction از Android TTS با locale `fa-IR` استفاده می‌کند؛ فقط در صورت پشتیبانی Engine صدای فارسی پخش می‌شود. اجرای صوت روی دستگاه انجام نشده است.

## ریسک و موارد باقی‌مانده

1. Android source کامل Compose در این محیط compile نشده و احتمال خطای build/runtime خارج از تست‌های pure-domain همچنان وجود دارد.
2. همه محتوا Draft است؛ تأیید آموزگار انجام نشده.
3. شواهد، تعداد تلاش و Hint ثبت می‌شوند؛ Mastery یا صلاحیت رسمی نتیجه‌گیری نمی‌شود.
4. بعضی خانواده‌ها هنوز تعامل کامل دست‌ورزی ندارند: PairingBoard، DataGrid/Tally creation و free manipulation برای Combine/Remove.
5. PDF کتاب و راهنمای معلم در baseline نیست؛ Source Trace به اسناد blueprint/backlog متکی است.
6. Skill Graph cycle `MA-G1-CNT-006 ↔ MA-G1-NUM-008` محفوظ است.

## نتیجه

**Domain/contract/static/local-data/asset checks: PASS. Android Build and runtime acceptance: NOT VERIFIED / BLOCKED.** این نسخه سورس کامل و ادامه‌پذیر است، نه APK تأییدشده یا محتوای آموزشی نهایی.
