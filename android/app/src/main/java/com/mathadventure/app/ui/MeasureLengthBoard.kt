package com.mathadventure.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.ui.theme.AdventurePalette

/**
 * Shows one object against a repeated row of equal non-standard units.
 * No total is printed in the prompt or the board's combined accessibility label.
 */
@Composable
internal fun MeasureLengthBoard(
    prompt: ActivityPrompt.MeasureLength,
    enabled: Boolean,
    onSubmitCount: (Int) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            prompt.objectLabelFa,
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.tealDark,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Row(
            modifier = Modifier.fillMaxWidth().semantics {
                contentDescription = prompt.objectLabelFa
            },
            horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            repeat(prompt.measuredUnits) {
                Surface(
                    modifier = Modifier.weight(1f).height(25.dp),
                    color = AdventurePalette.softBlue,
                    shape = RoundedCornerShape(0.dp),
                    border = BorderStroke(1.dp, AdventurePalette.tealDark),
                ) {}
            }
        }
        Text(
            prompt.unitLabelFa,
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.muted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            repeat(prompt.measuredUnits) {
                Surface(
                    modifier = Modifier.weight(1f).height(44.dp)
                        .semantics { contentDescription = prompt.unitLabelFa },
                    color = AdventurePalette.softGreen,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, AdventurePalette.tealDark),
                ) {
                    MeasurementUnitGlyph(prompt.unitKind)
                }
            }
        }
        Text(
            "واحدها باید هم‌اندازه و بدون فاصله کنار هم قرار بگیرند.",
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.muted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            prompt.answerOptions.forEach { value ->
                OutlinedButton(
                    onClick = { onSubmitCount(value) },
                    enabled = enabled,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(value.toPersianMeasurementDigits(), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
        }
    }
}

@Composable
private fun MeasurementUnitGlyph(unitKind: String) {
    Canvas(Modifier.size(25.dp).padding(2.dp)) {
        val strokeWidth = 2.2.dp.toPx()
        val left = size.width * 0.19f
        val top = size.height * 0.14f
        val width = size.width * 0.62f
        val height = size.height * 0.72f
        if (unitKind == "paper_clip") {
            drawRoundRect(
                color = AdventurePalette.tealDark,
                topLeft = Offset(left, top),
                size = Size(width, height),
                cornerRadius = CornerRadius(size.width * 0.22f),
                style = Stroke(width = strokeWidth),
            )
            drawRoundRect(
                color = AdventurePalette.tealDark,
                topLeft = Offset(left + width * 0.26f, top + height * 0.2f),
                size = Size(width * 0.48f, height * 0.61f),
                cornerRadius = CornerRadius(size.width * 0.16f),
                style = Stroke(width = strokeWidth),
            )
        } else {
            drawRoundRect(
                color = AdventurePalette.tealDark,
                topLeft = Offset(left, top),
                size = Size(width, height),
                cornerRadius = CornerRadius(size.width * 0.06f),
                style = Stroke(width = strokeWidth),
            )
            drawLine(
                color = AdventurePalette.tealDark,
                start = Offset(left, top + height * 0.48f),
                end = Offset(left + width, top + height * 0.48f),
                strokeWidth = strokeWidth,
            )
            drawLine(
                color = AdventurePalette.tealDark,
                start = Offset(left + width * 0.5f, top),
                end = Offset(left + width * 0.5f, top + height),
                strokeWidth = strokeWidth,
            )
        }
    }
}

private fun Int.toPersianMeasurementDigits(): String = toString().map { digit ->
    if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
}.joinToString("")
