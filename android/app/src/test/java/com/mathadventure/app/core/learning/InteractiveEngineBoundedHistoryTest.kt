package com.mathadventure.app.core.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InteractiveEngineBoundedHistoryTest {
    @Test
    fun sortingEventTraceIsBoundedAcrossRepeatedSelectionAndResetChanges() {
        val state = DataSortingEngine.create(
            items = listOf(SortItem("item-1", "leaf.token", "برگ", "green")),
            categories = listOf(SortCategory("green", "سبز"), SortCategory("other", "سایر")),
        )
        val selected = (1..150).fold(state) { current, _ ->
            DataSortingEngine.selectItem(current, "item-1")
        }
        assertEquals(100, selected.eventTrace.size)
        assertEquals("deselect:item-1", selected.eventTrace.last())

        val reset = (1..150).fold(state) { current, _ -> DataSortingEngine.reset(current) }
        assertEquals(100, reset.eventTrace.size)
        assertEquals("reset", reset.eventTrace.last())
    }

    @Test
    fun objectAndShapeUndoHistoriesAreBounded() {
        val objectState = (1..60).fold(ObjectManipulationEngine.createCombine(1, 0)) { current, _ ->
            ObjectManipulationEngine.moveBetweenGroups(current, "first-0")
        }
        assertEquals(40, objectState.undoSnapshots.size)

        var removalState = ObjectManipulationEngine.createRemoval(1)
        repeat(60) { iteration ->
            removalState = ObjectManipulationEngine.remove(removalState, "item-0")
            assertTrue(removalState.undoSnapshots.size <= 40)
            removalState = ObjectManipulationEngine.restoreRemoved(removalState, "item-0")
            assertEquals(minOf((iteration + 1) * 2, 40), removalState.undoSnapshots.size)
        }

        val shapeState = (1..60).fold(ShapeConstructionState(setOf("point-1"))) { current, _ ->
            ShapeConstructionEngine.toggle(current, "point-1")
        }
        assertEquals(40, shapeState.undoHistory.size)
    }
}
