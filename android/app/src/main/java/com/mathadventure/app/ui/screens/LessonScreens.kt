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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.Role
import com.mathadventure.app.ui.components.TactileMathToken
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.mathadventure.app.core.learning.SkillDefinition
import com.mathadventure.app.core.learning.SkillEvidenceRecord
import com.mathadventure.app.data.progress.PilotProgressRepository
import com.mathadventure.app.data.content.LearningTrailSummary
import com.mathadventure.app.data.content.Grade1CurriculumMap
import com.mathadventure.app.data.content.Grade1CurriculumMapRepository
import com.mathadventure.app.data.content.CurriculumWorld
import com.mathadventure.app.data.content.CurriculumSection
import com.mathadventure.app.data.content.LessonTrailItem
import com.mathadventure.app.data.content.LessonTrailStatus
import com.mathadventure.app.data.content.LessonContent
import com.mathadventure.app.data.content.LessonStageContent
import com.mathadventure.app.presentation.pilot.PilotAppUiState
import com.mathadventure.app.presentation.pilot.PilotSessionViewModel
import com.mathadventure.app.presentation.pilot.PilotSessionViewModelFactory
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.components.AnimatedMascotView
import com.mathadventure.app.ui.components.MascotMood
import com.mathadventure.app.ui.components.PlayfulErrorState
import com.mathadventure.app.ui.components.PlayfulLoadingState
import com.mathadventure.app.ui.components.Tactile3DButton
import kotlinx.coroutines.launch

@Composable
internal fun LessonIntroScreen(
    lesson: LessonContent?,
    onStart: () -> Unit,
    onBack: () -> Unit,
) {
    val storyStage = lesson?.stageMap?.firstOrNull { it.stageId == "story_context" }
    Scaffold(
        containerColor = AdventurePalette.cream,
        bottomBar = {
            Surface(color = AdventurePalette.surface, tonalElevation = 4.dp, shadowElevation = 5.dp) {
                Tactile3DButton(
                    labelFa = "شروع بازی!",
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    content = { Text("شروع بازی!", style = MaterialTheme.typography.titleLarge, color = Color.White) },
                )
            }
        },
    ) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(horizontal = 18.dp, vertical = 8.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) { Text("بازگشت") }
                Spacer(Modifier.weight(1f))
                Text("ماجراجویی ریاضی", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.muted)
            }
            Text(
                lesson?.titleFa ?: "بیا بازی کنیم!",
                style = MaterialTheme.typography.titleLarge,
                color = AdventurePalette.tealDark,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
            if (storyStage != null && lesson != null) {
                StageStoryCard(
                    stage = storyStage,
                    lessonId = lesson.lessonId,
                    includeAudio = true,
                    imageSize = 198.dp,
                )
            } else {
                StageSceneIllustration(
                    lessonId = lesson?.lessonId.orEmpty(),
                    modifier = Modifier.size(198.dp),
                )
            }
        }
    }
}

@Composable
internal fun LessonCompleteScreen(
    lessonTitle: String,
    activityCount: Int,
    stages: List<LessonStageContent> = emptyList(),
    activities: List<ActivityTask> = emptyList(),
    completedActivityIds: Set<String> = emptySet(),
    evidenceNarrative: String,
    evidencePrompt: String,
    onContinue: () -> Unit,
    onHome: () -> Unit,
    evidenceSkillIds: List<String> = emptyList(),
    skillDefinitions: List<SkillDefinition> = emptyList(),
    skillEvidence: Map<String, SkillEvidenceRecord> = emptyMap(),
) {
    val completedCount = if (activities.isNotEmpty() && completedActivityIds.isNotEmpty()) {
        activities.count { it.activityId in completedActivityIds }
    } else {
        activityCount
    }
    Scaffold(
        containerColor = AdventurePalette.cream,
        bottomBar = {
            Surface(
                color = AdventurePalette.surface,
                tonalElevation = 4.dp,
                shadowElevation = 5.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Tactile3DButton(
                        labelFa = "بریم بازی بعدی!",
                        onClick = onContinue,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    TextButton(
                        onClick = onHome,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("بازگشت به خانه")
                    }
                }
            }
        },
    ) { insets ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(insets)
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AnimatedMascotView(
                    mood = MascotMood.CELEBRATE,
                    descriptionFa = "راهنمای قطب‌نما از پایان این درس خوشحال است",
                    modifier = Modifier.size(76.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        "آفرین! یک درس را تمام کردی",
                        style = MaterialTheme.typography.titleLarge,
                        color = AdventurePalette.tealDark,
                    )
                    Text(
                        lessonTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = AdventurePalette.ink,
                    )
                    Text(
                        "${completedCount.toPersianDigits()} بازی را انجام دادی.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AdventurePalette.muted,
                    )
                }
            }
            if (stages.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = AdventurePalette.softGreen,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        "مسیر این درس ${stages.size.toPersianDigits()} مرحله دارد.",
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = AdventurePalette.tealDark,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            if (evidenceNarrative.isNotBlank() || evidencePrompt.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = AdventurePalette.softBlue,
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (evidenceNarrative.isNotBlank()) {
                            Text(
                                evidenceNarrative,
                                style = MaterialTheme.typography.bodySmall,
                                color = AdventurePalette.ink,
                                textAlign = TextAlign.Center,
                            )
                        }
                        if (evidencePrompt.isNotBlank()) {
                            Text(
                                evidencePrompt,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AdventurePalette.tealDark,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
            if (activities.isNotEmpty() && activities.all { it.lessonId == "g1-counting-001" }) {
                CountingReflection()
            }
            LessonEvidenceRecap(
                skillIds = evidenceSkillIds,
                skillDefinitions = skillDefinitions,
                activities = activities,
                skillEvidence = skillEvidence,
            )
        }
    }
}

/** A reversible demonstration. It never writes an attempt or awards a star. */
@Composable
internal fun CountingReflection() {
    var marked by rememberSaveable { mutableStateOf(0) }
    val instruction = "هر برگ رو لمس کن تا زیرش یک نشونه بذاری."
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(instruction, textAlign = TextAlign.Center, color = AdventurePalette.ink)
        AudioInstruction(instructionFa = instruction, compact = true)
        LeafMarkBoard(count = 3, marked = marked, onToggle = { bit -> marked = marked xor bit })
        Text(
            text = when (marked) {
                0 -> "از هر برگ که دوست داری شروع کن."
                7 -> "زیر هر برگ یک نشونه هست!"
                else -> "زیر کدوم برگ هنوز خالیه؟"
            },
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            textAlign = TextAlign.Center,
            color = AdventurePalette.tealDark,
        )
    }
}

/** Each leaf owns exactly one reversible mark, regardless of tap order. */
@Composable
internal fun LeafMarkBoard(
    count: Int,
    marked: Int,
    onToggle: ((Int) -> Unit)?,
) {
    require(count in 1..5 && marked in 0 until (1 shl count))
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        for (indices in (0 until count).chunked(3)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (index in indices) {
                    val bit = 1 shl index
                    val filled = (marked and bit) != 0
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        TactileMathToken(
                            assetId = "leaf.token",
                            objectNameFa = "برگ",
                            contentDescriptionFa = "برگ ${(index + 1).toPersianDigits()}",
                            modifier = Modifier.size(56.dp),
                            selected = filled,
                            selectedStateFa = "نشانه دارد",
                            unselectedStateFa = "بدون نشانه",
                            onClick = onToggle?.let { toggle -> { toggle(bit) } },
                        )
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = RoundedCornerShape(9.dp),
                            color = if (filled) AdventurePalette.softGreen else AdventurePalette.surface,
                            border = BorderStroke(1.dp, AdventurePalette.tealDark),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (filled) CountingObjectToken("bead.teal", Modifier.size(24.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonEvidenceRecap(
    skillIds: List<String>,
    skillDefinitions: List<SkillDefinition>,
    activities: List<ActivityTask>,
    skillEvidence: Map<String, SkillEvidenceRecord>,
) {
    val skillsByDomain = skillIds.distinct()
        .mapNotNull { skillId -> skillDefinitions.firstOrNull { it.skillId == skillId } }
        .groupBy { it.domainCode to it.domainTitleFa }
    if (skillsByDomain.isEmpty()) return

    var expanded by rememberSaveable(skillIds) { mutableStateOf(false) }
    val knownActivityIds = activities.map { it.activityId }.toSet()
    val recordedActivityIds = skillIds.distinct()
        .flatMap { skillEvidence[it]?.activitiesSeen.orEmpty() }
        .toSet()
        .intersect(knownActivityIds)

    Card(
        modifier = Modifier.fillMaxWidth().animateContentSizeForMotion(),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        "ردّ بازی‌های تو",
                        style = MaterialTheme.typography.titleMedium,
                        color = AdventurePalette.tealDark,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        if (recordedActivityIds.isEmpty()) {
                            "می‌توانی بازی‌هایی را که انجام دادی اینجا ببینی."
                        } else {
                            "${recordedActivityIds.size.toPersianDigits()} بازی در ردّ بازی‌هایت ثبت شده."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = AdventurePalette.muted,
                    )
                }
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.heightIn(min = 48.dp).semantics {
                        contentDescription = if (expanded) "بستن جزئیات ردّ بازی‌ها" else "نمایش جزئیات ردّ بازی‌ها"
                        stateDescription = if (expanded) "جزئیات باز است" else "جزئیات بسته است"
                    },
                ) {
                    Text(if (expanded) "بستن" else "جزئیات")
                }
            }
            if (expanded) {
                Text(
                    "بازی‌هایی که امتحان کردی",
                    style = MaterialTheme.typography.labelLarge,
                    color = AdventurePalette.tealDark,
                    fontWeight = FontWeight.SemiBold,
                )
                skillsByDomain.values.forEach { domainSkills ->
                    val domainSkillIds = domainSkills.map { it.skillId }.toSet()
                    val relatedActivities = activities.filter { activity ->
                        activity.skillIds.any(domainSkillIds::contains)
                    }
                    val seenActivityIds = domainSkills
                        .flatMap { skillEvidence[it.skillId]?.activitiesSeen.orEmpty() }
                        .toSet()
                    val attemptedActivities = relatedActivities.filter { it.activityId in seenActivityIds }

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Text(
                            domainSkills.first().domainTitleFa,
                            style = MaterialTheme.typography.titleSmall,
                            color = AdventurePalette.tealDark,
                            fontWeight = FontWeight.Bold,
                        )
                        if (attemptedActivities.isEmpty()) {
                            Text(
                                "هنوز بازی‌ای از این بخش در ردّ بازی‌هایت ثبت نشده.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AdventurePalette.muted,
                            )
                        } else {
                            attemptedActivities.forEach { activity ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = AdventurePalette.softGreen,
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text(
                                        activity.instructionFa.ifBlank { activity.objectiveFa },
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AdventurePalette.ink,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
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

@Composable
internal fun CompletionScreen(
    correctCount: Int,
    activityCount: Int,
    learningTrail: LearningTrailSummary,
    onRestart: () -> Unit,
    onReview: () -> Unit,
    onHome: () -> Unit,
) {
    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(insets)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AnimatedMascotView(
                    mood = MascotMood.CELEBRATE,
                    descriptionFa = "راهنمای قطب‌نما از پایان مسیر شاد است",
                    modifier = Modifier.size(88.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        "آفرین! مسیر نمونه را به پایان رساندی.",
                        style = MaterialTheme.typography.titleLarge,
                        color = AdventurePalette.tealDark,
                    )
                    Text(
                        "${correctCount.toPersianDigits()} از ${activityCount.toPersianDigits()} بازی را درست انجام دادی.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AdventurePalette.ink,
                    )
                }
            }
            LearningTrailCard(learningTrail, compact = true)
            Tactile3DButton(
                labelFa = "شروع دوباره از ابتدا",
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedButton(
                onClick = onReview,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text("انتخاب یک بازی برای مرور")
            }
            TextButton(
                onClick = onHome,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text("بازگشت به خانه")
            }
            Text(
                "این خلاصه فقط پاسخ‌های همین بار را نشان می‌دهد.",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = AdventurePalette.muted,
            )
        }
    }
}

@Composable
internal fun LoadingOrErrorScreen(
    loading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onRetry: (() -> Unit)? = null,
) {
    Scaffold(containerColor = AdventurePalette.cream) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (loading) {
                PlayfulLoadingState(
                    titleFa = "در حال آماده‌سازی مسیر…",
                    messageFa = "راهنمای قطب‌نما دارد وسایل بازی را مرتب می‌کند.",
                )
            } else {
                PlayfulErrorState(
                    messageFa = error ?: "مسیر در دسترس نیست.",
                    onRetry = onRetry,
                )
            }
            TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) { Text("بازگشت") }
        }
    }
}
