package com.mathadventure.app.core.learning

import org.junit.Test

fun runActivityAccessibilityTextLegacyChecks() {
    check(ActivityAccessibilityText.countTokens(0) == "۰ مهره")
    check(ActivityAccessibilityText.countTokens(12) == "۱۲ مهره")
    check(ActivityAccessibilityText.countableObjectLabel() == "مهره")
    check(ActivityAccessibilityText.objectSet("گروه اول", 3) == "گروه اول، ۳ مهره")
    check(ActivityAccessibilityText.countSequenceObjectLabel(4) == "مهره شماره ۴")
    check(ActivityAccessibilityText.countSequenceObjectState(false) == "هنوز شمرده نشده")
    check(ActivityAccessibilityText.countSequenceObjectState(true) == "شمرده شده")
    val removalDescription = ActivityAccessibilityText.removedObjects(7, 2)
    check(removalDescription == "از ۷ مهره، ۲ مهره برداشته شده‌اند.")
    check("۵" !in removalDescription && "باقی مانده" !in removalDescription) {
        "Removal semantics must not reveal the remainder that the child is asked to find"
    }
    check(ActivityAccessibilityText.removedObjects(0, 0) == "از ۰ مهره، ۰ مهره برداشته شده‌اند.")
    val fingerRemovalDescription = ActivityAccessibilityText.removedFingers(7, 2)
    check(fingerRemovalDescription == "از ۷ انگشت، ۲ انگشت خم شده‌اند.")
    check("۵" !in fingerRemovalDescription) { "Finger removal semantics must not reveal the answer." }
    check(runCatching { ActivityAccessibilityText.removedFingers(11, 2) }.isFailure)
    check(runCatching { ActivityAccessibilityText.removedObjects(2, 3) }.isFailure)
    println("Activity Accessibility Text: PASS")
}

class ActivityAccessibilityTextLegacyRegressionTest {
    @Test
    fun legacyAccessibilityDescriptionsRetainTheirAssertions() {
        runActivityAccessibilityTextLegacyChecks()
    }
}
