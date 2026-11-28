# گزارش وضعیت جهان اول — Math Adventure v0.30.0

## دامنه تأییدشده در سورس

| مورد | شمارش / وضعیت |
|---|---:|
| بخش‌های کاری جهان اول | ۵ |
| درس‌ها | ۷ |
| فعالیت‌های Runtime | ۲۷ |
| انواع Renderer ثبت‌شده | ۱۰ |
| شناسه‌های هدف با نگاشت در Activity | ۱۸ از ۱۸ |
| وضعیت بازبینی آموزشی | همه Draft؛ نیازمند بازبینی آموزگار |

نام بخش‌ها عنوان‌های کاری هستند، نه عنوان رسمی فصل‌های کتاب. PDF کتاب و راهنمای معلم در ZIP مبنا وجود نداشت؛ Source Trace از اسناد MA-02 و رجیستر ثبت‌شده حفظ شده و نباید به‌عنوان تطبیق مستقیم با PDF معرفی شود.

## تکمیل تعاملات در v0.30

| خانواده | رفتار پیاده‌شده در سورس | سطح آزمون |
|---|---|---|
| Counting | انتخاب اشیا، جلوگیری از تکرار، ارزیابی مستقل از ترتیب لمس | Kotlin Domain PASS؛ Android UI NOT RUN |
| Pairing | انتخاب دوطرفه، اتصال یک‌به‌یک، اصلاح/قطع جفت و مقایسه | Kotlin Domain PASS؛ Compose test source موجود، اجرا نشده |
| Tally | افزایش/کاهش مقدار، چوب‌خط پنج‌تایی، سقف مقدار | Kotlin Domain PASS؛ Compose test source موجود، اجرا نشده |
| Data Grid | ویرایش تعداد ردیف‌ها با Tap و +/-، بررسی برابری تمام ردیف‌ها با داده مرجع | Kotlin Domain PASS؛ Compose test source موجود، اجرا نشده |
| Combine | انتقال مهره بین دو گروه و سینی مشترک، بازگشت به مبدأ، Undo و Reset | Kotlin Domain PASS؛ Compose test source موجود، اجرا نشده |
| Remove | برداشتن، برگرداندن تک شیء، Undo مرحله‌ای و Reset | Kotlin Domain PASS؛ Compose test source موجود، اجرا نشده |
| Geometry | انتخاب ضلع/گوشه، Highlight، ترتیب مستقل و اصلاح انتخاب | Kotlin Domain PASS؛ Compose test source موجود، اجرا نشده |
| Pattern / Number Path | Rendererهای فعلی حفظ و به مسیر Activity پاسخ متصل‌اند | Domain/Contract PASS؛ Android Runtime NOT RUN |

تعامل‌های اصلی از روش Tap استفاده می‌کنند تا به Drag وابسته نباشند. Drag & Drop در این نسخه پیاده نشده است.

## Progress و Evidence

- وضعیت تعاملی در Draftهای موجود `activity_drafts` و `review_drafts` ذخیره می‌شود.
- Draft با Attempt نهایی یا Mastery اشتباه گرفته نمی‌شود.
- پاسخ نهایی از `ActivityAnswerEvaluator` و `PilotProgressRepository.recordAttempt` عبور می‌کند؛ Skill IDs و پاسخ/نتیجه/Hint count در Attempt ثبت و برای تجمیع Evidence استفاده می‌شوند.
- Room v5 و Migrationهای موجود بدون تغییر حفظ شده‌اند.
- تست‌های Room برای بازیابی Draft و جداسازی Review اضافه شده‌اند، اما Instrumentation در Emulator اجرا نشده است.

## Stage Map و تجربه درس

هر هفت درس Stage Map هفت‌مرحله‌ای دارند. `LessonStageProgress` وضعیت هر مرحله را از Activityهای واقعاً تخصیص‌یافته و `completedActivityIds` محاسبه و نمایش می‌دهد؛ مرحله فاقد فعالیت با متن «فعالیت اجرایی ندارد» نشان داده می‌شود. این وضعیت‌نما مستقل از پاسخ یا درصد ساختگی است.

**محدودیت پذیرش:** در همه درس‌ها برای هر هفت Stage فعالیت تعاملی مستقل وجود ندارد. برای Stage فاقد Task، ناوبری و وضعیت پایدار/شواهد مستقل ساخته نشده است. بنابراین معیار «هفت Stage کاملاً قابل پیمایش در هر درس» کامل محسوب نمی‌شود.

## Traceability و وضعیت آموزشی

`WORLD_1_TRACEABILITY_MATRIX.csv` برای هر یک از ۱۸ Skill ID شناسه درس/فعالیت، Stage، Renderer، Component، حالت پاسخ، مسیر Evidence، Draft strategy، Source Trace و خلأهای ثبت‌شده را نگه می‌دارد. چند مورد Common Misconception هنوز کد مستقل ندارند و صرفاً از Incorrect Feedback و Hintهای تألیف‌شده بهره می‌برند.

چرخه پیش‌نیاز `MA-G1-CNT-006 ↔ MA-G1-NUM-008` تغییر نکرده و نیازمند تصمیم متخصص است. Mastery Policy جدید یا آستانه تسلط اضافه نشده است.

## QA و محدودیت اجرا

- Domain Kotlin smoke tests، قراردادهای Pilot، Curriculum Map، Stage Map مرجع Vertical Slice، Static Foundation، SQLite migration، visual assets، Prototype و Android Doctor اجرا و PASS شدند.
- تست‌های Compose و Room Instrumentation در سورس هستند ولی اجرا نشده‌اند.
- محیط Build: BLOCKED (JDK 21 و Gradle distribution pin PASS؛ Wrapper JAR و Android SDK 37 غایب).
- CI Workflow آماده است ولی اجرا نشده؛ در GitHub متصل repository با نام‌های Math Adventure / MathAdventure پیدا نشد.
- APK، Emulator Runtime، TalkBack، Font Scale و screenshots واقعی وجود ندارند.

## نتیجه

**وضعیت: پیاده‌سازی تعاملی Domain و ذخیره Draft پیشرفت کرده؛ تکمیل کامل جهان اول و پذیرش Android Release هنوز تأیید نشده است.** همه محتوا تا بازبینی آموزگار Draft باقی می‌ماند.
