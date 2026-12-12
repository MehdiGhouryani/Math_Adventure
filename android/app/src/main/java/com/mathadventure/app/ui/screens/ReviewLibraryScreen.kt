package com.mathadventure.app.ui

import com.mathadventure.app.ui.components.PlayfulEmptyState

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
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
import com.mathadventure.app.ui.theme.animateContentSizeForMotion
import kotlinx.coroutines.launch

@Composable
internal fun ReviewLibraryScreen(
    activities: List<ActivityTask>,
    onBack: () -> Unit,
    onSelectActivity: (ActivityTask) -> Unit,
) {
    val lessonGroups = remember(activities) {
        activities.groupBy { it.lessonId to it.lessonTitleFa }.values.map { it.toList() }
    }
    val lessonIds = remember(lessonGroups) { lessonGroups.mapNotNull { it.firstOrNull()?.lessonId } }
    var expandedLessonId by rememberSaveable(lessonIds) {
        mutableStateOf(lessonIds.firstOrNull())
    }

    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("بازگشت به خانه")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                ImageArtwork(
                    R.drawable.mascot_point,
                    "راهنمای قطب‌نما بازی‌ها را نشان می‌دهد",
                    Modifier.size(68.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "کدام بازی را انتخاب می‌کنی؟",
                        style = MaterialTheme.typography.titleLarge,
                        color = AdventurePalette.tealDark,
                    )
                    Text(
                        "یک درس را باز کن و بازی دلخواهت را بردار.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AdventurePalette.muted,
                    )
                }
            }
            if (lessonGroups.isEmpty()) {
                PlayfulEmptyState(
                    titleFa = "فعلاً بازی‌ای برای انتخاب نیست.",
                    messageFa = "وقتی بازی‌ها آماده باشند، می‌توانی یکی را از اینجا انتخاب کنی.",
                )
            } else {
                Text(
                    "${lessonGroups.size.toPersianDigits()} درس · ${activities.size.toPersianDigits()} بازی",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelMedium,
                    color = AdventurePalette.muted,
                )
                lessonGroups.forEach { lessonActivities ->
                    val firstActivity = lessonActivities.first()
                    val lessonId = firstActivity.lessonId
                    val isExpanded = expandedLessonId == lessonId
                    val sectionNumber = firstActivity.relatedSections.firstOrNull() ?: 1
                    val worldOrder = ((sectionNumber - 1) / 5 + 1).coerceIn(1, 5)
                    val worldArt = when (worldOrder) {
                        2 -> R.drawable.world_number_camp
                        3 -> R.drawable.world_symbol_city
                        4 -> R.drawable.world_tens_island
                        5 -> R.drawable.world_problem_land
                        else -> R.drawable.world_counting_garden
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().animateContentSizeForMotion(),
                        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, AdventurePalette.border),
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .heightIn(min = 68.dp)
                                    .clickable(role = Role.Button) {
                                        expandedLessonId = if (isExpanded) null else lessonId
                                    }
                                    .semantics {
                                        contentDescription = if (isExpanded) {
                                            "بستن بازی‌های درس ${firstActivity.lessonTitleFa}"
                                        } else {
                                            "نمایش بازی‌های درس ${firstActivity.lessonTitleFa}"
                                        }
                                        stateDescription = if (isExpanded) {
                                            "فهرست بازی‌های این درس باز است"
                                        } else {
                                            "فهرست بازی‌های این درس بسته است"
                                        }
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                            ) {
                                ImageArtwork(
                                    worldArt,
                                    "تصویر جهان ${worldOrder.toPersianDigits()}",
                                    Modifier.size(58.dp),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        firstActivity.lessonTitleFa,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AdventurePalette.tealDark,
                                        maxLines = 2,
                                    )
                                    Text(
                                        "${lessonActivities.size.toPersianDigits()} بازی در این درس",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AdventurePalette.muted,
                                    )
                                }
                                Surface(
                                    color = AdventurePalette.softGreen,
                                    shape = CircleShape,
                                ) {
                                    Text(
                                        if (isExpanded) "−" else "+",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        color = AdventurePalette.tealDark,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            if (isExpanded) {
                                lessonActivities.forEachIndexed { index, activity ->
                                    key(activity.activityId) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            color = AdventurePalette.cream,
                                            shape = RoundedCornerShape(14.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                                            ) {
                                                Surface(
                                                    color = AdventurePalette.softGreen,
                                                    shape = CircleShape,
                                                ) {
                                                    Text(
                                                        (index + 1).toPersianDigits(),
                                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                                        fontWeight = FontWeight.Bold,
                                                        color = AdventurePalette.tealDark,
                                                    )
                                                }
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                                ) {
                                                    Text(
                                                        "بازی ${index.plus(1).toPersianDigits()}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = AdventurePalette.muted,
                                                    )
                                                    Text(
                                                        activity.instructionFa.ifBlank { activity.objectiveFa },
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = AdventurePalette.ink,
                                                        maxLines = 3,
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = { onSelectActivity(activity) },
                                                    modifier = Modifier.heightIn(min = 48.dp).widthIn(min = 60.dp),
                                                    shape = RoundedCornerShape(14.dp),
                                                ) {
                                                    Text("بازی")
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
}
