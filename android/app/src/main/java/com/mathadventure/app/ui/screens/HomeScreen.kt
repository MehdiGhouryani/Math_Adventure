package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.mathadventure.app.data.content.GradeCurriculumMap
import com.mathadventure.app.data.content.Grade1CurriculumMap
import com.mathadventure.app.data.content.Grade1CurriculumMapRepository
import com.mathadventure.app.data.content.CurriculumWorld
import com.mathadventure.app.data.content.CurriculumSection
import com.mathadventure.app.data.content.LessonTrailItem
import com.mathadventure.app.data.content.LessonTrailStatus
import com.mathadventure.app.data.content.LearningEngagementBuilder
import com.mathadventure.app.data.content.LessonContent
import com.mathadventure.app.presentation.pilot.PilotAppUiState
import com.mathadventure.app.presentation.pilot.PilotSessionViewModel
import com.mathadventure.app.presentation.pilot.PilotSessionViewModelFactory
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.theme.animateContentSizeForMotion
import com.mathadventure.app.ui.components.AnimatedMascotView
import com.mathadventure.app.ui.components.MascotMood
import com.mathadventure.app.ui.components.PlayfulEmptyState
import com.mathadventure.app.ui.components.PlayfulErrorState
import com.mathadventure.app.ui.components.PlayfulLoadingState
import com.mathadventure.app.ui.components.Tactile3DButton
import kotlinx.coroutines.launch


@Composable
private fun MapNavigationGlyph() {
    Canvas(Modifier.size(22.dp).clearAndSetSemantics { }) {
        val strokeWidth = 2.dp.toPx()
        val outline = Path().apply {
            moveTo(size.width * 0.12f, size.height * 0.22f)
            lineTo(size.width * 0.36f, size.height * 0.12f)
            lineTo(size.width * 0.65f, size.height * 0.25f)
            lineTo(size.width * 0.88f, size.height * 0.14f)
            lineTo(size.width * 0.88f, size.height * 0.78f)
            lineTo(size.width * 0.65f, size.height * 0.9f)
            lineTo(size.width * 0.36f, size.height * 0.78f)
            lineTo(size.width * 0.12f, size.height * 0.88f)
            close()
        }
        drawPath(outline, AdventurePalette.tealDark, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(AdventurePalette.tealDark, androidx.compose.ui.geometry.Offset(size.width * 0.36f, size.height * 0.12f), androidx.compose.ui.geometry.Offset(size.width * 0.36f, size.height * 0.78f), strokeWidth)
        drawLine(AdventurePalette.tealDark, androidx.compose.ui.geometry.Offset(size.width * 0.65f, size.height * 0.25f), androidx.compose.ui.geometry.Offset(size.width * 0.65f, size.height * 0.9f), strokeWidth)
    }
}

@Composable
private fun ReviewNavigationGlyph() {
    Canvas(Modifier.size(22.dp).clearAndSetSemantics { }) {
        val strokeWidth = 2.dp.toPx()
        val centerX = size.width / 2f
        val page = Path().apply {
            moveTo(centerX, size.height * 0.24f)
            cubicTo(size.width * 0.34f, size.height * 0.12f, size.width * 0.17f, size.height * 0.16f, size.width * 0.1f, size.height * 0.24f)
            lineTo(size.width * 0.1f, size.height * 0.78f)
            cubicTo(size.width * 0.3f, size.height * 0.7f, size.width * 0.42f, size.height * 0.75f, centerX, size.height * 0.88f)
            cubicTo(size.width * 0.58f, size.height * 0.75f, size.width * 0.7f, size.height * 0.7f, size.width * 0.9f, size.height * 0.78f)
            lineTo(size.width * 0.9f, size.height * 0.24f)
            cubicTo(size.width * 0.83f, size.height * 0.16f, size.width * 0.66f, size.height * 0.12f, centerX, size.height * 0.24f)
        }
        drawPath(page, AdventurePalette.tealDark, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(AdventurePalette.tealDark, androidx.compose.ui.geometry.Offset(centerX, size.height * 0.24f), androidx.compose.ui.geometry.Offset(centerX, size.height * 0.88f), strokeWidth)
    }
}

internal fun recommendedLessonIdForTrail(trail: LearningTrailSummary): String? =
    trail.lessons.firstOrNull { it.status != LessonTrailStatus.COMPLETED }?.lessonId
        ?: trail.lessons.firstOrNull()?.lessonId

@Composable
internal fun HomeScreen(
    state: PilotAppUiState,
    curriculum: GradeCurriculumMap,
    onStartOrResume: () -> Unit,
    onStartNew: (String?) -> Unit,
    onOpenReview: () -> Unit,
    onOpenCurriculum: () -> Unit,
    onRetryLoad: () -> Unit,
    gradeTitleFa: String = "پایهٔ اول",
    onChangeGrade: () -> Unit = {},
    isPrimaryActionInProgress: Boolean = false,
    primaryActionError: String? = null,
    onDismissPrimaryActionError: () -> Unit = {},
) {
    val learningTrail = remember(
        state.pack,
        state.activities,
        state.latestSession,
        state.completedActivityIds,
        state.skillEvidence,
    ) { state.learningTrail }
    val engagementSummary = remember(learningTrail) {
        LearningEngagementBuilder.build(learningTrail)
    }
    val featuredWorld = remember(curriculum, state.pack?.lessons) {
        featuredWorldForContent(curriculum, state.pack?.lessons.orEmpty())
    }
    val featuredWorldTitle = featuredWorld?.titleFa ?: "مسیر یادگیری"
    val featuredWorldArtwork = featuredWorld?.let(::worldArtworkResource) ?: R.drawable.world_counting_garden
    val nextLessonId = recommendedLessonIdForTrail(learningTrail)
    val allLessonsCompleted = learningTrail.lessons.isNotEmpty() &&
        learningTrail.completedLessonCount == learningTrail.totalLessonCount
    val hasLearningProgress = learningTrail.completedActivityCount > 0
    val homeMascotMood = PilotMascotReactionPolicy.forHome(
        earnedStars = engagementSummary.earnedStars,
        firstMissionCompleted = engagementSummary.firstMission.isCompleted,
    )
    val homeMascotDescription = when (homeMascotMood) {
        MascotMood.CELEBRATE -> "راهنمای قطب‌نما برای تکمیل مأموریت سه قدم نخست جشن می‌گیرد"
        MascotMood.SUCCESS -> "راهنمای قطب‌نما از پیشرفت فعالیت‌های تو خوشحال است"
        else -> "راهنمای قطب‌نما برای شروع ماجراجویی آماده است"
    }
    val active = remember(state.latestSession?.status) { state.latestSession?.status == PilotProgressRepository.STATUS_ACTIVE }
    val canStart = remember(state.isLoading, state.errorMessage, state.activities) {
        !state.isLoading && state.errorMessage == null && state.activities.isNotEmpty()
    }
    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "ماجراجویی ریاضی",
                        style = MaterialTheme.typography.titleLarge,
                        color = AdventurePalette.tealDark,
                    )
                    Text(gradeTitleFa, color = AdventurePalette.muted, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedButton(
                    onClick = onChangeGrade,
                    enabled = !isPrimaryActionInProgress,
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AdventurePalette.border),
                ) {
                    Text("تغییر پایه", style = MaterialTheme.typography.labelLarge)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                border = BorderStroke(1.dp, AdventurePalette.border),
                colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFFEAF8F2), Color(0xFFFFF1D9))))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AnimatedMascotView(
                            mood = homeMascotMood,
                            descriptionFa = homeMascotDescription,
                            modifier = Modifier.size(88.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                "سلام قهرمان کوچک!",
                                style = MaterialTheme.typography.titleLarge,
                                color = AdventurePalette.tealDark,
                            )
                            Text(
                                "بیا در $featuredWorldTitle چیزهای تازه کشف کنیم.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AdventurePalette.ink,
                            )
                            Surface(color = AdventurePalette.surface.copy(alpha = 0.9f), shape = RoundedCornerShape(50)) {
                                Text(
                                    featuredWorld?.let { "جهان ${it.order.toPersianDigits()} · ${it.titleFa}" } ?: gradeTitleFa,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AdventurePalette.tealDark,
                                )
                            }
                        }
                    }
                    ImageArtwork(
                        resource = featuredWorldArtwork,
                        description = "تصویر جهان $featuredWorldTitle",
                        modifier = Modifier.fillMaxWidth().height(132.dp),
                    )
                    when {
                        state.isLoading -> PlayfulLoadingState(
                            titleFa = "داریم وسایل ماجراجویی را آماده می‌کنیم…",
                            messageFa = "تا چند لحظهٔ دیگر مسیر یادگیری آماده است.",
                            compact = true,
                        )
                        state.errorMessage != null -> PlayfulErrorState(
                            messageFa = state.errorMessage.orEmpty(),
                            onRetry = onRetryLoad,
                            compact = true,
                        )
                        state.activities.isEmpty() -> PlayfulEmptyState(
                            titleFa = "هنوز بازی‌ای آماده نیست",
                            messageFa = "به‌زودی تمرین‌های این پایه اینجا قرار می‌گیرند.",
                        )
                        else -> {
                            Text(
                                text = when {
                                    active -> "آخرین ماجراجویی‌ات همین‌جا منتظر توست."
                                    allLessonsCompleted -> "همهٔ درس‌ها را پشت سر گذاشتی؛ دوست داری دوباره تمرین کنیم؟"
                                    hasLearningProgress -> "درس بعدی آماده است؛ با هم ادامه بدهیم."
                                    else -> "یک بازی تازه برای کشف‌کردن آماده است!"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = AdventurePalette.muted,
                            )
                            Tactile3DButton(
                                labelFa = when {
                                    isPrimaryActionInProgress -> "در حال آماده‌سازی…"
                                    active -> "ادامهٔ ماجراجویی"
                                    allLessonsCompleted -> "تمرین دوباره"
                                    hasLearningProgress -> "ادامهٔ مسیر"
                                    else -> "شروع ماجراجویی"
                                },
                                onClick = {
                                    if (active) onStartOrResume() else onStartNew(nextLessonId)
                                },
                                enabled = canStart && !isPrimaryActionInProgress,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
            primaryActionError?.let { message ->
                ActionErrorNotice(message = message, onDismiss = onDismissPrimaryActionError)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onOpenCurriculum,
                    enabled = !isPrimaryActionInProgress,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AdventurePalette.teal.copy(alpha = 0.35f)),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        MapNavigationGlyph()
                        Text("نقشه یادگیری", style = MaterialTheme.typography.labelLarge)
                    }
                }
                OutlinedButton(
                    onClick = onOpenReview,
                    enabled = canStart && !isPrimaryActionInProgress,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AdventurePalette.border),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        ReviewNavigationGlyph()
                        Text("انتخاب تمرین", style = MaterialTheme.typography.labelLarge, color = AdventurePalette.ink)
                    }
                }
            }
            if (learningTrail.lessons.isNotEmpty()) {
                LearningEngagementCard(engagementSummary)
                LearningTrailCard(learningTrail, compact = true)
            }
            Text(
                "بازی‌های فعلی نمونهٔ اولیه‌اند و هنوز به بازبینی آموزگار نیاز دارند.",
                style = MaterialTheme.typography.labelSmall,
                color = AdventurePalette.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 8.dp),
            )
        }
    }
}

@Composable
internal fun ImageArtwork(resource: Int, description: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = AdventurePalette.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
        shadowElevation = 3.dp,
    ) {
        androidx.compose.foundation.Image(
            painter = painterResource(resource),
            contentDescription = description,
            modifier = Modifier.fillMaxSize().padding(5.dp),
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
internal fun MiniStat(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = AdventurePalette.cream,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark)
            Text(label, style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted, textAlign = TextAlign.Center)
        }
    }
}
