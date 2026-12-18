# Contributing — Math Adventure

AI agent instructions and engineering constraints are defined only in the root [AGENTS.md](AGENTS.md). Current project status and next action are maintained only in [IMPLEMENTATION.md](IMPLEMENTATION.md).

## Active architecture
Follow [ADR-023](docs/architecture/adr/ADR-023-FLUTTER-FLAME-AI-FIRST-FA.md) for new work in app/. Keep android/ and its contracts as the migration baseline; no legacy UI or curriculum expansion during foundation. Flutter focused tests and path-filtered CI/manual Web smoke are permitted; APK/emulator remain owner-approved only.

## Contribution principles
- Keep changes small, testable and traceable to a concrete requirement.
- Treat activity content as schema-first data. Breaking schema changes require an explicit versioning decision.
- Keep the MVP local-first; do not introduce backend, identity, remote sync or analytics without approved product/architecture decisions.
- Keep learning evidence separate from mastery; do not add automatic mastery thresholds or child labels without specialist approval.
- Use original or licensed assets. Do not bundle textbook PDF pages or textbook imagery.
- Minimize child data and never commit secrets or credentials.

## Validation
Install `requirements-dev.txt` and run checks relevant to the changed area. For curriculum changes, run contract, stage-content, stage-order and curriculum validators. For Android changes, run focused domain checks and relevant tests; APK and Emulator verification remain manual-only.

```bash
python -m pip install -r requirements-dev.txt
python scripts/validate_contracts.py
python scripts/validate_world1_stage_content.py
python scripts/test_stage_activity_order.py
python scripts/validate_grade1_curriculum_map.py
bash android/scripts/test-domain.sh
```

## Specialist references
- Architecture decisions: `docs/architecture/adr/ADR_REGISTER_FA.md`
- Curriculum authoring and review: `docs/curriculum/README.md`
- Design and accessibility: `docs/design/README.md`
- Test matrix: `docs/architecture/implementation/quality/TEST_MATRIX.csv`

All authored curriculum remains Draft until reviewed by a qualified educator. Static checks and browser previews are not evidence of native Android runtime success.
