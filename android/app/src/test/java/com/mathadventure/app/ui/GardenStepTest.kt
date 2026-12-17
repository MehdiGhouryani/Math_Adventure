package com.mathadventure.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenStepTest {
    @Test fun onlyBijectionsCompleteTransfer() {
        var complete = 0
        repeat(7776) { code ->
            var remaining = code
            val slots = List(5) {
                val value = remaining % 6
                remaining /= 6
                value
            }
            val accepted = GardenStep.TRANSFER.ready(0, emptyList(), slots)
            assertEquals(0 !in slots && slots.distinct().size == 5, accepted)
            if (accepted) complete++
        }
        assertEquals(120, complete)
    }

    @Test fun noOverwriteNoDuplicateAndUndo() {
        val blank = List(5) { 0 }
        val placed = pairLeaf(blank, 2, 4)
        assertEquals(listOf(0, 0, 0, 0, 2), placed)
        assertEquals(placed, pairLeaf(placed, 3, 4))
        assertEquals(placed, pairLeaf(placed, 2, 0))
        assertEquals(placed, pairLeaf(placed, 6, 2))
        assertEquals(placed, pairLeaf(placed, 1, -1))
        assertEquals(blank, pairLeaf(placed, 0, 4))
    }

    @Test fun missingMiddleIsReversibleAndOralStageNeverScores() {
        val repair = GardenStep.REPAIR
        assertFalse(repair.ready(repair.initialMarks, emptyList()))
        assertTrue(repair.ready(repair.initialMarks xor 2, emptyList()))
        assertFalse(repair.ready(repair.initialMarks xor 1, emptyList()))
        assertTrue(GardenStep.SAY.ready(0, emptyList()))
    }
}
