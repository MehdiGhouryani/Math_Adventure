package com.mathadventure.app.data.content

import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.SkillGraph
import com.mathadventure.app.core.learning.SkillGraphAnalysis

/** Platform-independent content models so validators and tests do not depend on Android APIs. */
data class LessonContent(
    val lessonId: String,
    val titleFa: String,
    val objectiveFa: String,
    val skillIds: List<String>,
    val relatedSections: List<Int>,
    val activityIds: List<String>,
    val storyFa: String = "",
    val stageMap: List<LessonStageContent> = emptyList(),
    val educationalReviewStatus: String = "draft_requires_educator_review",
    val sourcePrintedPages: List<Int> = emptyList(),
)

data class LessonStageContent(
    val stageId: String,
    val titleFa: String,
    val objectiveFa: String,
    val experienceFa: String,
    val componentIds: List<String>,
    val activityIds: List<String> = emptyList(),
    val skillIds: List<String> = emptyList(),
    val interactionMode: String = "content_only",
    val completionMode: String = "unscored_guidance",
    val evidenceMethodFa: String = "این مرحله به‌تنهایی شاهد تسلط نیست.",
    val runtimeStatus: String = "partially_implemented",
    val hookTitleFa: String = "",
    val narrativeFa: String = "",
    val childPromptFa: String = "",
    val hintFa: String = "",
    val successFeedbackFa: String = "",
    val gentleCorrectionFa: String = "",
    val misconceptionFa: String = "",
    val pedagogyNoteFa: String = "",
    val evidencePlanFa: String = "",
    val interactionPlanFa: String = "",
    val audioScriptFa: String = "",
    val accessibilityFa: String = "",
    val contentReadiness: String = "content_draft_requires_review",
    val educationalReviewStatus: String = "draft_requires_educator_review",
    val audioAssetId: String? = null,
)

data class PilotContentPack(
    val packId: String,
    val contentReleaseId: String,
    val schemaVersion: String,
    val curriculumVersionId: String,
    val grade: Int,
    val status: String,
    val sectionNumbers: List<Int>,
    val titleFa: String,
    val lessons: List<LessonContent>,
    val activities: List<ActivityTask>,
    val skillGraph: SkillGraph,
    val skillGraphAnalysis: SkillGraphAnalysis,
)
