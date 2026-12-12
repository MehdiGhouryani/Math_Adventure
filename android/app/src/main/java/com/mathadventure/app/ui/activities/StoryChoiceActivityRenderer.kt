@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui




import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.mathadventure.app.core.learning.StoryCombineManipulation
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
    combineManipulation: StoryCombineManipulation? = null,
    initialDraft: String? = null,
    onDraftChanged: (String) -> Unit = {},
) {
    val reduceMotion = LocalReduceMotion.current
    var selectedOption by rememberSaveable(storyFa, questionFa, options.joinToString("|") { it.optionId }) {
        mutableStateOf("")
    }
    var manipulationComplete by rememberSaveable(
        storyFa,
        questionFa,
        combineManipulation?.firstCount,
        combineManipulation?.secondCount,
        combineManipulation?.completionOptionId,
    ) {
        mutableStateOf(false)
    }
    Column(Modifier.fillMaxWidth().animateContentSizeForMotion(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (showPromptText) {
            Surface(color = AdventurePalette.softOrange, shape = RoundedCornerShape(18.dp)) {
                Text(storyFa, modifier = Modifier.fillMaxWidth().padding(14.dp), color = AdventurePalette.ink, textAlign = TextAlign.Center)
            }
            Text(questionFa, style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
        }
        if (combineManipulation != null) {
            Text(
                if (manipulationComplete) {
                    "دو گروه را ساختی و همهٔ مهره‌ها را به سینی مشترک بردی. حالا مدل داستان را انتخاب کن."
                } else {
                    "برای نشان‌دادن پیوستن، مهره‌های هر دو گروه را یکی‌یکی به سینی مشترک منتقل کن."
                },
                modifier = Modifier.fillMaxWidth(),
                color = AdventurePalette.tealDark,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            CombineGroupsBoard(
                firstCount = combineManipulation.firstCount,
                secondCount = combineManipulation.secondCount,
                objectAssetId = combineManipulation.objectAssetId,
                enabled = enabled,
                initialDraft = initialDraft,
                onDraftChanged = {
                    manipulationComplete = false
                    selectedOption = ""
                    onDraftChanged(it)
                },
                onSubmitNumber = { manipulationComplete = true },
                allowMoveBetweenGroups = false,
                allowCombineAll = false,
            )
        }
        if (combineManipulation == null || manipulationComplete) {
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
                animationSpec = mathAdventureMotionSpec(reduceMotion),
                label = "story-choice-outline",
            )
            val symbolScale by animateFloatAsState(if (selected) 1.12f else 1f, animationSpec = mathAdventureMotionSpec(reduceMotion), label = "story-choice-symbol-land")
            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = 88.dp)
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
                    Surface(
                        color = when (option.visualType) {
                            "combine" -> Color(0xFFFFE8C4)
                            "remove" -> Color(0xFFFFE3DC)
                            "equal" -> Color(0xFFDDF1E4)
                            "not_equal" -> Color(0xFFE1ECFA)
                            else -> AdventurePalette.softBlue
                        },
                        shape = RoundedCornerShape(15.dp),
                        modifier = Modifier.size(58.dp).graphicsLayer { scaleX = symbolScale; scaleY = symbolScale },
                    ) {
                        Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) { Text(symbol, fontSize = 31.sp, color = AdventurePalette.tealDark, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold) }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(option.labelFa, color = AdventurePalette.ink, textAlign = TextAlign.Start, fontWeight = FontWeight.SemiBold)
                        Text(when (option.visualType) {
                            "combine" -> "دو دسته کنار هم"
                            "remove" -> "برداشتن از یک دسته"
                            "equal" -> "مقدارهای برابر"
                            "not_equal" -> "مقدارهای نابرابر"
                            "greater_than" -> "بزرگ‌تر بودن"
                            "less_than" -> "کوچک‌تر بودن"
                            else -> "به تصویر نگاه کن و انتخاب کن"
                        }, color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
                    }
                    if (selected) Text("✓", color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                }
            }
        }
        }
    }
}
