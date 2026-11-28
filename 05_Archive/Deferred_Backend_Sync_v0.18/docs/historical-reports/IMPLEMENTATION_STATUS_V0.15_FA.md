# وضعیت پیاده‌سازی — v0.15

تاریخ: ۲۷ نوامبر ۲۰۲۶

## جمع‌بندی

نسخه v0.15 اولین اسکلت واقعی مخزن و پوسته Android را اضافه می‌کند. این نسخه هنوز MVP کامل یا APK تأییدشده نیست.

## انجام‌شده در این نسخه

### Repository foundation
- ساخت monorepo با workspaceهای `android/`, `backend/`, `cms/`, `contracts/`, `ops/` و `scripts/`.
- افزودن `.gitignore`, `.editorconfig`, `.gitattributes`, PR template، CODEOWNERS placeholder و راهنمای مشارکت.
- افزودن CI قراردادها و CI ساخت Android.
- pin کردن Toolchain و اضافه‌کردن launcher سفارشی Gradle با بررسی SHA-256 توزیع رسمی.

### Android pilot shell
- پروژه Android Native با Kotlin و Jetpack Compose ایجاد شد.
- RTL در سطح ریشه فعال است.
- تم اولیه کرم/فیروزه‌ای ساخته شد؛ هنوز با High-Fidelity نهایی قفل نشده است.
- Pilot Pack نسخه‌دار از assets خوانده می‌شود.
- mapper فقط دو renderer مجاز Pilot را می‌پذیرد: `count_objects` و `continue_pattern`.
- renderer شمارش ترتیبی، renderer شمارش تعداد کل، renderer ادامه الگو، evaluator دامنه‌ای، راهنمایی مرحله‌ای و بازخورد حمایتی اضافه شد.
- وضعیت mastery محاسبه نمی‌شود؛ فقط enumهای canonical برای مراحل بعدی تعریف شده‌اند.

### قرارداد و محتوا
- `answerOptions` برای تمرین عددی CNT-002 در Pilot fixture صریح شد.
- فایل قرارداد در `contracts/` مرجع جاری مخزن است؛ نسخه مستنداتی برای جلوگیری از drift بررسی می‌شود.

## آزمون‌های اجراشده در این محیط

| آزمون | نتیجه | توضیح |
|---|---|---|
| Kotlin pure-domain smoke checks | PASS | ۹ حالت evaluator + ترتیب hint |
| Contract validation | PASS | ۳ فعالیت، ۲ renderer، ۳ skill، ۵۲ Skill ID، ۲۲ API operation، ۳۰ task/dependency |
| JSON Schema | PASS | fixture با schema 2020-12 اعتبارسنجی شد |
| OpenAPI refs | PASS | ۲۲ operation ID و ارجاعات داخلی بررسی شدند |
| bash syntax | PASS | اسکریپت‌های محلی shell بررسی شدند |
| Android Gradle build | NOT RUN | Android SDK، adb و Gradle از پیش نصب نبودند و شبکه برای دانلود ابزار در این محیط در دسترس نیست |
| Emulator/device QA | NOT RUN | دستگاه یا Emulator متصل نبود |

## کارهای عمداً انجام‌نشده

- Backend NestJS، CMS Next.js و سرویس‌های واقعی هنوز ساخته نشده‌اند.
- Room، DataStore، WorkManager، Outbox، API integration و persistence هنوز پیاده نشده‌اند.
- OTP واقعی، token storage، auth، parent gate و child profile هنوز پیاده نشده‌اند.
- هیچ گزارش mastery/درصد تسلط تولید نمی‌شود.
- ماسکات و High-Fidelity نهایی هنوز تصویب نشده‌اند.
- داده نمونه Pilot در این مرحله محلی و draft است و برای انتشار آموزشی تأیید نشده است.

## تصمیم‌های موقت که پیش از انتشار باید تأیید شوند

- `applicationId = com.mathadventure.app` موقت است.
- `minSdk = 26` بر اساس device profile نهایی نشده است.
- `targetSdk = 36` قبل از انتشار باید با Play target policy همان زمان بازبینی شود.
- انتخاب provider پیامک، hosting region، storage، backup، retention و policy حقوقی باز است.

## نتیجه

- Repository foundation: آماده بازبینی PR.
- Compose pilot shell: شروع شده و منطق دامنه قابل آزمون مستقل است.
- آمادگی اجرای APK: نیازمند Android SDK 37 و JDK 17 روی میزبان توسعه و اجرای CI.
- آمادگی MVP کامل/Production: هنوز تأیید نشده است.
