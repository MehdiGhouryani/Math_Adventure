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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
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
import com.mathadventure.app.ui.theme.AdventurePalette

@Composable
internal fun NumberBondsBoard(
    prompt: ActivityPrompt.NumberBonds,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmitChoice: (String) -> Unit,
) {
    var movedCount by rememberSaveable(prompt.targetNumber, prompt.questionFa) {
        mutableIntStateOf(initialDraft?.toIntOrNull()?.coerceIn(0, prompt.targetNumber) ?: 0)
    }
    val complete = movedCount == prompt.targetNumber
    val currentLeft = movedCount
    val currentRight = prompt.targetNumber - movedCount
    val encodedAnswer = (0..prompt.targetNumber).joinToString("|") { left ->
        "$left:${prompt.targetNumber - left}"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NumberBondPlate(
                    labelFa = prompt.leftLabelFa,
                    count = currentLeft,
                    modifier = Modifier.weight(1f),
                    accessibilityLabel = "ظرف چپ، ${currentLeft.toPersianBondDigits()} مهره",
                )
                NumberBondPlate(
                    labelFa = prompt.rightLabelFa,
                    count = currentRight,
                    modifier = Modifier.weight(1f),
                    accessibilityLabel = "ظرف راست، ${currentRight.toPersianBondDigits()} مهره",
                )
            }

            Text(
                "هر بار فقط یک مهره را از ظرف راست به ظرف چپ ببر.",
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                "جفت‌های پیدا‌شده: ${(movedCount + 1).toPersianBondDigits()} از ${(prompt.targetNumber + 1).toPersianBondDigits()}",
                color = AdventurePalette.muted,
                fontSize = 13.sp,
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AdventurePalette.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AdventurePalette.border),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp).verticalScroll(rememberScrollState())
                        .padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    (0..movedCount).forEach { left ->
                        val right = prompt.targetNumber - left
                        Row(
                            modifier = Modifier.fillMaxWidth().semantics {
                                contentDescription = "ترکیب ${left.toPersianBondDigits()} و ${right.toPersianBondDigits()} برابر ${prompt.targetNumber.toPersianBondDigits()}"
                            },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "ردیف ${(left + 1).toPersianBondDigits()}",
                                color = AdventurePalette.muted,
                                fontSize = 12.sp,
                            )
                            Text(
                                "${left.toPersianBondDigits()} + ${right.toPersianBondDigits()} = ${prompt.targetNumber.toPersianBondDigits()}",
                                color = AdventurePalette.ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    if (movedCount < prompt.targetNumber) {
                        movedCount += 1
                        onDraftChanged(movedCount.toString())
                    }
                },
                enabled = enabled && !complete,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    .semantics { contentDescription = "انتقال یک مهره به سمت چپ" },
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("یک مهره به ظرف چپ ببر")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        if (movedCount > 0) {
                            movedCount -= 1
                            onDraftChanged(movedCount.toString())
                        }
                    },
                    enabled = enabled && movedCount > 0,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) { Text("یک گام برگرد") }
                OutlinedButton(
                    onClick = {
                        movedCount = 0
                        onDraftChanged("0")
                    },
                    enabled = enabled && movedCount > 0,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) { Text("از نو") }
            }
            OutlinedButton(
                onClick = { onSubmitChoice(encodedAnswer) },
                enabled = enabled && complete,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("ثبت همهٔ جفت‌ها")
            }
        }
    }
}

@Composable
private fun NumberBondPlate(
    labelFa: String,
    count: Int,
    modifier: Modifier = Modifier,
    accessibilityLabel: String,
) {
    Surface(
        modifier = modifier.semantics { contentDescription = accessibilityLabel },
        color = AdventurePalette.surface,
        shape = RoundedCornerShape(15.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(labelFa, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(count.toPersianBondDigits(), color = AdventurePalette.ink, fontWeight = FontWeight.Bold, fontSize = 23.sp)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                maxItemsInEachRow = 5,
            ) {
                repeat(count) {
                    Surface(
                        modifier = Modifier.semantics { contentDescription = "یک مهره" },
                        color = AdventurePalette.softGreen,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, AdventurePalette.teal),
                    ) {
                        androidx.compose.foundation.layout.Box(Modifier.padding(5.dp)) {}
                    }
                }
            }
        }
    }
}

private fun Int.toPersianBondDigits(): String = toString().map { digit ->
    if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
}.joinToString("")
