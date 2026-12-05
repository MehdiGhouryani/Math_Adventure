package com.mathadventure.app.data.content

import android.content.Context
import android.content.SharedPreferences

/** Device-local learner preference; it is not an account or a child identity. */
class SelectedGradeStore(
    context: Context,
    private val preferences: SharedPreferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
) {
    fun getSelectedGradeId(): String? =
        preferences.getString(KEY_SELECTED_GRADE_ID, null)?.takeIf { it.isNotBlank() }

    fun selectGrade(gradeId: String) {
        require(gradeId.matches(Regex("grade-[1-6]"))) { "Invalid selected grade ID" }
        preferences.edit().putString(KEY_SELECTED_GRADE_ID, gradeId).apply()
    }

    fun clearSelection() {
        preferences.edit().remove(KEY_SELECTED_GRADE_ID).apply()
    }

    companion object {
        const val PREFERENCES_NAME = "learner_preferences_v1"
        const val KEY_SELECTED_GRADE_ID = "selected_grade_id"
    }
}
