@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui




import com.mathadventure.app.ui.theme.mathAdventureMotionSpec
import com.mathadventure.app.ui.theme.animateContentSizeForMotion
import com.mathadventure.app.ui.theme.LocalReduceMotion
import com.mathadventure.app.ui.components.TactileMathToken
import kotlinx.coroutines.delay
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.background
import androidx.compose.animation.core.Spring
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.ActivityAccessibilityText
import com.mathadventure.app.core.learning.DataCategory
import com.mathadventure.app.core.learning.TallyBoardState
import com.mathadventure.app.core.learning.TallyEngine
import com.mathadventure.app.ui.theme.AdventurePalette

@Composable
internal fun FiveFrameBoard(count: Int, assetId: String, revealCount: Boolean = true) {
    val safeCount = count.coerceIn(0, 5)
    val reduceMotion = LocalReduceMotion.current
    var visibleCount by remember(safeCount, reduceMotion, revealCount) {
        mutableIntStateOf(if (reduceMotion || !revealCount) safeCount else 0)
    }

    LaunchedEffect(safeCount, reduceMotion, revealCount) {
        if (reduceMotion || !revealCount) {
            visibleCount = safeCount
        } else {
            visibleCount = 0
            for (step in 1..safeCount) {
                delay(95)
                visibleCount = step
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth()
            .semantics {
                contentDescription = if (revealCount) "قاب پنج‌خانه‌ای؛ ${visibleCount.toPersianDigits()} از پنج خانه پر"
                else "قاب پنج‌خانه‌ای، خانه‌های پر را بشمار"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .background(Color(0xFFD8B88D), RoundedCornerShape(19.dp))
                .padding(horizontal = 7.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(5) { index ->
                val filled = index < visibleCount
                val cellColor by animateColorAsState(
                    targetValue = if (filled) Color(0xFFF3F8E8) else Color(0xFFFFF9ED),
                    animationSpec = mathAdventureMotionSpec(reduceMotion),
                    label = "five-frame-cell-${index + 1}",
                )
                Surface(
                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp).height(54.dp)
                        .semantics {
                            contentDescription = "خانهٔ ${(index + 1).toPersianDigits()} از پنج؛ ${if (filled) "پر" else "خالی"}"
                        },
                    color = cellColor,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (filled) Color(0xFF7C9F68) else Color(0xFFB18B61),
                    ),
                    shadowElevation = if (filled) 2.dp else 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (filled) {
                            TactileMathToken(
                                assetId = assetId,
                                objectNameFa = assetId.objectNameFaForCounting(),
                                objectOrdinal = index + 1,
                                modifier = Modifier.size(48.dp),
                                minimumTouchTarget = 48.dp,
                                glyphSize = 34.dp,
                                selected = true,
                                selectedStateFa = "خانهٔ قاب پر است",
                            )
                        } else {
                            Text("·", color = Color(0xFFB18B61), fontSize = 22.sp)
                        }
                    }
                }
            }
        }
        if (revealCount) Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "تعداد خانه‌های پر",
                style = MaterialTheme.typography.labelMedium,
                color = AdventurePalette.tealDark,
            )
            Text(
                "  ${visibleCount.toPersianDigits()} از ۵",
                style = MaterialTheme.typography.titleMedium,
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}


/**
 * Keeps a five-item base group visible while showing one or two extra items separately.
 * The total is deliberately not printed: the learner must combine both visual parts.
 */
@Composable
internal fun FivePlusBoard(totalCount: Int, assetId: String) {
    require(totalCount in 6..7) { "Five-plus board supports totals six and seven only" }
    val extraCount = totalCount - 5
    val objectNameFa = if (assetId == "leaf.token") "برگ" else "مهره"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "گروه پایه",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = AdventurePalette.tealDark,
            )
            FiveFrameBoard(count = 5, assetId = assetId)
            Text(
                text = if (extraCount == 1) "یک واحد اضافه" else "دو واحد اضافه",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = AdventurePalette.tealDark,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(extraCount) { index ->
                    val extraDescription = if (extraCount == 1) {
                        "یک " + objectNameFa + " اضافه در کنار گروه پنج‌تایی"
                    } else {
                        (if (index == 0) "واحد اضافهٔ اول" else "واحد اضافهٔ دوم") +
                            "؛ " + objectNameFa + " در کنار گروه پنج‌تایی"
                    }
                    TactileMathToken(
                        assetId = assetId,
                        objectNameFa = objectNameFa,
                        contentDescriptionFa = extraDescription,
                        modifier = Modifier.size(60.dp),
                        minimumTouchTarget = 56.dp,
                        glyphSize = 40.dp,
                        selected = true,
                        enabled = false,
                        selectedStateFa = "واحد اضافه؛ جدا از گروه پایه",
                        unselectedStateFa = "واحد اضافه؛ جدا از گروه پایه",
                    )
                }
            }
        }
    }
}

@Composable
internal fun SubitizingDotsBoard(count: Int, assetId: String) {
    val safeCount = count.coerceIn(0, 9)
    val positions = when (safeCount) {
        1 -> listOf(80 to 40)
        2 -> listOf(45 to 40, 115 to 40)
        3 -> listOf(80 to 0, 22 to 72, 138 to 72)
        4 -> listOf(22 to 8, 138 to 8, 22 to 76, 138 to 76)
        5 -> listOf(22 to 8, 138 to 8, 80 to 42, 22 to 76, 138 to 76)
        else -> (0 until safeCount).map { (it % 3) * 58 to (it / 3) * 56 }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFFFFEFA),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
        shadowElevation = 1.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(158.dp)
                .semantics {
                    contentDescription = "خوشهٔ دیداری، به چیدمان گروه نگاه کن"
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(width = 210.dp, height = 132.dp)) {
                positions.forEachIndexed { index, position ->
                    TactileMathToken(
                        assetId = assetId,
                        objectNameFa = assetId.objectNameFaForCounting(),
                        objectOrdinal = index + 1,
                        modifier = Modifier.offset(x = position.first.dp, y = position.second.dp).size(56.dp),
                        minimumTouchTarget = 52.dp,
                        glyphSize = 40.dp,
                        selectedStateFa = "مهرهٔ خوشهٔ دیداری",
                        unselectedStateFa = "مهرهٔ خوشهٔ دیداری",
                    )
                }
            }
        }
    }
}

@Composable
internal fun GardenCountTotalBoard(objectCount: Int, assetId: String) {
    val safeCount = objectCount.coerceIn(0, 10)
    var inspectedOrdinal by rememberSaveable(safeCount, assetId) { mutableStateOf(0) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFEAF4E4),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF9DBB83)),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "باغچهٔ برگ‌ها",
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF356B47),
                fontWeight = FontWeight.Bold,
            )
            Text(
                "هر برگ را لمس کن تا بهتر ببینی؛ بعد عدد درست را انتخاب کن.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF345744),
                textAlign = TextAlign.Center,
            )
            Canvas(Modifier.fillMaxWidth().height(18.dp)) {
                val ground = size.height * 0.82f
                drawLine(
                    color = Color(0xFF8EAD6D),
                    start = Offset(0f, ground),
                    end = Offset(size.width, ground),
                    strokeWidth = 3.dp.toPx(),
                )
                repeat(11) { blade ->
                    val x = size.width * (blade / 10f)
                    drawLine(
                        color = Color(0xFF72A66B),
                        start = Offset(x, ground),
                        end = Offset(x + if (blade % 2 == 0) 4.dp.toPx() else -4.dp.toPx(), ground - 7.dp.toPx()),
                        strokeWidth = 1.7.dp.toPx(),
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(minOf(2, safeCount)) { index ->
                    GardenLeafToken(
                        ordinal = index + 1,
                        assetId = assetId,
                        selected = inspectedOrdinal == index + 1,
                        onInspect = { inspectedOrdinal = if (inspectedOrdinal == index + 1) 0 else index + 1 },
                    )
                }
            }
            if (safeCount > 2) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(safeCount - 2) { index ->
                        val ordinal = index + 3
                        GardenLeafToken(
                            ordinal = ordinal,
                            assetId = assetId,
                            selected = inspectedOrdinal == ordinal,
                            onInspect = { inspectedOrdinal = if (inspectedOrdinal == ordinal) 0 else ordinal },
                        )
                    }
                }
            }
            if (inspectedOrdinal > 0) {
                Text(
                    "برگ شمارهٔ ${inspectedOrdinal.toPersianDigits()} را بررسی می‌کنی.",
                    color = Color(0xFF356B47),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun GardenLeafToken(
    ordinal: Int,
    assetId: String,
    selected: Boolean,
    onInspect: () -> Unit,
) {
    TactileMathToken(
        assetId = assetId,
        objectNameFa = "برگ",
        objectOrdinal = ordinal,
        contentDescriptionFa = "برگ شمارهٔ ${ordinal.toPersianDigits()}",
        selected = selected,
        enabled = true,
        onClick = onInspect,
        modifier = Modifier.size(68.dp),
        minimumTouchTarget = 56.dp,
        glyphSize = 44.dp,
        selectedStateFa = "برگ برجسته شده برای بررسی",
        unselectedStateFa = "برای برجسته‌کردن لمس کن",
    )
}

/** Count tray links the order number shown on each tapped object to the total quantity. */
@Composable
internal fun CountProgressTray(totalCount: Int, selectedCount: Int, objectNameFa: String = "مهره") {
    val total = totalCount.coerceAtLeast(1)
    val selected = selectedCount.coerceIn(0, total)
    val reduceMotion = LocalReduceMotion.current
    Column(
        modifier = Modifier.fillMaxWidth()
            .animateContentSizeForMotion()
            .semantics {
                contentDescription = "سینی شمارش؛ ${selected.toPersianDigits()} از ${total.toPersianDigits()} $objectNameFa شمرده شده"
            }
            .background(Color(0xFFFFF5DF), RoundedCornerShape(17.dp))
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("سینی شمارش", style = MaterialTheme.typography.labelLarge, color = Color(0xFF76502F))
            Text(
                "${selected.toPersianDigits()} از ${total.toPersianDigits()}",
                style = MaterialTheme.typography.titleSmall,
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.Bold,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(total) { index ->
                val filled = index < selected
                val fillColor by animateColorAsState(
                    targetValue = if (filled) Color(0xFF4D9A70) else Color(0xFFFFFEF9),
                    animationSpec = mathAdventureMotionSpec(reduceMotion),
                    label = "count-tray-slot-${index + 1}",
                )
                Surface(
                    modifier = Modifier.weight(1f).height(34.dp)
                        .semantics {
                            contentDescription = "جایگاه شمارش ${(index + 1).toPersianDigits()}؛ ${if (filled) "پر" else "خالی"}"
                        },
                    color = fillColor,
                    shape = RoundedCornerShape(9.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC9AD7E)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            if (filled) (index + 1).toPersianDigits() else "○",
                            color = if (filled) Color.White else Color(0xFF9D8055),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

private fun String.objectNameFaForCounting(): String = when (this) {
    "leaf.token" -> "برگ"
    "bead.teal" -> "مهره"
    else -> "مهره"
}

@Composable
internal fun FingerModelBoard(count: Int) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
            .semantics { contentDescription = "مدل دو دست؛ ${count.toPersianDigits()} انگشت بالا است" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Bottom) {
            repeat(2) { handIndex ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(if (handIndex == 0) "دست اول" else "دست دوم", style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted)
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        val heights = listOf(30, 42, 48, 40, 28)
                        repeat(5) { fingerIndex ->
                            val firstHandCount = (count + 1) / 2
                            val secondHandCount = count / 2
                            val raised = if (handIndex == 0) fingerIndex < firstHandCount else fingerIndex < secondHandCount
                            Box(Modifier.width(23.dp).height((heights[fingerIndex] + 18).dp), contentAlignment = Alignment.BottomCenter) {
                                Surface(
                                    modifier = Modifier.width(17.dp).height(heights[fingerIndex].dp),
                                    color = if (raised) AdventurePalette.orange else AdventurePalette.border,
                                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 7.dp, bottomEnd = 7.dp),
                                ) {}
                                Surface(
                                    modifier = Modifier.align(Alignment.BottomCenter).size(19.dp),
                                    color = if (raised) AdventurePalette.orange else AdventurePalette.border,
                                    shape = CircleShape,
                                ) {}
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier.width(118.dp).height(17.dp),
                        color = AdventurePalette.softOrange,
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
                    ) {}
                }
            }
        }
    }
}

@Composable
internal fun FingerSubtractionBoard(
    totalCount: Int,
    removedCount: Int,
    answerOptions: List<Int>,
    showEquation: Boolean,
    enabled: Boolean,
    onSubmitNumber: (Int) -> Unit,
) {
    val firstHandTotal = totalCount.coerceAtMost(5)
    val secondHandTotal = (totalCount - 5).coerceIn(0, 5)
    val foldedFromSecond = removedCount.coerceAtMost(secondHandTotal)
    val foldedFromFirst = (removedCount - foldedFromSecond).coerceAtMost(firstHandTotal)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FingerAdditionHand(
                    count = firstHandTotal,
                    labelFa = "دست اول",
                    modifier = Modifier.weight(1f),
                    foldedCount = foldedFromFirst,
                )
                if (secondHandTotal > 0) {
                    FingerAdditionHand(
                        count = secondHandTotal,
                        labelFa = "دست دوم",
                        modifier = Modifier.weight(1f),
                        foldedCount = foldedFromSecond,
                    )
                }
            }
            Text(
                "انگشت‌های خم‌شده را کنار بگذار؛ فقط انگشت‌های باز را بشمار.",
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            if (showEquation) {
                Surface(
                    color = AdventurePalette.softOrange,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
                ) {
                    Text(
                        "${totalCount.toPersianDigits()} − ${removedCount.toPersianDigits()} = ؟",
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                            .semantics {
                                contentDescription = "عبارت تفریق؛ ${totalCount.toPersianDigits()} منهای ${removedCount.toPersianDigits()} برابر با پاسخ نامشخص"
                            },
                        color = AdventurePalette.ink,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                answerOptions.forEach { value ->
                    OutlinedButton(
                        onClick = { onSubmitNumber(value) },
                        enabled = enabled,
                        modifier = Modifier.heightIn(min = 60.dp)
                            .semantics { contentDescription = "انتخاب عدد ${value.toPersianDigits()} به‌عنوان تعداد باقی‌مانده" },
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(value.toPersianDigits(), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun FingerAdditionBoard(
    firstCount: Int,
    secondCount: Int,
    questionFa: String,
    answerOptions: List<Int>,
    showEquation: Boolean,
    enabled: Boolean,
    onSubmitNumber: (Int) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                questionFa,
                color = AdventurePalette.ink,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FingerAdditionHand(count = firstCount, labelFa = "دست اول", modifier = Modifier.weight(1f))
                if (showEquation) {
                    Text("+", color = AdventurePalette.orange, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                }
                FingerAdditionHand(count = secondCount, labelFa = "دست دوم", modifier = Modifier.weight(1f))
            }
            if (showEquation) {
                Surface(
                    color = AdventurePalette.softOrange,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
                ) {
                    Text(
                        "${firstCount.toPersianDigits()} + ${secondCount.toPersianDigits()} = ؟",
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                            .semantics { contentDescription = "عبارت جمع؛ ${firstCount.toPersianDigits()} به‌علاوهٔ ${secondCount.toPersianDigits()} برابر با پاسخ نامشخص" },
                        color = AdventurePalette.ink,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                Text(
                    "هر دو دست را با هم بشمار.",
                    color = AdventurePalette.tealDark,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                answerOptions.forEach { value ->
                    OutlinedButton(
                        onClick = { onSubmitNumber(value) },
                        enabled = enabled,
                        modifier = Modifier.heightIn(min = 60.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(value.toPersianDigits(), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FingerAdditionHand(
    count: Int,
    labelFa: String,
    modifier: Modifier = Modifier,
    foldedCount: Int = 0,
) {
    val folded = foldedCount.coerceIn(0, count)
    val remainingRaised = count - folded
    Column(
        modifier = modifier.semantics {
            contentDescription = if (folded == 0) {
                "$labelFa، ${count.toPersianDigits()} انگشت بالا"
            } else {
                "$labelFa، ${remainingRaised.toPersianDigits()} انگشت باز و ${folded.toPersianDigits()} انگشت خم‌شده"
            }
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(labelFa, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            val heights = listOf(27, 38, 44, 37, 26)
            repeat(5) { index ->
                val raised = index < remainingRaised
                val isFolded = index in remainingRaised until count
                val fingerHeight = if (isFolded) 18 else heights[index]
                Box(
                    modifier = Modifier.width(16.dp).height((fingerHeight + 13).dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Surface(
                        modifier = Modifier.width(13.dp).height(fingerHeight.dp),
                        color = when {
                            isFolded -> AdventurePalette.softOrange
                            raised -> AdventurePalette.orange
                            else -> AdventurePalette.border
                        },
                        shape = RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp, bottomStart = 5.dp, bottomEnd = 5.dp),
                    ) {}
                    Surface(
                        modifier = Modifier.size(15.dp),
                        color = when {
                            isFolded -> AdventurePalette.softOrange
                            raised -> AdventurePalette.orange
                            else -> AdventurePalette.border
                        },
                        shape = CircleShape,
                    ) {}
                }
            }
        }
        Surface(
            modifier = Modifier.width(94.dp).height(15.dp),
            color = AdventurePalette.softOrange,
            shape = RoundedCornerShape(50),
            border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
        ) {}
        Text(
            if (folded == 0) "${count.toPersianDigits()} انگشت" else "${remainingRaised.toPersianDigits()} باز · ${folded.toPersianDigits()} خم‌شده",
            color = AdventurePalette.muted,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
internal fun DataGridBoard(
    categories: List<DataCategory>,
    visualMode: String,
    targetCategoryId: String,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmitCount: (Int) -> Unit,
    showPromptText: Boolean = true,
) {
    val isCombinedTally = visualMode in setOf("combined_tally", "combined_tally_model", "combined_tally_equation")
    val maxTallyCount = if (visualMode in setOf("combined_tally_model", "combined_tally_equation")) 10 else 5
    val draftSlotCount = if (isCombinedTally) 1 else categories.size
    val key = categories.joinToString("|") { it.categoryId + ":" + it.count.toString() } + visualMode
    val initialCounts = initialDraft?.takeIf { encoded -> encoded.split(',').size == draftSlotCount }
        ?: List(draftSlotCount) { 0 }.joinToString(",")
    var encodedCounts by rememberSaveable(key, initialDraft) { mutableStateOf(initialCounts) }
    val counts = encodedCounts.split(',').mapNotNull(String::toIntOrNull).let { values ->
        if (values.size == draftSlotCount && values.all { it in 0..maxTallyCount }) values else List(draftSlotCount) { 0 }
    }
    val state = TallyBoardState(counts, maxPerCategory = maxTallyCount)
    val expectedCounts = if (isCombinedTally) listOf(categories.sumOf { it.count }) else categories.map { it.count }
    val isComplete = TallyEngine.isMatching(state, expectedCounts)
    val targetIndex = categories.indexOfFirst { it.categoryId == targetCategoryId }.coerceAtLeast(0)
    val responseIndex = if (isCombinedTally) 0 else targetIndex
    val responseLabel = if (isCombinedTally) "مجموع دو گروه" else "مقدار ردیف " + categories.getOrNull(targetIndex)?.labelFa.orEmpty()
    val responseValue = state.countAt(responseIndex)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.cream),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (showPromptText) {
                val boardPrompt = if (isCombinedTally) "دو گروه را بشمار و یک چوب‌خط برای مجموعشان بساز."
                    else "اشیا را بشمار و جدول را با خانه یا چوب‌خط بساز."
                Text(boardPrompt, color = AdventurePalette.ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            categories.forEachIndexed { rowIndex, item ->
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.labelFa, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                            repeat(item.count.coerceAtMost(5)) {
                                CountingObjectToken(
                                    if (item.categoryId.contains("leaf", ignoreCase = true) || item.labelFa.contains("برگ")) "leaf.token" else "bead.teal",
                                    Modifier.size(19.dp),
                                )
                            }
                            Text("مجموعهٔ اشیا", color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (!isCombinedTally && visualMode == "tally") {
                        TallyGroup(state.countAt(rowIndex))
                        TallyInput(
                            rowLabelFa = item.labelFa,
                            value = state.countAt(rowIndex),
                            enabled = enabled,
                            onDecrease = {
                                encodedCounts = TallyEngine.remove(state, rowIndex).counts.joinToString(",")
                                onDraftChanged(encodedCounts)
                            },
                            onIncrease = {
                                encodedCounts = TallyEngine.add(state, rowIndex).counts.joinToString(",")
                                onDraftChanged(encodedCounts)
                            },
                        )
                    } else if (!isCombinedTally && visualMode == "grid") {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(5) { cell ->
                                DataCell(
                                    modifier = Modifier.weight(1f),
                                    rowLabelFa = item.labelFa,
                                    index = cell + 1,
                                    filled = cell < state.countAt(rowIndex),
                                    enabled = enabled,
                                    onClick = {
                                        val next = if (state.countAt(rowIndex) == cell + 1) cell else cell + 1
                                        val updated = counts.toMutableList().also { it[rowIndex] = next }
                                        encodedCounts = updated.joinToString(",")
                                        onDraftChanged(encodedCounts)
                                    },
                                )
                            }
                        }
                        TallyInput(
                            rowLabelFa = item.labelFa,
                            value = state.countAt(rowIndex),
                            enabled = enabled,
                            onDecrease = {
                                encodedCounts = TallyEngine.remove(state, rowIndex).counts.joinToString(",")
                                onDraftChanged(encodedCounts)
                            },
                            onIncrease = {
                                encodedCounts = TallyEngine.add(state, rowIndex).counts.joinToString(",")
                                onDraftChanged(encodedCounts)
                            },
                        )
                    }
                }
                if (rowIndex < categories.lastIndex) androidx.compose.material3.HorizontalDivider(color = AdventurePalette.border)
            }
            if (isCombinedTally) {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    if (visualMode == "combined_tally_equation") {
                        val firstCount = categories.getOrNull(0)?.count ?: 0
                        val secondCount = categories.getOrNull(1)?.count ?: 0
                        Text(
                            "${firstCount.toPersianDigits()} + ${secondCount.toPersianDigits()} = ؟",
                            modifier = Modifier.fillMaxWidth().semantics {
                                contentDescription = "عبارت جمع؛ ${firstCount.toPersianDigits()} به‌علاوهٔ ${secondCount.toPersianDigits()} برابر با پاسخ نامشخص"
                            },
                            color = AdventurePalette.ink,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Text("چوب‌خطِ تعداد کل", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    TallyGroup(responseValue)
                    TallyInput(
                        rowLabelFa = "مجموع دو گروه",
                        value = responseValue,
                        enabled = enabled,
                        onDecrease = {
                            encodedCounts = TallyEngine.remove(state, 0).counts.joinToString(",")
                            onDraftChanged(encodedCounts)
                        },
                        onIncrease = {
                            encodedCounts = TallyEngine.add(state, 0).counts.joinToString(",")
                            onDraftChanged(encodedCounts)
                        },
                        maxValue = maxTallyCount,
                    )
                }
            }
            TallyResult(label = responseLabel, value = responseValue, isComplete = isComplete)
            if (!isComplete) {
                val correction = if (isCombinedTally) "هر دو گروه را در نظر بگیر و یک چوب‌خط برای تعداد کل بساز."
                    else "هنوز همهٔ ردیف‌ها با مجموعهٔ اشیا برابر نیستند. می‌توانی تعداد هر ردیف را اصلاح کنی."
                Text(correction, color = AdventurePalette.muted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            }
            androidx.compose.material3.Button(
                onClick = { onSubmitCount(responseValue) },
                enabled = enabled && isComplete,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = RoundedCornerShape(15.dp),
            ) {
                Text(if (isCombinedTally) "ثبت مجموع دو گروه" else "ثبت جدول و پاسخ")
            }
        }
    }
}
@Composable
private fun DataCell(modifier: Modifier, rowLabelFa: String, index: Int, filled: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(48.dp).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = ActivityAccessibilityText.gridCellLabel(rowLabelFa, index); stateDescription = if (filled) "پر" else "خالی" },
        color = if (filled) AdventurePalette.teal else AdventurePalette.surface,
        shape = RoundedCornerShape(7.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
    ) { Box(contentAlignment = Alignment.Center) { Text(if (filled) "✓" else "", color = Color.White) } }
}

@Composable
private fun TallyGroup(count: Int) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
        TallyEngine.groupsOfFive(count).forEach { groupSize ->
            Canvas(Modifier.width(52.dp).height(34.dp).semantics { contentDescription = "گروه چوب‌خط با ${groupSize.toPersianDigits()} نشانه" }) {
                val left = 7.dp.toPx()
                val spacing = 8.dp.toPx()
                val top = 4.dp.toPx()
                val bottom = size.height - 4.dp.toPx()
                repeat(minOf(groupSize, 4)) { index ->
                    val x = left + spacing * index
                    drawLine(AdventurePalette.tealDark, Offset(x, top), Offset(x, bottom), strokeWidth = 2.2.dp.toPx())
                }
                if (groupSize == 5) drawLine(Color(0xFFB76B32), Offset(left - 2.dp.toPx(), bottom - 1.dp.toPx()), Offset(left + spacing * 3 + 2.dp.toPx(), top + 1.dp.toPx()), strokeWidth = 2.8.dp.toPx())
            }
        }
    }
}

@Composable
private fun TallyInput(rowLabelFa: String, value: Int, enabled: Boolean, onDecrease: () -> Unit, onIncrease: () -> Unit, maxValue: Int = 5) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(
            onClick = onDecrease,
            enabled = enabled && value > 0,
            modifier = Modifier.size(48.dp).semantics { contentDescription = ActivityAccessibilityText.tallyDecreaseAction(rowLabelFa) },
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
        ) { Text("−", fontSize = 22.sp) }
        Text("${value.toPersianDigits()} نشانه", modifier = Modifier.padding(horizontal = 16.dp), color = AdventurePalette.ink, fontWeight = FontWeight.SemiBold)
        OutlinedButton(
            onClick = onIncrease,
            enabled = enabled && value < maxValue,
            modifier = Modifier.size(48.dp).semantics { contentDescription = ActivityAccessibilityText.tallyIncreaseAction(rowLabelFa) },
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
        ) { Text("+", fontSize = 22.sp) }
    }
}

@Composable
internal fun TallyResult(label: String, value: Int, isComplete: Boolean) {
    Surface(color = if (isComplete) AdventurePalette.softGreen else AdventurePalette.softOrange, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = AdventurePalette.ink)
            Text(value.toPersianDigits(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        }
    }
}
