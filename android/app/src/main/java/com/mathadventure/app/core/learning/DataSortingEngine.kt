package com.mathadventure.app.core.learning

private val DATA_SORT_ID_TOKEN = Regex("^[A-Za-z0-9_-]+$")

/** A stable, offline-first sorting interaction. Each item can be assigned to exactly one category. */
data class DataSortingSnapshot(
    val assignments: Map<String, String>,
    val selectedItemId: String?,
)

data class DataSortingState(
    val items: List<SortItem>,
    val categories: List<SortCategory>,
    val assignments: Map<String, String> = emptyMap(),
    val selectedItemId: String? = null,
    val undoHistory: List<DataSortingSnapshot> = emptyList(),
    val eventTrace: List<String> = emptyList(),
) {
    init {
        require(items.isNotEmpty())
        require(items.map { it.itemId }.distinct().size == items.size)
        require(items.all { it.itemId.matches(DATA_SORT_ID_TOKEN) }) { "Data sorting item IDs must use the compact-state token alphabet" }
        require(categories.size >= 2 && categories.map { it.categoryId }.distinct().size == categories.size)
        require(categories.all { it.categoryId.matches(DATA_SORT_ID_TOKEN) }) { "Data sorting category IDs must use the compact-state token alphabet" }
        require(assignments.keys.all { key -> items.any { it.itemId == key } })
        require(assignments.values.all { value -> categories.any { it.categoryId == value } })
        require(selectedItemId == null || items.any { it.itemId == selectedItemId })
    }

    val isComplete: Boolean get() = assignments.keys.size == items.size
    val assignedCount: Int get() = assignments.size
}

object DataSortingEngine {
    private const val MAX_UNDO_HISTORY = 40
    private const val MAX_EVENT_TRACE = 100

    fun create(items: List<SortItem>, categories: List<SortCategory>): DataSortingState =
        DataSortingState(items = items, categories = categories)

    /** Tap once to select an item; tap it again to cancel selection. Assigned items may be moved. */
    fun selectItem(state: DataSortingState, itemId: String): DataSortingState {
        if (state.items.none { it.itemId == itemId }) return state
        val next = if (state.selectedItemId == itemId) null else itemId
        return state.copy(selectedItemId = next, eventTrace = (state.eventTrace + if (next == null) "deselect:$itemId" else "select:$itemId").takeLast(MAX_EVENT_TRACE))
    }

    /** Assigns the selected item to a category, or moves it when it was already placed elsewhere. */
    fun assignSelected(state: DataSortingState, categoryId: String): DataSortingState {
        val itemId = state.selectedItemId ?: return state
        if (state.categories.none { it.categoryId == categoryId }) return state
        if (state.assignments[itemId] == categoryId) {
            return state.copy(selectedItemId = null, eventTrace = (state.eventTrace + "keep:$itemId:$categoryId").takeLast(MAX_EVENT_TRACE))
        }
        val snapshot = DataSortingSnapshot(state.assignments.toMap(), state.selectedItemId)
        return state.copy(
            assignments = state.assignments + (itemId to categoryId),
            selectedItemId = null,
            undoHistory = (state.undoHistory + snapshot).takeLast(MAX_UNDO_HISTORY),
            eventTrace = (state.eventTrace + "assign:$itemId:$categoryId").takeLast(MAX_EVENT_TRACE),
        )
    }

    fun moveItem(state: DataSortingState, itemId: String, categoryId: String): DataSortingState =
        assignSelected(selectItem(state, itemId), categoryId)

    fun undo(state: DataSortingState): DataSortingState {
        val last = state.undoHistory.lastOrNull() ?: return state
        return state.copy(
            assignments = last.assignments,
            selectedItemId = last.selectedItemId,
            undoHistory = state.undoHistory.dropLast(1),
            eventTrace = (state.eventTrace + "undo").takeLast(MAX_EVENT_TRACE),
        )
    }

    fun reset(state: DataSortingState): DataSortingState {
        if (state.assignments.isEmpty() && state.selectedItemId == null) {
            return state.copy(eventTrace = (state.eventTrace + "reset").takeLast(MAX_EVENT_TRACE))
        }
        return state.copy(
            assignments = emptyMap(),
            selectedItemId = null,
            undoHistory = (state.undoHistory + DataSortingSnapshot(state.assignments.toMap(), state.selectedItemId)).takeLast(MAX_UNDO_HISTORY),
            eventTrace = (state.eventTrace + "reset").takeLast(MAX_EVENT_TRACE),
        )
    }

    fun evaluate(state: DataSortingState): EvaluationResult = when {
        !state.isComplete -> EvaluationResult.INCOMPLETE
        state.assignments.keys != state.items.map { it.itemId }.toSet() -> EvaluationResult.INVALID
        state.assignments == state.items.associate { it.itemId to it.expectedCategoryId } -> EvaluationResult.CORRECT
        else -> EvaluationResult.INCORRECT
    }

    fun response(state: DataSortingState): ActivityResponse.CategoryAssignments =
        ActivityResponse.CategoryAssignments(state.assignments.toMap(), state.eventTrace.toList())

    /** Compact deterministic draft format. Version 2 also preserves Undo history across process death. */
    fun encodeDraft(state: DataSortingState): String {
        fun encodeAssignments(values: Map<String, String>): String = values.entries.sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value}" }
        fun encodeSnapshot(snapshot: DataSortingSnapshot): String =
            "${encodeAssignments(snapshot.assignments)}~${snapshot.selectedItemId.orEmpty()}"
        val history = state.undoHistory.joinToString(";") { encodeSnapshot(it) }
        val events = state.eventTrace.takeLast(100).joinToString(",")
        return "v2|s=${state.selectedItemId.orEmpty()}|a=${encodeAssignments(state.assignments)}|h=$history|e=$events"
    }

    fun restoreDraft(items: List<SortItem>, categories: List<SortCategory>, encoded: String?): DataSortingState {
        val initial = create(items, categories)
        if (encoded.isNullOrBlank() || !(encoded.startsWith("v1|") || encoded.startsWith("v2|"))) return initial
        val version = encoded.substringBefore('|')
        val fields = encoded.split('|').drop(1).mapNotNull { field ->
            val index = field.indexOf('=')
            if (index < 0) null else field.substring(0, index) to field.substring(index + 1)
        }.toMap()
        val validItemIds = items.map { it.itemId }.toSet()
        val validCategoryIds = categories.map { it.categoryId }.toSet()
        fun decodeAssignments(value: String): Map<String, String> = value.split(',')
            .filter(String::isNotBlank)
            .mapNotNull { pair ->
                val parts = pair.split(':', limit = 2)
                if (parts.size == 2 && parts[0] in validItemIds && parts[1] in validCategoryIds) parts[0] to parts[1] else null
            }
            .distinctBy { it.first }
            .toMap()
        val assignments = decodeAssignments(fields["a"].orEmpty())
        val selected = fields["s"].orEmpty().takeIf { it in validItemIds }
        val trace = fields["e"].orEmpty().split(',').filter(String::isNotBlank).takeLast(100)
        val history = if (version == "v2") {
            fields["h"].orEmpty().split(';').filter(String::isNotBlank).takeLast(40).mapNotNull { token ->
                val parts = token.split('~', limit = 2)
                if (parts.size != 2) null else {
                    val previousAssignments = decodeAssignments(parts[0])
                    if (previousAssignments.size != parts[0].split(',').filter(String::isNotBlank).size) null
                    else DataSortingSnapshot(previousAssignments, parts[1].takeIf { it in validItemIds })
                }
            }
        } else emptyList()
        return initial.copy(
            assignments = assignments,
            selectedItemId = selected,
            undoHistory = history,
            eventTrace = trace,
        )
    }

    fun decodeResponse(encoded: String, items: List<SortItem>, categories: List<SortCategory>): ActivityResponse.CategoryAssignments {
        val restored = restoreDraft(items, categories, encoded)
        return response(restored)
    }

}
