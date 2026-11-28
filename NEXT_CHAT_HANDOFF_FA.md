# انتقال ادامه پروژه — Math Adventure v0.30.0

## نقطه شروع قطعی
از سورس کامل `MathAdventure_v0.30.0.zip` ادامه بده؛ این نسخه مستقیماً از `v0.29.0` استخراج و توسعه داده شده است. ZIP ورودی فاقد `.git` و remote GitHub بود؛ history یا اجرای CI ادعا نشده است.

## فایل‌های ضروری پیش از تغییر
1. `IMPLEMENTATION_STATUS_V0.30_FA.md`
2. `QA_REPORT_V0.30_FA.md`
3. `BUILD_REPORT_V0.30_FA.md`
4. `ANDROID_RUNTIME_REPORT_V0.30_FA.md`
5. `INTERACTION_COMPLETION_REPORT_FA.md`
6. `WORLD_1_TRACEABILITY_MATRIX.csv`
7. `UPDATED_EXECUTION_BACKLOG_FA.csv`

## وضعیت فنی نسخه
- Android `versionName=0.30.0`, `versionCode=30`.
- ۷ درس / ۲۷ فعالیت / ۱۸ مهارت / ۱۰ Renderer.
- Room v5؛ هیچ تغییر Schema/Migration ایجاد نشده.
- Pairing، Tally/DataGrid count editing، Combine/Remove Tap manipulation، Shape feature selection با Domain engines پیاده شده. `LessonStageProgress` وضعیت Stage را از تکمیل Taskها محاسبه می‌کند؛ Stage بدون Task همچنان اجرا/تکمیل مستقل ندارد.
- Draftهای پنج تعامل در main session و Review در جداول Room موجود ذخیره می‌شوند؛ Draft از Attempt و mastery جداست.
- Domain smoke tests و Contract/Map/SQLite/Static/Asset/Prototype/Doctor checks PASS.

## Blocker ساخت
`bash android/scripts/check-build-environment.sh` در این محیط هنوز BLOCKED است: JDK 21 و Gradle distribution SHA pin صحیح؛ Wrapper JAR و Android SDK Platform 37 حاضر نیستند و ANDROID_HOME unset است. اسکریپت `android/scripts/bootstrap-gradle-wrapper.sh` Wrapper 9.8.2 را از endpoint رسمی می‌گیرد و با checksum رسمی مقایسه می‌کند. هیچ JAR غیررسمی ایجاد نکن.

GitHub Actions workflow در `.github/workflows/android.yml` برای SDK37 و `assembleDebug`/Emulator تست تنظیم شده؛ جست‌وجوی GitHub repositoryهای متصل برای `Math Adventure` و `MathAdventure` نتیجه‌ای نداد و ZIP نیز remote نداشت؛ اجرا نشده است. APK وجود ندارد. ابتدا در محیط network-enabled با GitHub repo دسترسی‌دار CI را اجرا کن و Build log و Artifact واقعی دریافت کن.

## موارد باز اولویت‌دار
1. Android Compile/assemble واقعی، APK و CI اجرا/اعتبارسنجی.
2. Compose UI tests و Room Instrumentation روی Emulator، سپس مسیرهای Home تا Result.
3. TalkBack، RTL focus، Font Scale 1.0/1.3/1.6 و ابعاد 320/360/375/411dp و صفحه بزرگ.
4. Stage map/runtime: هر درس ۷ مرحله تعریف‌شده دارد اما Stageهای بدون Activity هنوز تجربه/وضعیت مستقل ندارند.
5. Data Grid: انتقال آزاد شیء منفرد به دسته دلخواه کامل نیست؛ مسیر فعلی count editing است.
6. بازبینی آموزگار و Source Trace مرجع؛ تمام محتوا Draft باقی بماند.

چرخه Skill Graph `MA-G1-CNT-006 ↔ MA-G1-NUM-008` را خودسرانه تغییر نده. Mastery Policy جدید تعریف نکن. در کار بعدی فقط از همین نسخه ادامه بده.

---

# انتقال ادامه پروژه — Math Adventure v0.29.0

## نقطه شروع قطعی
نسخه فعال سورس `0.29.0` / Android `versionCode=29` است. مبنای ادامه باید همین بسته کامل باشد، نه ZIP قدیمی v0.28.0. ZIP مبنا فاقد `.git` بود؛ Git history در این پروژه ادعا نشده است.

## اول این فایل‌ها را بخوان
1. `IMPLEMENTATION_STATUS_V0.29_FA.md`
2. `QA_REPORT_V0.29_FA.md`
3. `WORLD_1_COMPLETION_REPORT_FA.md`
4. `UPDATED_EXECUTION_BACKLOG_FA.csv`
5. `PROJECT_STATE_FA.md`
6. `BUILD_REPORT_FA.md`

## وضعیت محصول
- World 1 / sections 1–5: ۷ درس، ۲۷ فعالیت و ۱۸ مهارت دارای Activity mapping.
- همه محتوا `draft_requires_educator_review` است؛ هیچ محتوا یا مهارتی تأیید نهایی یا Mastery تلقی نمی‌شود.
- چهار جهان دیگر و بخش‌های ۶–۲۵ در این نسخه تکمیل نشده‌اند.
- Runtime pack، قراردادهای Canonical و snapshot مستندات باید همیشه همگام باقی بمانند.

## موارد فنی تکمیل‌شده
- اصلاح CountSequence به انتخاب یکتای مستقل از ترتیب لمس.
- اصلاح CompareSets خنثی، CountTotal asset/layout، layout پراکنده و ShapeGrid legacy IDs.
- افزودن ۱۰ Renderer، Shared Lesson components، TTS fallback، Hint/Feedback/Retry و اتصال Pack-level progress/evidence به Room v5.
- Room schema/migration تغییر نکرده است؛ Review Mode مستقل باقی مانده.
- تست‌های contract/domain/map/static/SQLite/assets PASS هستند؛ جزئیات QA را در گزارش بخوان.

## Blocker قطعی Build
`bash android/scripts/check-build-environment.sh` در محیط تحویل نتیجه BLOCKED می‌دهد: JDK21 و Gradle distribution SHA pin موجودند، اما `android/gradle/wrapper/gradle-wrapper.jar` و Android SDK Platform 37 موجود نیستند و `ANDROID_HOME`/`ANDROID_SDK_ROOT` unset هستند. فایل Wrapper جعلی تولید نکن و APK را ادعا نکن. پس از فراهم‌کردن Wrapper رسمی با checksum معتبر و SDK 37، ابتدا Build واقعی و سپس Room/Compose instrumentation را اجرا کن.

## اولویت ادامه
1. رفع blocker Build و اجرای Compile/assemble واقعی.
2. اجرای Compose UI / Room instrumentation / Emulator / TalkBack و QA روی 320، 360، 375، 411dp، صفحه بزرگ و Font Scale بزرگ.
3. تکمیل تعامل جفت‌سازی، ابزار ثبت و ساخت جدول/چوب‌خط، و دست‌ورزی آزاد Combine/Remove.
4. کامل‌کردن Stage activity map هفت‌گانه برای هر درس.
5. بازبینی آموزگار برای تمام ۲۷ فعالیت و اعتبار Trace با PDF چاپی/راهنمای معلم.

هر نسخه بعدی باید با نام افزایشی تحویل شود و شامل سورس کامل، Changelog، QA، Build report، Asset/Source manifests و SHA256 باشد.
