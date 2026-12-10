package com.mathadventure.app.ui

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performScrollTo

/**
 * Scroll only when a test target is not already in the visible viewport.
 *
 * Compose's performScrollTo requires an ancestor with ScrollSemanticsAction.
 * If the whole stage fits in the viewport, no scroll action is exposed and
 * an unconditional performScrollTo incorrectly fails even for visible nodes.
 */
internal fun SemanticsNodeInteraction.scrollIntoViewIfNeeded(): SemanticsNodeInteraction {
    return try {
        assertIsDisplayed()
        this
    } catch (_: AssertionError) {
        performScrollTo()
        this
    }
}
