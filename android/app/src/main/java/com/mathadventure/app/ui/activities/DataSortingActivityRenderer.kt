@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui




import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.DataSortingEngine
import com.mathadventure.app.core.learning.SortItem
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.theme.LocalReduceMotion
import com.mathadventure.app.ui.theme.mathAdventureMotionSpec
import com.mathadventure.app.ui.theme.animateContentSizeForMotion

@Composable
internal fun CategorySortingBoard(
    itemAssetId: String,
    itemLabelFa: String,
    questionFa: String,
    categories: List<Pair<String, String>>,
    items: List<SortItem> = emptyList(),
    enabled: Boolean,
    initialDraft: String? = null,
    onDraftChanged: (String) -> Unit = {},
    onSelect: (String) -> Unit,
    showPromptText: Boolean = true,
) {
    if (items.isEmpty()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.softGreen,
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CountingObjectToken(itemAssetId, Modifier.size(48.dp))
                Text(itemLabelFa, style = MaterialTheme.typography.titleMedium, color = AdventurePalette.ink)
            }
        }
        if (showPromptText) Text(questionFa, style = MaterialTheme.typography.titleSmall, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
        categories.forEach { (categoryId, labelFa) ->
            AccessibleChoice(labelFa = labelFa, selected = false, enabled = enabled, onClick = { onSelect(categoryId) })
        }
        return
    }

    val sortCategories = remember(categories) { categories.map { com.mathadventure.app.core.learning.SortCategory(it.first, it.second) } }
    val draftKey = items.joinToString("|") { it.itemId } + categories.joinToString("|") { it.first }
    var encoded by rememberSaveable(draftKey, initialDraft) { mutableStateOf(initialDraft.orEmpty()) }
    val state = DataSortingEngine.restoreDraft(items, sortCategories, encoded)
    val unassigned = items.filterNot { it.itemId in state.assignments }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp).animateContentSizeForMotion(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (showPromptText) {
                Text(questionFa, color = AdventurePalette.ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.SemiBold)
                Text(
                    "${state.assignedCount.toPersianDigits()} از ${items.size.toPersianDigits()} شیء دسته‌بندی شده",
                    color = AdventurePalette.tealDark,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
            if (items.isNotEmpty()) {
                if (showPromptText) Text("برای انتخاب یا جابه‌جایی، یک شیء را لمس کن", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    items.forEach { item ->
                        val isSelected = state.selectedItemId == item.itemId
                        val assignedCategoryLabel = categories.firstOrNull { it.first == state.assignments[item.itemId] }?.second
                        val itemScale by animateFloatAsState(if (isSelected) 1.045f else 1f, animationSpec = mathAdventureMotionSpec(LocalReduceMotion.current), label = "sorting-item-bounce")
                        val itemBackground by animateColorAsState(if (isSelected) AdventurePalette.softOrange else AdventurePalette.surface, animationSpec = mathAdventureMotionSpec(LocalReduceMotion.current), label = "sorting-item-background")
                        Surface(
                            modifier = Modifier.graphicsLayer { scaleX = itemScale; scaleY = itemScale }
                                .height(56.dp)
                                .clickable(enabled = enabled, role = Role.Button) {
                                    val next = DataSortingEngine.selectItem(state, item.itemId)
                                    encoded = DataSortingEngine.encodeDraft(next)
                                    onDraftChanged(encoded)
                                }
                                .semantics {
                                    contentDescription = item.itemLabelFa
                                    stateDescription = if (isSelected) "انتخاب شده" else "انتخاب نشده"
                                },
                            color = itemBackground,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(2.dp, if (isSelected) AdventurePalette.orange else AdventurePalette.border),
                        ) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(item.glyphFa.ifBlank { "●" }, fontSize = 22.sp)
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(item.itemLabelFa, color = AdventurePalette.ink, fontWeight = FontWeight.Medium)
                                    if (assignedCategoryLabel != null) Text("در $assignedCategoryLabel", color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
            if (unassigned.isEmpty() && showPromptText) {
                Text("همهٔ اشیا فعلاً دسته دارند؛ برای اصلاح، هر شیء را دوباره انتخاب کن.", color = AdventurePalette.muted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            }
            if (showPromptText) Text("حالا دستهٔ مناسب را لمس کن", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
            categories.forEach { (categoryId, labelFa) ->
                val assignedItems = items.filter { state.assignments[it.itemId] == categoryId }
                val basketScale by animateFloatAsState(if (assignedItems.isEmpty()) 1f else 1.025f, animationSpec = mathAdventureMotionSpec(LocalReduceMotion.current), label = "sorting-basket-arrival")
                val basketBackground by animateColorAsState(if (state.selectedItemId != null) AdventurePalette.softBlue else AdventurePalette.surface, animationSpec = mathAdventureMotionSpec(LocalReduceMotion.current), label = "sorting-basket-highlight")
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .graphicsLayer { scaleX = basketScale; scaleY = basketScale }
                        .clickable(enabled = enabled && state.selectedItemId != null, role = Role.Button) {
                            val next = DataSortingEngine.assignSelected(state, categoryId)
                            if (next != state) {
                                encoded = DataSortingEngine.encodeDraft(next)
                                onDraftChanged(encoded)
                            }
                        }
                        .semantics {
                            contentDescription = "دستهٔ $labelFa"
                            stateDescription = "${assignedItems.size.toPersianDigits()} شیء"
                        },
                    color = basketBackground,
                    shape = RoundedCornerShape(15.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
                ) {
                    Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(labelFa, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                            Surface(color = AdventurePalette.softGreen, shape = CircleShape) {
                                Text(assignedItems.size.toPersianDigits(), modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (assignedItems.isNotEmpty()) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                assignedItems.forEach { item ->
                                    Surface(color = AdventurePalette.cream, shape = RoundedCornerShape(10.dp)) {
                                        Row(Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(item.glyphFa.ifBlank { "●" })
                                            Text(item.itemLabelFa, color = AdventurePalette.ink, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val next = DataSortingEngine.undo(state)
                        encoded = DataSortingEngine.encodeDraft(next)
                        onDraftChanged(encoded)
                    },
                    enabled = enabled && state.undoHistory.isNotEmpty(),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text("واگرد") }
                OutlinedButton(
                    onClick = {
                        val next = DataSortingEngine.reset(state)
                        encoded = DataSortingEngine.encodeDraft(next)
                        onDraftChanged(encoded)
                    },
                    enabled = enabled && (state.assignments.isNotEmpty() || state.selectedItemId != null),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text("شروع دوباره") }
            }
            if (state.isComplete) {
                Text("دسته‌بندی همهٔ اشیا انجام شد؛ پاسخ را ثبت کن.", color = AdventurePalette.tealDark, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                androidx.compose.material3.Button(
                    onClick = { onSelect(DataSortingEngine.encodeDraft(state)) },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    shape = RoundedCornerShape(15.dp),
                ) { Text("ثبت دسته‌بندی") }
            }
        }
    }
}
