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

نسخه ۰٫۱ با بازبینی ۲۰۲۶-۱۲-۱۶، مبنا 669f544، Codex، بدون تأیید انسانی. [راهنمای تصویریابی نسخه C105 و اثر بر طراحی](../../../product/references/C105_PAGE_GUIDE_FA.md). فایل بارگذاری‌شده با هش V0.4 برابر است. تحلیل فعلی جای ثبت قبلی فقدان فایل را می‌گیرد.

- **page** شامل ۱۷۵ ردیف VERIFIED است. فقط جای صفحه و مشاهدهٔ تکلیف در نسخه دریافتی تأیید شده است. عنوان concept از دسته‌بندی داخلی می‌آید. allowed_vocabulary واژگان کاری بخش است. allowed_symbols فهرست تجمعی نقاط معرفی جهت کنترل زودهنگامی است، نه دستور نمایش همگی یا مجوز آموزشی. شمارهٔ صفحه و رقم‌های موجود در متن بزرگسال ملاک نیستند. در ۸۰ و ۸۲ به ترتیب نمونه‌های تصویری از چپ به راست `۵ < ۷` و `۴ > ۳` هستند.
- **section_skill** شامل ۱۷۳ جفت بخش و مهارت از Curriculum Map است. برای ۱۶۶ مورد PARTIAL، صفحهٔ اولین شاهد مرتبط و شماره‌های مکمل در note آمده است. این کار فقط تعیین محل تمرین نزدیک است. مثلاً ۱۱۲ نشان‌دهندهٔ جای اعداد ساعت است و خواندن کامل ساعت را ثابت نمی‌کند. در هفت ردیف UNVERIFIED، شمارهٔ لوحه فقط لنگر مرتب‌سازی است و متن تکلیف خالی می‌ماند. پیش‌نیاز از Graph می‌آید و حکم تقدم کتاب نیست.
- **candidate_link** شامل ۵۵ پیوند فعالیت، مهارت و صفحه است. ۱۹ تعارض در سطح پیوند شامل سه مورد برون‌بخشی است. پیوند برون‌بخشی حتی با شباهت مفهومی CONFLICT است. نتیجهٔ مستقل در سطح ۴۱ فعالیت و دلیل هر رأی در [ستون‌های source_review و source_reason](../../reports/P1_ACTIVITY_AUDIT_V0.1.csv) ثبت شد. شماره‌های صفحهٔ نامزد با pack_pages متفاوت‌اند. ۱۵ برای a1 ساخت پنج به عنوان پیوند ردشده نگه داشته شد. برای a3 نمایش انگشتی ۱۶ به ۱۷ اصلاح شد.
- **محدودیت**. این ردیابی روابط موجود در Map است، نه کل اجتماع Map و Graph یا همهٔ فعالیت‌های فرعی. پیش از تولید، دامنهٔ عدد، نماد، ابزار و پاسخ مستقل باید با راهنمای معلم و آموزگار داوری شوند. تکلیف واقعی رسم، برش، تا کردن یا نمایش انگشتی با انتخاب پاسخ دیجیتال اثبات نمی‌شود.
