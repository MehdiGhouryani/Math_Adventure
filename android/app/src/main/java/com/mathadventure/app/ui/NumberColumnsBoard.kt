package com.mathadventure.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
internal fun NumberColumnsBoard(
    prompt: ActivityPrompt.NumberColumns,
    enabled: Boolean,
    onSubmitNumber: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "هر مربع یک واحد است؛ ستون‌ها را از خط پایین به بالا بخوان.",
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.muted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
        )
        Row(
            modifier = Modifier.fillMaxWidth().height(205.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            prompt.columns.forEach { column ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(170.dp).semantics {
                            contentDescription = "ستون " + column.labelFa + "، " + column.value.toPersianColumnDigits() + " خانهٔ رنگی"
                        },
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(0.72f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            repeat(column.value) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(16.dp)
                                        .background(AdventurePalette.softGreen, RoundedCornerShape(3.dp))
                                        .border(1.dp, AdventurePalette.tealDark, RoundedCornerShape(3.dp)),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        column.labelFa,
                        modifier = Modifier.fillMaxWidth(),
                        color = AdventurePalette.tealDark,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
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
                            value.toPersianColumnDigits(),
                            modifier = Modifier.semantics { contentDescription = "پاسخ عدد " + value.toPersianColumnDigits() },
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                        )
                    }
                }
            }
        }
    }
}

private fun Int.toPersianColumnDigits(): String = toString().map { digit ->
    if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
}.joinToString("")
