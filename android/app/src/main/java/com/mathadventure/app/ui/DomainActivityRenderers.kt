@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.DataCategory
import com.mathadventure.app.core.learning.DataSortingEngine
import com.mathadventure.app.core.learning.SortItem
import com.mathadventure.app.core.learning.ObjectManipulationEngine
import com.mathadventure.app.core.learning.ObjectManipulationState
import com.mathadventure.app.core.learning.ObjectManipulationSnapshot
import com.mathadventure.app.core.learning.PairingEngine
import com.mathadventure.app.core.learning.PairingState
import com.mathadventure.app.core.learning.TallyBoardState
import com.mathadventure.app.core.learning.TallyEngine
import com.mathadventure.app.core.learning.StoryChoiceOption
import com.mathadventure.app.ui.theme.AdventurePalette
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun PairingBoard(
    leftLabel: String,
    leftCount: Int,
    rightLabel: String,
    rightCount: Int,
    assetId: String,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onComplete: (String) -> Unit,
) {
    val key = "$leftCount:$rightCount"
    val restoredParts = initialDraft.orEmpty().split('#', limit = 2)
    var encodedPairs by rememberSaveable(key, initialDraft) { mutableStateOf(restoredParts.getOrNull(1).orEmpty()) }
    var selectedLeft by rememberSaveable(key, initialDraft) { mutableStateOf(restoredParts.firstOrNull()?.toIntOrNull() ?: -1) }
    val usedLeft = mutableSetOf<Int>()
    val usedRight = mutableSetOf<Int>()
    val pairs = encodedPairs.split(';').mapNotNull { token ->
        val parts = token.split(':')
        val left = parts.getOrNull(0)?.toIntOrNull()
        val right = parts.getOrNull(1)?.toIntOrNull()
        if (parts.size != 2 || left == null || right == null ||
            left !in 0 until leftCount || right !in 0 until rightCount ||
            left in usedLeft || right in usedRight
        ) null else {
            usedLeft += left
            usedRight += right
            left to right
        }
    }.toMap()
    val state = PairingState(leftCount, rightCount, pairs)
    val selectedLeftIndex = selectedLeft.takeIf { it in 0 until leftCount && it !in pairs } ?: -1

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("اول یکی از دو طرف را انتخاب کن، سپس جفت آن را پیدا کن.", color = AdventurePalette.ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(leftLabel, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    repeat(leftCount) { index ->
                        PairItem(
                            label = "${leftLabel}، ${index + 1}", assetId = assetId,
                            selected = selectedLeftIndex == index, paired = index in pairs,
                            enabled = enabled,
                            onClick = {
                                if (index in pairs) {
                                    encodedPairs = (pairs - index).entries.joinToString(";") { "${it.key}:${it.value}" }
                                    onDraftChanged("$selectedLeft#$encodedPairs")
                                } else {
                                    selectedLeft = if (selectedLeftIndex == index) -1 else index
                                    onDraftChanged("$selectedLeft#$encodedPairs")
                                }
                            },
                        )
                    }
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(rightLabel, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    repeat(rightCount) { index ->
                        val isPaired = index in pairs.values
                        PairItem(
                            label = "${rightLabel}، ${index + 1}", assetId = assetId,
                            selected = false, paired = isPaired, enabled = enabled && selectedLeftIndex >= 0 && !isPaired,
                            onClick = {
                                if (selectedLeftIndex >= 0 && !isPaired) {
                                    val updated = PairingEngine.connect(state, selectedLeftIndex, index)
                                    if (updated != null) {
                                        encodedPairs = updated.pairs.entries.joinToString(";") { "${it.key}:${it.value}" }
                                        selectedLeft = -1
                                        onDraftChanged("-1#$encodedPairs")
                                    }
                                }
                            },
                        )
                    }
                }
            }
            if (pairs.isNotEmpty()) {
                Text("جفت‌های ساخته‌شده", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                pairs.entries.sortedBy { it.key }.forEach { (left, right) ->
                    PairConnector(
                        label = "${left + 1}  ↔  ${right + 1}",
                        enabled = enabled,
                        onRemove = {
                            encodedPairs = PairingEngine.disconnect(state, left).pairs.entries.joinToString(";") { "${it.key}:${it.value}" }
                            onDraftChanged("${selectedLeftIndex}#$encodedPairs")
                        },
                    )
                }
            }
            Text("${state.pairedCount.toPersianDigits()} جفت ساخته شد · ${state.unpairedLeft.size.toPersianDigits()} شیء در طرف اول و ${state.unpairedRight.size.toPersianDigits()} شیء در طرف دوم بدون جفت مانده‌اند", color = AdventurePalette.muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { encodedPairs = ""; selectedLeft = -1; onDraftChanged("") }, enabled = enabled && (pairs.isNotEmpty() || selectedLeftIndex >= 0), modifier = Modifier.weight(1f)) { Text("شروع دوباره") }
                androidx.compose.material3.Button(onClick = { onComplete(state.comparison) }, enabled = enabled && state.isComplete, modifier = Modifier.weight(1f)) { Text("ثبت مقایسه") }
            }
        }
    }
}

@Composable
private fun PairItem(
    label: String,
    assetId: String,
    selected: Boolean,
    paired: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(48.dp).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label; stateDescription = when { paired -> "جفت‌شده"; selected -> "انتخاب‌شده"; else -> "آزاد" } },
        color = when { paired -> AdventurePalette.softGreen; selected -> AdventurePalette.softOrange; else -> AdventurePalette.surface },
        shape = RoundedCornerShape(13.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (paired) AdventurePalette.teal else AdventurePalette.border),
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            CountingObjectToken(assetId, Modifier.size(27.dp))
            Text(if (paired) "  ✓" else if (selected) "  انتخاب شد" else "  لمس کن", color = AdventurePalette.ink, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun PairConnector(label: String, enabled: Boolean, onRemove: () -> Unit) {
    Surface(color = AdventurePalette.softGreen, shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
            androidx.compose.material3.TextButton(
                onClick = onRemove,
                enabled = enabled,
                modifier = Modifier.height(48.dp),
            ) { Text("اصلاح") }
        }
    }
}

@Composable
internal fun FiveFrameBoard(count: Int, assetId: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(5) { index ->
            Surface(
                modifier = Modifier.size(54.dp).padding(2.dp),
                color = if (index < count) AdventurePalette.softGreen else AdventurePalette.cream,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (index < count) CountingObjectToken(assetId, Modifier.size(30.dp))
                }
            }
        }
    }
}

@Composable
internal fun FingerModelBoard(count: Int) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
            .semantics { contentDescription = "مدل دو دست؛ ${count.toPersianDigits()} انگشت بالا است" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Bottom) {
            repeat(2) { handIndex ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(if (handIndex == 0) "دست اول" else "دست دوم", style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted)
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        val heights = listOf(30, 42, 48, 40, 28)
                        repeat(5) { fingerIndex ->
                            val firstHandCount = (count + 1) / 2
                            val secondHandCount = count / 2
                            val raised = if (handIndex == 0) fingerIndex < firstHandCount else fingerIndex < secondHandCount
                            Box(Modifier.width(23.dp).height((heights[fingerIndex] + 18).dp), contentAlignment = Alignment.BottomCenter) {
                                Surface(
                                    modifier = Modifier.width(17.dp).height(heights[fingerIndex].dp),
                                    color = if (raised) AdventurePalette.orange else AdventurePalette.border,
                                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 7.dp, bottomEnd = 7.dp),
                                ) {}
                                Surface(
                                    modifier = Modifier.align(Alignment.BottomCenter).size(19.dp),
                                    color = if (raised) AdventurePalette.orange else AdventurePalette.border,
                                    shape = CircleShape,
                                ) {}
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier.width(118.dp).height(17.dp),
                        color = AdventurePalette.softOrange,
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
                    ) {}
                }
            }
        }
    }
}

@Composable
internal fun SubitizingDotsBoard(count: Int, assetId: String) {
    val positions = when (count) {
        1 -> listOf(4)
        2 -> listOf(1, 7)
        3 -> listOf(1, 4, 7)
        4 -> listOf(0, 2, 6, 8)
        5 -> listOf(0, 2, 4, 6, 8)
        else -> (0 until count.coerceAtMost(9)).toList()
    }
    Column(
        modifier = Modifier.fillMaxWidth().height(150.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        repeat(3) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                repeat(3) { col ->
                    val index = row * 3 + col
                    Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                        if (index in positions) CountingObjectToken(assetId, Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun DataGridBoard(
    categories: List<DataCategory>,
    visualMode: String,
    targetCategoryId: String,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmitCount: (Int) -> Unit,
    showPromptText: Boolean = true,
) {
    val key = categories.joinToString("|") { "${it.categoryId}:${it.count}" } + visualMode
    val initialCounts = initialDraft?.takeIf { encoded -> encoded.split(',').size == categories.size }
        ?: List(categories.size) { 0 }.joinToString(",")
    var encodedCounts by rememberSaveable(key, initialDraft) { mutableStateOf(initialCounts) }
    val counts = encodedCounts.split(',').mapNotNull(String::toIntOrNull).let { values ->
        if (values.size == categories.size && values.all { it in 0..5 }) values else List(categories.size) { 0 }
    }
    val state = TallyBoardState(counts, maxPerCategory = 5)
    val isComplete = TallyEngine.isMatching(state, categories.map { it.count })

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (showPromptText) Text("اشیا را بشمار و جدول را با خانه یا چوب‌خط بساز.", color = AdventurePalette.ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            categories.forEachIndexed { rowIndex, item ->
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.labelFa, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                            repeat(item.count.coerceAtMost(5)) { index ->
                                CountingObjectToken(
                                    if (item.categoryId.contains("leaf", ignoreCase = true) || item.labelFa.contains("برگ")) "leaf.token" else "bead.teal",
                                    Modifier.size(19.dp),
                                )
                            }
                            Text("مجموعهٔ اشیا", color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (visualMode == "tally") {
                        TallyGroup(state.countAt(rowIndex))
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(5) { cell ->
                                DataCell(
                                    modifier = Modifier.weight(1f),
                                    index = cell + 1,
                                    filled = cell < state.countAt(rowIndex),
                                    enabled = enabled,
                                    onClick = {
                                        val next = if (state.countAt(rowIndex) == cell + 1) cell else cell + 1
                                        val updated = counts.toMutableList().also { it[rowIndex] = next }
                                        encodedCounts = updated.joinToString(",")
                                        onDraftChanged(encodedCounts)
                                    },
                                )
                            }
                        }
                    }
                    TallyInput(
                        value = state.countAt(rowIndex),
                        enabled = enabled,
                        onDecrease = {
                            encodedCounts = TallyEngine.remove(state, rowIndex).counts.joinToString(",")
                            onDraftChanged(encodedCounts)
                        },
                        onIncrease = {
                            encodedCounts = TallyEngine.add(state, rowIndex).counts.joinToString(",")
                            onDraftChanged(encodedCounts)
                        },
                    )
                }
                if (rowIndex < categories.lastIndex) androidx.compose.material3.HorizontalDivider(color = AdventurePalette.border)
            }
            val targetIndex = categories.indexOfFirst { it.categoryId == targetCategoryId }.coerceAtLeast(0)
            TallyResult(
                label = "مقدار ردیف ${categories.getOrNull(targetIndex)?.labelFa.orEmpty()}",
                value = state.countAt(targetIndex),
                isComplete = isComplete,
            )
            if (!isComplete) {
                Text("هنوز همهٔ ردیف‌ها با مجموعهٔ اشیا برابر نیستند. می‌توانی تعداد هر ردیف را اصلاح کنی.", color = AdventurePalette.muted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            }
            androidx.compose.material3.Button(
                onClick = { onSubmitCount(state.countAt(targetIndex)) },
                enabled = enabled && isComplete,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(15.dp),
            ) { Text("ثبت جدول و پاسخ") }
        }
    }
}

@Composable
private fun DataCell(modifier: Modifier, index: Int, filled: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(48.dp).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "خانهٔ ${index.toPersianDigits()}"; stateDescription = if (filled) "پر" else "خالی" },
        color = if (filled) AdventurePalette.teal else AdventurePalette.surface,
        shape = RoundedCornerShape(7.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
    ) { Box(contentAlignment = Alignment.Center) { Text(if (filled) "✓" else "", color = Color.White) } }
}

@Composable
private fun TallyGroup(count: Int) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
        TallyEngine.groupsOfFive(count).forEach { groupSize ->
            Canvas(Modifier.width(52.dp).height(34.dp).semantics { contentDescription = "گروه چوب‌خط با ${groupSize.toPersianDigits()} نشانه" }) {
                val left = 7.dp.toPx()
                val spacing = 8.dp.toPx()
                val top = 4.dp.toPx()
                val bottom = size.height - 4.dp.toPx()
                repeat(minOf(groupSize, 4)) { index ->
                    val x = left + spacing * index
                    drawLine(AdventurePalette.tealDark, Offset(x, top), Offset(x, bottom), strokeWidth = 2.2.dp.toPx())
                }
                if (groupSize == 5) drawLine(Color(0xFFB76B32), Offset(left - 2.dp.toPx(), bottom - 1.dp.toPx()), Offset(left + spacing * 3 + 2.dp.toPx(), top + 1.dp.toPx()), strokeWidth = 2.8.dp.toPx())
            }
        }
    }
}

@Composable
private fun TallyInput(value: Int, enabled: Boolean, onDecrease: () -> Unit, onIncrease: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = onDecrease, enabled = enabled && value > 0, modifier = Modifier.size(48.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) { Text("−", fontSize = 22.sp) }
        Text("${value.toPersianDigits()} نشانه", modifier = Modifier.padding(horizontal = 16.dp), color = AdventurePalette.ink, fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = onIncrease, enabled = enabled && value < 5, modifier = Modifier.size(48.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) { Text("+", fontSize = 22.sp) }
    }
}

@Composable
private fun TallyResult(label: String, value: Int, isComplete: Boolean) {
    Surface(color = if (isComplete) AdventurePalette.softGreen else AdventurePalette.softOrange, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = AdventurePalette.ink)
            Text(value.toPersianDigits(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
internal fun PatternStrip(sequence: List<String>, repeatingUnit: List<String>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (repeatingUnit.isNotEmpty()) {
            Text("واحد تکرار را پیدا کن", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.tealDark)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            maxItemsInEachRow = 5,
        ) {
            sequence.forEachIndexed { index, value ->
                val inFirstUnit = index < repeatingUnit.size
                Surface(
                    color = if (inFirstUnit) AdventurePalette.softOrange else AdventurePalette.softGreen,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        if (inFirstUnit) 2.dp else 1.dp,
                        if (inFirstUnit) AdventurePalette.orange else AdventurePalette.border,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        PatternGlyph(value, Modifier.size(25.dp))
                        Text(value.toPatternNameFa(), style = MaterialTheme.typography.labelSmall, color = AdventurePalette.ink)
                    }
                }
            }
        }
        if (repeatingUnit.isNotEmpty()) {
            RepeatUnitHighlighter(repeatingUnit)
        }
    }
}

@Composable
internal fun RepeatUnitHighlighter(repeatingUnit: List<String>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("واحد تکرار:", style = MaterialTheme.typography.labelSmall, color = AdventurePalette.tealDark)
        Spacer(Modifier.width(6.dp))
        repeatingUnit.forEach { value ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                PatternGlyph(value, Modifier.size(19.dp))
                Text(value.toPatternNameFa(), style = MaterialTheme.typography.labelSmall, color = AdventurePalette.ink)
            }
            Spacer(Modifier.width(5.dp))
        }
    }
}

@Composable
internal fun PatternChoiceBoard(
    options: List<String>,
    answerLabels: Map<String, String> = emptyMap(),
    enabled: Boolean,
    onSelect: (String) -> Unit,
    selectionKey: String = "",
) {
    var selectedOption by rememberSaveable(selectionKey, options.joinToString("|")) { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Text("کدام گزینه ادامهٔ الگو را نشان می‌دهد؟", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.muted)
        options.forEachIndexed { index, option ->
            val selected = selectedOption == option
            val background by animateColorAsState(
                if (selected) AdventurePalette.softGreen else AdventurePalette.surface,
                label = "pattern-choice-background",
            )
            val outline by animateColorAsState(
                if (selected) AdventurePalette.teal else AdventurePalette.border,
                label = "pattern-choice-outline",
            )
            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
                    .semantics {
                        contentDescription = "گزینهٔ ${(index + 1).toPersianDigits()}: ${answerLabels[option] ?: option.toPatternNameFa()}"
                        role = Role.Button
                        stateDescription = if (selected) "انتخاب‌شده" else "انتخاب‌نشده"
                    }
                    .clickable(enabled = enabled, role = Role.Button) {
                        selectedOption = option
                        onSelect(option)
                    },
                color = background,
                shape = RoundedCornerShape(17.dp),
                border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, outline),
                shadowElevation = if (selected) 2.dp else 0.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(color = AdventurePalette.softBlue, shape = RoundedCornerShape(12.dp)) {
                        Box(Modifier.padding(7.dp).size(32.dp), contentAlignment = Alignment.Center) {
                            if (option in setOf("leaf", "star", "heart")) {
                                PatternGlyph(option, Modifier.size(30.dp))
                            } else {
                                Text((index + 1).toPersianDigits(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        }
                    }
                    Text(
                        answerLabels[option] ?: "${option.toPatternNameFa()} می‌آید",
                        modifier = Modifier.weight(1f),
                        color = AdventurePalette.ink,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (selected) Text("✓", color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
        }
    }
}

private fun String.toPatternNameFa(): String = when (this) {
    "leaf" -> "برگ"
    "star" -> "ستاره"
    "heart" -> "قلب"
    else -> "شکل"
}

private fun ObjectManipulationState.toCombineDraft(): String {
    fun encode(first: List<String>, second: List<String>, combined: List<String>): String =
        listOf(first.joinToString(","), second.joinToString(","), combined.joinToString(",")).joinToString("|")
    val current = encode(firstGroup, secondGroup, combinedGroup)
    val history = undoSnapshots.map { encode(it.firstGroup, it.secondGroup, it.combinedGroup) }
    return (listOf(current) + history).joinToString("~")
}

private fun decodeCombineDraft(base: ObjectManipulationState, draft: String?): ObjectManipulationState {
    if (draft.isNullOrBlank()) return base
    val expectedIds = (base.firstGroup + base.secondGroup).toSet()
    fun parseState(value: String): Triple<List<String>, List<String>, List<String>>? {
        val parts = value.split('|', limit = 3)
        if (parts.size != 3) return null
        val groups = parts.map { part -> part.split(',').filter(String::isNotBlank) }
        val all = groups.flatten()
        if (all.size != expectedIds.size || all.toSet() != expectedIds) return null
        return Triple(groups[0], groups[1], groups[2])
    }
    val segments = draft.split('~')
    val current = parseState(segments.first()) ?: return base
    val snapshots = segments.drop(1).mapNotNull(::parseState).map { (first, second, combined) ->
        ObjectManipulationSnapshot(first, second, combined, emptyList())
    }
    return ObjectManipulationState(
        firstGroup = current.first,
        secondGroup = current.second,
        combinedGroup = current.third,
        undoSnapshots = snapshots,
    )
}

@Composable
internal fun CombineGroupsBoard(
    firstCount: Int,
    secondCount: Int,
    objectAssetId: String,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmitNumber: (Int) -> Unit,
) {
    val base = remember(firstCount, secondCount) { ObjectManipulationEngine.createCombine(firstCount, secondCount) }
    var encodedState by rememberSaveable(firstCount, secondCount, initialDraft) {
        mutableStateOf(initialDraft ?: base.toCombineDraft())
    }
    var selectedMoveId by rememberSaveable(firstCount, secondCount, initialDraft) { mutableStateOf("") }
    val state = decodeCombineDraft(base, encodedState)
    fun commit(next: ObjectManipulationState) {
        encodedState = next.toCombineDraft()
        selectedMoveId = ""
        onDraftChanged(encodedState)
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("مهره را لمس کن، سپس مقصدش را انتخاب کن. می‌توانی گروه‌ها را جابه‌جا یا با هم ترکیب کنی.", color = AdventurePalette.ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ObjectGroup(
                modifier = Modifier.weight(1f), label = "گروه اول", ids = state.firstGroup,
                assetId = objectAssetId, enabled = enabled, selectedId = selectedMoveId,
            ) { id -> selectedMoveId = if (selectedMoveId == id) "" else id }
            ObjectGroup(
                modifier = Modifier.weight(1f), label = "گروه دوم", ids = state.secondGroup,
                assetId = objectAssetId, enabled = enabled, selectedId = selectedMoveId,
            ) { id -> selectedMoveId = if (selectedMoveId == id) "" else id }
        }
        if (selectedMoveId.isNotBlank()) {
            Text("مهرهٔ انتخاب‌شده: $selectedMoveId", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedButton(
                    onClick = { commit(ObjectManipulationEngine.moveBetweenGroups(state, selectedMoveId)) },
                    enabled = enabled && (selectedMoveId in state.firstGroup || selectedMoveId in state.secondGroup),
                    modifier = Modifier.weight(1f),
                ) { Text("گروه دیگر") }
                androidx.compose.material3.Button(
                    onClick = { commit(ObjectManipulationEngine.moveToCombined(state, selectedMoveId)) },
                    enabled = enabled && (selectedMoveId in state.firstGroup || selectedMoveId in state.secondGroup),
                    modifier = Modifier.weight(1f),
                ) { Text("سینی مشترک") }
            }
        }
        ObjectGroup(
            modifier = Modifier.fillMaxWidth(), label = "سینی مشترک", ids = state.combinedGroup,
            assetId = objectAssetId, enabled = enabled, selectedId = "",
        ) { id -> commit(ObjectManipulationEngine.returnToSourceGroup(state, id)) }
        Text("${state.combinedGroup.size.toPersianDigits()} از ${state.totalCount.toPersianDigits()} مهره در سینی مشترک", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            OutlinedButton(
                onClick = { commit(ObjectManipulationEngine.combineAll(state)) },
                enabled = enabled && (state.firstGroup.isNotEmpty() || state.secondGroup.isNotEmpty()),
                modifier = Modifier.weight(1f),
            ) { Text("ترکیب همه") }
            OutlinedButton(
                onClick = { commit(ObjectManipulationEngine.undo(state)) },
                enabled = enabled && state.undoSnapshots.isNotEmpty(),
                modifier = Modifier.weight(1f),
            ) { Text("بازگردانی") }
            OutlinedButton(
                onClick = { commit(ObjectManipulationEngine.resetCombine(state)) },
                enabled = enabled && encodedState != base.toCombineDraft(),
                modifier = Modifier.weight(1f),
            ) { Text("بازنشانی") }
        }
        androidx.compose.material3.Button(
            onClick = { onSubmitNumber(state.totalCount) },
            enabled = enabled && state.firstGroup.isEmpty() && state.secondGroup.isEmpty() && state.combinedGroup.size == state.totalCount,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text("ترکیب کامل شد؛ ثبت تعداد") }
    }
}

@Composable
private fun ObjectGroup(
    modifier: Modifier,
    label: String,
    ids: List<String>,
    assetId: String,
    enabled: Boolean,
    selectedId: String,
    onTap: (String) -> Unit,
) {
    Card(modifier = modifier, shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream)) {
        Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.Center, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ids.forEach { id ->
                    Surface(
                        modifier = Modifier.padding(2.dp).size(48.dp).clickable(enabled = enabled, role = Role.Button) { onTap(id) }
                            .semantics { contentDescription = "مهرهٔ $id در $label"; stateDescription = if (selectedId == id) "انتخاب شده" else "انتخاب نشده" },
                        color = if (selectedId == id) AdventurePalette.softOrange else AdventurePalette.softGreen,
                        shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (selectedId == id) AdventurePalette.orange else AdventurePalette.border),
                    ) { Box(contentAlignment = Alignment.Center) { CountingObjectToken(assetId, Modifier.size(28.dp)) } }
                }
                if (ids.isEmpty()) Text("خالی", color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

private fun ObjectManipulationState.toRemovalDraft(): String {
    fun encode(snapshot: ObjectManipulationSnapshot): String = listOf(
        snapshot.firstGroup.joinToString(","),
        snapshot.secondGroup.joinToString(","),
        snapshot.combinedGroup.joinToString(","),
        snapshot.removedItems.joinToString(","),
    ).joinToString("|")
    val current = encode(ObjectManipulationSnapshot(firstGroup, secondGroup, combinedGroup, removedItems))
    return (listOf(current) + undoSnapshots.map(::encode)).joinToString("~")
}

private fun decodeRemovalDraft(base: ObjectManipulationState, draft: String?): ObjectManipulationState {
    if (draft.isNullOrBlank()) return base
    val expectedIds = base.firstGroup.toSet()
    fun parse(value: String): ObjectManipulationSnapshot? {
        val groups = value.split('|', limit = 4)
        if (groups.size != 4) return null
        val parsed = groups.map { it.split(',').filter(String::isNotBlank) }
        val all = parsed.flatten()
        if (all.size != expectedIds.size || all.distinct().size != all.size || all.toSet() != expectedIds) return null
        return ObjectManipulationSnapshot(parsed[0], parsed[1], parsed[2], parsed[3])
    }
    val snapshots = draft.split('~').mapNotNull(::parse)
    val current = snapshots.firstOrNull() ?: return base
    return ObjectManipulationState(
        firstGroup = current.firstGroup,
        secondGroup = current.secondGroup,
        combinedGroup = current.combinedGroup,
        removedItems = current.removedItems,
        undoSnapshots = snapshots.drop(1),
    )
}

@Composable
internal fun RemoveObjectsBoard(
    totalCount: Int,
    removedCount: Int,
    objectAssetId: String,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmitNumber: (Int) -> Unit,
) {
    val base = remember(totalCount) { ObjectManipulationEngine.createRemoval(totalCount) }
    var encodedState by rememberSaveable(totalCount, initialDraft) { mutableStateOf(initialDraft ?: base.toRemovalDraft()) }
    val state = decodeRemovalDraft(base, encodedState)
    fun commit(next: ObjectManipulationState) {
        encodedState = next.toRemovalDraft()
        onDraftChanged(encodedState)
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("برای برداشتن، هر مهره را لمس کن. برای اصلاح، مهرهٔ برداشته‌شده را لمس کن.", color = AdventurePalette.ink, textAlign = TextAlign.Center)
        Text("مهره‌های باقی‌مانده", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.Center, verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
            state.firstGroup.forEach { id ->
                Surface(
                    modifier = Modifier.padding(3.dp).size(48.dp).clickable(enabled = enabled, role = Role.Button) {
                        commit(ObjectManipulationEngine.remove(state, id))
                    }.semantics { contentDescription = "برداشتن مهره $id" },
                    color = AdventurePalette.softGreen,
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
                ) { Box(contentAlignment = Alignment.Center) { CountingObjectToken(objectAssetId, Modifier.size(32.dp)) } }
            }
            if (state.firstGroup.isEmpty()) Text("همهٔ مهره‌ها برداشته شده‌اند.", color = AdventurePalette.muted)
        }
        if (state.removedItems.isNotEmpty()) {
            Text("برداشته‌شده‌ها؛ لمس کن تا برگردند", color = AdventurePalette.muted, style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.Center, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                state.removedItems.forEach { id ->
                    Surface(
                        modifier = Modifier.padding(3.dp).size(48.dp).clickable(enabled = enabled, role = Role.Button) {
                            commit(ObjectManipulationEngine.restoreRemoved(state, id))
                        }.semantics { contentDescription = "بازگرداندن مهره $id" },
                        color = AdventurePalette.softOrange.copy(alpha = 0.55f), shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.orange),
                    ) { Box(contentAlignment = Alignment.Center) { CountingObjectToken(objectAssetId, Modifier.size(30.dp)) } }
                }
            }
        }
        TallyResult("تعداد باقی‌مانده", state.remainingCount, state.removedItems.size == removedCount)
        Text(
            "${state.removedItems.size.toPersianDigits()} از ${removedCount.toPersianDigits()} مهره برداشته شده · ${state.remainingCount.toPersianDigits()} مهره مانده",
            color = AdventurePalette.tealDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { commit(ObjectManipulationEngine.undo(state)) },
                enabled = enabled && state.undoSnapshots.isNotEmpty(),
                modifier = Modifier.weight(1f),
            ) { Text("برگرداندن آخرین تغییر") }
            OutlinedButton(
                onClick = { commit(ObjectManipulationEngine.resetRemoval(state)) },
                enabled = enabled && state.removedItems.isNotEmpty(),
                modifier = Modifier.weight(1f),
            ) { Text("بازنشانی") }
        }
        androidx.compose.material3.Button(
            onClick = { onSubmitNumber(state.remainingCount) },
            enabled = enabled && state.removedItems.size == removedCount,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text("ثبت تعداد باقی‌مانده") }
    }
}

@Composable
internal fun ShapeQuestionBoard(
    shapeId: String,
    questionMode: String,
    answerOptions: List<String>,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onSelect: (String) -> Unit,
) {
    if (questionMode == "sides" || questionMode == "corners") {
        ShapeFeatureHighlighter(
            shapeId = shapeId,
            feature = questionMode,
            enabled = enabled,
            initialDraft = initialDraft,
            onDraftChanged = onDraftChanged,
            onSubmit = onSelect,
        )
    } else {
        ShapeGlyph(shapeId, Modifier.size(width = 150.dp, height = 116.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            answerOptions.forEach { option ->
                val label = when (option) {
                    "triangle" -> "مثلث"
                    "square" -> "مربع"
                    "circle" -> "دایره"
                    "rectangle" -> "مستطیل"
                    else -> option.toIntOrNull()?.toPersianDigits() ?: option
                }
                AccessibleChoice(labelFa = label, selected = false, enabled = enabled, onClick = { onSelect(option) })
            }
        }
    }
}

@Composable
private fun ShapeFeatureHighlighter(shapeId: String, feature: String, enabled: Boolean, initialDraft: String?, onDraftChanged: (String) -> Unit, onSubmit: (String) -> Unit) {
    val total = when (shapeId) {
        "triangle" -> 3
        "square", "rectangle" -> 4
        "circle" -> 0
        else -> 0
    }
    val featureLabel = if (feature == "sides") "ضلع" else "گوشه"
    var selectedEncoded by rememberSaveable(shapeId, feature, initialDraft) { mutableStateOf(initialDraft.orEmpty()) }
    val selected = selectedEncoded.split(',').mapNotNull(String::toIntOrNull).filter { it in 0 until total }.toSet()
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ShapeFeatureGlyph(shapeId = shapeId, feature = feature, selectedIndices = selected)
        Text("هر $featureLabel را روی شکل لمس کن تا پررنگ شود.", color = AdventurePalette.ink, textAlign = TextAlign.Center)
        repeat(total) { index ->
            AccessibleChoice(
                labelFa = "$featureLabel ${index + 1}",
                selected = index in selected,
                enabled = enabled,
                onClick = {
                    val next = if (index in selected) selected - index else selected + index
                    selectedEncoded = next.sorted().joinToString(",")
                    onDraftChanged(selectedEncoded)
                },
            )
        }
        if (total == 0) Text("این شکل $featureLabel ندارد.", color = AdventurePalette.muted, textAlign = TextAlign.Center)
        Text("${selected.size.toPersianDigits()} از ${total.toPersianDigits()} $featureLabel انتخاب شد", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { selectedEncoded = ""; onDraftChanged("") }, enabled = enabled && selected.isNotEmpty(), modifier = Modifier.weight(1f)) { Text("پاک کردن") }
            androidx.compose.material3.Button(onClick = { onSubmit(selected.size.toString()) }, enabled = enabled && selected.size == total, modifier = Modifier.weight(1f)) { Text("ثبت تعداد") }
        }
    }
}

@Composable
private fun ShapeFeatureGlyph(shapeId: String, feature: String, selectedIndices: Set<Int>) {
    val points = when (shapeId) {
        "triangle" -> listOf(Offset(0.5f, 0.12f), Offset(0.12f, 0.88f), Offset(0.88f, 0.88f))
        "square" -> listOf(Offset(0.18f, 0.15f), Offset(0.82f, 0.15f), Offset(0.82f, 0.85f), Offset(0.18f, 0.85f))
        else -> listOf(Offset(0.13f, 0.2f), Offset(0.87f, 0.2f), Offset(0.87f, 0.8f), Offset(0.13f, 0.8f))
    }
    Canvas(Modifier.fillMaxWidth().height(128.dp).semantics {
        contentDescription = when (shapeId) { "triangle" -> "مثلث"; "square" -> "مربع"; else -> "مستطیل" } + " با ${selectedIndices.size.toPersianDigits()} ${featureLabelFa(feature)} مشخص‌شده"
    }) {
        if (shapeId == "circle") {
            drawCircle(color = AdventurePalette.tealDark, radius = size.minDimension * 0.36f, style = Stroke(width = 4.dp.toPx()))
        } else {
            val pixelPoints = points.map { Offset(it.x * size.width, it.y * size.height) }
            val path = Path().apply {
                moveTo(pixelPoints.first().x, pixelPoints.first().y)
                pixelPoints.drop(1).forEach { lineTo(it.x, it.y) }
                close()
            }
            drawPath(path, AdventurePalette.tealDark, style = Stroke(width = 4.dp.toPx()))
            if (feature == "sides") {
                pixelPoints.indices.forEach { index ->
                    if (index in selectedIndices) {
                        val start = pixelPoints[index]
                        val end = pixelPoints[(index + 1) % pixelPoints.size]
                        drawLine(AdventurePalette.orange, start, end, strokeWidth = 7.dp.toPx())
                    }
                }
            } else {
                pixelPoints.forEachIndexed { index, point ->
                    if (index in selectedIndices) drawCircle(AdventurePalette.orange, radius = 9.dp.toPx(), center = point)
                }
            }
        }
    }
}

private fun featureLabelFa(feature: String): String = if (feature == "sides") "ضلع" else "گوشه"

@Composable
internal fun NumberPathBoard(
    shownNumber: Int,
    relationLabel: String,
    answerOptions: List<Int>,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
) {
    var selectedValue by rememberSaveable(shownNumber, answerOptions.joinToString("|")) { mutableStateOf(-1) }
    Column(
        Modifier.fillMaxWidth().animateContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("روی عدد درست در مسیر بزن", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.muted, textAlign = TextAlign.Center)
        Text("کدام عدد $relationLabel ${shownNumber.toPersianDigits()} است؟", style = MaterialTheme.typography.titleSmall, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            answerOptions.sorted().forEachIndexed { index, value ->
                if (index > 0) {
                    Text("—", color = AdventurePalette.muted, modifier = Modifier.padding(horizontal = 3.dp))
                }
                val selected = selectedValue == value
                val background by animateColorAsState(
                    if (selected) AdventurePalette.softGreen else if (value == shownNumber) AdventurePalette.softOrange else AdventurePalette.surface,
                    label = "number-path-node",
                )
                val borderColor by animateColorAsState(
                    if (selected) AdventurePalette.teal else AdventurePalette.border,
                    label = "number-path-border",
                )
                Surface(
                    modifier = Modifier
                        .size(58.dp)
                        .semantics {
                            contentDescription = "عدد ${value.toPersianDigits()} روی مسیر"
                            role = Role.Button
                            stateDescription = when { selected -> "انتخاب‌شده"; value == shownNumber -> "عدد داده‌شده"; else -> "برای انتخاب لمس کن" }
                        }
                        .clickable(enabled = enabled) {
                            selectedValue = value
                            onSelect(value)
                        },
                    color = background,
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
                    shadowElevation = if (selected) 3.dp else 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(value.toPersianDigits(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }
            }
        }
        Text("می‌توانی هر عدد را لمس کنی؛ لازم نیست عجله کنی.", style = MaterialTheme.typography.bodySmall, color = AdventurePalette.muted)
    }
}


@Composable
internal fun ShapeGlyph(shapeId: String, modifier: Modifier = Modifier) {
    Canvas(modifier.semantics { contentDescription = shapeId.toShapeNameFa() }) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val fill = AdventurePalette.softBlue
        val stroke = AdventurePalette.tealDark
        when (shapeId) {
            "circle" -> {
                drawCircle(fill, radius = minOf(size.width, size.height) * 0.34f)
                drawCircle(stroke, radius = minOf(size.width, size.height) * 0.34f, style = Stroke(width = 4.dp.toPx()))
            }
            "triangle" -> {
                val path = Path().apply {
                    moveTo(cx, size.height * 0.16f)
                    lineTo(size.width * 0.16f, size.height * 0.84f)
                    lineTo(size.width * 0.84f, size.height * 0.84f)
                    close()
                }
                drawPath(path, fill)
                drawPath(path, stroke, style = Stroke(width = 4.dp.toPx()))
            }
            "square" -> {
                val left = size.width * 0.2f
                val top = size.height * 0.16f
                val w = size.width * 0.6f
                val h = size.height * 0.68f
                drawRect(fill, topLeft = Offset(left, top), size = androidx.compose.ui.geometry.Size(w, h))
                drawRect(stroke, topLeft = Offset(left, top), size = androidx.compose.ui.geometry.Size(w, h), style = Stroke(width = 4.dp.toPx()))
            }
            "rectangle" -> {
                val left = size.width * 0.1f
                val top = size.height * 0.28f
                val w = size.width * 0.8f
                val h = size.height * 0.44f
                drawRect(fill, topLeft = Offset(left, top), size = androidx.compose.ui.geometry.Size(w, h))
                drawRect(stroke, topLeft = Offset(left, top), size = androidx.compose.ui.geometry.Size(w, h), style = Stroke(width = 4.dp.toPx()))
            }
        }
    }
}

@Composable
internal fun StoryChoiceBoard(
    storyFa: String,
    questionFa: String,
    options: List<StoryChoiceOption>,
    enabled: Boolean,
    onSelect: (String) -> Unit,
    showPromptText: Boolean = true,
) {
    var selectedOption by rememberSaveable(storyFa, questionFa, options.joinToString("|") { it.optionId }) {
        mutableStateOf("")
    }
    Column(Modifier.fillMaxWidth().animateContentSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (showPromptText) {
            Surface(color = AdventurePalette.softOrange, shape = RoundedCornerShape(18.dp)) {
                Text(storyFa, modifier = Modifier.fillMaxWidth().padding(14.dp), color = AdventurePalette.ink, textAlign = TextAlign.Center)
            }
            Text(questionFa, style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
        }
        options.forEach { option ->
            val symbol = when (option.visualType) {
                "combine" -> "+"
                "remove" -> "−"
                "equal" -> "="
                "not_equal" -> "≠"
                "greater_than" -> ">"
                "less_than" -> "<"
                else -> "•"
            }
            val selected = selectedOption == option.optionId
            val background by animateColorAsState(
                if (selected) AdventurePalette.softGreen else AdventurePalette.surface,
                label = "story-choice-background",
            )
            val outline by animateColorAsState(
                if (selected) AdventurePalette.teal else AdventurePalette.border,
                label = "story-choice-outline",
            )
            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = 66.dp)
                    .semantics {
                        contentDescription = "$symbol، ${option.labelFa}"
                        role = Role.Button
                        stateDescription = if (selected) "انتخاب‌شده" else "انتخاب‌نشده"
                    }
                    .clickable(enabled = enabled, role = Role.Button) {
                        selectedOption = option.optionId
                        onSelect(option.optionId)
                    },
                color = background,
                shape = RoundedCornerShape(17.dp),
                border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, outline),
                shadowElevation = if (selected) 2.dp else 0.dp,
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(color = AdventurePalette.softBlue, shape = CircleShape) {
                        Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) { Text(symbol, fontSize = 25.sp, color = AdventurePalette.tealDark, textAlign = TextAlign.Center) }
                    }
                    Text(option.labelFa, modifier = Modifier.weight(1f), color = AdventurePalette.ink, textAlign = TextAlign.Start)
                    if (selected) Text("✓", color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}


@Composable
internal fun CategorySortingBoard(
    itemAssetId: String,
    itemLabelFa: String,
    questionFa: String,
    categories: List<Pair<String, String>>,
    items: List<SortItem> = emptyList(),
    enabled: Boolean,
    initialDraft: String? = null,
    onDraftChanged: (String) -> Unit = {},
    onSelect: (String) -> Unit,
    showPromptText: Boolean = true,
) {
    if (items.isEmpty()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.softGreen,
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CountingObjectToken(itemAssetId, Modifier.size(48.dp))
                Text(itemLabelFa, style = MaterialTheme.typography.titleMedium, color = AdventurePalette.ink)
            }
        }
        if (showPromptText) Text(questionFa, style = MaterialTheme.typography.titleSmall, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
        categories.forEach { (categoryId, labelFa) ->
            AccessibleChoice(labelFa = labelFa, selected = false, enabled = enabled, onClick = { onSelect(categoryId) })
        }
        return
    }

    val sortCategories = rememberSaveable(categories) { categories.map { com.mathadventure.app.core.learning.SortCategory(it.first, it.second) } }
    val draftKey = items.joinToString("|") { it.itemId } + categories.joinToString("|") { it.first }
    var encoded by rememberSaveable(draftKey, initialDraft) { mutableStateOf(initialDraft.orEmpty()) }
    val state = DataSortingEngine.restoreDraft(items, sortCategories, encoded)
    val unassigned = items.filterNot { it.itemId in state.assignments }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (showPromptText) {
                Text(questionFa, color = AdventurePalette.ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.SemiBold)
                Text(
                    "${state.assignedCount.toPersianDigits()} از ${items.size.toPersianDigits()} شیء دسته‌بندی شده",
                    color = AdventurePalette.tealDark,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
            if (items.isNotEmpty()) {
                if (showPromptText) Text("برای انتخاب یا جابه‌جایی، یک شیء را لمس کن", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    items.forEach { item ->
                        val isSelected = state.selectedItemId == item.itemId
                        val assignedCategoryLabel = categories.firstOrNull { it.first == state.assignments[item.itemId] }?.second
                        Surface(
                            modifier = Modifier
                                .height(56.dp)
                                .clickable(enabled = enabled, role = Role.Button) {
                                    val next = DataSortingEngine.selectItem(state, item.itemId)
                                    encoded = DataSortingEngine.encodeDraft(next)
                                    onDraftChanged(encoded)
                                }
                                .semantics {
                                    contentDescription = item.itemLabelFa
                                    stateDescription = if (isSelected) "انتخاب شده" else "انتخاب نشده"
                                },
                            color = if (isSelected) AdventurePalette.softOrange else AdventurePalette.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(2.dp, if (isSelected) AdventurePalette.orange else AdventurePalette.border),
                        ) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(item.glyphFa.ifBlank { "●" }, fontSize = 22.sp)
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(item.itemLabelFa, color = AdventurePalette.ink, fontWeight = FontWeight.Medium)
                                    if (assignedCategoryLabel != null) Text("در $assignedCategoryLabel", color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
            if (unassigned.isEmpty() && showPromptText) {
                Text("همهٔ اشیا فعلاً دسته دارند؛ برای اصلاح، هر شیء را دوباره انتخاب کن.", color = AdventurePalette.muted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            }
            if (showPromptText) Text("حالا دستهٔ مناسب را لمس کن", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
            categories.forEach { (categoryId, labelFa) ->
                val assignedItems = items.filter { state.assignments[it.itemId] == categoryId }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .clickable(enabled = enabled && state.selectedItemId != null, role = Role.Button) {
                            val next = DataSortingEngine.assignSelected(state, categoryId)
                            if (next != state) {
                                encoded = DataSortingEngine.encodeDraft(next)
                                onDraftChanged(encoded)
                            }
                        }
                        .semantics {
                            contentDescription = "دستهٔ $labelFa"
                            stateDescription = "${assignedItems.size.toPersianDigits()} شیء"
                        },
                    color = if (state.selectedItemId != null) AdventurePalette.softBlue else AdventurePalette.surface,
                    shape = RoundedCornerShape(15.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
                ) {
                    Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(labelFa, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                            Surface(color = AdventurePalette.softGreen, shape = CircleShape) {
                                Text(assignedItems.size.toPersianDigits(), modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (assignedItems.isNotEmpty()) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                assignedItems.forEach { item ->
                                    Surface(color = AdventurePalette.cream, shape = RoundedCornerShape(10.dp)) {
                                        Row(Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(item.glyphFa.ifBlank { "●" })
                                            Text(item.itemLabelFa, color = AdventurePalette.ink, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val next = DataSortingEngine.undo(state)
                        encoded = DataSortingEngine.encodeDraft(next)
                        onDraftChanged(encoded)
                    },
                    enabled = enabled && state.undoHistory.isNotEmpty(),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text("واگرد") }
                OutlinedButton(
                    onClick = {
                        val next = DataSortingEngine.reset(state)
                        encoded = DataSortingEngine.encodeDraft(next)
                        onDraftChanged(encoded)
                    },
                    enabled = enabled && (state.assignments.isNotEmpty() || state.selectedItemId != null),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text("شروع دوباره") }
            }
            if (state.isComplete) {
                Text("دسته‌بندی همهٔ اشیا انجام شد؛ پاسخ را ثبت کن.", color = AdventurePalette.tealDark, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                androidx.compose.material3.Button(
                    onClick = { onSelect(DataSortingEngine.encodeDraft(state)) },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(15.dp),
                ) { Text("ثبت دسته‌بندی") }
            }
        }
    }
}

@Composable
internal fun ShapeGridBuilder(
    objectIds: List<String>,
    selectedIds: List<String>,
    enabled: Boolean,
    onSelect: (String) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth().height(238.dp)) {
        val ids = objectIds.mapNotNull { id ->
            val raw = id.removePrefix("p")
            val coordinates = when {
                raw.length == 2 && raw.all(Char::isDigit) -> listOf(raw.substring(0, 1), raw.substring(1, 2))
                raw.contains('c') -> raw.split('c')
                else -> emptyList()
            }
            if (coordinates.size != 2) null else {
                val row = coordinates[0].toIntOrNull()
                val col = coordinates[1].toIntOrNull()
                if (row == null || col == null || row !in 0..2 || col !in 0..2) null else Triple(id, row, col)
            }
        }
        Canvas(Modifier.fillMaxSize()) {
            val paddingX = 30.dp.toPx()
            val paddingY = 28.dp.toPx()
            val spanX = size.width - paddingX * 2
            val spanY = size.height - paddingY * 2
            for (i in 0..2) {
                val x = paddingX + spanX * (i / 2f)
                val y = paddingY + spanY * (i / 2f)
                drawLine(AdventurePalette.border, Offset(x, paddingY), Offset(x, size.height - paddingY), strokeWidth = 1.dp.toPx())
                drawLine(AdventurePalette.border, Offset(paddingX, y), Offset(size.width - paddingX, y), strokeWidth = 1.dp.toPx())
            }
            val points = ids.filter { it.first in selectedIds }.map { (_, row, col) ->
                Offset(paddingX + spanX * (col / 2f), paddingY + spanY * (row / 2f))
            }
            if (points.size >= 2) {
                val center = Offset(points.map { it.x }.average().toFloat(), points.map { it.y }.average().toFloat())
                val ordered = points.sortedBy { atan2(it.y - center.y, it.x - center.x) }
                val path = Path().apply {
                    moveTo(ordered.first().x, ordered.first().y)
                    ordered.drop(1).forEach { lineTo(it.x, it.y) }
                    if (ordered.size >= 3) close()
                }
                drawPath(path, AdventurePalette.orange, style = Stroke(width = 5.dp.toPx()))
            }
        }
        ids.forEach { (id, row, col) ->
            val selected = id in selectedIds
            val x = 30.dp + (maxWidth - 60.dp) * (col / 2f) - 25.dp
            val y = 28.dp + (182.dp * (row / 2f)) - 25.dp
            Surface(
                modifier = Modifier.offset(x = x, y = y).size(50.dp)
                    .clickable(enabled = enabled && !selected, role = Role.Button) { onSelect(id) }
                    .semantics {
                        contentDescription = "نقطهٔ ردیف ${row + 1} ستون ${col + 1}"
                        stateDescription = if (selected) "انتخاب شده" else "انتخاب نشده"
                    },
                color = if (selected) AdventurePalette.orange else AdventurePalette.surface,
                shape = CircleShape,
                shadowElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.tealDark),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(if (selected) "✓" else "•", color = AdventurePalette.tealDark, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun String.toShapeNameFa(): String = when (this) {
    "triangle" -> "مثلث"
    "square" -> "مربع"
    "circle" -> "دایره"
    "rectangle" -> "مستطیل"
    else -> "شکل"
}

