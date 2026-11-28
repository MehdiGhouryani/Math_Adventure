# وضعیت پیاده‌سازی Math Adventure — v0.36.0

## نسخه و دامنه
- Baseline: `MathAdventure_v0.35.0.zip`؛ SHA-256 و CRC قبل از توسعه PASS شدند.
- Android `versionName=0.36.0`, `versionCode=36`; Content Release `world-1-0.36.0-draft-001`.
- ۷ درس، ۴۱ Activity، ۱۸ Skill ID، ۱۰ Renderer، ۴۹ Stage؛ Room v5 و Migrationها بدون تغییر.

## تجربه کودک و رابط مرحله‌ها
- Lesson Intro از صفحهٔ چندکارت/چندپاراگرافی به یک صحنهٔ تصویری، دعوت کوتاه «بیا کشف کنیم!»، داستان بازشونده، صوت آیکونی و CTA ثابت «شروع بازی!» تبدیل شد.
- تصویر صحنه برای هر هفت Lesson به منابع Android اضافه شد؛ هر تصویر WebP 512×512 و در `KidFriendlyIllustrations.kt` نگاشت شده است. تصویر جشن به‌عنوان fallback هم ثبت شد.
- `EarlyStageScene` تصویر متناظر را در Stageهای hands_on/hands_on_experience/visual_representation پیش از تخته تعاملی نشان می‌دهد.
- `ActivityPromptRenderer` در دو گروه مرحلهٔ ابتدایی از cueهای کوتاه و دیداری استفاده می‌کند: شمارش، مشاهده تعداد، الگو، مقایسه، داده، شکل، داستان، دسته‌بندی، همسایه عدد، ترکیب و برداشتن. ID و evaluator تغییر نکرد.
- متن کامل دستور در `task.instructionFa` و متن معنایی prompt باقی است؛ کنترل TTS compact فقط آیکون دارد و `contentDescription` مشخص دارد.
- مرحله Story در `StageStoryCard` به‌صورت پیش‌فرض بسته است؛ روایت و Hint با درخواست نمایش داده می‌شوند. صفحه معرفی دیگر Objective طولانی، شمار فعالیت، فهرست هفت مرحله یا Draft label را به کودک تحمیل نمی‌کند.
- `LessonStageProgress` به هفت نشانگر کوچک تبدیل شده است؛ نام مرحله و تفاوت وضعیت story/evidence/بدون فعالیت مستقل در semantics حفظ شده‌اند.
- اطلاعات فنی Evidence/Skill ID از صفحه کودک برداشته شده است؛ State، Room persistence و محاسبه Evidence دست‌نخورده‌اند.
- `FeedbackPanel(compactStudent=true)` در سه Stage ابتدایی پیام کوتاه و بازشونده نشان می‌دهد؛ جزئیات و راهبرد کامل در ساختار Feedback باقی است.

## دارایی‌ها و Prototype
- هشت تصویر Scene به runtime resources افزوده شد؛ فایل storyboard اصلی، contact sheet، README و CSV register در `04_Visual_Assets/Generated_Stage_Scenes_2026-11-28/` و ریشهٔ پروژه ثبت شده‌اند.
- `06_Prototype/visual_first_student_v0.36.html` و `test_visual_first_student_v036.py` ایجاد شدند؛ این پیش‌نمایش برای بررسی رفتار/چیدمان مرورگر است، نه Android Runtime.
- `scripts/validate_student_text_density.py` به CI قراردادها اضافه شده است.

## آزمون‌های انجام‌شده
- PASS: Contract validation: ۴۱ Activity، ۴۹ Stage، ۳۵ پیوند فعالیتی؛ Skill Graph warnings preserved.
- PASS: Curriculum map: ۵ جهان، ۲۵ بخش، ۵۲ مهارت.
- PASS: Stage map؛ Stage content: ۷ درس، ۴۹ Draft record، ۴۱ Activity.
- PASS: Student text-density validator؛ Android Foundation static؛ SQLite migrations.
- PASS: Visual assets: ۱۱ تصویر core، ۸ صحنهٔ جدید 512×512 WebP و PNG launcher.
- PASS: Android Doctor tests (۵/۵).
- PASS: Domain/Interaction: evaluator ۱۷ حالت، content ۱۴ valid + ۱۴ invalid، Trail، Feedback، Adaptive، pairing/tally/object/shape/sorting و state machine.
- PASS: Counting prototype؛ Stage UX v0.35 prototype؛ Visual-first v0.36 prototype در عرض‌های ۳۲۰، ۳۴۰، ۳۶۰، ۳۷۵، ۳۹۰ و ۴۱۱ پیکسل.
- PASS: Pilot Pack JSON parse.

## محدودیت‌ها
- Build preflight: JDK 21 و Gradle 9.8.2 checksum pin PASS؛ Wrapper JAR رسمی و ANDROID_HOME/ANDROID_SDK_ROOT FAIL. نتیجه ۲ PASS / ۲ FAIL، وضعیت BLOCKED.
- Android Compose compile، `assembleDebug`، APK، Compose/Room instrumentation، Emulator/device و Runtime NOT RUN.
- TalkBack، RTL focus، Font Scale، Reduce Motion و تست کودک/والد/آموزگار اجرا نشده‌اند.
- محتوای ۴۹ Stage و هشت تصویر تازه Draft هستند. Visual prototype معادل Native UI نیست.
- v0.36.0 توسعه/preview است؛ Release Ready نیست.
