@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.ui.components.TactileMathToken
import com.mathadventure.app.ui.theme.AdventurePalette

private val wereWentRemainedLabels = listOf("بودند", "رفتند", "ماندند")

@Composable
internal fun WereWentRemainedBoard(
    prompt: ActivityPrompt.WereWentRemained,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmitChoice: (String) -> Unit,
    showEquation: Boolean = true,
) {
    var encodedDraft by rememberSaveable(prompt.storyTitleFa, prompt.totalCount, prompt.wentCount, initialDraft) {
        mutableStateOf(encodeWereWentRemainedDraft(initialDraft))
    }
    val restoredSelections = decodeWereWentRemainedDraft(initialDraft)
    var activeSlot by rememberSaveable(prompt.storyTitleFa, prompt.totalCount, prompt.wentCount, initialDraft) {
        mutableIntStateOf(restoredSelections.indexOfFirst { it == null }.takeIf { it >= 0 } ?: 0)
    }
    val selections = decodeWereWentRemainedDraft(encodedDraft)
    val completedCount = selections.count { it != null }
    // Read state during composition; the semantics lambda captures this stable value.
    val activeSlotLabel = wereWentRemainedLabels[activeSlot]
    val equationText = "${selections[0]?.toPersianStoryDigits() ?: "؟"} − ${selections[1]?.toPersianStoryDigits() ?: "؟"} = ${selections[2]?.toPersianStoryDigits() ?: "؟"}"

    fun update(next: List<Int?>, nextActiveSlot: Int = activeSlot) {
        encodedDraft = next.joinToString("|") { it?.toString() ?: "x" }
        activeSlot = nextActiveSlot.coerceIn(0, 2)
        onDraftChanged(encodedDraft)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                prompt.storyTitleFa,
                style = MaterialTheme.typography.titleMedium,
                color = AdventurePalette.ink,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            StoryCountFrame(
                labelFa = wereWentRemainedLabels[0],
                objectNameFa = prompt.objectNameFa,
                objectAssetId = prompt.objectAssetId,
                count = prompt.totalCount,
                tint = AdventurePalette.softGreen,
            )
            StoryCountFrame(
                labelFa = wereWentRemainedLabels[1],
                objectNameFa = prompt.objectNameFa,
                objectAssetId = prompt.objectAssetId,
                count = prompt.wentCount,
                tint = AdventurePalette.softOrange,
            )
            StoryCountFrame(
                labelFa = wereWentRemainedLabels[2],
                objectNameFa = prompt.objectNameFa,
                objectAssetId = prompt.objectAssetId,
                count = prompt.remainedCount,
                tint = AdventurePalette.surface,
            )

            if (showEquation) {
                Surface(
                    modifier = Modifier.fillMaxWidth().semantics {
                        contentDescription = "عبارت تفریق: $equationText"
                    },
                    color = AdventurePalette.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AdventurePalette.border),
                ) {
                    Text(
                        equationText,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        color = AdventurePalette.ink,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Text(
                "خانهٔ فعال: $activeSlotLabel",
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                wereWentRemainedLabels.forEachIndexed { index, label ->
                    val selected = activeSlot == index
                    OutlinedButton(
                        onClick = { activeSlot = index },
                        enabled = enabled,
                        modifier = Modifier.weight(1f).heightIn(min = 60.dp)
                            .semantics { contentDescription = "انتخاب قاب $label" },
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) AdventurePalette.teal else AdventurePalette.border,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(label, fontWeight = FontWeight.Bold)
                            Text(
                                selections[index]?.toPersianStoryDigits() ?: "؟",
                                fontSize = 22.sp,
                                color = AdventurePalette.ink,
                            )
                        }
                    }
                }
            }

            Text(
                "عدد قاب «${wereWentRemainedLabels[activeSlot]}» را انتخاب کن.",
                color = AdventurePalette.muted,
                textAlign = TextAlign.Center,
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                maxItemsInEachRow = 6,
            ) {
                prompt.numberOptions.forEach { number ->
                    OutlinedButton(
                        onClick = {
                            val next = selections.toMutableList()
                            next[activeSlot] = number
                            val nextSlot = (0..2).firstOrNull { next[it] == null } ?: activeSlot
                            update(next, nextSlot)
                        },
                        enabled = enabled,
                        modifier = Modifier.size(48.dp)
                            .semantics {
                                contentDescription = "ثبت عدد ${number.toPersianStoryDigits()}"
                            },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AdventurePalette.border),
                    ) {
                        Text(number.toPersianStoryDigits(), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                "خانه‌های کامل‌شده: ${completedCount.toPersianStoryDigits()} از ۳",
                color = AdventurePalette.muted,
                fontSize = 12.sp,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val next = selections.toMutableList()
                        next[activeSlot] = null
                        update(next, activeSlot)
                    },
                    enabled = enabled && selections[activeSlot] != null,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) { Text("پاک‌کردن خانه") }
                OutlinedButton(
                    onClick = {
                        update(List(3) { null }, 0)
                    },
                    enabled = enabled && completedCount > 0,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) { Text("از نو") }
            }

            Button(
                onClick = { onSubmitChoice(selections.joinToString("|") { it?.toString() ?: "x" }) },
                enabled = enabled && selections.all { it != null },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(if (showEquation) "ثبت عبارت تفریق" else "ثبت سه عدد")
            }
        }
    }
}

@Composable
private fun StoryCountFrame(
    labelFa: String,
    objectNameFa: String,
    objectAssetId: String,
    count: Int,
    tint: androidx.compose.ui.graphics.Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = "قاب $labelFa؛ اشیای قابل‌شمارش"
        },
        color = tint,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(labelFa, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                maxItemsInEachRow = 5,
            ) {
                repeat(count) { index ->
                    TactileMathToken(
                        assetId = objectAssetId,
                        objectNameFa = objectNameFa,
                        objectOrdinal = index + 1,
                        contentDescriptionFa = "$objectNameFa ${(index + 1).toPersianStoryDigits()} در قاب $labelFa",
                        modifier = Modifier.size(40.dp),
                        minimumTouchTarget = 48.dp,
                        glyphSize = 27.dp,
                    )
                }
            }
        }
    }
}

private fun encodeWereWentRemainedDraft(value: String?): String {
    val parsed = decodeWereWentRemainedDraft(value)
    return parsed.joinToString("|") { it?.toString() ?: "x" }
}

private fun decodeWereWentRemainedDraft(value: String?): List<Int?> {
    if (value.isNullOrBlank()) return List(3) { null }
    val parts = value.split("|")
    if (parts.size != 3) return List(3) { null }
    val parsed = parts.map { part -> if (part == "x") null else part.toIntOrNull() }
    if (parsed.any { it != null && it !in 0..10 }) return List(3) { null }
    return parsed
}

private fun Int.toPersianStoryDigits(): String = toString().map { digit ->
    if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
}.joinToString("")
