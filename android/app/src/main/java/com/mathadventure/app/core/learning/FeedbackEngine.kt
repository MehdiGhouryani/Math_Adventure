package com.mathadventure.app.core.learning

/**
 * Child-centred feedback derived from the activity type and the actual submitted answer.
 * It describes the next useful strategy, not a diagnosis or a mastery judgement.
 */
enum class FeedbackKind {
    SUCCESS,
    COUNT_SEQUENCE_REVIEW,
    COUNT_TOTAL_REVIEW,
    PATTERN_REVIEW,
    NUMBER_BONDS_REVIEW,
    GRID_PATTERN_REVIEW,
    SET_COMPARISON_REVIEW,
    LENGTH_COMPARISON_REVIEW,
    LENGTH_SORT_REVIEW,
    MEASUREMENT_REVIEW,
    NUMBER_DIRECTION_REVIEW,
    COMBINE_GROUPS_REVIEW,
    REMAINING_OBJECTS_REVIEW,
    STORY_SUBTRACTION_REVIEW,
    DATA_REVIEW,
    SHAPE_REVIEW,
    STORY_MODEL_REVIEW,
    CATEGORY_SORT_REVIEW,
    NUMBER_TRACE_REVIEW,
    INCOMPLETE_RESPONSE,
    INVALID_RESPONSE,
}

data class FeedbackPresentation(
    val kind: FeedbackKind,
    val titleFa: String,
    val messageFa: String,
    val strategyTitleFa: String?,
    val strategyFa: String?,
    val retryAllowed: Boolean,
)

object FeedbackEngine {
    /** Guidance for transient input states; these are not persisted as learner attempts. */
    fun createInputGuidance(task: ActivityTask, result: EvaluationResult): FeedbackPresentation = when (result) {
        EvaluationResult.INCOMPLETE -> FeedbackPresentation(
            FeedbackKind.INCOMPLETE_RESPONSE,
            "هنوز یک بخش باقی مانده",
            "همه بخش‌های این فعالیت را کامل کن؛ بعد پاسخ را بررسی می‌کنیم.",
            "یک پیشنهاد",
            task.instructionFa,
            true,
        )
        EvaluationResult.INVALID -> FeedbackPresentation(
            FeedbackKind.INVALID_RESPONSE,
            "این پاسخ با فعالیت هماهنگ نیست",
            "نوع پاسخی که فرستاده شد برای این فعالیت مناسب نیست. گزینه‌های همین صفحه را انتخاب کن.",
            "راهنمای فعالیت",
            task.instructionFa,
            true,
        )
        EvaluationResult.CORRECT, EvaluationResult.INCORRECT -> error("Evaluated answers use create(task, attempt)")
    }

    fun create(task: ActivityTask, attempt: RecordedActivityAttempt): FeedbackPresentation {
        if (attempt.result == EvaluationResult.CORRECT) {
            return FeedbackPresentation(
                kind = FeedbackKind.SUCCESS,
                titleFa = "آفرین!",
                messageFa = task.correctFeedbackFa,
                strategyTitleFa = task.explanationFa?.takeIf(String::isNotBlank)?.let { "چرا این پاسخ درست است؟" },
                strategyFa = task.explanationFa?.takeIf(String::isNotBlank),
                retryAllowed = false,
            )
        }

        val response = attempt.response
        val authoredIncorrectFeedback = task.incorrectFeedbackFa.takeIf(String::isNotBlank)
            ?: "این بار پاسخ با فعالیت هماهنگ نبود؛ یک بار دیگر امتحان کن."
        return when (val prompt = task.prompt) {
            is ActivityPrompt.CountSequence -> {
                val objectName = feedbackObjectNameFa(prompt.objectAssetId)
                FeedbackPresentation(
                    FeedbackKind.COUNT_SEQUENCE_REVIEW,
                    "با هم یک بار دیگر می‌شماریم",
                    authoredIncorrectFeedback,
                    "روش پیشنهادی",
                    "هر $objectName را فقط یک بار لمس کن. علامت هر $objectName کمک می‌کند بدانی کدام را شمرده‌ای. اگر لازم است شمارش را از نو شروع کن.",
                    true,
                )
            }

            is ActivityPrompt.MakeQuantity -> {
                val objectName = feedbackObjectNameFa(prompt.objectAssetId)
                FeedbackPresentation(
                    FeedbackKind.COUNT_SEQUENCE_REVIEW,
                    "به همان تعداد انتخاب کنیم",
                    authoredIncorrectFeedback,
                    "روش پیشنهادی",
                    "عدد خواسته‌شده را به خاطر بسپار؛ به همان تعداد $objectName جداگانه لمس کن و تعداد انتخاب‌ها را بشمار.",
                    true,
                )
            }

            is ActivityPrompt.CountTotal -> FeedbackPresentation(
                FeedbackKind.COUNT_TOTAL_REVIEW,
                "دوباره تعداد کل را پیدا کنیم",
                authoredIncorrectFeedback,
                "روش پیشنهادی",
                "هر شیء را یک بار بشمار؛ آخرین عددی که می‌گویی، تعداد کل است.",
                true,
            )

            is ActivityPrompt.TraceNumber -> FeedbackPresentation(
                FeedbackKind.NUMBER_TRACE_REVIEW,
                "مسیر رقم را دوباره دنبال کنیم",
                authoredIncorrectFeedback,
                "راهنمای مسیر",
                "از نقطهٔ سبز شروع کن، مسیر کم‌رنگ را با یک حرکت آرام دنبال کن و به نقطهٔ نارنجی برس.",
                true,
            )

            is ActivityPrompt.NumberBonds -> FeedbackPresentation(
                FeedbackKind.NUMBER_BONDS_REVIEW,
                "همهٔ جفت‌ها را منظم پیدا کنیم",
                authoredIncorrectFeedback,
                "از کجا شروع کنیم؟",
                "همهٔ مهره‌ها را اول در ظرف راست بگذار. هر بار فقط یکی را به ظرف چپ منتقل کن؛ ردیف صفر را هم بنویس و تا خالی شدن ظرف راست ادامه بده.",
                true,
            )

            is ActivityPrompt.GridPatternContinue -> FeedbackPresentation(
                FeedbackKind.GRID_PATTERN_REVIEW,
                "تکهٔ تکراری را دوباره پیدا کنیم",
                authoredIncorrectFeedback,
                "به کجا نگاه کنیم؟",
                "نوار را از چپ بخوان. جای خانهٔ سبز در هر ستون را دنبال کن؛ بعد همان ترتیب بالا، وسط و پایین را ادامه بده.",
                true,
            )

            is ActivityPrompt.ContinuePattern -> FeedbackPresentation(
                FeedbackKind.PATTERN_REVIEW,
                "الگو را دوباره کشف کنیم",
                authoredIncorrectFeedback,
                "به چه چیزی نگاه کنیم؟",
                "بخش کوتاهی را که تکرار می‌شود از ابتدای ردیف پیدا کن؛ سپس همان ترتیب را یک بار دیگر ادامه بده.",
                true,
            )

            is ActivityPrompt.CompareSets -> {
                val objectName = feedbackObjectNameFa(prompt.objectAssetId)
                val choice = (response as? ActivityResponse.ExactChoice)?.value
                val relation = when {
                    prompt.leftCount == prompt.rightCount -> "equal"
                    prompt.leftCount > prompt.rightCount -> "left_more"
                    else -> "right_more"
                }
                val strategy = when {
                    relation == "equal" && choice != "equal" -> "هر ${objectName} گروه اول را با یک ${objectName} گروه دوم جفت کن؛ اگر چیزی اضافه نماند، تعداد دو گروه برابر است."
                    relation != "equal" && choice == "equal" -> "${objectName}‌ها را یکی‌یکی جفت کن؛ در پایان یکی از گروه‌ها شیء اضافه خواهد داشت."
                    else -> "یک ${objectName} از گروه اول را با یک ${objectName} از گروه دوم جفت کن و ببین کدام گروه شیء اضافه دارد."
                }
                FeedbackPresentation(
                    FeedbackKind.SET_COMPARISON_REVIEW,
                    "دو گروه را با هم مقایسه کنیم",
                    authoredIncorrectFeedback,
                    "روش پیشنهادی",
                    strategy,
                    true,
                )
            }

            is ActivityPrompt.CompareLengths -> {
                val selected = (response as? ActivityResponse.ExactChoice)?.value
                val equal = prompt.leftLengthUnits == prompt.rightLengthUnits
                val strategy = when {
                    equal -> "دو نوار را از خط شروع مشترک نگاه کن؛ اگر انتهای آن‌ها کنار هم می‌رسد، هم‌اندازه‌اند."
                    selected == "equal" -> "این بار انتهای دو نوار در یک نقطه نیست؛ نواری که جلوتر می‌رسد بلندتر است."
                    else -> "هر دو نوار از یک نقطه شروع می‌شوند؛ انتهای آن‌ها را مقایسه کن. هرکدام جلوتر برسد بلندتر است."
                }
                FeedbackPresentation(
                    FeedbackKind.LENGTH_COMPARISON_REVIEW,
                    "طول دو نوار را مقایسه کنیم",
                    authoredIncorrectFeedback,
                    "روش پیشنهادی",
                    strategy,
                    true,
                )
            }

            is ActivityPrompt.SortLengths -> {
                val strategy = "هر میله را از یک سمت شروع کن؛ اول کوتاه‌ترین را پیدا کن، بعد از میان باقی‌مانده‌ها کوتاه‌ترین را انتخاب کن. خانه‌های هم‌اندازه کمک می‌کنند طول‌ها را منصفانه مقایسه کنی."
                FeedbackPresentation(
                    FeedbackKind.LENGTH_SORT_REVIEW,
                    "ترتیب طول‌ها را دوباره بررسی کنیم",
                    authoredIncorrectFeedback,
                    "روش پیشنهادی",
                    strategy,
                    true,
                )
            }

            is ActivityPrompt.MeasureLength -> FeedbackPresentation(
                FeedbackKind.MEASUREMENT_REVIEW,
                "واحدهای هم‌اندازه را بشمار",
                authoredIncorrectFeedback,
                "روش پیشنهادی",
                "از یک سر شیء شروع کن؛ واحدهای هم‌اندازه را بدون فاصله کنار هم قرار بده و تعداد واحدهای پوشیده‌شده را بشمار.",
                true,
            )

            is ActivityPrompt.NumberNeighbor -> {
                val selected = (response as? ActivityResponse.NumericValue)?.value
                val opposite = if (prompt.relation == NumberRelation.BEFORE) prompt.shownNumber + 1 else prompt.shownNumber - 1
                val reversed = selected == opposite
                FeedbackPresentation(
                    FeedbackKind.NUMBER_DIRECTION_REVIEW,
                    "روی ردیف عددها حرکت کنیم",
                    authoredIncorrectFeedback,
                    "روش پیشنهادی",
                    if (reversed) {
                        if (prompt.relation == NumberRelation.BEFORE) "پاسخ انتخاب‌شده در جهت مخالف بود؛ برای عددِ قبل یک خانه به عقب برو."
                        else "پاسخ انتخاب‌شده در جهت مخالف بود؛ برای عددِ بعد یک خانه به جلو برو."
                    } else {
                        if (prompt.relation == NumberRelation.BEFORE) "برای پیدا کردن عددِ قبل، یک خانه به عقب حرکت کن."
                        else "برای پیدا کردن عددِ بعد، یک خانه به جلو حرکت کن."
                    },
                    true,
                )
            }

            is ActivityPrompt.CombineGroups -> {
                val objectName = feedbackObjectNameFa(prompt.objectAssetId)
                FeedbackPresentation(
                    FeedbackKind.COMBINE_GROUPS_REVIEW,
                    "دو گروه را با هم جمع کنیم",
                    authoredIncorrectFeedback,
                    "روش پیشنهادی",
                    "گروه اول را بشمار؛ سپس از عدد بعدی ادامه بده و ${objectName}‌های گروه دوم را هم بشمار.",
                    true,
                )
            }

            is ActivityPrompt.WereWentRemained -> FeedbackPresentation(
                FeedbackKind.STORY_SUBTRACTION_REVIEW,
                "سه قاب را به ترتیب بخوانیم",
                authoredIncorrectFeedback,
                "از کجا شروع کنیم؟",
                "اول قاب «بودند» را بشمار؛ بعد قاب «رفتند» را پیدا کن و در پایان قاب «ماندند» را بشمار. عددها را به همین ترتیب در عبارت بنویس.",
                true,
            )

            is ActivityPrompt.RemoveObjects -> {
                val isFingerModel = prompt.visualMode == "finger_subtraction"
                val objectName = feedbackObjectNameFa(prompt.objectAssetId)
                FeedbackPresentation(
                    FeedbackKind.REMAINING_OBJECTS_REVIEW,
                    if (isFingerModel) "انگشت‌های باز را بشماریم" else "آنچه باقی مانده را بشماریم",
                    authoredIncorrectFeedback,
                    "روش پیشنهادی",
                    if (isFingerModel) {
                        "اول همهٔ انگشت‌های بالا را در نظر بگیر؛ انگشت‌های خم‌شده را کنار بگذار و فقط انگشت‌های باز را بشمار."
                    } else {
                        "همهٔ ${objectName}‌ها را در نظر بگیر؛ ${objectName}‌های برداشته‌شده را کنار بگذار و فقط باقی‌مانده‌ها را بشمار."
                    },
                    true,
                )
            }

            is ActivityPrompt.NumberGridComplete -> FeedbackPresentation(
                FeedbackKind.DATA_REVIEW,
                "سه ناحیه را با هم بررسی کنیم",
                authoredIncorrectFeedback,
                "راهنمای جدول",
                "عددهای ردیف خانهٔ خالی را پیدا کن؛ سپس همان ستون و مربع ۳×۳ را هم بررسی کن. عدد پاسخ نباید در هیچ‌یک از این سه ناحیه تکرار شده باشد.",
                true,
            )

            is ActivityPrompt.NumberColumns -> FeedbackPresentation(
                FeedbackKind.DATA_REVIEW,
                "بلندی ستون‌ها را مقایسه کنیم",
                authoredIncorrectFeedback,
                "راهنمای ستون‌ها",
                "از خط پایین شروع کن؛ مربع‌های هم‌اندازهٔ هر ستون را بشمار. ستونی که مربع‌های بیشتری دارد بلندتر است.",
                true,
            )

            is ActivityPrompt.DataGrid -> FeedbackPresentation(
                FeedbackKind.DATA_REVIEW,
                if (prompt.visualMode == "combined_tally") "دو گروه را با هم در نظر بگیر" else "جدول را دوباره بخوانیم",
                authoredIncorrectFeedback,
                "از کجا شروع کنیم؟",
                if (prompt.visualMode == "combined_tally") {
                    "تعداد گروه سمت چپ را بشمار؛ سپس گروه سمت راست را هم بشمار و یک چوب‌خط برای مجموع هر دو بساز."
                } else {
                    "نام دسته‌ای را که در پرسش آمده پیدا کن؛ سپس نشانه‌های چوب‌خط یا خانه‌های همان ردیف را یکی‌یکی بخوان."
                },
                true,
            )

            is ActivityPrompt.ShapeQuestion -> FeedbackPresentation(
                FeedbackKind.SHAPE_REVIEW,
                "ویژگی‌های شکل را بررسی کنیم",
                authoredIncorrectFeedback,
                "یک راهنمایی",
                when (prompt.questionMode) {
                    "sides" -> "دور شکل را دنبال کن و هر ضلع مستقیم را یک بار بشمار."
                    "corners" -> "نقطه‌هایی را پیدا کن که دو ضلع به هم می‌رسند؛ هر نقطه یک گوشه است."
                    "rods" -> "هر میلهٔ مستقیم را روی شکل دنبال کن و هرکدام را فقط یک بار بشمار."
                    "edges" -> "دور شکل را دنبال کن و هر لبهٔ مستقیم را فقط یک بار بشمار."
                    else -> "به تعداد ضلع‌ها و گوشه‌ها نگاه کن و شکل را با نمونه‌های آشنا مقایسه کن."
                },
                true,
            )

            is ActivityPrompt.SymmetryComplete -> FeedbackPresentation(
                FeedbackKind.SHAPE_REVIEW,
                "دو سوی محور را با هم مقایسه کن",
                authoredIncorrectFeedback,
                "راهنمای بازتاب",
                "از محور تقارن شروع کن؛ هر خانهٔ پر در یک سو باید در فاصلهٔ برابر، در سوی دیگر هم پر شود. ردیف و ستون خانهٔ روبه‌رو را دوباره بررسی کن.",
                true,
            )

            is ActivityPrompt.StoryChoice -> FeedbackPresentation(
                FeedbackKind.STORY_MODEL_REVIEW,
                "داستان را به شکل ریاضی تبدیل کنیم",
                authoredIncorrectFeedback,
                "به چه چیزی توجه کنیم؟",
                "ببین در داستان چیزی به گروه اضافه می‌شود، چیزی از آن برداشته می‌شود یا فقط دو گروه را مقایسه می‌کنیم.",
                true,
            )

            is ActivityPrompt.CategorySort -> FeedbackPresentation(
                FeedbackKind.CATEGORY_SORT_REVIEW,
                "دستهٔ مناسب را پیدا کنیم",
                authoredIncorrectFeedback,
                "چه چیزی را مقایسه کنیم؟",
                "ویژگی مهم شیء را با نام دسته‌ها مقایسه کن و ببین در کدام گروه جا می‌گیرد.",
                true,
            )
        }
    }
}

private fun feedbackObjectNameFa(objectAssetId: String): String = when (objectAssetId) {
    "leaf.token" -> "برگ"
    "grid.point" -> "نقطه"
    else -> "مهره"
}
