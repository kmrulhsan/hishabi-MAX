package com.dailyhishab.app

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object Dates {

    fun today(): String {
        val c = Calendar.getInstance()
        return String.format(
            Locale.US, "%04d-%02d-%02d",
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    fun currentMonth(): Int = Calendar.getInstance().get(Calendar.MONTH) + 1

    fun monthStart(year: Int, month: Int): String =
        String.format(Locale.US, "%04d-%02d-01", year, month)

    fun monthEnd(year: Int, month: Int): String {
        val c = Calendar.getInstance()
        c.clear()
        c.set(year, month - 1, 1)
        val last = c.getActualMaximum(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, last)
    }

    fun monthName(year: Int, month: Int): String {
        val c = Calendar.getInstance()
        c.clear()
        c.set(year, month - 1, 1)
        return SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(c.time)
    }
}
