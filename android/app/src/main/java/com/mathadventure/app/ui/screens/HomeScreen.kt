package com.mathadventure.app.ui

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
import com.mathadventure.app.ui.components.AnimatedMascotView
import com.mathadventure.app.ui.components.MascotMood
import kotlinx.coroutines.launch

@Composable
internal fun HomeScreen(
    state: PilotAppUiState,
    onStartOrResume: () -> Unit,
    onStartNew: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenCurriculum: () -> Unit,
    onOpenVerticalSlice: () -> Unit,
) {
    val learningTrail = remember(
        state.pack,
        state.activities,
        state.latestSession,
        state.completedActivityIds,
        state.skillEvidence,
    ) { state.learningTrail }
    val active = state.latestSession?.status == PilotProgressRepository.STATUS_ACTIVE
    val canStart = !state.isLoading && state.errorMessage == null && state.activities.isNotEmpty()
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
                    Text("یک دنیای تازه برای کشف کردن!", color = AdventurePalette.muted, style = MaterialTheme.typography.bodySmall)
                }
                Surface(color = AdventurePalette.surface, shape = CircleShape, border = BorderStroke(1.dp, AdventurePalette.border)) {
                    Text("✦", modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), color = AdventurePalette.orange, fontSize = 23.sp)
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFFEAF8F2), Color(0xFFFFF1D9))))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AnimatedMascotView(
                            mood = MascotMood.IDLE,
                            descriptionFa = "راهنمای قطب‌نما که به کودک سلام می‌کند",
                            modifier = Modifier.size(112.dp),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("سلام قهرمان کوچک!", style = MaterialTheme.typography.titleLarge, color = AdventurePalette.tealDark)
                            Text(
                                "آماده‌ای با هم بشماریم و چیزهای تازه پیدا کنیم؟",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AdventurePalette.ink,
                            )
                            Surface(color = AdventurePalette.surface.copy(alpha = 0.88f), shape = RoundedCornerShape(50)) {
                                Text(
                                    "جهان ۱  ·  باغ شمارش",
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AdventurePalette.tealDark,
                                )
                            }
                        }
                    }
                    Text(
                        text = when {
                            state.isLoading -> "داریم وسایل ماجراجویی را آماده می‌کنیم…"
                            active -> "آخرین ماجراجویی‌ات همین‌جا منتظر توست."
                            else -> "چهار مهره منتظرند تا با هم بشماریم!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = AdventurePalette.muted,
                    )
                    Button(
                        onClick = if (active) onStartOrResume else onStartNew,
                        enabled = canStart,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Text(
                            text = when {
                                state.isLoading -> "در حال آماده‌سازی…"
                                active -> "ادامه ماجراجویی"
                                else -> "شروع ماجراجویی"
                            },
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    state.errorMessage?.let { message ->
                        Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, AdventurePalette.border),
                colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ImageArtwork(
                        resource = R.drawable.world_counting_garden,
                        description = "تصویر باغ شمارش با درخت‌ها و مهره‌های رنگی",
                        modifier = Modifier.size(104.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("ماجراجویی این روزها", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.muted)
                        Text("باغ شمارش", style = MaterialTheme.typography.titleLarge, color = AdventurePalette.tealDark)
                        Text("با لمس مهره‌ها بشمار و تعدادشان را پیدا کن.", style = MaterialTheme.typography.bodySmall, color = AdventurePalette.ink)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onOpenCurriculum,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AdventurePalette.teal.copy(alpha = 0.35f)),
                ) { Text("نقشه یادگیری", style = MaterialTheme.typography.labelLarge) }
                OutlinedButton(
                    onClick = onOpenReview,
                    enabled = canStart,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AdventurePalette.border),
                ) { Text("مرور تمرین‌ها", style = MaterialTheme.typography.labelLarge, color = AdventurePalette.ink) }
            }
            OutlinedButton(
                onClick = onOpenVerticalSlice,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, AdventurePalette.orange.copy(alpha = 0.55f)),
            ) {
                Text("پیش‌نمایش هفت‌مرحله‌ای درس شمارش · آزمایشی", style = MaterialTheme.typography.labelLarge)
            }

            if (learningTrail.lessons.isNotEmpty()) {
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
