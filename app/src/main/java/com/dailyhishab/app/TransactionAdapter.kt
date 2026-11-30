package com.dailyhishab.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.dailyhishab.app.databinding.ItemTransactionBinding

class TransactionAdapter(private val onClick: (Txn) -> Unit) :
    RecyclerView.Adapter<TransactionAdapter.VH>() {

    private val items = mutableListOf<Txn>()

    fun submit(list: List<Txn>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class VH(val b: ItemTransactionBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = items[position]
        val b = holder.b
        val context = b.root.context

        b.tvIcon.text = Categories.icon(t.category)
        b.tvCategory.text = t.category
        b.tvSub.text = listOfNotNull(
            if (t.note.isNotBlank()) t.note else null,
            t.account
        ).joinToString("  •  ")

        b.tvAmount.text = Money.format(t.amount)
        b.tvAmount.setTextColor(
            ContextCompat.getColor(
                context,
                if (t.type == "income") R.color.income_green else R.color.expense_red
            )
        )
        b.tvDate.text = t.date

        b.root.setOnClickListener { onClick(t) }
    }
}
