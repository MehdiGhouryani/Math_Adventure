package com.mathadventure.app.data.content

import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.ActivityPromptVisualContract
import com.mathadventure.app.core.learning.expectedMirrorCellIds

/** Structural and visual-contract validation for activity-specific prompt payloads. */
internal object ActivityPromptStructureValidator {
    fun validate(activityId: String, prompt: ActivityPrompt): List<String> {
            val errors = mutableListOf<String>()
            when (prompt) {
                is ActivityPrompt.TraceNumber -> {
                    if (prompt.number !in 1..2) errors += "ردگیری رقم در $activityId فقط برای رقم‌های ۱ و ۲ پشتیبانی می‌شود."
                    if (prompt.templateVersion != "fa-grade1-v1") errors += "نسخه الگوی ردگیری در $activityId پشتیبانی نمی‌شود."
                }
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
                    if (prompt.layoutVariant == "five-plus" && prompt.objectCount !in 6..7) errors += "چیدمان five-plus فقط برای ۶ یا ۷ شیء پشتیبانی می‌شود."
                    if (prompt.questionMode !in setOf("count_total", "symbol_match")) errors += "شیوه پرسش ${prompt.questionMode} برای $activityId پشتیبانی نمی‌شود."
                    if (prompt.answerOptions.size !in 2..6 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any { it !in 0..20 }) {
                        errors += "گزینه‌های عددی $activityId باید ۲ تا ۶ عدد یکتای بین ۰ تا ۲۰ باشند."
                    }
                }
                is ActivityPrompt.NumberBonds -> {
                    if (prompt.targetNumber !in 7..10) errors += "عدد هدف ترکیب‌های $activityId باید بین ۷ تا ۱۰ باشد."
                    if (prompt.questionFa.isBlank() || prompt.leftLabelFa.isBlank() || prompt.rightLabelFa.isBlank()) {
                        errors += "پرسش و برچسب دو ظرف در $activityId نباید خالی باشند."
                    }
                }
                is ActivityPrompt.GridPatternContinue -> {
                    if (prompt.repeatingUnit.size != 6 || prompt.repeatingUnit.any { it !in 0..2 }) {
                        errors += "واحد الگوی شطرنجی $activityId باید دقیقاً شش ستون از ردیف‌های بالا، وسط یا پایین داشته باشد."
                    }
                    if (prompt.givenRows.size !in 6..12 || prompt.givenRows.any { it !in 0..2 }) {
                        errors += "ستون‌های داده‌شدهٔ الگوی $activityId باید بین ۶ تا ۱۲ ستون معتبر باشند."
                    } else if (prompt.repeatingUnit.size == 6 &&
                        prompt.givenRows.indices.any { prompt.givenRows[it] != prompt.repeatingUnit[it % 6] }
                    ) {
                        errors += "ستون‌های آغازین الگوی $activityId با واحد تکرار سازگار نیستند."
                    }
                    if (prompt.targetColumnCount !in 1..6) errors += "تعداد ستون‌های خالی الگوی $activityId باید بین ۱ تا ۶ باشد."
                    if (prompt.questionFa.isBlank()) errors += "پرسش الگوی شطرنجی $activityId خالی است."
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
                    val constructionRequested = prompt.constructionLength != null || prompt.constructionTiles.isNotEmpty()
                    if (constructionRequested) {
                        val targetLength = prompt.constructionLength
                        if (targetLength == null || targetLength !in 2..8) {
                            errors += "طول الگوی قابل‌چیدن در $activityId باید بین ۲ تا ۸ قطعه باشد."
                        }
                        if (prompt.repeatingUnit.isEmpty()) {
                            errors += "ساخت الگو در $activityId به واحد تکرار نیاز دارد."
                        }
                        if (prompt.constructionTiles.size !in 2..12 ||
                            prompt.constructionTiles.any { it !in setOf("leaf", "star", "heart") }
                        ) {
                            errors += "مخزن قطعه‌های الگو در $activityId باید ۲ تا ۱۲ قطعهٔ تصویری معتبر داشته باشد."
                        }
                        if (targetLength != null && targetLength in 2..8 && prompt.repeatingUnit.isNotEmpty()) {
                            if (prompt.constructionTiles.size < targetLength) {
                                errors += "تعداد قطعه‌های در دسترس $activityId از جایگاه‌های الگو کمتر است."
                            }
                            val requiredCounts = List(targetLength) { prompt.repeatingUnit[it % prompt.repeatingUnit.size] }
                                .groupingBy { it }.eachCount()
                            val availableCounts = prompt.constructionTiles.groupingBy { it }.eachCount()
                            if (requiredCounts.any { (value, count) -> (availableCounts[value] ?: 0) < count }) {
                                errors += "قطعه‌های لازم برای ساخت واحد تکرار در $activityId به تعداد کافی موجود نیستند."
                            }
                        }
                    }
                }
                is ActivityPrompt.MakeQuantity -> {
                    if (prompt.objectIds.size !in 2..20) errors += "ساخت تعداد $activityId باید ۲ تا ۲۰ شیء در دسترس داشته باشد."
                    if (prompt.objectIds.any(String::isBlank) || prompt.objectIds.distinct().size != prompt.objectIds.size) errors += "شناسه‌های اشیای ساخت تعداد $activityId باید یکتا باشند."
                    if (prompt.targetCount !in 1..prompt.objectIds.size) errors += "تعداد هدف $activityId خارج از محدوده اشیای موجود است."
                    if (prompt.objectAssetId !in ActivityPromptVisualContract.objectAssetIds - "grid.point") errors += "دارایی شیء " + prompt.objectAssetId + " برای $activityId پشتیبانی نمی‌شود."
                    if (prompt.layoutVariant !in ActivityPromptVisualContract.countSequenceLayouts - "shape-grid-square") errors += "چیدمان ساخت تعداد $activityId پشتیبانی نمی‌شود."
                }
                is ActivityPrompt.CompareSets -> {
                    if (prompt.interactionKind !in setOf("compare_sets", "match_one_to_one", "equality_symbol")) errors += "نوع تعامل مقایسه $activityId پشتیبانی نمی‌شود."
                    if (prompt.objectAssetId !in ActivityPromptVisualContract.objectAssetIds) errors += "دارایی شیء ${prompt.objectAssetId} برای $activityId پشتیبانی نمی‌شود."
                    if (prompt.leftCount !in 0..20 || prompt.rightCount !in 0..20) errors += "اندازه مجموعه‌های $activityId نامعتبر است."
                    if (prompt.answerOptions.size !in 2..3 || prompt.answerOptions.toSet().size != prompt.answerOptions.size) errors += "گزینه‌های مقایسه $activityId باید ۲ یا ۳ مورد یکتا باشند."
                    if (prompt.interactionKind == "equality_symbol") {
                        if (prompt.leftCount !in 1..7 || prompt.rightCount !in 1..7) errors += "مجموعه‌های نماد برابری $activityId باید بین ۱ تا ۷ عضو داشته باشند."
                        if (prompt.answerOptions.toSet() != setOf("equal", "different")) errors += "گزینه‌های نماد برابری $activityId باید فقط برابر/برابرنیستند باشند؛ نماد نابرابری وارد این مرحله نمی‌شود."
                    } else if (!prompt.answerOptions.all { it in setOf("left_more", "right_more", "equal") }) errors += "گزینه مقایسه ناشناخته در $activityId."
                }
                is ActivityPrompt.CompareLengths -> {
                    if (prompt.leftLengthUnits !in 1..5 || prompt.rightLengthUnits !in 1..5) errors += "طول‌های $activityId باید بین ۱ تا ۵ واحد باشند."
                    if (prompt.leftLabelFa.isBlank() || prompt.rightLabelFa.isBlank()) errors += "برچسب دو نوار در $activityId نباید خالی باشد."
                    if (prompt.questionFa.isBlank()) errors += "پرسش مقایسه طول $activityId خالی است."
                    if (prompt.visualMode != "equal_unit_bars") errors += "روش نمایش طول در $activityId پشتیبانی نمی‌شود."
                    if (prompt.answerOptions.size != 3 || prompt.answerOptions.toSet().size != 3 || prompt.answerOptions.toSet() != setOf("left_longer", "right_longer", "equal")) errors += "گزینه‌های مقایسه طول $activityId باید سه حالت بلندتر بودن نوار اول/دوم و هم‌اندازه بودن را داشته باشند."
                }
                is ActivityPrompt.SortLengths -> {
                    val ids = prompt.items.map { it.itemId }
                    val lengths = prompt.items.map { it.lengthUnits }
                    if (prompt.items.size !in 3..4) errors += "مرتب‌سازی طول در $activityId باید ۳ یا ۴ شیء داشته باشد."
                    if (ids.any(String::isBlank) || ids.distinct().size != ids.size) errors += "شناسه‌های اشیای مرتب‌سازی طول در $activityId باید غیرخالی و یکتا باشند."
                    if (prompt.items.any { it.labelFa.isBlank() }) errors += "برچسب هر شیء در مرتب‌سازی طول $activityId باید روشن و غیرخالی باشد."
                    if (lengths.any { it !in 1..5 } || lengths.distinct().size != lengths.size) errors += "طول‌های مرتب‌سازی $activityId باید ۱ تا ۵ واحد و همگی متمایز باشند."
                    if (lengths.size >= 3 && lengths == lengths.sorted()) errors += "اشیای $activityId از ابتدا مرتب‌اند و فعالیت، مرتب‌سازی را واقعاً نمی‌سنجد."
                    if (prompt.questionFa.isBlank()) errors += "دستور مرتب‌سازی طول $activityId خالی است."
                }
                is ActivityPrompt.MeasureLength -> {
                    if (prompt.measuredUnits !in 1..9) errors += "تعداد واحدهای اندازه‌گیری $activityId باید بین ۱ تا ۹ باشد."
                    if (prompt.objectLabelFa.isBlank() || prompt.unitLabelFa.isBlank()) errors += "نام شیء و واحد اندازه‌گیری $activityId نباید خالی باشند."
                    if (prompt.unitKind !in ActivityPromptVisualContract.measurementUnitKinds) errors += "نوع واحد اندازه‌گیری ${prompt.unitKind} در $activityId پشتیبانی نمی‌شود."
                    if (prompt.questionFa.isBlank()) errors += "پرسش اندازه‌گیری $activityId خالی است."
                    if (prompt.visualMode != "repeated_equal_units") errors += "روش نمایش اندازه‌گیری $activityId پشتیبانی نمی‌شود."
                    if (prompt.answerOptions.size !in 2..6 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any { it !in 1..9 }) {
                        errors += "گزینه‌های تعداد واحد در $activityId باید ۲ تا ۶ عدد یکتای بین ۱ تا ۷ باشند."
                    }
                }
                is ActivityPrompt.NumberNeighbor -> {
                    if (prompt.shownNumber !in 1..20) errors += "عدد مبنا در $activityId خارج از محدوده Pilot یعنی ۱ تا ۲۰ است."
                    if (prompt.answerOptions.size !in 2..6 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any { it !in 0..20 }) errors += "گزینه‌های عددی $activityId نامعتبرند."
                }
                is ActivityPrompt.CombineGroups -> {
                    if (prompt.objectAssetId !in ActivityPromptVisualContract.objectAssetIds) errors += "دارایی شیء ${prompt.objectAssetId} برای $activityId پشتیبانی نمی‌شود."
                    if (prompt.firstCount !in 0..20 || prompt.secondCount !in 0..20 || prompt.firstCount + prompt.secondCount > 20) errors += "اندازه گروه‌های $activityId نامعتبر است."
                    if (prompt.answerOptions.size !in 2..6 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any { it !in 0..20 }) errors += "گزینه‌های جمع $activityId نامعتبرند."
                    if (prompt.visualMode !in setOf("object_groups", "finger_model", "finger_equation", "ten_frame_model", "ten_frame_equation")) errors += "روش نمایش ترکیب گروه‌ها در $activityId پشتیبانی نمی‌شود."
                    if (prompt.questionFa.isBlank()) errors += "پرسش ترکیب گروه‌ها در $activityId خالی است."
                    if (prompt.visualMode in setOf("finger_model", "finger_equation") &&
                        (prompt.firstCount !in 1..5 || prompt.secondCount !in 1..5 || prompt.firstCount + prompt.secondCount !in 2..10)
                    ) errors += "مدل دو دست در $activityId باید هر دست را با ۱ تا ۵ انگشت و مجموع ۲ تا ۱۰ نشان دهد."
                    if (prompt.visualMode in setOf("ten_frame_model", "ten_frame_equation") &&
                        (prompt.firstCount !in 1..9 || prompt.secondCount !in 1..9 || prompt.firstCount + prompt.secondCount !in 1..10)
                    ) errors += "مدل ده‌خانه‌ای در $activityId باید دو مقدار مثبت با مجموع حداکثر ۱۰ داشته باشد."
                }
                is ActivityPrompt.WereWentRemained -> {
                    if (prompt.storyTitleFa.isBlank() || prompt.objectNameFa.isBlank() || prompt.questionFa.isBlank()) {
                        errors += "عنوان قصه، نام شیء و پرسش سه‌قاب در $activityId نباید خالی باشند."
                    }
                    if (prompt.objectAssetId !in ActivityPromptVisualContract.objectAssetIds) {
                        errors += "دارایی شیء سه‌قاب $activityId پشتیبانی نمی‌شود."
                    }
                    if (prompt.totalCount !in 1..10 || prompt.wentCount !in 0..prompt.totalCount ||
                        prompt.remainedCount !in 0..prompt.totalCount
                    ) {
                        errors += "تعدادهای سه‌قاب $activityId باید بین صفر تا ده و در محدودهٔ مقدار آغازین باشند."
                    } else if (prompt.wentCount + prompt.remainedCount != prompt.totalCount) {
                        errors += "در قصهٔ $activityId مجموع رفته‌ها و مانده‌ها باید برابر تعداد آغازین باشد."
                    }
                    if (prompt.numberOptions.size != 11 || prompt.numberOptions.toSet() != (0..10).toSet()) {
                        errors += "گزینه‌های سه‌قاب $activityId باید دقیقاً عددهای صفر تا ده باشند."
                    }
                }
                is ActivityPrompt.RemoveObjects -> {
                    if (prompt.objectAssetId !in ActivityPromptVisualContract.objectAssetIds - "grid.point") errors += "دارایی شیء ${prompt.objectAssetId} برای $activityId پشتیبانی نمی‌شود."
                    if (prompt.totalCount !in 0..20 || prompt.removedCount !in 0..prompt.totalCount) errors += "مقادیر تفریق $activityId نامعتبرند."
                    if (prompt.answerOptions.size !in 2..6 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any { it !in 0..20 }) errors += "گزینه‌های تفریق $activityId نامعتبرند."
                    if (prompt.visualMode !in setOf("objects", "finger_subtraction")) errors += "روش نمایش تفریق $activityId پشتیبانی نمی‌شود."
                    if (prompt.visualMode == "finger_subtraction" && prompt.totalCount !in 1..10) errors += "مدل انگشتی تفریق $activityId باید بین یک تا ده انگشت داشته باشد."
                    if (prompt.visualMode == "finger_subtraction" && prompt.answerOptions.any { it !in 0..10 }) errors += "گزینه‌های مدل انگشتی تفریق $activityId باید بین صفر تا ده باشند."
                    if (prompt.visualMode == "objects" && prompt.showEquation) errors += "نمایش عبارت تفریق برای برد اشیا در $activityId مجاز نیست."
                }
                is ActivityPrompt.NumberGridComplete -> {
                    if (prompt.cells.size != 81 || prompt.cells.any { it !in 0..9 }) {
                        errors += "جدول ۹×۹ در $activityId باید دقیقاً ۸۱ خانه با مقدارهای صفر تا ۹ داشته باشد."
                    } else {
                        val rows = prompt.cells.chunked(9)
                        val columns = (0 until 9).map { col -> (0 until 9).map { row -> prompt.cells[row * 9 + col] } }
                        val blankCount = prompt.cells.count { it == 0 }
                        val magicMode = prompt.visualMode == "magic_grid_3x3"
                        if (magicMode) {
                            if (blankCount !in 1..6) errors += "جدول شگفت‌انگیز $activityId باید یک تا شش خانهٔ خالی داشته باشد."
                            if (rows.any { row -> row.count { it == 0 } > 2 }) errors += "در هر ردیف جدول شگفت‌انگیز $activityId حداکثر دو خانهٔ خالی مجاز است."
                            if (columns.any { column -> column.count { it == 0 } > 2 }) errors += "در هر ستون جدول شگفت‌انگیز $activityId حداکثر دو خانهٔ خالی مجاز است."
                        } else {
                            if (rows.any { it.count { value -> value == 0 } != 1 }) errors += "هر ردیف جدول $activityId باید دقیقاً یک خانهٔ خالی داشته باشد."
                            if (columns.any { it.count { value -> value == 0 } != 1 }) errors += "هر ستون جدول $activityId باید دقیقاً یک خانهٔ خالی داشته باشد."
                        }
                        val noRepeatedNonZero: (List<Int>) -> Boolean = { values ->
                            val visible = values.filter { it != 0 }
                            visible.distinct().size == visible.size
                        }
                        if (rows.any { !noRepeatedNonZero(it) } || columns.any { !noRepeatedNonZero(it) }) {
                            errors += "عدد تکراری در ردیف یا ستون جدول $activityId وجود دارد."
                        }
                        for (boxRow in 0 until 3) for (boxColumn in 0 until 3) {
                            val box = (0 until 3).flatMap { rowOffset ->
                                (0 until 3).map { colOffset ->
                                    prompt.cells[(boxRow * 3 + rowOffset) * 9 + boxColumn * 3 + colOffset]
                                }
                            }
                            if (!noRepeatedNonZero(box)) errors += "عدد تکراری در یکی از مربع‌های ۳×۳ جدول $activityId وجود دارد."
                            if (magicMode && box.count { it == 0 } > 2) {
                                errors += "در هر مربع ۳×۳ جدول شگفت‌انگیز $activityId حداکثر دو خانهٔ خالی مجاز است."
                            }
                        }
                        if (prompt.targetCellIndex !in 0..80) {
                            errors += "خانهٔ هدف جدول $activityId خارج از محدوده است."
                        } else {
                            if (prompt.cells[prompt.targetCellIndex] != 0) errors += "خانهٔ هدف جدول $activityId باید خالی باشد."
                            val row = prompt.targetCellIndex / 9
                            val col = prompt.targetCellIndex % 9
                            val rowValues = rows[row].filter { it != 0 }.toSet()
                            val colValues = columns[col].filter { it != 0 }.toSet()
                            val boxValues = (0 until 3).flatMap { rowOffset ->
                                (0 until 3).map { colOffset ->
                                    prompt.cells[((row / 3) * 3 + rowOffset) * 9 + (col / 3) * 3 + colOffset]
                                }
                            }.filter { it != 0 }.toSet()
                            if (((1..9).toSet() - rowValues - colValues - boxValues).size != 1) {
                                errors += "ردیف، ستون و مربع ۳×۳ در خانهٔ هدف $activityId باید یک پاسخ یکتا را پشتیبانی کنند."
                            }
                        }
                    }
                    if (prompt.questionFa.isBlank()) errors += "پرسش جدول ۹×۹ در $activityId خالی است."
                    if (prompt.answerOptions.size != 9 || prompt.answerOptions.toSet() != (1..9).toSet()) {
                        errors += "گزینه‌های جدول ۹×۹ در $activityId باید عددهای ۱ تا ۹ باشند."
                    }
                    if (prompt.visualMode !in setOf("sudoku_3x3", "magic_grid_3x3")) errors += "روش نمایش جدول ۹×۹ در $activityId پشتیبانی نمی‌شود."
                }
                is ActivityPrompt.NumberColumns -> {
                    if (prompt.columns.size !in 3..5) errors += "ستون‌های عددی $activityId باید ۳ تا ۵ ستون داشته باشند."
                    val ids = prompt.columns.map { it.columnId }
                    if (ids.any(String::isBlank) || ids.distinct().size != ids.size) errors += "شناسه‌های ستون‌های عددی $activityId باید غیرخالی و یکتا باشند."
                    if (prompt.columns.any { it.labelFa.isBlank() || it.value !in 0..9 }) errors += "برچسب یا مقدار ستون‌های عددی $activityId نامعتبر است."
                    val values = prompt.columns.map { it.value }
                    if (values.distinct().size != values.size) errors += "ارتفاع ستون‌ها در $activityId باید متمایز باشد تا پاسخ یکتا باشد."
                    if (prompt.questionFa.isBlank()) errors += "پرسش ستون‌های عددی $activityId خالی است."
                    if (prompt.visualMode != "bottom_up_equal_cells") errors += "روش نمایش ستون‌های عددی $activityId پشتیبانی نمی‌شود."
                    if (prompt.answerOptions.size != values.size ||
                        prompt.answerOptions.distinct().size != prompt.answerOptions.size ||
                        prompt.answerOptions.toSet() != values.toSet()
                    ) errors += "گزینه‌های پاسخ ستون‌های عددی $activityId باید دقیقاً مقدار ستون‌ها باشند."
                }
                is ActivityPrompt.DataGrid -> {
                    if (prompt.categories.size !in 2..5) errors += "جدول داده $activityId باید ۲ تا ۵ دسته داشته باشد."
                    if (prompt.categories.map { it.categoryId }.distinct().size != prompt.categories.size) errors += "شناسه دسته‌های جدول $activityId تکراری است."
                    if (prompt.categories.any { it.categoryId.isBlank() || it.labelFa.isBlank() || it.count !in 0..5 }) errors += "مقادیر دسته‌های جدول $activityId نامعتبرند."
                    val combinedModes = setOf("combined_tally", "combined_tally_model", "combined_tally_equation")
                    val extendedCombinedModes = setOf("combined_tally_model", "combined_tally_equation")
                    if (prompt.visualMode in combinedModes) {
                        if (prompt.categories.size != 2 || prompt.targetCategoryId != "combined") {
                            errors += "نمایش چوب‌خطِ مجموع در $activityId باید دقیقاً دو گروه و هدف combined داشته باشد."
                        }
                        val maximumCombinedCount = if (prompt.visualMode in extendedCombinedModes) 10 else 5
                        if (prompt.categories.sumOf { it.count } !in 0..maximumCombinedCount) {
                            errors += "مجموع دو گروه در $activityId از محدودهٔ چوب‌خط مجاز بیشتر است."
                        }
                    } else if (prompt.categories.none { it.categoryId == prompt.targetCategoryId }) {
                        errors += "دسته هدف جدول $activityId وجود ندارد."
                    }
                    if (prompt.questionFa.isBlank()) errors += "پرسش جدول $activityId خالی است."
                    if (prompt.visualMode !in setOf("tally", "grid", "combined_tally", "combined_tally_model", "combined_tally_equation")) errors += "روش نمایش جدول $activityId پشتیبانی نمی‌شود."
                    val maximumAnswer = if (prompt.visualMode in extendedCombinedModes) 10 else 5
                    if (prompt.answerOptions.size !in 2..6 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any { it !in 0..maximumAnswer }) errors += "گزینه‌های جدول $activityId نامعتبرند."
                }
                is ActivityPrompt.SymmetryComplete -> {
                    val axisIsVertical = prompt.axisOrientation == "vertical"
                    val axisIsHorizontal = prompt.axisOrientation == "horizontal"
                    if (!axisIsVertical && !axisIsHorizontal) errors += "جهت محور تقارن $activityId نامعتبر است."
                    if (prompt.rows !in 3..7 || prompt.rows % 2 == 0 || prompt.columns !in 3..7 || prompt.columns % 2 == 0) {
                        errors += "شبکهٔ تقارن $activityId باید ۳، ۵ یا ۷ ردیف و ستون داشته باشد."
                    }
                    val expectedAxisIndex = when {
                        axisIsVertical && prompt.columns % 2 == 1 -> prompt.columns / 2
                        axisIsHorizontal && prompt.rows % 2 == 1 -> prompt.rows / 2
                        else -> -1
                    }
                    if (prompt.axisIndex != expectedAxisIndex) errors += "محور تقارن $activityId باید از مرکز شبکه عبور کند."
                    if (prompt.questionFa.isBlank()) errors += "پرسش تکمیل تقارن $activityId خالی است."
                    val givenIds = prompt.givenCells
                    val selectableIds = prompt.selectableCells
                    if (givenIds.isEmpty() || givenIds.size > 12 || givenIds.any(String::isBlank) || givenIds.distinct().size != givenIds.size) {
                        errors += "خانه‌های داده‌شده در $activityId باید شناسه‌های یکتا و معتبر داشته باشند."
                    }
                    if (selectableIds.size !in 2..24 || selectableIds.any(String::isBlank) || selectableIds.distinct().size != selectableIds.size) {
                        errors += "خانه‌های قابل انتخاب در $activityId باید ۲ تا ۲۴ شناسهٔ یکتا داشته باشند."
                    }
                    val givenPositions = givenIds.mapNotNull { com.mathadventure.app.core.learning.parseSymmetryCellPosition(it) }
                    val selectablePositions = selectableIds.mapNotNull { com.mathadventure.app.core.learning.parseSymmetryCellPosition(it) }
                    if (givenPositions.size != givenIds.size || givenPositions.any { (row, column) -> row !in 0 until prompt.rows || column !in 0 until prompt.columns }) {
                        errors += "شناسه یا مختصات خانه‌های داده‌شده در $activityId خارج از شبکه است."
                    }
                    if (selectablePositions.size != selectableIds.size || selectablePositions.any { (row, column) -> row !in 0 until prompt.rows || column !in 0 until prompt.columns }) {
                        errors += "شناسه یا مختصات خانه‌های قابل انتخاب در $activityId خارج از شبکه است."
                    }
                    if (givenIds.toSet().intersect(selectableIds.toSet()).isNotEmpty()) {
                        errors += "خانه‌های اولیه و خانه‌های قابل انتخاب در $activityId نباید هم‌پوشانی داشته باشند."
                    }
                    val onGivenSide = givenPositions.all { (row, column) ->
                        if (axisIsVertical) column < prompt.axisIndex else row < prompt.axisIndex
                    }
                    val onSelectableSide = selectablePositions.all { (row, column) ->
                        if (axisIsVertical) column > prompt.axisIndex else row > prompt.axisIndex
                    }
                    if (givenPositions.isNotEmpty() && !onGivenSide) errors += "همه خانه‌های اولیه در $activityId باید در یک سوی محور باشند."
                    if (selectablePositions.isNotEmpty() && !onSelectableSide) errors += "خانه‌های قابل انتخاب در $activityId باید در سوی مقابل محور باشند."
                    val mirrored = prompt.expectedMirrorCellIds()
                    if (mirrored.isEmpty() || !selectableIds.toSet().containsAll(mirrored)) {
                        errors += "خانه‌های متناظر آینه‌ای در $activityId باید در گزینه‌های قابل انتخاب وجود داشته باشند."
                    }
                    if (prompt.selectionLimit != mirrored.size || prompt.selectionLimit !in 1..selectableIds.size) {
                        errors += "تعداد انتخاب لازم در $activityId باید دقیقاً با تعداد خانه‌های آینه‌ای برابر باشد."
                    }
                }
                is ActivityPrompt.ShapeQuestion -> {
                    if (prompt.shapeId !in setOf("circle", "triangle", "square", "rectangle")) errors += "شناسه شکل ${prompt.shapeId} در $activityId پشتیبانی نمی‌شود."
                    if (prompt.questionMode !in setOf("identify", "sides", "corners", "rods", "edges")) errors += "نوع پرسش شکل $activityId نامعتبر است."
                    if (prompt.questionMode in setOf("rods", "edges") && prompt.shapeId == "circle") errors += "شکل دایره در فعالیت $activityId لبهٔ مستقیم ندارد."
                    if (prompt.answerOptions.size !in 2..4 || prompt.answerOptions.distinct().size != prompt.answerOptions.size || prompt.answerOptions.any(String::isBlank)) errors += "گزینه‌های پرسش شکل $activityId نامعتبرند."
                }
                is ActivityPrompt.StoryChoice -> {
                    if (prompt.storyFa.isBlank() || prompt.questionFa.isBlank()) errors += "متن داستان یا پرسش $activityId خالی است."
                    if (prompt.options.size !in 2..3 || prompt.options.map { it.optionId }.distinct().size != prompt.options.size) errors += "گزینه‌های داستان $activityId نامعتبرند."
                    if (prompt.options.any {
                        it.optionId.isBlank() || it.labelFa.isBlank() ||
                            it.visualType !in setOf("combine", "remove", "compare", "equal", "not_equal", "greater_than", "less_than")
                    }) errors += "جزئیات گزینه‌های داستان $activityId نامعتبرند."
                    prompt.combineManipulation?.let { model ->
                        if (model.firstCount !in 1..5 || model.secondCount !in 1..5 ||
                            model.firstCount + model.secondCount > 5
                        ) {
                            errors += "تعداد دو گروه دست‌ورزی داستان $activityId باید بین ۱ تا ۵ و جمعاً حداکثر ۵ مهره باشد."
                        }
                        if (model.objectAssetId !in ActivityPromptVisualContract.objectAssetIds - "grid.point") {
                            errors += "دارایی مهرهٔ دست‌ورزی داستان $activityId پشتیبانی نمی‌شود."
                        }
                        val completionOption = prompt.options.singleOrNull { it.optionId == model.completionOptionId }
                        if (completionOption?.visualType != "combine") {
                            errors += "گزینهٔ تکمیل دست‌ورزی داستان $activityId باید دقیقاً به مدل «ترکیب» متصل باشد."
                        }
                    }
                }
                is ActivityPrompt.CategorySort -> {
                    if (prompt.interactionKind !in setOf("category_sort", "shape_classify")) errors += "نوع تعامل دسته‌بندی $activityId پشتیبانی نمی‌شود."
                    if (prompt.interactionKind == "shape_classify" &&
                        (prompt.items.isEmpty() || prompt.items.any { it.glyphFa.isBlank() })
                    ) errors += "دسته‌بندی شکل $activityId به نماد دیداری برای هر گزینه نیاز دارد."
                    if (prompt.itemAssetId !in setOf("bead.teal", "leaf.token", "token.default") || prompt.itemLabelFa.isBlank()) errors += "شیء هدف دسته‌بندی $activityId نامعتبر است."
                    if (prompt.questionFa.isBlank()) errors += "پرسش دسته‌بندی $activityId خالی است."
                    if (prompt.categories.size !in 2..4 || prompt.categories.map { it.categoryId }.distinct().size != prompt.categories.size) errors += "دسته‌های $activityId باید ۲ تا ۴ شناسه یکتا داشته باشند."
                    if (prompt.categories.any { it.categoryId.isBlank() || it.labelFa.isBlank() }) errors += "برچسب دسته‌های $activityId نامعتبر است."
                    if (prompt.items.map { it.itemId }.distinct().size != prompt.items.size) errors += "شناسه اشیای دسته‌بندی $activityId باید یکتا باشد."
                }
            }
            return errors
        }
}
