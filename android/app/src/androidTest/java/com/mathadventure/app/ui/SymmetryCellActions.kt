package com.mathadventure.app.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction

internal fun ComposeTestRule.showSymmetryCell(description: String): SemanticsNodeInteraction {
    val cell = onNodeWithContentDescription(description)
    val lesson = onNode(
        SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange) and
            hasAnyDescendant(hasContentDescription(description)),
    )
    // The cell can be clipped on both axes. Use its uncut position for the outer scroll.
    val target = cell.fetchSemanticsNode()
    val viewport = lesson.fetchSemanticsNode().boundsInRoot
    val dy = target.positionInRoot.y + target.size.height / 2f - viewport.center.y
    lesson.performSemanticsAction(SemanticsActions.ScrollBy) { scroll -> scroll(0f, dy) }
    waitForIdle()
    return cell.performScrollTo().assertIsDisplayed()
}
