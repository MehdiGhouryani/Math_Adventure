# بازبینی آمادگی توسعه — Math Adventure v0.16

تاریخ: ۲۷ نوامبر ۲۰۲۶
مبنای بازبینی: پروژه v0.16، MA-01 تا MA-06، Pilot Pack نسخه‌دار و سورس Android فعلی.

## تصمیم اجرایی

**GO مشروط برای ادامه توسعه محلی Pilot؛ NO-GO برای انتشار عمومی، Production یا اعلام MVP کامل.**

اکنون Navigation، ViewModel و ذخیره‌سازی محلی Room در سورس وجود دارند. بااین‌حال، Build اندروید و تست‌های Room در این محیط اجرا نشده‌اند و باید روی میزبان Android SDKدار یا GitHub Actions پاس شوند.

## آنچه در کد وجود دارد

- Android Native با Kotlin و Jetpack Compose و جهت RTL فارسی.
- سه مقصد Navigation: خانه، Pilot و نتیجه.
- PilotSessionViewModel با StateFlow و عملیات coroutine.
- خواندن `packId`، `contentReleaseId` و `schemaVersion` از Pilot JSON.
- نشست‌های Room به همان انتشار محتوا متصل‌اند؛ نشست نسخه دیگر Resume نمی‌شود.
- ذخیره تلاش‌های CORRECT/INCORRECT، پاسخ خام، شناسه مهارت و hint count.
- تکمیل یکتا برای هر فعالیت در نشست و جلوگیری از ثبت پاسخ برای فعالیت غیرفعال.
- حفظ آخرین hint و بازیابی فعالیت بعدی در صورت بسته‌شدن برنامه پس از پاسخ درست.

## نتیجه آزمون‌های محلی

| بررسی | نتیجه | مرز نتیجه |
|---|---|---|
| Pure domain smoke | PASS | ۹ سناریوی evaluator و hint sequence |
| Contract validation | PASS | ۳ فعالیت، ۵۲ skill، ۲۲ عملیات API، ۳۰ وظیفه |
| Android foundation static validation | PASS | wiring فایل‌ها و شناسه انتشار؛ نه کامپایل Android |
| TOML / JSON / YAML / Shell | PASS | parse و syntax فایل‌های پیکربندی |
| Kotlin syntax scan | بدون خطای نحوی گزارش‌شده | کامپایل کامل نیست؛ AndroidX classpath در دسترس نبود |
| Gradle Android build | اجرا نشده | DNS برای دریافت Gradle و نبود SDK |
| Room instrumentation | تعریف شده، اجرا نشده | به Emulator/دستگاه Android نیاز دارد |

## محدودیت‌های فعلی

- داده پیشرفت فقط روی همین دستگاه است؛ Sync و حساب والد وجود ندارد.
- Room فعلاً رمزنگاری نشده است؛ `allowBackup=false` تنظیم شده، اما این جایگزین encryption نیست.
- لمس‌های نیمه‌کاره فعالیت CountSequence ذخیره نمی‌شوند.
- feedback موقت پاسخ اشتباه پس از بستن برنامه بازسازی نمی‌شود؛ Attempt ذخیره می‌ماند.
- Backend NestJS، CMS Next.js، DataStore، Outbox، WorkManager، Auth/OTP و Parent Dashboard هنوز پیاده نشده‌اند.
- محتوای Pilot draft است و تأیید نهایی آموزشی ندارد؛ mastery policy نیز پیاده نشده است.

## دروازه لازم برای PR بعدی

1. Gradle Sync و `:app:assembleDebug` روی JDK 17 و SDK 37 پاس شوند.
2. `:app:testDebugUnitTest` و `:app:connectedDebugAndroidTest` پاس شوند.
3. Room schema JSON تولیدشده commit شود.
4. مسیر دستی start → resume → wrong → hint → correct → force-stop → reopen روی Emulator و یک دستگاه واقعی بررسی شود.
5. خطاهای build/runtime قبل از افزودن Outbox یا Backend رفع شوند.

## وضعیت Production

برای Production هنوز تصمیم‌های میزبانی، OTP، encryption، consent، data retention/deletion، backup/restore، امنیت backend، بازبینی محتوای آموزشی و آزمون کودک/والد لازم‌اند.
