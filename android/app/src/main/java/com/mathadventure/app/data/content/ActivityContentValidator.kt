package com.mathadventure.app.data.content

import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.ActivityRendererRegistry
import com.mathadventure.app.core.learning.ExpectedAnswer
import com.mathadventure.app.core.learning.NumberRelation
import com.mathadventure.app.core.learning.SkillGraph

/** Validation for the already-decoded, whitelisted content model. */
object ActivityContentValidator {
    fun validate(pack: PilotContentPack, graph: SkillGraph): List<String> {
        val errors = mutableListOf<String>()
        if (pack.packId.isBlank()) errors += "packId خالی است."
        if (pack.contentReleaseId.isBlank()) errors += "contentReleaseId خالی است."
        if (pack.lessons.isEmpty()) errors += "بسته هیچ درسی ندارد."
        if (pack.activities.isEmpty()) errors += "بسته هیچ فعالیتی ندارد."
        if (pack.grade != 1) errors += "نسخه فعلی موتور فقط محتوای پایه اول را می‌پذیرد."
        if (pack.sectionNumbers.distinct().size != pack.sectionNumbers.size) errors += "شماره بخش تکراری در بسته ثبت شده است."
        pack.sectionNumbers.filter { it !in 1..25 }.forEach { errors += "شماره بخش بسته نامعتبر است: $it" }

        val graphSkillIds = graph.skills.map { it.skillId }.toSet()
        val activityIds = pack.activities.map { it.activityId }
        if (activityIds.distinct().size != activityIds.size) errors += "شناسه فعالیت تکراری است."

        val lessonIds = pack.lessons.map { it.lessonId }
        if (lessonIds.distinct().size != lessonIds.size) errors += "شناسه درس تکراری است."
        val activityOwners = pack.lessons.flatMap { lesson -> lesson.activityIds.map { it to lesson.lessonId } }
        if (activityOwners.map { it.first }.distinct().size != activityOwners.size) {
            errors += "یک فعالیت در بیش از یک درس ثبت شده است."
        }

        pack.lessons.forEach { lesson ->
            if (lesson.lessonId.isBlank()) errors += "شناسه درس خالی است."
            if (lesson.titleFa.isBlank()) errors += "عنوان درس ${lesson.lessonId} خالی است."
            if (lesson.skillIds.isEmpty()) errors += "درس ${lesson.lessonId} مهارت ندارد."
            if (lesson.skillIds.distinct().size != lesson.skillIds.size) errors += "مهارت تکراری در درس ${lesson.lessonId} ثبت شده است."
            if (lesson.activityIds.distinct().size != lesson.activityIds.size) errors += "شناسه فعالیت تکراری در درس ${lesson.lessonId} ثبت شده است."
            if (lesson.relatedSections.distinct().size != lesson.relatedSections.size) errors += "شماره بخش تکراری در درس ${lesson.lessonId} ثبت شده است."
            lesson.relatedSections.filter { it !in pack.sectionNumbers || it !in 1..25 }.forEach {
                errors += "بخش $it در درس ${lesson.lessonId} خارج از محدوده بسته است."
            }
            lesson.skillIds.filterNot(graphSkillIds::contains).forEach {
                errors += "مهارت ناشناخته در درس ${lesson.lessonId}: $it"
            }
            if (lesson.stageMap.isNotEmpty()) {
                val expectedStages = listOf(
                    "story_context", "hands_on", "visual_representation", "language_symbol",
                    "guided_practice", "learning_transfer", "learning_evidence",
                )
                val actualStages = lesson.stageMap.map { it.stageId }
                if (actualStages != expectedStages) {
                    errors += "نقشه هفت‌مرحله‌ای درس ${lesson.lessonId} باید با ترتیب مرجع MA-02 سازگار باشد."
                }
                val stagedActivityIds = lesson.stageMap.flatMap { it.activityIds }
                if (stagedActivityIds.distinct().size != stagedActivityIds.size) {
                    errors += "هر فعالیت باید فقط به یک مرحله از درس ${lesson.lessonId} متصل باشد."
                }
                if (stagedActivityIds.toSet() != lesson.activityIds.toSet()) {
                    errors += "نقشه مراحل درس ${lesson.lessonId} باید تمام فعالیت‌های درس را دقیقاً یک‌بار پوشش دهد."
                }
                if (stagedActivityIds != lesson.activityIds) {
                    errors += "ترتیب شناسه‌های فعالیت درس ${lesson.lessonId} باید از ترتیب مراحل MA-02 پیروی کند."
                }
                if (lesson.stageMap.any { it.titleFa.isBlank() || it.objectiveFa.isBlank() || it.experienceFa.isBlank() }) {
                    errors += "عنوان، هدف و تجربهٔ همه مراحل درس ${lesson.lessonId} باید تعریف شده باشند."
                }
                if (lesson.educationalReviewStatus != "draft_requires_educator_review") {
                    errors += "وضعیت بازبینی آموزشی درس ${lesson.lessonId} باید Draft باقی بماند."
                }
                lesson.stageMap.forEach { stage ->
                    if (stage.activityIds.distinct().size != stage.activityIds.size) {
                        errors += "شناسه فعالیت تکراری در مرحله ${stage.stageId} درس ${lesson.lessonId} وجود دارد."
                    }
                    if (stage.skillIds.any { it !in lesson.skillIds }) {
                        errors += "مرحله ${stage.stageId} مهارتی خارج از نگاشت درس ${lesson.lessonId} دارد."
                    }
                    if (stage.activityIds.any { it !in lesson.activityIds }) {
                        errors += "مرحله ${stage.stageId} به فعالیتی خارج از درس ${lesson.lessonId} ارجاع می‌دهد."
                    }
                    val linkedTasks = pack.activities.filter { it.activityId in stage.activityIds }
                    if (linkedTasks.any { it.lessonId != lesson.lessonId || it.stageId != stage.stageId }) {
                        errors += "فعالیت‌های متصل به مرحله ${stage.stageId} باید متعلق به همان درس و همان Stage باشند."
                    }
                    if (stage.activityIds.isNotEmpty() && stage.skillIds.toSet() != linkedTasks.flatMap { it.skillIds }.toSet()) {
                        errors += "Skill IDهای مرحله ${stage.stageId} باید با Skill ID فعالیت‌های متصل هم‌خوان باشند."
                    }
                    if (stage.completionMode == "activity_attempt" && stage.activityIds.isEmpty()) {
                        errors += "مرحله ${stage.stageId} بدون فعالیت نمی‌تواند activity_attempt باشد."
                    }
                    if (stage.activityIds.isNotEmpty() && stage.completionMode != "activity_attempt" ||
                        stage.completionMode == "lesson_entry" && (stage.stageId != "story_context" || stage.interactionMode != "story_acknowledgement") ||
                        stage.completionMode == "evidence_summary" && (stage.stageId != "learning_evidence" || stage.interactionMode != "evidence_review")
                    ) errors += "Stage lifecycle mismatch: ${lesson.lessonId}/${stage.stageId}"
                    val allowedCompletionModes = setOf("lesson_entry", "activity_attempt", "evidence_summary", "not_available")
                    if (stage.completionMode !in allowedCompletionModes) {
                        errors += "روش تکمیل مرحله ${stage.stageId} در درس ${lesson.lessonId} شناخته‌شده نیست."
                    }
                    if (stage.interactionMode.isBlank() || stage.completionMode.isBlank() || stage.evidenceMethodFa.isBlank() || stage.runtimeStatus.isBlank()) {
                        errors += "قرارداد تعامل، تکمیل، وضعیت و شواهد مرحله ${stage.stageId} در درس ${lesson.lessonId} ناقص است."
                    }
                }
            }
            lesson.activityIds.filterNot(activityIds::contains).forEach {
                errors += "فعالیت $it در درس ${lesson.lessonId} وجود ندارد."
            }
            pack.activities.filter { it.lessonId == lesson.lessonId }.forEach { activity ->
                if (!lesson.skillIds.containsAll(activity.skillIds)) {
                    errors += "مهارت‌های فعالیت ${activity.activityId} در فهرست مهارت‌های درس ${lesson.lessonId} ثبت نشده‌اند."
                }
            }
        }

        val lessonIdsSet = lessonIds.toSet()
        pack.activities.forEach { activity ->
            if (activity.activityId.startsWith("__lesson_stage__:")) errors += "Reserved milestone ID: ${activity.activityId}"
            if (activity.activityId.isBlank()) errors += "شناسه فعالیت خالی است."
            if (activity.instructionFa.isBlank()) errors += "دستور فعالیت ${activity.activityId} خالی است."
            if (activity.correctFeedbackFa.isBlank() || activity.incorrectFeedbackFa.isBlank()) {
                errors += "بازخورد فعالیت ${activity.activityId} باید برای پاسخ درست و نادرست تعریف شود."
            }
            if (activity.hintsFa.size > 5 || activity.hintsFa.any(String::isBlank)) {
                errors += "راهنمایی‌های فعالیت ${activity.activityId} خالی یا بیش از ۵ مورد هستند."
            }
            if (activity.lessonId !in lessonIdsSet) errors += "فعالیت ${activity.activityId} به درس معتبری متصل نیست."
            val owningLesson = pack.lessons.firstOrNull { it.lessonId == activity.lessonId }
            if (owningLesson != null && activity.activityId !in owningLesson.activityIds) {
                errors += "فعالیت ${activity.activityId} در فهرست فعالیت‌های درس ${activity.lessonId} ثبت نشده است."
            }
            if (owningLesson?.stageMap?.isNotEmpty() == true && owningLesson.stageMap.none { it.stageId == activity.stageId }) {
                errors += "مرحلهٔ ${activity.stageId} در نقشه درس ${activity.lessonId} تعریف نشده است."
            }
            if (activity.componentIds.any(String::isBlank)) errors += "شناسه کامپوننت خالی در فعالیت ${activity.activityId} وجود دارد."
            if (activity.sourceTracePages.any { it !in 1..35 }) errors += "صفحهٔ منبع فعالیت ${activity.activityId} باید در محدوده ۱ تا ۳۵ باشد."
            if (activity.skillIds.distinct().size != activity.skillIds.size) errors += "مهارت تکراری در فعالیت ${activity.activityId} ثبت شده است."
            if (activity.relatedSections.any { it !in pack.sectionNumbers }) {
                errors += "فعالیت ${activity.activityId} به بخشی خارج از محدوده بسته اشاره می‌کند."
            }
            if (activity.activityVersion <= 0) errors += "نسخه فعالیت ${activity.activityId} نامعتبر است."
            if (activity.skillIds.isEmpty()) errors += "فعالیت ${activity.activityId} مهارت ندارد."
            activity.skillIds.filterNot(graphSkillIds::contains).forEach {
                errors += "مهارت ناشناخته در فعالیت ${activity.activityId}: $it"
            }
            activity.relatedSections.filter { it !in 1..25 }.forEach {
                errors += "شماره بخش نامعتبر در ${activity.activityId}: $it"
            }
            val rendererId = rendererId(activity.prompt)
            val renderer = ActivityRendererRegistry.find(rendererId)
            if (renderer == null) {
                errors += "Renderer پشتیبانی‌نشده در ${activity.activityId}: $rendererId"
            } else {
                if (activity.responseMode !in renderer.supportedResponseModes) {
                    errors += "روش پاسخ ${activity.responseMode} برای $rendererId مجاز نیست."
                }
                val answerType = answerType(activity.expectedAnswer)
                if (answerType !in renderer.expectedAnswerTypes) {
                    errors += "نوع پاسخ $answerType با Renderer $rendererId سازگار نیست."
                }
            }
            ActivityPromptStructureValidator.validate(activity.activityId, activity.prompt).forEach(errors::add)
            ActivityAnswerOptionsValidator.validate(activity.activityId, activity.prompt, activity.expectedAnswer).forEach(errors::add)
        }
        return errors
    }


    

    private fun rendererId(prompt: ActivityPrompt): String = when (prompt) {
        is ActivityPrompt.TraceNumber -> "trace_number"
        is ActivityPrompt.CountSequence, is ActivityPrompt.CountTotal -> "count_objects"
        is ActivityPrompt.MakeQuantity -> "make_quantity"
        is ActivityPrompt.NumberBonds -> "number_bonds"
        is ActivityPrompt.GridPatternContinue -> "grid_pattern_continue"
        is ActivityPrompt.ContinuePattern -> "continue_pattern"
        is ActivityPrompt.CompareSets -> prompt.interactionKind
        is ActivityPrompt.CompareLengths -> "compare_lengths"
        is ActivityPrompt.SortLengths -> "sort_lengths"
        is ActivityPrompt.MeasureLength -> "measure_length"
        is ActivityPrompt.NumberNeighbor -> "number_neighbor"
        is ActivityPrompt.CombineGroups -> "combine_groups"
        is ActivityPrompt.WereWentRemained -> "were_went_remained"
        is ActivityPrompt.RemoveObjects -> "remove_objects"
        is ActivityPrompt.DataGrid -> "data_grid"
        is ActivityPrompt.NumberGridComplete -> "number_grid_complete"
        is ActivityPrompt.NumberColumns -> "number_columns"
        is ActivityPrompt.ShapeQuestion -> "shape_question"
        is ActivityPrompt.SymmetryComplete -> "symmetry_complete"
        is ActivityPrompt.StoryChoice -> "story_choice"
        is ActivityPrompt.CategorySort -> prompt.interactionKind
    }

    private fun answerType(answer: ExpectedAnswer): String = when (answer) {
        is ExpectedAnswer.NumberTrace -> "number_trace"
        is ExpectedAnswer.UniqueIds -> "unique_selection"
        is ExpectedAnswer.QuantitySelection -> "quantity_selection"
        is ExpectedAnswer.OrderedIds -> "ordered_sequence"
        is ExpectedAnswer.NumericValue -> "numeric_value"
        is ExpectedAnswer.ExactChoice -> "exact_choice"
        is ExpectedAnswer.CategoryAssignments -> "category_assignments"
    }

    

    

    
}
