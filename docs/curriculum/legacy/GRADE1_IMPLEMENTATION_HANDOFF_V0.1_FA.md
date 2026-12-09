> **ARCHIVED / SUPERSEDED — 2026-12-09**  
> Historical handoff snapshot; it predates the current World 3 production status. Use [IMPLEMENTATION.md](../../../IMPLEMENTATION.md) and current World execution plans for active status.

---

# تحویل اجرایی تکمیل محتوای پایهٔ اول — V0.1

**تاریخ ممیزی:** ۶ دسامبر ۲۰۲۶  
**شاخه:** `main`  
**HEAD تأییدشده هنگام ممیزی:** `61161f2d74c6e5f7f8103724d0dd1a7bbf72a467`  
**منبع:** کتاب ریاضی اول دبستان، کد C105، چاپ شانزدهم ۱۴۰۵  
**هدف:** ادامهٔ تولید منظم محتوای ۲۵ بخش در پنج جهان؛ بدون تغییر نسخهٔ فعال، Progress یا Release تا عبور از Gateها.

## ۱. خط مبنای فنی تأییدشده

- شاخهٔ `main` دقیقاً روی SHA بالا قرار داشت.
- Contracts and repository checks — Run [#717](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47666727526): موفق.
- Android pilot build — Run [#717](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47666727553): موفق.
- Jobهای Android اصلی و Room/Compose/Accessibility Emulator موفق‌اند؛ Lint، JUnit، Debug APK، Release APK و Room schema snapshot نیز موفق ثبت شده‌اند.
- Pilot Pack فعال: `world-1-0.37.0-draft-001`.
- Room: نسخهٔ ۵.
- وضعیت فعال: ۷ درس، ۴۱ Activity و ۴۹ Stage.
- Skill Graph: ۵۲ Skill؛ از این تعداد ۱۸ Skill حداقل یک Activity Trace فعال دارند.
- Crosswalk: ۳۰۹ رابطهٔ Section–Skill؛ ۴۹ رابطه به محتوای Draft فعلی متصل و ۲۶۰ رابطه هنوز برنامه‌ریزی‌شده‌اند.
- هیچ محتوایی Approved یا Released نیست؛ PASS فنی به‌تنهایی تأیید آموزشی محسوب نمی‌شود.

## ۲. نقشهٔ وضعیت پنج جهان

| جهان | بخش‌ها | صفحات چاپی | وضعیت تولید |
|---|---:|---:|---|
| World 1 — باغ شمارش | ۱–۵ | ۱–۳۵ | ۷ درس و ۴۱ Activity در Pack فعال؛ همچنان Draft و نیازمند بستن Source/Skill/Educator Gateها |
| World 2 — اردوگاه عددها | ۶–۱۰ | ۳۶–۷۰ | ۱۳ Vertical Slice / Lesson Draft؛ خارج از Pack فعال |
| World 3 | ۱۱–۱۵ | ۷۱–۱۰۵ | Source Coverage، Section Backlog و Skill mapping موجود؛ Vertical Slice اجرایی هنوز ایجاد نشده |
| World 4 | ۱۶–۲۰ | ۱۰۶–۱۴۰ | نقشه و Skill mapping موجود؛ Vertical Slice اجرایی هنوز ایجاد نشده |
| World 5 | ۲۱–۲۵ | ۱۴۱–۱۷۵ | نقشه و Skill mapping موجود؛ Vertical Slice اجرایی هنوز ایجاد نشده |

### موجودی ۱۳ برش درسی World 2

**Section 6 — چهار برش جاری**
1. `g1-world2-combine-001`
2. `g1-world2-remove-001`
3. `g1-world2-repeat-pattern-001`
4. `g1-world2-symmetry-001`

برش ترکیبی قدیمی `g1-world2-combine-remove-001` منسوخ/جایگزین شده و نباید در شمار ۱۳ برش جاری وارد شود.

**Section 7 — دو برش**
5. `g1-world2-number-symbols-1-2-001`
6. `g1-world2-number-trace-1-2-001`

**Section 8 — سه برش**
7. `g1-world2-number-symbols-3-4-001`
8. `g1-world2-data-grid-001`
9. `g1-world2-length-compare-001`

**Section 9 — دو برش**
10. `g1-world2-number-five-001`
11. `g1-world2-zero-001`

**Section 10 — دو برش**
12. `g1-world2-number-six-seven-001`
13. `g1-world2-compare-six-seven-001`

این ۱۳ مورد Candidate/StageMapهای Draft هستند، نه ۱۳ درس نصب‌شده در برنامهٔ فعال یا محتوای تأییدشده.

## ۳. شکاف‌های باقی‌ماندهٔ World 1

### Section 1
- صفحهٔ چاپی ۶ تناظر یک‌به‌یک میان دو مجموعهٔ هم‌تعداد را نشان می‌دهد.
- Activity فعال درس شمارش این مهارت را واقعاً با جفت‌سازی نمی‌سنجد؛ CNT-005 را نباید خودکار به Activityهای شمارش یا Progress فعال افزود.
- Skill Graph نیز Section 1 را برای CNT-005 ثبت نکرده است؛ تصمیم آموزشی/نقشه‌ای لازم است.

### Section 3
- اختلاف میان Skillهای Source Map و Skillهای متصل به Activityهای Pilot وجود دارد.
- Activityهای هندسه/ابزار نباید صرفاً به دلیل حضور در همان درس، شاهد شمارش یا NUM تلقی شوند.
- بازبینی مجدد Section–Skill و Activity evidence لازم است.

### Section 5 — صفحات ۲۹ تا ۳۵
- **صفحهٔ ۳۰:** پنج Candidate ساخت یک ردیف چوب‌خط برای مجموع دو گروه ایجاد شده و Renderer با حالت `combined_tally` و آزمون‌های مرتبط پیاده‌سازی شده است. این Candidate با ADD-001 هم‌راستاست؛ تصمیم جایگاه در مسیر اصلی یا مرور، نیازمند بازبینی آموزگار است.
- **صفحهٔ ۳۱:** سه Candidate مستقل SUB-001 برای تجربهٔ عینی، تمرین هدایت‌شده و انتقال نزدیک موجودند. نماد تفریق نباید زودتر از ترتیب منبع وارد شود.
- **صفحهٔ ۳۲ و ۳۴:** Candidateهای ادامهٔ الگو و ساخت/تشخیص واحد تکرار موجودند؛ Candidate ساخت واقعی واحد تکرار باید از سؤال چندگزینه‌ایِ ادامهٔ الگو متمایز بماند.
- **صفحهٔ ۳۳:** شکاف مهم باز است. منبع، بستن/پایین‌آوردن انگشت‌ها و ثبت چوب‌خط برای انگشتان باقی‌مانده را می‌طلبد. `FingerModel` فعلی فقط نمایش ایستای تعداد انگشتان باز است و این عمل را نمی‌سنجد. لازم است تعامل مستقل «انتخاب انگشتان بسته‌شده → نمایش انگشتان باقی‌مانده → ساخت چوب‌خط تعداد باقی‌مانده» طراحی و آزمون شود. مقدار صفر باید بدون معرفی زودهنگام نماد تفریق و با معنای مجموعهٔ خالی مدیریت شود.
- **صفحهٔ ۳۵:** دو Candidate برای شمارش لبه و گوشه وجود دارد و Renderer حالت `edges` را پشتیبانی می‌کند. بااین‌حال GEO-002 در Skill Graph به Section 5 مرتبط است ولی در `sections[5].skillIds` نقشهٔ رسمی نیست؛ تا تصمیم صاحب‌صلاحیت، این Candidateها `practice_only_no_skill_evidence` می‌مانند. تمرین دیجیتال جایگزین خط‌کش، برش ایمن با قیچی و فعالیت حرکتی نیست.

### تصمیم‌های ساختاری باز
- تطبیق کامل ۴۱ Activity فعال با صفحات منبع، Skill هدف و پاسخ واقعی.
- حل اختلاف‌های بخش‌های ۱ تا ۵ در Crosswalk؛ گزارش تطبیق ساده ۱۸ اختلاف متقارن را در این پنج بخش نشان می‌دهد و اختلاف‌ها در بخش‌های ۳ و ۵ متمرکزند.
- چرخهٔ پیش‌نیاز CNT-006 / NUM-008 باید با تصمیم متخصص حل شود؛ هیچ یال یا Skill ID خودکار تغییر نکند.
- جایگاه Candidateهای چوب‌خط و الگوی صفحه‌های ۳۰ و ۳۴ در مسیر اصلی/مرور باید جداگانه تصمیم‌گیری شود.

## ۴. شکاف‌ها و آماده‌سازی World 2

1. بررسی بصری صفحه‌به‌صفحهٔ Section 6 (صفحات چاپی ۳۶–۴۲) ثبت شده است؛ این بررسی هنوز تأیید آموزشی Activityها نیست.
2. Sections 7–10 هنوز به ممیزی صفحه‌به‌صفحهٔ هم‌سطح Section 6 نیاز دارند. فعلاً Candidateهایشان فقط به محدودهٔ کلی هر Section وصل‌اند.
3. اختلاف عضویت Curriculum Map و Skill Graph برای این محدوده ثبت شده و باید پیش از Authoring وابسته حل شود:
   - PRO-002: Section 6 در Map هست، ولی در relatedSections گراف نیست.
   - CNT-001: Section 7 در Map هست، ولی در relatedSections گراف نیست.
   - MEA-002: Sections 8 و 10 در Map هستند، ولی در relatedSections گراف نیستند.
   - GEO-004: Section 9 در Map هست، ولی در relatedSections گراف نیست.
4. Renderer تقارن GEO-004 اکنون پیاده‌سازی فنی دارد و Candidate چهارفعالیتی Section 6 موجود است؛ Source/educator/runtime gate آن باز است.
5. Rendererهای مقایسه و مرتب‌سازی طول MEA-001 وجود دارند؛ Candidate منبع‌ردیابی‌شده و تأییدشدهٔ آموزگار برای مرتب‌سازی هنوز لازم است.
6. MEA-002 هنوز Board/Evaluator واقعی برای اندازه‌گیری با واحدهای غیرقراردادی/خط‌کش تصویری و قرارداد Skill معتبر می‌خواهد.
7. `trace_number` در Section 7 صرفاً ردگیری هدایت‌شدهٔ مسیر نمونه است؛ نوشتن آزاد و تشخیص دست‌خط محسوب نمی‌شود.

## ۵. ترتیب اجرایی پیشنهادی برای تکمیل پایه

### Gate A — بستن World 1
1. تکمیل و آزمون Board صفحهٔ ۳۳؛ ابتدا منبع دقیق و تعامل کودک‌محور، سپس schema/renderer/evaluator/Compose/accessibility و Candidate.
2. تعیین تکلیف رسمی GEO-002 برای Section 5 و حفظ Candidateهای هندسه در حالت Practice-only تا آن زمان.
3. تعیین جایگاه Candidateهای صفحهٔ ۳۰ و ۳۴ در مسیر یادگیری.
4. بستن Source Trace و اختلاف‌های Activity–Skill برای Sections 1–5.
5. تصمیم تخصصی CNT-006/NUM-008 و بررسی تعارض‌های Skill Graph.
6. اجرای کامل Contracts، Android JUnit، Lint، Build و Emulator پس از تغییرات.

### Gate B — تکمیل World 2
1. ممیزی بصری Sections 7–10 از PDF اصلی و ساخت Page–Skill Trace.
2. حل اختلاف‌های Section membership بین Curriculum Map و Skill Graph؛ با ثبت دلیل، نه اصلاح خودکار.
3. تکمیل Renderer و Candidateهای باقیمانده، به‌ویژه MEA-002 و مرتب‌سازی طول.
4. کنترل ۱۳ برش درسی، ترتیب هفت Stage، Activityهای مستقل، Skill Evidence و محدودیت‌های سنی.
5. فقط پس از Source/educator/runtime/accessibility gates، پیشنهاد Release مستقل بعد از 0.37.

### Gate C — شروع World 3 و سپس Worlds 4 و 5
- **گام بعدی تولید:** Section 11، صفحات چاپی ۷۱–۷۷. محورهای ثبت‌شده در مرجع تحلیلی: رقم ۸، برابری دو مجموعه و نماد مساوی، تقارن و چوب‌خط.
- درس‌های پیشنهادی باید Skillهای مستقل NUM-006، EQ-001/CNT-005، GEO-004 و DAT-001/DAT-002 را با Evidenceهای جدا بررسی کنند؛ نباید صرفاً به دلیل حضور در یک Section با هم ادغام شوند.
- تا مشاهدهٔ مستقیم PDF، فقط Section-level Source Trace مجاز است؛ نسبت‌دادن Activity به صفحهٔ خاص یا ادعای مشاهدهٔ صفحه مجاز نیست.
- پس از Section 11، Sections 12–15 به ترتیب کتاب تولید شوند؛ سپس 16–20 و در پایان 21–25.

## ۶. قرارداد هر Slice جدید

برای هر درس پیش از ورود به Runtime:
1. هدف قابل مشاهده، Skill ID و مرز آن با Skillهای مجاور.
2. Source Trace شفاف با چاپ/صفحه؛ تفکیک `original_product_content` از بازتولید منبع.
3. StageMap هفت‌مرحله‌ای؛ Stageهای ۲ تا ۶ دارای تجربه/Activity متناسب و Stageهای ۱ و ۷ دارای نقش مشخص.
4. Activity Candidate با پاسخ درست، گزینه‌های معتبر، Hint، Feedback، misconception و Evidence مستقل.
5. سازگاری schema، validator، renderer/evaluator و تست‌های سناریویی.
6. RTL، TalkBack، هدف لمسی، Reduce Motion، Undo/Reset و بازگشت Draft.
7. وضعیت آموزشی تا بازبینی آموزگار `draft_requires_educator_review` باقی بماند.

## ۷. محدودیت‌های غیرقابل‌تغییر در این مرحله

- Pilot Pack فعال، ترتیب ۴۱ Activity، Release `world-1-0.37.0-draft-001` و Room v5 بدون تصمیم مستقل تغییر نمی‌کنند.
- Candidateها وارد Runtime یا Review/Skill Evidence فعال نمی‌شوند مگر اینکه Gateهای منبع، آموزشی، فنی و دسترس‌پذیری بسته شوند.
- تغییر Section–Skill، پیش‌نیاز Skill، شناسهٔ Activity یا ترتیب Stage بدون تصمیم و برنامهٔ حفظ Progress انجام نمی‌شود.
- راهنمای تدریس معلم هنوز در اسناد پروژه ثبت نشده است.
- PDF اصلی در Git قرار نمی‌گیرد؛ هش و Page Locator در Source Register ثبت شده‌اند. برای ممیزی بصری بخش‌های باقیمانده، فایل اصلی باید در محیط بررسی در دسترس باشد.

## ۸. منابع داخلی اجرایی

- `GRADE1_COMPLETION_READINESS_V0.4_FA.md`
- `WORLD_2_EXECUTION_PLAN_V0.1_FA.md`
- `GRADE1_SECTION_BACKLOG_v0.1.csv`
- `GRADE1_SKILL_BACKLOG_v0.1.csv`
- `GRADE1_SECTION_SKILL_CROSSWALK_V0.1.csv`
- `GRADE1_ACTIVITY_SOURCE_TRACE_REVIEW_V0.1.csv`
- `WORLD_1_PRINTED_PAGE_SKILL_TRACE_V0.1.csv`
- `MA-02-Source-Coverage-Register-FA-v0.4.md`
- `Math_Adventure_Grade1_Textbook_Reference_FA.md`
- `WORLD_2_RENDERER_GAPS_V0.1_FA.md`

**نتیجهٔ تحویل:** مسیر تولید ۲۵ بخش از نظر ساختار و Skill mapping موجود است؛ World 1 محتوای Runtime دارد اما Gate آموزشی/منبعی باز است؛ World 2 دارای ۱۳ Slice در Draft است؛ Worlds 3–5 هنوز وارد تولید Vertical Slice نشده‌اند. نقطهٔ شروع بعدیِ ایمن، بستن شکاف صفحهٔ ۳۳ و Crosswalk جهان ۱ است، سپس تکمیل ممیزی/دروازه‌های جهان ۲ و آغاز Section 11 خواهد بود.
