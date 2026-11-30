package com.dailyhishab.app

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.max

object PdfExporter {

    private const val PAGE_W = 595   // A4 @ 72dpi
    private const val PAGE_H = 842
    private const val MARGIN = 40f
    private const val BOTTOM_LIMIT = 792f

    fun export(context: Context, year: Int, month: Int): File {
        val title = Dates.monthName(year, month)
        val doc = PdfDocument()

        val green = Color.rgb(0, 109, 59)
        val red = Color.rgb(186, 26, 26)
        val dark = Color.rgb(25, 28, 26)
        val gray = Color.rgb(64, 73, 67)

        val pTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dark; textSize = 20f; typeface = Typeface.DEFAULT_BOLD
        }
        val pBrand = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = green; textSize = 12f; typeface = Typeface.DEFAULT_BOLD
        }
        val pH2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = green; textSize = 13f; typeface = Typeface.DEFAULT_BOLD
        }
        val pText = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gray; textSize = 11f }
        val pVal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dark; textSize = 11f; typeface = Typeface.DEFAULT_BOLD
        }
        val pLine = Paint().apply { strokeWidth = 1f; color = Color.rgb(227, 234, 229) }
        val pBox = Paint().apply { color = Color.rgb(246, 250, 247) }

        var pageNo = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNo).create())
        var y = 60f

        fun newPageIfNeeded(needed: Float) {
            if (y + needed > BOTTOM_LIMIT) {
                doc.finishPage(page)
                pageNo++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNo).create())
                y = 60f
            }
        }

        // ---- Header ----
        page.canvas.drawText("Daily Hishab", MARGIN, y, pBrand)
        y += 24f
        page.canvas.drawText("Monthly Summary - $title", MARGIN, y, pTitle)
        y += 8f
        val now = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.ENGLISH)
            .format(Calendar.getInstance().time)
        page.canvas.drawText("Generated: $now", MARGIN, y, pText)
        y += 24f

        // ---- Summary boxes ----
        val (income, expense) = Repo.monthTotals(year, month)
        val net = income - expense
        val boxW = (PAGE_W - MARGIN * 2 - 20f) / 3f

        fun box(x: Float, label: String, value: String, valueColor: Int) {
            page.canvas.drawRect(x, y, x + boxW, y + 52f, pBox)
            page.canvas.drawText(label, x + 10f, y + 18f, pText)
            val pv = Paint(pVal).apply { color = valueColor }
            page.canvas.drawText(value, x + 10f, y + 38f, pv)
        }

        box(MARGIN, "Income", Money.formatPlain(income), green)
        box(MARGIN + boxW + 10f, "Expense", Money.formatPlain(expense), red)
        box(MARGIN + (boxW + 10f) * 2f, "Net saved", Money.formatPlain(net), if (net >= 0) green else red)
        y += 76f

        fun sectionHeader(s: String) {
            newPageIfNeeded(60f)
            page.canvas.drawText(s, MARGIN, y, pH2)
            y += 10f
            page.canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, pLine)
            y += 14f
        }

        // ---- Category breakdown ----
        sectionHeader("Where the money went")
        val cats = Repo.categoryTotals(year, month, "expense")
        if (cats.isEmpty()) {
            page.canvas.drawText("No expenses this month.", MARGIN, y, pText)
            y += 18f
        } else {
            val total = max(cats.sumOf { it.total }, 1L)
            cats.forEach { ct ->
                newPageIfNeeded(20f)
                page.canvas.drawText(ct.name, MARGIN, y, pVal)
                val pct = ((ct.total * 100) / total).toInt()
                val label = Money.formatPlain(ct.total) + "  (" + pct + "%)"
                val w = pVal.measureText(label)
                page.canvas.drawText(label, PAGE_W - MARGIN - w, y, pVal)
                y += 16f
            }
        }
        y += 10f

        // ---- Account breakdown ----
        sectionHeader("By account")
        val accounts = Repo.accountTotals(year, month)
        val accountRows = Accounts.all.mapNotNull { (name, _) ->
            accounts[name]?.let { name to it }
        }.filter { it.second.second > 0 }
        if (accountRows.isEmpty()) {
            page.canvas.drawText("No activity this month.", MARGIN, y, pText)
            y += 18f
        } else {
            accountRows.forEach { (name, totals) ->
                newPageIfNeeded(20f)
                page.canvas.drawText(name, MARGIN, y, pVal)
                val label = "in " + Money.formatPlain(totals.first) +
                    "   out " + Money.formatPlain(totals.second)
                val w = pText.measureText(label)
                page.canvas.drawText(label, PAGE_W - MARGIN - w, y, pText)
                y += 16f
            }
        }
        y += 10f

        // ---- Transactions ----
        sectionHeader("Transactions")
        val txns = Repo.monthTxns(year, month)
        if (txns.isEmpty()) {
            page.canvas.drawText("No transactions this month.", MARGIN, y, pText)
            y += 18f
        } else {
            txns.forEach { t ->
                newPageIfNeeded(18f)
                val day = if (t.date.length >= 10) t.date.substring(8, 10) else t.date
                page.canvas.drawText(day, MARGIN, y, pText)
                page.canvas.drawText(t.category, MARGIN + 30f, y, pVal)
                val sub = t.account + if (t.note.isNotBlank()) " - " + t.note else ""
                page.canvas.drawText(sub, MARGIN + 160f, y, pText)
                val amt = (if (t.type == "income") "+" else "-") + Money.formatPlain(t.amount)
                val w = pVal.measureText(amt)
                page.canvas.drawText(amt, PAGE_W - MARGIN - w, y, pVal)
                y += 16f
            }
        }

        doc.finishPage(page)

        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "DailyHishab_" + title.replace(" ", "_") + ".pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }
}
