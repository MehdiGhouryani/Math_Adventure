# Contributing — Math Adventure

All AI coding agents must follow the repository-level [AGENTS.md](AGENTS.md). Current phase and next action are maintained in [IMPLEMENTATION.md](IMPLEMENTATION.md); read [docs/ai/README.md](docs/ai/README.md) before starting a new task.

## Core principles
- Keep changes small, testable and traceable to a product or technical requirement.
- Treat activity content as schema-first data. A breaking schema change requires an explicit versioning decision.
- Keep the MVP local-first. Do not introduce backend, identity, remote sync or analytics dependencies without an approved product/architecture decision.
- Learning evidence and mastery are separate. Do not introduce automatic mastery thresholds or child labels without specialist approval.
- Use original or licensed learning content and assets. Do not add textbook PDF pages or textbook imagery to the application bundle.
- Minimize child data. Do not collect identity, exact date of birth, location, contacts, raw images or recorded voice without an explicit approved need and safeguards.
- Never commit secrets, API keys or private credentials.

## Validation
From the repository root, install requirements-dev.txt and run the checks relevant to the changed area. For changes to the Pilot Pack or curriculum, run the contract, stage-content, stage-order and curriculum validators. For Android changes, also run the domain checks and Gradle unit/build tasks in an environment with the required Android SDK.

```bash
python -m pip install -r requirements-dev.txt
python scripts/validate_contracts.py
python scripts/validate_world1_stage_content.py
python scripts/test_stage_activity_order.py
python scripts/validate_grade1_curriculum_map.py
bash android/scripts/test-domain.sh
```

## Repository references
- Detailed implementation tasks: docs/architecture/implementation/backlog/IMPLEMENTATION_BACKLOG.csv
- Repository test matrix: docs/architecture/implementation/quality/TEST_MATRIX.csv
- Curriculum authoring and review: docs/curriculum/
- Architecture decisions: docs/architecture/adr/ADR_REGISTER_FA.md

All authored curriculum must remain explicitly marked as draft until reviewed by a qualified educator. Never treat a browser prototype or a static source check as native Android runtime evidence.
