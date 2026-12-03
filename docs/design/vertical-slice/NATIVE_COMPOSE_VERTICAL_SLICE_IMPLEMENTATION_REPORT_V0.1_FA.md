# گزارش پیاده‌سازی پیش‌نمایش بومی Compose — Vertical Slice شمارش

> **به‌روزرسانی ۳ دسامبر ۲۰۲۶:** این سند تاریخچه ایجاد پیش‌نمایش بومی را ثبت می‌کند. در گام اول UX دانش‌آموز، ورودی آن از Home و جریان معمول کودک برداشته شد؛ مسیر و کامپوننت صرفاً برای QA داخلی نگه داشته شده‌اند.


**تاریخ:** ۲۷ نوامبر ۲۰۲۶  
**مبنای سورس:** Math Adventure v0.28.0 Fixed Draft002 + Grade1 Development Start v0.1  
**وضعیت:** `native_compose_draft_not_build_verified`

## ۱. دامنه تغییر

یک مسیر پیش‌نمایش بومی Compose برای درس `g1-counting-001` به اپ اضافه شد. این مسیر از صفحه Home با گزینهٔ «پیش‌نمایش هفت‌مرحله‌ای درس شمارش · آزمایشی» باز می‌شود و در `AppRoute.COUNTING_VERTICAL_SLICE` قرار دارد.

این مسیر جایگزین Pilot Runtime موجود نیست و وارد Session/Progress فعلی نمی‌شود. هدف آن بررسی تجربه و اجزای Compose پیش از طراحی مدل Runtime/Attempt پایدار است.

## ۲. اجزای پیاده‌سازی‌شده

فایل جدید:

`android/app/src/main/java/com/mathadventure/app/ui/CountingVerticalSliceScreen.kt`

اجزای اصلی:

- `LessonStageScaffold`: عنوان درس، شماره و پیشرفت مرحله، محتوای مرحله و اقدام ادامه/خروج.
- `CountingBoard`: بوم شمارش با چیدمان `grid`، `new-layout` و `scattered-not-overlapping`؛ حداکثر پنج شناسه یکتا.
- `CountableToken`: توکن قابل لمس با وضعیت شمرده‌شده، علامت بصری و Semantics.
- `CountedTray`: نمایش جداگانه اشیای شمرده‌شده.
- `FiveFrame`: قاب پنج‌خانه‌ای با تعداد خانه‌های پر.
- `FingerModel`: نمایش مکمل پنج انگشت.
- `PersianNumeralCard`: کارت رقم فارسی و برچسب مقدار.
- انتخاب تعداد با برچسب و وضعیت دسترس‌پذیر.
- خلاصه شواهد CNT-001 و CNT-002، شمار Hint و انتخاب نادرست.

فایل موجود زیر نیز تغییر کرد تا مسیر از Home قابل دسترسی باشد:

`android/app/src/main/java/com/mathadventure/app/ui/MathAdventureApp.kt`

## ۳. رفتار هفت مرحله

| مرحله | رفتار در پیش‌نمایش Compose |
|---|---|
| ۱. داستان و موقعیت | تصویر جهان باغ و ژست ماسکات موجود؛ متن داستان Draft |
| ۲. تجربه عینی | لمس چهار مهره با ترتیب آزاد؛ هر توکن پس از لمس قفل می‌شود |
| ۳. نمایش تصویری | چهار خانه پر از قاب پنج‌خانه‌ای + مدل انگشت چهارواحدی |
| ۴. زبان و نماد ریاضی | معرفی رقم فارسی ۴؛ این مرحله آزمون پاسخ نیست |
| ۵. تمرین هدایت‌شده | لمس سه مهره با چیدمان دو-به‌یک، انتخاب تعداد کل و دو سطح Hint |
| ۶. انتقال یادگیری | لمس پنج برگ با چیدمان متفاوت و انتخاب تعداد کل |
| ۷. شاهد یادگیری | نمایش تکمیل شواهد لمس و تعداد کل، Hint و انتخاب‌های نادرست؛ بدون ارتقای خودکار Mastery |

ارزیابی تکمیل مجموعه و پاسخ عددی از `ActivityAnswerEvaluator` در Domain استفاده می‌کند. ترتیب لمس به‌عنوان معیار پاسخ صحیح استفاده نمی‌شود.

## ۴. مرز داده و معماری

- این مسیر Draft است و رویدادهایش در Room یا Progress ذخیره نمی‌شوند.
- Pilot Session، Repository، Room v5، schema و Migrationها تغییر نکرده‌اند.
- هیچ جدول Room یا مدل Mastery جدیدی اضافه نشده است.
- Pilot Runtime اصلی و قرارداد سه فایل JSON دست‌نخورده مانده‌اند.
- محتوای صوتی وجود ندارد؛ بنابراین AudioInstruction/ReplayAudioButton هنوز در Android Runtime این مسیر پیاده نشده‌اند و کنترل صوت ساختگی نمایش داده نمی‌شود.

## ۵. اعتبارسنجی انجام‌شده

- `scripts/validate_native_counting_preview.py`: PASS؛ تطبیق هفت عنوان با Stage Map، وجود Route، اجزا و مرز عدم ذخیره‌سازی.
- `android/scripts/test-domain.sh`: PASS؛ شامل سناریوهای جدید شمارش ۴ مهره، ۳ مهره و ۵ برگ، ترتیب‌های متفاوت، لمس تکراری و پاسخ عددی.
- `scripts/validate_contracts.py`: PASS؛ چرخه Skill Graph شناخته‌شده برای بررسی متخصص حفظ شده است.
- `scripts/validate_grade1_curriculum_map.py`: PASS.
- `scripts/validate_lesson_stage_maps.py`: PASS.
- `scripts/validate_android_foundation.py`: PASS؛ Room v5 و ساختار موجود.
- `scripts/test_local_sqlite_migrations.py`: PASS؛ Migrationهای v1 تا v5.
- `scripts/test_visual_assets.py`: PASS.
- `scripts/test_android_doctor.py`: PASS؛ پنج تست fixture برای JDK، SDK و Emulator.
- `python -m compileall -q scripts 06_Prototype` و `bash -n android/scripts/doctor.sh`: PASS.
- `06_Prototype/test_g1_counting_vertical_slice.py`: PASS برای پروتوتایپ HTML قبلی؛ این آزمون، Compose نیست.

## ۶. محدودیت Build و آزمون

Build واقعی Android هنوز انجام نشده است:

- JDK 21 و Kotlin CLI حاضرند.
- Android SDK پیدا نشد و `ANDROID_HOME`/`ANDROID_SDK_ROOT` تنظیم نیست.
- فایل `android/gradle/wrapper/gradle-wrapper.jar` داخل بسته موجود نیست.
- در نتیجه `compileDebugKotlin`، Unit Test واقعی Gradle، APK، Emulator، Compose Runtime، TalkBack و Room Instrumentation تأیید نشده‌اند.

Static validation یا آزمون Domain جایگزین Compile/Runtime QA نیست.

## ۷. گام‌های باز

1. فراهم‌کردن Android SDK و Wrapper کامل/قابل اعتماد و اجرای Build واقعی.
2. اجرای Compose UI در Emulator و آزمون عرض‌های کوچک، RTL و TalkBack.
3. تولید و تأیید صوت فارسی و اتصال کنترل‌های پخش/تکرار.
4. بازبینی آموزگار/متخصص واژگان، داستان، Hint و بازخورد.
5. طراحی قرارداد محتوا و نگاشت Attempt برای مرحله‌های ۵ و ۶؛ پیش از هر تغییر Room باید سازگاری مدل شواهد و ADR بررسی شود.
6. آزمون کاربر کودک و ثبت یافته‌ها.

**تصمیم:** این خروجی یک پیش‌نمایش بومی Compose برای بازبینی طراحی است؛ هنوز Vertical Slice تولیدی یا Released نیست.
