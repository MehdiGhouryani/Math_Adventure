package com.mathadventure.app.data

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import com.mathadventure.app.data.content.SelectedGradeStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SelectedGradeStoreTest {
    @Test
    fun selectionPersistsUntilExplicitlyCleared() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences(SelectedGradeStore.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        val store = SelectedGradeStore(context)

        assertNull(store.getSelectedGradeId())
        store.selectGrade("grade-4")
        assertEquals("grade-4", store.getSelectedGradeId())

        // Constructing another store proves the value is stored outside a composable's state.
        assertEquals("grade-4", SelectedGradeStore(context).getSelectedGradeId())

        store.clearSelection()
        assertNull(store.getSelectedGradeId())
    }
}
