package com.dailyhishab.app

import kotlin.math.abs
import kotlin.math.roundToLong

object Money {

    private val bn = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
    )

    /** South-Asian grouping: last 3 digits, then pairs — 1234567 -> 12,34,567 */
    private fun group(intPart: String): String {
        if (intPart.length <= 3) return intPart
        val last3 = intPart.takeLast(3)
        var rest = intPart.dropLast(3)
        val parts = mutableListOf<String>()
        while (rest.length > 2) {
            parts.add(0, rest.takeLast(2))
            rest = rest.dropLast(2)
        }
        if (rest.isNotEmpty()) parts.add(0, rest)
        return (parts + last3).joinToString(",")
    }

    /** ৳ with Bangla digits and South-Asian grouping, e.g. ৳১২,৩৪৫.৭৫ */
    fun format(poisha: Long): String {
        val negative = poisha < 0
        val a = abs(poisha)
        val s = group((a / 100).toString()) + "." + (a % 100).toString().padStart(2, '0')
        val bnDigits = s.map { bn[it] ?: it }.joinToString("")
        return (if (negative) "-৳" else "৳") + bnDigits
    }

    /** Western digits, for the exported PDF (PDF fonts have no Bengali glyphs). e.g. Tk 12,345.75 */
    fun formatPlain(poisha: Long): String {
        val negative = poisha < 0
        val a = abs(poisha)
        return (if (negative) "-Tk " else "Tk ") +
            group((a / 100).toString()) + "." + (a % 100).toString().padStart(2, '0')
    }

    /** Parses user input into poisha. Returns null when invalid. */
    fun parse(text: String): Long? {
        val cleaned = text.trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        val d = cleaned.toDoubleOrNull() ?: return null
        if (d <= 0.0 || d >= 1_000_000_000.0) return null
        return (d * 100).roundToLong()
    }
}
