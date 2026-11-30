package com.dailyhishab.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.dailyhishab.app.databinding.ActivitySummaryBinding
import com.dailyhishab.app.databinding.ItemBreakdownBinding
import java.io.File
import kotlin.math.max

class SummaryActivity : AppCompatActivity() {

    private lateinit var b: ActivitySummaryBinding
    private var year = 0
    private var month = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Repo.init(this)
        b = ActivitySummaryBinding.inflate(layoutInflater)
        setContentView(b.root)

        year = intent.getIntExtra("year", Dates.currentYear())
        month = intent.getIntExtra("month", Dates.currentMonth())

        b.toolbar.setTitle(Dates.monthName(year, month))
        b.toolbar.setNavigationIcon(R.drawable.ic_back)
        b.toolbar.setNavigationOnClickListener { finish() }
        b.toolbar.inflateMenu(R.menu.menu_summary)
        b.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_export) {
                export()
                true
            } else {
                false
            }
        }

        b.rvTxns.layoutManager = LinearLayoutManager(this)
        b.rvTxns.adapter = TransactionAdapter { txn ->
            val sheet = AddTransactionSheet.newInstance(txn.id)
            sheet.savedCallback = { refresh() }
            sheet.show(supportFragmentManager, "edit_sheet")
        }
        refresh()
    }

    private fun refresh() {
        val (income, expense) = Repo.monthTotals(year, month)
        val net = income - expense

        b.tvMonth.text = Dates.monthName(year, month)
        b.tvIncome.text = Money.format(income)
        b.tvExpense.text = Money.format(expense)
        b.tvNet.text = Money.format(net)
        b.tvNet.setTextColor(
            ContextCompat.getColor(
                this, if (net >= 0) R.color.income_green else R.color.expense_red
            )
        )

        // Category breakdown (expenses)
        b.llCategories.removeAllViews()
        val cats = Repo.categoryTotals(year, month, "expense")
        if (cats.isEmpty()) {
            addEmptyText(b.llCategories, getString(R.string.no_expenses))
        } else {
            val maxVal = max(cats.maxOf { it.total }, 1L)
            cats.forEach {
                addBreakdownRow(
                    b.llCategories,
                    Categories.icon(it.name) + "  " + it.name,
                    it.total, maxVal
                )
            }
        }

        // Account breakdown (expenses)
        b.llAccounts.removeAllViews()
        val accounts = Repo.accountTotals(year, month)
        val accountRows = Accounts.all.mapNotNull { (name, icon) ->
            accounts[name]?.let { name to (icon to it) }
        }.filter { it.second.second.second > 0 }
        if (accountRows.isEmpty()) {
            addEmptyText(b.llAccounts, getString(R.string.no_activity))
        } else {
            val maxVal = max(accountRows.maxOf { it.second.second.second }, 1L)
            accountRows.forEach { (name, pair) ->
                addBreakdownRow(b.llAccounts, Accounts.icon(name) + "  " + name, pair.second.second, maxVal)
            }
        }

        (b.rvTxns.adapter as? TransactionAdapter)?.submit(Repo.monthTxns(year, month))
    }

    private fun addBreakdownRow(parent: LinearLayout, label: String, value: Long, maxVal: Long) {
        val row = ItemBreakdownBinding.inflate(layoutInflater, parent, false)
        row.tvLabel.text = label
        row.tvAmount.text = Money.format(value)
        row.progress.setProgressCompat(((value * 100) / maxVal).toInt(), false)
        parent.addView(row.root)
    }

    private fun addEmptyText(parent: LinearLayout, text: String) {
        val tv = TextView(this)
        tv.text = text
        tv.textSize = 13f
        tv.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant))
        parent.addView(tv)
    }

    private fun export() {
        try {
            val file = PdfExporter.export(this, year, month)
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(share, getString(R.string.share_summary)))
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.export_failed, e.message), Toast.LENGTH_LONG).show()
        }
    }
}
