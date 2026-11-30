package com.mathadventure.app.core.learning

import org.junit.Test

fun runActivityAccessibilityTextChecks() {
    check(ActivityAccessibilityText.countTokens(0) == "۰ مهره")
    check(ActivityAccessibilityText.countTokens(12) == "۱۲ مهره")
    check(ActivityAccessibilityText.countableObjectLabel() == "مهره")
    check(ActivityAccessibilityText.objectSet("گروه اول", 3) == "گروه اول، ۳ مهره")
    check(ActivityAccessibilityText.countSequenceObjectLabel(4) == "مهره شماره ۴")
    check(ActivityAccessibilityText.countSequenceObjectState(false) == "هنوز شمرده نشده")
    check(ActivityAccessibilityText.countSequenceObjectState(true) == "شمرده شده")
    check(ActivityAccessibilityText.tallyDecreaseAction("قرمز") == "کم‌کردن یک نشانه از ردیف قرمز")
    check(ActivityAccessibilityText.tallyIncreaseAction("قرمز") == "افزودن یک نشانه به ردیف قرمز")
    check(ActivityAccessibilityText.gridCellLabel("گل‌ها", 2) == "گل‌ها، خانهٔ ۲")
    check(ActivityAccessibilityText.objectInGroupLabel(3, "گروه دوم") == "گروه دوم، مهرهٔ شماره ۳")
    check(ActivityAccessibilityText.objectActionLabel("برداشتن", 1) == "برداشتن مهرهٔ شماره ۱")
    check(ActivityAccessibilityText.shapePointLabel(2, 3) == "نقطهٔ ردیف ۲ ستون ۳")
    val removalDescription = ActivityAccessibilityText.removedObjects(7, 2)
    check(removalDescription == "از ۷ مهره، ۲ مهره برداشته شده‌اند.")
    check("۵" !in removalDescription && "باقی مانده" !in removalDescription) {
        "Removal semantics must not reveal the remainder that the child is asked to find"
    }
    check(ActivityAccessibilityText.removedObjects(0, 0) == "از ۰ مهره، ۰ مهره برداشته شده‌اند.")
    check(runCatching { ActivityAccessibilityText.removedObjects(2, 3) }.isFailure)
    println("Activity Accessibility Text: PASS")
}

class ActivityAccessibilityTextTest {
    @Test
    fun descriptionsUsePersianDigitsAndDescribeGroupsAsSingleConcepts() {
        runActivityAccessibilityTextChecks()
    }
}
