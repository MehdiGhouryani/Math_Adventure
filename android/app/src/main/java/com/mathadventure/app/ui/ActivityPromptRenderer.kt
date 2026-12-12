package com.mathadventure.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.ActivityAccessibilityText
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.NumberRelation
import com.mathadventure.app.core.learning.NumberTraceStroke
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.components.TactileMathToken

/**
 * Keeps the child-facing question aligned with the visible set counts.
 * Equal sets must never be introduced with a "which is more?" question.
 */
internal data class CompareSetsPromptCopy(
    val titleFa: String,
    val instructionFa: String,
)

internal fun dataGridPromptCueTitle(prompt: ActivityPrompt.DataGrid): String =
    if (prompt.visualMode in setOf("combined_tally", "combined_tally_model", "combined_tally_equation")) "دو گروه را یکی کن" else "بشمار و بچین"

internal fun shapeQuestionTextFa(questionMode: String): String = when (questionMode) {
    "sides" -> "این شکل چند ضلع دارد؟"
    "corners" -> "این شکل چند گوشه دارد؟"
    "rods" -> "این شکل با چند میله ساخته شده است؟"
    "edges" -> "این شکل چند لبه دارد؟"
    else -> "نام این شکل چیست؟"
}

internal fun patternGuideUnit(prompt: ActivityPrompt.ContinuePattern): List<String> =
    if (prompt.revealRepeatingUnit) prompt.repeatingUnit else emptyList()

internal fun patternPromptCueTitle(prompt: ActivityPrompt.ContinuePattern): String = when {
    prompt.constructionLength == null -> "بعدش چی می‌آید؟"
    prompt.constructionLength == prompt.repeatingUnit.size -> "بخش تکرارشونده را بساز"
    else -> "الگو را با قطعه‌ها بساز"
}

internal fun compareSetsPromptCopy(leftCount: Int, rightCount: Int): CompareSetsPromptCopy {
    require(leftCount >= 0 && rightCount >= 0) { "Set counts cannot be negative" }
    val title = if (leftCount == rightCount) "آیا دو گروه برابرند؟" else "کدام گروه بیشتر است؟"
    return CompareSetsPromptCopy(
        titleFa = title,
        instructionFa = "اشیا را یکی‌یکی جفت کن و ببین آیا عضوی بدون جفت می‌ماند.",
    )
}

/** Renders only whitelisted, already-validated prompt models; it contains no answer evaluation. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ActivityPromptRenderer(
    prompt: ActivityPrompt,
    currentTappedIds: List<String>,
    isCurrentCorrect: Boolean,
    isInputEnabled: Boolean = true,
    onTapObject: (String) -> Unit,
    onSubmitNumber: (Int) -> Unit,
    onSubmitChoice: (String) -> Unit,
    onResetCount: () -> Unit,
    onUndoCount: () -> Unit,
    interactionDraft: String?,
    onInteractionDraftChanged: (String) -> Unit,
    visualFirst: Boolean = false,
    onSubmitTrace: (List<NumberTraceStroke>) -> Unit = {},
    countProgressLabelFa: String? = null,
    activityId: String? = null,
) {
    key(activityId ?: prompt) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = if (visualFirst) 9.dp else 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (visualFirst) 8.dp else 12.dp),
        ) {
            when (prompt) {
                is ActivityPrompt.TraceNumber -> {
                    NumberWritingBoard(
                        number = prompt.number,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        initialDraft = interactionDraft,
                        onDraftChanged = onInteractionDraftChanged,
                        onSubmit = onSubmitTrace,
                    )
                }
                is ActivityPrompt.CountSequence -> {
                    val objectNameFa = prompt.objectAssetId.objectNameFa()
                    val instructionText = if (prompt.layoutVariant == "shape-grid-square") {
                        "نقطه‌های گوشه را لمس کن تا شکل بسته ساخته شود"
                    } else "هر $objectNameFa را فقط یک‌بار لمس کن"
                    if (visualFirst) PromptVisualCue(PromptCueKind.TOUCH, "هرکدام را لمس کن", instructionText)
                    else Text(instructionText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                    Text(
                        countProgressLabelFa
                            ?: "${currentTappedIds.size.toPersianDigits()} / ${prompt.objectIds.size.toPersianDigits()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AdventurePalette.muted,
                    )
                    when (prompt.layoutVariant) {
                        "scattered-not-overlapping" -> ScatteredCountObjects(
                            objectIds = prompt.objectIds,
                            objectAssetId = prompt.objectAssetId,
                            currentTappedIds = currentTappedIds,
                            isCurrentCorrect = isCurrentCorrect,
                            isInputEnabled = isInputEnabled,
                            onTapObject = onTapObject,
                            objectNameFa = objectNameFa,
                        )
                        "shape-grid-square" -> ShapeGridBuilder(
                            objectIds = prompt.objectIds,
                            selectedIds = currentTappedIds,
                            enabled = !isCurrentCorrect && isInputEnabled,
                            onSelect = onTapObject,
                        )
                        else -> {
                            // The lesson scaffold already owns vertical scrolling. Keep this fixed-count
                            // board non-scrollable so a nested LazyGrid cannot trap taps outside the viewport.
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                maxItemsInEachRow = 2,
                                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                prompt.objectIds.forEachIndexed { index, objectId ->
                                    CountSequenceObject(
                                        index = index,
                                        objectId = objectId,
                                        objectAssetId = prompt.objectAssetId,
                                        objectNameFa = objectNameFa,
                                        wasTapped = objectId in currentTappedIds,
                                        tappedOrder = currentTappedIds.indexOf(objectId).takeIf { it >= 0 }?.plus(1),
                                        enabled = !isCurrentCorrect && isInputEnabled && objectId !in currentTappedIds,
                                        onTapObject = onTapObject,
                                    )
                                }
                            }
                        }
                    }
                    if (prompt.layoutVariant == "scattered-not-overlapping") {
                        CountProgressTray(
                            totalCount = prompt.objectIds.size,
                            selectedCount = currentTappedIds.size,
                            objectNameFa = objectNameFa,
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onUndoCount,
                            enabled = !isCurrentCorrect && isInputEnabled && currentTappedIds.isNotEmpty(),
                            modifier = Modifier.weight(1f).semantics { contentDescription = "بازگرداندن آخرین لمس" },
                        ) { Text(if (visualFirst) "↶" else "یک‌قدم عقب", fontSize = if (visualFirst) 24.sp else 14.sp) }
                        OutlinedButton(
                            onClick = onResetCount,
                            enabled = !isCurrentCorrect && isInputEnabled && currentTappedIds.isNotEmpty(),
                            modifier = Modifier.weight(1f).semantics { contentDescription = "شروع دوباره" },
                        ) { Text(if (visualFirst) "↻" else "از نو", fontSize = if (visualFirst) 24.sp else 14.sp) }
                    }
                }
                is ActivityPrompt.MakeQuantity -> {
                    val objectNameFa = prompt.objectAssetId.objectNameFa()
                    val instructionText = if (prompt.layoutVariant == "shape-grid-square") {
                        "نقطه‌های گوشه را لمس کن تا شکل بسته ساخته شود"
                    } else "هر $objectNameFa را فقط یک‌بار لمس کن"
                    val quantityInstruction = "از میان اشیا، دقیقاً ${prompt.targetCount.toPersianDigits()} تا را انتخاب کن."
                    if (visualFirst) PromptVisualCue(PromptCueKind.GROUPS, "به این تعداد بردار", quantityInstruction)
                    else Text(quantityInstruction, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                    Text(
                        "${currentTappedIds.size.toPersianDigits()} / ${prompt.targetCount.toPersianDigits()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AdventurePalette.muted,
                    )
                    when (prompt.layoutVariant) {
                        "scattered-not-overlapping" -> ScatteredCountObjects(
                            objectIds = prompt.objectIds,
                            objectAssetId = prompt.objectAssetId,
                            currentTappedIds = currentTappedIds,
                            isCurrentCorrect = isCurrentCorrect,
                            isInputEnabled = isInputEnabled,
                            onTapObject = onTapObject,
                            objectNameFa = objectNameFa,
                        )
                        "shape-grid-square" -> ShapeGridBuilder(
                            objectIds = prompt.objectIds,
                            selectedIds = currentTappedIds,
                            enabled = !isCurrentCorrect && isInputEnabled,
                            onSelect = onTapObject,
                        )
                        else -> {
                            val rowCount = (prompt.objectIds.size + 1) / 2
                            val gridHeight = rowCount * 88 + (rowCount - 1).coerceAtLeast(0) * 12
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier.fillMaxWidth().height(gridHeight.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                itemsIndexed(prompt.objectIds) { index, objectId ->
                                    CountSequenceObject(
                                        index = index,
                                        objectId = objectId,
                                        objectAssetId = prompt.objectAssetId,
                                        objectNameFa = objectNameFa,
                                        wasTapped = objectId in currentTappedIds,
                                        tappedOrder = currentTappedIds.indexOf(objectId).takeIf { it >= 0 }?.plus(1),
                                        enabled = !isCurrentCorrect && isInputEnabled && objectId !in currentTappedIds,
                                        onTapObject = onTapObject,
                                    )
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onUndoCount,
                            enabled = !isCurrentCorrect && isInputEnabled && currentTappedIds.isNotEmpty(),
                            modifier = Modifier.weight(1f).semantics { contentDescription = "بازگرداندن آخرین لمس" },
                        ) { Text(if (visualFirst) "↶" else "یک‌قدم عقب", fontSize = if (visualFirst) 24.sp else 14.sp) }
                        OutlinedButton(
                            onClick = onResetCount,
                            enabled = !isCurrentCorrect && isInputEnabled && currentTappedIds.isNotEmpty(),
                            modifier = Modifier.weight(1f).semantics { contentDescription = "شروع دوباره" },
                        ) { Text(if (visualFirst) "↻" else "از نو", fontSize = if (visualFirst) 24.sp else 14.sp) }
                    }
                }
                is ActivityPrompt.CountTotal -> {
                    val objectNameFa = prompt.objectAssetId.objectNameFa()
                    val questionText = if (prompt.questionMode == "symbol_match") {
                        "کدام عدد تعداد این گروه را نشان می‌دهد؟"
                    } else {
                        "همهٔ $objectNameFa‌ها روی هم چندتا هستند؟"
                    }
                    if (visualFirst) PromptVisualCue(PromptCueKind.COUNT, "چندتاست؟", questionText)
                    else Text(questionText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                    if (prompt.objectCount == 0) {
                        // Show the empty collection itself, not the numeral the child is expected to choose.
                        EmptySetBoard()
                    } else when (prompt.layoutVariant) {
                        "new-layout" -> GardenCountTotalBoard(prompt.objectCount, prompt.objectAssetId)
                        "subitizing-dots" -> SubitizingDotsBoard(prompt.objectCount, prompt.objectAssetId)
                        "five-frame" -> FiveFrameBoard(prompt.objectCount, prompt.objectAssetId)
                        "five-plus" -> FivePlusBoard(prompt.objectCount, prompt.objectAssetId)
                        "finger-model" -> FingerModelBoard(prompt.objectCount)
                        else -> {
                            val rowCount = (prompt.objectCount + 2) / 3
                            val gridHeight = rowCount * 56 + (rowCount - 1) * 8
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                modifier = Modifier.fillMaxWidth().height(gridHeight.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(prompt.objectCount) {
                                    CountTotalObject(prompt.objectAssetId, objectNameFa, 54.dp, 30.dp)
                                }
                            }
                        }
                    }
                    NumberOptions(prompt.answerOptions, !isCurrentCorrect && isInputEnabled, onSubmitNumber)
                }
                is ActivityPrompt.NumberBonds -> {
                    if (visualFirst) PromptVisualCue(PromptCueKind.ADD, "جفت‌عددها را کامل کن", prompt.questionFa)
                    else Text(prompt.questionFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                    NumberBondsBoard(
                        prompt = prompt,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        initialDraft = interactionDraft,
                        onDraftChanged = onInteractionDraftChanged,
                        onSubmitChoice = onSubmitChoice,
                    )
                }
                is ActivityPrompt.GridPatternContinue -> {
                    if (visualFirst) PromptVisualCue(PromptCueKind.PATTERN, "نوار سبز را ادامه بده", prompt.questionFa)
                    else Text(prompt.questionFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                    GridPatternContinueBoard(
                        prompt = prompt,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        initialDraft = interactionDraft,
                        onDraftChanged = onInteractionDraftChanged,
                        onSubmitChoice = onSubmitChoice,
                    )
                }
                is ActivityPrompt.ContinuePattern -> {
                    if (visualFirst) PromptVisualCue(PromptCueKind.PATTERN, patternPromptCueTitle(prompt), prompt.questionFa)
                    else Text(prompt.questionFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                    PatternStrip(prompt.sequence, patternGuideUnit(prompt))
                    if (prompt.constructionLength != null) {
                        PatternConstructionBoard(
                            tiles = prompt.constructionTiles,
                            targetLength = prompt.constructionLength,
                            enabled = !isCurrentCorrect && isInputEnabled,
                            initialDraft = interactionDraft,
                            onDraftChanged = onInteractionDraftChanged,
                            onComplete = onSubmitChoice,
                            selectionKey = prompt.questionFa,
                        )
                    } else {
                        PatternChoiceBoard(
                            options = prompt.answerOptions,
                            answerLabels = prompt.answerLabels,
                            enabled = !isCurrentCorrect && isInputEnabled,
                            onSelect = onSubmitChoice,
                            selectionKey = prompt.questionFa,
                        )
                    }
                }
                is ActivityPrompt.CompareSets -> {
                    if (prompt.interactionKind == "equality_symbol") {
                        val question = "دو گروه را بشمار؛ آیا تعدادشان برابر است؟"
                        if (visualFirst) PromptVisualCue(PromptCueKind.COMPARE, "نماد برابری", question)
                        else Text(question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                        EqualitySymbolBoard(prompt.leftCount,prompt.rightCount,prompt.leftLabelFa,prompt.rightLabelFa,prompt.objectAssetId,prompt.answerOptions,!isCurrentCorrect && isInputEnabled,onSubmitChoice)
                    } else {
                        val copy = compareSetsPromptCopy(prompt.leftCount, prompt.rightCount)
                        if (visualFirst) PromptVisualCue(PromptCueKind.COMPARE, copy.titleFa, copy.instructionFa)
                        else Text("${copy.titleFa} ${copy.instructionFa}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                        PairingBoard(prompt.leftLabelFa,prompt.leftCount,prompt.rightLabelFa,prompt.rightCount,prompt.objectAssetId,!isCurrentCorrect && isInputEnabled,interactionDraft,onInteractionDraftChanged,onSubmitChoice)
                    }
                }
                is ActivityPrompt.CompareLengths -> {
                    if (visualFirst) PromptVisualCue(PromptCueKind.COMPARE, "کدام بلندتر است؟", prompt.questionFa)
                    else Text(
                        prompt.questionFa,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AdventurePalette.tealDark,
                        textAlign = TextAlign.Center,
                    )
                    CompareLengthsBoard(
                        prompt = prompt,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        onSelect = onSubmitChoice,
                    )
                }
                is ActivityPrompt.SortLengths -> {
                    if (visualFirst) PromptVisualCue(PromptCueKind.COMPARE, "کوتاه به بلند", prompt.questionFa)
                    else Text(
                        prompt.questionFa,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AdventurePalette.tealDark,
                        textAlign = TextAlign.Center,
                    )
                    SortLengthsBoard(
                        prompt = prompt,
                        selectedIds = currentTappedIds,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        onSelect = onTapObject,
                        onUndo = onUndoCount,
                        onReset = onResetCount,
                    )
                }
                is ActivityPrompt.MeasureLength -> {
                    if (visualFirst) PromptVisualCue(PromptCueKind.COMPARE, "با واحد هم‌اندازه اندازه بگیر", prompt.questionFa)
                    else Text(
                        prompt.questionFa,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AdventurePalette.tealDark,
                        textAlign = TextAlign.Center,
                    )
                    MeasureLengthBoard(
                        prompt = prompt,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        onSubmitCount = onSubmitNumber,
                    )
                }
                is ActivityPrompt.NumberGridComplete -> {
                    if (visualFirst) PromptVisualCue(PromptCueKind.GRID, "عدد جاافتاده را پیدا کن", prompt.questionFa)
                    else Text(prompt.questionFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                    NumberGridCompleteBoard(prompt = prompt, enabled = !isCurrentCorrect && isInputEnabled, onSubmitNumber = onSubmitNumber)
                }
                is ActivityPrompt.NumberColumns -> {
                    if (visualFirst) PromptVisualCue(PromptCueKind.GRID, "ستون بلندتر را پیدا کن", prompt.questionFa)
                    else Text(prompt.questionFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                    NumberColumnsBoard(prompt = prompt, enabled = !isCurrentCorrect && isInputEnabled, onSubmitNumber = onSubmitNumber)
                }
                is ActivityPrompt.DataGrid -> {
                    if (visualFirst) PromptVisualCue(PromptCueKind.GRID, dataGridPromptCueTitle(prompt), prompt.questionFa)
                    else Text(prompt.questionFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                    DataGridBoard(
                        categories = prompt.categories,
                        visualMode = prompt.visualMode,
                        targetCategoryId = prompt.targetCategoryId,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        initialDraft = interactionDraft,
                        onDraftChanged = onInteractionDraftChanged,
                        onSubmitCount = onSubmitNumber,
                        showPromptText = !visualFirst,
                    )
                }
                is ActivityPrompt.SymmetryComplete -> {
                    if (visualFirst) {
                        PromptVisualCue(
                            PromptCueKind.SHAPE,
                            "نیمهٔ آینه‌ای را کامل کن",
                            prompt.questionFa,
                        )
                    } else {
                        Text(
                            prompt.questionFa,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AdventurePalette.tealDark,
                            textAlign = TextAlign.Center,
                        )
                    }
                    SymmetryBoard(
                        rows = prompt.rows,
                        columns = prompt.columns,
                        axisOrientation = prompt.axisOrientation,
                        axisIndex = prompt.axisIndex,
                        givenCells = prompt.givenCells,
                        selectableCells = prompt.selectableCells,
                        selectionLimit = prompt.selectionLimit,
                        selectedCellIds = currentTappedIds,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        onSelectCell = onTapObject,
                        onUndo = onUndoCount,
                        onReset = onResetCount,
                    )
                }
                is ActivityPrompt.ShapeQuestion -> {
                    val question = shapeQuestionTextFa(prompt.questionMode)
                    if (visualFirst) PromptVisualCue(PromptCueKind.SHAPE, "چه شکلیه؟", question)
                    else Text(question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                    ShapeQuestionBoard(
                        shapeId = prompt.shapeId,
                        questionMode = prompt.questionMode,
                        answerOptions = prompt.answerOptions,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        initialDraft = interactionDraft,
                        onDraftChanged = onInteractionDraftChanged,
                        onSelect = onSubmitChoice,
                    )
                }
                is ActivityPrompt.StoryChoice -> {
                    if (visualFirst) PromptVisualCue(PromptCueKind.CHOICE, "کدام را برمی‌داری؟", "${prompt.storyFa} ${prompt.questionFa}")
                    StoryChoiceBoard(
                        storyFa = prompt.storyFa,
                        questionFa = prompt.questionFa,
                        options = prompt.options,
                        showPromptText = !visualFirst,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        onSelect = onSubmitChoice,
                        combineManipulation = prompt.combineManipulation,
                        initialDraft = interactionDraft,
                        onDraftChanged = onInteractionDraftChanged,
                    )
                }
                is ActivityPrompt.CategorySort -> {
                    if (visualFirst) PromptVisualCue(PromptCueKind.GROUPS, "هرکدام کجا می‌رود؟", prompt.questionFa)
                    CategorySortingBoard(
                        itemAssetId = prompt.itemAssetId,
                        itemLabelFa = prompt.itemLabelFa,
                        questionFa = prompt.questionFa,
                        categories = prompt.categories.map { it.categoryId to it.labelFa },
                        items = prompt.items,
                        showPromptText = !visualFirst,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        initialDraft = interactionDraft,
                        onDraftChanged = onInteractionDraftChanged,
                        onSelect = onSubmitChoice,
                    )
                }
                is ActivityPrompt.NumberNeighbor -> {
                    val relationText = if (prompt.relation == NumberRelation.BEFORE) "یکی قبل از" else "یکی بعد از"
                    // NumberPathBoard owns the child-facing cue and question; do not render a second prompt above it.
                    NumberPathBoard(
                        shownNumber = prompt.shownNumber,
                        relationLabel = relationText,
                        answerOptions = prompt.answerOptions,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        onSelect = onSubmitNumber,
                    )
                }
                is ActivityPrompt.CombineGroups -> {
                    if (prompt.visualMode in setOf("ten_frame_model", "ten_frame_equation")) {
                        TenFrameAdditionBoard(
                            firstCount = prompt.firstCount,
                            secondCount = prompt.secondCount,
                            questionFa = prompt.questionFa,
                            answerOptions = prompt.answerOptions,
                            showEquation = prompt.visualMode == "ten_frame_equation",
                            enabled = !isCurrentCorrect && isInputEnabled,
                            onSubmitNumber = onSubmitNumber,
                        )
                    } else if (prompt.visualMode in setOf("finger_model", "finger_equation")) {
                        FingerAdditionBoard(
                            firstCount = prompt.firstCount,
                            secondCount = prompt.secondCount,
                            questionFa = prompt.questionFa,
                            answerOptions = prompt.answerOptions,
                            showEquation = prompt.visualMode == "finger_equation",
                            enabled = !isCurrentCorrect && isInputEnabled,
                            onSubmitNumber = onSubmitNumber,
                        )
                    } else {
                        if (visualFirst) PromptVisualCue(PromptCueKind.ADD, "باهم چندتا؟", "دو گروه را با هم ترکیب کن؛ روی هم چندتا می‌شوند؟")
                        else Text("دو گروه را با هم ترکیب کن؛ روی هم چندتا می‌شوند؟", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                        CombineGroupsBoard(
                            firstCount = prompt.firstCount,
                            secondCount = prompt.secondCount,
                            objectAssetId = prompt.objectAssetId,
                            enabled = !isCurrentCorrect && isInputEnabled,
                            initialDraft = interactionDraft,
                            onDraftChanged = onInteractionDraftChanged,
                            onSubmitNumber = onSubmitNumber,
                        )
                    }
                }
                is ActivityPrompt.WereWentRemained -> {
                    if (visualFirst) PromptVisualCue(PromptCueKind.REMOVE, "سه قاب را ببین", prompt.questionFa)
                    else Text(
                        prompt.questionFa,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AdventurePalette.tealDark,
                        textAlign = TextAlign.Center,
                    )
                    WereWentRemainedBoard(
                        prompt = prompt,
                        enabled = !isCurrentCorrect && isInputEnabled,
                        initialDraft = interactionDraft,
                        onDraftChanged = onInteractionDraftChanged,
                        onSubmitChoice = onSubmitChoice,
                        showEquation = !visualFirst,
                    )
                }
                is ActivityPrompt.RemoveObjects -> {
                    val removeDescription = if (prompt.visualMode == "finger_subtraction") {
                        ActivityAccessibilityText.removedFingers(prompt.totalCount, prompt.removedCount)
                    } else {
                        ActivityAccessibilityText.removedObjects(prompt.totalCount, prompt.removedCount)
                    }
                    val removeQuestion = if (prompt.visualMode == "finger_subtraction") {
                        "$removeDescription چند انگشت باز مانده؟"
                    } else {
                        "$removeDescription چندتا می‌ماند؟"
                    }
                    if (visualFirst) PromptVisualCue(PromptCueKind.REMOVE, "چندتا ماند؟", removeQuestion)
                    else Text(
                        removeQuestion,
                        modifier = Modifier.clearAndSetSemantics { contentDescription = removeQuestion },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AdventurePalette.tealDark,
                        textAlign = TextAlign.Center,
                    )
                    if (prompt.visualMode == "finger_subtraction") {
                        FingerSubtractionBoard(
                            totalCount = prompt.totalCount,
                            removedCount = prompt.removedCount,
                            answerOptions = prompt.answerOptions,
                            showEquation = prompt.showEquation,
                            enabled = !isCurrentCorrect && isInputEnabled,
                            onSubmitNumber = onSubmitNumber,
                        )
                    } else {
                        RemoveObjectsBoard(
                            totalCount = prompt.totalCount,
                            removedCount = prompt.removedCount,
                            objectAssetId = prompt.objectAssetId,
                            enabled = !isCurrentCorrect && isInputEnabled,
                            initialDraft = interactionDraft,
                            onDraftChanged = onInteractionDraftChanged,
                            onSubmitNumber = onSubmitNumber,
                        )
                    }
                }
            }
        }
    }
}


@Composable
internal fun PromptVisualCue(kind: PromptCueKind, shortLabel: String, fullDescription: String) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = fullDescription },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(color = AdventurePalette.softOrange, shape = CircleShape) {
            Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                PromptCueGlyph(kind, Modifier.size(28.dp))
            }
        }
        Text(
            shortLabel,
            modifier = Modifier.padding(start = 9.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = AdventurePalette.tealDark,
            maxLines = 1,
        )
    }
}

@Composable
private fun CountSequenceObject(
    index: Int,
    objectId: String,
    objectAssetId: String,
    objectNameFa: String,
    wasTapped: Boolean,
    tappedOrder: Int?,
    enabled: Boolean,
    onTapObject: (String) -> Unit,
) {
    TactileMathToken(
        assetId = objectAssetId,
        objectNameFa = objectNameFa,
        objectOrdinal = index + 1,
        contentDescriptionFa = ActivityAccessibilityText.countSequenceObjectLabel(index + 1, objectNameFa),
        countLabelFa = tappedOrder?.toPersianDigits(),
        selected = wasTapped,
        enabled = enabled,
        onClick = { onTapObject(objectId) },
        modifier = Modifier.size(76.dp),
        minimumTouchTarget = 48.dp,
        glyphSize = 42.dp,
        selectedStateFa = ActivityAccessibilityText.countSequenceObjectState(true),
        unselectedStateFa = ActivityAccessibilityText.countSequenceObjectState(false),
    )
}

@Composable
private fun ScatteredCountObjects(
    objectIds: List<String>,
    objectAssetId: String,
    currentTappedIds: List<String>,
    isCurrentCorrect: Boolean,
    isInputEnabled: Boolean,
    onTapObject: (String) -> Unit,
    objectNameFa: String,
) {
    val itemSize = 76.dp
    val basePositions = listOf(
        0.02f to 0.05f, 0.72f to 0.04f, 0.34f to 0.38f, 0.04f to 0.70f,
        0.72f to 0.68f, 0.43f to 0.02f, 0.08f to 0.36f, 0.68f to 0.36f,
        0.38f to 0.72f, 0.88f to 0.28f,
    )
    val positions = if (objectIds.size <= basePositions.size) basePositions.take(objectIds.size) else {
        objectIds.indices.map { index ->
            val phase = (index * 0.6180339f) % 1f
            (0.04f + 0.86f * phase) to (0.08f + 0.78f * ((index * 0.381966f) % 1f))
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth().height(248.dp)) {
        val maxX = (maxWidth - itemSize).coerceAtLeast(0.dp)
        val maxY = (maxHeight - itemSize).coerceAtLeast(0.dp)
        objectIds.forEachIndexed { index, objectId ->
            val (xFraction, yFraction) = positions[index]
            Box(Modifier.offset(x = maxX * xFraction, y = maxY * yFraction)) {
                CountSequenceObject(
                    index = index,
                    objectId = objectId,
                    objectAssetId = objectAssetId,
                    objectNameFa = objectNameFa,
                    wasTapped = objectId in currentTappedIds,
                    tappedOrder = currentTappedIds.indexOf(objectId).takeIf { it >= 0 }?.plus(1),
                    enabled = !isCurrentCorrect && isInputEnabled && objectId !in currentTappedIds,
                    onTapObject = onTapObject,
                )
            }
        }
    }
}

@Composable
private fun CountTotalObject(
    objectAssetId: String,
    objectNameFa: String,
    touchSize: androidx.compose.ui.unit.Dp,
    glyphSize: androidx.compose.ui.unit.Dp,
) {
    Surface(
        modifier = Modifier.size(touchSize).clearAndSetSemantics {
            contentDescription = ActivityAccessibilityText.countableObjectLabel(objectNameFa)
        },
        shape = CircleShape,
        color = AdventurePalette.softGreen,
    ) {
        Box(contentAlignment = Alignment.Center) {
            CountingObjectToken(objectAssetId, Modifier.size(glyphSize))
        }
    }
}

@Composable
private fun StaggeredCountTotalObjects(objectCount: Int, objectAssetId: String, objectNameFa: String) {
    // The authored new-layout is a two-object row above a three-object row for this five-set.
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            repeat(2) { CountTotalObject(objectAssetId, objectNameFa, 56.dp, 34.dp) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(objectCount - 2) { CountTotalObject(objectAssetId, objectNameFa, 56.dp, 34.dp) }
        }
    }
}

private fun String.objectNameFa(): String = when (this) {
    "leaf.token" -> "برگ"
    "grid.point" -> "نقطه"
    else -> "مهره"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ObjectSetCard(label: String, count: Int, objectAssetId: String, modifier: Modifier = Modifier) {
    val objectNameFa = objectAssetId.objectNameFa()
    Card(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = ActivityAccessibilityText.objectSet(label, count, objectNameFa)
        },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.softGreen),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(label, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 5,
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                repeat(count) { CountingObjectToken(objectAssetId, Modifier.size(24.dp)) }
            }
            Text(count.toPersianDigits(), color = AdventurePalette.tealDark)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ObjectDots(count: Int, accessibleLabel: String, objectAssetId: String) {
    FlowRow(
        modifier = Modifier
            .widthIn(max = 110.dp)
            .clearAndSetSemantics {
                contentDescription = ActivityAccessibilityText.objectSet(accessibleLabel, count)
            },
        maxItemsInEachRow = 4,
        horizontalArrangement = Arrangement.Center,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        repeat(count) { CountingObjectToken(objectAssetId, Modifier.size(22.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NumberOptions(values: List<Int>, enabled: Boolean, onSelect: (Int) -> Unit) {
    if (values.size <= 3) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            values.forEach { value ->
                OutlinedButton(
                    onClick = { onSelect(value) },
                    enabled = enabled,
                    modifier = Modifier.weight(1f).heightIn(min = 60.dp),
                    shape = RoundedCornerShape(17.dp),
                ) { Text(value.toPersianDigits(), fontSize = 25.sp, fontWeight = FontWeight.Bold) }
            }
        }
    } else {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            values.forEach { value ->
                OutlinedButton(
                    onClick = { onSelect(value) },
                    enabled = enabled,
                    modifier = Modifier.widthIn(min = 76.dp).heightIn(min = 60.dp),
                    shape = RoundedCornerShape(17.dp),
                ) { Text(value.toPersianDigits(), fontSize = 24.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun PatternToken(value: String, compact: Boolean) {
    val label = when (value) {
        "leaf" -> "برگ"
        "star" -> "ستاره"
        "heart" -> "قلب"
        else -> "شکل"
    }
    Surface(
        modifier = Modifier.padding(horizontal = if (compact) 2.dp else 8.dp),
        shape = RoundedCornerShape(14.dp),
        color = AdventurePalette.softGreen,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 8.dp else 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PatternGlyph(value, Modifier.size(if (compact) 22.dp else 28.dp))
            Text(label, fontSize = if (compact) 14.sp else 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
