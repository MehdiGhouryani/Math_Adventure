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
internal fun LearningTrailCard(trail: LearningTrailSummary, compact: Boolean = false) {
    if (trail.lessons.isEmpty()) return
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(if (compact) 14.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (compact) "مسیر طی‌شده" else "نقشه مسیر یادگیری",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AdventurePalette.tealDark,
            )
            Text(
                text = "${trail.completedLessonCount.toPersianDigits()} از ${trail.totalLessonCount.toPersianDigits()} درس به پایان رسیده · ${trail.completedActivityCount.toPersianDigits()} از ${trail.totalActivityCount.toPersianDigits()} فعالیت تکمیل شده",
                style = MaterialTheme.typography.bodySmall,
                color = AdventurePalette.ink,
            )
            trail.lessons.forEachIndexed { index, lesson ->
                key(lesson.titleFa) { LessonTrailRow(index + 1, lesson) }
            }
            if (!compact) {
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
                "$statusText · ${lesson.completedActivityCount.toPersianDigits()} از ${lesson.totalActivityCount.toPersianDigits()} فعالیت",
                style = MaterialTheme.typography.labelSmall,
                color = AdventurePalette.tealDark,
            )
            if (lesson.skillsWithEvidence > 0) {
                Text(
                    "برای ${lesson.skillsWithEvidence.toPersianDigits()} مهارت، نمونه پاسخ ثبت شده است.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdventurePalette.ink,
                )
            }
        }
    }
}

internal fun Int.toPersianDigits(): String =
    toString().map { character ->
        if (character in '0'..'9') (character.code + ('۰'.code - '0'.code)).toChar() else character
    }.joinToString("")
