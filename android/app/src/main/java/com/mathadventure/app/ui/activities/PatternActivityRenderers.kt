@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui




import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.theme.LocalReduceMotion
import com.mathadventure.app.ui.theme.mathAdventureMotionSpec
import com.mathadventure.app.ui.theme.animateContentSizeForMotion

@Composable
internal fun PatternStrip(sequence: List<String>, repeatingUnit: List<String>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (repeatingUnit.isNotEmpty()) {
            Text("واحد تکرار را پیدا کن", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.tealDark)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            maxItemsInEachRow = 5,
        ) {
            sequence.forEachIndexed { index, value ->
                val inFirstUnit = repeatingUnit.isNotEmpty() && index < repeatingUnit.size
                val unitScale by animateFloatAsState(
                    if (inFirstUnit) 1.045f else 1f,
                    animationSpec = mathAdventureMotionSpec(LocalReduceMotion.current),
                    label = "pattern-repeat-unit-emphasis",
                )
                Surface(
                    modifier = Modifier.graphicsLayer { scaleX = unitScale; scaleY = unitScale },
                    color = if (inFirstUnit) AdventurePalette.softOrange else AdventurePalette.softGreen,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        if (inFirstUnit) 2.dp else 1.dp,
                        if (inFirstUnit) AdventurePalette.orange else AdventurePalette.border,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        PatternGlyph(value, Modifier.size(25.dp))
                        Text(value.toPatternNameFa(), style = MaterialTheme.typography.labelSmall, color = AdventurePalette.ink)
                    }
                }
            }
        }
        if (repeatingUnit.isNotEmpty()) {
            RepeatUnitHighlighter(repeatingUnit)
        }
    }
}

@Composable
internal fun RepeatUnitHighlighter(repeatingUnit: List<String>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("واحد تکرار:", style = MaterialTheme.typography.labelSmall, color = AdventurePalette.tealDark)
        Spacer(Modifier.width(6.dp))
        repeatingUnit.forEach { value ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                PatternGlyph(value, Modifier.size(19.dp))
                Text(value.toPatternNameFa(), style = MaterialTheme.typography.labelSmall, color = AdventurePalette.ink)
            }
            Spacer(Modifier.width(5.dp))
        }
    }
}

@Composable
internal fun PatternChoiceBoard(
    options: List<String>,
    answerLabels: Map<String, String> = emptyMap(),
    enabled: Boolean,
    onSelect: (String) -> Unit,
    selectionKey: String = "",
) {
    val reduceMotion = LocalReduceMotion.current
    var selectedOption by rememberSaveable(selectionKey, options.joinToString("|")) { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxWidth().animateContentSizeForMotion(),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Surface(
            color = if (selectedOption.isBlank()) AdventurePalette.softOrange.copy(alpha = 0.48f) else AdventurePalette.softGreen.copy(alpha = 0.65f),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.orange.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "جای خالی الگو؛ هالهٔ راهنما، گزینهٔ ادامه را انتخاب کن" },
        ) {
            Text("جای خالی الگو · کدام قطعه می‌آید؟", modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), style = MaterialTheme.typography.labelMedium, color = AdventurePalette.tealDark)
        }
        options.forEachIndexed { index, option ->
            val selected = selectedOption == option
            val background by animateColorAsState(
                if (selected) AdventurePalette.softGreen else AdventurePalette.surface,
                label = "pattern-choice-background",
            )
            val outline by animateColorAsState(
                if (selected) AdventurePalette.teal else AdventurePalette.border,
                animationSpec = mathAdventureMotionSpec(reduceMotion),
                label = "pattern-choice-outline",
            )
            val choiceScale by animateFloatAsState(
                if (selected) 1.035f else 1f,
                animationSpec = mathAdventureMotionSpec(reduceMotion),
                label = "pattern-choice-spring",
            )
            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).graphicsLayer { scaleX = choiceScale; scaleY = choiceScale }
                    .semantics {
                        contentDescription = "گزینهٔ ${(index + 1).toPersianDigits()}: ${answerLabels[option] ?: option.toPatternNameFa()}"
                        role = Role.Button
                        stateDescription = if (selected) "انتخاب‌شده" else "انتخاب‌نشده"
                    }
                    .clickable(enabled = enabled, role = Role.Button) {
                        selectedOption = option
                        onSelect(option)
                    },
                color = background,
                shape = RoundedCornerShape(17.dp),
                border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, outline),
                shadowElevation = if (selected) 2.dp else 0.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(color = AdventurePalette.softBlue, shape = RoundedCornerShape(12.dp)) {
                        Box(Modifier.padding(7.dp).size(32.dp), contentAlignment = Alignment.Center) {
                            if (option in setOf("leaf", "star", "heart")) {
                                PatternGlyph(option, Modifier.size(30.dp))
                            } else {
                                Text((index + 1).toPersianDigits(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        }
                    }
                    Text(
                        answerLabels[option] ?: "${option.toPatternNameFa()} می‌آید",
                        modifier = Modifier.weight(1f),
                        color = AdventurePalette.ink,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (selected) Text("✓", color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
        }
    }
}

private fun String.toPatternNameFa(): String = when (this) {
    "leaf" -> "برگ"
    "star" -> "ستاره"
    "heart" -> "قلب"
    else -> "شکل"
}
