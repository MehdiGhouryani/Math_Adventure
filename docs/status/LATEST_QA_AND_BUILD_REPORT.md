# گزارش یکپارچهٔ QA، Build و Runtime — v0.37.0

## جمع‌بندی وضعیت
- اعتبارسنجی‌های قرارداد و ایستای مخزن: PASS طبق گزارش اجرای v0.37.
- آمادگی Android Build در محیط نویسندگی: BLOCKED (۲ PASS / ۲ FAIL در پیش‌پرواز).
- APK / Compose Runtime / Emulator / Room instrumentation: اجرا نشده؛ هیچ موفقیت Native ادعا نمی‌شود.
- محتوا: ۴۹ Stage و محتوای آموزشی World 1 همچنان Draft و نیازمند بازبینی آموزگار.

## اعتبارسنجی‌های ثبت‌شده به‌عنوان PASS
| بررسی | نتیجهٔ گزارش‌شده | توضیح |
|---|---|---|
| scripts/validate_contracts.py | PASS | ۴۱ Activity، ۴۹ Stage، ۳۵ Stage فعالیت‌محور؛ چرخه Skill Graph حفظ شد |
| scripts/validate_world1_stage_content.py | PASS | ۷ درس و ۴۹ رکورد Stage |
| scripts/test_stage_activity_order.py | PASS | پوشش و ترتیب canonical برای ۷ درس / ۴۱ Activity |
| scripts/validate_student_text_density.py | PASS | اتصال cueهای کوتاه و تجربهٔ visual-first |
| scripts/validate_grade1_curriculum_map.py | PASS | ۵ جهان، ۲۵ بخش، ۵۲ مهارت در نقشهٔ کامل |
| scripts/test_android_doctor.py | PASS | پنج تست قطعی اسکریپت Doctor با SDK موقت |
| scripts/validate_android_foundation.py | PASS | بررسی ایستای معماری Local-First و wiring |
| scripts/test_local_sqlite_migrations.py | PASS | اجرای DDL مهاجرت‌های SQLite v1 تا v5 |
| scripts/test_visual_assets.py | PASS | ۱۱ تصویر اصلی، ۸ صحنهٔ 512×512 و foreground لانچر |
| android/scripts/test-domain.sh | PASS | بررسی‌های Kotlin domain مستقل از Android Gradle |
| Browser prototype checks | PASS (historical) | فقط Prototype مرورگر؛ معادل Compose یا Android Runtime نیست |

این نتایج از گزارش QA نسخهٔ v0.37 منتقل شده‌اند؛ در این پاک‌سازی، اجرای محلی مجدد همهٔ validatorها ممکن نبود، زیرا checkout محلی مخزن در محیط اجرا به‌علت نبود DNS برای GitHub در دسترس نبود. Workflow قراردادها باید پس از Push روی GitHub دوباره اجرا و نتیجهٔ واقعی آن ثبت شود.

## پیش‌پرواز Android Build
فرمان ثبت‌شده: bash android/scripts/check-build-environment.sh

| جزء | نتیجه | جزئیات |
|---|---|---|
| JDK | PASS | OpenJDK 21.0.12.1 |
| Gradle distribution | PASS | نسخهٔ 9.8.2 و checksum مورد انتظار |
| Official Gradle Wrapper JAR | FAIL | فایل رسمی Wrapper JAR حاضر نیست |
| Android SDK environment | FAIL | ANDROID_HOME و ANDROID_SDK_ROOT تنظیم نشده‌اند |

نتیجه: **۲ PASS / ۲ FAIL — BUILD ENVIRONMENT: BLOCKED**.

بنابراین موارد زیر هنوز اجرا نشده‌اند:
- Gradle dependency resolution و Android/Kotlin/Compose compilation
- :app:testDebugUnitTest، :app:lintDebug و :app:assembleDebug
- تولید و نصب APK
- Compose UI tests، Room instrumentation، Emulator و Native Runtime
- TalkBack واقعی، RTL focus، Font Scale، Reduce Motion و آزمون دستگاه واقعی

## دسترس‌پذیری و responsive
پشتیبانی ایستای semantics، نام‌های دسترس‌پذیر، cueهای کوتاه و هدف لمسی ۴۸dp در سورس ثبت شده است. اجرای دستگاهیِ TalkBack، ترتیب تمرکز RTL، Font Scale، کنتراست و تعامل کودک هنوز تأیید نشده است. آزمون‌های عرض 320 تا 411dp مربوط به Prototype مرورگر هستند و نباید به‌عنوان تأیید Compose گزارش شوند.

## اصلاحات ساختاری این فاز
- Pilot Pack یکتا در Android runtime asset نگهداری می‌شود و نسخهٔ اضافی آن در contracts/ و snapshot مستندات حذف شده است.
- دو schema فعال در contracts/ نگهداری می‌شوند.
- مسیرهای اسکریپت‌های قرارداد، مرحله، دارایی‌ها و ساخت با ساختار مستندات جدید همگام شده‌اند.
- فایل‌های Kotlin زیر android/app/src/ در فاز پاک‌سازی تغییر نکرده‌اند.

## شرط خروج از وضعیت Blocked
Wrapper رسمی را با اسکریپت checksum-verified دریافت کن؛ SDK Platform 37 / Build Tools 37.0.0 را نصب کن؛ سپس unit tests، lint، assemble، instrumentation و QA دستگاهی را اجرا و لاگ‌ها و artifact واقعی را به گزارش نسخه اضافه کن.
