package com.mathadventure.app.ui

import com.mathadventure.app.ui.theme.animateContentSizeForMotion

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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.platform.LocalDensity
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
import com.mathadventure.app.data.content.LearningEngagementSummary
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
import kotlinx.coroutines.launch

@Composable
internal fun AdaptiveSupportCard(tip: AdaptiveSupportTip, compactStudent: Boolean = false) {
    var expanded by rememberSaveable(tip.titleFa, compactStudent) { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSizeForMotion().semantics {
            if (compactStudent) contentDescription = "${tip.titleFa}. ${tip.messageFa}"
        },
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.softGreen),
        shape = RoundedCornerShape(18.dp),
    ) {
        if (compactStudent) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("💡", fontSize = 23.sp)
                Text("با یک راه دیگر امتحان کن!", modifier = Modifier.weight(1f), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.heightIn(min = 48.dp).semantics {
                        contentDescription = if (expanded) "بستن راهنمایی" else "نمایش راهنمایی"
                    },
                ) {
                    Text(if (expanded) "کمتر" else "راهنما")
                }
            }
            if (expanded) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(tip.titleFa, style = MaterialTheme.typography.labelLarge, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                    Text(tip.messageFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(tip.titleFa, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark)
                Text(tip.messageFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
internal fun LearningTrailCard(
    trail: LearningTrailSummary,
    compact: Boolean = false,
    engagementSummary: LearningEngagementSummary? = null,
) {
    if (trail.lessons.isEmpty()) return
    var expanded by rememberSaveable(trail.lessons.map { it.lessonId }, compact) {
        mutableStateOf(!compact)
    }
    val highlightedLessonIndex = remember(trail.lessons) {
        listOf(
            LessonTrailStatus.CURRENT,
            LessonTrailStatus.IN_PROGRESS,
            LessonTrailStatus.UPCOMING,
        ).map { status -> trail.lessons.indexOfFirst { it.status == status } }
            .firstOrNull { it >= 0 }
            ?: trail.lessons.lastIndex
    }
    val stackStars = LocalDensity.current.fontScale > 1.25f
    val visibleEngagement = engagementSummary?.takeIf { it.possibleStars > 0 }
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSizeForMotion(),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(if (compact) 14.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (compact) "مسیر یادگیری" else "نقشه مسیر یادگیری",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AdventurePalette.tealDark,
                )
                if (visibleEngagement != null && !stackStars) {
                    LearningEngagementStarPill(visibleEngagement)
                }
                if (compact) {
                    TextButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.heightIn(min = 48.dp).semantics {
                            contentDescription = if (expanded) "بستن فهرست درس‌ها" else "نمایش همه درس‌ها"
                            stateDescription = if (expanded) "فهرست درس‌ها باز است" else "فهرست درس‌ها بسته است"
                        },
                    ) {
                        Text(if (expanded) "بستن" else "همه درس‌ها")
                    }
                }
            }
            if (visibleEngagement != null && stackStars) LearningEngagementStarPill(visibleEngagement)
            Text(
                text = "${trail.completedLessonCount.toPersianDigits()} از ${trail.totalLessonCount.toPersianDigits()} درس به پایان رسیده · ${trail.completedActivityCount.toPersianDigits()} از ${trail.totalActivityCount.toPersianDigits()} بازی انجام شده",
                style = MaterialTheme.typography.bodySmall,
                color = AdventurePalette.ink,
            )
            if (compact && !expanded) {
                trail.lessons.getOrNull(highlightedLessonIndex)?.let { lesson ->
                    LessonTrailRow(highlightedLessonIndex + 1, lesson)
                }
            } else {
                trail.lessons.forEachIndexed { index, lesson ->
                    key(lesson.lessonId) { LessonTrailRow(index + 1, lesson) }
                }
            }
            if (visibleEngagement != null && expanded) {
                Surface(
                    modifier = Modifier.fillMaxWidth().height(1.dp),
                    color = AdventurePalette.border,
                ) {}
                LearningEngagementDetails(visibleEngagement)
            }
            if (!compact || expanded) {
                Text(
                    "همه درس‌ها در دسترس‌اند؛ این نقشه فقط نشان می‌دهد در کجای مسیر هستی.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdventurePalette.tealDark,
                )
            }
        }
    }
}

@Composable
private fun LearningEngagementStarPill(summary: LearningEngagementSummary) {
    Surface(
        color = AdventurePalette.softOrange,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text("★", color = AdventurePalette.orange, style = MaterialTheme.typography.titleMedium)
            Text(
                "${summary.earnedStars.toPersianDigits()} از ${summary.possibleStars.toPersianDigits()}",
                color = AdventurePalette.tealDark,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
internal fun LearningEngagementCard(
    summary: LearningEngagementSummary,
    compact: Boolean = false,
) {
    if (summary.possibleStars == 0) return
    var detailsExpanded by rememberSaveable(summary.firstMission.titleFa, compact) {
        mutableStateOf(!compact)
    }
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSizeForMotion().semantics {
            contentDescription = if (compact && !detailsExpanded) {
                "پاداش‌های مسیر؛ ستاره‌ها: ${summary.earnedStars.toPersianDigits()} از ${summary.possibleStars.toPersianDigits()}؛ برای دیدن مأموریت و نشان‌ها، جزئیات را باز کن"
            } else {
                buildString {
                    append("ستاره‌ها: ")
                    append(summary.earnedStars.toPersianDigits())
                    append(" از ")
                    append(summary.possibleStars.toPersianDigits())
                    append("؛ مأموریت سه قدم نخست: ")
                    append(summary.firstMission.completedActivities.toPersianDigits())
                    append(" از ")
                    append(summary.firstMission.targetActivities.toPersianDigits())
                    append("؛ نشان‌های جمع‌آوری‌شده: ")
                    append(summary.collectedBadges.size.toPersianDigits())
                    append(" از ")
                    append(summary.totalBadges.toPersianDigits())
                }
            }
        },
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        "پاداش‌های مسیر",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AdventurePalette.tealDark,
                    )
                    Text(
                        "پیشرفتت را با تلاش خودت جمع می‌کنی.",
                        style = MaterialTheme.typography.labelSmall,
                        color = AdventurePalette.muted,
                    )
                }
                LearningEngagementStarPill(summary)
                if (compact) {
                    TextButton(
                        onClick = { detailsExpanded = !detailsExpanded },
                        modifier = Modifier.heightIn(min = 48.dp).semantics {
                            stateDescription = if (detailsExpanded) "جزئیات باز است" else "جزئیات بسته است"
                        },
                    ) {
                        Text(if (detailsExpanded) "بستن" else "جزئیات")
                    }
                }
            }
            if (!compact || detailsExpanded) {
                LearningEngagementDetails(summary)
            }
        }
    }
}

@Composable
private fun LearningEngagementDetails(summary: LearningEngagementSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    summary.firstMission.titleFa,
                    color = AdventurePalette.tealDark,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "${summary.firstMission.completedActivities.toPersianDigits()} از ${summary.firstMission.targetActivities.toPersianDigits()}",
                    color = AdventurePalette.muted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Text(
                if (summary.firstMission.isCompleted) {
                    "سه بازی متفاوت را کامل کردی؛ آفرین!"
                } else {
                    summary.firstMission.descriptionFa
                },
                color = AdventurePalette.ink,
                style = MaterialTheme.typography.bodySmall,
            )
            LinearProgressIndicator(
                progress = {
                    summary.firstMission.completedActivities.toFloat() /
                        summary.firstMission.targetActivities.toFloat()
                },
                modifier = Modifier.fillMaxWidth().height(7.dp),
                color = if (summary.firstMission.isCompleted) AdventurePalette.teal else AdventurePalette.orange,
                trackColor = AdventurePalette.softOrange,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "مجموعهٔ نشان‌ها",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = AdventurePalette.tealDark,
                )
                Text(
                    "${summary.collectedBadges.size.toPersianDigits()} از ${summary.totalBadges.toPersianDigits()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdventurePalette.muted,
                )
            }
            if (summary.collectedBadges.isEmpty()) {
                Text(
                    "با پایان همهٔ بازی‌های یک درس، نشان آن به مجموعه‌ات اضافه می‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AdventurePalette.muted,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    summary.collectedBadges.forEach { badge ->
                        Surface(
                            modifier = Modifier.widthIn(min = 108.dp, max = 148.dp),
                            color = AdventurePalette.softGreen,
                            shape = RoundedCornerShape(13.dp),
                            border = BorderStroke(1.dp, AdventurePalette.border),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text("✦", color = AdventurePalette.orange, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    badge.titleFa,
                                    modifier = Modifier.weight(1f, fill = false),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AdventurePalette.tealDark,
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun LessonTrailRow(number: Int, lesson: LessonTrailItem) {
    val markerColor = when (lesson.status) {
        LessonTrailStatus.COMPLETED -> AdventurePalette.softGreen
        LessonTrailStatus.CURRENT -> AdventurePalette.orange
        LessonTrailStatus.IN_PROGRESS -> AdventurePalette.softGreen
        LessonTrailStatus.UPCOMING -> AdventurePalette.cream
    }
    val markerText = when (lesson.status) {
        LessonTrailStatus.COMPLETED -> "✓"
        else -> number.toPersianDigits()
    }
    val statusText = when (lesson.status) {
        LessonTrailStatus.COMPLETED -> "به پایان رسید"
        LessonTrailStatus.CURRENT -> "اکنون اینجایی"
        LessonTrailStatus.IN_PROGRESS -> "شروع شده"
        LessonTrailStatus.UPCOMING -> "در ادامه مسیر"
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(modifier = Modifier.size(34.dp), shape = CircleShape, color = markerColor) {
            Box(contentAlignment = Alignment.Center) {
                Text(markerText, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(lesson.titleFa, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "$statusText · ${lesson.completedActivityCount.toPersianDigits()} از ${lesson.totalActivityCount.toPersianDigits()} بازی",
                style = MaterialTheme.typography.labelSmall,
                color = AdventurePalette.tealDark,
            )
        }
    }
}

internal fun Int.toPersianDigits(): String =
    toString().map { character ->
        if (character in '0'..'9') (character.code + ('۰'.code - '0'.code)).toChar() else character
    }.joinToString("")
