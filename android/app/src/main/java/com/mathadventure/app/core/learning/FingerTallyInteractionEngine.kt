package com.mathadventure.app.core.learning

/** Ephemeral interaction state for the Section 5 page 33 QA preview. */
data class FingerTallyInteractionState(
    val targetClosedCount: Int,
    val fingerCount: Int = 5,
    val closedFingerMask: Int = 0,
    val tallyCount: Int = 0,
) {
    init {
        require(fingerCount in 1..5)
        require(targetClosedCount in 0..fingerCount)
        require(closedFingerMask in 0 until (1 shl fingerCount))
        require(tallyCount in 0..remainingFingerCount)
    }

    val closedFingerCount: Int
        get() = Integer.bitCount(closedFingerMask)

    val remainingFingerCount: Int
        get() = fingerCount - closedFingerCount

    val fingerSelectionComplete: Boolean
        get() = closedFingerCount == targetClosedCount
}

object FingerTallyInteractionEngine {
    fun create(targetClosedCount: Int, fingerCount: Int = 5): FingerTallyInteractionState =
        FingerTallyInteractionState(
            targetClosedCount = targetClosedCount,
            fingerCount = fingerCount,
        )

    /** Any finger may be toggled; changing the hand invalidates the previously built tally. */
    fun toggleFinger(state: FingerTallyInteractionState, fingerIndex: Int): FingerTallyInteractionState {
        if (fingerIndex !in 0 until state.fingerCount) return state
        return state.copy(
            closedFingerMask = state.closedFingerMask xor (1 shl fingerIndex),
            tallyCount = 0,
        )
    }

    fun addTally(state: FingerTallyInteractionState): FingerTallyInteractionState {
        if (!state.fingerSelectionComplete || state.tallyCount >= state.remainingFingerCount) return state
        return state.copy(tallyCount = state.tallyCount + 1)
    }

    fun removeTally(state: FingerTallyInteractionState): FingerTallyInteractionState {
        if (!state.fingerSelectionComplete || state.tallyCount == 0) return state
        return state.copy(tallyCount = state.tallyCount - 1)
    }

    fun reset(state: FingerTallyInteractionState): FingerTallyInteractionState =
        create(targetClosedCount = state.targetClosedCount, fingerCount = state.fingerCount)

    fun isCorrect(state: FingerTallyInteractionState): Boolean =
        state.fingerSelectionComplete && state.tallyCount == state.remainingFingerCount
}
