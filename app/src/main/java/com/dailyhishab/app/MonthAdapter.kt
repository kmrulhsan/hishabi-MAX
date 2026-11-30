package com.dailyhishab.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.dailyhishab.app.databinding.ItemMonthBinding

class MonthAdapter(private val onClick: (MonthRow) -> Unit) :
    RecyclerView.Adapter<MonthAdapter.VH>() {

    private val items = mutableListOf<MonthRow>()

    fun submit(list: List<MonthRow>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class VH(val b: ItemMonthBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemMonthBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = items[position]
        val b = holder.b
        val context = b.root.context

        b.tvMonthName.text = Dates.monthName(r.year, r.month)
        b.tvCount.text = context.getString(
            R.string.transactions_count, r.count
        )
        b.tvIncome.text = context.getString(R.string.income) + " " + Money.format(r.income)
        b.tvIncome.setTextColor(ContextCompat.getColor(context, R.color.income_green))
        b.tvExpense.text = context.getString(R.string.expense) + " " + Money.format(r.expense)
        b.tvExpense.setTextColor(ContextCompat.getColor(context, R.color.expense_red))
        b.tvNet.text = Money.format(r.income - r.expense)

        b.root.setOnClickListener { onClick(r) }
    }
}
