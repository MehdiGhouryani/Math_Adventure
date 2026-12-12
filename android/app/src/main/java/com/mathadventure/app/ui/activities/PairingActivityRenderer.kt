@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui




import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.core.learning.PairingEngine
import com.mathadventure.app.core.learning.PairingState
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.theme.LocalReduceMotion
import com.mathadventure.app.ui.theme.mathAdventureMotionSpec
import com.mathadventure.app.ui.theme.animateContentSizeForMotion

@Composable
internal fun PairingBoard(
    leftLabel: String,
    leftCount: Int,
    rightLabel: String,
    rightCount: Int,
    assetId: String,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onComplete: (String) -> Unit,
) {
    val key = "$leftCount:$rightCount"
    val restoredParts = initialDraft.orEmpty().split('#', limit = 2)
    var encodedPairs by rememberSaveable(key, initialDraft) { mutableStateOf(restoredParts.getOrNull(1).orEmpty()) }
    var selectedLeft by rememberSaveable(key, initialDraft) { mutableStateOf(restoredParts.firstOrNull()?.toIntOrNull() ?: -1) }
    val usedLeft = mutableSetOf<Int>()
    val usedRight = mutableSetOf<Int>()
    val pairs = encodedPairs.split(';').mapNotNull { token ->
        val parts = token.split(':')
        val left = parts.getOrNull(0)?.toIntOrNull()
        val right = parts.getOrNull(1)?.toIntOrNull()
        if (parts.size != 2 || left == null || right == null ||
            left !in 0 until leftCount || right !in 0 until rightCount ||
            left in usedLeft || right in usedRight
        ) null else {
            usedLeft += left
            usedRight += right
            left to right
        }
    }.toMap()
    val state = PairingState(leftCount, rightCount, pairs)
    val selectedLeftIndex = selectedLeft.takeIf { it in 0 until leftCount && it !in pairs } ?: -1

    Card(
        modifier = Modifier.fillMaxWidth().animateContentSizeForMotion(),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("اول یکی از دو طرف را انتخاب کن، سپس جفت آن را پیدا کن.", color = AdventurePalette.ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(leftLabel, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    repeat(leftCount) { index ->
                        PairItem(
                            label = "${leftLabel}، ${(index + 1).toPersianDigits()}", assetId = assetId,
                            selected = selectedLeftIndex == index, paired = index in pairs,
                            enabled = enabled,
                            onClick = {
                                if (index in pairs) {
                                    encodedPairs = (pairs - index).entries.joinToString(";") { "${it.key}:${it.value}" }
                                    onDraftChanged("$selectedLeft#$encodedPairs")
                                } else {
                                    selectedLeft = if (selectedLeftIndex == index) -1 else index
                                    onDraftChanged("$selectedLeft#$encodedPairs")
                                }
                            },
                        )
                    }
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(rightLabel, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    repeat(rightCount) { index ->
                        val isPaired = index in pairs.values
                        PairItem(
                            label = "${rightLabel}، ${(index + 1).toPersianDigits()}", assetId = assetId,
                            selected = false, paired = isPaired, enabled = enabled && selectedLeftIndex >= 0 && !isPaired,
                            onClick = {
                                if (selectedLeftIndex >= 0 && !isPaired) {
                                    val updated = PairingEngine.connect(state, selectedLeftIndex, index)
                                    if (updated != null) {
                                        encodedPairs = updated.pairs.entries.joinToString(";") { "${it.key}:${it.value}" }
                                        selectedLeft = -1
                                        onDraftChanged("-1#$encodedPairs")
                                    }
                                }
                            },
                        )
                    }
                }
            }
            if (pairs.isNotEmpty()) {
                Text("جفت‌های ساخته‌شده", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                pairs.entries.sortedBy { it.key }.forEach { (left, right) ->
                    PairConnector(
                        label = "${(left + 1).toPersianDigits()}  ↔  ${(right + 1).toPersianDigits()}",
                        enabled = enabled,
                        onRemove = {
                            encodedPairs = PairingEngine.disconnect(state, left).pairs.entries.joinToString(";") { "${it.key}:${it.value}" }
                            onDraftChanged("${selectedLeftIndex}#$encodedPairs")
                        },
                    )
                }
            }
            Text("${state.pairedCount.toPersianDigits()} جفت ساخته شد · ${state.unpairedLeft.size.toPersianDigits()} شیء در طرف اول و ${state.unpairedRight.size.toPersianDigits()} شیء در طرف دوم بدون جفت مانده‌اند", color = AdventurePalette.muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { encodedPairs = ""; selectedLeft = -1; onDraftChanged("") }, enabled = enabled && (pairs.isNotEmpty() || selectedLeftIndex >= 0), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("شروع دوباره") }
                androidx.compose.material3.Button(onClick = { onComplete(state.comparison) }, enabled = enabled && state.isComplete, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) { Text("ثبت مقایسه") }
            }
        }
    }
}

@Composable
private fun PairItem(
    label: String,
    assetId: String,
    selected: Boolean,
    paired: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        if (selected || paired) 1.045f else 1f,
        animationSpec = mathAdventureMotionSpec(reduceMotion),
        label = "pair-item-spring",
    )
    Surface(
        modifier = Modifier.fillMaxWidth().height(48.dp).graphicsLayer { scaleX = scale; scaleY = scale }.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label; stateDescription = when { paired -> "جفت‌شده"; selected -> "انتخاب‌شده"; else -> "آزاد" } },
        color = when { paired -> AdventurePalette.softGreen; selected -> AdventurePalette.softOrange; else -> AdventurePalette.surface },
        shape = RoundedCornerShape(13.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (paired) AdventurePalette.teal else AdventurePalette.border),
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            CountingObjectToken(assetId, Modifier.size(27.dp))
            Text(if (paired) "  ✓" else if (selected) "  انتخاب شد" else "  لمس کن", color = AdventurePalette.ink, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun PairConnector(label: String, enabled: Boolean, onRemove: () -> Unit) {
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(1.025f, animationSpec = mathAdventureMotionSpec(reduceMotion), label = "pair-connector-arrival")
    Surface(
        color = AdventurePalette.softGreen,
        shape = RoundedCornerShape(50),
        border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
        modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale }
            .semantics { contentDescription = "اتصال جفت‌شده؛ " + label },
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Canvas(Modifier.size(26.dp, 18.dp)) {
                    val mid = size.height / 2f
                    drawLine(Color(0xFF4F9B78), Offset(1.dp.toPx(), mid), Offset(size.width - 1.dp.toPx(), mid), strokeWidth = 3.dp.toPx())
                    drawCircle(Color(0xFFFFB85C), radius = 4.dp.toPx(), center = Offset(size.width / 2f, mid))
                }
                Text(label, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
            }
            androidx.compose.material3.TextButton(
                onClick = onRemove,
                enabled = enabled,
                modifier = Modifier.height(48.dp),
            ) { Text("اصلاح") }
        }
    }
}
