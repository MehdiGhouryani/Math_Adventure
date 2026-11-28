# وضعیت پیاده‌سازی Math Adventure — v0.30.0

## خلاصه انتشار
- نسخه سورس/Android: `0.30.0` / `versionCode=30`.
- نسخه مبنا: بسته کامل `MathAdventure_v0.29.0.zip`؛ هیچ فایل کاری از v0.28 به‌عنوان مبنا استفاده نشده است.
- دامنه محتوایی: جهان اول، ۵ بخش کاری، ۷ درس، ۲۷ فعالیت Runtime و ۱۸ Skill ID هدف.
- وضعیت محتوای آموزشی: تمام محتوا همچنان Draft و نیازمند بازبینی آموزگار است.
- Content Release ID برای حفظ پیوستگی نشست‌ها و شواهد موجود عمداً `world-1-0.29.0-draft-001` باقی مانده؛ شناسه محتوای نسخه‌ای که به‌عنوان نسخه تأییدشده عرضه نشده تغییر داده نشده است.

## تغییرات پیاده‌سازی‌شده در سورس

### تعامل‌های Domain و Compose
- موتورهای خالص و قابل‌آزمون `PairingEngine`، `TallyEngine`، `ObjectManipulationEngine` و `ShapeConstructionEngine` اضافه/تکمیل شدند.
- Pairing با انتخاب Tap در دو طرف، اتصال یکتا، اصلاح/حذف جفت، شمارش جفت‌ها و نتیجه برابر/بیشتر/کمتر پیاده شد.
- Data Grid / Tally با افزایش/کاهش مقدار، خانه‌های قابل لمس، چوب‌خط گروه‌بندی‌شده در دسته‌های پنج‌تایی، کنترل سقف مقدار و تطبیق ردیف‌ها با داده‌های مرجع پیاده شد.
- Combine با انتخاب مهره، انتقال بین دو گروه، انتقال به سینی مشترک، بازگرداندن به گروه مبدأ، ترکیب همه، Undo و Reset پیاده شد.
- Remove با برداشتن مهره، بازگرداندن تک‌مهره، Undo مرحله‌ای و Reset پیاده شد.
- Geometry با انتخاب ویژگی‌های ضلع/گوشه به روش Tap، نمایش Highlight بصری، پاسخ مستقل از ترتیب و ثبت پاسخ پس از تکمیل انتخاب‌ها پیاده شد.
- Pattern، Number Path، CountSequence و خانواده‌های قبلی حفظ شدند؛ CountSequence همچنان مجموعه‌محور و مستقل از ترتیب لمس ارزیابی می‌شود.
- نوار `LessonStageProgress` در صفحه فعالیت، وضعیت هر Stage را از Taskهای مرتبط و شناسه‌های تکمیل‌شده محاسبه می‌کند؛ Stage بدون Task به‌صراحت فاقد فعالیت اجرایی نشان داده می‌شود. این به معنی تکمیل Runtime مستقل تمام هفت Stage نیست.

### ذخیره‌سازی و پیشرفت
- وضعیت موقت تعامل‌های Pairing، Data Grid، Combine، Remove و Shape Features در جدول موجود `activity_drafts` ذخیره می‌شود.
- Draftهای Review در `review_drafts` باقی می‌مانند و از نشست یادگیری اصلی جدا هستند.
- Draftها پاسخ نهایی، Attempt یا Mastery محسوب نمی‌شوند.
- Room همچنان v5 است؛ هیچ Entity/Schema/Migration جدیدی برای این مأموریت اضافه نشده است.
- ثبت پاسخ نهایی از مسیر موجود `recordAttempt`، نگهداری Skill IDs در Attempt و تجمیع شواهد از `SkillEvidenceAggregator` استفاده می‌کند.

### تست و CI
- ۵ تست Compose Instrumentation برای Pairing، Tally/Data Grid، Combine، Remove و Geometry اضافه شده‌اند.
- آزمون‌های Room Instrumentation برای بازیابی Draft تعاملی در main session و Review، عدم ایجاد Attempt از Draft، رد نوع/اندازه نامعتبر و حفظ جداسازی Review اضافه شده‌اند.
- Workflow اندروید دارای `workflow_dispatch` و مرحله دریافت/تطبیق Wrapper رسمی 9.8.2 است؛ Platform 37 و Build Tools 37.0.0 را روی Runner نصب می‌کند.
- CI به‌صورت remote اجرا نشده؛ فایل Baseline فاقد remote Git بوده و اتصال مخزن/مجوز اجرای Workflow در این محیط وجود نداشت.

## ممیزی پوشش
- ۲۷ فعالیت Runtime در ۱۰ نوع Renderer ثبت شده‌اند.
- هر ۱۸ Skill ID مورد درخواست حداقل در یک Activity تعریف شده است؛ ماتریس ردیابی در `WORLD_1_TRACEABILITY_MATRIX.csv` آمده است.
- مسیر Domain پاسخ با `ActivityAnswerEvaluator` و whitelist نوع Renderer با `ActivityRendererRegistry` انجام می‌شود.
- Attempt، Skill IDs، پاسخ، نتیجه و Hint count از طریق Room ذخیره و در Evidence aggregation مصرف می‌شوند.
- نوار هفت‌مرحله‌ای Runtime وضعیت‌ها را بر اساس فعالیت‌های واقعی نشان می‌دهد؛ با این حال Stageهای بدون Activity مستقل هنوز تمرین قابل اجرا و شواهد مستقل ندارند. معیار «هفت Stage واقعاً قابل پیمایش در هر درس» کامل نشده است.
- برای برخی مهارت‌ها، سوءبرداشت به‌صورت شناسه مستقل محتوا تألیف نشده؛ feedback نادرست و Hintهای فعالیت ثبت‌شده‌اند. این خلأ در Traceability Matrix مشخص شده است.

## موارد کامل‌نشده / محدودیت‌های قطعی
1. Build واقعی `assembleDebug` و APK انجام نشده است؛ محیط فعلی فاقد Gradle Wrapper JAR و Android SDK است.
2. CI Workflow افزوده شده اما اجرا/Artifact آن تأیید نشده است؛ APK واقعی وجود ندارد.
3. Compose UI tests و Room Instrumentation در Emulator اجرا نشده‌اند؛ فقط Source test اضافه شده است.
4. تست Runtime مسیر Home → World → Section → Lesson → Activity → Result، تست بازیابی روی فرآیند واقعی، TalkBack، Focus، Font Scale و ابعاد دستگاه انجام نشده‌اند.
5. Stageهای بدون Activity در هفت درس و استقلال وضعیت هر هفت Stage هنوز نیازمند تکمیل محتوا/Runtime است.
6. Drag & Drop پیاده نشده؛ برای هدف لمسی کودک، Tap مسیر عملیاتی اصلی و جایگزین Drag است.
7. Data Grid و Tally به‌صورت ثبت/ویرایش شمارش از طریق Tap پیاده شده‌اند؛ انتقال آزاد داده از فهرست اشیای مجزا به دسته‌ها هنوز کامل نیست.
8. محتوای آموزشی Draft باقی می‌ماند؛ هیچ Mastery Policy یا آستانه جدید تعریف نشده است.

## نسخه‌های Room و ابزار ساخت
- Room: v5، بدون Migration جدید.
- Gradle Wrapper target: 9.8.2؛ checksum توزیع ثبت‌شده و مطابق مرجع رسمی است.
- Wrapper JAR رسمی در ZIP حاضر نیست؛ اسکریپت `android/scripts/bootstrap-gradle-wrapper.sh` آن را از endpoint رسمی می‌گیرد و SHA-256 رسمی را بررسی می‌کند.
- Android SDK Platform 37 و Build Tools 37.0.0 در محیط authoring حاضر نیستند.

## نقطه شروع نسخه بعدی
از ZIP کامل `MathAdventure_v0.30.0.zip` ادامه دهید. ابتدا Wrapper رسمی/SDK را در محیط شبکه‌دار/Runner فراهم کنید، Build و UI/Room Instrumentation را اجرا کنید، سپس Stage map و Data Grid category manipulation را تکمیل کنید. ZIP حاضر Patch نیست؛ سورس کامل نسخه ادامه توسعه است.
