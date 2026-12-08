package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
internal fun NumberGridCompleteBoard(
    prompt: ActivityPrompt.NumberGridComplete,
    enabled: Boolean,
    onSubmitNumber: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            if (prompt.visualMode == "magic_grid_3x3") {
                "اگر ردیف یا ستونی فقط یک خانهٔ خالی دارد، از همان شروع کن؛ در غیر این صورت مربع ۳×۳ را بررسی کن."
            } else {
                "عددهای ۱ تا ۹ در هر ردیف و ستون تکرار نمی‌شوند."
            },
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.muted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
        )
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            prompt.cells.chunked(9).forEachIndexed { rowIndex, row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    row.forEachIndexed { columnIndex, value ->
                        val cellIndex = rowIndex * 9 + columnIndex
                        val target = cellIndex == prompt.targetCellIndex
                        val lineWidth = if (rowIndex % 3 == 0 || columnIndex % 3 == 0) 1.4.dp else 0.55.dp
                        val rowNumber = (rowIndex + 1).toPersianGridDigits()
                        val columnNumber = (columnIndex + 1).toPersianGridDigits()
                        val description = when {
                            target -> "ردیف " + rowNumber + "، ستون " + columnNumber + "، خانهٔ خالیِ هدف"
                            value == 0 -> "ردیف " + rowNumber + "، ستون " + columnNumber + "، خانهٔ خالی"
                            else -> "ردیف " + rowNumber + "، ستون " + columnNumber + "، عدد " + value.toPersianGridDigits()
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(if (target) AdventurePalette.softBlue else MaterialTheme.colorScheme.surface, RoundedCornerShape(2.dp))
                                .border(BorderStroke(lineWidth, AdventurePalette.tealDark), RoundedCornerShape(2.dp))
                                .semantics { contentDescription = description },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (value == 0) if (target) "؟" else "□" else value.toPersianGridDigits(),
                                color = AdventurePalette.tealDark,
                                fontWeight = if (target) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
                if (rowIndex == 2 || rowIndex == 5) Spacer(Modifier.height(2.dp))
            }
        }
        Text(
            "عدد خانهٔ مشخص‌شده را انتخاب کن.",
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.tealDark,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        prompt.answerOptions.chunked(3).forEach { values ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                values.forEach { value ->
                    OutlinedButton(
                        onClick = { onSubmitNumber(value) },
                        enabled = enabled,
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            value.toPersianGridDigits(),
                            modifier = Modifier.semantics { contentDescription = "پاسخ عدد " + value.toPersianGridDigits() },
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                        )
                    }
                }
            }
        }
    }
}

private fun Int.toPersianGridDigits(): String = toString().map { digit ->
    if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
}.joinToString("")
