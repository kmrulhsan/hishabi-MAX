package com.dailyhishab.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.dailyhishab.app.databinding.FragmentHistoryBinding

class HistoryFragment : Fragment(R.layout.fragment_history) {

    private var _b: FragmentHistoryBinding? = null
    private val b get() = _b!!
    private lateinit var adapter: MonthAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentHistoryBinding.bind(view)

        adapter = MonthAdapter { row ->
            startActivity(
                Intent(requireContext(), SummaryActivity::class.java)
                    .putExtra("year", row.year)
                    .putExtra("month", row.month)
            )
        }
        b.rvMonths.layoutManager = LinearLayoutManager(requireContext())
        b.rvMonths.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        if (_b == null) return
        val months = Repo.months()
        adapter.submit(months)
        val empty = months.isEmpty()
        b.tvEmpty.visibility = if (empty) View.VISIBLE else View.GONE
        b.rvMonths.visibility = if (empty) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
