package com.mathadventure.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.R
import com.mathadventure.app.data.content.CurriculumWorld
import com.mathadventure.app.data.content.GradeCurriculumMap
import com.mathadventure.app.data.content.LessonContent

/** Artwork is a presentation mapping only; section ownership always comes from the curriculum data. */
internal fun worldArtworkResource(world: CurriculumWorld): Int = when (world.order) {
    1 -> R.drawable.world_counting_garden
    2 -> R.drawable.world_number_camp
    3 -> R.drawable.world_symbol_city
    4 -> R.drawable.world_tens_island
    else -> R.drawable.world_problem_land
}

internal fun worldForSection(
    curriculum: GradeCurriculumMap,
    sectionNumber: Int,
): CurriculumWorld? {
    val worldId = curriculum.sections.firstOrNull { it.sectionNumber == sectionNumber }?.worldId
        ?: return null
    return curriculum.worlds.firstOrNull { it.worldId == worldId }
}

internal fun worldForSections(
    curriculum: GradeCurriculumMap,
    sectionNumbers: List<Int>,
): CurriculumWorld? = sectionNumbers.firstNotNullOfOrNull { worldForSection(curriculum, it) }

internal fun worldForLesson(
    curriculum: GradeCurriculumMap,
    lesson: LessonContent,
): CurriculumWorld? = worldForSections(curriculum, lesson.relatedSections.sorted())

/**
 * Each executable lesson has one primary world, determined by its earliest related section.
 * This prevents a cross-section lesson from being duplicated under multiple world cards.
 */
internal fun lessonsForWorld(
    curriculum: GradeCurriculumMap,
    world: CurriculumWorld,
    lessons: List<LessonContent>,
): List<LessonContent> = lessons.filter { lesson ->
    lesson.activityIds.isNotEmpty() && worldForLesson(curriculum, lesson)?.worldId == world.worldId
}

/** Picks the earliest world that actually owns an executable lesson, not merely the first world in the map. */
internal fun featuredWorldForContent(
    curriculum: GradeCurriculumMap,
    lessons: List<LessonContent>,
): CurriculumWorld? {
    val sectionsByWorld = curriculum.sections.groupBy { it.worldId }
    return curriculum.worlds.sortedBy { it.order }.firstOrNull { world ->
        val ownedSections = sectionsByWorld[world.worldId].orEmpty().map { it.sectionNumber }.toSet()
        lessons.any { lesson ->
            lesson.activityIds.isNotEmpty() &&
                worldForLesson(curriculum, lesson)?.worldId == world.worldId &&
                lesson.relatedSections.any { it in ownedSections }
        }
    } ?: curriculum.worlds.minByOrNull { it.order }
}

@Composable
internal fun ActionErrorNotice(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Start,
            )
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("باشه")
            }
        }
    }
}
