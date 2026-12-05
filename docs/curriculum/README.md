# Curriculum documentation

This folder contains the Grade 1 source references, World 1 content book, authoring and production plans, stage maps, asset manifests, educator-review checklists, and curriculum traceability/completion matrices.

## Current source and implementation baseline

- [Grade 1 textbook reference — Markdown](../product/references/Math_Adventure_Grade1_Textbook_Reference_FA.md) — user-provided structured reference for the 25 sections and printed pages 1–175. It is a searchable analytical derivative, not a replacement for the source PDF.
- [Grade 1 implementation plan V0.2](production/GRADE1_IMPLEMENTATION_PLAN_V0.2_FA.md) — current phased plan for source intake, 25-section/52-skill crosswalk, World 1 redesign and World 2–5 production.
- [Grade 1 reference and design audit V0.1](reports/GRADE1_REFERENCE_AND_DESIGN_AUDIT_V0.1_FA.md) — full review findings, section-level risks and redesign backlog.
- [Grade 1 research-backed source and completion readiness V0.3](production/GRADE1_COMPLETION_READINESS_V0.3_FA.md) — source decision, C105 versus the separate experimental «ریاضی دوست‌داشتنی» resource, official-PDF verification gate, active Pack baseline and open trace/pedagogical risks.
- [Grade 1 active-Pack readiness report V0.2](production/GRADE1_COMPLETION_READINESS_V0.2_FA.md) — prior packaged-status snapshot; retained for comparison.
- [Content production guide](CONTENT_PRODUCTION_GUIDE.md) — mandatory authoring and acceptance flow.
- `scripts/audit_grade1_completion_readiness.py` — read-only CI audit of the active Grade 1 manifest, curriculum map, Pack, Skill Graph, stage references and source-section coverage.

Older completion and production documents are historical snapshots unless explicitly promoted by a newer version. Always check the source identity, current implementation plan, active Pack/Release identity and current readiness report before authoring lessons.

## Current World 1 audit reports

- [Grade 1 reference and design audit V0.1](reports/GRADE1_REFERENCE_AND_DESIGN_AUDIT_V0.1_FA.md) — review of the new Markdown reference, section-to-skill alignment and redesign queue.
- [Pedagogical alignment review V0.3](reports/WORLD_1_PEDAGOGICAL_ALIGNMENT_REVIEW_V0.3_FA.md) — distinguishes source-faithful cross-domain activities from actual learning-sequence gaps, especially SUB-001 before transfer.
- [Pedagogical alignment review V0.2](reports/WORLD_1_PEDAGOGICAL_ALIGNMENT_REVIEW_V0.2_FA.md) — superseded diagnostic snapshot; retained for audit history.
- [Source trace audit V0.2](reports/WORLD_1_SOURCE_TRACE_AUDIT_V0.2_FA.md) — current section-to-skill discrepancies across the Curriculum Map, MA-02 Source Register and Skill Graph.
- [Source identity review V0.1](reports/WORLD_1_SOURCE_IDENTITY_REVIEW_V0.1_FA.md) — distinguishes the 1405–1406 C105 main textbook from the experimental «ریاضی دوست‌داشتنی» resource and rejects mislabelled older PDFs.
- [Structural remediation plan V0.1](reports/WORLD_1_STRUCTURE_REMEDIATION_PLAN_V0.1_FA.md) — proposed lesson/activity restructuring and Room/Release progress-safety constraints; no content movement is applied.
- [Activity audit V0.3](reports/WORLD_1_ACTIVITY_AUDIT_V0.3.md) — activity-level content and runtime checks.
- [Content audit V0.4](reports/WORLD_1_CONTENT_AUDIT_V0.4_FA.md) — overall content readiness and completion status.
- [Acceptance report](reports/WORLD_1_ACCEPTANCE_REPORT.md) — acceptance criteria and remaining release gates.

## Next-release World 1 candidate slices

- [Section 1 — pattern construction](vertical_slices/world-1-section-01/g1-pattern-build-001/README.md) — draft PAT-001 construction interaction with ordered slots, undo/reset and persisted draft; excluded from the active pack pending a post-0.38 release and educator/source review.
- [Section 5 — subtraction before transfer](vertical_slices/world-1-section-05/g1-combine-remove-sub-001/README.md) — three draft SUB-001 activities (hands-on, guided practice, near transfer), with a schema-checked seven-stage Release proposal; excluded from the active pack pending a post-0.38 release and educator/source review.

## Release status

All active World 1 pilot learning content remains Draft until reviewed by a qualified educator and matched against a verified official 1405–1406 textbook source. Successful contracts, build or runtime checks establish technical consistency only; they do not establish pedagogical approval or source-page verification.

The `future_grade2/` directory is reference material only and is not included in the active Android pilot.


## Crosswalk and redesign working data

- [Section–Skill Crosswalk](production/data/GRADE1_SECTION_SKILL_CROSSWALK_V0.1.csv) — 309 Section–Skill relationship rows from the union of Curriculum Map and Skill Graph.
- [25-section review](production/data/GRADE1_SECTION_REVIEW_V0.1.csv) — source concepts, current lessons/activities, missing coverage and section-level review notes.
- [Activity–Skill Trace](production/data/GRADE1_ACTIVITY_SKILL_TRACE_V0.1.csv) — 45 Activity–Skill links across the active 41 activities.
- [52-skill catalog](production/data/GRADE1_SKILL_CATALOG_V0.1.csv) — observable goals, prerequisite links and section declarations.
- [Redesign backlog](production/data/GRADE1_REDESIGN_BACKLOG_V0.1.csv) — prioritized source, curriculum, redesign and release tasks.
- [Crosswalk data dictionary](production/data/README.md) — interpretation notes and relationship counts.

## Counting vertical slice — first review

- [Counting slice gap review V0.1](vertical_slices/g1-counting-001/COUNTING_SLICE_GAP_REVIEW_V0.1_FA.md) — detailed source alignment and Evidence inconsistencies.
- [Counting Stage Map V0.2](vertical_slices/g1-counting-001/STAGE_MAP_V0.2.json) — corrected skill-to-evidence assignments; design-only, not Runtime.


## Skill prerequisite cycle review

- [Prerequisite cycle review V0.1](reports/GRADE1_PREREQUISITE_CYCLE_REVIEW_V0.1_FA.md) — documents the open CNT-006 / NUM-008 cycle and educator decision options without changing prerequisite edges.
- scripts/audit_skill_prerequisite_graph.py — repeatable graph audit; cycles remain warnings by default. Use --require-dag only after educator-approved remediation.


## World 2 candidate inventory (sections 6–10)

- [World 2 candidate inventory V0.1](reports/GRADE1_WORLD2_CANDIDATE_INVENTORY_V0.1_FA.md) — 13 existing Candidate sets, 60 candidate activities, one explicitly superseded set, and section-skill coverage gaps to adjudicate.
- [World 2 Candidate inventory CSV](production/data/GRADE1_WORLD2_CANDIDATE_INVENTORY_V0.1.csv) — machine-readable per-set inventory and source-register comparison.


## World 1 Source Trace adjudication — sections 3 and 5

- [Six-Activity Source Trace decision review V0.1](reports/WORLD_1_SOURCE_TRACE_DECISION_REVIEW_V0.1_FA.md) — maps all 16 control warnings to six Activity-level decisions, without speculative Section/Skill edits.
- [Machine-readable six-Activity decisions](production/data/WORLD_1_SOURCE_TRACE_DECISIONS_V0.1.csv) — current Map/Graph/Source Register memberships, source evidence, rationale and exact verification gates.


## Counting transfer candidate (CNT-002)

- [CNT-002 transfer Activity Candidate V0.1](vertical_slices/g1-counting-001-cnt002-transfer-001/ACTIVITY_CANDIDATES_V0.1.json) — separate numeric total selection, design-only and outside the active Pilot Pack.
- [Counting Stage Map V0.3](vertical_slices/g1-counting-001/STAGE_MAP_V0.3.json) — Stage 6 separates the CNT-001 unique-touch Attempt from the CNT-002 total-selection Attempt.
