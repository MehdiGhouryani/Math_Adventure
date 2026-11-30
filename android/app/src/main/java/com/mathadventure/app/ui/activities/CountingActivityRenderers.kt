@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui




import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.ActivityAccessibilityText
import com.mathadventure.app.core.learning.DataCategory
import com.mathadventure.app.core.learning.TallyBoardState
import com.mathadventure.app.core.learning.TallyEngine
import com.mathadventure.app.ui.theme.AdventurePalette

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
                                    rowLabelFa = item.labelFa,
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
                        rowLabelFa = item.labelFa,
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
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = RoundedCornerShape(15.dp),
            ) { Text("ثبت جدول و پاسخ") }
        }
    }
}

@Composable
private fun DataCell(modifier: Modifier, rowLabelFa: String, index: Int, filled: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(48.dp).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = ActivityAccessibilityText.gridCellLabel(rowLabelFa, index); stateDescription = if (filled) "پر" else "خالی" },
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
private fun TallyInput(rowLabelFa: String, value: Int, enabled: Boolean, onDecrease: () -> Unit, onIncrease: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(
            onClick = onDecrease,
            enabled = enabled && value > 0,
            modifier = Modifier.size(48.dp).semantics { contentDescription = ActivityAccessibilityText.tallyDecreaseAction(rowLabelFa) },
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
        ) { Text("−", fontSize = 22.sp) }
        Text("${value.toPersianDigits()} نشانه", modifier = Modifier.padding(horizontal = 16.dp), color = AdventurePalette.ink, fontWeight = FontWeight.SemiBold)
        OutlinedButton(
            onClick = onIncrease,
            enabled = enabled && value < 5,
            modifier = Modifier.size(48.dp).semantics { contentDescription = ActivityAccessibilityText.tallyIncreaseAction(rowLabelFa) },
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
        ) { Text("+", fontSize = 22.sp) }
    }
}

@Composable
internal fun TallyResult(label: String, value: Int, isComplete: Boolean) {
    Surface(color = if (isComplete) AdventurePalette.softGreen else AdventurePalette.softOrange, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = AdventurePalette.ink)
            Text(value.toPersianDigits(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        }
    }
}
