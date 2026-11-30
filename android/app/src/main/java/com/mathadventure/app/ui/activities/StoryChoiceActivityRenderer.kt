@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui




import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.StoryChoiceOption
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.theme.LocalReduceMotion
import com.mathadventure.app.ui.theme.mathAdventureMotionSpec
import com.mathadventure.app.ui.theme.animateContentSizeForMotion

@Composable
internal fun StoryChoiceBoard(
    storyFa: String,
    questionFa: String,
    options: List<StoryChoiceOption>,
    enabled: Boolean,
    onSelect: (String) -> Unit,
    showPromptText: Boolean = true,
) {
    val reduceMotion = LocalReduceMotion.current
    var selectedOption by rememberSaveable(storyFa, questionFa, options.joinToString("|") { it.optionId }) {
        mutableStateOf("")
    }
    Column(Modifier.fillMaxWidth().animateContentSizeForMotion(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (showPromptText) {
            Surface(color = AdventurePalette.softOrange, shape = RoundedCornerShape(18.dp)) {
                Text(storyFa, modifier = Modifier.fillMaxWidth().padding(14.dp), color = AdventurePalette.ink, textAlign = TextAlign.Center)
            }
            Text(questionFa, style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
        }
        options.forEach { option ->
            val symbol = when (option.visualType) {
                "combine" -> "+"
                "remove" -> "−"
                "equal" -> "="
                "not_equal" -> "≠"
                "greater_than" -> ">"
                "less_than" -> "<"
                else -> "•"
            }
            val selected = selectedOption == option.optionId
            val background by animateColorAsState(
                if (selected) AdventurePalette.softGreen else AdventurePalette.surface,
                label = "story-choice-background",
            )
            val outline by animateColorAsState(
                if (selected) AdventurePalette.teal else AdventurePalette.border,
                label = "story-choice-outline",
            )
            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = 66.dp)
                    .semantics {
                        contentDescription = "$symbol، ${option.labelFa}"
                        role = Role.Button
                        stateDescription = if (selected) "انتخاب‌شده" else "انتخاب‌نشده"
                    }
                    .clickable(enabled = enabled, role = Role.Button) {
                        selectedOption = option.optionId
                        onSelect(option.optionId)
                    },
                color = background,
                shape = RoundedCornerShape(17.dp),
                border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, outline),
                shadowElevation = if (selected) 2.dp else 0.dp,
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(color = AdventurePalette.softBlue, shape = CircleShape) {
                        Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) { Text(symbol, fontSize = 25.sp, color = AdventurePalette.tealDark, textAlign = TextAlign.Center) }
                    }
                    Text(option.labelFa, modifier = Modifier.weight(1f), color = AdventurePalette.ink, textAlign = TextAlign.Start)
                    if (selected) Text("✓", color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
