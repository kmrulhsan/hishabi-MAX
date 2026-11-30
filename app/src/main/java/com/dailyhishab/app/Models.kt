package com.dailyhishab.app

data class Txn(
    val id: Long = 0,
    val type: String,       // "income" | "expense"
    val amount: Long,       // stored in poisha (1 taka = 100)
    val category: String,
    val account: String,    // "Cash" | "bKash" | "Bank"
    val note: String,
    val date: String        // yyyy-MM-dd
)

data class MonthRow(
    val year: Int,
    val month: Int,
    val income: Long,
    val expense: Long,
    val count: Int
)

data class CategoryTotal(val name: String, val total: Long)

object Categories {
    val expense = listOf(
        "Food" to "🍚",
        "Transport" to "🚌",
        "Bills" to "💡",
        "Shopping" to "🛍️",
        "Rent" to "🏠",
        "Medical" to "💊",
        "Education" to "📚",
        "Others" to "📦"
    )
    val income = listOf(
        "Salary" to "💼",
        "Bonus" to "🎁",
        "Other Income" to "💰"
    )
    private val all = expense + income

    fun icon(category: String): String = all.firstOrNull { it.first == category }?.second ?: "📦"
}

object Accounts {
    val all = listOf("Cash" to "💵", "bKash" to "📱", "Bank" to "🏦")

    fun icon(account: String): String = all.firstOrNull { it.first == account }?.second ?: "💵"
}
