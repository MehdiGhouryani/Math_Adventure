@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui




import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.theme.LocalReduceMotion
import com.mathadventure.app.ui.theme.mathAdventureMotionSpec
import com.mathadventure.app.ui.theme.animateContentSizeForMotion

@Composable
internal fun NumberPathBoard(
    shownNumber: Int,
    relationLabel: String,
    answerOptions: List<Int>,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    var selectedValue by rememberSaveable(shownNumber, answerOptions.joinToString("|")) { mutableStateOf(-1) }
    Column(
        Modifier.fillMaxWidth().animateContentSizeForMotion(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("روی عدد درست در مسیر بزن", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.muted, textAlign = TextAlign.Center)
        Text("کدام عدد $relationLabel ${shownNumber.toPersianDigits()} است؟", style = MaterialTheme.typography.titleSmall, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            answerOptions.sorted().forEachIndexed { index, value ->
                if (index > 0) {
                    Text("—", color = AdventurePalette.muted, modifier = Modifier.padding(horizontal = 3.dp))
                }
                val selected = selectedValue == value
                val background by animateColorAsState(
                    if (selected) AdventurePalette.softGreen else if (value == shownNumber) AdventurePalette.softOrange else AdventurePalette.surface,
                    label = "number-path-node",
                )
                val borderColor by animateColorAsState(
                    if (selected) AdventurePalette.teal else AdventurePalette.border,
                    label = "number-path-border",
                )
                Surface(
                    modifier = Modifier
                        .size(58.dp)
                        .semantics {
                            contentDescription = "عدد ${value.toPersianDigits()} روی مسیر"
                            role = Role.Button
                            stateDescription = when { selected -> "انتخاب‌شده"; value == shownNumber -> "عدد داده‌شده"; else -> "برای انتخاب لمس کن" }
                        }
                        .clickable(enabled = enabled) {
                            selectedValue = value
                            onSelect(value)
                        },
                    color = background,
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
                    shadowElevation = if (selected) 3.dp else 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(value.toPersianDigits(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }
            }
        }
        Text("می‌توانی هر عدد را لمس کنی؛ لازم نیست عجله کنی.", style = MaterialTheme.typography.bodySmall, color = AdventurePalette.muted)
    }
}
