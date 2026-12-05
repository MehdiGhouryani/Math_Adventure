# داده‌های Crosswalk پایهٔ اول — V0.1

تمام فایل‌های این پوشه خروجی تحلیلی و قابل بازبینی‌اند. هیچ‌یک به‌تنهایی وضعیت آموزشی را از Draft به Approved/Released ارتقا نمی‌دهد.

## مبنا
- مرجع Markdown کتاب: `docs/product/references/Math_Adventure_Grade1_Textbook_Reference_FA.md`
- Curriculum Map: `android/app/src/main/assets/grade1_curriculum_map.v1.json`
- Skill Graph: `android/app/src/main/assets/grade1_skill_graph.v1.sample.json`
- Pack فعال World 1: `android/app/src/main/assets/pilot_pack_01.sample.json`
- Release: `world-1-0.37.0-draft-001`

## خروجی‌ها
- `GRADE1_SECTION_SKILL_CROSSWALK_V0.1.csv`: یک ردیف برای هر جفت Section-Skill در اجتماع روابط Curriculum Map و Skill Graph؛ شامل متن مرجع و اتصال‌های Activity.
- `GRADE1_SECTION_REVIEW_V0.1.csv`: نمای خلاصهٔ هر ۲۵ بخش.
- `GRADE1_ACTIVITY_SKILL_TRACE_V0.1.csv`: ۴۵ جفت Activity-Skill در ۴۱ Activity فعلی.
- `GRADE1_SKILL_CATALOG_V0.1.csv`: ۵۲ Skill و پیش‌نیازها/بخش‌های ثبت‌شده در Map و Graph.
- `GRADE1_REDESIGN_BACKLOG_V0.1.csv`: ۲۳ کار اولویت‌بندی‌شدهٔ Source, curriculum, redesign و Release.
- `GRADE1_WORLD2_CANDIDATE_INVENTORY_V0.1.csv`: موجودی ۱۳ مجموعهٔ Candidate بخش‌های ۶ تا ۱۰؛ ۶۰ Activity ثبت‌شده، شامل ۵ Activity در یک مجموعهٔ superseded.

## آمار روابط
- روابط Section-Skill در Curriculum Map: 156
- روابط Section-Skill در Skill Graph: 289
- ردیف‌های اجتماع دو منبع در Crosswalk: 309
- اتصال‌های Map-only که نیازمند تصمیم‌اند: 20
- اتصال‌های Graph-only که نیازمند تصمیم‌اند: 153
- Skillهای Map‌شده بدون Activity متناظر در Pack فعال: 136

## تفسیر احتیاطی
- «Map only» و «Graph only» اختلاف ثبتی‌اند، نه اثبات خطای آموزشی. همه باید با شاهد صفحه و دلیل تصمیم‌گیری شوند.
- خالی‌بودن Activity برای یک جفت Section-Skill به معنی بی‌ارزش‌بودن مهارت نیست؛ در بسیاری از بخش‌ها هنوز Pack تولید نشده است.
- Source Trace فعلی، ارجاع به صفحات چاپی است و تا تطبیق PDF مبدأ در همان چاپ مستقلاً تأیید نشده است.
- Activityهای چندحوزه‌ای حذف یا جابه‌جا نمی‌شوند؛ شواهد مهارت اصلی و مکمل باید جدا تحلیل شوند.


گزارش تحلیلی این موجودی در `docs/curriculum/reports/GRADE1_WORLD2_CANDIDATE_INVENTORY_V0.1_FA.md` است. شمارهای Candidate با ۴۱ Activity موجود در Pack فعال جمع یا جایگزین نمی‌شوند.

- `WORLD_1_SOURCE_TRACE_DECISIONS_V0.1.csv`: شش Activity بخش‌های ۳ و ۵، تمام ۱۶ هشدار کنترلی و تصمیم/مدرک لازم برای هرکدام.

- Candidate مستقل انتقال CNT-002 پس از ۰٫۳۸: `../../vertical_slices/g1-counting-001-cnt002-transfer-001/ACTIVITY_CANDIDATES_V0.1.json`؛ Stage Map طراحی V0.3 آن را به‌عنوان Attempt جداگانه ثبت می‌کند.
