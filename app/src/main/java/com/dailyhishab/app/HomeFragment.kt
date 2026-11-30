package com.dailyhishab.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.dailyhishab.app.databinding.FragmentHomeBinding

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _b: FragmentHomeBinding? = null
    private val b get() = _b!!
    private lateinit var adapter: TransactionAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentHomeBinding.bind(view)

        adapter = TransactionAdapter { txn -> openEditor(txn.id) }
        b.rvRecent.layoutManager = LinearLayoutManager(requireContext())
        b.rvRecent.adapter = adapter

        b.tvViewAll.setOnClickListener {
            startActivity(
                Intent(requireContext(), SummaryActivity::class.java)
                    .putExtra("year", Dates.currentYear())
                    .putExtra("month", Dates.currentMonth())
            )
        }
        b.fab.setOnClickListener { openEditor(null) }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    fun refresh() {
        if (_b == null) return
        val y = Dates.currentYear()
        val m = Dates.currentMonth()
        b.tvMonth.text = Dates.monthName(y, m)

        val (income, expense) = Repo.monthTotals(y, m)
        b.tvNet.text = Money.format(income - expense)
        b.tvIncome.text = Money.format(income)
        b.tvExpense.text = Money.format(expense)

        val accounts = Repo.accountTotals(y, m)
        b.tvCashAmount.text = Money.format(netOf(accounts["Cash"]))
        b.tvBkashAmount.text = Money.format(netOf(accounts["bKash"]))
        b.tvBankAmount.text = Money.format(netOf(accounts["Bank"]))

        val txns = Repo.monthTxns(y, m)
        adapter.submit(txns)
        val empty = txns.isEmpty()
        b.tvEmpty.visibility = if (empty) View.VISIBLE else View.GONE
        b.rvRecent.visibility = if (empty) View.GONE else View.VISIBLE
    }

    private fun netOf(p: Pair<Long, Long>?): Long = if (p == null) 0L else p.first - p.second

    private fun openEditor(txnId: Long?) {
        val sheet = AddTransactionSheet.newInstance(txnId)
        sheet.savedCallback = { refresh() }
        sheet.show(parentFragmentManager, "add_sheet")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
