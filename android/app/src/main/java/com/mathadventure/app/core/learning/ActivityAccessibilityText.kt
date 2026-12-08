package com.mathadventure.app.core.learning

/**
 * Persian spoken labels for visuals that would otherwise be exposed as repeated decorative glyphs.
 * These labels describe visible learning material without revealing a target answer.
 */
object ActivityAccessibilityText {
    fun countTokens(count: Int): String = "${count.toPersianDigits()} مهره"

    fun countableObjectLabel(objectNameFa: String = "مهره"): String = objectNameFa

    fun objectSet(label: String, count: Int, objectNameFa: String = "مهره"): String =
        "$label، ${count.toPersianDigits()} $objectNameFa"

    fun countSequenceObjectLabel(oneBasedIndex: Int, objectNameFa: String = "مهره"): String =
        "$objectNameFa شماره ${oneBasedIndex.toPersianDigits()}"

    fun countSequenceObjectState(isCounted: Boolean): String =
        if (isCounted) "شمرده شده" else "هنوز شمرده نشده"

    fun tallyDecreaseAction(rowLabelFa: String): String = "کم‌کردن یک نشانه از ردیف $rowLabelFa"

    fun tallyIncreaseAction(rowLabelFa: String): String = "افزودن یک نشانه به ردیف $rowLabelFa"

    fun gridCellLabel(rowLabelFa: String, oneBasedIndex: Int): String =
        "$rowLabelFa، خانهٔ ${oneBasedIndex.toPersianDigits()}"

    fun objectInGroupLabel(oneBasedIndex: Int, groupLabelFa: String): String =
        "$groupLabelFa، مهرهٔ شماره ${oneBasedIndex.toPersianDigits()}"

    fun objectActionLabel(actionFa: String, oneBasedIndex: Int): String =
        "$actionFa مهرهٔ شماره ${oneBasedIndex.toPersianDigits()}"

    fun shapePointLabel(row: Int, column: Int): String =
        "نقطهٔ ردیف ${row.toPersianDigits()} ستون ${column.toPersianDigits()}"

    /** Describes the visible quantities but intentionally does not announce the remainder (the answer). */
    fun removedObjects(totalCount: Int, removedCount: Int): String {
        require(totalCount >= 0 && removedCount in 0..totalCount)
        return "از ${totalCount.toPersianDigits()} مهره، ${removedCount.toPersianDigits()} مهره برداشته شده‌اند."
    }

    /** Describes folded fingers without announcing how many remain (the answer). */
    fun removedFingers(totalCount: Int, foldedCount: Int): String {
        require(totalCount in 1..10 && foldedCount in 0..totalCount)
        return "از ${totalCount.toPersianDigits()} انگشت، ${foldedCount.toPersianDigits()} انگشت خم شده‌اند."
    }

    private fun Int.toPersianDigits(): String = toString().map { digit ->
        if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
    }.joinToString(separator = "")
}
