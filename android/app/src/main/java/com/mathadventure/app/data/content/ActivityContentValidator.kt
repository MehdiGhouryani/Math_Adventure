package com.mathadventure.app.data.content

import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.ActivityRendererRegistry
import com.mathadventure.app.core.learning.ActivityPromptVisualContract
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
            validatePrompt(activity.activityId, activity.prompt).forEach(errors::add)
            validateAnswerOptions(activity.activityId, activity.prompt, activity.expectedAnswer).forEach(errors::add)
        }
        return errors
    }


    private fun validateAnswerOptions(
        activityId: String,
        prompt: ActivityPrompt,
        expected: ExpectedAnswer,
    ): List<String> {
        val errors = mutableListOf<String>()
        when (prompt) {
            is ActivityPrompt.CountSequence -> {
                if (expected !is ExpectedAnswer.UniqueIds || expected.values != prompt.objectIds.toSet()) {
                    errors += "پاسخ شمارش فعالیت $activityId باید شامل همه شناسه‌های شیء، دقیقاً یک‌بار و بدون وابستگی به ترتیب لمس باشد."
                }
            }
            is ActivityPrompt.CountTotal -> {
                if (expected !is ExpectedAnswer.NumericValue || expected.acceptedValues != setOf(prompt.objectCount)) {
                    errors += "پاسخ تعداد کل در فعالیت $activityId باید دقیقاً ${prompt.objectCount} باشد."
                }
                if (expected is ExpectedAnswer.NumericValue && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                    errors += "همه پاسخ‌های پذیرفته‌شده فعالیت $activityId باید در گزینه‌ها باشند."
                }
            }
            is ActivityPrompt.NumberNeighbor -> {
                val correct = if (prompt.relation == NumberRelation.BEFORE) prompt.shownNumber - 1 else prompt.shownNumber + 1
                if (correct !in 0..20) errors += "پاسخ همسایه عدد در فعالیت $activityId خارج از محدوده ۰ تا ۲۰ است."
                if (expected !is ExpectedAnswer.NumericValue || expected.acceptedValues != setOf(correct)) {
                    errors += "پاسخ همسایه عدد در فعالیت $activityId باید ${correct} باشد."
                }
                if (expected is ExpectedAnswer.NumericValue && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                    errors += "پاسخ مورد انتظار فعالیت $activityId در گزینه‌ها وجود ندارد."
                }
            }
            is ActivityPrompt.CombineGroups -> {
                val correct = prompt.firstCount + prompt.secondCount
                if (expected !is ExpectedAnswer.NumericValue || expected.acceptedValues != setOf(correct)) {
                    errors += "پاسخ ترکیب گروه‌ها در فعالیت $activityId باید ${correct} باشد."
                }
                if (expected is ExpectedAnswer.NumericValue && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                    errors += "پاسخ مورد انتظار فعالیت $activityId در گزینه‌ها وجود ندارد."
                }
            }
            is ActivityPrompt.RemoveObjects -> {
                val correct = prompt.totalCount - prompt.removedCount
                if (expected !is ExpectedAnswer.NumericValue || expected.acceptedValues != setOf(correct)) {
                    errors += "پاسخ باقی‌مانده در فعالیت $activityId باید ${correct} باشد."
                }
                if (expected is ExpectedAnswer.NumericValue && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                    errors += "پاسخ مورد انتظار فعالیت $activityId در گزینه‌ها وجود ندارد."
                }
            }
            is ActivityPrompt.CompareSets -> {
                val correct = when {
                    prompt.leftCount > prompt.rightCount -> "left_more"
                    prompt.rightCount > prompt.leftCount -> "right_more"
                    else -> "equal"
                }
                if (expected !is ExpectedAnswer.ExactChoice || expected.acceptedValues != setOf(correct)) {
                    errors += "پاسخ مقایسه مجموعه‌ها در فعالیت $activityId با تعداد دو گروه سازگار نیست."
                }
                if (expected is ExpectedAnswer.ExactChoice && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                    errors += "پاسخ مورد انتظار فعالیت $activityId در گزینه‌ها وجود ندارد."
                }
            }
            is ActivityPrompt.DataGrid -> {
                val target = prompt.categories.firstOrNull { it.categoryId == prompt.targetCategoryId }
                if (target == null) {
                    errors += "دسته هدف در جدول داده فعالیت $activityId پیدا نشد."
                } else if (expected !is ExpectedAnswer.NumericValue || expected.acceptedValues != setOf(target.count)) {
                    errors += "پاسخ جدول داده فعالیت $activityId با تعداد دسته هدف سازگار نیست."
                }
                if (expected is ExpectedAnswer.NumericValue && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                    errors += "پاسخ فعالیت $activityId در گزینه‌های جدول داده وجود ندارد."
                }
            }
            is ActivityPrompt.ShapeQuestion -> {
                val expectedValue = when (prompt.questionMode) {
                    "identify" -> prompt.shapeId
                    "sides" -> shapeSideCount(prompt.shapeId)?.toString()
                    "corners" -> shapeCornerCount(prompt.shapeId)?.toString()
                    else -> null
                }
                if (expectedValue == null || expected !is ExpectedAnswer.ExactChoice || expected.acceptedValues != setOf(expectedValue)) {
                    errors += "پاسخ شکل در فعالیت $activityId با نوع سؤال سازگار نیست."
                }
                if (expected is ExpectedAnswer.ExactChoice && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                    errors += "پاسخ شکل فعالیت $activityId در گزینه‌ها وجود ندارد."
                }
            }
            is ActivityPrompt.StoryChoice -> {
                if (expected !is ExpectedAnswer.ExactChoice || expected.acceptedValues.size != 1 ||
                    !prompt.options.map { it.optionId }.containsAll(expected.acceptedValues)
                ) {
                    errors += "پاسخ روایت فعالیت $activityId باید یکی از گزینه‌های تعریف‌شده باشد."
                }
            }
            is ActivityPrompt.CategorySort -> {
                if (prompt.items.isEmpty()) {
                    if (expected !is ExpectedAnswer.ExactChoice || expected.acceptedValues.size != 1 ||
                        !prompt.categories.map { it.categoryId }.containsAll(expected.acceptedValues)
                    ) errors += "پاسخ دسته‌بندی تک‌شیئی فعالیت $activityId باید یکی از دسته‌های موجود باشد."
                } else {
                    val itemIds = prompt.items.map { it.itemId }
                    val categoryIds = prompt.categories.map { it.categoryId }.toSet()
                    if (itemIds.size !in 2..12 || itemIds.distinct().size != itemIds.size) errors += "اشیای دسته‌بندی $activityId باید بین ۲ تا ۱۲ شناسه یکتا داشته باشند."
                    if (prompt.items.any { it.itemId.isBlank() || it.itemLabelFa.isBlank() || it.expectedCategoryId !in categoryIds || it.itemAssetId !in setOf("bead.teal", "leaf.token", "token.default") }) {
                        errors += "نگاشت شیء به دسته در $activityId نامعتبر است."
                    }
                    val expectedMap = prompt.items.associate { it.itemId to it.expectedCategoryId }
                    if (expected !is ExpectedAnswer.CategoryAssignments || expected.acceptedAssignments != expectedMap) {
                        errors += "پاسخ دسته‌بندی $activityId با نگاشت اشیای محتوا هم‌خوان نیست."
                    }
                }
            }
            is ActivityPrompt.ContinuePattern -> {
                if (expected !is ExpectedAnswer.ExactChoice || expected.acceptedValues.isEmpty()) {
                    errors += "پاسخ مورد انتظار فعالیت $activityId برای الگو نامعتبر است."
                } else if (!prompt.answerOptions.containsAll(expected.acceptedValues)) {
                    errors += "همه پاسخ‌های پذیرفته‌شده فعالیت $activityId باید در گزینه‌های الگو باشند."
                }
                if (prompt.answerLabels.isNotEmpty()) {
                    if (prompt.answerLabels.keys.any { it !in prompt.answerOptions } ||
                        prompt.answerLabels.values.any(String::isBlank)
                    ) {
                        errors += "برچسب‌های توصیفی الگوی $activityId باید به گزینه‌های موجود و متن غیرخالی متصل باشند."
                    }
                    if (expected !is ExpectedAnswer.ExactChoice || !prompt.answerLabels.keys.containsAll(expected.acceptedValues)) {
                        errors += "پاسخ توصیفی الگوی $activityId باید شناسهٔ یک گزینهٔ دارای برچسب باشد."
                    }
                } else if (prompt.repeatingUnit.isNotEmpty() && prompt.repeatingUnit.size in 1..4 &&
                    prompt.sequence.take(prompt.repeatingUnit.size) == prompt.repeatingUnit
                ) {
                    val nextExpected = prompt.repeatingUnit[prompt.sequence.size % prompt.repeatingUnit.size]
                    if (expected !is ExpectedAnswer.ExactChoice || expected.acceptedValues != setOf(nextExpected)) {
                        errors += "پاسخ ادامه الگوی $activityId با واحد تکرار سازگار نیست."
                    }
                }
            }
        }
        return errors
    }

    private fun rendererId(prompt: ActivityPrompt): String = when (prompt) {
        is ActivityPrompt.CountSequence, is ActivityPrompt.CountTotal -> "count_objects"
        is ActivityPrompt.ContinuePattern -> "continue_pattern"
        is ActivityPrompt.CompareSets -> "compare_sets"
        is ActivityPrompt.NumberNeighbor -> "number_neighbor"
        is ActivityPrompt.CombineGroups -> "combine_groups"
        is ActivityPrompt.RemoveObjects -> "remove_objects"
        is ActivityPrompt.DataGrid -> "data_grid"
        is ActivityPrompt.ShapeQuestion -> "shape_question"
        is ActivityPrompt.StoryChoice -> "story_choice"
        is ActivityPrompt.CategorySort -> "category_sort"
    }

    private fun answerType(answer: ExpectedAnswer): String = when (answer) {
        is ExpectedAnswer.UniqueIds -> "unique_selection"
        is ExpectedAnswer.OrderedIds -> "ordered_sequence"
        is ExpectedAnswer.NumericValue -> "numeric_value"
        is ExpectedAnswer.ExactChoice -> "exact_choice"
        is ExpectedAnswer.CategoryAssignments -> "category_assignments"
    }

    private fun validatePrompt(activityId: String, prompt: ActivityPrompt): List<String> {
        val errors = mutableListOf<String>()
        when (prompt) {
            is ActivityPrompt.CountSequence -> {
                if (prompt.objectIds.isEmpty() || prompt.objectIds.size > 10) errors += "تعداد اشیای $activityId باید بین ۱ تا ۱۰ باشد."
                if (prompt.objectIds.any(String::isBlank)) errors += "شناسه خالی در اشیای $activityId وجود دارد."
                if (prompt.objectIds.distinct().size != prompt.objectIds.size) errors += "شناسه اشیای $activityId تکراری است."
                if (prompt.objectAssetId !in ActivityPromptVisualContract.objectAssetIds) errors += "دارایی شیء ${prompt.objectAssetId} برای $activityId پشتیبانی نمی‌شود."
                if (prompt.layoutVariant !in ActivityPromptVisualContract.countSequenceLayouts) errors += "چیدمان ${prompt.layoutVariant} برای شمارش ترتیبی $activityId پشتیبانی نمی‌شود."
                if (prompt.layoutVariant == "shape-grid-square" && prompt.objectAssetId != "grid.point") errors += "چیدمان ساخت شکل در $activityId باید از دارایی grid.point استفاده کند."
                if (prompt.objectAssetId == "grid.point" && prompt.layoutVariant != "shape-grid-square") errors += "دارایی grid.point فقط برای چیدمان ساخت شکل مجاز است."
            }
            is ActivityPrompt.CountTotal -> {
                if (prompt.objectCount !in 0..20) errors += "تعداد اشیای $activityId خارج از محدوده Pilot است."
                if (prompt.objectAssetId !in ActivityPromptVisualContract.objectAssetIds - "grid.point") errors += "دارایی شیء ${prompt.objectAssetId} برای $activityId پشتیبانی نمی‌شود."
                if (prompt.layoutVariant !in ActivityPromptVisualContract.countTotalLayouts) errors += "چیدمان ${prompt.layoutVariant} برای شمارش تعداد کل $activityId پشتیبانی نمی‌شود."
                if (prompt.layoutVariant == "new-layout" && prompt.objectCount != 5) errors += "چیدمان new-layout فعلاً فقط برای مجموعه پنج‌تایی پشتیبانی می‌شود."
                if (prompt.layoutVariant == "five-frame" && prompt.objectCount !in 0..5) errors += "قاب پنج‌خانه‌ای فقط برای ۰ تا ۵ شیء پشتیبانی می‌شود."
                if (prompt.questionMode !in setOf("count_total", "symbol_match")) errors += "شیوه پرسش ${prompt.questionMode} برای $activityId پشتیبانی نمی‌شود."
                if (prompt.answerOptions.size !in 2..6 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any { it !in 0..20 }) {
                    errors += "گزینه‌های عددی $activityId باید ۲ تا ۶ عدد یکتای بین ۰ تا ۲۰ باشند."
                }
            }
            is ActivityPrompt.ContinuePattern -> {
                if (prompt.sequence.size !in 2..8 || prompt.sequence.any(String::isBlank)) errors += "تعداد/مقدار شکل‌های الگوی $activityId نامعتبر است."
                if (prompt.answerOptions.size !in 2..6 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any(String::isBlank)) {
                    errors += "گزینه‌های الگوی $activityId باید ۲ تا ۶ مقدار یکتا و غیرخالی باشند."
                }
                if (prompt.repeatingUnit.isNotEmpty()) {
                    if (prompt.repeatingUnit.size !in 1..4 || prompt.sequence.take(prompt.repeatingUnit.size) != prompt.repeatingUnit) {
                        errors += "واحد تکرار فعالیت $activityId با ابتدای الگو سازگار نیست."
                    }
                }
            }
            is ActivityPrompt.CompareSets -> {
                if (prompt.objectAssetId !in ActivityPromptVisualContract.objectAssetIds) errors += "دارایی شیء ${prompt.objectAssetId} برای $activityId پشتیبانی نمی‌شود."
                if (prompt.leftCount !in 0..20 || prompt.rightCount !in 0..20) errors += "اندازه مجموعه‌های $activityId نامعتبر است."
                if (prompt.answerOptions.size !in 2..3 || prompt.answerOptions.toSet().size != prompt.answerOptions.size) errors += "گزینه‌های مقایسه $activityId باید ۲ یا ۳ مورد یکتا باشند."
                if (!prompt.answerOptions.all { it in setOf("left_more", "right_more", "equal") }) errors += "گزینه مقایسه ناشناخته در $activityId."
            }
            is ActivityPrompt.NumberNeighbor -> {
                if (prompt.shownNumber !in 1..20) errors += "عدد مبنا در $activityId خارج از محدوده Pilot یعنی ۱ تا ۲۰ است."
                if (prompt.answerOptions.size !in 2..6 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any { it !in 0..20 }) errors += "گزینه‌های عددی $activityId نامعتبرند."
            }
            is ActivityPrompt.CombineGroups -> {
                if (prompt.objectAssetId !in ActivityPromptVisualContract.objectAssetIds) errors += "دارایی شیء ${prompt.objectAssetId} برای $activityId پشتیبانی نمی‌شود."
                if (prompt.firstCount !in 0..20 || prompt.secondCount !in 0..20 || prompt.firstCount + prompt.secondCount > 20) errors += "اندازه گروه‌های $activityId نامعتبر است."
                if (prompt.answerOptions.size !in 2..6 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any { it !in 0..20 }) errors += "گزینه‌های جمع $activityId نامعتبرند."
            }
            is ActivityPrompt.RemoveObjects -> {
                if (prompt.objectAssetId !in ActivityPromptVisualContract.objectAssetIds - "grid.point") errors += "دارایی شیء ${prompt.objectAssetId} برای $activityId پشتیبانی نمی‌شود."
                if (prompt.totalCount !in 0..20 || prompt.removedCount !in 0..prompt.totalCount) errors += "مقادیر تفریق $activityId نامعتبرند."
                if (prompt.answerOptions.size !in 2..6 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any { it !in 0..20 }) errors += "گزینه‌های تفریق $activityId نامعتبرند."
            }
            is ActivityPrompt.DataGrid -> {
                if (prompt.categories.size !in 2..5) errors += "جدول داده $activityId باید ۲ تا ۵ دسته داشته باشد."
                if (prompt.categories.map { it.categoryId }.distinct().size != prompt.categories.size) errors += "شناسه دسته‌های جدول $activityId تکراری است."
                if (prompt.categories.any { it.categoryId.isBlank() || it.labelFa.isBlank() || it.count !in 0..5 }) errors += "مقادیر دسته‌های جدول $activityId نامعتبرند."
                if (prompt.categories.none { it.categoryId == prompt.targetCategoryId }) errors += "دسته هدف جدول $activityId وجود ندارد."
                if (prompt.questionFa.isBlank()) errors += "پرسش جدول $activityId خالی است."
                if (prompt.visualMode !in setOf("tally", "grid")) errors += "روش نمایش جدول $activityId پشتیبانی نمی‌شود."
                if (prompt.answerOptions.size !in 2..6 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any { it !in 0..5 }) errors += "گزینه‌های جدول $activityId نامعتبرند."
            }
            is ActivityPrompt.ShapeQuestion -> {
                if (prompt.shapeId !in setOf("circle", "triangle", "square", "rectangle")) errors += "شناسه شکل ${prompt.shapeId} در $activityId پشتیبانی نمی‌شود."
                if (prompt.questionMode !in setOf("identify", "sides", "corners")) errors += "نوع پرسش شکل $activityId نامعتبر است."
                if (prompt.answerOptions.size !in 2..4 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any(String::isBlank)) errors += "گزینه‌های پرسش شکل $activityId نامعتبرند."
            }
            is ActivityPrompt.StoryChoice -> {
                if (prompt.storyFa.isBlank() || prompt.questionFa.isBlank()) errors += "متن داستان یا پرسش $activityId خالی است."
                if (prompt.options.size !in 2..3 || prompt.options.map { it.optionId }.distinct().size != prompt.options.size) errors += "گزینه‌های داستان $activityId نامعتبرند."
                if (prompt.options.any {
                    it.optionId.isBlank() || it.labelFa.isBlank() ||
                        it.visualType !in setOf("combine", "remove", "compare", "equal", "not_equal", "greater_than", "less_than")
                }) errors += "جزئیات گزینه‌های داستان $activityId نامعتبرند."
            }
            is ActivityPrompt.CategorySort -> {
                if (prompt.itemAssetId !in setOf("bead.teal", "leaf.token", "token.default") || prompt.itemLabelFa.isBlank()) errors += "شیء هدف دسته‌بندی $activityId نامعتبر است."
                if (prompt.questionFa.isBlank()) errors += "پرسش دسته‌بندی $activityId خالی است."
                if (prompt.categories.size !in 2..4 || prompt.categories.map { it.categoryId }.distinct().size != prompt.categories.size) errors += "دسته‌های $activityId باید ۲ تا ۴ شناسه یکتا داشته باشند."
                if (prompt.categories.any { it.categoryId.isBlank() || it.labelFa.isBlank() }) errors += "برچسب دسته‌های $activityId نامعتبر است."
                if (prompt.items.map { it.itemId }.distinct().size != prompt.items.size) errors += "شناسه اشیای دسته‌بندی $activityId باید یکتا باشد."
            }
        }
        return errors
    }

    private fun shapeSideCount(shapeId: String): Int? = when (shapeId) {
        "triangle" -> 3
        "square", "rectangle" -> 4
        "circle" -> 0
        else -> null
    }

    private fun shapeCornerCount(shapeId: String): Int? = when (shapeId) {
        "triangle" -> 3
        "square", "rectangle" -> 4
        "circle" -> 0
        else -> null
    }
}
