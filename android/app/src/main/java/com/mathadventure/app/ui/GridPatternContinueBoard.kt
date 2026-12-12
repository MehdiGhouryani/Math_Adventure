package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.ui.theme.AdventurePalette

@Composable
internal fun GridPatternContinueBoard(
    prompt: ActivityPrompt.GridPatternContinue,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmitChoice: (String) -> Unit,
) {
    var encodedDraft by rememberSaveable(prompt.questionFa, prompt.targetColumnCount, initialDraft) {
        mutableStateOf(encodeGridPatternDraft(initialDraft, prompt.targetColumnCount))
    }
    val selectedRows = decodeGridPatternDraft(encodedDraft, prompt.targetColumnCount)
    val completed = selectedRows.count { it != null }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Text(
                prompt.questionFa,
                color = AdventurePalette.ink,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "از چپ بخوان؛ جای خانهٔ سبز در هر ستون را دنبال کن.",
                color = AdventurePalette.tealDark,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                listOf("بالا", "وسط", "پایین").forEach { label ->
                    Text(
                        "● $label",
                        color = AdventurePalette.tealDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 118.dp)
                        .horizontalScroll(rememberScrollState())
                        .semantics { contentDescription = "نوار سه‌ردیفه؛ از چپ به راست" },
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val totalColumns = prompt.givenRows.size + prompt.targetColumnCount
                    repeat(totalColumns) { columnIndex ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(3) { rowIndex ->
                                val isGivenColumn = columnIndex < prompt.givenRows.size
                                val selectedRow = if (isGivenColumn) {
                                    prompt.givenRows[columnIndex]
                                } else {
                                    selectedRows[columnIndex - prompt.givenRows.size]
                                }
                                val selected = selectedRow == rowIndex
                                val columnNumber = columnIndex + 1
                                val rowLabel = rowIndex.gridPatternRowFa()
                                val description = when {
                                    isGivenColumn && selected -> "خانهٔ سبز ردیف $rowLabel، ستون ${columnNumber.toGridPatternDigits()}"
                                    !isGivenColumn && selected -> "خانهٔ انتخاب‌شده ردیف $rowLabel، ستون ${columnNumber.toGridPatternDigits()}"
                                    else -> "خانهٔ خالی ردیف $rowLabel، ستون ${columnNumber.toGridPatternDigits()}"
                                }
                                Box(
                                    modifier = Modifier.size(48.dp)
                                        .semantics {
                                            contentDescription = description
                                            role = if (isGivenColumn) Role.Image else Role.Button
                                            stateDescription = if (selected) "سبز یا انتخاب‌شده" else "خالی"
                                        }
                                        .then(
                                            if (!isGivenColumn) Modifier.clickable(enabled = enabled) {
                                                val targetIndex = columnIndex - prompt.givenRows.size
                                                val next = selectedRows.toMutableList()
                                                next[targetIndex] = rowIndex
                                                encodedDraft = next.joinToString(",") { it?.toString() ?: "x" }
                                                onDraftChanged(encodedDraft)
                                            } else Modifier
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Surface(
                                        modifier = Modifier.size(width = 29.dp, height = 35.dp),
                                        color = if (selected) AdventurePalette.softGreen else AdventurePalette.surface,
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(
                                            if (selected && !isGivenColumn) 2.dp else 1.dp,
                                            if (selected) AdventurePalette.teal else AdventurePalette.border,
                                        ),
                                    ) {}
                                }
                            }
                        }
                    }
                }
            }
            Text(
                "ستون‌های کامل‌شده: ${completed.toGridPatternDigits()} از ${prompt.targetColumnCount.toGridPatternDigits()}",
                color = AdventurePalette.muted,
                fontSize = 12.sp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val lastFilled = selectedRows.indexOfLast { it != null }
                        if (lastFilled >= 0) {
                            val next = selectedRows.toMutableList()
                            next[lastFilled] = null
                            encodedDraft = next.joinToString(",") { it?.toString() ?: "x" }
                            onDraftChanged(encodedDraft)
                        }
                    },
                    enabled = enabled && completed > 0,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) { Text("یک ستون برگردان") }
                OutlinedButton(
                    onClick = {
                        val next = List<Int?>(prompt.targetColumnCount) { null }
                        encodedDraft = next.joinToString(",") { "x" }
                        onDraftChanged(encodedDraft)
                    },
                    enabled = enabled && completed > 0,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) { Text("از نو") }
            }
            OutlinedButton(
                onClick = { onSubmitChoice(selectedRows.joinToString(",") { it?.toString() ?: "x" }) },
                enabled = enabled && completed == prompt.targetColumnCount,
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
            ) {
                Text("ثبت ادامهٔ الگو")
            }
        }
    }
}

private fun encodeGridPatternDraft(value: String?, target: Int): String {
    val parsed = decodeGridPatternDraft(value, target)
    return parsed.joinToString(",") { it?.toString() ?: "x" }
}

private fun decodeGridPatternDraft(value: String?, target: Int): List<Int?> {
    if (value.isNullOrBlank()) return List(target) { null }
    val tokens = value.split(",")
    if (tokens.size != target) return List(target) { null }
    val parsed = tokens.map { token -> if (token == "x") null else token.toIntOrNull() }
    if (parsed.any { it != null && it !in 0..2 }) return List(target) { null }
    return parsed
}

private fun Int.gridPatternRowFa(): String = when (this) {
    0 -> "بالا"
    1 -> "وسط"
    else -> "پایین"
}

private fun Int.toGridPatternDigits(): String = toString().map { digit ->
    if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
}.joinToString("")
