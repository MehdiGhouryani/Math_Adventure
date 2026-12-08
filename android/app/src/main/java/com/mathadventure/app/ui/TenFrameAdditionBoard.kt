@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.ui.theme.AdventurePalette

/**
 * Two adjacent five-cell frames. The first addend fills blue cells from the left;
 * the second addend continues immediately in green cells, with no gaps.
 * This is a counting model for totals through ten, not a tens-and-ones model.
 */
@Composable
internal fun TenFrameAdditionBoard(
    firstCount: Int,
    secondCount: Int,
    questionFa: String,
    answerOptions: List<Int>,
    showEquation: Boolean,
    enabled: Boolean,
    onSubmitNumber: (Int) -> Unit,
) {
    val total = firstCount + secondCount
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                questionFa,
                color = AdventurePalette.ink,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                repeat(2) { frameIndex ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            if (frameIndex == 0) "قاب اول" else "قاب دوم",
                            color = AdventurePalette.tealDark,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = AdventurePalette.surface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AdventurePalette.border),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                repeat(5) { cellIndex ->
                                    val globalIndex = frameIndex * 5 + cellIndex
                                    val isFirstAddend = globalIndex < firstCount
                                    val isSecondAddend = globalIndex >= firstCount && globalIndex < total
                                    val cellColor = when {
                                        isFirstAddend -> AdventurePalette.softBlue
                                        isSecondAddend -> AdventurePalette.softGreen
                                        else -> AdventurePalette.cream
                                    }
                                    val cellState = when {
                                        isFirstAddend -> "آبی و پر"
                                        isSecondAddend -> "سبز و پر"
                                        else -> "خالی"
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .semantics {
                                                contentDescription = "خانهٔ ${(globalIndex + 1).toTenFramePersianDigits()} از جدول ده‌خانه‌ای"
                                                stateDescription = cellState
                                            },
                                        color = cellColor,
                                        shape = RoundedCornerShape(5.dp),
                                        border = BorderStroke(1.dp, AdventurePalette.border),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (isFirstAddend || isSecondAddend) {
                                                Text(
                                                    "●",
                                                    color = AdventurePalette.tealDark,
                                                    fontSize = 12.sp,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Text(
                "هر قاب پنج خانه دارد؛ قاب پر را یک‌جا پنج بشمار.",
                color = AdventurePalette.muted,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            if (showEquation) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = AdventurePalette.softOrange,
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, AdventurePalette.border),
                ) {
                    Text(
                        "${firstCount.toTenFramePersianDigits()} + ${secondCount.toTenFramePersianDigits()} = ؟",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        color = AdventurePalette.ink,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                answerOptions.forEach { value ->
                    OutlinedButton(
                        onClick = { onSubmitNumber(value) },
                        enabled = enabled,
                        modifier = Modifier.heightIn(min = 60.dp),
                        shape = RoundedCornerShape(15.dp),
                    ) {
                        Text(
                            value.toTenFramePersianDigits(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

private fun Int.toTenFramePersianDigits(): String = toString().map { digit ->
    if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
}.joinToString("")
