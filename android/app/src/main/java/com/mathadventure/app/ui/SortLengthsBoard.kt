package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.ui.theme.AdventurePalette

/**
 * Shortest-to-longest interaction. Authored display order is preserved; the learner's
 * tap order is assessed. Every bar uses equal-width cells and a common logical start edge.
 */
@Composable
internal fun SortLengthsBoard(
    prompt: ActivityPrompt.SortLengths,
    selectedIds: List<String>,
    enabled: Boolean,
    onSelect: (String) -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
) {
    val maxUnits = prompt.items.maxOfOrNull { it.lengthUnits } ?: 1
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            "هر خانه یک واحد هم‌اندازه است. از کوتاه‌ترین شروع کن.",
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.muted,
            fontSize = 13.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Text(
            "${selectedIds.size.toPersianDigits()} از ${prompt.items.size.toPersianDigits()} انتخاب شده",
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.tealDark,
            fontWeight = FontWeight.SemiBold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        prompt.items.forEach { item ->
            val selectedOrder = selectedIds.indexOf(item.itemId).takeIf { it >= 0 }?.plus(1)
            OutlinedButton(
                onClick = { onSelect(item.itemId) },
                enabled = enabled && selectedOrder == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 76.dp)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${item.labelFa}، ${item.lengthUnits.toPersianDigits()} خانهٔ هم‌اندازه"
                        stateDescription = selectedOrder?.let { "جایگاه ${it.toPersianDigits()} انتخاب شده" }
                            ?: "هنوز انتخاب نشده"
                    },
                shape = RoundedCornerShape(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(item.labelFa, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            repeat(maxUnits) { index ->
                                if (index < item.lengthUnits) {
                                    Surface(
                                        modifier = Modifier.weight(1f).height(15.dp),
                                        color = AdventurePalette.softBlue,
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(1.dp, AdventurePalette.tealDark),
                                    ) {}
                                } else {
                                    Spacer(Modifier.weight(1f).height(15.dp))
                                }
                            }
                        }
                    }
                    Text(
                        selectedOrder?.toPersianDigits() ?: "○",
                        color = AdventurePalette.tealDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onUndo,
                enabled = enabled && selectedIds.isNotEmpty(),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) { Text("یک مرحله عقب") }
            OutlinedButton(
                onClick = onReset,
                enabled = enabled && selectedIds.isNotEmpty(),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) { Text("شروع دوباره") }
        }
    }
}
