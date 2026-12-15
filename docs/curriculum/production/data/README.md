# داده‌های Crosswalk پایهٔ اول — V0.1

تمام فایل‌های این پوشه خروجی تحلیلی و قابل بازبینی‌اند. هیچ‌یک به‌تنهایی وضعیت آموزشی را از Draft به Approved/Released ارتقا نمی‌دهد.

## مبنا
- مرجع Markdown کتاب: docs/product/references/Math_Adventure_Grade1_Textbook_Reference_FA.md
- Curriculum Map: android/app/src/main/assets/grade1_curriculum_map.v1.json
- Skill Graph: android/app/src/main/assets/grade1_skill_graph.v1.sample.json
- Pack فعال World 1: android/app/src/main/assets/pilot_pack_01.sample.json
- Release: world-1-0.37.0-draft-001

## خروجی‌ها
- GRADE1_SECTION_SKILL_CROSSWALK_V0.1.csv: یک ردیف برای هر جفت Section-Skill در اجتماع روابط Curriculum Map و Skill Graph؛ شامل متن مرجع و اتصال‌های Activity.
- GRADE1_SECTION_REVIEW_V0.1.csv: نمای خلاصهٔ هر ۲۵ بخش.
- GRADE1_ACTIVITY_SKILL_TRACE_V0.1.csv: ۴۵ جفت Activity-Skill در ۴۱ Activity فعلی.
- GRADE1_SKILL_CATALOG_V0.1.csv: ۵۲ Skill و پیش‌نیازها/بخش‌های ثبت‌شده در Map و Graph.
- GRADE1_REDESIGN_BACKLOG_V0.1.csv: ۲۳ کار اولویت‌بندی‌شدهٔ Source, curriculum, redesign و Release.
- GRADE1_WORLD2_CANDIDATE_INVENTORY_V0.1.csv: موجودی Candidateهای بخش‌های ۶ تا ۱۰.

## آمار روابط
- روابط Section-Skill در Curriculum Map: 156
- روابط Section-Skill در Skill Graph: 289
- ردیف‌های اجتماع دو منبع در Crosswalk: 309
- اتصال‌های Map-only که نیازمند تصمیم‌اند: 20
- اتصال‌های Graph-only که نیازمند تصمیم‌اند: 153
- Skillهای Map‌شده بدون Activity متناظر در Pack فعال: 136

## تفسیر احتیاطی
- Map only و Graph only اختلاف ثبتی‌اند، نه اثبات خطای آموزشی. همه باید با شاهد صفحه و دلیل تصمیم‌گیری شوند.
- خالی‌بودن Activity برای یک جفت Section-Skill به معنی بی‌ارزش‌بودن مهارت نیست؛ در بسیاری از بخش‌ها هنوز Pack تولید نشده است.
- Source Trace تا تطبیق PDF مبدأ در همان چاپ مستقلاً تأییدشده محسوب نمی‌شود.
- Activityهای چندحوزه‌ای حذف یا جابه‌جا نمی‌شوند؛ شواهد مهارت اصلی و مکمل باید جدا تحلیل شوند.

## به‌روزرسانی Source Intake — ۶ دسامبر ۲۰۲۶
- SHA-256 PDF اصلی C105 در docs/product/references/SOURCE_REGISTER_FA.md ثبت شده است.
- نگاشت صفحات چاپی به فیزیکی برای تمام ۲۵ بخش کنترل شده است؛ PDF فیزیکی +۷ صفحه نسبت به شمارهٔ چاپی دارد.
- تصمیم نهایی هر رابطهٔ Activity–Skill باید با شاهد صفحه و بازبینی آموزشی انجام شود.
- Candidate انتقال CNT-002 در درس شمارش برای Release آینده طراحی شده و در Pack فعال نیست.

### [P1 Source Sequence](P1_SOURCE_SEQUENCE_MAP_V0.1.csv)

v0.1 · 2026-12-16 · ddb1de0 · Codex · بازبین انسانی در انتظار

هویت RECORDED_METADATA طبق [V0.4](../GRADE1_COMPLETION_READINESS_V0.4_FA.md) و [ثبت منبع](../../../product/references/SOURCE_REGISTER_FA.md). ریاضی اول دبستان C105، ۱۴۰۵–۱۴۰۶، شانزدهم، ۱۸۵ صفحه، 38143891 بایت، SHA-256 ثبت‌شده 16e8b9fb0fa7d9ccf461aadc4b14963e8ef1a20c1f8596222675a6ab56c6d2f3. جستجوی فایل نتیجه نداد و [مرجع رسمی](https://chap.sch.ir/sites/default/files/lbooks/1405-1406/8/C105.pdf) خطای HTTP2 داد. شناسنامه و ناشر در این اجرا بازخوانی نشدند. BLOCKED_SOURCE_ACCESS تا دریافت aval-riazi-1405.pdf از مالک، تطبیق هش و بازخوانی تصویر صفحات. راهنمای معلم همان چاپ هم لازم است. چاپ ۱۳۹۵ و کتاب آزمایشی رد می‌شوند.

- page از Grade1 Curriculum Map و نگاشت +۷. فقط ۱ تا ۳۵ شرح صفحه دارند، از WORLD_1_PRINTED_PAGE_SKILL_TRACE، بدون مشاهده مجدد. ۱۸۳ و ۱۸۴ بدون شماره‌اند. عنوان‌ها داخلی‌اند.
- section_skill فقط پیوند بخش و مهارت است. صفحه اول کلید مرتب‌سازی است و شاهد آن مهارت نیست. پیش‌نیازها از Graph فعلی‌اند. candidate_link از GRADE1_ACTIVITY_SOURCE_TRACE_REVIEW گرفته شده و تعارض بخش با Pack علامت خورده است. هیچ ردیفی مجوز تولید نیست.
- طبق [مرجع مشتق](../../../product/references/Math_Adventure_Grade1_Textbook_Reference_FA.md) در ۱ تا ۶ ابتدا مقدار، تناظر، شکل و تغییر عینی را بررسی کن. بیان شفاهی تعداد با خواندن رقم فرق دارد. نقاط کنترل ۷ تا ۱۰ به‌ترتیب ۱ و ۲، ۳ و ۴، ۵ و صفر، ۶ و ۷ هستند. در ۱۱ تا ۱۴ به ترتیب مساوی و ۸، مقایسه و ۹، جمع و ۱۰، تفریق بررسی شوند. پس نشانهٔ برابری در بخش ۲ و نشانهٔ عمل در بخش ۵ نیاز به داوری دارند.
- در ۱۵ دسته ده‌تایی قبل از ارزش مکانی ۱۶، در ۱۷ و ۱۸ راهبرد پنج‌تایی و جمع زیر بیست، در ۱۹ و ۲۰ دهگان و اعداد تا ۹۹، سپس در ۲۱ تا ۲۵ صد، شمارش گامی، دستور حرکت، ساعت و مسئله چندمرحله‌ای بررسی شود. برای هر صفحه تصویر، ابزار واقعی، فعل کودک، اولین واژه و نماد و دامنه را با آموزگار ثبت کنید. تا آن زمان PENDING. نمایش انگشت، شابلون و تا زدن کاغذ با لمس تصویر اثبات نمی‌شوند.
