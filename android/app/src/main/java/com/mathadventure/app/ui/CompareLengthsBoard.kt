package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.mergeDescendants
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.ui.theme.AdventurePalette

/**
 * Pairwise length comparison. Every cell is the same visual unit and each bar shares
 * the same logical start edge, so the end point—not the screen side—communicates length.
 */
@Composable
internal fun CompareLengthsBoard(
    prompt: ActivityPrompt.CompareLengths,
    enabled: Boolean,
    onSelect: (String) -> Unit,
) {
    val maxUnits = maxOf(prompt.leftLengthUnits, prompt.rightLengthUnits)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            "هر خانه یک واحد هم‌اندازه است.",
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.muted,
            fontSize = 13.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        LengthUnitBar(
            label = prompt.leftLabelFa,
            units = prompt.leftLengthUnits,
            maxUnits = maxUnits,
            color = AdventurePalette.softBlue,
        )
        LengthUnitBar(
            label = prompt.rightLabelFa,
            units = prompt.rightLengthUnits,
            maxUnits = maxUnits,
            color = AdventurePalette.softGreen,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            prompt.answerOptions.forEach { option ->
                val label = when (option) {
                    "left_longer" -> "نوار اول بلندتر است"
                    "right_longer" -> "نوار دوم بلندتر است"
                    "equal" -> "دو نوار هم‌اندازه‌اند"
                    else -> return@forEach
                }
                OutlinedButton(
                    onClick = { onSelect(option) },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(label, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun LengthUnitBar(
    label: String,
    units: Int,
    maxUnits: Int,
    color: androidx.compose.ui.graphics.Color,
) {
    Column(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            contentDescription = "$label، ${units.toPersianDigits()} واحد هم‌اندازه"
        },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(label, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            repeat(maxUnits) { index ->
                if (index < units) {
                    Surface(
                        modifier = Modifier.weight(1f).height(25.dp),
                        color = color,
                        shape = RoundedCornerShape(5.dp),
                        border = BorderStroke(1.dp, AdventurePalette.tealDark),
                    ) {}
                } else {
                    Spacer(Modifier.weight(1f).height(25.dp))
                }
            }
        }
    }
}
