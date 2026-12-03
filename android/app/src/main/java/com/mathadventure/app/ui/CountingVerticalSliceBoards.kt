package com.mathadventure.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.ActivityAnswerEvaluator
import com.mathadventure.app.core.learning.ActivityResponse
import com.mathadventure.app.core.learning.ActivityPromptVisualContract
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.core.learning.ExpectedAnswer
import com.mathadventure.app.ui.theme.AdventurePalette

internal enum class CountingBoardMode { COUNT_SEQUENCE, COUNT_TOTAL }

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CountingBoard(
    objectIds: List<String>,
    objectAssetId: String,
    countedIds: List<String>,
    layoutVariant: String,
    mode: CountingBoardMode,
    onTapObject: ((String) -> Unit)?,
    objectNameFa: String,
) {
    require(objectIds.distinct().size == objectIds.size) {
        "CountingBoard requires unique object IDs."
    }
    require(
        if (layoutVariant == "five-plus") {
            mode == CountingBoardMode.COUNT_TOTAL && objectIds.size in 6..7
        } else {
            objectIds.size <= 5
        },
    ) {
        "CountingBoard requires at most five objects, except five-plus totals of six or seven."
    }
    require(objectAssetId in ActivityPromptVisualContract.objectAssetIds) {
        "Unsupported counting object asset: $objectAssetId"
    }
    val supportedLayouts = when (mode) {
        CountingBoardMode.COUNT_SEQUENCE -> ActivityPromptVisualContract.countSequenceLayouts
        CountingBoardMode.COUNT_TOTAL -> ActivityPromptVisualContract.countTotalLayouts
    }
    require(layoutVariant in supportedLayouts) {
        "Unsupported $mode counting board layout: $layoutVariant"
    }
    if (layoutVariant == "five-plus") {
        FivePlusBoard(totalCount = objectIds.size, assetId = objectAssetId)
        return
    }
    val displayIndices = if (layoutVariant == "scattered-not-overlapping") {
        listOf(2, 0, 3, 1, 4).filter { it < objectIds.size }
    } else {
        objectIds.indices.toList()
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softBlue,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        if (layoutVariant == "new-layout") {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    displayIndices.take(2).forEach { sourceIndex ->
                        BoardToken(objectIds, sourceIndex, objectAssetId, objectNameFa, countedIds, onTapObject, 0f)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    displayIndices.drop(2).forEach { sourceIndex ->
                        BoardToken(objectIds, sourceIndex, objectAssetId, objectNameFa, countedIds, onTapObject, 0f)
                    }
                }
            }
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                maxItemsInEachRow = 3,
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                displayIndices.forEachIndexed { displayIndex, sourceIndex ->
                    BoardToken(
                        objectIds = objectIds,
                        sourceIndex = sourceIndex,
                        assetId = objectAssetId,
                        objectNameFa = objectNameFa,
                        countedIds = countedIds,
                        onTapObject = onTapObject,
                        rotation = if (layoutVariant == "scattered-not-overlapping") listOf(-7f, 4f, 7f, -3f, 5f)[displayIndex] else 0f,
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardToken(
    objectIds: List<String>,
    sourceIndex: Int,
    assetId: String,
    objectNameFa: String,
    countedIds: List<String>,
    onTapObject: ((String) -> Unit)?,
    rotation: Float,
) {
    val id = objectIds[sourceIndex]
    CountableToken(
        objectOrdinal = sourceIndex + 1,
        assetId = assetId,
        objectNameFa = objectNameFa,
        counted = id in countedIds,
        onTap = onTapObject?.let { tap -> { tap(id) } },
        modifier = Modifier.rotate(rotation),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CountedTray(count: Int, objectNameFa: String, assetId: String) {
    require(count in 0..5)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = "$count ${objectNameFa} شمرده شده در سینی" },
        color = AdventurePalette.softGreen,
        shape = RoundedCornerShape(15.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text("${objectNameFa}های شمرده‌شده", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.tealDark)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                repeat(count) {
                    CountingObjectToken(assetId, Modifier.size(25.dp))
                }
            }
        }
    }
}

@Composable
internal fun CountableToken(
    objectOrdinal: Int,
    assetId: String,
    objectNameFa: String,
    counted: Boolean,
    onTap: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val clickAction = onTap?.takeUnless { counted }
    val isInteractive = clickAction != null
    val interactionModifier = clickAction?.let { action ->
        Modifier.clickable(role = Role.Button, onClick = action)
    } ?: Modifier
    Surface(
        modifier = modifier
            .size(72.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$objectNameFa ${objectOrdinal.toPersianDigits()}"
                if (isInteractive) role = Role.Button
                stateDescription = if (counted) "شمرده شده" else "هنوز شمرده نشده"
            }
            .then(interactionModifier),
        shape = CircleShape,
        color = if (counted) Color(0xFFD8F1E2) else AdventurePalette.surface,
        border = BorderStroke(if (counted) 2.dp else 1.dp, if (counted) AdventurePalette.teal else AdventurePalette.border),
        shadowElevation = if (counted) 1.dp else 3.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            CountingObjectToken(assetId, Modifier.size(42.dp))
            if (counted) {
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).size(23.dp),
                    shape = CircleShape,
                    color = AdventurePalette.tealDark,
                    contentColor = Color.White,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("✓", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun FiveFrame(
    filledCount: Int,
    modifier: Modifier = Modifier,
    assetId: String = "bead.teal",
) {
    require(filledCount in 0..5)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = "قاب پنج‌خانه‌ای؛ ${filledCount.toPersianDigits()} خانه پر از پنج خانه" },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(5) { index ->
            val filled = index < filledCount
            Surface(
                modifier = Modifier.weight(1f).aspectRatio(1f),
                color = if (filled) AdventurePalette.softGreen else AdventurePalette.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(2.dp, if (filled) AdventurePalette.teal else AdventurePalette.border),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (filled) CountingObjectToken(assetId, Modifier.size(25.dp))
                }
            }
        }
    }
}

@Composable
internal fun FingerModel(raisedFingers: Int, modifier: Modifier = Modifier) {
    require(raisedFingers in 0..5)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = "مدل پنج انگشت؛ ${raisedFingers.toPersianDigits()} انگشت نشان داده شده" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
            repeat(5) { index ->
                val active = index < raisedFingers
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height(if (active) 58.dp else 42.dp)
                        .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                        .background(if (active) Color(0xFFEAB98F) else Color(0xFFE7E2DC))
                        .border(1.dp, if (active) Color(0xFFC98F6A) else AdventurePalette.border, RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp)),
                )
            }
        }
        Box(
            modifier = Modifier
                .width(142.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFEAB98F))
                .border(1.dp, Color(0xFFC98F6A), RoundedCornerShape(18.dp)),
        )
    }
}

@Composable
internal fun PersianNumeralCard(value: Int, quantityLabel: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().semantics { contentDescription = "عدد ${value.toPersianDigits()}؛ $quantityLabel" },
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.softBlue),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(value.toPersianDigits(), fontSize = 62.sp, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark)
            Text(quantityLabel, style = MaterialTheme.typography.titleSmall, color = AdventurePalette.ink)
        }
    }
}

@Composable
internal fun NumberChoiceRow(values: List<Int>, selected: Int, enabled: Boolean, onChoose: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        values.forEach { value ->
            val isSelected = selected == value
            OutlinedButton(
                onClick = { onChoose(value) },
                enabled = enabled,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .semantics {
                        contentDescription = "عدد ${value.toPersianDigits()}"
                        stateDescription = if (isSelected) "انتخاب شده" else "انتخاب نشده"
                    },
                border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) AdventurePalette.teal else AdventurePalette.border),
                shape = RoundedCornerShape(15.dp),
            ) {
                Text(value.toPersianDigits(), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun FeedbackNotice(message: String, success: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (success) AdventurePalette.softGreen else AdventurePalette.softOrange,
        shape = RoundedCornerShape(15.dp),
    ) {
        Text(
            message,
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

internal fun evaluateUniqueTouchSet(expectedIds: List<String>, touchedIds: List<String>): EvaluationResult =
    ActivityAnswerEvaluator.evaluate(
        expected = ExpectedAnswer.UniqueIds(expectedIds.toSet()),
        response = ActivityResponse.OrderedIds(touchedIds),
    )

internal fun evaluateSelectedTotal(expected: Int, selected: Int): EvaluationResult =
    if (selected < 0) EvaluationResult.INCOMPLETE
    else ActivityAnswerEvaluator.evaluate(
        expected = ExpectedAnswer.NumericValue(setOf(expected)),
        response = ActivityResponse.NumericValue(selected),
    )
