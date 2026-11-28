#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT="${TMPDIR:-/tmp}/math-adventure-learning-domain-checks.jar"

kotlinc \
  "$ROOT/app/src/main/java/com/mathadventure/app/core/learning/ActivityModels.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/core/learning/InteractiveActivityEngines.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/core/learning/DataSortingEngine.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/core/learning/ActivityInteractionStateMachine.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/core/learning/ActivityAccessibilityText.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/core/learning/FeedbackEngine.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/core/learning/LearningGraph.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/core/learning/SkillEvidence.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/core/learning/AdaptiveLearningEngine.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/core/learning/ActivityRendererRegistry.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/data/content/ContentModels.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/data/content/LessonActivityOrdering.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/data/content/LearningTrailBuilder.kt" \
  "$ROOT/app/src/main/java/com/mathadventure/app/data/content/ActivityContentValidator.kt" \
  "$ROOT/app/src/test/ActivityContentValidatorChecks.kt" \
  "$ROOT/app/src/test/ActivityAnswerEvaluatorChecks.kt" \
  "$ROOT/app/src/test/ActivityAccessibilityTextChecks.kt" \
  "$ROOT/app/src/test/LearningEngineChecks.kt" \
  "$ROOT/app/src/test/LearningTrailChecks.kt" \
  "$ROOT/app/src/test/LessonActivityOrderingChecks.kt" \
  "$ROOT/app/src/test/FeedbackEngineChecks.kt" \
  "$ROOT/app/src/test/AdaptiveLearningEngineChecks.kt" \
  "$ROOT/app/src/test/InteractiveActivityEngineChecks.kt" \
  "$ROOT/app/src/test/ActivityInteractionStateMachineChecks.kt" \
  -include-runtime -d "$OUT"
java -jar "$OUT"
