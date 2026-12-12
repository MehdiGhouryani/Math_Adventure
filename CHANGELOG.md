## 2026-12-12 — Child-facing lesson recap and story mission hooks

### Changed
- Lesson completion now renders a visual recap grouped by learning domain, showing only child-facing instructions for activities actually recorded in the completed lesson.
- Evidence is filtered through the lesson's own activity IDs so shared skills do not leak attempts from another lesson into the recap.
- Internal Skill IDs, raw attempt counts, scores and mastery claims remain hidden; an empty state is shown when no evidence is recorded.
- StageStoryCard now uses each lesson's authored `hookTitleFa` instead of a generic invitation while keeping the full story expandable.
- Added three Compose UI tests for recorded-only recap, no-evidence state and lesson-specific story hooks.

### Preserved
- Active Pilot Pack `world-1-0.37.0-draft-001`, 41 canonical Activity IDs/order, StageMap, Room v5, Progress, Resume and answer evaluation are unchanged.
- Candidate pattern-construction and story-manipulation work remains Draft-only; no candidate was promoted into the active runtime.
- No scoring, timing pressure, forced Drag or fabricated mastery evidence was introduced.

### Verification status
- Contracts [Run 48933084386](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48933084386) **PASS** on `15240556...`.
- Android main [Run 48933084395](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48933084395) **PASS**: Domain JUnit, Lint, Android test compilation, Debug/unsigned Release APKs, SHA-256, upload and Room KSP succeeded.
- The separate Emulator job is preparing instrumentation APKs; `OK (207 tests)` has not yet been reported, so device-level verification remains open.

## 2026-12-10 — Neutral semantics for unscored stages

### Changed
- Removed completion claims from TalkBack descriptions for unscored story and physical stages.
- Replaced "انجام شد" wording with neutral labels such as "گام آشنایی با درس" and "گام کار با ابزار واقعی".
- A previously passed unscored stage now reports that the learner moved past it without a scored game; no completion evidence is fabricated.
- Updated the existing RTL Compose assertions and static validator.

### Preserved
- No new instrumentation test method was added or removed; the expected suite remains 204.
- Stage ordering, Activity IDs, completion rules, answer evaluation, Progress, Resume, Pilot Pack v0.37 and Room v5 are unchanged.
- No curriculum or Runtime content was altered.

### Verification status
- Contracts [Run 48633755237](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48633755237) **PASS** on guard SHA `148d717...`.
- Android [Run 48633755383](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48633755383) **Android main PASS**: domain JUnit, Lint, Compose test compilation, debug/unsigned release APK build, SHA-256, upload and Room KSP registration passed; Emulator has started and is installing packages.
- Contracts [Run 48635034519](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48635034519) **PASS** on the synchronized documentation commit.
- Earlier Android [Run 48631685244](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48631685244) main job **PASS**; its separate Emulator job is still running.

## 2026-12-10 — Stage progress accessibility and child-facing copy

### Changed
- Normalized the shared stage progress TalkBack count from "فعالیت" to "بازی".
- Reworded empty, completed, unscored and offline stage states; replaced technical Attempt / independent-assessment wording with clear child-facing descriptions.
- Mapped the evidence-summary stage title to "مرور یادگیری" in the shared progress bar and Pilot header without changing authored content.
- Expanded the existing RTL Compose test to verify current-game count and story, physical-manipulative and learning-review stage semantics.
- Added static guards for the new copy and Pilot title mapping.

### Preserved
- No test methods were added or removed; instrumentation remains exactly 204 tests.
- Stage completion rules, source stage IDs, Activity IDs, answer evaluation, Progress, Resume, Pilot Pack v0.37 and Room v5 are unchanged.
- No authored curriculum content or source trace was modified.

### Verification status
- Contracts [Run 48631685579](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48631685579) **PASS** on guard SHA `7cbeab7...`.
- Android [Run 48631685244](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48631685244) **Android main PASS** on SHA `7cbeab7...`: domain JUnit, Lint, Compose test compilation, debug/unsigned release APK assembly, SHA-256, upload and Room KSP registration succeeded. The separate Emulator job has started and is installing packages.
- Contracts [Run 48632415851](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48632415851) **PASS** on docs HEAD `b731051...`.
- Earlier Android [Run 48627525020](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48627525020) passed its main job and produced uploaded APKs; its separate Emulator instrumentation job is still running.

## 2026-12-10 — Home, engagement and completion copy consistency

### Changed
- Replaced Home's "انتخاب تمرین" / "تمرین دوباره" wording with "انتخاب بازی" / "بازی دوباره" and simplified the empty-garden and mascot descriptions.
- Normalized the first mission and lesson-badge descriptions to child-facing "بازی" language.
- Reworded the legacy CompletionScreen correct-answer summary and review action; replaced the technical mastery disclaimer with a simple same-attempt explanation.
- Strengthened existing Home/Review Compose checks without adding tests; Review now runs at 320dp RTL with 1.5x font scale and asserts a 48dp touch target.
- Added static guards for Home, mission, badge and completion copy.

### Preserved
- Learning summary calculations, mission completion, badge derivation, navigation callbacks, answer evaluation, Activity IDs, Progress, Resume, Pilot Pack v0.37 and Room v5 are unchanged.
- Instrumentation remains exactly 204 tests; existing tests were strengthened in place.

### Verification status
- Contracts [Run 48627524951](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48627524951) **PASS** on guard SHA `e183a74...`.
- Contracts [Run 48627773652](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48627773652) failed because a static check omitted the `به‌زودی` prefix from the real Home string; UI copy was correct. Fixed in `e5338e9...`.
- Contracts [Run 48628151297](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48628151297) then found a second guard-literal mismatch: a quotation mark was incorrectly expected before an interpolated Completion string. Fixed in `de17996...`; a fresh Contracts run is in progress.
- Android [Run 48627525020](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48627525020) passed environment checks, domain JUnit and Lint; Android test compilation and debug/release APK assembly are in progress.
- Contracts [Run 48628456792](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48628456792) **PASS** on the final guard SHA `de17996...`.
- Android [Run 48627525020](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48627525020) main job **PASS**: environment, domain JUnit, Lint, Compose test compilation, debug and unsigned release APK assembly, SHA-256 generation and artifact upload succeeded. The separate Emulator instrumentation job is installing packages.
- Android [Run 48628457059](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48628457059) on the final guard SHA is running domain JUnit.

## 2026-12-10 — Review Library child-facing copy

### Changed
- Replaced the remaining child-facing "تمرین" labels in the Review Library with "بازی" for the mascot description, explanation, empty state, lesson count and row label.
- Expanded the existing RTL Compose test to cover both the empty state and a populated lesson card, including the selection callback.
- Added static contract checks rejecting the old exercise wording in the Review Library.

### Preserved
- Review routing and selection still use the same ActivityTask and callback.
- No learning state, activity identity, content, answers, Progress, Resume, Pilot Pack v0.37 or Room v5 changed.
- Instrumentation remains exactly 204 tests; the existing test was expanded in place.

### Verification status
- Contracts [Run 48626515984](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626515984) **PASS** on test SHA `3c78aeb...`.
- Android [Run 48626515869](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626515869) is still running on that SHA; domain JUnit passed and Android Lint is in progress.
- Contracts [Run 48626555875](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626555875) **PASS** on the newer static guard `c85e06a...`.
- Contracts [Run 48626764193](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626764193) **PASS** on docs HEAD `0b75bd2...`.
- Android [Run 48626555778](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626555778) on `c85e06a...` has passed domain JUnit; Android Lint is still in progress.

## 2026-12-10 — Child-facing Pilot Activity copy

### Changed
- Renamed the correct-answer continuation CTA to "بازی بعدی".
- Reworded the pause state and resume action as "بازی متوقف شده است" / "ادامهٔ بازی".
- Normalized the review heading and mascot accessibility descriptions to use child-facing "بازی" language.
- Updated Android Foundation's static contract to require the new copy and preserve the ViewModel-synchronized pause callback.

### Preserved
- Pause/resume state handling, feedback, hints, answer evaluation, Progress, all Activity IDs, Pilot Pack v0.37 and Room v5 are unchanged.
- Instrumentation remains exactly 204 tests; no test was added, removed or skipped.

### Verification status
- Android build for the new screen copy is [Run 48626086555](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48626086555), currently in progress.
- The previous 204-test Emulator job [Run 48617799427](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617799427) has not yet reported a final result.

## 2026-12-10 — Child-facing curriculum map copy

### Changed
- Normalized learner-facing map counts across garden progress, world totals, section progress and lesson nodes to the word "بازی".
- Updated the map's progress stateDescription so TalkBack receives the same child-facing wording.
- Expanded the existing RTL curriculum-map instrumentation test to verify the accessible progress description and ensure the visible map contains no "تمرین" or "فعالیت" labels.

### Preserved
- Activity IDs, activity counts, lesson ordering, curriculum data, completion calculations, Progress, Resume, Pilot Pack v0.37 and Room v5 are unchanged.
- Instrumentation suite remains exactly 204 tests; the existing test was strengthened rather than adding or skipping a test.

### Verification status
- Contracts [Run 48617799660](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617799660) **PASS** on parent SHA `5417acc...`.
- The Android main job for [Run 48617799427](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617799427) **PASS**; the dedicated Emulator job is still running.
- Latest map/test SHA `7d653a631899f2189d2d366762400999ab0615df` is covered by Android [Run 48625627100](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48625627100), which is still in progress.

## 2026-12-10 — Child-facing learning trail copy

### Changed
- Learning Trail now labels completed items as "games" in the child-facing summary and lesson row.
- Removed the raw per-skill evidence count from learner-facing lesson rows; it was too technical for a first-grade student and could be mistaken for mastery.
- Kept Skill Evidence, valid Attempts and derived counts in the internal model; no learning data or evidence calculation was removed.
- Updated the Learning Trail design contract and existing Compose coverage verifies a lesson with evidence does not expose the technical phrase.

### Preserved
- Lesson status, completed-game counts, non-locking lesson exploration, recommendations, Pilot Pack, Room v5, Progress and Resume are unchanged.
- Instrumentation suite remains exactly 204 tests.

### Verification status
- Contracts [Run 48617799660](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617799660) **PASS**; Android [Run 48617799427](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617799427) was still running its JUnit step at report time.

## 2026-12-10 — Compact Home rewards and accessible details

### Changed
- Home renders learning rewards in a compact state: stars stay visible; the first mission and badge collection are behind an explicit Details toggle.
- Expanded mode retains the existing mission progress and collected badges; no progress data or reward calculations changed.
- Collapsed and expanded accessibility descriptions now reflect the actual visible state. The toggle announces whether details are open or closed.
- Existing RTL / 1.5x-font instrumentation coverage now checks collapsed, expanded and collapsed-again states; suite size remains exactly 204.

### Preserved
- Learning trail, star/mission/badge calculations, lesson routing, Pilot Pack v0.37, Room v5, Progress and Resume are unchanged.
- No content or activity was added to Runtime.

### Verification status
- Parent code SHA: `60a3965f0ae2b89243f6f25c40f812e5a8a231e8`.
- Contracts [Run 48617507159](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617507159) and Android [Run 48617507047](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48617507047) were in progress at report time.
- Full Emulator PASS still requires the exact summary `OK (204 tests)`.

## 2026-12-10 — Lesson completion UX and Emulator gate

### Changed
- Lesson Complete now keeps the next-step and Home actions in a persistent bottom bar; the main action uses child-facing copy.
- Reduced the celebration mascot footprint, grouped the real reflection narrative/question, changed the count copy from technical "activity" to "game", and removed the abstract persistence note.
- Added Compose coverage at 320dp, RTL and 2.0x font scale for the recap, fixed primary action and Home action.
- Aligned the Android foundation static validator with the child-facing CTA while retaining the lesson-evidence milestone wiring check (commit `3bcaa36`).
- Aligned the Android instrumentation runner with the actual 204-test suite; increased runner timeout to 3000s and the dedicated job budget to 110 minutes.

### Preserved
- Reflection narrative and question remain visible and the existing Continue callback still records the learning-evidence milestone.
- Pilot Pack v0.37, all 41 active Activities, Room v5, Progress, Resume, answer evaluation and curriculum data are unchanged.
- No candidate content was promoted from Draft/QA-only into Runtime.

### Verification status
- Parent SHA: `493d2975fc0d55727ec9445a2758c0aa6b9991db`.
- The preceding Android run completed its main job, while Emulator instrumentation exited 124 at 202/204 after the 2400s runner timeout; no assertion failure was reported in that run.
- CI for this change must finish the Contracts and full `OK (204 tests)` Emulator gate before it is marked green.

## 2026-12-10 — Native QA preview برای ترکیب گروه‌ها در World 2

### Added
- پیش‌نمایش مستقل Compose هفت‌مرحله‌ای برای درس Draft `g1-world2-combine-001` در فایل `World2CombineVerticalSliceScreen.kt`؛ شامل داستان اردوگاه، دست‌ورزی واقعی، برد ترکیب مهره، تشخیص StoryChoice، تمرین هدایت‌شده با دو Hint و مرور شواهد.
- Route داخلی QA با شناسهٔ `WORLD2_COMBINE_VERTICAL_SLICE`؛ بدون CTA در Home یا نقشهٔ دانش‌آموز.
- تست Compose سرتاسری هفت مرحله و Validator مستقل که Candidate/StageMap/Source Trace، محاسبهٔ جمع دو گروه، تفکیک مراحل فیزیکی و عدم نشت به Pilot Pack را کنترل می‌کند.
- exact-count guard مجموعهٔ Android instrumentation از ۱۹۴ به ۱۹۵ به‌روزرسانی شد.

### Preserved
- مرحله‌های فیزیکی بدون Attempt دیجیتال باقی ماندند؛ هیچ Room/Progress/Resume/Skill Evidence تولید نمی‌شود.
- چهار Activity Candidate و StageMap هفت‌مرحله‌ای موجود دست‌نخورده‌اند و Draft-only باقی می‌مانند.
- Pilot Pack جهان اول، ۴۱ Activity فعال، Room v5 و Release فعلی تغییر نکردند.
- Contracts روی SHA `b59ed7649b13e4f534e5cf8153da0e2c6ff0bd4f` موفق شد. اولین Android compile روی همان SHA import غیرضروری `mergeDescendants` را گزارش کرد؛ import حذف شده است. اعتبارسنجی/ساخت تازه روی SHA `4641c4dda9e18f8971555e0ef356d34d2131019d` در GitHub Actions در صف اجرا قرار گرفت و هنوز نتیجهٔ نهایی ثبت نشده است.

## 2026-12-10 — Home accessibility hardening

### Added
- Compose instrumentation coverage for Home at 320dp, RTL and 2.0x font scale. The test exercises the primary start action, learning map and review entry, requires navigation touch targets to remain at least 48dp, and verifies the decorative sparkle is excluded from merged TalkBack semantics.
- Android instrumentation suite exact-count guard increased from 193 to 194 to account for the added test; output continues to stream to the live Actions log and report artifact.

### Preserved
- No Pilot Pack, active Activity, renderer, Room schema, Progress, Resume or Release behavior changed.
- Section 16 printables remain independent Draft assets; no unverified curriculum content was promoted into the app.

## 2026-12-09 — Section 14 native QA

### Added
- Four isolated Native QA previews for printed pages 95, 96 subtraction, 96 equal-unit measurement and 98 provisional vertical symmetry. They reuse CombineGroupsBoard, RemoveObjectsBoard, MeasureLengthBoard and SymmetryBoard; no new answer contract or Room schema was introduced.
- Seven-stage Compose regression coverage for Hands-on gating, answer validation, retries/correction, Candidate feedback and four-task evidence review.
- A dedicated Contracts validator that checks Candidate/StageMap schemas, page/skill/source parity, Kotlin task data, QA-only routes, active Pilot Pack isolation and the page-97 Physical-only boundary.

### Preserved
- Page 95 magic grid remains unimplemented pending direct source review; page 97 remains Physical-only; page 98 vertical axis remains provisional.
- Pilot Pack v0.37, 7 active lessons, 41 Activities, 49 Stages, Room v5, Progress and Resume are unchanged. Candidate content remains Draft/unapproved.

## 2026-12-09
- Added root `IMPLEMENTATION.md` as the single current source for project state, critical constraints, priorities, CI evidence and handoff.
- Archived superseded v0.20 checklists and the stale Grade 1 handoff/production snapshot without deleting their history.
- Reconciled current documentation against code HEAD `4b903094`; clarified the ten active Pilot Pack renderer IDs versus the 24-entry Registry whitelist.
- Preserved the previous detailed backlog as a historical snapshot and changed `CURRENT_BACKLOG.md` into a compatibility pointer.

### Added
- Native QA-only seven-stage physical ruler walkthrough for page 91, deliberately without digital Activities, drawing simulation, Attempts or scores.
- Teacher-only qualitative evidence checklist for numbered-point matching, steady ruler use, no-crossing construction and symmetry review.
- Native QA-only seven-stage previews for Grade 1 printed page 84: number-column comparison (CMP-001) and non-standard length measurement (MEA-002).
- Native QA-only seven-stage preview for page 86 finger addition: 2+1 visual model first, then +/=, guided practice 4+2 and transfer 5+3; existing FingerAdditionBoard reused.
- Native QA-only seven-stage preview for page 87 tally addition: one shared tally across two groups, progressive tasks 4+5, 3+4, 5+2 and 3+5; existing DataGridBoard combined-tally modes reused.
- Compose regression tests and dedicated native Candidate/StageMap/Runtime-isolation validators for pages 84, 86 and 87.
- Page 86/87 QA documentation and current Grade 1 status/backlog updates.

### Fixed
- Kept the page-91 physical-tool lesson outside Runtime rather than creating a misleading tap-to-draw activity.
- Page 83 validator uses the schema's numeric_value answer contract and checks board wiring at the renderer boundary.
- Page 84 Candidate component traces match the native boards and Stage 4 rules are shown before guided tasks.
- Page 86 Candidate/StageMap component traces reflect actual UI controls.
- Page 87 Candidate/StageMap component traces reflect DataGridBoard, TallyResult, the native Hint button and FeedbackNotice.
- Removed an invalid Compose weight import before the page 84 build rerun.

### Preserved
- All new pages are QA-only and remain design_draft_not_for_production; no new Candidate enters Home, Pilot Pack or active Runtime.
- Physical number-bond practice (NUM-007) on page 87 remains separate from digital addition/equality scoring; it creates no digital Attempt or mastery.
- Active Pilot Pack v0.37, 7 lessons / 41 Activities / 49 Stages, Room v5, Progress and Resume remain unchanged.


## ردیابی صفحه‌به‌صفحهٔ World 2 Section 6 — 2026-12-06

- PDF C105 صفحات چاپی ۳۶–۴۲ / فیزیکی ۴۳–۴۹ بصری بررسی و گزارش مستقل ثبت شد.
- Activity Candidateهای سه درس جاری به صفحات مشخص ردیابی شدند: Combine ۳۷/۴۱؛ Remove ۳۸/۴۰؛ Pattern ۳۹. همه محتواهای اصیل محصول‌اند و فقط هم‌راستایی مفهومی ادعا می‌شود.
- نتیجهٔ صفر در Candidate برداشتن، بسط محصولی علامت‌گذاری شد؛ صفحهٔ ۴۲ تقارن/شابلون از سه درس جدا و به GEO-004 ارجاع داده شد؛ Measurement تا تعیین Skill معتبر باز ماند.
- Validatorهای Section 6 برای کنترل صفحهٔ نامزد هر Activity و caveatهای منبع به‌روز شدند.
- تغییرات صرفاً Design/Docs/Validator هستند؛ Pilot Pack و Release فعال v0.37، ۷ درس/۴۱ Activity و Room v5 تغییر نکردند.

---

## تکمیل گیت محتوای World 2 و پیگیری دسترس‌پذیری — 2026-12-05

- برای ۱۲ درس فعال Draft جهان دوم (۵۵ Activity) گیت هم‌راستایی پاسخ با دادهٔ تعامل گسترش یافت: جمع گروه‌ها، برداشتن، شمارش، جدول داده، مقایسهٔ طول/مجموعه، ردگیری عدد و توالی الگو کنترل می‌شوند؛ پاسخ باید در گزینه‌های Renderer موجود باشد.
- کنترل الگو، توالی قابل‌مشاهده را با واحد تکرار تطبیق می‌دهد و بین «پیش‌بینی عضو بعدی»، «ساخت رشته» و «تشخیص واحد تکرار» تمایز می‌گذارد.
- کنترل دسترس‌پذیری پنل بازخورد: حالت بازشده هنگام تغییر دادهٔ بازخورد فعالیت به‌طور خودکار بسته می‌شود؛ تست Compose از کنش معنایی OnClick استفاده می‌کند و پس از تعامل، recomposition را انتظار می‌کشد.
- گزارش `WORLD_1_SECTION_SKILL_RECONCILIATION_V0.1_FA.md` ایجاد شد: اختلاف نگاشت منبع/شواهد Pilot در بخش‌های ۱ تا ۵ را به‌صورت مستقل محاسبه و به شکاف شاهد، نگاشت نامزدِ نادرست و مهارت میان‌بخشی تفکیک می‌کند.
- Contracts [Run #47504268460](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47504268460) روی `31ac208c` **PASS** است. Android [Run #47504268427](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47504268427) در حال اجراست.
- Android build [Run #47504078066](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47504078066) روی `ec12c56f` و [Run #47503980878](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47503980878) روی `7c920864` موفق شده‌اند؛ Room/Compose/Accessibility instrumentation هر دو هنوز نتیجهٔ نهایی ندارد.
- هیچ Activity به Runtime منتقل نشده؛ World 1 همچنان ۴۱ Activity، Content Release فعال و Room v5 را حفظ می‌کند. هیچ Activity ID یا Progress جابه‌جا نشده و تمام Candidateهای World 2 Draft باقی مانده‌اند.

## کنترل نسخهٔ منبع درسی و رد PDF ثالث — 2026-12-04

- صفحهٔ دانلود دانشچی، نسخهٔ ریاضی اول ۱۴۰۵–۱۴۰۶ را معرفی می‌کند، اما PDF پیوندشده در شناسنامه خود چاپ شانزدهم ۱۳۹۵ را ثبت کرده است؛ این فایل برای تطبیق چاپ جاری رد شد.
- وضعیت Source Verification تمام ۴۱ فعالیت `NOT_VERIFIED_AGAINST_1405_1406_TEXTBOOK` باقی می‌ماند؛ هیچ Source Trace بر اساس PDF قدیمی تأیید نشد.
- Contracts #47266482587 روی کد `ddf613ec` PASS؛ Android #47266482624 در JUnit/Lint PASS و Assemble در حال اجراست. Emulator instrumentation هنوز نهایی نشده است.

## تطبیق Renderer، متن کودک و دارایی‌های محتوا — 2026-12-04

- compare-sets و number-build از نظر نوع شیء قابل‌مشاهده، instruction، Hint، Feedback و Manifest دارایی هماهنگ شدند.
- انتقال ۱+۴ در number-build اکنون مهره را در تمام متن‌ها توصیف می‌کند؛ Asset Manifest نیز با `bead.teal` سازگار است.
- Validator همهٔ assetId/itemAssetIdهای promptData را با Manifest و دارایی‌های داخلی تطبیق می‌دهد؛ اسکن ۴۱ فعالیت بدون مغایرت باقی ماند.
- Contracts #47266482587 روی `ddf613ec` PASS؛ Android #47266482624 در JUnit PASS و Lint در حال اجراست. Instrumentation روی اجرای قبلی هنوز در حال اجراست.

## اعتبارسنجی پاسخ‌های محاسبه‌پذیر و اصلاح الگو — 2026-12-04

- برای ۱۰ نوع تعامل پشتیبانی‌شده، Answer Key از دادهٔ prompt محاسبه و با پاسخ مورد انتظار مقایسه می‌شود؛ پاسخ باید در answerOptions نیز وجود داشته باشد.
- Skillهای هر درس باید دقیقاً اجتماع Skillهای Activityهای همان درس باشند.
- سؤال فعالیت الگوی ترکیب/برداشتن با پاسخ عضو بعدی هماهنگ شد؛ Stage انتقال چهار کارت مستقل را با شواهد جدا معرفی می‌کند.
- تفاوت سؤال «توصیف واحد تکرار» و «پیش‌بینی عضو بعدی» در validator لحاظ شد.
- Contracts #47265568625 روی `d1a07edb` PASS؛ Android #47265568586 در JUnit PASS و Lint در حال اجراست. Instrumentation هنوز نهایی نشده است.

## پیگیری ممیزی معنایی و حفاظت Progress — 2026-12-04

- instruction فعالیت انتقال الگو با توالی واقعی ستاره/قلب هماهنگ شد؛ سؤال و Hint مرحلهٔ بازنمایی چهار انگشت و سؤال نمادِ پیوستن در combine/remove اصلاح شدند.
- متن Stage تمرین داده در shapes-data اکنون هر دو فعالیت چوب‌خط و دسته‌بندی را توضیح می‌دهد و شواهدشان را جدا نگه می‌دارد.
- چهار متن کودکِ بیش از حد طولانی کوتاه شدند؛ گیت Contracts محدودیت ۸۰ نویسه را دوباره PASS کرد.
- گزارش ممیزی V0.4 گسترش یافت و PA-01 تا PA-07 و گیت مهاجرت Progress را ثبت می‌کند.
- بررسی فنی نشان داد activeActivityIndex به ترتیب canonical حاصل از Stage Map وابسته است؛ هر جابه‌جایی Activity باید با Content Release جدید و مهاجرت cursor بر اساس Completed Activity IDs انجام شود. تا آن زمان هیچ Activity جابه‌جا نشده است.
- Contracts #47262604336 روی کد 87c5 PASS؛ Android #47262604684 در JUnit/Lint/Build/Artifact/Room schema PASS و Emulator instrumentation در حال اجراست. همهٔ محتوا Draft باقی می‌ماند.

## ممیزی عمیق محتوای جهان اول و اصلاح انسجام Stageها — 2026-12-04

- کل بستهٔ World 1 شامل ۷ درس، ۴۱ Activity و ۴۹ Stage از نظر هدف درس/Stage، Skill، دادهٔ Renderer، سؤال، پاسخ، Hint، Feedback، Transfer و Evidence بازبینی شد.
- ناسازگاری مدل دیداری شمارش با GardenCountTotalBoard، رابطه‌های BEFORE/AFTER در درس همسایهٔ عدد، سؤال‌های تشخیص شکل/شمارش گوشه و متن دو فعالیت داده اصلاح شد.
- انتقال الگو اکنون واحد دیداری تازهٔ ستاره/قلب دارد و پاسخ/Hint/Feedback با آن هماهنگ است.
- انتقال ساخت پنج با فعالیت واقعی ترکیب ۱ و ۴ هم‌راستا شد؛ متن‌های عمومی انتقال از Stageهای غیرانتقالی حذف شدند.
- دو Stage انتخاب‌محور به‌عنوان دست‌ورزی فیزیکی معرفی نمی‌شوند؛ شکاف واقعی آن‌ها صریح ثبت شده است.
- ممیز pedagogical alignment اکنون Stageهای hands_on مبتنی بر انتخاب صرف را هشدار می‌دهد؛ تست واحد برای آن اضافه شد.
- Validator محتوای پایه اول اکنون انطباق Stage copy با promptData/Renderer را برای شمارش، همسایهٔ عدد، شکل، داده و الگو کنترل می‌کند.
- گزارش تشخیصی `WORLD_1_CONTENT_AUDIT_V0.4_FA.md` ایجاد شد: ۱۰ یافتهٔ ماشینی (۷ high_review، ۳ review)، صفر خطای Trace در ممیزی هم‌ترازی و یک چرخهٔ پیش‌نیاز باز.
- PA-01 تا PA-07، چرخهٔ `CNT-006 ↔ NUM-008`، تطبیق مستقیم PDF/راهنمای معلم و بازبینی آموزگار همچنان باز هستند. Release و Room v5 تغییر نکردند؛ محتوا Draft باقی ماند.
- Contracts [Run #47261153212](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47261153212) روی کد `464e6f56` PASS؛ Android Run #47261153121 روی همان SHA در JUnit PASS و Lint در آخرین بررسی در حال اجرا بود. Contracts [Run #47261233273](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47261233273) روی HEAD گزارش `e97c8df7` PASS؛ Android #47261233276 در حال اجرا بود.

## هم‌راستاسازی محتوای مراحل و ادامهٔ مسیر از Home — 2026-12-04

- متن، روایت، سؤال کودک، Hint و Feedback چهار مرحلهٔ درس شمارش با فعالیت واقعی هماهنگ شدند؛ تشخیص سریع سه مهره بدون لمس تک‌تک و انتقال پنج برگ با شمارش یکتای هر برگ حفظ شد.
- ۱۲ ناسازگاری `componentIds` در ۳۵ مرحلهٔ فعالیت‌محور اصلاح شد؛ validator تطابق Skill/Activity/Component را کنترل می‌کند.
- CTA صفحهٔ Home اکنون اولین درس ناتمام را پیشنهاد می‌دهد؛ جلسهٔ فعال Resume و پس از تکمیل مسیر، تمرین دوباره پیشنهاد می‌شود.
- شناسه‌های فعالیت، تعداد ۷ درس/۴۱ فعالیت/۴۹ مرحله، Content Release فعال و Room v5 حفظ شدند.
- Contracts Run #406 روی SHA `6d58165b26adbf5feb8e4a07ace336be50f75708` PASS؛ Android Run #406 در آخرین بررسی JUnit PASS و Lint/Assemble در حال اجرا بود.

## همگام‌سازی قرارداد کنترل بازخورد با TextButton — 2026-12-04

- validator Android Foundation اکنون TextButton و callback یکتای تغییر وضعیت را بررسی می‌کند؛ الزام toggleable قدیمی حذف شد.
- منع مسیر کلیک/semantics دوم و الزام نام/وضعیت فارسی حفظ شد.

## اصلاح پس از Emulator — دکمهٔ راهبرد و fixtureهای رقم فارسی — 2026-12-04

- کنترل «روش پیشنهادی» از toggleable سفارشی به TextButton استاندارد با نام و stateDescription پویا تغییر کرد؛ مسیر کلیک فقط یک بار تعریف می‌شود.
- fixtureهای دو تست LearningTrail با toPersianDigits() هم‌زبان با متن فارسی رابط شدند.
- CI قبلی سه شکست داشت؛ نتیجهٔ این اصلاح باید روی Emulator دوباره تأیید شود.

## بازبینی P05/P06 مرجع و تست مسیرهای خانه — 2026-12-04

- UI-01: CTAهای متنی «نقشه یادگیری» و «انتخاب تمرین» جایگزین tile بدون عنوان شده‌اند؛ یک تست Compose مسیر هر دو callback را بررسی می‌کند.
- UI-02: آیکون نقشه و کتابچه با Canvas glyph رسم و به برچسب متن دکمه متصل‌اند؛ مربع placeholder در UI جاری وجود ندارد.
- UI-03: گره‌های مسیر یادگیری سه حالت دیداری گل/جوانه/برگ و شرح وضعیت TalkBack دارند؛ تست Compose هر سه حالت را assert می‌کند.
- Issue Register تا اجرای موفق Emulator این موارد را «پیاده‌سازی‌شده، منتظر CI» نگه می‌دارد؛ فایل‌های مرجع P05/P06 هنوز artifact قدیمی‌اند.

## اصلاح کامپایل تست کارت مسیر یادگیری — 2026-12-04

- سه assertion منفی تست Compose از onNodeWithText به onAllNodesWithText تغییر کردند تا assertCountEquals روی مجموعهٔ semantics اجرا شود.
- هیچ تغییری در رفتار UI یا دادهٔ Runtime ایجاد نشد.

## اصلاح دسترس‌پذیری پنل بازخورد — مسیر کنش یکتا — 2026-12-04

- خطای قدیمی Emulator در پیدا کردن وضعیت باز کنترل «روش پیشنهادی» ریشه‌یابی شد.
- هم‌پوشانی clickable و onClick داخل clearAndSetSemantics حذف شد؛ کنترل اکنون یک toggleable با semantics ادغام‌شده و وضعیت صریح باز/بسته دارد.
- قرارداد ایستا برای جلوگیری از بازگشت دو مسیر کنش اضافه شد؛ تست RTL/360dp/Font Scale 1.5 باید روی Emulator دوباره پاس شود.

## گام سوم تکمیل UX دانش‌آموز — خلاصهٔ بازشونده مسیر یادگیری — 2026-12-04

- کارت مسیر یادگیری در خانه و پایان مسیر در حالت فشرده فقط خلاصه و درس جاری/مرتبط را نشان می‌دهد؛ نمایش تمام هفت درس اختیاری است.
- کنترل باز/بسته کردن فهرست، نام و وضعیت دسترس‌پذیر دارد؛ عنوان به «مسیر یادگیری» تغییر کرد تا درس‌های آینده با درس‌های تکمیل‌شده اشتباه نشوند. هنگام تکمیل همهٔ درس‌ها، آخرین درس به‌عنوان خلاصه برجسته می‌شود.
- تست Compose برای ۳۶۰dp، RTL، فونت بزرگ و Reduce Motion افزوده و validator ایستا برای قرارداد باز/بسته بودن به‌روزرسانی شد.
- هیچ تغییری در Runtime محتوا، پیشرفت، شواهد، ذخیره‌سازی یا Room انجام نشد.

## گام دوم تکمیل UX دانش‌آموز — نقشه یادگیری — 2026-12-04

- نقشه دانش‌آموز به «نقشه پایه اول» تغییر کرد و باغ شمارش به‌عنوان مسیر جاری در مرکز توجه قرار گرفت.
- تعداد درس‌ها و تمرین‌های جهان جاری کنار مسیر نمایش داده می‌شود و پیشرفت واقعی تمرین‌ها با نوار بصری و وضعیت دسترس‌پذیر قابل فهم است.
- چهار جهان بعدی در یک کارت فشرده و فقط‌خواندنی نمایش داده می‌شوند؛ برچسب «در راه» و stateDescription مانع اشتباه گرفتن پیش‌نمایش با درس قابل بازی می‌شود.
- برای بخش فاقد Activity اجرایی، پیام مشخص جای مسیر خالی را می‌گیرد.
- تست Instrumentation در ۳۶۰dp، RTL، فونت بزرگ و Reduce Motion به‌روزرسانی شد؛ قرارداد ایستای Curriculum Map نیز این ساختار را کنترل می‌کند.
- درس‌های قابل کاوش همچنان باز می‌مانند؛ هیچ ترتیب قفل‌دار یا منطق پیشرفت/داده آموزشی تغییر نکرد.

## گام اول تکمیل UX دانش‌آموز — 2026-12-03

- ورودی پیش‌نمایش آزمایشی هفت‌مرحله‌ای از Home حذف شد؛ صفحه و مسیر داخلی آن برای QA حفظ شدند و به جریان عادی دانش‌آموز متصل نیستند.
- صفحه معرفی درس به تصویر/داستان اختیاری و CTA اصلی محدودتر شد؛ ماسکات تکراری و نوار پیشرفت در این صفحه حذف شدند.
- در صفحه فعالیت، راهنمای ماسکات فقط هنگام پاسخ، خطا یا درخواست راهنما ظاهر می‌شود تا با Cue و بوم تعاملی رقابت نکند.
- شناسه‌های فنی Skill و شمار تلاش‌ها از صفحه پایان درس حذف شدند و یک یادداشت قابل فهم کودک جای آن را گرفت.
- متن و وضعیت خالی کتابخانه تمرین با این واقعیت هماهنگ شد که همه فعالیت‌های بسته برای انتخاب دوباره نمایش داده می‌شوند.
- semantics کنترل «روش پیشنهادی» به یک گره با نام، نقش، وضعیت و کنش روشن تبدیل شد.
- دو تست Instrumentation برای صفحه پایان درس و وضعیت خالی کتابخانه اضافه و validator پیش‌نمایش به قرارداد «QA داخلی، نه ورودی دانش‌آموز» تغییر کرد.
- محتوای ریاضی، Activity ID، ترتیب درس، قرارداد پاسخ و Room schema در این گام تغییر نکردند. نتیجه CI روی HEAD جدید باید جداگانه تأیید شود.

## اولین برش محتوایی دنیای ۲ — بخش ۷: نمادهای ۱ و ۲ — 2026-12-01

- درس Draft `g1-world2-number-symbols-1-2-001` با ۷ Stage و ۵ Activity Candidate برای پیوند مقدارهای ۱ و ۲ با نماد عددی ساخته شد.
- Skillهای هدف: `MA-G1-NUM-001` و `MA-G1-TOOL-001`؛ هر دو در Curriculum Map و Skill Graph برای Section 7 قرار دارند. `CNT-001` به دلیل اختلاف Section membership وارد این درس نشد.
- Candidateها از `count_objects/symbol_match` و `data_grid/tally` و کامپوننت‌های موجود استفاده می‌کنند؛ هیچ Renderer یا Asset جدیدی اضافه نشد.
- در حالت `symbol_match` متن سؤال مقدار هدف را افشا نمی‌کند؛ کودک از روی مجموعهٔ دیداری، عدد متناظر را انتخاب می‌کند. دو Compose test برای مقدارهای ۱ و ۲، سازگاری نمایش مدل دیداری و گزینه‌ها را کنترل می‌کنند.
- Spec، Stage Map و Candidateها در مسیر `docs/curriculum/vertical_slices/world-2-section-07/g1-world2-number-symbols-1-2-001/` قرار گرفتند.
- Validator اختصاصی `scripts/validate_world2_section07_numeral_vertical_slice.py` به Contracts Workflow متصل شد.
- این درس فقط انتخاب نماد را پوشش می‌دهد؛ نوشتن دست‌خطی رقم و الگو/مسیر عددی در بخش ۷ هنوز باز هستند.
- Source Trace در سطح بخش ۷ و صفحات چاپی ۴۳ تا ۴۹ است؛ PDF صفحه‌به‌صفحه و راهنمای معلم هنوز بررسی نشده‌اند.
- Pilot Pack v0.37 و Room v5 بدون تغییر مانده‌اند؛ Candidateها Runtime نشده‌اند و CI روی HEAD جدید هنوز تأیید نشده است.

## دومین برش محتوایی دنیای ۲ — بخش ۶: الگوی تکراری — 2026-12-01

- درس Draft `g1-world2-repeat-pattern-001` با ۷ Stage و ۵ Activity Candidate برای واحدهای دیداری دو و سه‌عضوی ساخته شد.
- Skill هدف فقط `MA-G1-PAT-001` است؛ این Skill در Section 6 هم در Curriculum Map و هم در Skill Graph ثبت شده است.
- از Renderer فعلی `continue_pattern` و کامپوننت‌های PatternStrip/PatternChoiceBoard/RepeatUnitHighlighter استفاده می‌شود؛ Renderer جدید و asset جدید ساخته نشد.
- Spec، Stage Map و Activity Candidate در مسیر `docs/curriculum/vertical_slices/world-2-section-06/g1-world2-repeat-pattern-001/` ثبت شدند.
- `scripts/validate_world2_section06_pattern_vertical_slice.py` به Contracts Workflow وصل شد؛ چرخهٔ sequence/repeatingUnit و پاسخ صحیح را بررسی می‌کند.
- اعتبارسنج عمومی Stage Map از `glob` سطح اول به `rglob` تغییر یافت تا فایل‌های تو‌در‌تو نیز بررسی شوند.
- محتوای مثال‌ها اصیل اپ و در سطح کلی صفحات ۳۶ تا ۴۲ Trace شده است؛ صفحه‌به‌صفحه و راهنمای معلم هنوز بررسی نشده‌اند.
- Pack/Release فعال v0.37 تغییر نکرد؛ Activityهای جدید Runtime نشده‌اند و CI روی HEAD جدید هنوز تأیید نشده است.

## اولین برش محتوایی دنیای ۲ — بخش ۶ — 2026-12-01

- درس Draft `g1-world2-combine-remove-001` برای «ترکیب گروه‌ها و برداشتن/باقی‌مانده» ساخته شد؛ هفت Stage canonical و پنج Activity Candidate دارد.
- Candidateها از Rendererهای فعلی `combine_groups`، `story_choice`، `count_objects/finger-model` و `remove_objects` استفاده می‌کنند؛ هیچ Renderer یا Room schema جدیدی در این گام اضافه نشد.
- فایل‌های Lesson Design Spec، Stage Map و Activity Candidate در `docs/curriculum/vertical_slices/world-2-section-06/g1-world2-combine-remove-001/` قرار گرفتند.
- فقط محورهای Source Coverage Register بخش ۶ (صفحات چاپی ۳۶ تا ۴۲) مبنا هستند؛ مثال‌های عددی و متن‌ها اصیل اپ‌اند و به تمرین صفحهٔ خاص نسبت داده نشده‌اند. PDF به‌صورت صفحه‌به‌صفحه و راهنمای تدریس هنوز بررسی نشده‌اند.
- اختلاف Section membership چهار Skill ID بین Curriculum Map و Skill Graph ثبت شد؛ `PRO-002` تا رفع اختلاف به درس متصل نشد.
- اختلاف پوشش مفهومی بخش ۶ نیز ثبت شد: اندازه‌گیری در Source Coverage آمده اما Skill MEA به بخش ۶ متصل نیست؛ ساخت/تکمیل شکل هم باید با معنای GEO-004 (تقارن) تطبیق داده شود. تا بازبینی منبع/آموزگار، هیچ Skill جدیدی حدس زده نمی‌شود.
- `scripts/validate_world2_section06_vertical_slice.py` به Contracts Workflow افزوده شد؛ CI روی HEAD جدید هنوز تأیید نشده است.
- Pilot Pack فعال، Release v0.37، ۴۱ Activity دنیای ۱ و Room v5 بدون تغییر باقی مانده‌اند؛ Candidateها Runtime نشده‌اند.

## گیت سازگاری prefix دنیای ۱ — 2026-12-01

- `scripts/test_world1_release_prefix.py` اضافه شد تا ترتیب canonical هر ۴۱ Activity دنیای ۱، هفت Lesson، ۴۹ Stage position و یکتایی تمام Activity IDها را کنترل کند.
- این گیت در `.github/workflows/contracts.yml` اجرا می‌شود؛ در Release تجمیعی آینده، تمام Activityهای World 2 باید بعد از prefix فعلی World 1 قرار گیرند.
- این تغییر فقط قرارداد و CI را آماده می‌کند؛ محتوای Pack یا Release فعلی تغییر نکرده است. اجرای CI روی HEAD جدید هنوز باید تأیید شود.

## معماری و برنامهٔ تولید دنیای ۲ — 2026-12-01

- ADR-019: یک Pack تجمیعی برای کل پایهٔ اول انتخاب شد؛ هدف Pack `g1-grade-1-pack` و Release پیشنهادی `grade1-0.38.0-draft-001` است.
- Release v0.37 immutable باقی می‌ماند؛ ۴۱ Activity دنیای ۱ باید prefix ثابت Release بعدی باشند؛ انتقال Sessionها/Attemptها خودکار نیست و Room v5 تغییر نمی‌کند.
- `WORLD_2_EXECUTION_PLAN_V0.1_FA.md` بر مبنای نقشهٔ رسمی، پنج بخش ۶ تا ۱۰، ۱۹ Skill ID (۱۰ قابل‌بازاستفاده و ۹ بدون Activity) و سناریوی پیشنهادی ۹ درس را ثبت می‌کند.
- `CONTENT_RELEASE_MIGRATION_V0.38_FA.md` ترتیب canonical هر ۴۱ Activity فعلی World 1 را برای کنترل prefix ثبت می‌کند.
- هنوز هیچ Activity/درس World 2 به Runtime افزوده نشده؛ تقسیم ۹ درس و محتوای آن‌ها Draft و نیازمند تطبیق با کتاب/راهنمای تدریس است.

## پولیش بصری دنیای ۱ — 2026-12-01

- Cueهای Emoji در حالت Visual-first به ۱۱ نشانهٔ برداری Compose تبدیل شدند: لمس، شمارش، گروه‌ها، الگو، مقایسه، جدول، شکل، انتخاب، مسیر، جمع و برداشتن.
- متن کوتاه کودک‌محور و توضیح کامل semantics حفظ شدند؛ تغییر فقط در لایهٔ نشانه‌های راهنماست و مدل Prompt، پاسخ‌ها، Evaluator، Progress و Room v5 تغییر نکردند.
- تست Compose برای رندر تمام Cueها و توضیح دسترس‌پذیر اضافه شد؛ `scripts/validate_student_text_density.py` نیز اتصال انواع Cue و حذف Emojiهای قبلی Renderer را بررسی می‌کند.
- `docs/curriculum/reports/WORLD_1_ACCEPTANCE_REPORT.md` از v0.31 به وضعیت واقعی v0.37 به‌روزرسانی شد: ۷ درس، ۴۱ Activity، ۴۹ Stage، ۳۵ جایگاه فعالیت‌محور و ۱۴ جایگاه Story/Evidence بدون Activity مستقل.
- شرط World 1-only در نمایش درس‌های مسیر Curriculum حذف شد؛ بخش ۶ به بعد نیز در صورت داشتن Lesson/Activity متصل قابل نمایش است. تست Compose بخش ۶ و validator ایستای Curriculum اضافه شدند؛ این تغییر به‌تنهایی محتوای دنیای ۲ ایجاد نمی‌کند.
- تغییرات روی `main` انجام شدند. CI/Android Runtime روی HEAD جدید هنوز باید تأیید شود؛ هیچ PASS جدیدی از پیش ادعا نمی‌شود.

## Sprint پایداری راه‌اندازی و Navigation Motion — 2026-12-01

- راه‌اندازی Pilot از جریان مشاهدهٔ Session جدا شد؛ `retryInitialLoad()` بارگذاری Pack و normalize کردن Session را دوباره اجرا می‌کند، observer قبلی را لغو می‌کند و observer تازه می‌سازد. Retryهای هم‌زمان نادیده گرفته می‌شوند و `CancellationException` بلعیده نمی‌شود.
- `PlayfulLoadingState`، `PlayfulEmptyState` و `PlayfulErrorState` به‌عنوان اجزای مشترک ساخته شدند و در Home، صفحهٔ بارگذاری/خطای Pilot و کتابخانهٔ مرور به‌کار رفتند. مسکات از سیاست موجود `LocalReduceMotion` پیروی می‌کند.
- Home و Pilot امکان Retry واقعی دارند؛ نمایش Empty از خطای بارگذاری تفکیک شد.
- Navigation Compose با جهت‌های منطقی `Start/End` برای ورود/خروج عادی و بازگشت تنظیم شد؛ در Reduce Motion هر چهار transition به `EnterTransition.None/ExitTransition.None` تغییر می‌کنند.
- تست‌های جدید: بازیابی Pilot بعد از خطای موقت loader؛ سه تست Compose برای Error/Retry، Empty و Loading؛ و contract check جهت RTL و سیاست Reduce Motion در `scripts/test_navigation_motion.py`.
- پیاده‌سازی‌ها مستقیماً روی `main` ثبت شدند؛ Room v5، schema/migrationها و `ActivityAnswerEvaluator` تغییر نکردند.
- **وضعیت CI:** Android job روی SHA پایهٔ `b9ade45` شامل JUnit/Lint/Debug/Release Build موفق بود، اما Emulator در آخرین بررسی هنوز در حال اجرا بود. این اجرا پیش از تغییرات این Sprint است؛ CI نهایی روی HEAD `3ebb950` هنوز تأیید نشده و PASS کلی ادعا نمی‌شود.

## Sprint بصری — گام ۱ یکپارچه UI/UX صفحات — 2026-11-30

- `Tactile3DButton` در `ui/components/PlayfulLearningComponents.kt`: CTA کودک‌محور با لبهٔ پایینی تیره، حداقل ارتفاع 56dp، semantics فارسی و اثر فشرده‌شدن Spring؛ offset لمس در `LocalReduceMotion` صفر می‌ماند.
- Home خلوت‌تر شد: صحنهٔ باغ شمارش + AnimatedMascotView + اقدام اصلی تک‌لمسی شروع/ادامه. نقشه و مرور در ردیف ثانویه‌اند و پیش‌نمایش به لینک متنی کم‌اولویت منتقل شد.
- Curriculum World 1 از فهرست عمودی به مسیر سینوسی واقعی چپ/راست با Canvas connector منحنی و گره‌های گرد تبدیل شد. حالت‌های تکمیل/فعال/قفل در رنگ، آیکون و TalkBack تفکیک شده‌اند؛ Mascot کنار گره فعال است؛ گره هنگام Tap فشرده می‌شود و در Reduce Motion ثابت می‌ماند.
- Pilot Activity به سه ناحیه تقسیم شد: سربرگ خروج و پیشرفت ثابت؛ بوم مرکزی اسکرول‌پذیر با متن دستور، TTS و برد؛ پنل بازخورد/راهنمایی پایین همراه CTA ثابت. پیام‌ها دیگر روی برد یا مهره‌ها نمایش داده نمی‌شوند.
- Lesson Intro/Complete/Completion از CTA مشترک استفاده می‌کنند. Review Library گروه‌ها را با `remember` memoize و activity rowها را با key پایدار نگه می‌دارد؛ کنترل‌ها در ارتفاع/عرض قابل انعطاف‌اند. Learning Progress قاب و گوشه‌های همسان و stable keys دارد.
- Compose memoization و keys در Home/Curriculum/Pilot/Review/Progress اعمال شد. مسیر Tap و منطق پاسخ تغییر نکرد.
- سه تست Compose جدید اضافه شد: `tactilePrimaryButtonIsReadableAndTapAccessibleAt360RtlFontScaleWithReduceMotion`، `pilotBottomFeedbackPanelStaysReadableAt360RtlFontScaleWithReduceMotion` و `windingGardenPathKeepsCircularNodesAccessibleInRtlWithReduceMotion`. هر test دقیقاً یک `setContent` دارد؛ پیکربندی RTL، 360dp، Font Scale 1.5 و Reduce Motion است.
- گیت تاریخی مرحلهٔ قبلی: Run #102 روی `6c7e7fcc`، Contracts/Android/Build/Lint/Emulator همگی PASS؛ Emulator دقیقاً `46/46`.
- CI کد جدید: Contracts Run #110 PASS؛ Android Run #110 روی `6ae717c` هنگام ثبت این changelog در حال اجرا بود. نتیجهٔ کامل هنوز اعلام نشده است.
- هیچ تغییر شکستنده‌ای در ActivityAnswerEvaluator، ActivityRendererRegistry، contracts یا Room v5؛ هیچ Streak/Lives/Currency/Store/Loot Box/Leaderboard اضافه نشده است.

## Sprint بصری — گام ۳: تعمیم تجربهٔ باغچه به Rendererها و صفحات World 1 — 2026-11-30

- Arithmetic: تغییر اندازهٔ نرم گروه‌ها/سینی، رنگ مجزای گروه اول و دوم و شمارندهٔ فارسی؛ Tap و Undo حفظ شدند.
- Number Path: خانه‌های مسیر به سنگ‌فرش‌های باغچه‌ای تبدیل شدند؛ ردپای مسیر تا عدد انتخابی روشن و نشانگر کاراکتر روی سنگ منتخب ظاهر می‌شود.
- Pairing: اتصال دیداری جفت‌ها با خط رابط و نشان مرکزی، semantics فارسی و بازخورد Spring.
- Pattern: برجسته‌سازی واحد تکرار، هالهٔ نرم جای خالی و Spring گزینهٔ منتخب.
- Data Sorting: آیتم‌های انتخاب‌شده و سبد مقصد هنگام دسته‌بندی واکنش دیداری دارند.
- Geometry: ضلع انتخابی پررنگ‌تر و گوشه با هاله روی Canvas مشخص می‌شود.
- Story Choice: نمادهای بزرگ‌تر و رنگ‌بندی‌شده، قاب‌بندی منسجم و متن کمکی کوتاه.
- Home: قاب مشترک تصاویر جهان/مرحله با گوشه‌های گرد، حاشیه و سایه.
- Curriculum Map: مسیر عمودی ماجراجویی World 1 با گره‌های تکمیل‌شده، فعال و قفل‌شده و شکوفایی باغچه.
- Lesson Intro/Complete/Completion: اتصال AnimatedMascotView و WorldStageProgressBar به Stage/Activity واقعی درس.
- چهار تست Compose برای مسیر عددی، جفت‌سازی، الگو و مسیر Curriculum در LocalReduceMotion=true اضافه شد؛ هر تست دقیقاً یک setContent دارد.
- گیت پایه: Run #97 روی 610b20b با Contracts PASS و Emulator برابر 42/42 PASS.
- CI گام ۳ روی HEAD کد 5b0585d باید پیش از اعلام نهایی PASS بررسی شود.

## Sprint بصری — گام ۲: Counting Core در Pilot تولیدی — 2026-11-30

- تغییرات مستقیماً روی `main` اعمال شدند؛ مسیر مرجع `PilotActivityScreen` + `ActivityPromptRenderer` + `ui/activities/CountingActivityRenderers.kt` و Pilot Pack اجرایی است.
- **a1 / Tap-to-Count:** مهره‌ها با `TactileMathToken`، رنگ/سایه/درخشش و Spring Bounce پس از لمس نمایش داده می‌شوند. شمارهٔ ترتیب لمس با رقم فارسی روی مهره می‌آید و `CountProgressTray` هم‌زمان پیشرفت هر شیء را در سینی شمارش نشان می‌دهد.
- **a2 / 5 leaves:** چیدمان پنج برگ در بوم باغچه با بردار برگ لایه‌دار و سایهٔ گیاهی ارائه شد. لمس برگ فقط حالت بررسی/برجسته‌سازی را عوض می‌کند و پاسخ عددی را مصرف نمی‌کند.
- **a3 / Subitizing:** سه مهره در خوشهٔ دیداری خلوت و پرکنتراست قرار گرفتند؛ کارت‌های انتخاب عدد فارسی با ارتفاع 60dp حفظ شدند.
- **a4 / Five Frame:** قاب پنج‌خانه با پوستهٔ چوبی ملایم، مرزبندی مستقل و شمار خانه‌های پر ساخته شد؛ در حالت معمول پرشدن پله‌ای است و در Reduce Motion مقدار نهایی مستقیم و خوانا نمایش داده می‌شود.
- **a5 / Transfer:** پنج برگ به‌عنوان شیء متفاوت از مهره‌های a1 نمایش داده می‌شوند؛ Tap-to-Count، شماره‌گذاری فارسی و سینی شمارش مشترک حفظ شده‌اند.
- **Pilot/Mascot:** در فعالیت‌های اصلی شمارش، مسکات در حالت عادی حضور دارد؛ لمس/پیشرفت `point`، راهنما `hint`، خطا `surprise` با Gentle Shake غیرتنبیهی، پاسخ درست `success` و پایان انتقال a5 `celebrate` را فعال می‌کند. Progress هفت‌مرحله‌ای در مسیر تولیدی حفظ شده است.
- تعامل Drag اضافه نشده و Tap همیشه کافی است. گزینه‌های عددی >=56dp، Tokenها >=48dp، برگ‌های باغچه >=56dp؛ semantics فارسی و RTL حفظ شده‌اند.
- چهار تست Compose افزوده شد: `countingSequenceShowsPersianTapOrderAndProgressForBeadsAndLeavesWithReduceMotion`، `fiveFrameFillsImmediatelyWithReduceMotionAndKeepsNumberChoiceTappable`، `subitizingClusterUsesLargePersianNumberChoicesOnProductionPromptPath` و `gardenLeafInspectionDoesNotConsumeAnswerAndNumberChoiceStillSubmits`.
- Validator Android foundation اکنون کامپوننت‌های جدید و Motion policy را بررسی می‌کند.
- هیچ تغییر شکستنده‌ای در `ActivityAnswerEvaluator`، `ActivityRendererRegistry`، `contracts/`، مدل پاسخ یا Room v5 ایجاد نشد.
- Run #95 روی Commit `a3a0590`: Contracts PASS؛ Android Job شامل JUnit، Lint، کامپایل AndroidTest، Debug و unsigned Release APK، هر دو SHA-256، Artifact و KSP Room schema registration همگی PASS شدند. Room/Compose/Accessibility Emulator instrumentation در زمان ثبت هنوز در حال اجرا بود.

## Sprint بصری — گام ۱: Motion، Reduce Motion و کامپوننت‌های مشترک Pilot — 2026-11-30

- مرجع پیاده‌سازی تولیدی صریحاً Pilot باقی ماند: `PilotActivityScreen`، Rendererهای `ui/activities/` و `pilot_pack_01.sample.json`. پیش‌نمایش هفت‌مرحله‌ای مستقل فقط از مسیر اختصاصی خودش قابل‌دسترسی است.
- مسیر دکمهٔ Preview در Home به `COUNTING_VERTICAL_SLICE` اصلاح شد و `scripts/validate_native_counting_preview.py` مقصد واقعی Navigation و تطابق Asset Manifest فعالیت انتقال با اشیای Prompt را بررسی می‌کند.
- Asset Manifest فعالیت `g1-counting-001-a5` با `leaf.token` و Alt فارسی «برگ کوچک سبز» هماهنگ شد.
- `ui/theme/MathAdventureMotion.kt` اضافه شد: `LocalReduceMotion` از `Settings.Global.ANIMATOR_DURATION_SCALE` تغذیه می‌شود؛ مقدار صفر حرکت را کاهش می‌دهد. برنامه فقط این Setting را می‌خواند و آن را تغییر نمی‌دهد.
- `ui/components/PlayfulLearningComponents.kt` اضافه شد: `AnimatedMascotView` با شش ژست موجود، `TactileMathToken` با Touch Target حداقل ۴۸dp و semantics فارسی، و `WorldStageProgressBar` هفت‌مرحله‌ای.
- کامپوننت‌های جدید در Home و مسیر واقعی Pilot استفاده شدند؛ Token شمارش و Token گروه‌های ترکیب، Mascot راهنما/بازخورد و Progress درس از زیرساخت مشترک بهره می‌گیرند. بازخورد نادرست فقط یک تکان بسیار ملایم و غیرتنبیهی دارد.
- انتقال‌های رنگ/اندازه در Number Path، Pattern، Story Choice، نقشه و Progress به سیاست مشترک Motion متصل شدند؛ حرکت نفس‌کشیدن/Pulse مسکات در Reduce Motion کاملاً متوقف می‌شود.
- تست JVM برای policy صفر/غیرصفر Animator Scale و دو تست Compose/Instrumentation برای Touch Target، برچسب فارسی و توضیح دسترس‌پذیر Mascot اضافه شدند.
- `ActivityAnswerEvaluator`، قرارداد پاسخ، شناسه‌های Activity، Room v5 و Migrationها تغییر نکردند.
- Contracts روی `ce4126a` PASS است؛ اجرای Android Run 46425704610 هنگام ثبت Changelog هنوز در جریان بود. نتیجهٔ نهایی Build/Emulator و تعداد تست‌های جدید باید از همان اجرای CI تأیید شود.

## Phase 5 — Release hardening and CI verification — 2026-11-30

- Release build با R8 minification و resource shrinking فعال شد؛ قواعد Room/annotations در `android/app/proguard-rules.pro` ثبت شدند.
- Android CI اکنون Lint برای Debug/Release، کامپایل AndroidTest، ساخت Debug و unsigned Release، checksum هر دو APK و آپلود Artifact را اجرا می‌کند.
- روی commit `735c731139992547b039e8325a3540b326b8402c`، Contracts و تمام jobهای Android PASS شدند؛ AndroidJUnitRunner روی Emulator نیز **36/36 تست** را PASS کرد. Artifactهای Debug و unsigned Release همراه checksum آپلود شدند.
- README با API واقعی Emulator در CI (API 30 / default / x86_64) همگام شد.
- اسکریپت instrumentation خروجی `OK (0 tests)` را رد می‌کند و exit code واقعی نصب APK را از pipeline ثبت می‌کند.
- GitHub Actions به نسخه‌های دارای Node 24 ارتقا یافت تا هشدار منسوخ‌شدن Node 20 رفع شود.

## Phase 4 — Accessibility, Persian student UX and text reduction — 2026-11-30

- آخرین Commit کد/UI مستقیم روی `main`: `b888ca118ba5c13700ed58d52b858100bed0e78e`؛ Branch/PR ساخته نشد.
- assertion رجیستری از شمار ثابت ۱۰ به مجموعهٔ دقیق ۱۳ Renderer تغییر کرد.
- برچسب‌های فارسی TalkBack برای کنترل‌های شمارش، افزایش/کاهش، مهره‌ها، وضعیت انتخاب، نقطه‌های هندسی و گزینه‌ها؛ شناسه‌های داخلی انگلیسی دیگر خوانده نمی‌شوند.
- اهداف تعاملی کودک حداقل ۴۸dp و CTA اصلی حداقل ۵۶dp؛ ارتفاع ثابت صفحات کلیدی به min-height یا scroll تبدیل شد.
- Pilot sample: متن دستورها، hintها و feedbackها کوتاه شد؛ ۷ درس، ۴۱ فعالیت و ۴۹ Stage حفظ شدند. ۴۰۱ فیلد بررسی، حداکثر ۶۷ نویسه و رقم ASCII صفر؛ validator حد ۸۰ نویسه/ارقام فارسی/coverage را enforce می‌کند.
- Instrumentation برای برچسب فارسی، RTL، عرض ۳۶۰dp و Font Scale=۱٫۵ و CTA ۵۶dp اضافه شد؛ JUnit نیز helperهای دسترس‌پذیری را پوشش می‌دهد.
- در Run `46352122365`، Android job شامل JUnit، Lint و Debug/Release Build موفق شد؛ job Emulator برای اجرای نهایی تست‌های دستگاه در حال اجرا بود. تأیید accessibility runtime به PASS شدن همین job وابسته است.

## Phase 3 architecture refactor and Room snapshot — 2026-11-29
- Room/KSP schema snapshot واقعی نسخهٔ ۵ در `android/app/schemas/com.mathadventure.app.data.local.MathAdventureDatabase/5.json` تولید و در `main` ثبت شد؛ نسخهٔ دیتابیس و ساختار schema تغییر نکرد. Snapshotهای تاریخی v1-v4 در Git history baseline موجود نبودند و به‌صورت ساختگی بازسازی نشدند.
- ۱۰ فایل legacy `*Checks.kt` حذف و سناریوهای آن‌ها به JUnit منتقل شد؛ اکنون ۱۹ فایل استاندارد JUnit با ۳۸ متد `@Test` وجود دارد. `test-domain.sh` از Gradle `:app:testDebugUnitTest` استفاده می‌کند.
- `MathAdventureApp.kt` به wrapper و navigation/screens مسئولیت‌محور تفکیک شد؛ `DomainActivityRenderers.kt` به ۸ Renderer تخصصی منتقل شد؛ Preview شمارش به Screen/Stages/Boards تقسیم شد.
- Answer/Prompt validation از `ActivityContentValidator` جدا شد. `PilotAppUiState`، Draft models، Room/JSON mappers و Evidence mapper از ViewModel/Repository استخراج شدند.
- cache حافظه‌ای برای Pilot Pack و Skill Graph و memoization برای Learning Trail صفحهٔ Home افزوده شد؛ فراخوانی اولیهٔ محتوای JSON در IO حفظ شد.
- CI روی commit کد: Contracts PASS؛ Android JUnit/Build/APK PASS؛ Room Emulator **35/35 PASS**. اجرای نهایی هر دو Workflow روی HEAD دارای Snapshot و مستندات در حال تکرار است.
- باقی‌ماندهٔ معماری: `PilotSessionViewModel` و `PilotProgressRepository` هنوز نیازمند استخراج Coordinator/UseCaseهای بیشترند؛ ممیزی جامع Compose Stability نیز در Backlog است. هیچ Phase 4 implementation در این تغییر آغاز نشد.


## Android toolchain and code audit — 2026-11-28
- AGP از 9.6.0 غیرقابل‌resolve به نسخهٔ پایدار 9.3.3 تغییر کرد؛ Gradle روی 9.7.0، Kotlin روی 2.4.20، KSP روی 2.3.14، JDK CI روی 17، compileSdk روی 37، targetSdk روی 36 و Build Tools روی 36.0.0 همگام شد.
- هر دو launcher سفارشی Linux/Windows و gradle-wrapper.properties با Gradle 9.7.0 و checksum رسمی همگام شدند؛ static validation حفظ مجوز 100755 و پین‌های ویندوز را نیز کنترل می‌کند.
- Android CI صریحاً testDebugUnitTest، compileDebugAndroidTestKotlin و assembleDebug را اجرا می‌کند؛ Room instrumentation پس از موفقیت job پایه روی Emulator API 36 اجرا می‌شود.
- باگ‌های تأییدشده در ActivityInteractionStateMachine، pause/resume بین Compose و ViewModel، binding بستهٔ محتوا در advance()، importهای Compose و argument اجباری Completion screen اصلاح شدند. تست‌های رگرسیون به‌روزرسانی شدند.
- وضعیت تست و نتیجهٔ نهایی GitHub Actions در فایل‌های زندهٔ docs/status/ پس از تکمیل CI ثبت می‌شود؛ هیچ God File شکسته نشده و refactor ساختاری Phase 3 آغاز نشده است.

## Repository maintenance — 2026-11-28
- بازآرایی مستندات شماره‌گذاری‌شده به docs/product/، docs/design/، docs/architecture/، docs/curriculum/ و docs/status/؛ ریشه به هشت فایل پایه محدود شد.
- فایل‌های گزارش/manifest/PR/handoff قدیمی و آرشیوهای منسوخ حذف شدند؛ اسناد مفید Grade 2 و گزارش‌های Native Compose به محل‌های مرجع منتقل شدند.
- سه سند زندهٔ وضعیت جایگزین نسخه‌های پراکنده شدند؛ دو schema فعال در contracts/ حفظ شد و Pilot Pack به یک asset مرجع در Android runtime محدود شد.
- مسیر validatorها و workflow قراردادها به ساختار جدید منتقل شد؛ CI قراردادها با ۱۴ مرحله روی main موفق است.
- Android CI برای SDK Platform 37.0، Wrapper JAR رسمی و مجوز اجرایی Gradle Wrapper اصلاح شد. Build اکنون تا resolve کردن AGP پیش می‌رود، اما نسخهٔ پین‌شدهٔ 9.6.0 در محیط CI resolve نشده؛ APK تولید نشده است.
- ۸۲ فایل زیر android/app/src/ بدون تغییر باقی ماندند.

## v0.37.0 — Stage-canonical Activity Flow & Focused Activity Canvas
- ادامه مستقیم از ZIP کامل نسخهٔ 0.36.0؛ دامنهٔ جهان اول، ۷ درس، ۴۱ Activity، ۱۸ Skill ID، ۱۰ Renderer و Room v5 حفظ شد.
- ترتیب اجرای Activityها دیگر از ترتیب آرایهٔ خام JSON تبعیت نمی‌کند؛ `LessonActivityOrdering` فعالیت‌ها را با ترتیب هفت Stage مرجع MA-02 و ترتیب شناسه‌ها در `stageMap.activityIds` مرتب می‌کند.
- ترتیب `LessonContent.activityIds` و `PilotContentPack.activities` یکسان و canonical شد؛ بنابراین انتخاب درس، جلسهٔ سراسری، نوار پیشرفت، resume و trail از یک ترتیب واحد استفاده می‌کنند.
- قرارداد اعتبارسنجی سخت‌گیرانه‌تر شد: هر Activity باید دقیقاً یک‌بار در `stageMap` پوشش داده شود، `stageId` آن با Stage مالک تطبیق داشته باشد و فهرست Activityهای درس دقیقاً از توالی StageMap پیروی کند.
- تست واحد `LessonActivityOrderingTest` برای مرتب‌سازی، پوشش ناقص و Stage ناهماهنگ اضافه شد؛ تست Android asset integration نیز ترتیب تمام ۷ درس را کنترل می‌کند.
- صحنهٔ بزرگ داستانی از بوم Activity حذف شد تا با محرک‌های اختصاصی سؤال تداخل نکند؛ Sceneها در Lesson Intro و Story Card باقی مانده‌اند. نمایشگرهای تعاملی اختصاصی و دارایی‌های موضوعی تغییر نکردند.
- محتوای اجرایی به `world-1-0.37.0-draft-001` ارتقا یافت و Android `versionName=0.37.0` / `versionCode=37` شد. سابقهٔ v0.36 در Room پاک نشده است؛ اما به‌علت تغییر ترتیب مبتنی بر Stage، جلسهٔ فعال قدیمی به‌صورت خودکار در release تازه resume نمی‌شود و سابقهٔ آن زیر release قبلی باقی می‌ماند.
- تست جدید `scripts/test_stage_activity_order.py` به workflow قراردادها اضافه شد.
- وضعیت بازبینی آموزشی همچنان Draft است؛ هیچ ادعای تأیید آموزگار/انتشار نهایی ایجاد نشده است.
- Build بومی Android هنوز باید جداگانه اجرا شود؛ تا زمان اجرای Gradle/Compose/Instrumentation روی محیط Android SDK، هیچ APK یا Native Runtime موفق ادعا نمی‌شود.

## v0.36.0 — Visual-first & Low-text UX for Grade 1
- ادامه مستقیم از ZIP معتبر v0.35.0؛ ۷ درس، ۴۱ Activity، ۱۸ Skill ID، ۱۰ خانواده Renderer، ۴۹ Stage و Room v5 حفظ شدند.
- صفحه ورود درس با یک صحنه تصویری اختصاصی، دعوت کوتاه، روایت بازشونده/صوت اختیاری و CTA اصلی «شروع بازی!» بازطراحی شد. کارت هدف طولانی، شمار فعالیت‌ها و فهرست هفت مرحله با متن‌های فنی از نمای کودک حذف شدند.
- هفت تصویر داستانی اختصاصی برای شمارش، الگو، مقایسه، مسیر عدد، قاب پنج‌خانه، شکل/داده و ترکیب/برداشتن، به‌علاوه تصویر جشن/جایگزین، به شکل WebP 512×512 به منابع Android اضافه شدند.
- مراحل `hands_on` و `visual_representation` تصویر صحنهٔ درس را پیش از تخته تعامل نمایش می‌دهند. دستور نمایشی در این مراحل به cueهای کوتاه دیداری تبدیل شده و متن کامل در TTS/semantics حفظ شده است.
- Story/Narrative به حالت بسته پیش‌فرض منتقل شد؛ کنترل صوتی compact آیکونی و دارای contentDescription شد.
- Journey progress به نشانگرهای کوچک تصویری تبدیل شد؛ وضعیت بدون امتیاز Story/Evidence و Stage بدون Activity مستقل در semantics باقی ماند.
- اطلاعات فنی Evidence/Skill ID از صفحه کودک حذف شد؛ ذخیره Evidence و منطق ارزیابی تغییری نکرد.
- بازخورد خطا و راهنمای تطبیقی مراحل اولیه کوتاه/دیداری شدند؛ جزئیات پیام و Strategy با اقدام «راهنما» باز می‌شود. نمایش موفقیت نیز جمع‌وجور است.
- `scripts/validate_student_text_density.py`، ثبت دارایی‌ها، مستند اصول کاهش متن و Prototype مستقل v0.36 همراه تست Playwright و چهار اسکرین‌شات اضافه شد.
- PASS: قراردادها، Curriculum، Stage Maps/Content، Text Density، Android Foundation static، SQLite، Visual Assets، Android Doctor (5/5)، Domain/Interaction و سه Browser Prototype.
- Android Build همچنان BLOCKED: JDK 21 و Gradle checksum PASS؛ Wrapper JAR و Android SDK env موجود نیستند. Android compile/APK/Compose/Room instrumentation/Runtime اجرا نشده است.
- تمام ۴۹ stage content و هشت تصویر مرحله‌ای نیازمند بازبینی آموزگارند. Browser Preview معادل تأیید Native Runtime یا آزمون کودک نیست.

## v0.35.0 — Stage UX Refresh: Focus, Guidance & Playful Interaction
- ادامه مستقیم از ZIP معتبر v0.34.0؛ دامنه جهان اول، ۷ درس، ۴۱ Activity، ۱۸ Skill ID، ۱۰ Renderer و Room v5 بدون حذف قابلیت قبلی حفظ شد.
- نوار پیشرفت فعالیت و نوار هفت‌مرحله‌ای در یک Journey strip ادغام شد؛ نشانگرهای عددی/تکمیل‌شده، عنوان گام فعلی و شمار فعالیت در همان بلوک نمایش داده می‌شوند و وضعیت Story/Evidence/مرحله بدون Activity مستقل صریح باقی مانده است.
- کارت داستان در صفحه Activity به حالت خلاصه درآمد؛ روایت کامل و راهنمایی مرحله با لمس باز می‌شوند. صفحه معرفی درس نیز از تکرار روایت/Prompt تمام مراحل پرهیز می‌کند و مسیر هفت‌مرحله‌ای را فشرده‌تر نشان می‌دهد.
- راهنمای قطب‌نما به کارت کوتاه‌تر با تصویر کوچک‌تر تبدیل شد؛ کنترل صوتی TTS در حالت فشرده کنار تجربه قرار می‌گیرد و کنترل روشن/خاموش و پیام نبود موتور فارسی حفظ شده است.
- گزینه‌های الگو کارت‌های دیداری و دسترس‌پذیر با آیکون شکل‌های ساده یا شماره گزینه دارند؛ شناسهٔ پاسخ داخلی/ارزیاب تغییری نکرد. گزینه‌های عددی تا سه پاسخ، عرض برابر و ارتفاع ۶۰dp دارند.
- شمارش یک‌به‌یک پس از هر لمس، شمارهٔ ترتیب انتخاب را روی همان شیء نشان می‌دهد؛ ترتیب انتخاب همچنان آزاد و بدون اجبار ترتیبی است. رنگ/حاشیهٔ انتخاب با انیمیشن ملایم تغییر می‌کند.
- فاصله‌گذاری عمودی Prompt کاهش یافت و نوار اقدام ثابت پایین صفحه برای ادامه/راهنما/تلاش دوباره حفظ شد.
- پیش‌نمایش مستقل `stage_ux_refresh_v0.35.html` و تست Playwright تازه اضافه شد؛ رفتار داستان بازشونده، شمارش نامرتب، Undo، دروازه پاسخ، بازخورد اصلاحی، انتخاب دیداری و عرض‌های 320/360/375/390/411px بررسی شدند.
- تست‌های Contract، Curriculum، Stage Content، Android Foundation static، SQLite، Assets، Android Doctor (5/5)، Domain/Interaction Engines و دو Prototype browser test PASS شدند.
- محدودیت Build بدون تغییر: JDK 21 و checksum pin Gradle PASS؛ Wrapper JAR رسمی و Android SDK Platform 37 در محیط در دسترس نیستند. Android Compile/Build/Instrumentation/Runtime اجرا نشده و APK تولید نشده است.
- محتوای ۴۹ Stage و فعالیت‌ها همچنان Draft نیازمند بازبینی آموزگار است؛ UI/UX preview و Host browser test به معنی Compose Runtime، TalkBack یا آزمون با کودک نیست.


## v0.34.0 — Complete World 1 Activity-backed Stage Map
- ادامهٔ مستقیم ZIP نسخهٔ 0.33.0؛ ۷ درس، ۱۸ Skill ID، ۱۰ خانواده Renderer و Room v5 حفظ شدند؛ ۱۴ Activity اضافه شد و هیچ Activity قبلی حذف نشد.
- تعداد Activityها از ۲۷ به ۴۱ رسید. هر ۳۵ جایگاه فعالیت‌محور (۵ نوع Stage در هر یک از ۷ درس) اکنون به یک یا چند Activity ثبت‌شده وصل است.
- هفت Story Context و هفت Learning Evidence به‌صورت Milestoneهای بدون امتیاز نگه داشته شدند؛ هیچ Attempt یا Mastery مصنوعی تولید نمی‌شود.
- ۴ فعالیت الگو و چند فعالیت جدید شمارش/مقایسه/همسایه عددی/ترکیب، Stageهای قبلاً بدون Task را پوشش می‌دهند؛ برای جزئیات، گزارش `WORLD_1_STAGE_ACTIVITY_EXPANSION_V0.34_FA.md` را ببینید.
- `ContinuePattern` اکنون `questionFa` و `answerLabels` اختیاری را از Pilot Pack می‌خواند و در UI برچسب‌های فارسی انتخاب‌ها را نشان می‌دهد. `StoryChoice` نمادهای =، ≠، + و − را برای گزینه‌های متناظر نمایش می‌دهد.
- دو تست Compose برای متن فارسی واحد تکرار و گزینه‌های نماد برابری/نابرابری افزوده شد؛ سورس تست موجود است اما به دلیل نبود Wrapper JAR/SDK اجرا نشده است.
- سه Pilot Pack و دو Activity Schema همگام شدند؛ شمارش Pilot Activity در Curriculum Map، ماتریس تکمیل Stage و ماتریس ردیابی ۱۸ مهارت با ۴۱ Activity آشتی داده شد. Trace مقایسهٔ برابری به Section 2 / صفحات 8–14 همگام شد.
- اعتبارسنجی قراردادها، ۴۹ Stage/۴۱ Activity/۳۵ پیوند، نگاشت Curriculum، Stage Content، Android Foundation static، SQLite، Assets، Android Doctor، Domain و نمونه Prototype شمارش PASS شدند.
- Build preflight: ۲ PASS / ۲ FAIL؛ Wrapper JAR رسمی و متغیر Android SDK در محیط موجود نیستند. Build/Runtime/Compose instrumentation/Room instrumentation اجرا نشده و APK تولید نشده است.
- تمام ۴۹ Stage همچنان Draft و نیازمند بازبینی آموزگار هستند؛ چرخه `CNT-006 ↔ NUM-008` برای بازبینی تخصصی حفظ شد.

## v0.33.0 — Persistent Lesson-stage Milestones + Reflection UX
- ادامه مستقیم v0.32.0؛ ۷ درس، ۲۷ فعالیت، ۱۸ مهارت، ۱۰ Renderer و Room v5 حفظ شد.
- مرحله Story Context در صفحه معرفی درس به‌صورت کارت روایت/صوت/Prompt نمایش داده می‌شود؛ انتخاب «من آماده‌ام؛ شروع کنیم» پس از ساخت Session به‌عنوان `acknowledged` ثبت می‌شود.
- مرحله Learning Evidence در پایان درس Prompt تأمل و خلاصه شواهد واقعی تلاش‌ها را نشان می‌دهد؛ انتخاب «شواهد را دیدم» به‌عنوان `reviewed` ثبت می‌شود.
- دو Milestone در جدول session-scoped `activity_drafts` با شناسه مصنوعی namespace‌شده ذخیره می‌شوند؛ هیچ Attempt یا Mastery مصنوعی ایجاد نمی‌شود و Room Schema/Migration تغییر نکرده است.
- تست Instrumentation جدید برای ماندگاری Milestone پس از بازگشایی DB اضافه شد؛ اجرای آن به علت نبود Android SDK/Wrapper ممکن نبود و NOT RUN باقی ماند.
- تست‌های Host/Domain/Contract/Curriculum/Stage/SQLite/Assets اجرا شدند؛ Android Build/Runtime همچنان BLOCKED و APK تولید نشده است.
- ۱۴ جایگاه فاقد Activity مستقل همچنان باز هستند؛ محتوای ۴۹ مرحله Draft و نیازمند تأیید آموزگار است.

## v0.32.0 — World 1 Seven-stage Content Authoring + Stage-aware UX
- ادامه مستقیم v0.31.0؛ ۷ درس، ۲۷ فعالیت، ۱۸ مهارت و Room v5 حفظ شد.
- برای هر ۴۹ جایگاه Stage محتوای فارسی اختصاصی: Hook، روایت، Prompt کودک، Hint درخواستی، بازخورد موفقیت/اصلاح، سوءبرداشت، Pedagogy، Interaction، Evidence، صوت و Accessibility.
- سناریوهای درس‌محور: باغچه شمارش، مسیر الگو، دو سبد، پلکان عددی، کارگاه مقدار پنج، نقشه شکل‌ها/داده و شاخه پرنده‌ها.
- Stage content در مدل Kotlin و PilotContentRepository بارگذاری می‌شود؛ Lesson Intro محتوای هر هفت مرحله را نشان می‌دهد؛ Activity UI کارت روایت/صوت/Hint مرحله‌ای دارد؛ بازخورد ماسکات از متن مرحله استفاده می‌کند؛ Lesson Complete روایت Evidence را نشان می‌دهد.
- Pilot Pack سه‌نسخه‌ای همگام و Content Release به `world-1-0.32.0-draft-001` تغییر کرد.
- همه محتواها Draft و نیازمند بازبینی آموزگار؛ ۱۴ Stage بدون Activity مستقل همچنان صریحاً باز هستند.
- Room v5، Schema، Migration و Mastery Policy بدون تغییر.
- Domain/Content/Contract/Curriculum/SQLite/Assets/Prototype/Static tests PASS؛ Android Build/Runtime همچنان BLOCKED و APK تولید نشده.

## v0.31.0 — World 1 Stage Traceability + Multi-item Data Sorting
- ادامه مستقیم ZIP v0.30.0 با SHA-256 تأییدشده.
- Content Release به `world-1-0.31.0-draft-001` منتقل شد؛ Room v5 و Schema حفظ شد.
- `category_sort` چندشیئی، انتقال مجدد بین دسته‌ها، Undo/Reset، event trace، Domain evaluator و Draft compact v2 با Undo history.
- State Machine تعامل به ViewModel متصل شد؛ پاسخ صحیح پس از ثبت به Completed می‌رسد و Hint/Retry/Pause/Reset مدیریت می‌شوند.
- Stage map دقیق ۴۹ جایگاه با activity/skill/evidence/sourceTrace/runtime status؛ ۱۴ Stage همچنان فاقد Task مستقل هستند و صریحاً ثبت شده‌اند.
- فعالیت واحد تکرار به Stage انتقال یادگیری منتقل شد و به‌اشتباه Evidence نامیده نمی‌شود.
- Evidence summary در صفحه تکمیل درس، Compose test دسته‌بندی چندشیئی و Room instrumentation بازیابی Draft اضافه شد.
- قراردادها و traceability matrix به‌روز شد.
- Domain/Contract/Static/Local SQLite/Assets tests PASS؛ Android Build و Runtime به‌علت Wrapper JAR، SDK و DNS مسدود و NOT RUN.

## v0.30.0 — World 1 Interaction Completion + Android Build Readiness
- Multi-family interactive engines, Room v5 draft persistence, interaction status, official wrapper bootstrap and Android CI setup.
- Android Build/Runtime remained blocked by missing Wrapper JAR and SDK.

 
## 0.38 Draft — guided numeral tracing prototype

- Added a typed `trace_number` prompt/answer contract for Persian numerals ۱ and ۲, a touch-first Compose tracing board, undo/reset, bounded geometric path evaluation, and response/draft persistence.
- Added two Section 7 Candidate Activities only; Runtime v0.37 and the Room v5 schema remain unchanged.
- The guide paths are app-authored prototypes awaiting educator approval. The evaluator is a bounded guided-path matcher, not OCR or freehand handwriting recognition.
- Added unit/Compose tests and a Contracts validator. CI/build execution on the resulting commit must still be verified.

## اصلاح به‌روزرسانی وضعیت دسترس‌پذیر پنل بازخورد — 2026-12-04

- اجرای Android روی `d8ebaf1`، lint و ساخت APKهای Debug/Release را با موفقیت گذراند؛ در Emulator از ۹۶ تست، ۹۵ تست موفق و فقط `pilotBottomFeedbackPanelStaysReadableAt360RtlFontScaleWithReduceMotion` ناموفق بود.
- تست دست‌ورزی Story Choice (`storyChoiceRequiresMovingBothGroupsBeforeChoosingTheStoryModel`) در همان اجرای Emulator موفق شد.
- وضعیت `stateDescription` اکنون پیش از ساخت semantics modifier در Composition محاسبه می‌شود تا به‌روزرسانی semantics همراه state قابل مشاهده باشد؛ تست Emulator باز و بسته شدن و حذف محتوای بازشده را کنترل می‌کند.
- این اصلاح تا اجرای موفق Emulator روی SHA جدید، تأیید نهایی محسوب نمی‌شود.
## پیگیری دوم کنترل «روش پیشنهادی» پس از Emulator — 2026-12-04

- اجرای Android روی `9ef4db0`: JUnit، Lint، کامپایل تست‌ها، ساخت APKهای Debug و minified Release، تولید SHA-256 و ثبت Room schema موفق شدند.
- اجرای Emulator روی همان SHA، ۹۵ از ۹۶ تست را گذراند؛ تنها شکست همان تست پنل بازخورد بود. لاگ نشان داد پس از فعال‌سازی، هم `stateDescription` و هم متن دکمه همچنان بسته مانده‌اند؛ بنابراین مسئله صرفاً تأخیر در semantics نبود.
- کنترل از `TextButton` به یک `Row` با یک `Modifier.clickable(role = Role.Button)` منتقل شد؛ نام و stateDescription در همان زیر‌درخت semantics قرار دارند و هیچ مسیر کلیک دوم تعریف نشده است.
- تست اکنون لمس واقعی صفحه و کنش accessibility را جداگانه اجرا می‌کند و تغییر متن و وضعیت باز/بسته را هر دو می‌سنجد. نتیجهٔ نهایی فقط پس از Emulator روی SHA جدید مشخص می‌شود.
## اصلاح دستور دست‌ورزی جفت‌سازی در درس مقایسه — 2026-12-04

- `g1-compare-sets-001-a1` به‌درستی به `PairingBoard` متصل است؛ گردش‌کار واقعی آن انتخاب مهره از گروه اول، انتخاب جفت متناظر از گروه دوم و سپس ثبت مقایسه است.
- دستور Activity و متن hands_on با این گردش‌کار دوگامی هم‌راستا شدند؛ هدف اصلی مقایسه از تمرین مکمل DataGrid/DAT-002 جدا شد.
- validator محتوای World 1 اکنون نوع PairingBoard، تعدادهای ۳/۳، پاسخ equal و گام‌های واقعی تعامل را کنترل می‌کند.
- فقط متن‌ها و کنترل محتوایی تغییر کرده‌اند؛ شناسه‌ها، Skillها، Answer Key، ترتیب ۴۱ Activity، Release و Room v5 ثابت‌اند.
## هم‌زبانی متن Stage با برچسب CTA جفت‌سازی — 2026-12-04

- Contracts روی `b7ffb34` به‌درستی تفاوت متن طبیعی «مقایسه را ثبت کن» با برچسب واقعی دکمه را آشکار کرد؛ متن تجربهٔ Stage اکنون صریحاً دکمهٔ «ثبت مقایسه» را نام می‌برد.
- هیچ تغییر دیگری در رفتار، داده، شناسه، Skill یا Progress انجام نشد.
## ریزاصلاح سقف متن و ورودی لمس در تست Emulator — 2026-12-04

- Contracts روی `38e8d1c` نشان داد سه متن جدید درس مقایسه از سقف ۸۰ نویسه عبور کرده‌اند؛ دستور، اصلاح ملایم و پرسش Stage کوتاه شدند و توالی واقعی تعامل حفظ شد.
- Android روی `60d4a03` نشان داد helper کوتاه `click()` در TouchInjection DSL این نسخه در دسترس نیست؛ تست اکنون لمس واقعی را با `down/up` روی مرکز هدف اجرا می‌کند و مرحلهٔ بستن همچنان کنش semantics را با `performClick()` می‌سنجد.
## روشن‌سازی هدف اصلی و تمرین‌های مکمل درس ساختن پنج — 2026-12-04

- هدف اصلی ساختن پنج با دو جزء از تمرین‌های مکمل ساخت مثلث و خواندن جدول در objective درس جدا شد.
- در hands_on و guided_practice، مراحل اصلی/مکمل و پرسش‌ها به‌صورت گام‌های شماره‌دار/متنی روشن شدند.
- هیچ Activity، Skill، Answer Key، interaction data، ترتیب ۴۱ فعالیت، Release یا Room schema تغییر نکرد.
## جداسازی Stage انتقال از بستهٔ مرور مستقل در طرح تفریق — 2026-12-04

- Stage `transfer` در StageMap پیشنهادی فقط یک Activity انتقال نزدیک برای SUB-001 دارد.
- Activityهای PAT/GEO/DAT از Stage انتقال خارج و در `independentReviewDeck` اختیاری، خارج از هفت Stage، ثبت شدند.
- Schema و تست قرارداد، عدم‌هم‌پوشانی Activityها، یکتایی پیوند، استقلال Skill evidence و اختیاری بودن مرورها را بررسی می‌کنند.
- فقط Design Draft و قرارداد آن تغییر کردند؛ Pack فعال، Releaseها، Activity IDs و Room v5 بدون تغییرند.
## رفع ابهام تکمیل همهٔ ردیف‌های چوب‌خط در shapes-data — 2026-12-04

- `DataGridBoard` برای ثبت به برابری همهٔ ردیف‌ها با تعداد اشیای هر دسته نیاز دارد؛ دستور a4 اکنون این شرط را صریح می‌گوید و پاسخ نهایی همچنان تعداد پرنده‌هاست.
- Stage guided_practice، Hint و Feedback ترتیب دو Activity مستقل را روشن می‌کنند: تکمیل چوب‌خط همهٔ ردیف‌ها، سپس دسته‌بندی برگ/پرنده/ابزار.
- validator، payload چوب‌خط و سه قلم دسته‌بندی را کنترل می‌کند؛ Activity ID، Skill، پاسخ، ترتیب canonical و Room بدون تغییرند.
## تقویت preflight و بازیابی Android Emulator روی TCG — 2026-12-04

- اجرای Emulator روی `65ee73c` پس از سه تلاش نتوانست APK را نصب کند؛ لاگ‌های system image خطاهای `Broken pipe`، آماده نبودن Settings Provider و null بودن StorageManager را نشان دادند. Android build و APKها موفق بودند، اما instrumentation آغاز نشد.
- اسکریپت اکنون پیش از نصب، علاوه بر Package Manager، پاسخ Settings Provider و Binder serviceهای Activity/Package/Mount را بررسی می‌کند.
- در شکست نصب، وضعیت serviceها و خطاهای اخیر system_server ثبت می‌شوند؛ اگر سرویس‌ها ناپایدار باشند، خود Emulator reboot و readiness دوباره کنترل می‌شود.
- منابع Emulator برای runnerهای TCG از یک هسته/۲GB به دو هسته/۳GB (heap ۷۶۸MB) افزایش یافت. assertion یا تعداد تست‌ها تغییر نکرد.
## StageMap پیشنهادی برای Candidate ساخت الگو — 2026-12-04

- نقشهٔ هفت‌مرحله‌ای `g1-pattern-001` برای Release بعد از ۰٫۳۸ اضافه شد؛ Activity ساخت قطعه‌ای جای `g1-pattern-001-a2` انتخاب‌محور را در Release هدف می‌گیرد.
- توالی آموزشی: ساخت برگ/ستاره، پیش‌بینی واحد سه‌شکلی، توصیف کلامی، تمرین هدایت‌شده و انتقال با ستاره/قلب.
- `tapOrderMatters` در schema به Boolean عمومی تبدیل شد و برای StageMap ساخت الگو true است؛ طرح‌های بدون ترتیب همچنان false می‌مانند.
- تست Candidate/StageMap، Schema، ترتیب و اتصال یکتای فعالیت‌ها، حذف a2 از Release هدف و حفظ جدایی Candidate از Pack فعال را بررسی می‌کند.
## اصلاح semantics کنترل راهنمای بازخورد — 2026-12-04

- ترتیب modifier کنترل «روش پیشنهادی» اصلاح شد تا stateDescription باز/بسته روی همان گره دارای click action قرار بگیرد؛ کنترل همچنان یک مسیر لمس و حداقل هدف ۴۸dp دارد.
- Contracts روی commit `a604470` PASS شد. Android workflow #47426542242 هنگام ثبت این تغییرات هنوز در حال اجرا بود؛ نتیجهٔ Emulator تا تکمیل workflow اعلام نمی‌شود.

## StageMapهای قابل‌اعتبارسنجی برای چهار یافتهٔ World 1 — 2026-12-05

- برای g1-number-build-001، مسیر اصلی NUM-003/NUM-007/TOOL-001 از کارت‌های مرور مستقل GEO/DAT جدا شد؛ Evidence پایانی فقط مهارت‌های اصلی/پشتیبان را جمع می‌کند.
- برای g1-compare-sets-001، CNT-005 هدف اصلی شد و DataGrid/DAT-002 به مرور اختیاری منتقل شد؛ بازنمایی دیداری به‌جای سنجش DAT، نمایش بدون Attempt از جفت‌های متناظر است.
- برای g1-combine-remove-001، StageMap به activityRoles و skillGrouping مجهز شد؛ سه Candidate تفریق در hands_on/guided_practice/transfer پیوند داده شدند و مرورهای PAT/GEO/DAT از Evidence اصلی جدا شدند.
- برای g1-shapes-data-001، ترتیب چوب‌خط و دسته‌بندی در guided practice صریح شد؛ هر Activity Attempt/Feedback مستقل دارد و DAT-002 انتقال داده جدا باقی می‌ماند.
- validate_lesson_stage_maps.py Pilot Pack، ACTIVITY_CANDIDATES_V0.1.json و STORY_MANIPULATION_CANDIDATE_V0.1.json را در یک کاتالوگ می‌خواند و یکتایی شناسه، Stage منبع، Skill نقش، Evidence اصلی و استقلال Review را کنترل می‌کند.
- تست StageMap تفریق به‌روزرسانی شد تا مهارت‌های مستقل Review را از Evidence اصلی جدا کند؛ این تغییر مانع برگشت ناخواستهٔ همان اختلاط مهارتی در قرارداد تست می‌شود.
- Contracts [Run #47515352643](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47515352643) روی defd16c **PASS**؛ Android job اصلی [Run #47515352634](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/47515352634) **PASS**؛ Room/Compose/Accessibility instrumentation در job جداگانه هنوز در حال اجراست.
- هیچ Candidate وارد Runtime نشد؛ ۴۱ Activity، ۴۹ Stage، v0.37، Progress و Room v5 حفظ شدند. تأیید منبع چاپ جاری و آموزگار همچنان باز است.

## گیت ترتیب فعالیت‌های مستقل و پوشش اجرایی دست‌ورزی — 2026-12-05

- Schema و Validator برای Stageهای `sequential_independent_data_tasks` الزام می‌کنند که sequence دقیقاً با Activity order برابر باشد و هر Activity Attempt مستقل داشته باشد؛ شرط به توالی‌های pattern تعمیم داده نمی‌شود.
- Unit Test مثبت/منفی برای ترتیب صحیح، ترتیب معکوس و ادغام Attemptها اضافه شد. Contracts روی e275d9b و 8e02db49 PASS شدند.
- Emulator run #47514032923 روی commit 65895591 با **97 tests PASS**؛ دو regression تست پنل بازخورد نیز در لاگ دیده می‌شوند.
- annotation جاافتادهٔ `@Test` برای `patternConstructionBoardBuildsOrderedSequenceWithUndoAndAccessibleSlots` اضافه شد تا تست ساخت مرتب، Undo و semantics جایگاه واقعاً اجرا شود. نتیجهٔ اجرای این تست روی SHA جدید هنوز pending است.
- هیچ Activity جدیدی به Pilot Pack فعال اضافه نشد؛ Runtime، Release v0.37 و Room v5 تغییر نکردند.
## تکمیل Skill/Activity mapping در StageMap الگو — 2026-12-05

- StageMap `g1-pattern-001` به schema 1.1 ارتقا یافت و برای تمام Activityهای Candidate/Runtime، `activityRoles` و `skillGrouping` صریح اضافه شد.
- Contracts #47516606304 روی 826cfdd5 PASS؛ Android main job #47516606308 PASS؛ Emulator job 145663869873 در حال اجرا برای تست PatternConstructionBoard است.

## 2026-12-08

### Added
- Initial World 3 Section 11 Drafts for equality/equality symbol and number 8 (5+3): 2 lessons, 9 Candidate Activities and 14 stages.
- Typed `equality_symbol` interaction, native Compose board, accessible Persian labels, exact-choice evaluation and dedicated regression tests.
- Independent World 3 Section 11 source-trace and Runtime-isolation validator, including a dedicated Contracts step.
- World 3 Sections 11–15 execution plan and printed-page source review.

### Preserved
- Active World 1 Pilot Pack / v0.37, Progress and Room v5 remain unchanged. No World 2 or World 3 Draft content is released.

### Updated World 3 Section 11
- Added a page-traced tally chart lesson using existing DataGridBoard: 4 Draft activities, 7 stages, DAT-001 + DAT-002.
- Number 8 lesson now records NUM-007 as a supporting composition/decomposition skill; Section11 map includes GEO-003 for the printed-page-77 ruler drawing task.
- Ruler drawing remains physical hands-on until an appropriate digital drawing renderer exists; no unrelated tap renderer is substituted.


### Added — World 3 Section 11 pattern review
- Added four Candidate Activities for the printed-page-75 stencil/repeating-pattern objective using existing `continue_pattern`, skill PAT-001; all remain Draft-only.

## 2026-12-09 — Section 15 independent printable drafts

### Added
- Added two original, browser-printable A4 HTML worksheets under `docs/curriculum/vertical_slices/world-3-section-15/printables/draft-independent/`: page 100 grouping with 17 equal counters and target-size comparison; page 101 ten-unit bundle recording with a separate remainder area and teacher observation checklist.
- Registered both files in the Section 15 asset manifest and documented their use in the asset/component plan and Section 15 README.

### Preserved
- Both worksheets are independent Draft prototypes, not reproductions of textbook pages and not approved instructional content. Official 1405 PDF visual matching and educator review remain release gates.
- No Android runtime, Pilot Pack, Activity, Attempt, Progress, Room v5, renderer or release content changed.

## 2026-12-09 — Section 15 page 102 neutral mat

### Added
- Added an independent print-ready A4 HTML worksheet for page 102 with two neutral A/B column slots, detachable Ten/Ones labels, an exact ten-unit model and the explicitly scoped example 10 = one ten + zero ones.
- Kept the label cards separate from the table positions so the teacher must verify column direction against the official 1405 PDF rather than infer left/right placement.
- Registered the worksheet in the Section 15 asset manifest and linked/documented it in the section README and asset/component plan.

### Preserved
- The worksheet is an independent Draft, not a reconstruction of the textbook page and not Approved/Released content. Source verification and educator review remain required.
- No Android runtime, Pilot Pack, Activity, Attempt, Progress, Room v5 or release content changed.

## 2026-12-09 — Section 15 page 103 independent practice drafts

### Added
- Added an independent ten-and-some worksheet with nine original models: one fixed ten-rod plus 1–9 loose ones, with numeral and number-word response lines (NUM-008 Candidate support).
- Added two independently generated 6×6 logic-grid exercises: a guided starter and a more challenging optional grid, with an explicit 1–6 / row / column / 2×3-region rule for these worksheets only.
- Added a separate teacher answer key. Both logic grids were generated and checked to have a unique solution; puzzle content is not copied from the textbook.
- Registered the three files in the asset manifest and linked them from the Section 15 README, asset/component plan and individual p103 lesson design specs.

### Preserved
- These are independent Draft worksheets, not reconstructions of the textbook page and not Approved/Released content. The secondary page guide is not treated as an official source; the accessible secondary PDF identified itself as a 1395 edition and was excluded from 1405 source verification.
- No Android runtime, Pilot Pack, Activity, Attempt, Progress, Room v5 or release content changed by the printables.
- Corrected the Compose regression test to rebuild the pair that its first repair control actually removes, instead of toggling a still-paired item.

## 2026-12-09 — Section 15 page 104 independent printable drafts

### Added
- Added three distinct independent A4 HTML worksheets: original repeating-border strips, an original half-mirror grid with a central axis, and approximate tree-height estimation with equal person-unit cutouts.
- Registered the three files in the Section 15 asset manifest and linked/documented them in the section README, asset/component plan and individual page-104 lesson design specs.
- Kept the three page-104 learning goals separate: repeating pattern, mirror symmetry and non-standard-unit height estimation.

### Preserved
- The printables use original content and are independent Draft practice material, not reproductions of the textbook page. The secondary page guide is referenced only to understand the page's broad learning targets; the official 1405 PDF and teacher-guide visual check remain release gates.
- Tree height is explicitly an approximation with non-standard person units; no exact measurement result is asserted.
- No Android runtime, Pilot Pack, Activity, Attempt, Progress, Room v5 or release content changed.

## 2026-12-09 — Section 15 page 105 independent ruler worksheet

### Added
- Added an independent print-ready worksheet with original equal-number dot groups for a triangle, square and rectangle. The child connects matching-number points with a physical ruler, then separately identifies each shape and records its sides and corners.
- Added a teacher observation checklist that keeps physical tool use, shape recognition and side/corner counting as separate evidence.
- Registered the worksheet in the Section 15 asset manifest and linked/documented it in the section README, asset/component plan and page-105 lesson design spec.

### Preserved
- The point locations and labels are independently authored and not copied from the textbook. Official 1405 PDF/teacher-guide verification remains open; the secondary page guide is not treated as an official source.
- The ruler remains a physical tool; no digital drag/tap simulation replaces its use.
- No Android runtime, Pilot Pack, Activity, Attempt, Progress, Room v5 or release content changed.

## 2026-12-09 — World 4 / Section 16 source review opened

### Added
- Added the Section 16 overview and page-level source review for printed pages 106–112, recording eight tentative content slices across pages 107–112 and leaving page 106 unassigned until direct PDF inspection.
- Added a Section 16 asset/component plan and an asset manifest.
- Added one original independent printable Draft for page-107-style practice: tally capture in two five-groups, a separate remainder-ones area and neutral A/B place-value slots. The teacher chooses a real set; no fixed textbook quantity or page layout is reconstructed.
- Linked the new Section 16 material from the curriculum index.

### Preserved
- Secondary source notes are treated as clues only; official C105 1405 PDF/teacher-guide visual review remains open. The reported discrepancy in secondary descriptions of page 107 is explicitly recorded.
- No Section 16 Activity, StageMap, Runtime renderer, Attempt or Progress has been created. Pilot Pack, Room v5 and active release remain unchanged.

## 2026-12-09 — Section 16 p108 independent number-line worksheet

### Added
- Added an original printable A4 number line from 0 to 19 with equal one-step intervals, teacher-spoken target number and qualitative observation checklist.
- Registered the p108 worksheet in the Section 16 asset manifest and linked/documented it in the section README, asset/component plan and curriculum index.
- Kept p108 number-line work separate from p107 tally-to-ten/ones grouping.

### Preserved
- The worksheet is an independent Draft practice tool, not a reconstruction of textbook page 108; it does not claim the book's exact number targets or layout.
- Official 1405 PDF/teacher-guide visual review and educator review remain release gates. No Activity, StageMap, Android Runtime, Pilot Pack, Attempt, Progress, Room v5 or release content changed.

## 2026-12-09 — Section 16 p109-A independent symmetry worksheet

### Added
- Added an independent 11-column × 10-row mirror-symmetry worksheet with five columns on each side of a central axis; a later geometry audit corrected the grid width to guarantee equal mirror positions.
- Registered the p109-A worksheet in the Section 16 asset manifest and linked/documented it in the section README, asset/component plan and curriculum index.
- Kept p109-A symmetry separate from p109-B “magic grid” (9×9).

### Preserved
- The symmetry design is original practice, not a reconstruction of textbook page 109. The 9×9 puzzle rule, regions, givens and answer key remain unimplemented until direct official PDF/teacher-guide verification; no assumed Sudoku rule is introduced.
- No Android runtime, Activity, StageMap, Attempt, Progress, Room v5, Pilot Pack or release content changed.

## 2026-12-09 — Section 16 independent printable drafts expanded

### Added
- p110: an independent “five on the shoulder” practice mat. Each addend is represented as a mental five plus 0–4 raised fingers; the two mental fives make ten and the raised fingers make the ones. The teacher selects pairs with sums 11–14; the worksheet does not copy a fixed textbook example.
- p111: a ruler-matching worksheet pairing 10–19 number cards with shuffled models of one ten-rod plus 0–9 loose ones. A physical ruler is required.
- p112-A: a clock-face numeral-order worksheet with 12 at the top and loose cards 1–11, plus a linear number line 1–12. It explicitly does not teach time-reading.
- p112-B: a separate non-standard-unit length worksheet; the partially covered final unit is counted. No centimetres or standard ruler measurement are introduced.
- Registered all new assets in the Section 16 manifest and linked/documented them in the section README, asset/component plan and curriculum index.

### Preserved
- All worksheets are original independent Draft practice, not reproductions of C105 pages. Official PDF/teacher-guide verification and educator review remain release gates.
- Page 106 remains unassigned; page 109-B (9×9 magic grid) remains unbuilt until its exact rule and regions are verified. No assumed Sudoku rule is introduced.
- No Section 16 Activity, StageMap, Android Runtime, Renderer, Attempt, Progress, Room v5, Pilot Pack or release content changed.

## 2026-12-09 — Section 16 p110–p112 independent worksheets and source refinement

### Added
- p110: an independent “five on the shoulder” worksheet with two five-anchors, 0–4 leftover fingers per addend, finger-first then ten calculation, and teacher-selected sums 11–14.
- p111: a ruler-matching worksheet for number cards 10–19 and shuffled one-ten-plus-ones models; added a separate teacher answer key.
- p112-A: an independent clock-numeral sequence worksheet (12 at top, 1–11 around the face) compared with a linear 0–12 number line; no clock hands or time-reading task.
- p112-B: an independent non-standard-unit length worksheet; a partially covered endpoint unit is counted.
- Refined Section16 page-level source notes with details from the secondary page guides and recorded the p112 line range as 0–12. Registered and linked the assets in the manifest, README, asset plan and curriculum index.

### Preserved
- Every worksheet is independently authored Draft practice material, not a reconstruction of a printed textbook page. Secondary guides are not treated as official C105 source evidence; PDF 1405/teacher-guide visual verification remains open.
- Page 106 remains unknown; p109-B (9×9 magic grid) remains unbuilt until the actual rule, regions and givens are verified. No default Sudoku rule is assumed.
- No Android Runtime, Activity, StageMap, Renderer, Attempt, Progress, Room v5, Pilot Pack or release content changed.


## 2026-12-09 — p109 mirror worksheet geometry audit

- Corrected the independent symmetry worksheet from an asymmetric 10-column layout to 11 columns × 10 rows: five matching columns on each side and one center-axis column. Added one empty column before the existing reference pattern; no source-book layout was copied.
- Updated the printable, curriculum index, Section16 README, asset plan, asset manifest and implementation control center. The printable remains Draft-only pending official PDF/teacher-guide verification and educator review.


## 2026-12-09 — Section 16 secondary-source refinement and printable contract checks

- Reclassified p106 from unknown to a context-only candidate: the secondary page guide describes the theme-opening schoolyard queue scene and guided counting/comparison prompts. No separate printable, Activity or digital assessment was created.
- Clarified p107: the secondary guide's worked example 15 and the reported 11–14 exercise range can coexist; removed the earlier claim that this is necessarily a contradiction.
- Recorded the secondary rule candidate for p109-B: each row, column and bold region contains 1–9 once. Exact bold-region geometry and givens remain unverified; no 9×9 puzzle or answer key was created.
- Added and wired `scripts/validate_world4_section16_printables.py` into Contracts CI to check p107–p112 structural/math invariants while preserving Draft-only status.
- All p106–p112 secondary notes remain provisional; official C105 PDF/teacher-guide visual trace and educator review remain open. No Runtime/Pilot/Room/Progress/Release content changed.


## 2026-12-09 — Official guidance on Section 16 opening visual page

- Added the official Roshd Grade 1 mathematics teaching-guidance page to the Source Register. It describes the 25 section-opening visual boards as recurring context for the other six pages of each section and recommends concrete tools/objects before returning to textbook pages.
- Refined p106 as the Section16 context-only opening board according to the official book-level teaching framework. The specific schoolyard queue scene remains a secondary description and is not treated as visually verified C105 1405 content.
- The publicly linked 126.Roshd archive was not used for p106–p112 source trace: the accessible first-part PDF identifies a second printing from 1391, and the linked 106–135 file could not be retrieved in this review.
- No p106 printable, Activity, StageMap, Runtime, Pilot Pack or Release content was created or changed.

## 2026-12-10 — World 2 Section 6 native QA preview: removal and remaining

### Added
- Added a seven-stage Compose QA-only preview for g1-world2-remove-001, reusing the existing RemoveObjectsBoard rather than introducing a new renderer or persistence contract.
- Added Compose instrumentation coverage for the story, offline physical manipulation, all four removal contexts (5−2, 4−1, 3−2, 2−2), two levels of hint and evidence review.
- Added scripts/validate_native_world2_section06_remove_preview.py to Contracts CI. It checks StageMap/Candidate links, arithmetic, page-level source trace, the empty-set caveat and active Pilot Pack isolation.
- Added an internal-only navigation route. It is not linked from Home or the learner curriculum map.
- Added optional object naming to RemoveObjectsBoard; the default remains “مهره” so existing previews keep their previous labels.
- Increased the exact Android instrumentation suite guard from 195 to 196 tests.

### Preserved
- The physical hands-on stage remains offline and does not create an Attempt.
- The A2 stage stays verbal/object-based; the formal subtraction symbol/algorithm is not introduced by this preview.
- A4’s 2−2 example is explicitly marked as a product extension for representing the empty set, not as direct textbook instruction of zero on printed pages 38 or 40.
- All Section 6 Candidates remain Draft and outside the active Pilot Pack. Release v0.37, active activity IDs, Room v5, Progress and Resume are unchanged.

## 2026-12-10 — World 2 Section 6 native QA preview: repeating pattern

### Added
- Added a seven-stage Compose QA-only preview for g1-world2-repeat-pattern-001, reusing PatternStrip, PatternChoiceBoard and PatternConstructionBoard.
- Covered all five existing Candidate Activities: heart/leaf pair, leaf/star/star triplet, verbal description of star/heart/leaf, active six-slot construction of leaf/heart/heart twice, and transfer to the heart/star pair.
- Kept the physical card-manipulation stage offline; the preview acknowledgement is not an Attempt or teacher observation record.
- Added a dedicated internal QA navigation route, not linked from Home or the learner curriculum map.
- Added an end-to-end Compose test and scripts/validate_native_world2_section06_pattern_preview.py in Contracts CI. The validator checks seven stages, five Candidate Activity links, PAT-001, exact pattern sequences/options/answers, page 39 source trace and active Runtime isolation.
- Increased the exact Android instrumentation suite guard from 196 to 197 tests.

### Preserved
- All five Candidates remain original product content with conceptual alignment to printed page 39; they are not textbook transcription.
- No Runtime/Pilot Pack/Progress/Room/Release change. Release v0.37 and its 41 active Activities remain unchanged.
- The preview does not create an Attempt, Skill Evidence or Mastery label. Teacher-guide verification and educator review remain open.

## 2026-12-10 — World 2 Section 6 native QA preview: vertical symmetry

### Added
- Added a seven-stage Compose QA-only preview for g1-world2-symmetry-001, reusing the existing SymmetryBoard.
- Covered all four Candidate Activities on a 5×5 grid with the vertical axis fixed at the centre column: two mirror cells, one mirror cell, three mirror cells, and a new three-point transfer layout.
- Kept the paper/stencil activity offline; preview acknowledgement is not an Attempt or teacher observation record.
- Added cell-coordinate semantics, undo/reset and two-level hints, plus a local-only evidence summary.
- Added an internal-only QA route, a Compose instrumentation test, and scripts/validate_native_world2_section06_symmetry_preview.py in Contracts CI. The validator checks exact mirror geometry, GEO-004, source page 42 and active Pilot Pack isolation.
- Increased the exact Android instrumentation suite guard from 197 to 198 tests.

### Preserved
- All four Candidate Activities remain original product content conceptually aligned to printed page 42; no textbook image or exercise is reproduced.
- GEO-004 symmetry remains separate from PAT-001 repeating-pattern work.
- No Runtime/Pilot Pack/Progress/Room/Release change. Release v0.37 and its 41 active Activities remain unchanged.
- The preview does not create Attempt, Skill Evidence or Mastery labels. Educator review and teacher-guide verification remain open.
## 2026-12-10 — World 2 Section 6 accessibility source guard

### Added
- Added `scripts/validate_native_world2_section06_accessibility.py` to Contracts CI for the four native Section 6 previews.
- Guarded 48dp minimum touch targets for combine/removal/symmetry actions, 58dp pattern tiles, 60dp construction slots, 64dp pattern choices, and shared lesson controls.
- Guarded localized content descriptions, button roles, selection/placement states, symmetry row/column announcements, and story/hint toggle labels.

### Preserved
- This is a static source contract, not a claim of completed runtime TalkBack, RTL, large-font, contrast, or real-device QA.
- The Android instrumentation suite remains exactly 198 tests; no test was added, removed, or skipped.
- No learner Runtime, Pilot Pack, Room v5, Progress, Resume, or Release content changed.
## 2026-12-10 — World 2 Section 6 Compose instrumentation scroll correction

### Fixed
- An emulator report showed all four Section 6 preview tests failing on an unconditional `performScrollTo()` applied to the fixed `Scaffold.bottomBar` Continue button, which is outside the scrollable content.
- Added the test-only `scrollIntoViewIfNeeded()` helper: it keeps already-visible targets in place and scrolls only when necessary. Applied it to the four preview tests; the bottom Continue button is clicked directly.
- Extended `scripts/validate_native_world2_section06_accessibility.py` to guard direct footer clicks and reject scroll-before-click regressions for all four tests.

### Verification status
- Instrumentation count remains exactly 198; no tests were removed or skipped and no UI, StageMap, Candidate answer, Pilot Pack, Room, Progress or Release logic changed.
- Earlier Run `48584243130` recorded 13 failures, including the four fixed Section 6 test-scroll failures, nine separate older World 3/Section 14 test issues, and an Android System crash that prevented a successful `OK (198 tests)` summary.
- Run `48590632130` also ended with an Android System crash after ADB briefly reported `device offline` and recovered. Emulator stability remains an open gate.
- Fresh Contracts and Android runs on the corrected test SHA `2ec60dac4586bec37fbd1cc8b6d6648bae0beee2` are tracked in Runs `48599086682` and `48599086786`; their final Emulator outcome must be verified separately.
## 2026-12-10 — World 3/Section 14 instrumentation and renderer corrections

### Fixed
- Added a native Canvas rendering branch for `grid.point`; Android Foundation validation now guards this supported asset.
- Closed the missing JUnit method boundary in the page 98 stencil-symmetry tests.
- Made the page 94 subtraction-equation assertion scroll-aware.
- Changed page 87 tally and page 91 teacher-checklist assertions to substring matching for text embedded in longer summary cards.
- Completed the page 88 Stage 6 digital answer (6) before validating the separate physical handwriting gate.
- Added explicit selected-cell/leaf-count assertions to the page 83 mirror-symmetry and page 81 number-nine tests.

### Verification status
- The earlier 198-test emulator run recorded 13 failures and then an Android System crash. These fixes have not yet been revalidated by a completed Emulator run.
- The instrumentation suite remains exactly 198 tests; no tests were deleted or skipped.
- Latest Contracts (`48601197567`) and Android (`48601197545`) runs on current HEAD `abc8380057108e858ec12adace18dd57f3e63e50` were queued at the latest snapshot.
- No learner Runtime, Pilot Pack, Room v5, Progress, Resume, or Release content changed.

## 2026-12-12 — Child feedback, responsive symmetry and counting-hint clarity

### Changed
- Kept the correct-answer feedback visible in the first repeating-pattern question until the child explicitly selects “تمرین بعدی”.
- Preserved 48dp symmetry cells and moved narrow-screen horizontal panning into the shared `SymmetryBoard`; removed redundant fixed 360dp wrappers from the page 89 and Section 14 previews.
- Extended the existing page 89 Compose test to render at 320dp.
- Removed duplicate progress copy from the page 81 nine-leaf counting stage and aligned both guided-count hints with the instruction that any leaf may be the starting point.
- Split the ten-frame hands-on and numeral-writing status into separate summary lines.

### Preserved
- Instrumentation count remains exactly 204; existing tests were strengthened, not added or removed.
- Pilot Pack v0.37, active Activity IDs/order, answer evaluation, Room v5, Progress, Resume and all learner Runtime content remain unchanged.
- Draft/QA-only lesson previews remain outside the active Pilot Pack. Physical work still does not create digital Attempts or Skill Evidence.

### Verification status
- Contracts [Run 48911332023](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48911332023) and Android [Run 48911332029](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48911332029) are in progress on HEAD `66f35d68833b60b72a881332623978f7b304e4d7`.
- Android [Run 48910668775](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48910668775) on SHA `2548304...` failed lint on an unused `BoxWithConstraints` scope; the scope was replaced with `Box` in `66f35d6...`. The current run must confirm the fix.
- No successful Emulator instrumentation result is claimed yet.

## 2026-12-12 — RTL symmetry navigation and transfer-copy refinement

### Changed
- Applied left-to-right layout to the symmetry board's horizontal scroll container as well as its grid, while leaving Persian headings and feedback in the app's RTL direction.
- Strengthened the existing page-89 test to render at 320dp in RTL and bring the rightmost symmetry cell into view.
- Removed the duplicate selected-cell progress label from the page-89 symmetry task; the shared board is now the single source of that count.
- Clarified that page 88's final pencil-writing task repeats numeral 10 after the visual ten-frame games, rather than appearing to be an accidental duplicate.

### Preserved
- The instrumentation suite remains exactly 204 tests; existing tests were extended, not added or removed.
- The 48dp minimum symmetry touch target, Candidate/Draft boundaries, active Pilot Pack, Room v5, Progress, Resume and answer evaluation are unchanged.

### Verification status
- Contracts [Run 48912109618](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48912109618) **PASS** on SHA `ee90e9b5f1418ca822f1dae879406e581bd0318e`.
- Android [Run 48912109670](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48912109670) is still in progress; no Emulator PASS is claimed.

## 2026-12-12 — Nested-scroll cleanup and 48dp green-grid targets

### Changed
- Replaced the fixed-count CountSequence nested LazyVerticalGrid with a two-column FlowRow so the lesson scaffold owns vertical scrolling and leaf taps remain reachable.
- Updated existing page-83 and page-98 Compose tests to bring the outer lesson to the symmetry board before horizontal cell interaction.
- Kept page-90 green-grid visual cells compact at 29x35dp while expanding their semantic/click target to 48x48dp.
- Extended the existing green-grid test to a 320dp viewport, scroll clipped columns into view, and assert both minimum target dimensions.
- Added a static page-90 contract requiring the 48dp hit target.

### Preserved
- Instrumentation remains exactly 204 tests; existing tests were extended, not added or removed.
- Page-90 Candidate and StageMap remain Draft and are not in the active Pilot Pack.
- Pilot Pack v0.37, 7 lessons, 41 active Activities, 49 stages, Room v5, Progress, Resume and answer evaluation are unchanged.

### Verification status
- Contracts [Run 48923063677](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923063677) **PASS** on SHA `78d853e...`.
- Android main [Run 48923063620](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923063620) **PASS** on SHA `78d853e...`: Lint, Android test compilation, debug/release APKs, SHA-256, upload and Room KSP succeeded; Emulator instrumentation is still running.
- Contracts [Run 48923732592](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923732592) **PASS** on SHA `0b1efb4...`; Android [Run 48923732514](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48923732514) has passed Domain JUnit and Lint; compile/APK remains in progress.
- The earlier Emulator run [48912109670](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/48912109670) had five UI failures before the nested-scroll fix; no new Emulator PASS is claimed yet.

## 2026-12-12 — Exercise choice/feature prompt production renderer paths

- Promoted existing Compose board tests to exercise the production `ActivityPromptRenderer` path for shape feature/edge/rod counting, multi-item category sorting, and number-neighbor navigation.
- Assertions now cover renderer callback routing for selected answers and serialized/restored sorting drafts.
- Kept the instrumentation suite at exactly 204 tests; no tests were added, removed, or skipped.
- Updated the quality matrix to mark choice/feature renderer integration as partial pending full Emulator execution; feedback strategy, retry and next-action component checks remain separately covered.

## 2026-12-12 — CountSequence duplicate-tap, completion, undo and reset coverage

- Extended the existing CountSequence Compose test through the production renderer: selected tokens become disabled, all four tokens reach completion, undo decrements progress, and reset clears the selection.
- Kept bead and leaf token accessibility labels and 48dp touch-target assertions in the same flow.
- Preserved the exact 204 instrumentation-test count.

## 2026-12-12 — Cover all 22 FeedbackEngine prompt branches

- Extended the existing FeedbackEngineTest with regression assertions for MeasureLength, NumberGridComplete, NumberColumns, and SymmetryComplete.
- Every branch now checks its feedback kind and a branch-specific strategy fragment; the test summary reports 22 covered prompt strategies.
- Preserved the exact 204-test instrumentation count by extending the existing JUnit test rather than adding a new test method.
- Updated the feedback policy and quality matrix to reflect the complete branch coverage. Runtime behavior and learner data remain unchanged.

## 2026-12-12 — Guard FeedbackEngine branch/test parity

- Extended validate_android_foundation.py to compare all ActivityPrompt branches in FeedbackEngine with the regression test inventory.
- CI now fails if a feedback branch is added without a corresponding test; the current expected inventory is 22 prompt branches.
- Runtime behavior, Pilot Pack, persistence and the 204 instrumentation-test count remain unchanged.

## 2026-12-12 — Prevent stale feedback from resurfacing after retry

- Compare persisted activity-draft timestamps with the latest attempt before restoring feedback.
- Persist an empty CountSequence draft row as a retry/reset marker; use a generic `retry_marker` when an activity has no renderer-specific draft, preserving any existing interaction payload.
- Retry now refreshes the current draft timestamp, and the existing persistence instrumentation tests cover retry, reset, process recreation, the next partial selection, and CountTotal restoration.
- The existing test method was extended; the instrumentation suite remains at 204 tests.

## 2026-12-12 — Make review-mode retry restoration consistent

- Added persisted review-draft timestamps and compare them with the latest review attempt.
- Review retry now clears the stale result marker while hint-only updates retain incorrect feedback.
- Empty retry markers are preserved when an unresolved incorrect review attempt exists; review data remains isolated from the main session.



## 2026-12-12 — Remove unavailable hint actions from the Pilot activity

- Hide the hint action when all authored hints have been used or the activity has no hints.
- Keep retry available as the only full-width action after an incorrect answer when hints are exhausted.
- Avoid rendering an empty bottom action bar when there is no feedback, hint, or next/retry action.
- Keep transient incomplete/invalid feedback visible even when no action is available in the bottom bar.
- Added Compose coverage for exhausted hints, retry, available hints, and next-activity navigation. Evaluation, FeedbackEngine, attempts, evidence, and content IDs remain unchanged.

## 2026-12-12 — Scope stateful activity boards to their activity ID

- Added ActivityPromptStateScope and wrapped Pilot plus all identified vertical-slice renderer calls in Compose key(activityId), keeping the ActivityPromptRenderer signature unchanged.
- Prevents local board selections and step counters from leaking into the next activity when two activities share the same prompt parameters.
- Persisted drafts for the same activity continue to restore from the existing ViewModel/Repository path.
- Extended the existing NumberBondsBoardTest to verify a fresh activity ID plus empty draft resets the board; no test method was added.
## 2026-12-12 — Correct number-path highlighting and narrow symmetry access

- NumberPathBoard now highlights only the intermediate stones between the guide number and the selected destination, preserving distinct start and selected states for both directions.
- Extended the existing Compose test to cover forward and backward paths, including one intermediate and one out-of-route stone.
- Extended the existing symmetry preview test at 320dp to assert the horizontal-scroll hint, accessible scroll action, and a minimum 48dp cell target.
- No answers, content IDs, evaluation, attempt, progress, or persistence contracts changed.
## 2026-12-12 — Compact whole-pilot completion summary

- Removed the last-lesson-only stage progress bar from the whole-pilot completion screen; the global LearningTrailCard is now the sole source of whole-path lesson/activity progress.
- Reduced the completion header to a compact mascot, congratulatory message, and correct-answer count while preserving restart, review, and home actions with accessible touch heights.
- Removed the final lesson's evidence narrative from the whole-pilot screen because it described only the subtraction/combine lesson, not the complete seven-lesson journey. Per-lesson completion still keeps its own evidence summary.
- Added one Compose instrumentation test at 320dp, RTL, and 1.5x font scale. Expected instrumentation count is now 210.
- No curriculum IDs, content, ordering, answer evaluation, attempts, progress, resume, or Room schema changed.
## 2026-12-12 — Visible activity position within multi-activity stages

- The seven-stage progress bar now shows a compact “game x of y in this step” label only when the current stage contains multiple activities; single-activity stages remain unchanged.
- This makes the separate tasks in multi-activity stages easier to follow without inferring which task is primary or complementary from ordering.
- Expanded the existing progress-bar Compose test for two activities in one stage, asserting the second activity at 320dp, RTL, 1.5x font scale, and reduced motion.
- No content IDs, ordering, answers, skill evidence, attempts, progress, or persistence changed.