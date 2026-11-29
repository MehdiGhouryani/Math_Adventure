package com.mathadventure.app.core.learning

import org.junit.Test

fun interactiveActivityEngineChecks() {
    // Pairing: a left/right item may participate in only one connection.
    val pairingStart = PairingState(leftCount = 3, rightCount = 3)
    val pair1 = PairingEngine.connect(pairingStart, 0, 2)!!
    check(pair1.pairedCount == 1 && !pair1.isComplete)
    check(PairingEngine.connect(pair1, 0, 1) == null) { "Left item must not be paired twice" }
    check(PairingEngine.connect(pair1, 1, 2) == null) { "Right item must not be paired twice" }
    val pair2 = PairingEngine.connect(pair1, 1, 0)!!
    val pair3 = PairingEngine.connect(pair2, 2, 1)!!
    check(pair3.isComplete && pair3.comparison == "equal")
    check(PairingEngine.disconnect(pair3, 1).pairedCount == 2)
    check(PairingEngine.reset(pair3).pairs.isEmpty())
    val unequal = PairingEngine.connect(PairingEngine.connect(PairingState(3, 2), 0, 0)!!, 1, 1)!!
    check(unequal.isComplete && unequal.comparison == "left_more")

    // Tally: edits are bounded and groups of five are represented accurately.
    var tally = TallyBoardState(listOf(0, 0), maxPerCategory = 9)
    repeat(7) { tally = TallyEngine.add(tally, 0) }
    check(tally.countAt(0) == 7)
    check(tally.groupsAt(0) == listOf(5, 2))
    repeat(20) { tally = TallyEngine.add(tally, 1) }
    check(tally.countAt(1) == 9)
    repeat(20) { tally = TallyEngine.remove(tally, 1) }
    check(tally.countAt(1) == 0)
    check(TallyEngine.isMatching(tally, listOf(7, 0)))
    check(!TallyEngine.isMatching(tally, listOf(6, 0)))

    // Object manipulation: transfer, combine, remove, undo and reset preserve every object once.
    var objects = ObjectManipulationEngine.createCombine(2, 3)
    val moved = objects.firstGroup.first()
    objects = ObjectManipulationEngine.moveBetweenGroups(objects, moved)
    check(moved in objects.secondGroup && moved !in objects.firstGroup)
    objects = ObjectManipulationEngine.undo(objects)
    check(moved in objects.firstGroup)
    objects = ObjectManipulationEngine.moveToCombined(objects, moved)
    check(moved in objects.combinedGroup && moved !in objects.firstGroup)
    objects = ObjectManipulationEngine.returnToSourceGroup(objects, moved)
    check(moved in objects.firstGroup && moved !in objects.combinedGroup)
    objects = ObjectManipulationEngine.moveToCombined(objects, moved)
    objects = ObjectManipulationEngine.combineAll(objects)
    check(objects.firstGroup.isEmpty() && objects.secondGroup.isEmpty())
    check(objects.combinedGroup.size == 5 && objects.remainingCount == 5)
    objects = ObjectManipulationEngine.remove(objects, objects.combinedGroup.first())
    check(objects.remainingCount == 4 && objects.removedItems.size == 1)
    val undone = ObjectManipulationEngine.undo(objects)
    check(undone.remainingCount == 5 && undone.removedItems.isEmpty())
    val crossMoved = ObjectManipulationEngine.moveBetweenGroups(ObjectManipulationEngine.createCombine(2, 3), "first-0")
    val crossReset = ObjectManipulationEngine.resetCombine(crossMoved)
    check(crossReset.firstGroup == listOf("first-0", "first-1"))
    check(crossReset.secondGroup == listOf("second-0", "second-1", "second-2"))
    val resetCombine = ObjectManipulationEngine.resetCombine(objects)
    check(resetCombine.firstGroup.size == 2 && resetCombine.secondGroup.size == 3)
    var removal = ObjectManipulationEngine.createRemoval(4)
    removal = ObjectManipulationEngine.remove(removal, "item-0")
    removal = ObjectManipulationEngine.remove(removal, "item-1")
    check(removal.remainingCount == 2)
    val restored = ObjectManipulationEngine.restoreRemoved(removal, "item-0")
    check(restored.remainingCount == 3 && "item-0" in restored.firstGroup && restored.removedItems.size == 1)
    check(ObjectManipulationEngine.undo(restored).remainingCount == 2)
    check(ObjectManipulationEngine.undo(removal).remainingCount == 3)
    check(ObjectManipulationEngine.resetRemoval(removal).remainingCount == 4)

    // Shape construction: point order does not affect a completed shape and undo is reversible.
    val shape = ShapeConstructionState(setOf("p00", "p02", "p22", "p20"))
    var constructed = ShapeConstructionEngine.toggle(shape, "p22")
    constructed = ShapeConstructionEngine.toggle(constructed, "p00")
    constructed = ShapeConstructionEngine.toggle(constructed, "p20")
    constructed = ShapeConstructionEngine.toggle(constructed, "p02")
    check(ShapeConstructionEngine.matches(constructed, setOf("p00", "p02", "p22", "p20")))
    check(ShapeConstructionEngine.undo(constructed).selectedPointIds.size == 3)
    check(ShapeConstructionEngine.reset(constructed).selectedPointIds.isEmpty())
    check(ShapeConstructionEngine.toggle(shape, "unknown") == shape)

    // Data sorting: each item has one target; moving and correcting are reversible and traceable.
    val sortingItems = listOf(
        SortItem("leaf_1", "leaf.token", "برگ", "leaves", "🍃"),
        SortItem("bird_1", "token.default", "پرنده", "animals", "🐦"),
        SortItem("tool_1", "bead.teal", "ابزار", "tools", "📐"),
    )
    val sortingCategories = listOf(SortCategory("leaves", "برگ‌ها"), SortCategory("animals", "جانوران"), SortCategory("tools", "ابزارها"))
    var sorting = DataSortingEngine.create(sortingItems, sortingCategories)
    sorting = DataSortingEngine.selectItem(sorting, "leaf_1")
    sorting = DataSortingEngine.assignSelected(sorting, "leaves")
    sorting = DataSortingEngine.selectItem(sorting, "bird_1")
    sorting = DataSortingEngine.assignSelected(sorting, "tools") // intentionally wrong, but editable
    check(DataSortingEngine.evaluate(sorting) == EvaluationResult.INCOMPLETE)
    sorting = DataSortingEngine.selectItem(sorting, "bird_1")
    sorting = DataSortingEngine.assignSelected(sorting, "animals")
    sorting = DataSortingEngine.selectItem(sorting, "tool_1")
    sorting = DataSortingEngine.assignSelected(sorting, "tools")
    check(DataSortingEngine.evaluate(sorting) == EvaluationResult.CORRECT)
    val encodedSorting = DataSortingEngine.encodeDraft(sorting)
    val restoredSorting = DataSortingEngine.restoreDraft(sortingItems, sortingCategories, encodedSorting)
    check(restoredSorting.assignments == sorting.assignments && restoredSorting.eventTrace == sorting.eventTrace)
    check(restoredSorting.undoHistory == sorting.undoHistory) // Undo survives process recreation.
    check(DataSortingEngine.response(restoredSorting).eventTrace.isNotEmpty())
    val undoAfterRestore = DataSortingEngine.undo(restoredSorting)
    check("tool_1" !in undoAfterRestore.assignments)
    val undoSorting = DataSortingEngine.undo(sorting)
    check("tool_1" !in undoSorting.assignments)
    val resetSorting = DataSortingEngine.reset(sorting)
    check(resetSorting.assignments.isEmpty() && resetSorting.undoHistory.isNotEmpty())
    val wrongSorting = DataSortingEngine.create(sortingItems, sortingCategories)
        .let { DataSortingEngine.moveItem(it, "leaf_1", "animals") }
    check(DataSortingEngine.evaluate(wrongSorting) == EvaluationResult.INCOMPLETE)

    println("INTERACTIVE ENGINES: PASS (pairing, tally, object transfer/remove/undo/reset, shape construction, multi-item data sorting)")
}

class InteractiveActivityEnginesLegacyRegressionTest {
    @Test
    fun legacyInteractiveEngineCasesRemainCovered() {
        interactiveActivityEngineChecks()
    }
}
