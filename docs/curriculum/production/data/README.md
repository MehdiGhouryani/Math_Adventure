# داده‌های Crosswalk پایهٔ اول — V0.1

همهٔ فایل‌های این پوشه خروجی تحلیلی و قابل بازبینی‌اند. آن‌ها هیچ‌یک به‌تنهایی وضعیت آموزشی را از Draft به Approved/Released ارتقا نمی‌دهند.

## مبنا
- مرجع Markdown کتاب: `docs/product/references/Math_Adventure_Grade1_Textbook_Reference_FA.md`
- Curriculum Map: `android/app/src/main/assets/grade1_curriculum_map.v1.json`
- Skill Graph: `android/app/src/main/assets/grade1_skill_graph.v1.sample.json`
- Pack فعال World 1: `android/app/src/main/assets/pilot_pack_01.sample.json`
- Release: `world-1-0.37.0-draft-001`

## فایل‌ها
- `GRADE1_SECTION_SKILL_CROSSWALK_V0.1.csv`: یک ردیف برای هر جفت Section-Skill در اجتماع روابط Curriculum Map و Skill Graph؛ شامل متن مرجع و اتصال‌های Activity.
- `GRADE1_SECTION_REVIEW_V0.1.csv`: نمای خلاصهٔ هر ۲۵ بخش.
- `GRADE1_ACTIVITY_SKILL_TRACE_V0.1.csv`: ۴۵ جفت Activity-Skill در ۴۱ Activity فعلی.
- `GRADE1_SKILL_CATALOG_V0.1.csv`: ۵۲ Skill و پیش‌نیازها/بخش‌های ثبت‌شده در Map و Graph.
- `GRADE1_REDESIGN_BACKLOG_V0.1.csv`: کارهای اولویت‌بندی‌شدهٔ Source, curriculum, redesign و Release.

## تفسیر احتیاطی
- «Map only» و «Graph only» اختلاف ثبتی‌اند، نه اثبات خطای آموزشی. همه باید با شاهد صفحه و دلیل تصمیم‌گیری شوند.
- خالی‌بودن Activity برای یک جفت Section-Skill به معنی بی‌ارزش‌بودن مهارت نیست؛ در بسیاری از بخش‌ها هنوز Pack تولید نشده است.
- Source Trace فعلی، ارجاع به صفحات چاپی است و تا تطبیق PDF مبدأ در همان چاپ مستقلاً تأیید نشده است.
- Activityهای چندحوزه‌ای حذف یا جابه‌جا نمی‌شوند؛ شواهد مهارت اصلی و مکمل باید جدا تحلیل شوند.
