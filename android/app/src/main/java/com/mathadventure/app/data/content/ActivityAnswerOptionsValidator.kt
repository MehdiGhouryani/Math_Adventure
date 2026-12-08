package com.mathadventure.app.data.content

import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.ExpectedAnswer
import com.mathadventure.app.core.learning.NumberRelation
import com.mathadventure.app.core.learning.expectedMirrorCellIds

/** Domain rules that tie each authored expected answer to the semantics of its prompt. */
internal object ActivityAnswerOptionsValidator {
    fun validate(
            activityId: String,
            prompt: ActivityPrompt,
            expected: ExpectedAnswer,
        ): List<String> {
            val errors = mutableListOf<String>()
            when (prompt) {
                is ActivityPrompt.TraceNumber -> {
                    if (expected !is ExpectedAnswer.NumberTrace || expected.targetNumber != prompt.number) {
                        errors += "پاسخ ردگیری $activityId باید با رقم هدف ${prompt.number} برابر باشد."
                    }
                }
                is ActivityPrompt.CountSequence -> {
                    if (expected !is ExpectedAnswer.UniqueIds || expected.values != prompt.objectIds.toSet()) {
                        errors += "پاسخ شمارش فعالیت $activityId باید شامل همه شناسه‌های شیء، دقیقاً یک‌بار و بدون وابستگی به ترتیب لمس باشد."
                    }
                }
                is ActivityPrompt.MakeQuantity -> {
                    val answer = expected as? ExpectedAnswer.QuantitySelection
                    if (answer == null || answer.count != prompt.targetCount) {
                        errors += "پاسخ ساخت تعداد فعالیت $activityId باید برابر تعداد هدف " + prompt.targetCount + " باشد."
                    }
                    if (prompt.objectIds.isEmpty() || prompt.objectIds.distinct().size != prompt.objectIds.size ||
                        prompt.targetCount !in 1..prompt.objectIds.size
                    ) errors += "مجموعه اشیای ساخت تعداد فعالیت $activityId نامعتبر است."
                }
                is ActivityPrompt.CountTotal -> {
                    if (expected !is ExpectedAnswer.NumericValue || expected.acceptedValues != setOf(prompt.objectCount)) {
                        errors += "پاسخ تعداد کل در فعالیت $activityId باید دقیقاً ${prompt.objectCount} باشد."
                    }
                    if (expected is ExpectedAnswer.NumericValue && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                        errors += "همه پاسخ‌های پذیرفته‌شده فعالیت $activityId باید در گزینه‌ها باشند."
                    }
                }
                is ActivityPrompt.CompareLengths -> {
                    val correct = when {
                        prompt.leftLengthUnits > prompt.rightLengthUnits -> "left_longer"
                        prompt.rightLengthUnits > prompt.leftLengthUnits -> "right_longer"
                        else -> "equal"
                    }
                    if (expected !is ExpectedAnswer.ExactChoice || expected.acceptedValues != setOf(correct)) {
                        errors += "پاسخ مقایسه طول در فعالیت $activityId با واحدهای دیداری سازگار نیست."
                    }
                    if (expected is ExpectedAnswer.ExactChoice && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                        errors += "پاسخ مورد انتظار فعالیت $activityId در گزینه‌های مقایسه طول وجود ندارد."
                    }
                }
                is ActivityPrompt.SortLengths -> {
                    val correctOrder = prompt.items.sortedBy { it.lengthUnits }.map { it.itemId }
                    if (expected !is ExpectedAnswer.OrderedIds || expected.values != correctOrder) {
                        errors += "پاسخ مرتب‌سازی $activityId باید شناسه اشیا را از کوتاه‌ترین به بلندترین مرتب کند."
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
                is ActivityPrompt.WereWentRemained -> {
                    val orderedStory = "${prompt.totalCount}|${prompt.wentCount}|${prompt.remainedCount}"
                    if (expected !is ExpectedAnswer.ExactChoice || expected.acceptedValues != setOf(orderedStory)) {
                        errors += "پاسخ سه‌قاب $activityId باید به ترتیب «بودند، رفتند، ماندند» باشد."
                    }
                    if (expected is ExpectedAnswer.ExactChoice) {
                        val values = expected.acceptedValues.flatMap { it.split("|").mapNotNull(String::toIntOrNull) }
                        if (values.size != 3 || values.any { it !in prompt.numberOptions }) {
                            errors += "هر سه مقدار قصهٔ $activityId باید در گزینه‌های عددی موجود باشند."
                        }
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
                    if (prompt.interactionKind !in setOf("compare_sets", "match_one_to_one")) {
                        errors += "نوع تعامل مقایسه فعالیت $activityId پشتیبانی نمی‌شود."
                    }
                    val correct = if (prompt.interactionKind == "equality_symbol") {
                        if (prompt.leftCount == prompt.rightCount) "equal" else "different"
                    } else when {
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
                is ActivityPrompt.NumberGridComplete -> {
                    if (prompt.cells.size == 81 && prompt.targetCellIndex in 0..80) {
                        val row = prompt.targetCellIndex / 9
                        val column = prompt.targetCellIndex % 9
                        val rowValues = prompt.cells.slice(row * 9 until row * 9 + 9).filter { it != 0 }.toSet()
                        val columnValues = (0 until 9).map { r -> prompt.cells[r * 9 + column] }.filter { it != 0 }.toSet()
                        val boxValues = (0 until 3).flatMap { rowOffset ->
                            (0 until 3).map { colOffset ->
                                prompt.cells[((row / 3) * 3 + rowOffset) * 9 + (column / 3) * 3 + colOffset]
                            }
                        }.filter { it != 0 }.toSet()
                        val candidates = (1..9).toSet() - rowValues - columnValues - boxValues
                        val correct = candidates.singleOrNull()
                        if (correct == null || expected !is ExpectedAnswer.NumericValue || expected.acceptedValues != setOf(correct)) {
                            errors += "پاسخ جدول ۹×۹ در $activityId باید تنها عدد مجاز در ردیف، ستون و مربع ۳×۳ خانهٔ هدف باشد."
                        }
                        if (expected is ExpectedAnswer.NumericValue && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                            errors += "پاسخ خانهٔ هدف در گزینه‌های جدول ۹×۹ $activityId وجود ندارد."
                        }
                    } else {
                        errors += "جدول ۹×۹ $activityId برای بررسی پاسخ کامل نیست."
                    }
                }
                is ActivityPrompt.NumberColumns -> {
                    val correct = prompt.columns.maxOfOrNull { it.value }
                    if (correct == null || expected !is ExpectedAnswer.NumericValue || expected.acceptedValues != setOf(correct)) {
                        errors += "پاسخ ستون عددی $activityId باید مقدار بلندترین ستون باشد."
                    }
                    if (expected is ExpectedAnswer.NumericValue && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                        errors += "پاسخ بلندترین ستون در گزینه‌های $activityId وجود ندارد."
                    }
                }
                is ActivityPrompt.MeasureLength -> {
                    if (expected !is ExpectedAnswer.NumericValue || expected.acceptedValues != setOf(prompt.measuredUnits)) {
                        errors += "پاسخ اندازه‌گیری $activityId باید برابر تعداد واحدهای هم‌اندازهٔ چیده‌شده باشد."
                    }
                    if (expected is ExpectedAnswer.NumericValue && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                        errors += "تعداد واحد صحیح در گزینه‌های اندازه‌گیری $activityId وجود ندارد."
                    }
                }
                is ActivityPrompt.DataGrid -> {
                    val expectedCount = if (prompt.visualMode in setOf("combined_tally", "combined_tally_model", "combined_tally_equation")) {
                        prompt.categories.sumOf { it.count }
                    } else {
                        prompt.categories.firstOrNull { it.categoryId == prompt.targetCategoryId }?.count
                    }
                    if (expectedCount == null) {
                        errors += "دسته هدف در جدول داده فعالیت $activityId پیدا نشد."
                    } else if (expected !is ExpectedAnswer.NumericValue || expected.acceptedValues != setOf(expectedCount)) {
                        errors += "پاسخ جدول داده فعالیت $activityId با تعداد مورد انتظار سازگار نیست."
                    }
                    if (expected is ExpectedAnswer.NumericValue && !prompt.answerOptions.containsAll(expected.acceptedValues)) {
                        errors += "پاسخ فعالیت $activityId در گزینه‌های جدول داده وجود ندارد."
                    }
                }
                is ActivityPrompt.SymmetryComplete -> {
                    val mirrorCells = prompt.expectedMirrorCellIds()
                    if (expected !is ExpectedAnswer.UniqueIds || expected.values != mirrorCells) {
                        errors += "پاسخ تقارن $activityId باید دقیقاً شامل خانه‌های بازتاب‌یافتهٔ نیمهٔ داده‌شده باشد."
                    }
                }
                is ActivityPrompt.ShapeQuestion -> {
                    val expectedValue = when (prompt.questionMode) {
                        "identify" -> prompt.shapeId
                        "sides" -> shapeSideCount(prompt.shapeId)?.toString()
                        "corners" -> shapeCornerCount(prompt.shapeId)?.toString()
                        "rods" -> shapeRodCount(prompt.shapeId)?.toString()
                        "edges" -> shapeEdgeCount(prompt.shapeId)?.toString()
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
                    prompt.combineManipulation?.let { model ->
                        if (expected !is ExpectedAnswer.ExactChoice ||
                            expected.acceptedValues != setOf(model.completionOptionId)
                        ) {
                            errors += "پاسخ روایت فعالیت $activityId باید با گزینهٔ مدل دست‌ورزی‌شدهٔ ترکیب برابر باشد."
                        }
                    }
                }
                is ActivityPrompt.CategorySort -> {
                    if (prompt.interactionKind !in setOf("category_sort", "shape_classify")) {
                        errors += "نوع تعامل دسته‌بندی فعالیت $activityId پشتیبانی نمی‌شود."
                    }
                    if (prompt.interactionKind == "shape_classify" &&
                        (prompt.items.isEmpty() || prompt.items.any { it.glyphFa.isBlank() })
                    ) errors += "همه شکل‌های فعالیت $activityId باید نماد دیداری داشته باشند."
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
                is ActivityPrompt.NumberBonds -> {
                    val expectedPairs = (0..prompt.targetNumber).joinToString("|") { left ->
                        "$left:${prompt.targetNumber - left}"
                    }
                    if (expected !is ExpectedAnswer.ExactChoice || expected.acceptedValues != setOf(expectedPairs)) {
                        errors += "پاسخ ترکیب‌های عددی $activityId باید همهٔ جفت‌ها را از صفر تا عدد هدف و به ترتیب شامل شود."
                    }
                }
                is ActivityPrompt.GridPatternContinue -> {
                    val unit = prompt.repeatingUnit
                    val expectedRows = if (unit.size == 6 && prompt.targetColumnCount in 1..6) {
                        List(prompt.targetColumnCount) { offset ->
                            unit[(prompt.givenRows.size + offset) % unit.size]
                        }.joinToString(",")
                    } else null
                    if (expectedRows == null || expected !is ExpectedAnswer.ExactChoice ||
                        expected.acceptedValues != setOf(expectedRows)
                    ) {
                        errors += "پاسخ ادامهٔ نوار شطرنجی $activityId باید دقیقاً ترتیب خانه‌های تکرارشونده را حفظ کند."
                    }
                }
                is ActivityPrompt.ContinuePattern -> {
                    if (expected !is ExpectedAnswer.ExactChoice || expected.acceptedValues.isEmpty()) {
                        errors += "پاسخ مورد انتظار فعالیت $activityId برای الگو نامعتبر است."
                    } else if (!prompt.answerOptions.containsAll(expected.acceptedValues)) {
                        errors += "همه پاسخ‌های پذیرفته‌شده فعالیت $activityId باید در گزینه‌های الگو باشند."
                    }
                    val unit = prompt.repeatingUnit
                    // Older authored prompts may not declare a repeating unit. Preserve
                    // compatibility for those records; enforce whole-sequence consistency
                    // whenever the author explicitly supplies the unit.
                    if (prompt.constructionLength != null) {
                        val targetLength = prompt.constructionLength
                        val expectedSequence = if (unit.isEmpty() || targetLength !in 2..8) {
                            null
                        } else {
                            List(targetLength) { unit[it % unit.size] }.joinToString("|")
                        }
                        if (expectedSequence == null ||
                            expected !is ExpectedAnswer.ExactChoice ||
                            expected.acceptedValues != setOf(expectedSequence)
                        ) {
                            errors += "پاسخ ساخت الگو $activityId باید با تکرار کامل واحد اعلام‌شده برابر باشد."
                        } else if (expectedSequence !in prompt.answerOptions) {
                            errors += "توالی صحیح ساخته‌شده در گزینه‌های معتبر $activityId ثبت نشده است."
                        }
                    } else if (unit.isNotEmpty()) {
                        if (unit.size !in 1..4 || prompt.sequence.isEmpty()) {
                            errors += "واحد تکرار و دنبالهٔ الگوی $activityId باید معتبر باشند."
                        } else {
                            val sequenceMatchesUnit = prompt.sequence.indices.all { index ->
                                prompt.sequence[index] == unit[index % unit.size]
                            }
                            if (!sequenceMatchesUnit) {
                                errors += "دنبالهٔ الگوی $activityId با واحد تکرار اعلام‌شده سازگار نیست."
                            } else if (prompt.answerLabels.isEmpty()) {
                                val nextExpected = unit[prompt.sequence.size % unit.size]
                                if (expected !is ExpectedAnswer.ExactChoice || expected.acceptedValues != setOf(nextExpected)) {
                                    errors += "پاسخ ادامه الگو $activityId با واحد تکرار سازگار نیست."
                                }
                            }
                        }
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
                    }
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

    private fun shapeRodCount(shapeId: String): Int? = when (shapeId) {
            "triangle" -> 3
            "square", "rectangle" -> 4
            else -> null
        }

    private fun shapeEdgeCount(shapeId: String): Int? = shapeSideCount(shapeId)
}
