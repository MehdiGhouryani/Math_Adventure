@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui




import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.remember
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
import com.mathadventure.app.core.learning.ActivityAccessibilityText
import com.mathadventure.app.core.learning.ObjectManipulationEngine
import com.mathadventure.app.core.learning.ObjectManipulationState
import com.mathadventure.app.core.learning.ObjectManipulationSnapshot
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.theme.LocalReduceMotion
import com.mathadventure.app.ui.theme.mathAdventureMotionSpec
import com.mathadventure.app.ui.theme.animateContentSizeForMotion
import com.mathadventure.app.ui.components.TactileMathToken

private fun ObjectManipulationState.toCombineDraft(): String {
    fun encode(first: List<String>, second: List<String>, combined: List<String>): String =
        listOf(first.joinToString(","), second.joinToString(","), combined.joinToString(",")).joinToString("|")
    val current = encode(firstGroup, secondGroup, combinedGroup)
    val history = undoSnapshots.map { encode(it.firstGroup, it.secondGroup, it.combinedGroup) }
    return (listOf(current) + history).joinToString("~")
}

private fun decodeCombineDraft(base: ObjectManipulationState, draft: String?): ObjectManipulationState {
    if (draft.isNullOrBlank()) return base
    val expectedIds = (base.firstGroup + base.secondGroup).toSet()
    fun parseState(value: String): Triple<List<String>, List<String>, List<String>>? {
        val parts = value.split('|', limit = 3)
        if (parts.size != 3) return null
        val groups = parts.map { part -> part.split(',').filter(String::isNotBlank) }
        val all = groups.flatten()
        if (all.size != expectedIds.size || all.toSet() != expectedIds) return null
        return Triple(groups[0], groups[1], groups[2])
    }
    val segments = draft.split('~')
    val current = parseState(segments.first()) ?: return base
    val snapshots = segments.drop(1).mapNotNull(::parseState).map { (first, second, combined) ->
        ObjectManipulationSnapshot(first, second, combined, emptyList())
    }
    return ObjectManipulationState(
        firstGroup = current.first,
        secondGroup = current.second,
        combinedGroup = current.third,
        undoSnapshots = snapshots,
    )
}

@Composable
internal fun CombineGroupsBoard(
    firstCount: Int,
    secondCount: Int,
    objectAssetId: String,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmitNumber: (Int) -> Unit,
    allowMoveBetweenGroups: Boolean = true,
    allowCombineAll: Boolean = true,
) {
    val base = remember(firstCount, secondCount) { ObjectManipulationEngine.createCombine(firstCount, secondCount) }
    var encodedState by rememberSaveable(firstCount, secondCount, initialDraft) {
        mutableStateOf(initialDraft ?: base.toCombineDraft())
    }
    var selectedMoveId by rememberSaveable(firstCount, secondCount, initialDraft) { mutableStateOf("") }
    val state = decodeCombineDraft(base, encodedState)
    fun commit(next: ObjectManipulationState) {
        encodedState = next.toCombineDraft()
        selectedMoveId = ""
        onDraftChanged(encodedState)
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            if (!allowMoveBetweenGroups && !allowCombineAll) {
                "هر مهره را لمس کن و بعد دکمهٔ «سینی مشترک» را بزن."
            } else {
                "مهره را لمس کن، سپس مقصدش را انتخاب کن. می‌توانی گروه‌ها را جابه‌جا یا با هم ترکیب کنی."
            },
            color = AdventurePalette.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ObjectGroup(
                modifier = Modifier.weight(1f), label = "گروه اول", ids = state.firstGroup,
                assetId = objectAssetId, enabled = enabled, selectedId = selectedMoveId,
            ) { id -> selectedMoveId = if (selectedMoveId == id) "" else id }
            ObjectGroup(
                modifier = Modifier.weight(1f), label = "گروه دوم", ids = state.secondGroup,
                assetId = objectAssetId, enabled = enabled, selectedId = selectedMoveId,
            ) { id -> selectedMoveId = if (selectedMoveId == id) "" else id }
        }
        if (selectedMoveId.isNotBlank()) {
            Text("یک مهره انتخاب شد؛ مقصد را لمس کن.", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            if (allowMoveBetweenGroups) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    OutlinedButton(
                        onClick = { commit(ObjectManipulationEngine.moveBetweenGroups(state, selectedMoveId)) },
                        enabled = enabled && (selectedMoveId in state.firstGroup || selectedMoveId in state.secondGroup),
                        modifier = Modifier.weight(1f),
                    ) { Text("گروه دیگر") }
                    androidx.compose.material3.Button(
                        onClick = { commit(ObjectManipulationEngine.moveToCombined(state, selectedMoveId)) },
                        enabled = enabled && (selectedMoveId in state.firstGroup || selectedMoveId in state.secondGroup),
                        modifier = Modifier.weight(1f),
                    ) { Text("سینی مشترک") }
                }
            } else {
                androidx.compose.material3.Button(
                    onClick = { commit(ObjectManipulationEngine.moveToCombined(state, selectedMoveId)) },
                    enabled = enabled && (selectedMoveId in state.firstGroup || selectedMoveId in state.secondGroup),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) { Text("سینی مشترک") }
            }
        }
        ObjectGroup(
            modifier = Modifier.fillMaxWidth(), label = "سینی مشترک", ids = state.combinedGroup,
            assetId = objectAssetId, enabled = enabled, selectedId = "",
        ) { id -> commit(ObjectManipulationEngine.returnToSourceGroup(state, id)) }
        Text("${state.combinedGroup.size.toPersianDigits()} از ${state.totalCount.toPersianDigits()} مهره در سینی مشترک", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            if (allowCombineAll) {
                OutlinedButton(
                    onClick = { commit(ObjectManipulationEngine.combineAll(state)) },
                    enabled = enabled && (state.firstGroup.isNotEmpty() || state.secondGroup.isNotEmpty()),
                    modifier = Modifier.weight(1f),
                ) { Text("ترکیب همه") }
            }
            OutlinedButton(
                onClick = { commit(ObjectManipulationEngine.undo(state)) },
                enabled = enabled && state.undoSnapshots.isNotEmpty(),
                modifier = Modifier.weight(1f),
            ) { Text("بازگردانی") }
            OutlinedButton(
                onClick = { commit(ObjectManipulationEngine.resetCombine(state)) },
                enabled = enabled && encodedState != base.toCombineDraft(),
                modifier = Modifier.weight(1f),
            ) { Text("بازنشانی") }
        }
        androidx.compose.material3.Button(
            onClick = { onSubmitNumber(state.totalCount) },
            enabled = enabled && state.firstGroup.isEmpty() && state.secondGroup.isEmpty() && state.combinedGroup.size == state.totalCount,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) { Text("ترکیب کامل شد؛ ثبت تعداد") }
    }
}

@Composable
private fun ObjectGroup(
    modifier: Modifier,
    label: String,
    ids: List<String>,
    assetId: String,
    enabled: Boolean,
    selectedId: String,
    onTap: (String) -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    val countScale by animateFloatAsState(
        if (ids.isEmpty()) 0.96f else 1f,
        animationSpec = mathAdventureMotionSpec(reduceMotion),
        label = "object-group-arrival",
    )
    Card(
        modifier = modifier.animateContentSizeForMotion(),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = when (label) {
            "گروه اول" -> Color(0xFFFFF3DE)
            "گروه دوم" -> Color(0xFFEAF4F4)
            else -> AdventurePalette.cream
        }),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                Surface(color = AdventurePalette.surface, shape = CircleShape) {
                    Text(ids.size.toPersianDigits(), modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                }
            }
            FlowRow(
                modifier = Modifier.animateContentSizeForMotion().graphicsLayer { scaleX = countScale; scaleY = countScale },
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ids.forEachIndexed { index, id ->
                    val objectNumber = id.substringAfterLast('-').toIntOrNull()?.plus(1) ?: index + 1
                    TactileMathToken(
                        assetId = assetId,
                        objectNameFa = ActivityAccessibilityText.objectInGroupLabel(objectNumber, label),
                        selected = selectedId == id,
                        enabled = enabled,
                        onClick = { onTap(id) },
                        modifier = Modifier.padding(2.dp).size(48.dp),
                        minimumTouchTarget = 48.dp,
                        glyphSize = 28.dp,
                        selectedStateFa = "انتخاب‌شده",
                        unselectedStateFa = "انتخاب‌نشده",
                    )
                }
                if (ids.isEmpty()) Text("خالی", color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

private fun ObjectManipulationState.toRemovalDraft(): String {
    fun encode(snapshot: ObjectManipulationSnapshot): String = listOf(
        snapshot.firstGroup.joinToString(","),
        snapshot.secondGroup.joinToString(","),
        snapshot.combinedGroup.joinToString(","),
        snapshot.removedItems.joinToString(","),
    ).joinToString("|")
    val current = encode(ObjectManipulationSnapshot(firstGroup, secondGroup, combinedGroup, removedItems))
    return (listOf(current) + undoSnapshots.map(::encode)).joinToString("~")
}

private fun decodeRemovalDraft(base: ObjectManipulationState, draft: String?): ObjectManipulationState {
    if (draft.isNullOrBlank()) return base
    val expectedIds = base.firstGroup.toSet()
    fun parse(value: String): ObjectManipulationSnapshot? {
        val groups = value.split('|', limit = 4)
        if (groups.size != 4) return null
        val parsed = groups.map { it.split(',').filter(String::isNotBlank) }
        val all = parsed.flatten()
        if (all.size != expectedIds.size || all.distinct().size != all.size || all.toSet() != expectedIds) return null
        return ObjectManipulationSnapshot(parsed[0], parsed[1], parsed[2], parsed[3])
    }
    val snapshots = draft.split('~').mapNotNull(::parse)
    val current = snapshots.firstOrNull() ?: return base
    return ObjectManipulationState(
        firstGroup = current.firstGroup,
        secondGroup = current.secondGroup,
        combinedGroup = current.combinedGroup,
        removedItems = current.removedItems,
        undoSnapshots = snapshots.drop(1),
    )
}

@Composable
internal fun RemoveObjectsBoard(
    totalCount: Int,
    removedCount: Int,
    objectAssetId: String,
    objectNameFa: String = "مهره",
    objectUnitPluralFa: String = "مهره",
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmitNumber: (Int) -> Unit,
) {
    val base = remember(totalCount) { ObjectManipulationEngine.createRemoval(totalCount) }
    var encodedState by rememberSaveable(totalCount, initialDraft) { mutableStateOf(initialDraft ?: base.toRemovalDraft()) }
    val state = decodeRemovalDraft(base, encodedState)
    fun commit(next: ObjectManipulationState) {
        encodedState = next.toRemovalDraft()
        onDraftChanged(encodedState)
    }

    Column(Modifier.fillMaxWidth().animateContentSizeForMotion(), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("برای برداشتن، هر $objectNameFa را لمس کن. برای اصلاح، شیء برداشته‌شده را لمس کن.", color = AdventurePalette.ink, textAlign = TextAlign.Center)
        Text("${objectUnitPluralFa}\u200Cهای باقی‌مانده", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.Center, verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth().animateContentSizeForMotion()) {
            state.firstGroup.forEachIndexed { index, id ->
                Surface(
                    modifier = Modifier.padding(3.dp).size(48.dp).clickable(enabled = enabled, role = Role.Button) {
                        commit(ObjectManipulationEngine.remove(state, id))
                    }.semantics {
                        contentDescription = if (objectNameFa == "مهره") ActivityAccessibilityText.objectActionLabel("برداشتن", index + 1) else "برداشتن $objectNameFa شماره ${(index + 1).toPersianDigits()}"
                        stateDescription = "$objectNameFa هنوز برداشته نشده"
                    },
                    color = AdventurePalette.softGreen,
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
                ) { Box(contentAlignment = Alignment.Center) { CountingObjectToken(objectAssetId, Modifier.size(32.dp)) } }
            }
            if (state.firstGroup.isEmpty()) Text("همهٔ ${objectUnitPluralFa}\u200Cها برداشته شده‌اند.", color = AdventurePalette.muted)
        }
        if (state.removedItems.isNotEmpty()) {
            Text("برداشته‌شده‌ها؛ لمس کن تا برگردند", color = AdventurePalette.muted, style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.Center, verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.animateContentSizeForMotion()) {
                state.removedItems.forEachIndexed { index, id ->
                    Surface(
                        modifier = Modifier.padding(3.dp).size(48.dp).clickable(enabled = enabled, role = Role.Button) {
                            commit(ObjectManipulationEngine.restoreRemoved(state, id))
                        }.semantics {
                            contentDescription = if (objectNameFa == "مهره") ActivityAccessibilityText.objectActionLabel("بازگرداندن", index + 1) else "بازگرداندن $objectNameFa شماره ${(index + 1).toPersianDigits()}"
                            stateDescription = "$objectNameFa برداشته شده"
                        },
                        color = AdventurePalette.softOrange.copy(alpha = 0.55f), shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.orange),
                    ) { Box(contentAlignment = Alignment.Center) { CountingObjectToken(objectAssetId, Modifier.size(30.dp)) } }
                }
            }
        }
        TallyResult("تعداد باقی‌مانده", state.remainingCount, state.removedItems.size == removedCount)
        Text(
            "${state.removedItems.size.toPersianDigits()} از ${removedCount.toPersianDigits()} $objectUnitPluralFa برداشته شده · ${state.remainingCount.toPersianDigits()} $objectUnitPluralFa مانده",
            color = AdventurePalette.tealDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { commit(ObjectManipulationEngine.undo(state)) },
                enabled = enabled && state.undoSnapshots.isNotEmpty(),
                modifier = Modifier.weight(1f),
            ) { Text("برگرداندن آخرین تغییر") }
            OutlinedButton(
                onClick = { commit(ObjectManipulationEngine.resetRemoval(state)) },
                enabled = enabled && state.removedItems.isNotEmpty(),
                modifier = Modifier.weight(1f),
            ) { Text("بازنشانی") }
        }
        androidx.compose.material3.Button(
            onClick = { onSubmitNumber(state.remainingCount) },
            enabled = enabled && state.removedItems.size == removedCount,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text("ثبت تعداد باقی‌مانده") }
    }
}
