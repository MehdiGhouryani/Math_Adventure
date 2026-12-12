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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.RoundedCornerShape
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
                val trailLit = selectedValue >= 0 &&
                    value != shownNumber &&
                    value != selectedValue &&
                    value in minOf(shownNumber, selectedValue)..maxOf(shownNumber, selectedValue)
                val reduceMotion = LocalReduceMotion.current
                val markerScale by animateFloatAsState(
                    if (selected) 1.12f else 1f,
                    animationSpec = mathAdventureMotionSpec(reduceMotion),
                    label = "number-path-marker-hop",
                )
                val background by animateColorAsState(
                    when {
                        selected -> AdventurePalette.softOrange
                        trailLit -> AdventurePalette.softGreen
                        value == shownNumber -> AdventurePalette.softBlue
                        else -> AdventurePalette.surface
                    },
                    animationSpec = mathAdventureMotionSpec(reduceMotion),
                    label = "number-path-node",
                )
                val borderColor by animateColorAsState(
                    if (selected || trailLit) AdventurePalette.teal else AdventurePalette.border,
                    animationSpec = mathAdventureMotionSpec(reduceMotion),
                    label = "number-path-border",
                )
                Surface(
                    modifier = Modifier
                        .size(58.dp)
                        .semantics {
                            contentDescription = "عدد ${value.toPersianDigits()} روی مسیر"
                            role = Role.Button
                            stateDescription = when {
                                selected -> "نشانگر روی این سنگ است؛ انتخاب‌شده"
                                trailLit -> "ردپای مسیر روشن است"
                                value == shownNumber -> "عدد راهنما"
                                else -> "برای رفتن به این سنگ لمس کن"
                            }
                        }
                        .clickable(enabled = enabled) {
                            selectedValue = value
                            onSelect(value)
                        },
                    color = background,
                    shape = RoundedCornerShape(17.dp),
                    border = androidx.compose.foundation.BorderStroke(if (selected || trailLit) 2.dp else 1.dp, borderColor),
                    shadowElevation = if (selected || trailLit) 4.dp else 1.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            if (selected) {
                                Text("🐦", fontSize = 16.sp, modifier = Modifier.graphicsLayer { scaleX = markerScale; scaleY = markerScale })
                            } else {
                                Text(if (trailLit) "•" else "✦", color = AdventurePalette.teal, fontSize = 12.sp)
                            }
                            Text(value.toPersianDigits(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                    }
                }
            }
        }
        Text(
            if (selectedValue >= 0) "ردپای باغچه تا عدد " + selectedValue.toPersianDigits() + " روشن شده است."
            else "هر سنگ را لمس کن تا ردپای مسیر روشن شود؛ عجله‌ای نیست.",
            style = MaterialTheme.typography.bodySmall,
            color = AdventurePalette.muted,
        )
    }
}
