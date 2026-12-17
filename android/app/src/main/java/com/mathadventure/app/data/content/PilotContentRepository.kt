package com.mathadventure.app.data.content

import android.content.Context
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.DataCategory
import com.mathadventure.app.core.learning.StoryChoiceOption
import com.mathadventure.app.core.learning.StoryCombineManipulation
import com.mathadventure.app.core.learning.SortCategory
import com.mathadventure.app.core.learning.SortItem
import com.mathadventure.app.core.learning.ActivityRendererRegistry
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.ExpectedAnswer
import com.mathadventure.app.core.learning.LearningGraphAnalyzer
import com.mathadventure.app.core.learning.NumberRelation
import com.mathadventure.app.core.learning.SkillGraph
import com.mathadventure.app.core.learning.SkillGraphAnalysis
import org.json.JSONArray
import org.json.JSONObject

/**
 * Loads the local, draft content pack and its source-derived skill graph.
 * This repository does not treat the draft as approved curriculum or infer mastery.
 */
class PilotContentRepository(
    private val context: Context,
    private val skillGraphRepository: SkillGraphRepository = SkillGraphRepository(context),
) {
    @Volatile
    private var cachedPack: PilotContentPack? = null
    private val cacheLock = Any()

    fun loadPack(): PilotContentPack {
        cachedPack?.let { return it }
        return synchronized(cacheLock) {
            cachedPack ?: parsePack().also { cachedPack = it }
        }
    }

    private fun parsePack(): PilotContentPack {
        val raw = context.assets.open(ASSET_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(raw)
        val pack = root.getJSONObject("pack")
        val contentReleaseId = root.getString("contentReleaseId")
        val curriculum = root.getJSONObject("curriculumVersion")
        val lessonsJson = root.getJSONArray("lessons")
        val activities = mutableListOf<ActivityTask>()
        val lessons = mutableListOf<LessonContent>()

        for (lessonIndex in 0 until lessonsJson.length()) {
            val lesson = lessonsJson.getJSONObject(lessonIndex)
            val lessonId = lesson.getString("lessonId")
            val countingDraft = contentReleaseId == "world-1-0.37.0-draft-001" && lessonId == "g1-counting-001"
            val lessonTitle = lesson.getString("titleFa")
            val lessonSkills = lesson.getJSONArray("skillIds").toStringList()
            val lessonSections = lesson.optJSONArray("sectionNumbers")?.intList()
                ?: lesson.optJSONArray("relatedSections")?.intList().orEmpty()
            val sourceActivities = lesson.getJSONArray("activities")
            val sourceLessonActivities = mutableListOf<ActivityTask>()
            val stageJson = lesson.optJSONArray("stageMap")
            val stages = if (stageJson == null) emptyList() else (0 until stageJson.length()).map { stageIndex ->
                val stage = stageJson.getJSONObject(stageIndex)
                val mapped = LessonStageContent(
                    stageId = stage.getString("stageId"),
                    titleFa = stage.getString("titleFa"),
                    objectiveFa = stage.getString("objectiveFa"),
                    experienceFa = stage.getString("experienceFa"),
                    componentIds = stage.optJSONArray("componentIds")?.toStringList().orEmpty(),
                    activityIds = stage.optJSONArray("activityIds")?.toStringList().orEmpty(),
                    skillIds = stage.optJSONArray("skillIds")?.toStringList().orEmpty(),
                    interactionMode = stage.optString("interactionMode", "content_only"),
                    completionMode = stage.optString("completionMode", "unscored_guidance"),
                    evidenceMethodFa = stage.optString("evidenceMethodFa", "این مرحله به‌تنهایی شاهد تسلط نیست."),
                    runtimeStatus = stage.optString("runtimeStatus", "partially_implemented"),
                    hookTitleFa = stage.optString("hookTitleFa"),
                    narrativeFa = stage.optString("narrativeFa"),
                    childPromptFa = stage.optString("childPromptFa"),
                    hintFa = stage.optString("hintFa"),
                    successFeedbackFa = stage.optString("successFeedbackFa"),
                    gentleCorrectionFa = stage.optString("gentleCorrectionFa"),
                    misconceptionFa = stage.optString("misconceptionFa"),
                    pedagogyNoteFa = stage.optString("pedagogyNoteFa"),
                    evidencePlanFa = stage.optString("evidencePlanFa"),
                    interactionPlanFa = stage.optString("interactionPlanFa"),
                    audioScriptFa = stage.optString("audioScriptFa"),
                    audioAssetId = stage.optString("audioAssetId").takeIf { it.isNotBlank() && it != "null" },
                    accessibilityFa = stage.optString("accessibilityFa"),
                    contentReadiness = stage.optString("contentReadiness", "content_draft_requires_review"),
                    educationalReviewStatus = stage.optString("educationalReviewStatus", "draft_requires_educator_review"),
                )
                if (countingDraft) countingStage(mapped) else mapped
            }

            for (activityIndex in 0 until sourceActivities.length()) {
                val task = mapActivity(lessonId, lessonTitle, sourceActivities.getJSONObject(activityIndex))
                sourceLessonActivities += if (countingDraft && task.activityId == "g1-counting-001-a3") {
                    task.copy(hintsFa = listOf("به شکل چیدمان مهره‌ها نگاه کن.", "ردیف بالا و پایین را با هم ببین."))
                } else task
            }
            val stageOrderedActivityIds = stages.flatMap { it.activityIds }
            val lessonActivityIds = if (stages.isEmpty()) {
                sourceLessonActivities.map { it.activityId }
            } else {
                stageOrderedActivityIds
            }
            val lessonContent = LessonContent(
                lessonId = lessonId,
                titleFa = lessonTitle,
                objectiveFa = lesson.optString("objective"),
                skillIds = lessonSkills,
                relatedSections = lessonSections,
                activityIds = lessonActivityIds,
                storyFa = lesson.optString("storyFa"),
                stageMap = stages,
                educationalReviewStatus = lesson.optString("educationalReviewStatus", "draft_requires_educator_review"),
                sourcePrintedPages = lesson.optJSONObject("sourceTrace")?.optJSONArray("printedPages")?.intList().orEmpty(),
            )
            val orderedLessonActivities = LessonActivityOrdering.order(lessonContent, sourceLessonActivities)
            activities += orderedLessonActivities
            lessons += lessonContent
        }

        require(activities.isNotEmpty()) { "Pilot pack contains no activities" }
        val packId = pack.getString("packId")
        val schemaVersion = root.getString("schemaVersion")
        require(packId.isNotBlank() && contentReleaseId.isNotBlank() && schemaVersion.isNotBlank()) {
            "Pack identifiers and schema version must not be blank"
        }

        val graph = skillGraphRepository.load()
        val graphAnalysis = LearningGraphAnalyzer.analyze(graph)
        val result = PilotContentPack(
            packId = packId,
            contentReleaseId = contentReleaseId,
            schemaVersion = schemaVersion,
            curriculumVersionId = curriculum.getString("id"),
            grade = root.optInt("grade", 1),
            status = pack.optString("status", "draft"),
            sectionNumbers = pack.getJSONArray("sections").intList(),
            titleFa = pack.getString("titleFa"),
            lessons = lessons,
            activities = activities,
            skillGraph = graph,
            skillGraphAnalysis = graphAnalysis,
        )
        val validationErrors = ActivityContentValidator.validate(result, graph)
        require(validationErrors.isEmpty()) {
            "Content pack validation failed: ${validationErrors.joinToString(" | ")}"
        }
        return result
    }

    fun loadActivities(): List<ActivityTask> = loadPack().activities

    // Retire this presentation correction when the immutable pilot is superseded.
    private fun countingStage(stage: LessonStageContent): LessonStageContent {
        val story = when (stage.stageId) {
            "story_context" -> "قطب‌نما کنار راه مهره پیدا کرده. کمکش کن هیچ مهره‌ای جا نمونه!"
            "hands_on" -> "از هر مهره‌ای دوست داری شروع کن. هر کدوم رو فقط یک بار لمس کن."
            "visual_representation" -> "برگ‌های باغچه رو بشمار. حالا عددش رو انتخاب کن."
            "language_symbol" -> "برگ‌های قاب رو نگاه کن. کدوم عدد تعدادشون رو نشون می‌ده؟"
            "guided_practice" -> "به همهٔ مهره‌ها با هم نگاه کن. چندتا می‌بینی؟"
            "learning_transfer" -> "این بار برگ‌ها کنار آب افتادن. هر برگ رو فقط یک بار لمس کن."
            "learning_evidence" -> "هم مهره شمردی، هم برگ."
            else -> return stage
        }
        val prompt = when (stage.stageId) {
            "visual_representation" -> "روی هم چند برگ داریم؟"
            "language_symbol" -> "کدوم عدد به برگ‌های قاب می‌خوره؟"
            "learning_transfer" -> "می‌تونی همهٔ برگ‌ها رو یک بار بشماری؟"
            "learning_evidence" -> "چطور فهمیدی چیزی جا نمونده؟"
            else -> stage.childPromptFa
        }
        return stage.copy(
            narrativeFa = story,
            childPromptFa = prompt,
            hintFa = if (stage.stageId == "guided_practice") "بالا و پایین رو با هم ببین." else stage.hintFa,
            audioScriptFa = if (stage.stageId == "learning_evidence") "$story $prompt" else story,
            audioAssetId = null, // Never associate a recording of the old text with new narration.
        )
    }

    private fun mapActivity(lessonId: String, lessonTitle: String, activity: JSONObject): ActivityTask {
        val interaction = activity.getJSONObject("interaction")
        val rendererId = interaction.getString("type")
        val renderer = ActivityRendererRegistry.require(rendererId)
        require(interaction.getString("responseMode") in renderer.supportedResponseModes) {
            "Unsupported response mode for $rendererId"
        }
        val promptData = interaction.getJSONObject("promptData")
        val prompt = when (rendererId) {
            "trace_number" -> ActivityPrompt.TraceNumber(
                number = promptData.getInt("number"),
                templateVersion = promptData.optString("templateVersion", "fa-grade1-v1"),
            )
            "make_quantity" -> {
                val objects = promptData.getJSONArray("objects")
                val objectAssetIds = (0 until objects.length()).map { index ->
                    objects.getJSONObject(index).getString("assetId")
                }
                require(objectAssetIds.distinct().size == 1) {
                    "MakeQuantity objects in one prompt must use one consistent object asset"
                }
                ActivityPrompt.MakeQuantity(
                    objectIds = objects.stringField("id"),
                    targetCount = promptData.getInt("targetCount"),
                    objectAssetId = objectAssetIds.first(),
                    layoutVariant = promptData.optString("layoutVariant", "grid"),
                )
            }
            "count_objects" -> {
                val objects = promptData.optJSONArray("objects")
                if (objects != null) {
                    val objectAssetIds = (0 until objects.length()).map { index ->
                        objects.getJSONObject(index).getString("assetId")
                    }
                    require(objectAssetIds.distinct().size == 1) {
                        "CountSequence objects in one prompt must use one consistent object asset"
                    }
                    ActivityPrompt.CountSequence(
                        objectIds = objects.stringField("id"),
                        objectAssetId = objectAssetIds.first(),
                        layoutVariant = promptData.optString("layoutVariant", "grid"),
                    )
                } else {
                    val objectCount = promptData.getInt("objectCount")
                    val options = promptData.optIntArray("answerOptions")
                        ?: listOf(objectCount - 1, objectCount, objectCount + 1).filter { it >= 0 }
                    ActivityPrompt.CountTotal(
                        objectCount = objectCount,
                        objectAssetId = promptData.optString("assetId", "token.default"),
                        answerOptions = options,
                        layoutVariant = promptData.optString("layoutVariant", "grid"),
                        questionMode = promptData.optString("questionMode", "count_total"),
                    )
                }
            }
            "number_bonds" -> ActivityPrompt.NumberBonds(
                targetNumber = promptData.getInt("targetNumber"),
                questionFa = promptData.getString("questionFa"),
                leftLabelFa = promptData.optString("leftLabelFa", "بشقاب چپ"),
                rightLabelFa = promptData.optString("rightLabelFa", "بشقاب راست"),
            )
            "grid_pattern_continue" -> ActivityPrompt.GridPatternContinue(
                repeatingUnit = promptData.getJSONArray("repeatingUnit").intList(),
                givenRows = promptData.getJSONArray("givenRows").intList(),
                targetColumnCount = promptData.getInt("targetColumnCount"),
                questionFa = promptData.getString("questionFa"),
            )
            "continue_pattern" -> ActivityPrompt.ContinuePattern(
                sequence = promptData.getJSONArray("sequence").toStringList(),
                answerOptions = promptData.getJSONArray("answerOptions").toStringList(),
                repeatingUnit = promptData.optJSONArray("repeatingUnit")?.toStringList().orEmpty(),
                questionFa = promptData.optString("questionFa", "کدام شکل بعد از این می‌آید؟"),
                answerLabels = promptData.optJSONObject("answerLabels")?.let { labels ->
                    buildMap {
                        val keys = labels.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            put(key, labels.getString(key))
                        }
                    }
                }.orEmpty(),
                constructionLength = promptData.optInt("constructionLength").takeIf { promptData.has("constructionLength") },
                constructionTiles = promptData.optJSONArray("constructionTiles")?.toStringList().orEmpty(),
                revealRepeatingUnit = promptData.optBoolean("revealRepeatingUnit", true),
            )
            "compare_sets", "match_one_to_one", "equality_symbol" -> ActivityPrompt.CompareSets(
                leftCount = promptData.getInt("leftCount"),
                rightCount = promptData.getInt("rightCount"),
                objectAssetId = promptData.optString("assetId", "token.default"),
                leftLabelFa = promptData.optString("leftLabelFa", "گروه اول"),
                rightLabelFa = promptData.optString("rightLabelFa", "گروه دوم"),
                answerOptions = promptData.getJSONArray("answerOptions").toStringList(),
                interactionKind = rendererId,
            )
            "compare_lengths" -> ActivityPrompt.CompareLengths(
                leftLengthUnits = promptData.getInt("leftLengthUnits"),
                rightLengthUnits = promptData.getInt("rightLengthUnits"),
                leftLabelFa = promptData.getString("leftLabelFa"),
                rightLabelFa = promptData.getString("rightLabelFa"),
                questionFa = promptData.getString("questionFa"),
                answerOptions = promptData.getJSONArray("answerOptions").toStringList(),
                visualMode = promptData.optString("visualMode", "equal_unit_bars"),
            )
            "measure_length" -> ActivityPrompt.MeasureLength(
                measuredUnits = promptData.getInt("measuredUnits"),
                objectLabelFa = promptData.getString("objectLabelFa"),
                unitKind = promptData.getString("unitKind"),
                unitLabelFa = promptData.getString("unitLabelFa"),
                questionFa = promptData.getString("questionFa"),
                answerOptions = promptData.getJSONArray("answerOptions").intList(),
                visualMode = promptData.optString("visualMode", "repeated_equal_units"),
            )
            "sort_lengths" -> ActivityPrompt.SortLengths(
                items = promptData.getJSONArray("items").let { items ->
                    (0 until items.length()).map { index ->
                        val item = items.getJSONObject(index)
                        ActivityPrompt.LengthSortItem(
                            itemId = item.getString("itemId"),
                            labelFa = item.getString("labelFa"),
                            lengthUnits = item.getInt("lengthUnits"),
                        )
                    }
                },
                questionFa = promptData.getString("questionFa"),
            )
            "number_neighbor" -> ActivityPrompt.NumberNeighbor(
                shownNumber = promptData.getInt("shownNumber"),
                relation = when (promptData.getString("relation")) {
                    "before" -> NumberRelation.BEFORE
                    "after" -> NumberRelation.AFTER
                    else -> error("Unknown number_neighbor relation")
                },
                answerOptions = promptData.getJSONArray("answerOptions").intList(),
            )
            "combine_groups" -> ActivityPrompt.CombineGroups(
                firstCount = promptData.getInt("firstCount"),
                secondCount = promptData.getInt("secondCount"),
                objectAssetId = promptData.optString("assetId", "token.default"),
                answerOptions = promptData.getJSONArray("answerOptions").intList(),
                visualMode = promptData.optString("visualMode", "object_groups"),
                questionFa = promptData.optString("questionFa", "دو دست را ببین و تعداد انگشتان را با هم بشمار."),
            )
            "were_went_remained" -> ActivityPrompt.WereWentRemained(
                storyTitleFa = promptData.getString("storyTitleFa"),
                objectNameFa = promptData.getString("objectNameFa"),
                objectAssetId = promptData.getString("objectAssetId"),
                totalCount = promptData.getInt("totalCount"),
                wentCount = promptData.getInt("wentCount"),
                remainedCount = promptData.getInt("remainedCount"),
                numberOptions = promptData.getJSONArray("numberOptions").intList(),
                questionFa = promptData.getString("questionFa"),
            )
            "remove_objects" -> ActivityPrompt.RemoveObjects(
                totalCount = promptData.getInt("totalCount"),
                removedCount = promptData.getInt("removedCount"),
                objectAssetId = promptData.optString("assetId", "token.default"),
                answerOptions = promptData.getJSONArray("answerOptions").intList(),
                visualMode = promptData.optString("visualMode", "objects"),
                showEquation = promptData.optBoolean("showEquation", false),
            )
            "data_grid" -> ActivityPrompt.DataGrid(
                categories = promptData.getJSONArray("categories").let { categories ->
                    (0 until categories.length()).map { index ->
                        val item = categories.getJSONObject(index)
                        DataCategory(
                            categoryId = item.getString("categoryId"),
                            labelFa = item.getString("labelFa"),
                            count = item.getInt("count"),
                        )
                    }
                },
                questionFa = promptData.getString("questionFa"),
                targetCategoryId = promptData.getString("targetCategoryId"),
                answerOptions = promptData.getJSONArray("answerOptions").intList(),
                visualMode = promptData.optString("visualMode", "tally"),
            )
            "number_grid_complete" -> ActivityPrompt.NumberGridComplete(
                cells = promptData.getJSONArray("cells").intList(),
                targetCellIndex = promptData.getInt("targetCellIndex"),
                questionFa = promptData.getString("questionFa"),
                answerOptions = promptData.getJSONArray("answerOptions").intList(),
                visualMode = promptData.optString("visualMode", "sudoku_3x3"),
            )
            "number_columns" -> ActivityPrompt.NumberColumns(
                columns = promptData.getJSONArray("columns").let { columns ->
                    (0 until columns.length()).map { index ->
                        val item = columns.getJSONObject(index)
                        ActivityPrompt.NumberColumnItem(
                            columnId = item.getString("columnId"),
                            labelFa = item.getString("labelFa"),
                            value = item.getInt("value"),
                        )
                    }
                },
                questionFa = promptData.getString("questionFa"),
                answerOptions = promptData.getJSONArray("answerOptions").intList(),
                visualMode = promptData.optString("visualMode", "bottom_up_equal_cells"),
            )
            "shape_question" -> ActivityPrompt.ShapeQuestion(
                shapeId = promptData.getString("shapeId"),
                questionMode = promptData.getString("questionMode"),
                answerOptions = promptData.getJSONArray("answerOptions").toStringList(),
            )
            "symmetry_complete" -> ActivityPrompt.SymmetryComplete(
                rows = promptData.getInt("rows"),
                columns = promptData.getInt("columns"),
                axisOrientation = promptData.getString("axisOrientation"),
                axisIndex = promptData.getInt("axisIndex"),
                givenCells = promptData.getJSONArray("givenCells").toStringList(),
                selectableCells = promptData.getJSONArray("selectableCells").toStringList(),
                selectionLimit = promptData.getInt("selectionLimit"),
                questionFa = promptData.getString("questionFa"),
            )
            "story_choice" -> ActivityPrompt.StoryChoice(
                storyFa = promptData.getString("storyFa"),
                questionFa = promptData.getString("questionFa"),
                options = promptData.getJSONArray("options").let { options ->
                    (0 until options.length()).map { index ->
                        val item = options.getJSONObject(index)
                        StoryChoiceOption(
                            optionId = item.getString("optionId"),
                            labelFa = item.getString("labelFa"),
                            visualType = item.getString("visualType"),
                        )
                    }
                },
                combineManipulation = promptData.optJSONObject("combineManipulation")?.let { model ->
                    StoryCombineManipulation(
                        firstCount = model.getInt("firstCount"),
                        secondCount = model.getInt("secondCount"),
                        objectAssetId = model.getString("assetId"),
                        completionOptionId = model.getString("completionOptionId"),
                    )
                },
            )
            "category_sort", "shape_classify" -> ActivityPrompt.CategorySort(
                itemAssetId = promptData.getString("itemAssetId"),
                itemLabelFa = promptData.getString("itemLabelFa"),
                questionFa = promptData.getString("questionFa"),
                categories = promptData.getJSONArray("categories").let { categories ->
                    (0 until categories.length()).map { index ->
                        val item = categories.getJSONObject(index)
                        SortCategory(item.getString("categoryId"), item.getString("labelFa"))
                    }
                },
                items = promptData.optJSONArray("items")?.let { items ->
                    (0 until items.length()).map { index ->
                        val item = items.getJSONObject(index)
                        SortItem(
                            itemId = item.getString("itemId"),
                            itemAssetId = item.optString("itemAssetId", promptData.getString("itemAssetId")),
                            itemLabelFa = item.getString("itemLabelFa"),
                            expectedCategoryId = item.getString("categoryId"),
                            glyphFa = item.optString("glyphFa"),
                        )
                    }
                }.orEmpty(),
                interactionKind = rendererId,
            )
            else -> error("Renderer was registered without a content mapper: $rendererId")
        }

        val answerKey = activity.getJSONObject("answerKey")
        val evaluationType = answerKey.getString("evaluationType")
        require(evaluationType in renderer.expectedAnswerTypes) {
            "Evaluation type $evaluationType is not supported by $rendererId"
        }
        val expected = when (evaluationType) {
            "number_trace" -> ExpectedAnswer.NumberTrace(answerKey.getInt("expected"))
            "ordered_sequence" -> ExpectedAnswer.OrderedIds(answerKey.getJSONArray("expected").toStringList())
            "quantity_selection" -> ExpectedAnswer.QuantitySelection(answerKey.getInt("expected"))
            "unique_selection" -> {
                val expectedIds = answerKey.getJSONArray("expected").toStringList()
                require(expectedIds.isNotEmpty() && expectedIds.distinct().size == expectedIds.size) {
                    "unique_selection expected IDs must be non-empty and unique"
                }
                ExpectedAnswer.UniqueIds(expectedIds.toSet())
            }
            "numeric_value" -> ExpectedAnswer.NumericValue(
                buildSet {
                    add(answerKey.getInt("expected"))
                    answerKey.optJSONArray("acceptedAlternatives")?.let { alternatives ->
                        for (i in 0 until alternatives.length()) add(alternatives.getInt(i))
                    }
                },
            )
            "exact_choice" -> ExpectedAnswer.ExactChoice(
                buildSet {
                    add(answerKey.getString("expected"))
                    answerKey.optJSONArray("acceptedAlternatives")?.let { alternatives ->
                        for (i in 0 until alternatives.length()) add(alternatives.getString(i))
                    }
                },
            )
            "category_assignments" -> {
                val expectedJson = answerKey.getJSONObject("expected")
                val assignments = buildMap {
                    val keys = expectedJson.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        put(key, expectedJson.getString(key))
                    }
                }
                ExpectedAnswer.CategoryAssignments(assignments)
            }
            else -> error("Unsupported evaluation type: $evaluationType")
        }

        val instruction = activity.getJSONObject("instruction")
        val feedback = activity.getJSONObject("feedback")
        val hints = activity.getJSONArray("hints").let { items ->
            (0 until items.length())
                .map { items.getJSONObject(it) }
                .sortedBy { it.getInt("level") }
                .map { it.getString("textFa") }
        }
        val sourceTrace = activity.optJSONObject("sourceTrace")

        return ActivityTask(
            activityId = activity.getString("activityId"),
            lessonTitleFa = lessonTitle,
            lessonId = lessonId,
            objectiveFa = activity.optString("objective"),
            relatedSections = sourceTrace?.optJSONArray("sectionNumbers")?.intList()
                ?: sourceTrace?.optJSONArray("sections")?.intList().orEmpty(),
            responseMode = interaction.getString("responseMode"),
            activityVersion = activity.optInt("version", 1),
            skillIds = activity.getJSONArray("skillIds").toStringList(),
            instructionFa = instruction.getString("textFa"),
            prompt = prompt,
            expectedAnswer = expected,
            hintsFa = hints,
            correctFeedbackFa = feedback.getString("correctTextFa"),
            incorrectFeedbackFa = feedback.getString("incorrectTextFa"),
            explanationFa = feedback.optString("explanationFa").takeIf { it.isNotBlank() },
            stageId = activity.optString("stageId", "guided_practice"),
            componentIds = activity.optJSONArray("componentIds")?.toStringList().orEmpty(),
            sourceTracePages = sourceTrace?.optJSONArray("printedPages")?.intList().orEmpty(),
            audioAssetId = instruction.optString("audioAssetId").takeIf { it.isNotBlank() && it != "null" },
        )
    }

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).map { getString(it) }

    private fun JSONArray.intList(): List<Int> =
        (0 until length()).map { getInt(it) }

    private fun JSONArray.stringField(field: String): List<String> =
        (0 until length()).map { getJSONObject(it).getString(field) }

    private fun JSONObject.optIntArray(field: String): List<Int>? {
        val array = optJSONArray(field) ?: return null
        return (0 until array.length()).map { array.getInt(it) }
    }

    companion object {
        private const val ASSET_NAME = "pilot_pack_01.sample.json"
    }
}
