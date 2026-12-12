@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui

import com.mathadventure.app.core.learning.ActivityAccessibilityText



import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.math.atan2

@Composable
internal fun SymmetryBoard(
    rows: Int,
    columns: Int,
    axisOrientation: String,
    axisIndex: Int,
    givenCells: List<String>,
    selectableCells: List<String>,
    selectionLimit: Int,
    selectedCellIds: List<String>,
    enabled: Boolean,
    onSelectCell: (String) -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
) {
    val selectable = selectableCells.toSet()
    val given = givenCells.toSet()
    val selected = selectedCellIds.toSet()
    val axisIsVertical = axisOrientation == "vertical"
    Box(modifier = Modifier.fillMaxWidth()) {
        // Keep every cell at the 48dp accessibility minimum; the board pans on narrow screens.
        val cellGap = 1.dp
        val cellWidth = 48.dp
        val gridWidth = cellWidth * columns + cellGap * (columns - 1)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                "محور تقارن",
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val horizontalScrollState = rememberScrollState()
                val needsHorizontalScroll = maxWidth < gridWidth
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (needsHorizontalScroll) {
                        Text(
                            "برای دیدن همهٔ خانه‌ها، شبکه را به چپ و راست بکش.",
                            modifier = Modifier.fillMaxWidth(),
                            color = AdventurePalette.muted,
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                        )
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .horizontalScroll(horizontalScrollState)
                                .semantics { contentDescription = "شبکهٔ تقارن" },
                            horizontalArrangement = Arrangement.Start,
                        ) {
                            Box(modifier = Modifier.width(gridWidth)) {
                                Column(verticalArrangement = Arrangement.spacedBy(cellGap)) {
                                    repeat(rows) { row ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(cellGap)) {
                                            repeat(columns) { column ->
                                                val cellId = "r${row}c${column}"
                                                val isAxis = if (axisIsVertical) column == axisIndex else row == axisIndex
                                                if (isAxis) {
                                                    Box(
                                                        modifier = Modifier.size(width = cellWidth, height = 48.dp),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Text(
                                                            if (axisIsVertical) "│" else "─",
                                                            color = AdventurePalette.orange,
                                                            fontSize = 34.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = if (
                                                                (axisIsVertical && row == 0) ||
                                                                (!axisIsVertical && column == 0)
                                                            ) Modifier.semantics {
                                                                contentDescription = "محور تقارن"
                                                            } else Modifier,
                                                        )
                                                    }
                                                } else {
                                                    val isGiven = cellId in given
                                                    val isSelected = cellId in selected
                                                    val canSelect = cellId in selectable
                                                    val canSelectNow = canSelect && enabled && !isSelected && selectedCellIds.size < selectionLimit
                                                    val description = when {
                                                        isGiven -> "خانهٔ داده‌شده"
                                                        isSelected -> "خانهٔ انتخاب‌شده"
                                                        canSelect -> "خانهٔ آینه‌ای خالی"
                                                        else -> "خانهٔ خالی"
                                                    } + "، سطر ${(row + 1).toPersianDigits()} ستون ${(column + 1).toPersianDigits()}"
                                                    Surface(
                                                        modifier = Modifier.size(48.dp).then(
                                                                if (canSelectNow) {
                                                                    Modifier.clickable(role = Role.Button) { onSelectCell(cellId) }
                                                                } else {
                                                                    Modifier
                                                                },
                                                            )
                                                            .semantics {
                                                                contentDescription = description
                                                                stateDescription = when {
                                                                    isGiven -> "نیمهٔ داده‌شدهٔ شکل"
                                                                    isSelected -> "انتخاب شده"
                                                                    canSelectNow -> "خالی و قابل انتخاب"
                                                                    canSelect -> "تعداد انتخاب کامل شده؛ برای تلاش دوباره یک خانه را بازگردان"
                                                                    else -> "خالی"
                                                                }
                                                                if (canSelectNow) role = Role.Button
                                                            },
                                                        color = when {
                                                            isGiven -> AdventurePalette.softBlue
                                                            isSelected -> AdventurePalette.orange
                                                            else -> AdventurePalette.surface
                                                        },
                                                        shape = RoundedCornerShape(8.dp),
                                                        border = androidx.compose.foundation.BorderStroke(
                                                            1.dp,
                                                            if (isSelected) AdventurePalette.tealDark else AdventurePalette.border,
                                                        ),
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                when {
                                                                    isGiven -> "●"
                                                                    isSelected -> "✓"
                                                                    canSelect -> "○"
                                                                    else -> "·"
                                                                },
                                                                color = AdventurePalette.ink,
                                                                fontSize = 22.sp,
                                                                fontWeight = FontWeight.Bold,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Text(
                "${selectedCellIds.size.toPersianDigits()} از ${selectionLimit.toPersianDigits()} خانهٔ آینه‌ای انتخاب شد",
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onUndo,
                    enabled = enabled && selectedCellIds.isNotEmpty(),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text("یک‌قدم عقب")
                }
                OutlinedButton(
                    onClick = onReset,
                    enabled = enabled && selectedCellIds.isNotEmpty(),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text("از نو")
                }
            }
        }
    }
}
@Composable
internal fun ShapeQuestionBoard(
    shapeId: String,
    questionMode: String,
    answerOptions: List<String>,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onSelect: (String) -> Unit,
) {
    if (questionMode == "sides" || questionMode == "corners" || questionMode == "rods" || questionMode == "edges") {
        ShapeFeatureHighlighter(
            shapeId = shapeId,
            feature = questionMode,
            enabled = enabled,
            initialDraft = initialDraft,
            onDraftChanged = onDraftChanged,
            onSubmit = onSelect,
        )
    } else {
        ShapeGlyph(shapeId, Modifier.size(width = 150.dp, height = 116.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            answerOptions.forEach { option ->
                val label = when (option) {
                    "triangle" -> "مثلث"
                    "square" -> "مربع"
                    "circle" -> "دایره"
                    "rectangle" -> "مستطیل"
                    else -> option.toIntOrNull()?.toPersianDigits() ?: option
                }
                AccessibleChoice(labelFa = label, selected = false, enabled = enabled, onClick = { onSelect(option) })
            }
        }
    }
}

@Composable
private fun ShapeFeatureHighlighter(shapeId: String, feature: String, enabled: Boolean, initialDraft: String?, onDraftChanged: (String) -> Unit, onSubmit: (String) -> Unit) {
    val total = when (shapeId) {
        "triangle" -> 3
        "square", "rectangle" -> 4
        "circle" -> 0
        else -> 0
    }
    val featureLabel = featureLabelFa(feature)
    var selectedEncoded by rememberSaveable(shapeId, feature, initialDraft) { mutableStateOf(initialDraft.orEmpty()) }
    val selected = selectedEncoded.split(',').mapNotNull(String::toIntOrNull).filter { it in 0 until total }.toSet()
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ShapeFeatureGlyph(shapeId = shapeId, feature = feature, selectedIndices = selected)
        Text("هر $featureLabel را روی شکل لمس کن تا پررنگ شود.", color = AdventurePalette.ink, textAlign = TextAlign.Center)
        repeat(total) { index ->
            AccessibleChoice(
                labelFa = "$featureLabel ${(index + 1).toPersianDigits()}",
                selected = index in selected,
                enabled = enabled,
                onClick = {
                    val next = if (index in selected) selected - index else selected + index
                    selectedEncoded = next.sorted().joinToString(",")
                    onDraftChanged(selectedEncoded)
                },
            )
        }
        if (total == 0) Text("این شکل $featureLabel ندارد.", color = AdventurePalette.muted, textAlign = TextAlign.Center)
        Text("${selected.size.toPersianDigits()} از ${total.toPersianDigits()} $featureLabel انتخاب شد", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { selectedEncoded = ""; onDraftChanged("") }, enabled = enabled && selected.isNotEmpty(), modifier = Modifier.weight(1f)) { Text("پاک کردن") }
            androidx.compose.material3.Button(onClick = { onSubmit(selected.size.toString()) }, enabled = enabled && selected.size == total, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) { Text("ثبت تعداد") }
        }
    }
}

@Composable
private fun ShapeFeatureGlyph(shapeId: String, feature: String, selectedIndices: Set<Int>) {
    val points = when (shapeId) {
        "triangle" -> listOf(Offset(0.5f, 0.12f), Offset(0.12f, 0.88f), Offset(0.88f, 0.88f))
        "square" -> listOf(Offset(0.18f, 0.15f), Offset(0.82f, 0.15f), Offset(0.82f, 0.85f), Offset(0.18f, 0.85f))
        else -> listOf(Offset(0.13f, 0.2f), Offset(0.87f, 0.2f), Offset(0.87f, 0.8f), Offset(0.13f, 0.8f))
    }
    val reduceMotion = LocalReduceMotion.current
    val emphasis by animateFloatAsState(if (selectedIndices.isEmpty()) 1f else 1.22f, animationSpec = mathAdventureMotionSpec(reduceMotion), label = "shape-feature-highlight")
    Canvas(Modifier.fillMaxWidth().height(128.dp).semantics {
        contentDescription = when (shapeId) { "triangle" -> "مثلث"; "square" -> "مربع"; else -> "مستطیل" } + " با ${selectedIndices.size.toPersianDigits()} ${featureLabelFa(feature)} مشخص‌شده"
    }) {
        if (shapeId == "circle") {
            drawCircle(color = AdventurePalette.tealDark, radius = size.minDimension * 0.36f, style = Stroke(width = 4.dp.toPx()))
        } else {
            val pixelPoints = points.map { Offset(it.x * size.width, it.y * size.height) }
            val path = Path().apply {
                moveTo(pixelPoints.first().x, pixelPoints.first().y)
                pixelPoints.drop(1).forEach { lineTo(it.x, it.y) }
                close()
            }
            drawPath(path, AdventurePalette.tealDark, style = Stroke(width = 4.dp.toPx()))
            if (feature == "sides" || feature == "rods" || feature == "edges") {
                pixelPoints.indices.forEach { index ->
                    if (index in selectedIndices) {
                        val start = pixelPoints[index]
                        val end = pixelPoints[(index + 1) % pixelPoints.size]
                        drawLine(Color(0xFFFFA64D), start, end, strokeWidth = 6.dp.toPx() * emphasis)
                    }
                }
            } else {
                pixelPoints.forEachIndexed { index, point ->
                    if (index in selectedIndices) { drawCircle(Color(0xFFFFD08A), radius = 14.dp.toPx() * emphasis, center = point); drawCircle(Color(0xFFE28B37), radius = 8.dp.toPx() * emphasis, center = point) }
                }
            }
        }
    }
}

private fun featureLabelFa(feature: String): String = when (feature) {
    "sides" -> "ضلع"
    "rods" -> "میله"
    "edges" -> "لبه"
    else -> "گوشه"
}



@Composable
internal fun ShapeGlyph(shapeId: String, modifier: Modifier = Modifier) {
    Canvas(modifier.semantics { contentDescription = shapeId.toShapeNameFa() }) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val fill = AdventurePalette.softBlue
        val stroke = AdventurePalette.tealDark
        when (shapeId) {
            "circle" -> {
                drawCircle(fill, radius = minOf(size.width, size.height) * 0.34f)
                drawCircle(stroke, radius = minOf(size.width, size.height) * 0.34f, style = Stroke(width = 4.dp.toPx()))
            }
            "triangle" -> {
                val path = Path().apply {
                    moveTo(cx, size.height * 0.16f)
                    lineTo(size.width * 0.16f, size.height * 0.84f)
                    lineTo(size.width * 0.84f, size.height * 0.84f)
                    close()
                }
                drawPath(path, fill)
                drawPath(path, stroke, style = Stroke(width = 4.dp.toPx()))
            }
            "square" -> {
                val left = size.width * 0.2f
                val top = size.height * 0.16f
                val w = size.width * 0.6f
                val h = size.height * 0.68f
                drawRect(fill, topLeft = Offset(left, top), size = androidx.compose.ui.geometry.Size(w, h))
                drawRect(stroke, topLeft = Offset(left, top), size = androidx.compose.ui.geometry.Size(w, h), style = Stroke(width = 4.dp.toPx()))
            }
            "rectangle" -> {
                val left = size.width * 0.1f
                val top = size.height * 0.28f
                val w = size.width * 0.8f
                val h = size.height * 0.44f
                drawRect(fill, topLeft = Offset(left, top), size = androidx.compose.ui.geometry.Size(w, h))
                drawRect(stroke, topLeft = Offset(left, top), size = androidx.compose.ui.geometry.Size(w, h), style = Stroke(width = 4.dp.toPx()))
            }
        }
    }
}



@Composable
internal fun ShapeGridBuilder(
    objectIds: List<String>,
    selectedIds: List<String>,
    enabled: Boolean,
    onSelect: (String) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth().height(238.dp)) {
        val ids = objectIds.mapNotNull { id ->
            val raw = id.removePrefix("p")
            val coordinates = when {
                raw.length == 2 && raw.all(Char::isDigit) -> listOf(raw.substring(0, 1), raw.substring(1, 2))
                raw.contains('c') -> raw.split('c')
                else -> emptyList()
            }
            if (coordinates.size != 2) null else {
                val row = coordinates[0].toIntOrNull()
                val col = coordinates[1].toIntOrNull()
                if (row == null || col == null || row !in 0..2 || col !in 0..2) null else Triple(id, row, col)
            }
        }
        Canvas(Modifier.fillMaxSize()) {
            val paddingX = 30.dp.toPx()
            val paddingY = 28.dp.toPx()
            val spanX = size.width - paddingX * 2
            val spanY = size.height - paddingY * 2
            for (i in 0..2) {
                val x = paddingX + spanX * (i / 2f)
                val y = paddingY + spanY * (i / 2f)
                drawLine(AdventurePalette.border, Offset(x, paddingY), Offset(x, size.height - paddingY), strokeWidth = 1.dp.toPx())
                drawLine(AdventurePalette.border, Offset(paddingX, y), Offset(size.width - paddingX, y), strokeWidth = 1.dp.toPx())
            }
            val points = ids.filter { it.first in selectedIds }.map { (_, row, col) ->
                Offset(paddingX + spanX * (col / 2f), paddingY + spanY * (row / 2f))
            }
            if (points.size >= 2) {
                val center = Offset(points.map { it.x }.average().toFloat(), points.map { it.y }.average().toFloat())
                val ordered = points.sortedBy { atan2(it.y - center.y, it.x - center.x) }
                val path = Path().apply {
                    moveTo(ordered.first().x, ordered.first().y)
                    ordered.drop(1).forEach { lineTo(it.x, it.y) }
                    if (ordered.size >= 3) close()
                }
                drawPath(path, AdventurePalette.orange, style = Stroke(width = 5.dp.toPx()))
            }
        }
        ids.forEach { (id, row, col) ->
            val selected = id in selectedIds
            val x = 30.dp + (maxWidth - 60.dp) * (col / 2f) - 25.dp
            val y = 28.dp + (182.dp * (row / 2f)) - 25.dp
            Surface(
                modifier = Modifier.offset(x = x, y = y).size(50.dp)
                    .clickable(enabled = enabled && !selected, role = Role.Button) { onSelect(id) }
                    .semantics {
                        contentDescription = ActivityAccessibilityText.shapePointLabel(row + 1, col + 1)
                        stateDescription = if (selected) "انتخاب شده" else "انتخاب نشده"
                    },
                color = if (selected) AdventurePalette.orange else AdventurePalette.surface,
                shape = CircleShape,
                shadowElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.tealDark),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(if (selected) "✓" else "•", color = AdventurePalette.tealDark, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun String.toShapeNameFa(): String = when (this) {
    "triangle" -> "مثلث"
    "square" -> "مربع"
    "circle" -> "دایره"
    "rectangle" -> "مستطیل"
    else -> "شکل"
}
