# وضعیت پیاده‌سازی Math Adventure — v0.31.0

- نسخه محصول/Android: `0.31.0` / `versionCode=31`.
- Baseline: `MathAdventure_v0.30.0.zip` با SHA-256 مورد انتظار؛ هش بسته پیش از استخراج با مقدار مأموریت تطبیق داشت و `unzip -t` موفق بود.
- محدوده: فقط جهان اول؛ ۵ بخش، ۷ درس، ۲۷ Activity ID و ۱۸ Skill ID حفظ شده‌اند.
- Room: نسخه ۵ حفظ شده؛ Schema و Migration جدیدی اضافه نشده است.
- Content Release: `world-1-0.31.0-draft-001` برای جلوگیری از Resume روی محتوای تغییریافته.
- وضعیت همه محتوا: `draft_requires_educator_review`.

## پیاده‌سازی v0.31

1. دسته‌بندی چندشیئی برای `category_sort`: انتخاب شیء، انتخاب دسته مقصد، انتقال مجدد، جلوگیری از تخصیص تکراری، Undo، Reset، event trace و ثبت پاسخ نگاشت‌شده.
2. Draft دسته‌بندی با قالب compact نسخه ۲، شامل تاریخچه Undo و بازیابی پس از process recreation؛ محدودیت تاریخچه ۴۰ گام و رد شناسه‌های نامناسب.
3. اتصال Renderer به `DataSortingEngine`، `ActivityAnswerEvaluator`، `PilotSessionViewModel` و `PilotProgressRepository`؛ پاسخ نهایی به‌شکل `CategoryAssignments` در Attempt ذخیره می‌شود و Draft پیش از Submit در Room باقی می‌ماند.
4. افزودن State Machine مشترک وضعیت تعامل با وضعیت‌های Initial/InProgress/AwaitingValidation/Correct/Incorrect/HintShown/RetryAvailable/Completed/Paused و اتصال به ViewModel.
5. اصلاح مرحله‌بندی فعالیت `g1-combine-remove-001-a4`: کشف واحد تکرار از `learning_evidence` به `learning_transfer` منتقل شد؛ این تمرین به‌اشتباه شاهد مستقل نبود.
6. تکمیل داده Stage برای تمام ۴۹ جایگاه با هدف، تجربه، Activity/Skill mapping، completion mode، روش Evidence، Source Trace و status صریح.
7. افزودن مرور خلاصهٔ Evidence مهارت‌ها در صفحه Lesson Complete؛ متن صفحه تصریح می‌کند که شمار تلاش/درستی/Hint، معیار Mastery نیست.
8. افزودن Compose UI test دسته‌بندی چندشیئی و Room instrumentation test بازیابی Draft دسته‌بندی همراه Undo پس از بازکردن مجدد DB.
9. افزودن Stage/Activity mapping checks به `scripts/validate_contracts.py`.

## وضعیت ۴۹ Stage

| وضعیت | تعداد |
|---|---:|
| فعالیت متصل با Domain test؛ Runtime تأیید نشده | ۲۱ |
| ورود داستانی/Navigation؛ بدون Evidence مستقل | ۷ |
| خلاصه Evidence در Lesson Complete؛ Runtime تأیید نشده | ۷ |
| فاقد فعالیت مستقل متصل | ۱۴ |
| **کل** | **۴۹** |

بنابراین شرط «تمام ۴۹ Stage دارای Task مستقل» هنوز پذیرفته نشده است. جزئیات در `SEVEN_STAGE_COMPLETION_MATRIX.csv` است.

## وضعیت Build/Runtime

- JDK 21.0.12 موجود است؛ Kotlin CLI محیط 1.9.0 است و جایگزین Kotlin Gradle Plugin پروژه نیست.
- Gradle 9.8.2، AGP 9.6.0 و KGP 2.4.20 در فایل‌های پروژه Pin شده‌اند؛ نسخه‌ها بدون دلیل تغییر نکردند.
- Wrapper JAR دریافت نشد: DNS برای `services.gradle.org` قابل Resolve نبود. SHA مورد انتظار ثبت‌شده است، اما هیچ JAR دانلودنشده/ساختگی وارد پروژه نشده است.
- Android SDK Platform 37 و Build Tools 37.0.0 در محیط موجود نیستند؛ `ANDROID_HOME/ANDROID_SDK_ROOT` تنظیم نشده است.
- وضعیت Doctor واقعی: ۲ PASS / ۲ FAIL؛ Build مسدود.
- `assembleDebug`, Lint Gradle, JUnit Gradle, Compose Instrumentation و Emulator Runtime اجرا نشده‌اند. APK و Runtime screenshot تولید نشده‌اند.

## معیارهای باز

- ۱۴ Stage بدون Task مستقل.
- Build و APK واقعی؛ Wrapper/SDK باید در محیط شبکه‌دار یا Runner فراهم شوند.
- اجرای ۶ Compose UI test و ۳۲ Instrumentation test (از جمله سناریوهای جدید) روی Emulator.
- TalkBack، Font Scale و اندازه‌های 320/360/375/411dp و صفحه بزرگ باید روی دستگاه واقعی بررسی شوند.
- بازبینی آموزگار و تأیید محتوای Draft.

این نسخه به‌عنوان سورس کامل ادامه توسعه بسته‌بندی شده است؛ **Release Ready یا Android Runtime Verified نیست**.

## تمامیت بسته تحویل

- بستهٔ `MathAdventure_v0.31.0.zip` با ریشهٔ `Math_Adventure_Project_v0.31/` ساخته شد.
- مقایسهٔ فایل‌به‌فایل با ZIP مبنا (با تطبیق مسیرهای نسبی) نشان داد: ۳۳۶ فایل بدون تغییر، ۳۱ فایل اصلاح‌شده و ۱۵ فایل جدید؛ فایل حذف‌شده‌ای از Baseline گزارش نشد.
- ZIP شامل ۳۸۴ فایل است: ۳۸۲ فایل پروژه به‌علاوهٔ CSV Manifest و فهرست SHA-256 داخلی.
- ۳۸۳ ورودی فهرست SHA-256 داخلی با بایت‌های داخل ZIP تطبیق داده شد؛ CRC کل ZIP نیز بررسی شد.
- CSV Manifest برای جلوگیری از ارجاع بازگشتی، خود CSV و فایل SHA Manifest را در ردیف‌های هش فهرست نمی‌کند؛ فهرست SHA، CSV را پوشش می‌دهد و خود را پوشش نمی‌دهد.
