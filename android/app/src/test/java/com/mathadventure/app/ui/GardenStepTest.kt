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

    @Test fun versionedTransferRoundTripsAndKeepsSelection() {
        val saved = "qa.g1-counting-001.v2.draft1|TRANSFER|bead-04,bead-01,bead-03,bead-02|0|0|3|5,0,0,2,0|57f4105d"
        val draft = requireNotNull(GardenDraft.decode(saved))
        assertEquals(saved, draft.encode())
        assertEquals(3, draft.selectedLeaf)
        assertEquals(listOf(5, 0, 0, 2, 0), draft.pairs)
        assertFalse(draft.ready)
        assertEquals(draft, draft.advance())
        assertEquals(null, GardenDraft.decode(saved.dropLast(1)))
        assertEquals(null, GardenDraft.decode(saved.replace("draft1", "draft2")))
        assertEquals(null, GardenDraft.decode(saved.replace("5,0", "4,0")))
        assertEquals(null, GardenDraft.decode("x".repeat(193)))
    }

    @Test fun everyStepRestoresWithoutInventingProgress() {
        fun restore(draft: GardenDraft) = requireNotNull(GardenDraft.decode(draft.encode()))
        val touch = restore(GardenDraft()).advance()
        val partial = restore(touch.copy(beads = countingBeadIds.take(2)))
        assertEquals(partial, partial.advance())
        val model = restore(partial.copy(beads = countingBeadIds).advance())
        assertEquals(GardenStep.MODEL, model.step)
        val say = restore(model.copy(marks = 7, help = 2).advance())
        assertEquals(7, say.marks)
        assertEquals(0, say.help)
        val repair = restore(say.advance())
        assertEquals(5, repair.marks)
        val transfer = restore(repair.copy(marks = 7).advance())
        assertEquals(0, transfer.marks)
        val end = restore(transfer.copy(pairs = listOf(2, 3, 5, 4, 1)).advance())
        assertEquals(GardenStep.REFLECT, end.step)
        assertEquals(end, end.advance())
    }

    @Test fun invalidDraftsNeverReachDisk() {
        val transfer = GardenDraft(GardenStep.TRANSFER, countingBeadIds)
        listOf(
            transfer.copy(beads = emptyList()),
            transfer.copy(pairs = listOf(1, 1, 0, 0, 0)),
            transfer.copy(pairs = listOf(1, 0, 0, 0, 0), selectedLeaf = 1),
            transfer.copy(pairs = listOf(1, 0, 0, 0, 6)),
            transfer.copy(step = GardenStep.REFLECT),
            transfer.copy(step = GardenStep.SAY, marks = 1),
            transfer.copy(step = GardenStep.MODEL, marks = 8),
            transfer.copy(help = 1),
            transfer.copy(step = GardenStep.TOUCH, beads = listOf("bead-01", "bead-01")),
        ).forEach { assertTrue(runCatching { it.encode() }.isFailure) }
    }
}
