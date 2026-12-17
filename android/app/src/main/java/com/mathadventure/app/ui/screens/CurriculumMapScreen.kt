package com.mathadventure.app.ui

import com.mathadventure.app.ui.theme.animateContentSizeForMotion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mathadventure.app.MathAdventureApplication
import com.mathadventure.app.R
import com.mathadventure.app.core.learning.AdaptiveSupportTip
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.data.progress.PilotProgressRepository
import com.mathadventure.app.data.content.LearningTrailSummary
import com.mathadventure.app.data.content.Grade1CurriculumMap
import com.mathadventure.app.data.content.Grade1CurriculumMapRepository
import com.mathadventure.app.data.content.CurriculumWorld
import com.mathadventure.app.data.content.CurriculumSection
import com.mathadventure.app.data.content.LessonTrailItem
import com.mathadventure.app.data.content.LessonTrailStatus
import com.mathadventure.app.data.content.LessonContent
import com.mathadventure.app.presentation.pilot.PilotAppUiState
import com.mathadventure.app.presentation.pilot.PilotSessionViewModel
import com.mathadventure.app.presentation.pilot.PilotSessionViewModelFactory
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.theme.LocalReduceMotion
import com.mathadventure.app.ui.theme.mathAdventureMotionSpec
import com.mathadventure.app.ui.components.AnimatedMascotView
import com.mathadventure.app.ui.components.MascotMood

@Composable
internal fun CurriculumMapScreen(
    curriculum: Grade1CurriculumMap,
    lessons: List<LessonContent>,
    completedActivityIds: Set<String>,
    collectedBadgeLessonIds: Set<String> = emptySet(),
    onOpenLesson: (String) -> Unit,
    onBack: () -> Unit,
) {
    val orderedWorlds = remember(curriculum.worlds) { curriculum.worlds.sortedBy { it.order } }
    val sectionsByWorld = remember(curriculum.sections) { curriculum.sections.groupBy { it.worldId } }
    val currentWorld = orderedWorlds.firstOrNull { it.order == 1 } ?: orderedWorlds.firstOrNull()
    val upcomingWorlds = orderedWorlds.filterNot { it.worldId == currentWorld?.worldId }
    val totalActivities = lessons.sumOf { it.activityIds.size }
    val completedActivities = lessons.sumOf { lesson ->
        lesson.activityIds.count { it in completedActivityIds }
    }
    val progress = if (totalActivities == 0) 0f
        else (completedActivities.toFloat() / totalActivities.toFloat()).coerceIn(0f, 1f)

    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(insets)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("بازگشت به خانه")
            }
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    "نقشهٔ پایه اول",
                    style = MaterialTheme.typography.headlineSmall,
                    color = AdventurePalette.tealDark,
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = "پیشرفت باغ شمارش"
                        stateDescription =
                            "${completedActivities.toPersianDigits()} از ${totalActivities.toPersianDigits()} بازی کامل شده است"
                    },
                color = AdventurePalette.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, AdventurePalette.border),
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "پیشرفت باغ شمارش",
                        modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelLarge,
                            color = AdventurePalette.tealDark,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "${completedActivities.toPersianDigits()} از ${totalActivities.toPersianDigits()} بازی",
                            style = MaterialTheme.typography.titleSmall,
                            color = AdventurePalette.ink,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            currentWorld?.let { world ->
                key(world.worldId) {
                    WorldRoadmapCard(
                        world = world,
                        sections = sectionsByWorld[world.worldId].orEmpty().sortedBy { it.sectionNumber },
                        lessons = lessons,
                        completedActivityIds = completedActivityIds,
                        collectedBadgeLessonIds = collectedBadgeLessonIds,
                        onOpenLesson = onOpenLesson,
                    )
                }
            }

            UpcomingWorldsPreviewCard(worlds = upcomingWorlds)
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Collapsed, non-interactive preview keeps future worlds discoverable without competing with the active path. */
@Composable
internal fun UpcomingWorldsPreviewCard(worlds: List<CurriculumWorld>) {
    if (worlds.isEmpty()) return
    val worldIds = remember(worlds) { worlds.map { it.worldId } }
    var expanded by rememberSaveable(worldIds) { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSizeForMotion(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, AdventurePalette.border),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .semantics {
                        contentDescription = if (expanded) {
                            "بستن فهرست جهان‌های بعدی"
                        } else {
                            "نمایش جهان‌های بعدی"
                        }
                        stateDescription = if (expanded) {
                            "فهرست جهان‌های بعدی باز است"
                        } else {
                            "فهرست جهان‌های بعدی بسته است"
                        }
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        "جهان‌های بعدی",
                        style = MaterialTheme.typography.titleMedium,
                        color = AdventurePalette.tealDark,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "${worlds.size.toPersianDigits()} سفر تازه در راه است.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AdventurePalette.muted,
                    )
                }
                Surface(
                    color = AdventurePalette.softBlue,
                    shape = CircleShape,
                ) {
                    Text(
                        if (expanded) "−" else "+",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        color = AdventurePalette.tealDark,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            if (expanded) {
                worlds.forEach { world ->
                    val art = when (world.order) {
                        2 -> R.drawable.world_number_camp
                        3 -> R.drawable.world_symbol_city
                        4 -> R.drawable.world_tens_island
                        else -> R.drawable.world_problem_land
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "جهان ${world.order.toPersianDigits()}، ${world.titleFa}"
                                stateDescription = "در راه؛ هنوز برای بازی آماده نیست"
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ImageArtwork(
                            art,
                            "تصویر ${world.titleFa}",
                            Modifier.size(54.dp),
                        )
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                "جهان ${world.order.toPersianDigits()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AdventurePalette.muted,
                            )
                            Text(
                                world.titleFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AdventurePalette.ink,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Surface(
                            color = AdventurePalette.softBlue,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                "در راه",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = AdventurePalette.tealDark,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun WorldRoadmapCard(
    world: CurriculumWorld,
    sections: List<CurriculumSection>,
    lessons: List<LessonContent>,
    completedActivityIds: Set<String>,
    collectedBadgeLessonIds: Set<String> = emptySet(),
    onOpenLesson: (String) -> Unit,
) {
    var expanded by rememberSaveable(world.worldId) { mutableStateOf(world.order == 1) }
    val accent = when (world.order) {
        1 -> AdventurePalette.worldGarden
        2 -> AdventurePalette.worldCamp
        3 -> AdventurePalette.worldCity
        4 -> AdventurePalette.worldTens
        else -> AdventurePalette.worldProblem
    }
    val art = when (world.order) {
        1 -> R.drawable.world_counting_garden
        2 -> R.drawable.world_number_camp
        3 -> R.drawable.world_symbol_city
        4 -> R.drawable.world_tens_island
        else -> R.drawable.world_problem_land
    }
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSizeForMotion(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, AdventurePalette.border),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 92.dp)
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .semantics {
                        contentDescription = "${world.titleFa}، ${if (expanded) "بستن بخش‌ها" else "نمایش بخش‌ها"}"
                        stateDescription = if (expanded) "بخش‌ها باز هستند" else "بخش‌ها بسته هستند"
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ImageArtwork(art, "تصویر ${world.titleFa}", Modifier.size(60.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("جهان ${world.order.toPersianDigits()}", style = MaterialTheme.typography.labelSmall, color = accent)
                    Text(world.titleFa, style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
                    Text("${sections.size.toPersianDigits()} بخش", style = MaterialTheme.typography.bodySmall, color = AdventurePalette.muted)
                }
                Surface(color = accent.copy(alpha = 0.12f), shape = CircleShape) {
                    Text(if (expanded) "−" else "+", modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp), color = accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (lessons.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(color = AdventurePalette.cream, shape = RoundedCornerShape(12.dp)) {
                        Text(
                            "${lessons.size.toPersianDigits()} درس",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = AdventurePalette.tealDark,
                        )
                    }
                    Surface(color = AdventurePalette.cream, shape = RoundedCornerShape(12.dp)) {
                        Text(
                            "${lessons.sumOf { it.activityIds.size }.toPersianDigits()} بازی",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = AdventurePalette.tealDark,
                        )
                    }
                }
            }
            if (expanded) {
                sections.forEach { section ->
                    key(section.sectionNumber) {
                        val sectionLessons = remember(lessons, section.sectionNumber) {
                            lessons.filter { section.sectionNumber in it.relatedSections }
                        }
                        CurriculumSectionRow(
                            section = section,
                            lessons = sectionLessons,
                            completedActivityIds = completedActivityIds,
                            collectedBadgeLessonIds = collectedBadgeLessonIds,
                            onOpenLesson = onOpenLesson,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CurriculumSectionRow(
    section: CurriculumSection,
    lessons: List<LessonContent>,
    completedActivityIds: Set<String>,
    collectedBadgeLessonIds: Set<String> = emptySet(),
    onOpenLesson: (String) -> Unit,
) {
    // The curriculum map may contain executable lessons in any of the five worlds.
    // The caller already supplies lessons traced to this section; do not hard-code World 1.
    val availableLessons = remember(lessons) {
        lessons.filter { it.activityIds.isNotEmpty() }
    }
    val totalActivityCount = remember(availableLessons) { availableLessons.sumOf { it.activityIds.size } }
    val completedCount = remember(availableLessons, completedActivityIds) {
        availableLessons.sumOf { lesson -> lesson.activityIds.count { it in completedActivityIds } }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(color = AdventurePalette.softOrange, shape = RoundedCornerShape(12.dp)) {
                    Text(section.sectionNumber.toPersianDigits(), modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(section.workingTitleFa, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = AdventurePalette.ink)
                    Text(
                        when {
                            availableLessons.isEmpty() -> "به‌زودی"
                            totalActivityCount > 0 -> "${completedCount.toPersianDigits()} از ${totalActivityCount.toPersianDigits()} بازی"
                            else -> "برای کاوش انتخاب کن"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = AdventurePalette.muted,
                    )
                }
            }
            if (availableLessons.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth()
                        .semantics(mergeDescendants = true) {
                            contentDescription = "بخش ${section.sectionNumber.toPersianDigits()}، ${section.workingTitleFa}"
                            stateDescription = "در راه؛ هنوز بازی‌ای برای این بخش آماده نیست"
                        },
                    color = AdventurePalette.softBlue,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        "بازی‌های این بخش هنوز آماده نیستند.",
                        modifier = Modifier.fillMaxWidth().padding(11.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = AdventurePalette.tealDark,
                        textAlign = TextAlign.Start,
                    )
                }
            } else {
                AdventureLessonPath(
                    lessons = availableLessons,
                    completedActivityIds = completedActivityIds,
                    collectedBadgeLessonIds = collectedBadgeLessonIds,
                    onOpenLesson = onOpenLesson,
                )
            }
        }
    }
}

/** World 1 garden journey: completed lessons bloom, the next node is active, later nodes wait. */
@Composable
internal fun AdventureLessonPath(
    lessons: List<LessonContent>,
    completedActivityIds: Set<String>,
    collectedBadgeLessonIds: Set<String> = emptySet(),
    onOpenLesson: (String) -> Unit,
) {
    val ordered = remember(lessons) { lessons.toList() }
    val firstIncomplete = remember(ordered, completedActivityIds) {
        ordered.indexOfFirst { lesson ->
            lesson.activityIds.isNotEmpty() && !lesson.activityIds.all { id -> id in completedActivityIds }
        }.let { if (it < 0) ordered.size else it }
    }
    val reduceMotion = LocalReduceMotion.current
    val layoutDirection = LocalLayoutDirection.current
    val rowHeight = 100.dp

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // The illustrated path needs separate space for the label, node and guide.
        if (maxWidth < 344.dp || LocalDensity.current.fontScale > 1.15f) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ordered.forEachIndexed { index, lesson ->
                    key(lesson.lessonId) {
                        val count = lesson.activityIds.count { it in completedActivityIds }
                        val complete = lesson.activityIds.isNotEmpty() && count == lesson.activityIds.size
                        val active = index == firstIncomplete && !complete
                        val badge = complete && lesson.lessonId in collectedBadgeLessonIds
                        Surface(
                            onClick = { onOpenLesson(lesson.lessonId) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp)
                                .semantics(mergeDescendants = true) {
                                    role = Role.Button
                                    contentDescription = "درس " + lesson.titleFa
                                    stateDescription = gardenLessonState(complete, badge, active)
                                },
                            color = if (active) AdventurePalette.softOrange else AdventurePalette.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (active) AdventurePalette.tealDark else AdventurePalette.border),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(when {
                                        complete -> "🌼"
                                        active -> "🌱"
                                        else -> "🌿"
                                    })
                                    if (badge) Text("★", color = AdventurePalette.tealDark)
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(lesson.titleFa, style = MaterialTheme.typography.titleSmall, color = AdventurePalette.ink)
                                    Text(
                                        "${count.toPersianDigits()} از ${lesson.activityIds.size.toPersianDigits()} بازی",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AdventurePalette.tealDark,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                Modifier.fillMaxWidth().animateContentSizeForMotion(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    "مسیر ماجراجویی",
                    color = AdventurePalette.tealDark,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (ordered.isNotEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(rowHeight * ordered.size.toFloat()),
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            if (ordered.size > 1) {
                                val nodeCenterInset = 47.dp.toPx()
                                val logicalEndX = if (layoutDirection == LayoutDirection.Ltr) size.width - nodeCenterInset else nodeCenterInset
                                val logicalStartX = if (layoutDirection == LayoutDirection.Ltr) nodeCenterInset else size.width - nodeCenterInset
                                val points = ordered.indices.map { index ->
                                    Offset(
                                        x = if (index % 2 == 0) logicalEndX else logicalStartX,
                                        y = rowHeight.toPx() * (index + 0.5f),
                                    )
                                }
                                val route = Path().apply {
                                    moveTo(points.first().x, points.first().y)
                                    for (index in 0 until points.lastIndex) {
                                        val from = points[index]
                                        val to = points[index + 1]
                                        val controlX = (from.x + to.x) / 2f
                                        cubicTo(controlX, from.y, controlX, to.y, to.x, to.y)
                                    }
                                }
                                drawPath(
                                    route,
                                    color = Color(0xFF9FC58F),
                                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                                )
                            }
                        }

                        ordered.forEachIndexed { index, lesson ->
                            key(lesson.lessonId) {
                                val complete = lesson.activityIds.isNotEmpty() &&
                                    lesson.activityIds.all { it in completedActivityIds }
                                val hasCollectedBadge = complete && lesson.lessonId in collectedBadgeLessonIds
                                val active = index == firstIncomplete && !complete
                                // LearningTrailBuilder explicitly defines lesson availability as non-blocking.
                                // Progress changes the visual state, not whether a learner may explore a lesson.
                                val count = remember(lesson.activityIds, completedActivityIds) {
                                    lesson.activityIds.count { it in completedActivityIds }
                                }
                                val nodeInteractionSource = remember(lesson.lessonId) { MutableInteractionSource() }
                                val nodePressed by nodeInteractionSource.collectIsPressedAsState()
                                val nodeScale by animateFloatAsState(
                                    targetValue = when {
                                        reduceMotion -> 1f
                                        nodePressed -> 0.98f
                                        active -> 1.02f
                                        else -> 1f
                                    },
                                    animationSpec = mathAdventureMotionSpec(reduceMotion),
                                    label = "garden-path-node-scale",
                                )
                                val nodeAlignment = if (index % 2 == 0) Alignment.CenterEnd else Alignment.CenterStart
                                val labelAlignment = if (index % 2 == 0) Alignment.CenterStart else Alignment.CenterEnd

                                Box(
                                    Modifier.fillMaxWidth()
                                        .height(rowHeight)
                                        .offset(y = rowHeight * index)
                                        .clickable(
                                            role = Role.Button,
                                            interactionSource = nodeInteractionSource,
                                            indication = null,
                                        ) { onOpenLesson(lesson.lessonId) }
                                        .semantics(mergeDescendants = true) {
                                            contentDescription = "درس " + lesson.titleFa
                                            stateDescription = gardenLessonState(complete, hasCollectedBadge, active)
                                        },
                                ) {
                                    Column(
                                        modifier = Modifier.align(labelAlignment)
                                            .widthIn(max = 172.dp)
                                            .padding(horizontal = 7.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Text(
                                            lesson.titleFa,
                                            color = AdventurePalette.tealDark,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 2,
                                        )
                                        Text(
                                            count.toPersianDigits() + " از " + lesson.activityIds.size.toPersianDigits() + " بازی",
                                            color = AdventurePalette.tealDark,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.align(nodeAlignment)
                                            .padding(horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        if (index % 2 == 0) {
                                            if (active) {
                                                AnimatedMascotView(
                                                    mood = MascotMood.POINT,
                                                    descriptionFa = "راهنمای قطب‌نما کنار گام فعال باغچه است",
                                                    modifier = Modifier.size(44.dp),
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier.size(82.dp)
                                                .graphicsLayer {
                                                    scaleX = nodeScale
                                                    scaleY = nodeScale
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (active) {
                                                Surface(
                                                    modifier = Modifier.size(82.dp),
                                                    color = AdventurePalette.softOrange.copy(alpha = 0.8f),
                                                    shape = CircleShape,
                                                ) {}
                                            }
                                            Surface(
                                                modifier = Modifier.size(70.dp),
                                                color = when {
                                                    complete -> Color(0xFFDCEFD7)
                                                    active -> Color(0xFFFFE5B7)
                                                    else -> Color(0xFFF0EEE7)
                                                },
                                                shape = CircleShape,
                                                border = BorderStroke(
                                                    if (active) 3.dp else 2.dp,
                                                    when {
                                                        complete -> Color(0xFF6E9F68)
                                                        active -> AdventurePalette.orange
                                                        else -> AdventurePalette.border
                                                    },
                                                ),
                                                shadowElevation = if (active) 6.dp else if (complete) 3.dp else 0.dp,
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        when {
                                                            complete -> "🌼"
                                                            active -> "🌱"
                                                            else -> "🌿"
                                                        },
                                                        style = MaterialTheme.typography.titleLarge,
                                                    )
                                                }
                                            }
                                            if (hasCollectedBadge) {
                                                Surface(
                                                    modifier = Modifier.align(Alignment.TopEnd).size(28.dp),
                                                    color = AdventurePalette.softOrange,
                                                    shape = CircleShape,
                                                    border = BorderStroke(1.dp, AdventurePalette.orange),
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            "★",
                                                            color = AdventurePalette.orange,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = FontWeight.Bold,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (index % 2 != 0 && active) {
                                            AnimatedMascotView(
                                                mood = MascotMood.POINT,
                                                descriptionFa = "راهنمای قطب‌نما کنار گام فعال باغچه است",
                                                modifier = Modifier.size(44.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Text(
                    "هر درس که کامل می‌شود، یک گوشه از باغچه شکوفا می‌شود.",
                    color = AdventurePalette.muted,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private fun gardenLessonState(complete: Boolean, hasCollectedBadge: Boolean, active: Boolean): String = when {
    complete && hasCollectedBadge -> "تکمیل‌شده؛ باغچه شکوفا شده؛ نشان پایان درس دریافت شده"
    complete -> "تکمیل‌شده؛ باغچه شکوفا شده"
    active -> "مسیر فعال؛ آمادهٔ ادامه"
    else -> "در مسیر یادگیری؛ آمادهٔ کاوش"
}
