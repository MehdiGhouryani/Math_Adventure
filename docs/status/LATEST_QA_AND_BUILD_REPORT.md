# گزارش یکپارچهٔ QA، Build و Runtime — v0.37.0

## جمع‌بندی وضعیت
- اعتبارسنجی قراردادها و ایستای مخزن در GitHub Actions: PASS (تمام ۱۴ مرحلهٔ workflow در کامیت fc9951393c1e148deadb14f647afeb01372ac03e).
- Android SDK Platform 37.0، Build Tools 37.0.0، Wrapper JAR رسمی و Doctor محیط CI: PASS.
- Gradle project configuration: FAIL در resolve کردن com.android.application نسخهٔ 9.6.0؛ پیش از Kotlin compilation متوقف شده است.
- :app:testDebugUnitTest، :app:assembleDebug، APK، Compose Runtime و Room instrumentation اجرا/تولید نشده‌اند؛ هیچ موفقیت Native ادعا نمی‌شود.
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

علاوه بر نتایج تاریخی v0.37، تمام ۱۴ مرحلهٔ workflow قراردادها در GitHub Actions روی کامیت fc9951393c1e148deadb14f647afeb01372ac03e با موفقیت اجرا شده‌اند (run 46184022737). اجرای محلی از این محیط ممکن نبود؛ بنابراین نتیجهٔ CI مرجع اجرای مجدد validatorها است.

## بررسی Android CI روی main — 2026-11-28

Run: https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46184022828

| مرحله | نتیجه | جزئیات |
|---|---|---|
| JDK 17 setup | PASS | OpenJDK 17 در GitHub Actions |
| Android SDK setup | PASS | android-actions/setup-android@v4 |
| SDK packages | PASS | platforms;android-37.0، build-tools;37.0.0 و Platform Tools |
| Gradle Wrapper JAR | PASS | دریافت از tag رسمی Gradle v9.8.2 و تأیید SHA-256 مورد انتظار |
| Android environment doctor | PASS | SDK و Build Tools مورد انتظار شناسایی شدند |
| Gradle project configuration | FAIL | پلاگین com.android.application نسخهٔ 9.6.0 از Google/Maven/Gradle Plugin Portal resolve نشد |

Gradle تا مرحلهٔ اجرای فرمان :app:testDebugUnitTest :app:assembleDebug پیش رفت، اما در ارزیابی تنظیمات پروژه و پیش از compile شدن هر فایل Kotlin متوقف شد. بنابراین این run هیچ نتیجه‌ای دربارهٔ صحت/خطای Kotlin یا Compose نمی‌دهد و APK تولید نشده است. خطای ثبت‌شده:
Plugin [id: com.android.application, version: 9.6.0, apply: false] was not found.

نسخهٔ پین‌شدهٔ AGP در android/gradle/libs.versions.toml خارج از دامنهٔ پاک‌سازی فاز ۱ است؛ تغییر آن نیازمند تصمیم جداگانهٔ toolchain و اجرای دوبارهٔ Build است.


## دسترس‌پذیری و responsive
پشتیبانی ایستای semantics، نام‌های دسترس‌پذیر، cueهای کوتاه و هدف لمسی ۴۸dp در سورس ثبت شده است. اجرای دستگاهیِ TalkBack، ترتیب تمرکز RTL، Font Scale، کنتراست و تعامل کودک هنوز تأیید نشده است. آزمون‌های عرض 320 تا 411dp مربوط به Prototype مرورگر هستند و نباید به‌عنوان تأیید Compose گزارش شوند.

## اصلاحات ساختاری این فاز
- Pilot Pack یکتا در Android runtime asset نگهداری می‌شود و نسخهٔ اضافی آن در contracts/ و snapshot مستندات حذف شده است.
- دو schema فعال در contracts/ نگهداری می‌شوند.
- مسیرهای اسکریپت‌های قرارداد، مرحله، دارایی‌ها و ساخت با ساختار مستندات جدید همگام شده‌اند.
- فایل‌های Kotlin زیر android/app/src/ در فاز پاک‌سازی تغییر نکرده‌اند.

## شرط خروج از وضعیت Blocked
ابتدا نسخهٔ AGP پین‌شده را با نسخهٔ واقعاً قابل resolve در Google Maven هم‌تراز کن؛ سپس :app:testDebugUnitTest، Lint، :app:assembleDebug و Room instrumentation را اجرا کن و لاگ‌ها و artifact واقعی را به گزارش نسخه اضافه کن.
