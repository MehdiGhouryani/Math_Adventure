package com.mathadventure.app.core.learning

/** Stable IDs used by authored content packs. Unknown IDs must fail closed. */
data class ActivityRendererDefinition(
    val rendererId: String,
    val supportedResponseModes: Set<String>,
    val expectedAnswerTypes: Set<String>,
)

object ActivityRendererRegistry {
    private val definitions = listOf(
        ActivityRendererDefinition("count_objects", setOf("tap_select"), setOf("unique_selection", "numeric_value")),
        ActivityRendererDefinition("trace_number", setOf("draw_trace"), setOf("number_trace")),
        ActivityRendererDefinition("make_quantity", setOf("tap_sequence"), setOf("quantity_selection")),
        ActivityRendererDefinition("match_one_to_one", setOf("pair_select"), setOf("exact_choice")),
        ActivityRendererDefinition("shape_classify", setOf("tap_select_target"), setOf("category_assignments")),
        ActivityRendererDefinition("number_bonds", setOf("tap_sequence"), setOf("exact_choice")),
        ActivityRendererDefinition("grid_pattern_continue", setOf("tap_sequence"), setOf("exact_choice")),
        ActivityRendererDefinition("continue_pattern", setOf("tap_select"), setOf("exact_choice")),
        ActivityRendererDefinition("compare_sets", setOf("tap_select"), setOf("exact_choice")),
        ActivityRendererDefinition("equality_symbol", setOf("tap_select"), setOf("exact_choice")),
        ActivityRendererDefinition("compare_lengths", setOf("tap_select"), setOf("exact_choice")),
        ActivityRendererDefinition("sort_lengths", setOf("tap_sequence"), setOf("ordered_sequence")),
        ActivityRendererDefinition("measure_length", setOf("tap_select"), setOf("numeric_value")),
        ActivityRendererDefinition("number_neighbor", setOf("tap_select"), setOf("numeric_value")),
        ActivityRendererDefinition("combine_groups", setOf("tap_select"), setOf("numeric_value")),
        ActivityRendererDefinition("were_went_remained", setOf("tap_sequence"), setOf("exact_choice")),
        ActivityRendererDefinition("remove_objects", setOf("tap_select"), setOf("numeric_value")),
        ActivityRendererDefinition("data_grid", setOf("tap_select"), setOf("numeric_value")),
        ActivityRendererDefinition("number_grid_complete", setOf("tap_select"), setOf("numeric_value")),
        ActivityRendererDefinition("number_columns", setOf("tap_select"), setOf("numeric_value")),
        ActivityRendererDefinition("shape_question", setOf("tap_select"), setOf("exact_choice")),
        ActivityRendererDefinition("symmetry_complete", setOf("tap_select"), setOf("unique_selection")),
        ActivityRendererDefinition("story_choice", setOf("tap_select"), setOf("exact_choice")),
        ActivityRendererDefinition("category_sort", setOf("tap_select", "tap_select_target"), setOf("exact_choice", "category_assignments")),
    ).associateBy { it.rendererId }

    fun find(rendererId: String): ActivityRendererDefinition? = definitions[rendererId]

    fun require(rendererId: String): ActivityRendererDefinition =
        find(rendererId) ?: error("Unsupported activity renderer: $rendererId")

    fun all(): List<ActivityRendererDefinition> = definitions.values.toList()
}
