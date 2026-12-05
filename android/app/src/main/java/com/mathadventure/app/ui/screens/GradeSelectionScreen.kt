package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BorderStroke
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.data.content.GradeAvailability
import com.mathadventure.app.data.content.GradeCatalog
import com.mathadventure.app.data.content.GradeCatalogEntry
import com.mathadventure.app.ui.theme.AdventurePalette

@Composable
internal fun GradeSelectionScreen(
    catalog: GradeCatalog,
    selectedGradeId: String?,
    onSelectGrade: (GradeCatalogEntry) -> Unit,
) {
    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                "پایهٔ تحصیلی‌ات را انتخاب کن",
                style = MaterialTheme.typography.headlineSmall,
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start,
            )
            Text(
                "مسیر درس‌ها و پیشرفتت بر اساس پایه‌ای که انتخاب می‌کنی جدا نگه داشته می‌شود.",
                style = MaterialTheme.typography.bodyMedium,
                color = AdventurePalette.muted,
            )

            catalog.grades.forEach { grade ->
                val isSelected = selectedGradeId == grade.gradeId
                val isReady = grade.availability == GradeAvailability.AVAILABLE_FOR_PREVIEW
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) {
                            role = Role.Button
                            contentDescription = "${grade.titleFa}، ${if (isReady) "نسخهٔ آزمایشی آماده" else "در حال آماده‌سازی"}"
                        }
                        .clickable(role = Role.Button) { onSelectGrade(grade) },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) AdventurePalette.teal else AdventurePalette.border,
                    ),
                    colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            modifier = Modifier.size(52.dp),
                            color = if (isReady) AdventurePalette.softGreen else AdventurePalette.softBlue,
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                Text(
                                    grade.gradeLevel.toPersianDigits(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = AdventurePalette.tealDark,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                grade.titleFa,
                                style = MaterialTheme.typography.titleMedium,
                                color = AdventurePalette.ink,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                grade.subtitleFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = AdventurePalette.muted,
                            )
                        }
                        Surface(
                            color = if (isReady) AdventurePalette.softGreen else AdventurePalette.cream,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                if (isReady) "نسخهٔ آزمایشی" else "به‌زودی",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = AdventurePalette.tealDark,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                "پایه‌های دوم تا ششم در فهرست ثبت شده‌اند، اما تا آماده‌شدن بستهٔ محتوایی هر پایه، فقط صفحهٔ معرفی آن‌ها نمایش داده می‌شود.",
                style = MaterialTheme.typography.labelSmall,
                color = AdventurePalette.muted,
            )
        }
    }
}

@Composable
internal fun GradeComingSoonScreen(
    grade: GradeCatalogEntry,
    onChooseAnotherGrade: () -> Unit,
) {
    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                modifier = Modifier.size(112.dp),
                color = AdventurePalette.softBlue,
                shape = RoundedCornerShape(32.dp),
                border = BorderStroke(1.dp, AdventurePalette.border),
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Text(
                        grade.gradeLevel.toPersianDigits(),
                        style = MaterialTheme.typography.displayMedium,
                        color = AdventurePalette.tealDark,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "${grade.titleFa} انتخاب شد",
                style = MaterialTheme.typography.headlineSmall,
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "ساختار این پایه در برنامه پیش‌بینی شده است، اما محتوای درسی و فعالیت‌های تأییدشدهٔ آن هنوز به برنامه اضافه نشده‌اند.",
                style = MaterialTheme.typography.bodyMedium,
                color = AdventurePalette.ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "انتخابت ذخیره شده است. وقتی بستهٔ آموزشی این پایه منتشر شود، از همین مسیر وارد درس‌ها خواهی شد.",
                style = MaterialTheme.typography.bodySmall,
                color = AdventurePalette.muted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = onChooseAnotherGrade,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text("انتخاب پایهٔ دیگر", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}


@Composable
internal fun GradeRuntimeErrorScreen(
    grade: GradeCatalogEntry,
    onChooseAnotherGrade: () -> Unit,
) {
    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("ورود به ${grade.titleFa} فعلاً ممکن نیست", style = MaterialTheme.typography.headlineSmall, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text(
                "بستهٔ آموزشی این پایه کامل یا سازگار نیست. برای جلوگیری از نمایش محتوای پایهٔ اشتباه، ورود متوقف شد.",
                style = MaterialTheme.typography.bodyMedium,
                color = AdventurePalette.ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            OutlinedButton(onClick = onChooseAnotherGrade, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(18.dp)) {
                Text("انتخاب پایهٔ دیگر")
            }
        }
    }
}
