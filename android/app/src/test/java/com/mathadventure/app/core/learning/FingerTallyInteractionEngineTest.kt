package com.mathadventure.app.core.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test

class FingerTallyInteractionEngineTest {
    @Test
    fun anyFingerCanBeClosedAndTheRemainingCountIsDerivedFromTheWholeHand() {
        var state = FingerTallyInteractionEngine.create(targetClosedCount = 3)
        state = FingerTallyInteractionEngine.toggleFinger(state, 4)
        state = FingerTallyInteractionEngine.toggleFinger(state, 1)
        state = FingerTallyInteractionEngine.toggleFinger(state, 3)

        assertEquals(3, state.closedFingerCount)
        assertEquals(2, state.remainingFingerCount)
        assertTrue(state.fingerSelectionComplete)
        assertFalse(FingerTallyInteractionEngine.isCorrect(state))
    }

    @Test
    fun tallyCannotBeBuiltUntilTheRequestedFingersAreClosed() {
        val state = FingerTallyInteractionEngine.create(targetClosedCount = 2)
        assertEquals(state, FingerTallyInteractionEngine.addTally(state))
        assertEquals(state, FingerTallyInteractionEngine.removeTally(state))
    }

    @Test
    fun changingFingerSelectionClearsPreviousTallyMarks() {
        var state = FingerTallyInteractionEngine.create(targetClosedCount = 3)
        listOf(4, 1, 3).forEach { state = FingerTallyInteractionEngine.toggleFinger(state, it) }
        state = FingerTallyInteractionEngine.addTally(state)
        state = FingerTallyInteractionEngine.addTally(state)
        assertTrue(FingerTallyInteractionEngine.isCorrect(state))

        state = FingerTallyInteractionEngine.toggleFinger(state, 4)
        assertEquals(2, state.closedFingerCount)
        assertEquals(0, state.tallyCount)
        assertFalse(state.fingerSelectionComplete)
        assertFalse(FingerTallyInteractionEngine.isCorrect(state))
    }

    @Test
    fun allClosedFingersAreRepresentedByAnEmptyTallyWithoutAnAddedZeroMark() {
        var state = FingerTallyInteractionEngine.create(targetClosedCount = 5)
        repeat(5) { index -> state = FingerTallyInteractionEngine.toggleFinger(state, index) }

        assertEquals(0, state.remainingFingerCount)
        assertTrue(state.fingerSelectionComplete)
        assertEquals(0, state.tallyCount)
        assertTrue(TallyEngine.groupsOfFive(0).isEmpty())
        assertEquals(state, FingerTallyInteractionEngine.addTally(state))
        assertTrue(FingerTallyInteractionEngine.isCorrect(state))
    }

    @Test
    fun invalidFingerIndexDoesNotChangeTheStateAndResetRestoresTheOpenHand() {
        val initial = FingerTallyInteractionEngine.create(targetClosedCount = 1)
        assertEquals(initial, FingerTallyInteractionEngine.toggleFinger(initial, 5))

        val changed = FingerTallyInteractionEngine.toggleFinger(initial, 2)
        val reset = FingerTallyInteractionEngine.reset(changed)
        assertNotSame(changed, reset)
        assertEquals(0, reset.closedFingerCount)
        assertEquals(5, reset.remainingFingerCount)
        assertEquals(0, reset.tallyCount)
    }
}
