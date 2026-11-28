# گزارش QA — v0.36.0

## نتایج اجراشده

| تست | نتیجه | دامنه |
|---|---|---|
| `validate_contracts.py` | PASS | ۴۱ Activity، ۴۹ Stage، ۳۵ پیوند فعالیت‌محور؛ هشدار چرخه Skill Graph حفظ شد |
| `validate_grade1_curriculum_map.py` | PASS | ۵ جهان، ۲۵ بخش، ۵۲ مهارت |
| `validate_lesson_stage_maps.py` | PASS | Stage Map مرجع و Schema |
| `validate_world1_stage_content.py` | PASS | ۷ درس، ۴۹ محتوای Draft، ۴۱ Activity |
| `validate_student_text_density.py` | PASS | ۷ تصویر درس، متن collapse، cueهای بصری و TTS/semantics |
| `validate_android_foundation.py` | PASS | Static foundation، stage milestones و Room wiring |
| `test_local_sqlite_migrations.py` | PASS | زنجیره v1–v5 و جداسازی Review/Session |
| `test_visual_assets.py` | PASS | ۱۱ تصویر core، ۸ تصویر صحنهٔ 512×512 و PNG launcher |
| `test_android_doctor.py` | PASS | ۵ تست از ۵ |
| `android/scripts/test-domain.sh` | PASS | evaluator ۱۷ حالت، content validator ۱۴ valid + ۱۴ invalid، Trail، Feedback، Adaptive، تعامل/State Machine/Engine |
| Counting vertical slice | PASS | مسیر تعاملی نمونه و عرض‌های 320/360/390px |
| Stage UX v0.35 browser | PASS | داستان بازشونده، شمارش، Undo، feedback، pattern، responsive |
| Visual-first v0.36 browser | PASS | تصویر، روایت اختیاری، شمارش، Undo/Reset، بازنمایی پنج‌خانه، gating پاسخ و عرض‌های 320/340/360/375/390/411px |
| Pilot Pack JSON | PASS | JSON parse موفق |

## Android Build/Runtime

- Build preflight: **BLOCKED (۲ PASS / ۲ FAIL)**؛ JDK 21 و Gradle checksum pin سالم، Wrapper JAR رسمی و Android SDK vars غایب.
- Android compilation / assembleDebug / APK: NOT RUN.
- Compose UI / Room instrumentation / Emulator / device: NOT RUN.
- TalkBack / Font Scale / RTL focus / Reduce Motion: NOT RUN.

## مشاهدات UX

- صفحه ورود در حالت عادی تنها تصویر صحنه، عنوان کوتاه، دعوت و CTA را نشان می‌دهد؛ Narrative بلند پنهان است.
- Stage 2/3 تصویر اختصاصی درس را پیش از تخته فعالیت نشان می‌دهند.
- دستور بصری کوتاه است؛ متن کامل در semantics و صوت حفظ شده است.
- اطلاعات فنی Skill ID/Attempts از نمای فعالیت کودک حذف شده است.
- پاسخ نادرست در مراحل ابتدایی ابتدا پیام کوتاه نشان می‌دهد؛ راهبرد طولانی با درخواست باز می‌شود.

## محدودیت‌ها

- مرورگر، Compose نیست. Screenshotها فقط Prototype را ثبت می‌کنند.
- آزمون با کودک، آموزگار یا والد انجام نشده؛ فهم cue تصویری هنوز فرضیه طراحی است.
- تصویرهای هشت‌گانه و ۴۹ Stage هنوز Draft و نیازمند تأیید آموزگارند.
- چرخه Skill Graph `MA-G1-CNT-006 ↔ MA-G1-NUM-008` بدون تغییر برای بررسی متخصص حفظ شد.
