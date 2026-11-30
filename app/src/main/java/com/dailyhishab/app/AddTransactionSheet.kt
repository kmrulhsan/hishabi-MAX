package com.dailyhishab.app

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.dailyhishab.app.databinding.ItemChipBinding
import com.dailyhishab.app.databinding.SheetAddTransactionBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.util.Locale

class AddTransactionSheet : BottomSheetDialogFragment() {

    var savedCallback: (() -> Unit)? = null

    private var _b: SheetAddTransactionBinding? = null
    private val b get() = _b!!
    private var editId: Long = -1L
    private var date = Dates.today()

    companion object {
        fun newInstance(txnId: Long?): AddTransactionSheet =
            AddTransactionSheet().apply {
                if (txnId != null && txnId > 0) {
                    arguments = Bundle().apply { putLong("id", txnId) }
                }
            }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _b = SheetAddTransactionBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        editId = arguments?.getLong("id", -1L) ?: -1L
        val existing = if (editId > 0) Repo.get(editId) else null

        b.tgType.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) populateCategories(checkedId == R.id.btnIncome)
        }

        Accounts.all.forEach { (name, icon) ->
            val chip = ItemChipBinding.inflate(layoutInflater, b.cgAccount, false).root
            chip.text = "$icon $name"
            chip.tag = name
            b.cgAccount.addView(chip)
        }

        b.etDate.setOnClickListener { pickDate() }
        b.tilDate.setEndIconOnClickListener { pickDate() }
        b.btnSave.setOnClickListener { save() }
        b.btnDelete.setOnClickListener { confirmDelete() }

        if (existing != null) {
            b.tvTitle.setText(R.string.edit_transaction)
            b.btnDelete.visibility = View.VISIBLE
            b.tgType.check(if (existing.type == "income") R.id.btnIncome else R.id.btnExpense)
            b.etAmount.setText(String.format(Locale.US, "%.2f", existing.amount / 100.0))
            selectChip(b.cgCategory, existing.category)
            selectChip(b.cgAccount, existing.account)
            date = existing.date
            b.etDate.setText(date)
            b.etNote.setText(existing.note)
        } else {
            b.tgType.check(R.id.btnExpense)
            selectChip(b.cgAccount, "Cash")
            b.etDate.setText(date)
        }
    }

    private fun populateCategories(isIncome: Boolean) {
        val entries = if (isIncome) Categories.income else Categories.expense
        b.cgCategory.removeAllViews()
        entries.forEach { (name, icon) ->
            val chip = ItemChipBinding.inflate(layoutInflater, b.cgCategory, false).root
            chip.text = "$icon $name"
            chip.tag = name
            b.cgCategory.addView(chip)
        }
        if (findChecked(b.cgCategory) == null && b.cgCategory.childCount > 0) {
            (b.cgCategory.getChildAt(0) as Chip).isChecked = true
        }
    }

    private fun findChecked(group: ChipGroup): Chip? {
        for (i in 0 until group.childCount) {
            val c = group.getChildAt(i) as? Chip ?: continue
            if (c.isChecked) return c
        }
        return null
    }

    private fun selectChip(group: ChipGroup, name: String) {
        for (i in 0 until group.childCount) {
            val c = group.getChildAt(i) as? Chip ?: continue
            if (c.tag == name) {
                c.isChecked = true
                return
            }
        }
        if (group.childCount > 0) (group.getChildAt(0) as Chip).isChecked = true
    }

    private fun pickDate() {
        val parts = date.split("-").mapNotNull { it.toIntOrNull() }
        if (parts.size < 3) return
        DatePickerDialog(
            requireContext(),
            { _, y, m, d ->
                date = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                b.etDate.setText(date)
            },
            parts[0], parts[1] - 1, parts[2]
        ).show()
    }

    private fun save() {
        val amount = Money.parse(b.etAmount.text.toString())
        if (amount == null) {
            b.tilAmount.error = getString(R.string.enter_amount_error)
            return
        }
        b.tilAmount.error = null

        val type = if (b.tgType.checkedButtonId == R.id.btnIncome) "income" else "expense"
        val category = (findChecked(b.cgCategory)?.tag as? String)
        if (category == null) {
            Toast.makeText(requireContext(), R.string.choose_category, Toast.LENGTH_SHORT).show()
            return
        }
        val account = (findChecked(b.cgAccount)?.tag as? String) ?: "Cash"

        val txn = Txn(
            id = if (editId > 0) editId else 0,
            type = type,
            amount = amount,
            category = category,
            account = account,
            note = b.etNote.text.toString().trim(),
            date = date
        )
        if (editId > 0) Repo.update(txn) else Repo.insert(txn)

        Toast.makeText(requireContext(), R.string.saved, Toast.LENGTH_SHORT).show()
        savedCallback?.invoke()
        dismiss()
    }

    private fun confirmDelete() {
        AlertDialog.Builder(requireContext())
            .setMessage(R.string.delete_confirm)
            .setPositiveButton(R.string.delete) { _, _ ->
                Repo.delete(editId)
                Toast.makeText(requireContext(), R.string.deleted, Toast.LENGTH_SHORT).show()
                savedCallback?.invoke()
                dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
