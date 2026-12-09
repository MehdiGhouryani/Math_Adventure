# Curriculum documentation

> Current production priority and implementation handoff: [IMPLEMENTATION.md](../../IMPLEMENTATION.md). Detailed curriculum design remains in the World execution plans, source-trace registers, Candidate/StageMap files and review reports.

This folder contains the World 1 content book, authoring and production plans, stage maps, asset manifests, educator-review checklists, and curriculum traceability/completion matrices.

## Current World 1 audit reports

- [Pedagogical alignment review V0.3](reports/WORLD_1_PEDAGOGICAL_ALIGNMENT_REVIEW_V0.3_FA.md) — current source-aware review; distinguishes source-faithful cross-domain activities from actual learning-sequence gaps, especially SUB-001 before transfer.
- [Pedagogical alignment review V0.2](reports/WORLD_1_PEDAGOGICAL_ALIGNMENT_REVIEW_V0.2_FA.md) — superseded diagnostic snapshot; retained for audit history.
- [Source trace audit V0.2](reports/WORLD_1_SOURCE_TRACE_AUDIT_V0.2_FA.md) — current section-to-skill discrepancies across the Curriculum Map, MA-02 Source Register, and Skill Graph.
- [Source identity review V0.1](reports/WORLD_1_SOURCE_IDENTITY_REVIEW_V0.1_FA.md) — distinguishes the 1405–1406 C105 main textbook from the experimental “Math Lovely” resource and rejects mislabelled 1391/1395 PDFs.
- [Structural remediation plan V0.1](reports/WORLD_1_STRUCTURE_REMEDIATION_PLAN_V0.1_FA.md) — proposed lesson/activity restructuring and the Room/Release progress-safety constraints; no content movement is applied.
- [Activity audit V0.3](reports/WORLD_1_ACTIVITY_AUDIT_V0.3.md) — activity-level content and runtime checks.
- [Content audit V0.4](reports/WORLD_1_CONTENT_AUDIT_V0.4_FA.md) — overall content readiness and completion status.
- [Acceptance report](reports/WORLD_1_ACCEPTANCE_REPORT.md) — acceptance criteria and remaining release gates.

## Next-release World 1 candidate slices

- [Section 1 — pattern construction](vertical_slices/world-1-section-01/g1-pattern-build-001/README.md) — a draft `PAT-001` construction interaction with ordered slots, undo/reset and persisted draft; intentionally excluded from the active pack until a post-0.38 release and educator/source review.
- [Section 5 — subtraction before transfer](vertical_slices/world-1-section-05/g1-combine-remove-sub-001/README.md) — three draft `SUB-001` activities (hands-on, guided practice, near transfer), with a schema-checked seven-stage Release proposal; intentionally excluded from the active pack until a post-0.38 release and educator/source review.

## Release status

All active World 1 pilot learning content remains Draft until reviewed by a qualified educator and matched against a verified official 1405–1406 textbook source. Successful contracts, build, or runtime checks establish technical consistency only; they do not establish pedagogical approval or source-page verification.

The `future_grade2/` directory is reference material only and is not included in the active Android pilot.

## Grade 1 source and completion baseline — 2026-12-06

- [Textbook source reference](../product/references/Math_Adventure_Grade1_Textbook_Reference_FA.md) — analytical Markdown for the 25 sections.
- [Source Register](../product/references/SOURCE_REGISTER_FA.md) — C105 print 16 identity, SHA-256 and printed/physical PDF Page Locator.
- [Completion readiness V0.4](production/GRADE1_COMPLETION_READINESS_V0.4_FA.md) — current execution baseline and gates for 25 sections / 52 Skills.
- [Reference and design audit V0.2](reports/GRADE1_REFERENCE_AND_DESIGN_AUDIT_V0.2_FA.md) — source intake update and current design gaps.
- [Section-Skill Crosswalk V0.1](production/data/GRADE1_SECTION_SKILL_CROSSWALK_V0.1.csv) — 309 Section–Skill relations across all 25 sections.
- [Prerequisite-cycle review](reports/GRADE1_PREREQUISITE_CYCLE_REVIEW_V0.1_FA.md) — CNT-006/NUM-008 remains an educator decision.
- [Counting gap review V0.2](vertical_slices/g1-counting-001/COUNTING_SLICE_GAP_REVIEW_V0.2_FA.md) — separate CNT-001 and CNT-002 transfer evidence.

The active Pack remains at 7 lessons / 41 activities / 49 stages. Candidate files and design StageMaps are not Runtime or Released content.

## Activity-level Source Trace Review — 2026-12-06

- [41-Activity trace review](production/data/GRADE1_ACTIVITY_SOURCE_TRACE_REVIEW_V0.1.csv) — actual active Pack interactions/answers, current source pages, candidate page references and unresolved decisions.
- [Activity-level review report](reports/WORLD_1_ACTIVITY_LEVEL_SOURCE_REVIEW_V0.1_FA.md) — findings and required decisions across all seven active lessons.
- [World 1 page register](production/data/WORLD_1_PRINTED_PAGE_SKILL_TRACE_V0.1.csv) — visually reviewed printed pages 1–35 and physical PDF page locator.

These CSVs are review snapshots only. They do not rewrite the active Pack or approve skill mastery.

## اصلاح توالی نماد برابری در درس مقایسه — 2026-12-06

- [Section 2 equality-pairing candidate](vertical_slices/world-1-section-02/g1-compare-sets-001/ACTIVITY_CANDIDATES_V0.1.json) — Draft replacement for the early equality-symbol choice; uses one-to-one pairing and verbal “equal” only.
- [Section 2 comparison StageMap](vertical_slices/world-1-section-02/g1-compare-sets-001/STAGE_MAP_PROPOSAL_V0.1.json) — Stage 4 preserves the lesson sequence while deferring formal equality-symbol assessment.

The active 0.37 activity remains unchanged; the replacement is proposed only for a future independent content release.

## وضعیت منبع درس ساخت مقدار پنج — 2026-12-06

- [Section 3 number-build review](vertical_slices/world-1-section-03/g1-number-build-001/README.md) — replaces the obsolete claim that the official PDF was unavailable; records the visually reviewed printed pages 15–21 and the remaining Activity-level review gates.


## بازبینی صفحه‌به‌صفحهٔ منبع بخش ۶ — 2026-12-06

- [Section 6 page-level source review](vertical_slices/world-2-section-06/PAGE_LEVEL_SOURCE_REVIEW_V0.1_FA.md) — maps printed pages 36–42 to physical PDF pages 43–49, aligns the current combine/remove/pattern Candidate activities to individual pages, and records the GEO-004 symmetry Draft and the unresolved measurement question separately.
- The four Section 6 lesson StageMaps and Candidate sets remain Draft-only. The active v0.37 Pack / 41 Activity prefix is unchanged.

- [Section 6 symmetry / GEO-004 Draft](vertical_slices/world-2-section-06/g1-world2-symmetry-001/LESSON_DESIGN_SPEC_V0.1_FA.md) — four original-product Activities and a seven-stage map traced to printed page 42; not connected to the active Pack.


## ممیزی منبع و برش‌های مستقل تازهٔ World 2 — 2026-12-07

- [World 2 page-level source review, Sections 7–10](vertical_slices/WORLD_2_PAGE_LEVEL_SOURCE_REVIEW_SECTIONS_07_10_V0.1_FA.md) — صفحات چاپی ۴۳ تا ۷۰ را بر اساس PDF C105 چاپ شانزدهم ۱۴۰۵ به صفحات فیزیکی PDF و هدف آموزشی نگاشت می‌کند؛ شکاف اندازه‌گیری واحدهای غیرقراردادی را جدا نگه می‌دارد.
- [Section 7 repeat pattern Draft](vertical_slices/world-2-section-07/g1-world2-repeat-pattern-1-2-001/LESSON_DESIGN_SPEC_V0.1_FA.md) — پنج Activity مستقل برای PAT-001 با Source Trace صفحه‌به‌صفحه به صفحات ۴۶ و ۴۸.
- [Section 9 symmetry Draft](vertical_slices/world-2-section-09/g1-world2-symmetry-five-001/LESSON_DESIGN_SPEC_V0.1_FA.md) — چهار Activity مستقل برای GEO-004 با Source Trace دقیق به صفحهٔ ۶۰.
- Graph membershipهای CNT-001/Section 7، GEO-004/Section 9 و MEA-002/Sections 8 و 10 با شواهد PDF هماهنگ شدند؛ این اصلاح‌ها Activity evidence یا approval ایجاد نمی‌کنند.
- ممیزی کیفیت کل World 2 اکنون ۱۸ درس Draft، ۸۲ Activity Candidate و ۱۲۶ Stage را کنترل می‌کند. هیچ‌یک به Pilot Pack یا Release فعال اضافه نشده‌اند.


## ورود به دنیای ۳ — 2026-12-08

- [برنامهٔ تولید World 3](production/WORLD_3_EXECUTION_PLAN_V0.1_FA.md)
- [بازبینی صفحه‌به‌صفحهٔ منبع World 3](vertical_slices/WORLD_3_PAGE_LEVEL_SOURCE_REVIEW_SECTIONS_11_15_V0.1_FA.md)
- [برش برابری و نماد مساوی](vertical_slices/world-3-section-11/g1-world3-equality-symbol-001/README.md)
- [برش عدد ۸ و ساخت ۵+۳](vertical_slices/world-3-section-11/g1-world3-number-eight-001/README.md)

این مرحله ۳ درس Draft، ۱۳ Activity Candidate و ۲۱ Stage دارد؛ هیچ محتوا وارد Runtime یا Release نشده است.


### ثبت داده با چوب‌خط — Section 11

- [برش چوب‌خط](vertical_slices/world-3-section-11/g1-world3-data-tally-001/README.md) — چهار Activity با Renderer موجود `DataGridBoard`، صفحهٔ چاپی ۷۶، Draft-only.
- وضعیت آغازین Section 11 اکنون ۳ درس / ۱۳ Activity Candidate / ۲۱ Stage است. صفحهٔ ۷۷ (ترسیم با خط‌کش) فعلاً فقط دست‌ورزی فیزیکی است و Renderer دیجیتال ترسیم ندارد.

## بازبینی تکمیلی Section 11 — 2026-12-08

سه برش Draft این بخش اکنون ثبت شده‌اند: برابری/نماد مساوی (۵ Activity)، ساخت عدد ۸ با ۵+۳ (۴ Activity) و ثبت داده با چوب‌خط (۴ Activity). مجموع ۳ درس، ۱۳ Activity Candidate و ۲۱ Stage است.
- ساخت ۵+۳ به‌طور صریح مهارت پشتیبان NUM-007 را هم پوشش می‌دهد.
- جدول چوب‌خط مهارت DAT-001 و خواندن ردیف/جدول DAT-002 را پوشش می‌دهد.
- صفحهٔ ۷۷ به GEO-003 نگاشت شده، اما تمرین ترسیم با خط‌کش فعلاً فقط در Hands-on فیزیکی باقی می‌ماند؛ هیچ Renderer ترسیم دیجیتال موجود را به‌اشتباه معادل آن قرار نداده‌ایم.
- همهٔ Candidateها Draft-only هستند و Pilot Pack فعال تغییری نکرده است.


### ادامهٔ الگوی دیداری — Section 11، صفحهٔ ۷۵

- [برش الگوی شابلونی](vertical_slices/world-3-section-11/g1-world3-stencil-pattern-001/README.md) — چهار Activity با Renderer موجود `continue_pattern`، مهارت PAT-001، Draft-only.
- وضعیت آغازین Section11 اکنون ۴ درس / ۱۷ Activity Candidate / ۲۸ Stage است. صفحهٔ ۷۷ (ترسیم با خط‌کش) همچنان دست‌ورزی فیزیکی است.


## ادامهٔ World 3 — Section 14 صفحات ۹۵ تا ۹۸

- [نمایهٔ Section 14](vertical_slices/world-3-section-14/README.md)
- [جمع دو گروه، صفحهٔ ۹۵](vertical_slices/world-3-section-14/g1-world3-page95-addition-001/ACTIVITY_CANDIDATES_V0.1.json)
- [تفریق تصویری، صفحهٔ ۹۶](vertical_slices/world-3-section-14/g1-world3-page96-subtraction-001/ACTIVITY_CANDIDATES_V0.1.json)
- [اندازه‌گیری واحدهای کوچک، صفحهٔ ۹۶](vertical_slices/world-3-section-14/g1-world3-page96-measure-small-units-001/ACTIVITY_CANDIDATES_V0.1.json)
- [جمع سه‌جزئی physical-only، صفحهٔ ۹۷](vertical_slices/world-3-section-14/g1-world3-page97-three-addends-physical-001/STAGE_MAP_V0.1.json)
- [تقارن با شابلون، صفحهٔ ۹۸](vertical_slices/world-3-section-14/g1-world3-page98-stencil-symmetry-001/ACTIVITY_CANDIDATES_V0.1.json)

تمام Candidateهای جدید Draft-only و خارج از Pilot Pack فعال هستند.


## Implementation status sync — 2026-12-09

- Native QA previews for printed pages 84–91 are implemented as ten internal QA routes (nine Activity-based tracks plus the physical-only ruler lesson on page 91). They remain Draft and outside the active Pilot Pack.
- Section 14 pages 93 and 94 have Candidate/StageMap design records and content validators. Native Compose previews are **not yet implemented** in the reviewed code baseline; do not describe them as completed UI.
- Candidate/StageMap content for later pages remains design work until native QA, direct source-page review and educator approval are complete.
- The active Pilot Pack remains 7 lessons / 41 Activities / 49 Stages, Release v0.37, Room v5.

## ورود به جهان ۴ — بخش ۱۶ — 2026-12-09

- [نمایهٔ بخش ۱۶: عددهای ۱۱ تا ۱۹ و محور اعداد](vertical_slices/world-4-section-16/README.md) — صفحات چاپی ۱۰۶ تا ۱۱۲؛ مرز Sliceهای نامزد، وضعیت منبع و اختلاف Map/Graph.
- [ممیزی صفحه‌به‌صفحهٔ منبع بخش ۱۶](vertical_slices/world-4-section-16/PAGE_LEVEL_SOURCE_REVIEW_V0.1_FA.md) — ۸ Slice نامزد در صفحات ۱۰۷ تا ۱۱۲؛ p106 طبق راهنمای رسمی عمومی رشد لوحهٔ تصویری آغازین/context-only است و جزئیات صف‌های حیاط فقط از منبع ثانویه می‌آید.
- Validator کاربرگ‌های مستقل بخش ۱۶ در `scripts/validate_world4_section16_printables.py`، تحت اجرای Contracts؛ کنترل ساختار/حساب و نه Source Trace/approval.
- [برنامهٔ دارایی و کامپوننت بخش ۱۶](vertical_slices/world-4-section-16/ASSET_AND_COMPONENT_PLAN_V0.1_FA.md) — مرز بازاستفاده/چاپ و گیت‌های پیش از تولید.
- [کاربرگ مستقل p107: چوب‌خط تا ده‌تایی و یکی](vertical_slices/world-4-section-16/printables/draft-independent/p107-tally-to-ten-independent.html) — ابزار تألیفی Draft؛ صفحهٔ کتاب را بازسازی نمی‌کند.

تطبیق PDF رسمی چاپ ۱۴۰۵، تصمیم متخصص دربارهٔ چرخهٔ CNT-006/NUM-008 و رفع اختلاف Curriculum Map/Skill Graph پیش از ایجاد Lesson Candidate/StageMap لازم است. هیچ محتوای Section16 به Pilot/Runtime متصل نشده است.

- [کاربرگ مستقل p108: محور ۰ تا ۱۹](vertical_slices/world-4-section-16/printables/draft-independent/p108-number-line-0-19-independent.html) — تمرین تألیفی گام‌های یکی‌یکی؛ جدا از Slice چوب‌خط/ده‌تایی p107.

- [کاربرگ مستقل p109-A: تقارن](vertical_slices/world-4-section-16/printables/draft-independent/p109-mirror-symmetry-independent.html) — شبکهٔ ۱۱×۱۰ تألیفی؛ جدول منطقی ۹×۹ بخش ۱۰۹-B تا تأیید قانون در PDF رسمی ساخته نمی‌شود.

- [کاربرگ مستقل p110: جمع با پنج روی شانه](vertical_slices/world-4-section-16/printables/draft-independent/p110-five-on-shoulder-independent.html) — دو تکیه‌گاه پنج‌تایی و انگشت‌های باقی‌مانده؛ تمرین تألیفی Draft با زوج‌های منتخب آموزگار.

- [کاربرگ مستقل p111: اتصال عدد ۱۰–۱۹ به مدل ده‌تایی/یکی](vertical_slices/world-4-section-16/printables/draft-independent/p111-tens-ones-ruler-match-independent.html) — مدل‌ها درهم‌آمیخته؛ اتصال با خط‌کش واقعی و محدودهٔ بستهٔ ۱۰ تا ۱۹.

- [کاربرگ مستقل p112-A: ترتیب عددهای صفحهٔ ساعت](vertical_slices/world-4-section-16/printables/draft-independent/p112-clock-numeral-sequence-independent.html) — فقط ترتیب اعداد ۱–۱۲؛ بدون ساعت‌خوانی.
- [کاربرگ مستقل p112-B: کوتاه‌تر از چند واحد](vertical_slices/world-4-section-16/printables/draft-independent/p112-shorter-than-units-independent.html) — دو مدل طول با واحدهای هم‌اندازه و شمردن واحد انتهایی نیمه‌پوشیده.

- [پاسخ‌نامهٔ آموزگار p111](vertical_slices/world-4-section-16/printables/draft-independent/p111-tens-ones-ruler-match-teacher-key.html) — کلید جداگانهٔ مدل‌های تألیفی؛ برای کودک نمایش داده نشود.
