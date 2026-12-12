package com.mathadventure.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.StoryChoiceOption
import com.mathadventure.app.core.learning.StoryCombineManipulation
import com.mathadventure.app.ui.theme.AdventurePalette

/**
 * QA-only preview for the Section 5 page-30 story-joining Candidate.
 * It uses the production ActivityPromptRenderer and existing manipulation board,
 * but keeps all preview state local and outside the active Pilot Pack.
 */
@Composable
internal fun StoryManipulationVerticalSliceScreen(onExit: () -> Unit) {
    var interactionDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedStoryOption by rememberSaveable { mutableStateOf("") }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }

    val prompt = remember {
        ActivityPrompt.StoryChoice(
            storyFa = "دو پرنده روی شاخه بودند و یک پرندهٔ دیگر به آن‌ها پیوست.",
            questionFa = "کدام مدل این پیوستن را نشان می‌دهد؟",
            options = listOf(
                StoryChoiceOption("combine", "گروه تازه به گروه اول می‌پیوندد", "combine"),
                StoryChoiceOption("remove", "یک پرنده از گروه دور می‌شود", "remove"),
            ),
            combineManipulation = StoryCombineManipulation(
                firstCount = 2,
                secondCount = 1,
                objectAssetId = "bead.teal",
                completionOptionId = "combine",
            ),
        )
    }

    LessonStageScaffold(
        lessonTitle = "دست‌ورزی داستان پیوستن",
        stageIndex = 1,
        stageCount = 1,
        stageTitle = "پیش‌نمایش تعاملی صفحهٔ ۳۰",
        continueLabel = "بازگشت به QA",
        canContinue = true,
        onExit = onExit,
        onContinue = onExit,
    ) {
        StageSceneIllustration(
            lessonId = "g1-combine-remove-001",
            modifier = Modifier.fillMaxWidth().height(160.dp),
            description = "دو پرنده روی شاخه و یک پرندهٔ تازه‌وارد؛ داستان پیوستن گروه‌ها",
        )

        OutlinedButton(
            onClick = { if (hintLevel < 2) hintLevel += 1 },
            enabled = selectedStoryOption != "combine" && hintLevel < 2,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else "راهنمایی بیشتر")
        }
        if (hintLevel > 0) {
            StoryManipulationNotice(
                text = if (hintLevel == 1) {
                    "به واژهٔ «پیوست» در داستان توجه کن؛ گروه دوم باید به گروه اول برسد."
                } else {
                    "هر سه مهره را به سینی مشترک منتقل کن؛ سپس گزینهٔ پیوستن را انتخاب کن."
                },
                success = false,
            )
        }

        ActivityPromptRenderer(
            prompt = prompt,
            currentTappedIds = emptyList(),
            isCurrentCorrect = selectedStoryOption == "combine",
            isInputEnabled = true,
            onTapObject = {},
            onSubmitNumber = {},
            onSubmitChoice = { selectedStoryOption = it },
            onResetCount = {},
            onUndoCount = {},
            interactionDraft = interactionDraft,
            onInteractionDraftChanged = {
                interactionDraft = it
                selectedStoryOption = ""
            },
            visualFirst = false,
        )

        when (selectedStoryOption) {
            "combine" -> StoryManipulationNotice(
                text = "آفرین؛ دو گروه را به یک گروه مشترک تبدیل کردی و پیوستن را درست تشخیص دادی.",
                success = true,
            )
            "remove" -> StoryManipulationNotice(
                text = "داستان را دوباره ببین؛ پرندهٔ تازه به گروه پیوست یا از آن دور شد؟",
                success = false,
            )
        }
    }
}

@Composable
private fun StoryManipulationNotice(text: String, success: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (success) AdventurePalette.softGreen else AdventurePalette.softOrange,
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
        )
    }
}
