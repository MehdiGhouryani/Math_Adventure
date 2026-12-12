#!/usr/bin/env python3
"""Ensure early Grade 1 screens are image-first and keep long copy out of the default view."""
from pathlib import Path
import json
import re
ROOT=Path(__file__).resolve().parents[1]
ui=ROOT/'android/app/src/main/java/com/mathadventure/app/ui'
nav=(ui/'navigation/MathAdventureNavigation.kt').read_text(encoding='utf-8')
lesson_screens=(ui/'screens/LessonScreens.kt').read_text(encoding='utf-8')
pilot=(ui/'screens/PilotActivityScreen.kt').read_text(encoding='utf-8')
progress=(ui/'screens/LearningProgressComponents.kt').read_text(encoding='utf-8')
app='\\n'.join((nav, lesson_screens, pilot, progress))
comp=(ui/'LessonExperienceComponents.kt').read_text(encoding='utf-8')
render=(ui/'ActivityPromptRenderer.kt').read_text(encoding='utf-8')
illustrations=(ui/'KidFriendlyIllustrations.kt').read_text(encoding='utf-8')
errors=[]
# Lesson entry is now a single-scene + one-primary-action page rather than a text outline.
intro=lesson_screens[lesson_screens.index('internal fun LessonIntroScreen('):lesson_screens.index('internal fun LessonCompleteScreen(')]
for token in ('StageStoryCard(', 'includeAudio = true', 'Text("شروع بازی!"'):
    if token not in intro: errors.append(f'lesson intro missing {token}')
for token in ('objectiveFa', 'مسیر هفت‌مرحله‌ای یادگیری', 'پیش‌نویس آموزشی'):
    if token in intro: errors.append(f'lesson intro still exposes technical/long copy: {token}')
# Narrative and hints are hidden until explicitly requested.
story=comp[comp.index('internal fun StageStoryCard('):comp.index('internal fun MascotGuide(')]
if 'mutableStateOf(false)' not in story or 'if (expanded)' not in story:
    errors.append('lesson narrative is not collapsed by default')
if 'StageSceneIllustration(lessonId' not in story:
    errors.append('lesson intro scene illustration is not rendered')
# Activity copy gets the short visual treatment only for hands-on and representation stages.
if 'val isVisualFirstStage = task.stageId in setOf("hands_on", "hands_on_experience", "visual_representation")' not in pilot or 'visualFirst = isVisualFirstStage' not in pilot:
    errors.append('visual-first stage routing is missing')
for token in (
    'PromptVisualCue(PromptCueKind.TOUCH, "هرکدام را لمس کن"',
    'PromptVisualCue(PromptCueKind.COUNT, "چندتاست؟"',
    'PromptVisualCue(PromptCueKind.PATTERN, patternPromptCueTitle(prompt)',
    'PromptVisualCue(PromptCueKind.CHOICE, "کدام را برمی‌داری؟"',
    'PromptVisualCue(PromptCueKind.GROUPS, "هرکدام کجا می‌رود؟"',
    'PromptVisualCue(PromptCueKind.ADD, "باهم چندتا؟"',
    'PromptVisualCue(PromptCueKind.REMOVE, "چندتا ماند؟"',
):
    if token not in render: errors.append(f'visual cue missing: {token}')
if (
    'internal fun dataGridPromptCueTitle(prompt: ActivityPrompt.DataGrid)' not in render
    or '"بشمار و بچین"' not in render
    or '"دو گروه را یکی کن"' not in render
):
    errors.append('DataGrid visual cue must distinguish row reading from combined tally construction')
if (
    'internal fun patternPromptCueTitle(prompt: ActivityPrompt.ContinuePattern)' not in render
    or '"بعدش چی می‌آید؟"' not in render
    or '"بخش تکرارشونده را بساز"' not in render
    or '"الگو را با قطعه‌ها بساز"' not in render
):
    errors.append('pattern visual cue must distinguish continuation from repeating-unit construction')
for cue_kind in ('TOUCH', 'COUNT', 'GROUPS', 'PATTERN', 'COMPARE', 'GRID', 'SHAPE', 'CHOICE', 'ADD', 'REMOVE'):
    if f'PromptCueKind.{cue_kind}' not in render or f'PromptCueKind.{cue_kind}' not in illustrations:
        errors.append(f'vector cue kind is not wired: {cue_kind}')

# The number-path board owns its own prompt. Keep the PATH illustration available,
# but do not require a second PromptVisualCue above the board.
if 'PromptCueKind.PATH' not in illustrations or 'NumberPathBoard(' not in render:
    errors.append('number-neighbor path treatment must remain wired through NumberPathBoard')
number_neighbor_start = render.find('is ActivityPrompt.NumberNeighbor ->')
number_neighbor_end = render.find('is ActivityPrompt.CombineGroups ->', number_neighbor_start + 1) if number_neighbor_start >= 0 else -1
if number_neighbor_start < 0 or number_neighbor_end < 0:
    errors.append('number-neighbor prompt renderer branch is missing')
else:
    number_neighbor_branch = render[number_neighbor_start:number_neighbor_end]
    if (
        'NumberPathBoard(' not in number_neighbor_branch
        or 'PromptVisualCue(PromptCueKind.PATH' in number_neighbor_branch
        or 'کدام عدد $relationText' in number_neighbor_branch
    ):
        errors.append('number-neighbor question must be owned by NumberPathBoard without duplicate copy')
if 'PromptVisualCue(symbol: String' in render or any(symbol in render for symbol in ('👆', '👀', '🔁', '🧩', '⚖️', '🔷', '👣', '➕', '➖')):
    errors.append('emoji-based activity prompt cues remain in the renderer')
if 'showPromptText = !visualFirst' not in render:
    errors.append('long board prompt text is not hidden in visual-first mode')
if 'کدام عدد تعداد این گروه را نشان می‌دهد؟' not in render:
    errors.append('symbol-match prompts must ask for the group quantity without stating the expected count')
if 'if (!isVisualFirstStage)' not in pilot or 'Text(\n                                task.instructionFa' not in pilot:
    errors.append('full activity instruction must be hidden in default visual-first layout')
if 'audioAssetId = task.audioAssetId' not in pilot or 'assetRole = "activity_instruction"' not in pilot:
    errors.append('activity audio asset reference is not wired through the content model')
if 'audioAssetId = stage.audioAssetId' not in comp or 'assetRole = "stage_narration"' not in comp:
    errors.append('stage narration audio asset reference is not wired through the content model')
player=(ui/'BundledAudioPlayer.kt').read_text(encoding='utf-8')
for token in ('BundledAudioPlayer(context.assets)', 'val speakFallback = {', 'bundledPlayer.play(', 'setOf("approved", "published")'):
    if token not in comp + player: errors.append(f'approved bundled audio playback/fallback wiring missing: {token}')
if 'contentDescription = "پخش دستور صوتی"' not in comp:
    errors.append('icon-only audio lacks accessible name')
if 'AdaptiveSupportCard(tip, compactStudent = isVisualFirstStage)' not in pilot:
    errors.append('adaptive guidance is not compact for early stages')
if 'EvidenceCapture(' in pilot:
    errors.append('technical evidence IDs are still visible in student activity screen')
# Keep the explicit World 1 scene artwork stable and check the shared World 2 camp identity.
lesson_ids=re.findall(r'"(g1-[a-z0-9-]+)"\s*->\s*LessonSceneArtwork\(R\.drawable\.stage_scene_',illustrations)
expected_world1={'g1-counting-001','g1-pattern-001','g1-compare-sets-001','g1-number-neighbor-001','g1-number-build-001','g1-shapes-data-001','g1-combine-remove-001'}
if set(lesson_ids)!=expected_world1: errors.append(f'World 1 illustration mapping mismatch: {sorted(set(lesson_ids))}')
scene_start=illustrations.index('internal fun lessonSceneArtwork(')
scene_end=illustrations.index('/** Original, text-free scene art', scene_start)
scene_mapper=illustrations[scene_start:scene_end]
expected_world2={'g1-world2-combine-001','g1-world2-remove-001','g1-world2-repeat-pattern-001','g1-world2-symmetry-001','g1-world2-number-symbols-1-2-001','g1-world2-number-trace-1-2-001','g1-world2-repeat-pattern-1-2-001','g1-world2-number-symbols-3-4-001','g1-world2-data-grid-001','g1-world2-length-compare-001','g1-world2-measure-clips-001','g1-world2-number-five-001','g1-world2-zero-001','g1-world2-symmetry-five-001','g1-world2-number-six-seven-001','g1-world2-compare-six-seven-001','g1-world2-measure-cubes-001','g1-world2-symmetry-line-001'}
mapped_world2={lesson_id for lesson_id in expected_world2 if f'"{lesson_id}"' in scene_mapper}
if mapped_world2!=expected_world2 or 'R.drawable.world_number_camp' not in scene_mapper:
    errors.append(f'World 2 camp illustration mapping mismatch: {sorted(expected_world2-mapped_world2)}')
expected_world3={
    'g1-world3-group-sets-001',
    'g1-world3-build-ten-bundle-001',
    'g1-world3-ten-and-zero-ones-001',
    'g1-world3-page103-ten-and-some-001',
    'g1-world3-page103-magic-grid-001',
    'g1-world3-page104-border-pattern-001',
    'g1-world3-page104-mirror-symmetry-001',
    'g1-world3-page104-tree-height-001',
    'g1-world3-page105-ruler-connect-shapes-001',
}
mapped_world3={lesson_id for lesson_id in expected_world3 if f'"{lesson_id}"' in scene_mapper}
if mapped_world3!=expected_world3 or 'R.drawable.world_symbol_city' not in scene_mapper:
    errors.append(f'World 3 Section 15 scene mapping mismatch: {sorted(expected_world3-mapped_world3)}')
scene_test=ROOT/'android/app/src/androidTest/java/com/mathadventure/app/ui/LessonSceneArtworkTest.kt'
if (
    not scene_test.is_file()
    or 'everyWorldTwoDraftLessonUsesTheCampWorldArtwork' not in scene_test.read_text(encoding='utf-8')
    or 'everyWorldThreeSection15DraftLessonUsesTheSymbolCityWorldArtwork' not in scene_test.read_text(encoding='utf-8')
):
    errors.append('World 2/World 3 lesson scene mapping Instrumentation tests are missing')
assets=ROOT/'android/app/src/main/res/drawable-nodpi'
for name in ('counting','pattern','compare','number_path','five_frame','shapes_data','combine_remove','celebration'):
    if not (assets/f'stage_scene_{name}.webp').is_file(): errors.append(f'missing packaged scene asset: {name}')
if not (assets/'world_number_camp.webp').is_file(): errors.append('missing packaged World 2 camp identity asset')
if not (assets/'world_symbol_city.webp').is_file(): errors.append('missing packaged World 3 symbol-city identity asset')
# A zero-count prompt must show an empty collection, not the numeral the child is being asked to choose.
empty_set=ui/'EmptySetBoard.kt'
if not empty_set.is_file() or 'گروه خالی' not in empty_set.read_text(encoding='utf-8'):
    errors.append('dedicated empty-set visual is missing')
zero_start=render.index('if (prompt.objectCount == 0)')
zero_end=render.index('NumberOptions(prompt.answerOptions', zero_start)
zero_branch=render[zero_start:zero_end]
if 'EmptySetBoard()' not in zero_branch or 'Text("۰"' in zero_branch:
    errors.append('zero CountTotal must show an empty collection without printing the answer numeral')

# Keep authored learner-facing sample copy concise and consistently Persian.
sample_path=ROOT/'android/app/src/main/assets/pilot_pack_01.sample.json'
try:
    sample=json.loads(sample_path.read_text(encoding='utf-8'))
except (OSError, json.JSONDecodeError) as exc:
    errors.append(f'cannot parse student sample pack: {exc}')
else:
    learner_fields=[]
    for lesson in sample.get('lessons', []):
        for activity in lesson.get('activities', []):
            instruction=activity.get('instruction') or {}
            learner_fields.append((activity.get('activityId', 'activity'), 'instruction', instruction.get('textFa')))
            for index, hint in enumerate(activity.get('hints', []), start=1):
                learner_fields.append((activity.get('activityId', 'activity'), f'hint{index}', hint.get('textFa')))
            feedback=activity.get('feedback') or {}
            learner_fields.append((activity.get('activityId', 'activity'), 'correct', feedback.get('correctTextFa')))
            learner_fields.append((activity.get('activityId', 'activity'), 'incorrect', feedback.get('incorrectTextFa')))
        for stage in lesson.get('stageMap', []):
            stage_id=f"{lesson.get('lessonId', 'lesson')}/{stage.get('stageId', 'stage')}"
            for field in ('hookTitleFa', 'childPromptFa', 'successFeedbackFa', 'gentleCorrectionFa'):
                learner_fields.append((stage_id, field, stage.get(field)))
    for owner, field, value in learner_fields:
        if not isinstance(value, str) or not value.strip():
            continue
        if len(value) > 80:
            errors.append(f'learner copy exceeds 80 characters: {owner}.{field} ({len(value)})')
        if re.search(r'[0-9]', value):
            errors.append(f'learner copy contains ASCII digits: {owner}.{field}')
    if len(sample.get('lessons', [])) != 7:
        errors.append('sample pack lesson count changed during student-copy editing')
    activity_count=sum(len(lesson.get('activities', [])) for lesson in sample.get('lessons', []))
    stage_count=sum(len(lesson.get('stageMap', [])) for lesson in sample.get('lessons', []))
    if (activity_count, stage_count) != (41, 49):
        errors.append(f'sample pack coverage drifted: {activity_count} activities / {stage_count} stages')

if errors:
    for error in errors: print('FAIL:',error)
    raise SystemExit(1)
print('PASS: seven lesson scenes, collapsed narrative, one primary intro action, visual cues for early stages, audio/accessibility text preservation and child-facing evidence cleanup.')
