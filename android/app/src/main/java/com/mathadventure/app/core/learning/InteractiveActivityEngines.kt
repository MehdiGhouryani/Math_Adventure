package com.mathadventure.app.core.learning

/** Pure, deterministic interaction state machines used by the native activity boards. */

data class PairingState(
    val leftCount: Int,
    val rightCount: Int,
    val pairs: Map<Int, Int> = emptyMap(),
) {
    init {
        require(leftCount >= 0 && rightCount >= 0)
        require(pairs.keys.all { it in 0 until leftCount })
        require(pairs.values.all { it in 0 until rightCount })
        require(pairs.size == pairs.keys.distinct().size)
        require(pairs.values.size == pairs.values.distinct().size)
    }

    val pairedCount: Int get() = pairs.size
    val unpairedLeft: List<Int> get() = (0 until leftCount).filterNot(pairs::containsKey)
    val unpairedRight: List<Int> get() = (0 until rightCount).filterNot(pairs.values::contains)
    val isComplete: Boolean get() = pairedCount == minOf(leftCount, rightCount)
    val comparison: String
        get() = when {
            unpairedLeft.isEmpty() && unpairedRight.isEmpty() -> "equal"
            unpairedLeft.isNotEmpty() -> "left_more"
            else -> "right_more"
        }
}

object PairingEngine {
    fun connect(state: PairingState, leftIndex: Int, rightIndex: Int): PairingState? {
        if (leftIndex !in 0 until state.leftCount || rightIndex !in 0 until state.rightCount) return null
        if (leftIndex in state.pairs || rightIndex in state.pairs.values) return null
        return state.copy(pairs = state.pairs + (leftIndex to rightIndex))
    }

    fun disconnect(state: PairingState, leftIndex: Int): PairingState =
        state.copy(pairs = state.pairs - leftIndex)

    fun reset(state: PairingState): PairingState = state.copy(pairs = emptyMap())
}

data class TallyBoardState(val counts: List<Int>, val maxPerCategory: Int = 10) {
    init {
        require(maxPerCategory >= 0)
        require(counts.all { it in 0..maxPerCategory })
    }

    fun countAt(index: Int): Int = counts.getOrElse(index) { 0 }
    fun groupsAt(index: Int): List<Int> = TallyEngine.groupsOfFive(countAt(index))
}

object TallyEngine {
    fun add(state: TallyBoardState, categoryIndex: Int): TallyBoardState = adjust(state, categoryIndex, 1)
    fun remove(state: TallyBoardState, categoryIndex: Int): TallyBoardState = adjust(state, categoryIndex, -1)

    fun adjust(state: TallyBoardState, categoryIndex: Int, delta: Int): TallyBoardState {
        if (categoryIndex !in state.counts.indices || delta !in -1..1 || delta == 0) return state
        val updated = (state.countAt(categoryIndex) + delta).coerceIn(0, state.maxPerCategory)
        return state.copy(counts = state.counts.toMutableList().also { it[categoryIndex] = updated })
    }

    /** Each full group of five is represented as four vertical marks crossed by a fifth. */
    fun groupsOfFive(count: Int): List<Int> {
        if (count <= 0) return emptyList()
        val groups = MutableList(count / 5) { 5 }
        if (count % 5 != 0) groups += count % 5
        return groups
    }

    fun isMatching(state: TallyBoardState, expectedCounts: List<Int>): Boolean =
        state.counts == expectedCounts && expectedCounts.all { it in 0..state.maxPerCategory }
}

data class ObjectManipulationState(
    val firstGroup: List<String>,
    val secondGroup: List<String>,
    val combinedGroup: List<String> = emptyList(),
    val removedItems: List<String> = emptyList(),
    val undoSnapshots: List<ObjectManipulationSnapshot> = emptyList(),
) {
    init {
        val all = firstGroup + secondGroup + combinedGroup + removedItems
        require(all.all(String::isNotBlank))
        require(all.size == all.distinct().size) { "An object may exist in only one tray" }
    }

    val remainingCount: Int get() = firstGroup.size + secondGroup.size + combinedGroup.size
    val totalCount: Int get() = remainingCount + removedItems.size
}

data class ObjectManipulationSnapshot(
    val firstGroup: List<String>,
    val secondGroup: List<String>,
    val combinedGroup: List<String>,
    val removedItems: List<String>,
)

object ObjectManipulationEngine {
    private const val MAX_UNDO_HISTORY = 40
    fun createCombine(firstCount: Int, secondCount: Int): ObjectManipulationState {
        require(firstCount >= 0 && secondCount >= 0)
        val first = (0 until firstCount).map { "first-$it" }
        val second = (0 until secondCount).map { "second-$it" }
        return ObjectManipulationState(first, second)
    }

    fun createRemoval(totalCount: Int): ObjectManipulationState {
        require(totalCount >= 0)
        return ObjectManipulationState(
            firstGroup = (0 until totalCount).map { "item-$it" },
            secondGroup = emptyList(),
        )
    }

    fun moveToCombined(state: ObjectManipulationState, itemId: String): ObjectManipulationState {
        if (itemId !in state.firstGroup && itemId !in state.secondGroup) return state
        return snapshot(state).let { previous ->
            state.copy(
                firstGroup = state.firstGroup - itemId,
                secondGroup = state.secondGroup - itemId,
                combinedGroup = state.combinedGroup + itemId,
                undoSnapshots = (state.undoSnapshots + previous).takeLast(MAX_UNDO_HISTORY),
            )
        }
    }

    /** Moves one object between the two source groups without duplicating or losing it. */
    fun moveBetweenGroups(state: ObjectManipulationState, itemId: String): ObjectManipulationState {
        if (itemId !in state.firstGroup && itemId !in state.secondGroup) return state
        val fromFirst = itemId in state.firstGroup
        val previous = snapshot(state)
        return if (fromFirst) {
            state.copy(
                firstGroup = state.firstGroup - itemId,
                secondGroup = state.secondGroup + itemId,
                undoSnapshots = (state.undoSnapshots + previous).takeLast(MAX_UNDO_HISTORY),
            )
        } else {
            state.copy(
                firstGroup = state.firstGroup + itemId,
                secondGroup = state.secondGroup - itemId,
                undoSnapshots = (state.undoSnapshots + previous).takeLast(MAX_UNDO_HISTORY),
            )
        }
    }

    /** Returns a combined object to the source tray encoded in its stable object ID. */
    fun returnToSourceGroup(state: ObjectManipulationState, itemId: String): ObjectManipulationState {
        if (itemId !in state.combinedGroup) return state
        val previous = snapshot(state)
        return when {
            itemId.startsWith("first-") -> state.copy(
                combinedGroup = state.combinedGroup - itemId,
                firstGroup = state.firstGroup + itemId,
                undoSnapshots = (state.undoSnapshots + previous).takeLast(MAX_UNDO_HISTORY),
            )
            itemId.startsWith("second-") -> state.copy(
                combinedGroup = state.combinedGroup - itemId,
                secondGroup = state.secondGroup + itemId,
                undoSnapshots = (state.undoSnapshots + previous).takeLast(MAX_UNDO_HISTORY),
            )
            else -> state
        }
    }

    fun combineAll(state: ObjectManipulationState): ObjectManipulationState {
        if (state.firstGroup.isEmpty() && state.secondGroup.isEmpty()) return state
        return state.copy(
            firstGroup = emptyList(),
            secondGroup = emptyList(),
            combinedGroup = state.combinedGroup + state.firstGroup + state.secondGroup,
            undoSnapshots = (state.undoSnapshots + snapshot(state)).takeLast(MAX_UNDO_HISTORY),
        )
    }

    fun remove(state: ObjectManipulationState, itemId: String): ObjectManipulationState {
        if (itemId !in state.firstGroup && itemId !in state.secondGroup && itemId !in state.combinedGroup) return state
        return state.copy(
            firstGroup = state.firstGroup - itemId,
            secondGroup = state.secondGroup - itemId,
            combinedGroup = state.combinedGroup - itemId,
            removedItems = state.removedItems + itemId,
            undoSnapshots = (state.undoSnapshots + snapshot(state)).takeLast(MAX_UNDO_HISTORY),
        )
    }

    fun undo(state: ObjectManipulationState): ObjectManipulationState {
        val previous = state.undoSnapshots.lastOrNull() ?: return state
        return state.copy(
            firstGroup = previous.firstGroup,
            secondGroup = previous.secondGroup,
            combinedGroup = previous.combinedGroup,
            removedItems = previous.removedItems,
            undoSnapshots = state.undoSnapshots.dropLast(1),
        )
    }

    /** Restores one removed object to the active tray while keeping a reversible history. */
    fun restoreRemoved(state: ObjectManipulationState, itemId: String): ObjectManipulationState {
        if (itemId !in state.removedItems) return state
        val previous = snapshot(state)
        return state.copy(
            firstGroup = state.firstGroup + itemId,
            removedItems = state.removedItems - itemId,
            undoSnapshots = (state.undoSnapshots + previous).takeLast(MAX_UNDO_HISTORY),
        )
    }

    fun resetCombine(state: ObjectManipulationState): ObjectManipulationState {
        val allIds = state.firstGroup + state.secondGroup + state.combinedGroup + state.removedItems
        val firstIds = allIds.filter { it.startsWith("first-") }.sortedBy { it.naturalIndex() }
        val secondIds = allIds.filter { it.startsWith("second-") }.sortedBy { it.naturalIndex() }
        return ObjectManipulationState(firstGroup = firstIds, secondGroup = secondIds)
    }

    fun resetRemoval(state: ObjectManipulationState): ObjectManipulationState =
        createRemoval(state.totalCount)

    private fun ObjectManipulationState.totalCountFromOrigins(): Int =
        (firstGroup + secondGroup + combinedGroup + removedItems).size

    private fun snapshot(state: ObjectManipulationState) = ObjectManipulationSnapshot(
        state.firstGroup, state.secondGroup, state.combinedGroup, state.removedItems,
    )

    private fun String.naturalIndex(): Int = substringAfterLast('-').toIntOrNull() ?: Int.MAX_VALUE
}

data class ShapeConstructionState(
    val availablePointIds: Set<String>,
    val selectedPointIds: List<String> = emptyList(),
    val undoHistory: List<List<String>> = emptyList(),
) {
    init {
        require(availablePointIds.none(String::isBlank))
        require(availablePointIds.size == availablePointIds.toList().distinct().size)
        require(selectedPointIds.distinct().size == selectedPointIds.size)
        require(availablePointIds.containsAll(selectedPointIds))
    }
}

object ShapeConstructionEngine {
    private const val MAX_UNDO_HISTORY = 40
    fun toggle(state: ShapeConstructionState, pointId: String): ShapeConstructionState {
        if (pointId !in state.availablePointIds) return state
        val next = if (pointId in state.selectedPointIds) state.selectedPointIds - pointId else state.selectedPointIds + pointId
        return state.copy(selectedPointIds = next, undoHistory = (state.undoHistory + listOf(state.selectedPointIds)).takeLast(MAX_UNDO_HISTORY))
    }

    fun undo(state: ShapeConstructionState): ShapeConstructionState {
        val previous = state.undoHistory.lastOrNull() ?: return state
        return state.copy(selectedPointIds = previous, undoHistory = state.undoHistory.dropLast(1))
    }

    fun reset(state: ShapeConstructionState): ShapeConstructionState = state.copy(
        selectedPointIds = emptyList(), undoHistory = emptyList(),
    )

    /** Shape validity depends on the selected point set, not tap order. */
    fun matches(state: ShapeConstructionState, expectedPointIds: Set<String>): Boolean =
        expectedPointIds.isNotEmpty() && state.selectedPointIds.toSet() == expectedPointIds
}
