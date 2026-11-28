# گزارش اصلاحات پس از بازبینی — Math Adventure v0.28

**تاریخ:** ۲۷ نوامبر ۲۰۲۶  
**مبنای کار:** بستهٔ `Math_Adventure_Project_v0.28` ارائه‌شده توسط کاربر  
**وضعیت این Patch:** اصلاح سه ناسازگاری قرارداد/منطق/نمایش؛ هنوز Draft و فاقد تأیید انتشار یا آموزشی

## ۱. خلاصهٔ اجرایی

سه ناسازگاری مشخص‌شده در ارزیابی v0.28 در JSON، Kotlin و Jetpack Compose اصلاح شدند. برای جلوگیری از تکرار همین کلاس خطا، اعتبارسنجی قرارداد، Mapper و Regression Check نیز تقویت شد.

- `CompareSets`: متن پرسش دیگر پاسخ «برابر» را نقض نمی‌کند و برچسب‌های دو گروه از دادهٔ محتوا خوانده می‌شوند.
- `CountTotal`: دارایی `leaf.token` و چیدمان `new-layout` در مدل و UI مصرف می‌شوند؛ فعالیت پنج‌برگی به‌صورت دو برگ در ردیف اول و سه برگ در ردیف دوم نمایش داده می‌شود.
- `CountSequence`: ارزیابی، انتخاب تمام اشیای مورد انتظار دقیقاً یک‌بار را می‌سنجد و به ترتیب لمس وابسته نیست. ترتیب رخدادها برای بازیابی Draft و شواهد حفظ می‌شود.

هیچ‌یک از سه فعالیت به وضعیت تأییدشده تغییر نکرده‌اند. تکمیل هفت مرحلهٔ MA-02 و تولید محتوای تازه هنوز شروع نشده است؛ این کار عمداً تا تأیید Build و تثبیت Vertical Slice عقب نگه داشته شده است.

## ۲. شرح تغییرات

### ۲.۱ CompareSets — صورت سؤال خنثی و داده‌محور

**شناسه:** `g1-compare-sets-001-a1`

- دستور JSON به متن خنثی «تعداد دو گروه را با هم مقایسه کن.» تغییر کرد.
- Prompt در Compose اکنون می‌پرسد «رابطهٔ تعداد دو گروه چگونه است؟».
- برچسب‌های گروه چپ و راست و متن گزینه‌های بیشتر/برابر از `leftLabelFa` و `rightLabelFa` می‌آیند؛ Renderer دیگر عنوان ثابت را جایگزین داده نمی‌کند.
- پاسخ صحیح همچنان از رابطهٔ واقعی دو تعداد در Domain Validator کنترل می‌شود؛ حالت‌های چپ بیشتر، راست بیشتر و برابر از هم تفکیک شده‌اند.

### ۲.۲ CountTotal — مصرف واقعی Asset و Layout

**شناسه:** `g1-counting-001-a2`

- `layoutVariant` به مدل `ActivityPrompt.CountTotal` افزوده و از JSON در Repository Mapper خوانده می‌شود.
- Renderer با توجه به `objectAssetId`، برگ یا مهرهٔ متناظر را نشان می‌دهد. برای `leaf.token` از Glyph برداری موجود در پروژه استفاده می‌شود؛ فایل تصویری تازه‌ای در این Patch ساخته نشده است.
- `new-layout` برای مجموعهٔ پنج‌تایی به نمایش ۲+۳ تغییرکرده پیاده‌سازی شد؛ چیدمان معمولی همچنان Grid است.
- دستور و بازخوردهای فعالیت که پیش‌تر دربارهٔ مهره بودند، با برگ‌های نمایش‌داده‌شده هماهنگ شدند.
- شناسه‌های دارایی و گونه‌های چیدمان در `ActivityPromptVisualContract` و اعتبارسنج محتوا به فهرست مجاز محدود شدند. `new-layout` فعلاً فقط برای تعداد پنج پشتیبانی می‌شود.

### ۲.۳ CountSequence — ارزیابی بدون وابستگی به ترتیب لمس

**شناسه:** `g1-counting-001-a1`

- نوع پاسخ `unique_selection` به قرارداد افزوده شد و در Mapper به `ExpectedAnswer.UniqueIds` تبدیل می‌شود.
- `ActivityResponse.OrderedIds` حفظ شده است تا ترتیب زمانی رویدادهای لمس برای بازیابی Draft و شواهد قابل نگهداری باشد؛ این ترتیب دیگر معیار درستی پاسخ نیست.
- پاسخ فقط زمانی درست است که همهٔ شناسه‌های مورد انتظار دقیقاً یک‌بار انتخاب شده باشند.
- پاسخ ناقص `INCOMPLETE`، شناسهٔ تکراری یا ناشناخته `INVALID` و مجموعهٔ کامل مستقل از ترتیب `CORRECT` است.
- Mapper پیش از تبدیل آرایه به Set، خالی نبودن و یکتا بودن شناسه‌های مورد انتظار را بررسی می‌کند تا تکرار در تبدیل Set پنهان نشود.
- اعتبارسنج Kotlin تطابق کامل شناسه‌های مورد انتظار با اشیای Prompt را کنترل می‌کند.
- Renderer گونهٔ `scattered-not-overlapping` را با موقعیت‌های مجزا اجرا می‌کند و دارایی واقعی همان شیء را نمایش می‌دهد.

## ۳. قرارداد، نسخه و سازگاری

- `contracts/activity.schema.json` نوع `unique_selection` و ساختار محدودشدهٔ Promptهای `count_objects` را تعریف می‌کند.
- Schema پاسخ CountSequence را آرایهٔ غیرخالی از شناسه‌های یکتا الزام می‌کند.
- Validator محتوای Python و Android Regression Checks برای ناسازگاری‌های سه‌گانه تقویت شدند.
- فایل‌های Canonical، Snapshot مستندات و Runtime Android برای Schema و Pilot Pack همگام شدند.
- `contentReleaseId` از `pilot-pack-01-draft-001` به `pilot-pack-01-draft-002` تغییر کرد.
- نسخهٔ سه فعالیت اصلاح‌شده به `2` افزایش یافت؛ نسخهٔ چهار فعالیت دیگر بدون تغییر ماند.
- `schemaVersion` همچنان `1.0` است.
- وضعیت بسته همچنان `draft_not_for_production` است.

## ۴. Local-First و Room v5

هیچ تغییری در Entityها، DAOها، فایل Database، نسخهٔ Room یا Migrationهای دیتابیس انجام نشد. Room همچنان نسخهٔ ۵ است و Migration جدیدی اضافه نشده است.

توالی لمس CountSequence همچنان به‌عنوان دادهٔ Draft حفظ می‌شود؛ معنای آن از «توالی لازم برای پاسخ صحیح» به «ترتیب زمانی رخدادها برای بازیابی/شواهد» روشن‌سازی شده است. مستندهای مدل داده و Review نیز همین معنا را منعکس می‌کنند.

یک جملهٔ منسوخ در `MA-05-Local-First-Architecture-FA-v0.1.md` که Room را نسخهٔ ۴ معرفی می‌کرد، با نسخهٔ واقعی ۵ و تاریخچهٔ Migrationهای ۱→۲ تا ۴→۵ هماهنگ شد.

## ۵. آزمون‌های اجراشده

| آزمون | نتیجه |
|---|---|
| `python scripts/validate_contracts.py` | PASS — ۷ فعالیت و کنترل‌های جدید قرارداد |
| `bash android/scripts/test-domain.sh` | PASS — Accessibility، Domain، Content Validator، Learning Trail، Feedback و Adaptive Learning |
| `python scripts/validate_android_foundation.py` | PASS — وضعیت Local-First، Runtime Pack، Room v5 و قراردادهای Renderer |
| `python scripts/validate_grade1_curriculum_map.py` | PASS — ۵ جهان، ۲۵ بخش و ۵۲ مهارت |
| `python scripts/test_local_sqlite_migrations.py` | PASS — اجرای زنجیرهٔ Migration تا v5 و جداسازی دادهٔ Review |
| `python scripts/test_visual_assets.py` | PASS — ۱۱ تصویر WebP و آیکون PNG |
| `bash -n android/scripts/doctor.sh` | PASS — نحو Shell |
| `python scripts/test_android_doctor.py` | PASS در اجرای مستقل — پنج آزمون Doctor |
| `bash android/scripts/doctor.sh --allow-missing-sdk` | PARTIAL — JDK 21 و Kotlin CLI موجود؛ Android SDK غایب |

گراف پیش‌نیاز MA-02 همچنان چرخهٔ `MA-G1-CNT-006 → MA-G1-NUM-008 → MA-G1-CNT-006` را گزارش می‌کند. این چرخه عمداً خودکار تغییر داده نشد و به تصمیم متخصص برنامه‌درسی نیاز دارد.

## ۶. موارد تأییدنشده و محدودیت محیط

Android Gradle Build در این محیط اجرا نشد. دو مانع محیطی مستقیم وجود دارد:

1. Android SDK نصب/قابل‌شناسایی نیست؛ در نتیجه کامپایل Android، تست‌های Android و ساخت APK ممکن نیست.
2. فایل `android/gradle/wrapper/gradle-wrapper.jar` در ZIP ورودی وجود ندارد و فایل `android/gradlew` نیز مجوز executable ندارد. بنابراین Wrapper فعلی حتی با اجرای `bash gradlew` هم قابل راه‌اندازی نیست. `gradle-wrapper.properties` به Gradle `9.8.2-bin` با checksum مشخص اشاره دارد.

به همین دلیل موارد زیر هنوز **PASS نشده‌اند**: `compileDebugKotlin`، `testDebugUnitTest`، `assembleDebug`، Room Instrumentation، اجرای Compose روی Emulator/دستگاه، TalkBack و آزمون واقعی RTL/اندازه صفحه. تست‌های Static یا Domain جایگزین این موارد نیستند.

## ۷. گام بعدی مجاز

۱. محیط Android را با SDK لازم و Gradle Wrapper رسمیِ منطبق با `gradle-wrapper.properties` آماده کن؛ سپس Doctor، کامپایل، Unit Test و APK را اجرا کن.  
۲. پس از Build، رفتار سه Renderer، حفظ Draft پس از force-stop/relaunch، TalkBack و اندازه‌های مختلف صفحه را روی Emulator/دستگاه بررسی کن.  
۳. سپس فقط Vertical Slice درس `g1-counting-001` را بر اساس هفت مرحلهٔ MA-02 تکمیل کن و برای بازبینی متخصص آموزشی آماده ساز.  
۴. تا قبل از تأیید آموزشی و فنی این Slice، درس‌ها و فعالیت‌های بیشتر یا ادعای Mastery تولید نشود.

---

**این گزارش تغییرات واقعی Patch را ثبت می‌کند؛ تأیید انتشار، تأیید آموزشی یا تأیید Build Android محسوب نمی‌شود.**
