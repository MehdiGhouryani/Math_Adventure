package com.mathadventure.app.ui

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.mathadventure.app.core.learning.EvaluationResult
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

private const val COUNTING_STAGE_COUNT = 7
internal val countingBeadIds = listOf("bead-01", "bead-02", "bead-03", "bead-04")
internal val transferLeafIds = listOf("leaf-01", "leaf-02", "leaf-03", "leaf-04", "leaf-05")

/**
 * Native Compose design preview for the seven MA-02 stages.
 * This preview is intentionally isolated from Room and the production Pilot session.
 */
@Composable
internal fun CountingVerticalSliceScreen(onExit: () -> Unit) {
    var legacy by rememberSaveable { mutableStateOf(false) }
    if (!legacy) {
        CountingCorrespondencePreview(onExit = onExit, onCompare = { legacy = true })
        return
    }
    var stageIndex by rememberSaveable { mutableStateOf(1) }
    var countedBeads by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var transferCounted by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var guidedAnswer by rememberSaveable { mutableStateOf(-1) }
    var hintLevel by rememberSaveable { mutableStateOf(0) }
    var guidedWrongAttempts by rememberSaveable { mutableStateOf(0) }

    val stageTitle = when (stageIndex) {
        1 -> "داستان و موقعیت"
        2 -> "تجربه عینی"
        3 -> "نمایش تصویری"
        4 -> "زبان و نماد ریاضی"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال یادگیری"
        else -> "شاهد یادگیری"
    }
    val beadResult = evaluateUniqueTouchSet(countingBeadIds, countedBeads)
    val transferTouchResult = evaluateUniqueTouchSet(transferLeafIds, transferCounted)
    val guidedRecognitionResult = evaluateSelectedTotal(expected = 3, selected = guidedAnswer)
    val guidedComplete = guidedRecognitionResult == EvaluationResult.CORRECT
    val transferComplete = transferTouchResult == EvaluationResult.CORRECT

    val canContinue = when (stageIndex) {
        1, 3, 4, 7 -> true
        2 -> beadResult == EvaluationResult.CORRECT
        5 -> guidedComplete
        6 -> transferComplete
        else -> false
    }

    LessonStageScaffold(
        lessonTitle = "بشمار و پیدا کن",
        stageIndex = stageIndex,
        stageCount = COUNTING_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == COUNTING_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == COUNTING_STAGE_COUNT) onExit() else stageIndex += 1
        },
    ) {
        when (stageIndex) {
            1 -> StoryStageContent()
            2 -> HandsOnStageContent(
                countedIds = countedBeads,
                onTap = { id -> if (id !in countedBeads) countedBeads = countedBeads + id },
            )
            3 -> VisualModelStageContent()
            4 -> SymbolStageContent()
            5 -> GuidedPracticeStageContent(
                answer = guidedAnswer,
                hintLevel = hintLevel,
                onChoose = {
                    guidedAnswer = it
                    if (it != 3) guidedWrongAttempts += 1
                },
                onRevealHint = { if (hintLevel < 2) hintLevel += 1 },
            )
            6 -> TransferStageContent(
                countedIds = transferCounted,
                onTap = { id -> if (id !in transferCounted) transferCounted = transferCounted + id },
            )
            7 -> EvidenceStageContent(
                countingTouchesComplete = beadResult == EvaluationResult.CORRECT,
                transferTouchesComplete = transferTouchResult == EvaluationResult.CORRECT,
                guidedRecognitionComplete = guidedRecognitionResult == EvaluationResult.CORRECT,
                hintCount = hintLevel,
                guidedWrongAttempts = guidedWrongAttempts,
            )
        }
    }
}

/** C105 section one, revision 2. Kept in the internal preview until educator review. */
internal enum class GardenStep(
    val title: String,
    val cue: String,
    val leaves: Int = 0,
    val initialMarks: Int = 0,
) {
    STORY("باغ شمارش", "به قطب‌نما کمک کن تا چیزی جا نمونه."),
    TOUCH("مهره‌ها", "هر مهره رو یک بار لمس کن."),
    MODEL("برگ و نشانه", "هر برگ رو لمس کن تا زیرش یک نشونه بذاری.", 3),
    SAY("با صدای خودت", "برگ‌ها رو بشمار. حالا بگو روی هم چندتا برگ داریم؟", 3),
    REPAIR("جای خالی", "کدوم برگ جا مونده؟ زیرش نشونه بذار.", 3, 0b101),
    TRANSFER("کنار آب", "اول یک برگ رو انتخاب کن، بعد یک خونهٔ خالی رو لمس کن.", 5),
    REFLECT("روش تو", "چطور فهمیدی هیچ برگی جا نمونده؟");

    fun ready(marks: Int, touches: List<String>, pairs: List<Int> = emptyList()): Boolean = when (this) {
        TOUCH -> evaluateUniqueTouchSet(countingBeadIds, touches) == EvaluationResult.CORRECT
        MODEL, REPAIR -> marks == (1 shl leaves) - 1
        TRANSFER -> pairs.sorted() == (1..leaves).toList()
        STORY, SAY, REFLECT -> true
    }
}

@Composable
private fun CountingCorrespondencePreview(onExit: () -> Unit, onCompare: () -> Unit) {
    val steps = androidx.compose.runtime.remember { GardenStep.values() }
    var index by rememberSaveable { mutableStateOf(0) }
    var beads by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var marks by rememberSaveable { mutableStateOf(0) }
    var selectedLeaf by rememberSaveable { mutableStateOf(0) }
    var pairs by rememberSaveable { mutableStateOf(List(GardenStep.TRANSFER.leaves) { 0 }) }
    var help by rememberSaveable { mutableStateOf(0) }
    val step = steps[index]
    fun canAdvance() = step.ready(marks, beads, pairs)
    LessonStageScaffold(
        lessonTitle = "باغ شمارش",
        stageIndex = index + 1,
        stageCount = steps.size,
        stageTitle = step.title,
        continueLabel = if (step == GardenStep.REFLECT) "پایان" else "ادامه",
        canContinue = canAdvance(),
        onExit = onExit,
        onContinue = {
            // Ignore a second click delivered before recomposition.
            if (steps[index] == step && canAdvance()) {
                if (step == GardenStep.REFLECT) {
                    onExit()
                } else {
                    val next = steps[index + 1]
                    if (next != GardenStep.SAY) marks = next.initialMarks
                    help = 0
                    index += 1
                }
            }
        },
    ) {
        androidx.compose.runtime.key(step) {
            AudioInstruction(instructionFa = step.cue, compact = true)
            when (step) {
                GardenStep.STORY -> {
                    StoryStageContent()
                    TextButton(onClick = onCompare) {
                        Text("مقایسه با نسخهٔ قبلی")
                    }
                }
                GardenStep.TOUCH -> {
                    HandsOnStageContent(beads, showNumeral = false) { id ->
                        if (id in countingBeadIds && id !in beads) beads = beads + id
                    }
                    TextButton(
                        enabled = beads.isNotEmpty(),
                        onClick = { beads = beads.dropLast(1) },
                    ) { Text("برگرداندن آخرین لمس") }
                }
                GardenStep.TRANSFER -> LeafTransfer(
                    pairs = pairs,
                    selected = selectedLeaf,
                    onSelect = { leaf ->
                        if (leaf !in pairs) selectedLeaf = if (selectedLeaf == leaf) 0 else leaf
                    },
                    onSlot = { slot ->
                        val updated = pairLeaf(pairs, selectedLeaf, slot)
                        if (updated != pairs) {
                            pairs = updated
                            selectedLeaf = 0
                        }
                    },
                )
                GardenStep.REFLECT -> {
                    Text(step.cue)
                    Text("به هر برگ یک نشونه دادی. می‌تونی روش خودت رو هم بگی.")
                }
                else -> GardenLeafStage(
                    step = step,
                    marks = marks,
                    help = help,
                    onToggle = { bit -> if (steps[index] == step) marks = marks xor bit },
                    onHelp = { help = (help + 1).coerceAtMost(2) },
                )
            }
        }
    }
}

// Zero means empty. A filled slot can only be cleared deliberately, never overwritten.
internal fun pairLeaf(pairs: List<Int>, selected: Int, slot: Int): List<Int> {
    if (slot !in pairs.indices || selected !in 0..pairs.size) return pairs
    if (selected == 0 && pairs[slot] == 0) return pairs
    if (selected != 0 && (pairs[slot] != 0 || selected in pairs)) return pairs
    return pairs.toMutableList().apply { this[slot] = selected }
}
