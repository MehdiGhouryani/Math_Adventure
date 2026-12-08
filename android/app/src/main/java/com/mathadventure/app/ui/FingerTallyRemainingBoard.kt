package com.mathadventure.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.mergeDescendants
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.FingerTallyInteractionEngine
import com.mathadventure.app.core.learning.FingerTallyInteractionState
import com.mathadventure.app.core.learning.TallyEngine
import com.mathadventure.app.ui.theme.AdventurePalette

/**
 * QA-only board. The learner may close any fingers, then build a tally for the fingers left open.
 * It is deliberately disconnected from ActivityAttempt, Pilot progress and Room.
 */
@Composable
internal fun FingerTallyRemainingBoard(
    targetClosedCount: Int,
    modifier: Modifier = Modifier,
) {
    require(targetClosedCount in 0..5)

    var closedMask by rememberSaveable(targetClosedCount) { mutableIntStateOf(0) }
    var tallyCount by rememberSaveable(targetClosedCount) { mutableIntStateOf(0) }
    var submitted by rememberSaveable(targetClosedCount) { mutableStateOf(false) }
    val state = FingerTallyInteractionState(
        targetClosedCount = targetClosedCount,
        closedFingerMask = closedMask,
        tallyCount = tallyCount,
    )
    val isCorrect = FingerTallyInteractionEngine.isCorrect(state)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "نمونهٔ تمرینی: به تعداد " + targetClosedCount.toPersianDigits() + " شکل، هر انگشت دلخواه را ببند.",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = AdventurePalette.tealDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "برای بستن انگشت‌ها می‌توانی هرکدام را انتخاب کنی؛ لازم نیست از یک سمت شروع کنی.",
            style = MaterialTheme.typography.bodyMedium,
            color = AdventurePalette.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            repeat(5) { index ->
                FingerToggle(
                    index = index,
                    closed = (closedMask and (1 shl index)) != 0,
                    onClick = {
                        val updated = FingerTallyInteractionEngine.toggleFinger(state, index)
                        closedMask = updated.closedFingerMask
                        tallyCount = updated.tallyCount
                        submitted = false
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Text(
            text = "انگشت‌های بسته‌شده: " + state.closedFingerCount.toPersianDigits() +
                " از " + targetClosedCount.toPersianDigits(),
            style = MaterialTheme.typography.titleSmall,
            color = AdventurePalette.tealDark,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )

        if (state.fingerSelectionComplete) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AdventurePalette.softBlue,
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.dp, AdventurePalette.border),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "حالا انگشت‌های باز را با چوب‌خط نشان بده.",
                        style = MaterialTheme.typography.titleSmall,
                        color = AdventurePalette.tealDark,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "انگشت‌های باز را دوباره ببین و به ازای هرکدام یک نشانه بساز.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AdventurePalette.ink,
                        textAlign = TextAlign.Center,
                    )
                    TallyMarkDisplay(count = state.remainingFingerCount, enteredCount = state.tallyCount)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                tallyCount = FingerTallyInteractionEngine.addTally(state).tallyCount
                                submitted = false
                            },
                            enabled = state.tallyCount < state.remainingFingerCount,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Text("افزودن نشانه")
                        }
                        OutlinedButton(
                            onClick = {
                                tallyCount = FingerTallyInteractionEngine.removeTally(state).tallyCount
                                submitted = false
                            },
                            enabled = state.tallyCount > 0,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Text("برداشتن نشانهٔ آخر")
                        }
                    }
                    Button(
                        onClick = { submitted = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    ) {
                        Text("ثبت چوب‌خط")
                    }
                    if (submitted) {
                        val feedback = when {
                            isCorrect && state.remainingFingerCount == 0 ->
                                "درست است؛ هیچ انگشت بازی نمانده و چوب‌خط خالی است."
                            isCorrect ->
                                "درست است؛ " + state.remainingFingerCount.toPersianDigits() +
                                    " انگشت باز مانده و چوب‌خط را به همان تعداد ساختی."
                            else ->
                                "هنوز برابر نیست؛ انگشت‌های باز را دوباره بشمار و چوب‌خط را بررسی کن."
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = if (isCorrect) AdventurePalette.softGreen else AdventurePalette.softOrange,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                feedback,
                                modifier = Modifier.padding(10.dp),
                                color = AdventurePalette.ink,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AdventurePalette.softOrange,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    "وقتی به تعداد خواسته‌شده انگشت بستی، می‌توانی چوب‌خط انگشت‌های باز را بسازی.",
                    modifier = Modifier.padding(11.dp),
                    color = AdventurePalette.ink,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
            }
        }

        OutlinedButton(
            onClick = {
                val reset = FingerTallyInteractionEngine.reset(state)
                closedMask = reset.closedFingerMask
                tallyCount = reset.tallyCount
                submitted = false
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text("شروع دوباره")
        }
    }
}

@Composable
private fun FingerToggle(
    index: Int,
    closed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(96.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "انگشت شمارهٔ " + (index + 1).toPersianDigits()
                role = Role.Button
                stateDescription = if (closed) "بسته" else "باز"
            }
            .clickable(role = Role.Button, onClick = onClick),
        color = if (closed) AdventurePalette.softBlue else AdventurePalette.surface,
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(
            width = if (closed) 2.dp else 1.dp,
            color = if (closed) AdventurePalette.teal else AdventurePalette.border,
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
        ) {
            Box(
                modifier = Modifier
                    .width(22.dp)
                    .height(if (closed) 22.dp else 48.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 7.dp, bottomEnd = 7.dp))
                    .background(if (closed) Color(0xFFD8B18F) else Color(0xFFEAB98F))
                    .border(1.dp, Color(0xFFC98F6A), RoundedCornerShape(12.dp)),
            )
            Box(
                modifier = Modifier
                    .padding(top = 3.dp)
                    .width(35.dp)
                    .height(13.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFEAB98F)),
            )
            Text(
                text = if (closed) "بسته" else "باز",
                style = MaterialTheme.typography.labelSmall,
                color = AdventurePalette.ink,
                maxLines = 1,
                fontSize = 10.sp,
            )
        }
    }
}

@Composable
private fun TallyMarkDisplay(count: Int, enteredCount: Int) {
    require(count in 0..5)
    require(enteredCount in 0..count)
    Surface(
        modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = if (count == 0) {
                "چوب‌خط خالی؛ هیچ نشانه‌ای ندارد"
            } else {
                "چوب‌خط برای " + count.toPersianDigits() + " انگشت باز؛ " +
                    enteredCount.toPersianDigits() + " نشانه ساخته شده"
            }
        },
        color = AdventurePalette.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        if (count == 0) {
            Text(
                "جای چوب‌خط خالی است.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = AdventurePalette.muted,
                textAlign = TextAlign.Center,
            )
        } else if (enteredCount == 0) {
            Text(
                "هنوز چوب‌خطی ساخته نشده است.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = AdventurePalette.muted,
                textAlign = TextAlign.Center,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TallyEngine.groupsOfFive(enteredCount).forEach { groupSize ->
                    TallyMarksUnit(groupSize)
                }
            }
        }
    }
}

@Composable
private fun TallyMarksUnit(count: Int) {
    require(count in 1..5)
    Canvas(
        modifier = Modifier.width(72.dp).height(58.dp),
    ) {
        val color = AdventurePalette.tealDark
        val strokeWidth = 4.dp.toPx()
        val xPositions = listOf(0.18f, 0.38f, 0.58f, 0.78f)
        for (index in 0 until minOf(count, 4)) {
            val x = size.width * xPositions[index]
            drawLine(
                color = color,
                start = Offset(x, size.height * 0.18f),
                end = Offset(x, size.height * 0.82f),
                strokeWidth = strokeWidth,
            )
        }
        if (count == 5) {
            drawLine(
                color = color,
                start = Offset(size.width * 0.08f, size.height * 0.80f),
                end = Offset(size.width * 0.90f, size.height * 0.20f),
                strokeWidth = strokeWidth,
            )
        }
    }
}
