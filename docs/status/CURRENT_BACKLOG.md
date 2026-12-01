# بک‌لاگ جاری — Release Candidate و کیفیت محصول

آخرین ممیزی: 2026-12-01  
Baseline Room snapshot: `2666648da61f070e8ac22eaa908040187e99e67f`

این فایل اولویت‌های باز را نگه می‌دارد؛ جزئیات taskهای تاریخی در [IMPLEMENTATION_BACKLOG.csv](../architecture/implementation/backlog/IMPLEMENTATION_BACKLOG.csv) باقی است.

## P0 — گیت نهایی Release Candidate و پایداری

0. **گیت CI روی HEAD جاری هنوز باز است:** main اکنون شامل G2، پولیش بصری World 1، سه برش محتوایی Draft برای World 2، validatorهای اختصاصی آن‌ها و اصلاح سؤال `symbol_match` است. اجرای نهایی Contracts، Android build و Emulator روی آخرین SHA باید تأیید شود؛ PASS اجراهای SHAهای قبلی جایگزین این گیت نیست.
1. **گیت گام ۳ دنیای ۱ بسته شد:** Run #102 روی SHA `6c7e7fcc` با Android/Contracts PASS و Emulator `46/46` تأیید شد. Sprint یکپارچه UI/UX گام ۱ روی HEAD `6ae717c` مستقیماً روی main پیاده‌سازی شده است. Contracts Run #110 PASS است؛ Android Run #110 هنگام آخرین ثبت در حال اجرا بود؛ تا تکمیل Lint/Build/Emulator ادعای CI سبز برای HEAD جدید نکنید. Tag انتشار همچنان نیازمند signing/policy review است.
2. تکمیل extraction از `PilotSessionViewModel` (~۷۷۹ خط باقی‌مانده) به UseCase/Coordinator با حفظ API عمومی و رفتار فعلی.
3. تفکیک بیشتر `PilotProgressRepository` (~۶۹۶ خط باقی‌مانده) به عملیات Session، Review، Statistics و orchestration؛ `database.withTransaction` باید حفظ شود.
4. انجام ممیزی کامل Compose Stability، LazyColumn/LazyRow keys، derived state و recomposition؛ تغییر فقط همراه تست/اندازه‌گیری.
5. تصمیم فنی دربارهٔ نبود Snapshotهای تاریخی v1-v4 در Git؛ هیچ JSON ساختگی ایجاد نشود. Snapshot واقعی v5 ثبت شده و migration tests موجود حفظ شوند.

## P0 — داده و پایداری نشست

6. ممیزی نشست‌های index-based قدیمی v0.36 و طراحی migration به شناسهٔ پایدار Activity؛ هرگونه انتقال باید بدون حذف Attempt/Completion/Evidence تاریخی باشد.
7. افزودن تست migration برای هر مسیر واقعی که از تحلیل داده/fixture قدیمی به دست می‌آید؛ بدون ساخت fixture فرضی.
8. اجرای force-stop/process-death روی دستگاه واقعی و آزمون بازیابی session/draft/feedback.

## P0 — UX کودک، فارسی و Accessibility (Sprint یکپارچه UI/UX گام ۱ پیاده‌سازی شد؛ QA اجرایی/میدانی باز است)

9. برچسب‌های فارسی و state semantics برای تخته‌های تعاملی و کنترل‌های سفارشی اعمال شد؛ JUnit اضافه است. اجرای تست و ممیزی TalkBack/RTL focus روی دستگاه واقعی باقی است.
10. کنترل‌های انعطاف‌پذیر و scroll برای Font Scale بزرگ افزوده شد؛ تست Instrumentation در RTL، عرض ۳۶۰dp و Font Scale=۱٫۵ اضافه شده است. اجرای Emulator و بررسی overlap روی دستگاه واقعی باقی است.
11. دکمه‌های کودک حداقل ۴۸dp و CTAهای اصلی ۵۶dp شدند؛ `Tactile3DButton` با لبهٔ سه‌بعدی، semantics فارسی و press motion سازگار با Reduce Motion اضافه شد. مسیر مارپیچ دارای گره‌های Tap و press feedback است. سه تست Compose RTL/360dp/FontScale 1.5/Reduce Motion افزوده شدند؛ اجرای نهایی Android/Emulator روی Run #110 باید پس از تکمیل بررسی شود. ممیزی دستگاهی contrast، TalkBack focus و Reduce Motion همچنان باز است.
12. TTS فارسی، lifecycle، توقف/ادامه و موتور TTS غایب روی دستگاه واقعی آزموده شود.

## P0 — محتوا و ارزیابی آموزشی World 1

13. بازبینی آموزگار برای ۴۱ Activity، ۴۹ Stage و هشت تصویر مرحله‌ای؛ وضعیت Draft تا تأیید رسمی حفظ شود.
14. تطبیق Source Trace با کتاب/راهنمای معلم و تأیید متن‌های کودک‌محور مطابق `STUDENT_TEXT_REDUCTION_GUIDE.md`.
15. بررسی هدایت‌شده با کودک/آموزگار برای cueها، affordanceهای لمسی، retry و hintها.
16. چرخهٔ `MA-G1-CNT-006 ↔ MA-G1-NUM-008` فقط با تصمیم مستند متخصص آموزش اصلاح شود.

## P1 — ادامهٔ محصول پس از عبور گیت فاز ۴ و Sprint بصری گام‌های ۱ و ۲

- **پولیش بصری دنیای ۱:** ۱۱ Cue برداری جایگزین Emojiهای Visual-first شدند؛ تست Compose و contract check اضافه شدند و گزارش پذیرش v0.37 به‌روز شد. CI/QA روی HEAD جدید باز است.
- **آماده‌سازی مسیر دنیای ۲:** شرط World 1-only در نمایش درس‌ها حذف شد؛ تست Compose بخش ۶ و validator ایستای Curriculum افزوده شدند. مرحلهٔ بعد تصمیم Content Pack و تولید محتوای دنیای ۲ است؛ این تغییر هنوز Activity جدیدی تولید نکرده است.
- **معماری و برنامهٔ تولید دنیای ۲:** ADR-019 یک Pack تجمیعی پایهٔ اول را برای Release بعدی تعیین کرد؛ برنامهٔ تولید ۹ درس پیشنهادی و فهرست دقیق prefix ۴۱ Activity فعلی World 1 ثبت شدند. Runtime هنوز Pack v0.37 را اجرا می‌کند؛ گام بعد authoring صفحه‌به‌صفحهٔ بخش ۶ و سپس ساخت vertical slice اول است.
- **گیت prefix محتوایی:** `scripts/test_world1_release_prefix.py` به Contracts Workflow اضافه شد؛ نتیجهٔ CI روی HEAD جدید هنوز باید دریافت شود.
- **برش اول بخش ۶ دنیای ۲:** Lesson Draft هفت‌مرحله‌ای و پنج Activity Candidate آماده شدند؛ validator `validate_world2_section06_vertical_slice.py` به CI افزوده شد. بازبینی آموزگار، تطبیق صفحه‌ای منبع و نتیجهٔ CI باز هستند؛ Runtime Pack هنوز v0.37 است.
- **برش دوم بخش ۶ دنیای ۲:** درس Draft الگوی تکراری با ۷ Stage و ۵ Activity Candidate (`MA-G1-PAT-001`) نوشته شد؛ validator اختصاصی به Contracts متصل و جست‌وجوی عمومی Stage Mapها recursive شد. بازبینی آموزگار، تطبیق صفحه‌ای منبع و اجرای CI باز است؛ Runtime همچنان v0.37.
- **برش اول بخش ۷ دنیای ۲:** درس Draft پیوند مقدارهای ۱/۲ با نماد عددی (۵ Activity) آماده شد؛ باگ متن `symbol_match` اصلاح و دو Compose test اضافه شدند؛ validator اختصاصی به Contracts وصل است. نوشتن دست‌خطی رقم و مسیر عددی همچنان بازند؛ CI و بازبینی آموزگار تأیید نشده‌اند.
- **تطبیق Skill Graph:** چهار اختلاف Section membership برای PRO-002، GEO-004، CNT-001 و MEA-002 ثبت شد؛ اصلاح فقط پس از تطبیق منبع و تأیید آموزشی انجام شود.
- **تطبیق Section 6 با منبع:** اندازه‌گیری در Source Coverage آمده اما Skill MEA به Section 6 متصل نیست؛ ساخت/تکمیل شکل نیز باید با هدف GEO-004 (تقارن) تطبیق داده شود. پیش از درس دوم و تغییر Skill Graph، PDF/راهنمای معلم و نظر آموزگار لازم است.

- **گام ۱:** روی main پیاده‌سازی و Run #93 کامل PASS شد؛ شامل Navigation validation، اصلاح metadata انتقال برگ، Motion/Reduce Motion و کامپوننت‌های مشترک.
- **گام ۲:** ارتقای تولیدی a1-a5 انجام شد؛ سینی شمارش و شماره فارسی برای Tap-to-Count، بوم باغچه و برگ‌های قابل بررسی، خوشه Subitizing، Five Frame با Reduce Motion و Mascot. Run #97 روی 610b20b تمام گیت‌ها را PASS کرد و Emulator 42/42 ثبت شد.
- **گام ۳ دنیای ۱:** ارتقای تعامل Arithmetic/Path/Pairing/Pattern/Sorting/Geometry/Story Choice و مسیر باغچه‌ای Home/Curriculum/Lesson screens انجام شد؛ Run #102 روی SHA `6c7e7fcc` با Contracts/Android PASS و Emulator `46/46` قطعی است.
- **Sprint یکپارچه UI/UX گام ۱:** Tactile3DButton، Home با CTA تک‌لمسی، مسیر مارپیچ Curriculum، Pilot با هدر/بوم/بازخورد ثابت، همسان‌سازی Lesson/Review/Progress و سه تست Compose جدید در main پیاده‌سازی شدند. Contracts Run #110 PASS است؛ Android Run #110 هنگام ثبت backlog هنوز در حال اجرا بود.

17. Gap analysis سیستماتیک تمام ۴۱ Activity و ۴۹ Stage در مقابل schema، Pilot Pack، curriculum map، skill graph و Renderer Registry.
18. تکمیل/تست چرخهٔ AdaptiveLearningEngine، FeedbackEngine، Review Mode و داشبورد والدین با دادهٔ واقعی و قابل‌فهم.
19. یکپارچه‌سازی جریان هفت‌مرحله‌ای همهٔ درس‌ها و تطبیق دارایی‌های mascot/stage scene.
20. افزودن تست JUnit و Instrumentation برای هر تغییر فیچر و اجرای همهٔ validatorهای JSON/Contracts.

## P2 — کیفیت و تصمیم‌های محصول

21. گسترش محتوا به World بعدی فقط پس از تأیید آموزگار و پایدار شدن QA بومی.
22. **انجام شد در Phase 5:** R8، Resource Shrinking، Lint، Debug/Release APK و checksum در CI؛ Emulator هم ۳۶/۳۶ PASS شد. باقی‌مانده: ثبت Tag پس از CI آخرین SHA و بازبینی signing، privacy/policy و Release checklist پیش از انتشار عمومی.

 
## P1 — Number Writing vertical slice
- [ ] اجرای Contracts CI و Android lint/build روی SHA جدید؛ بدون ادعای PASS تا دریافت نتیجه.
- [ ] اجرای Compose instrumentation و بررسی لمس واقعی/RTL/Resume/Restore روی Emulator.
- [ ] تأیید آموزگار دربارهٔ شکل رقم، نقطهٔ شروع، جهت حرکت و تعداد strokeهای مسیرهای ۱ و ۲.
- [ ] بررسی دقیق PDF کتاب و راهنمای معلم؛ Source Trace فعلی فقط در سطح Section 7 / صفحات ۴۳ تا ۴۹ است.
- [ ] پس از تأیید آموزشی، بررسی اینکه آیا تمرین نوشتن آزاد لازم است و چه شواهدی برای آن معتبر خواهد بود.
