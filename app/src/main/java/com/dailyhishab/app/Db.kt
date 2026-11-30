package com.dailyhishab.app

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class Db(context: Context) : SQLiteOpenHelper(context, "hishab.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE txn(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "type TEXT NOT NULL," +
                "amount INTEGER NOT NULL," +
                "category TEXT NOT NULL," +
                "account TEXT NOT NULL," +
                "note TEXT NOT NULL DEFAULT ''," +
                "date TEXT NOT NULL)"
        )
        db.execSQL("CREATE INDEX idx_txn_date ON txn(date)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // v1 — nothing to upgrade yet
    }
}

object Repo {

    private lateinit var db: Db

    fun init(context: Context) {
        if (!::db.isInitialized) db = Db(context.applicationContext)
    }

    private const val COLS = "id,type,amount,category,account,note,date"

    private fun cursorTxn(c: Cursor): Txn = Txn(
        id = c.getLong(0),
        type = c.getString(1),
        amount = c.getLong(2),
        category = c.getString(3),
        account = c.getString(4),
        note = c.getString(5),
        date = c.getString(6)
    )

    private fun values(t: Txn) = ContentValues().apply {
        put("type", t.type)
        put("amount", t.amount)
        put("category", t.category)
        put("account", t.account)
        put("note", t.note)
        put("date", t.date)
    }

    fun insert(t: Txn): Long = db.writableDatabase.insert("txn", null, values(t))

    fun update(t: Txn) {
        db.writableDatabase.update("txn", values(t), "id=?", arrayOf(t.id.toString()))
    }

    fun delete(id: Long) {
        db.writableDatabase.delete("txn", "id=?", arrayOf(id.toString()))
    }

    fun get(id: Long): Txn? {
        val c = db.readableDatabase.rawQuery(
            "SELECT $COLS FROM txn WHERE id=?", arrayOf(id.toString()))
        c.use { return if (it.moveToFirst()) cursorTxn(it) else null }
    }

    fun monthTxns(year: Int, month: Int): List<Txn> {
        val list = mutableListOf<Txn>()
        val c = db.readableDatabase.rawQuery(
            "SELECT $COLS FROM txn WHERE date>=? AND date<=? ORDER BY date DESC, id DESC",
            arrayOf(Dates.monthStart(year, month), Dates.monthEnd(year, month)))
        c.use { while (it.moveToNext()) list.add(cursorTxn(it)) }
        return list
    }

    /** Returns (income, expense) for the month, in poisha. */
    fun monthTotals(year: Int, month: Int): Pair<Long, Long> {
        val c = db.readableDatabase.rawQuery(
            "SELECT " +
                "COALESCE(SUM(CASE WHEN type='income' THEN amount ELSE 0 END),0)," +
                "COALESCE(SUM(CASE WHEN type='expense' THEN amount ELSE 0 END),0) " +
                "FROM txn WHERE date>=? AND date<=?",
            arrayOf(Dates.monthStart(year, month), Dates.monthEnd(year, month)))
        c.use { it.moveToFirst(); return Pair(it.getLong(0), it.getLong(1)) }
    }

    /** account -> (income, expense) */
    fun accountTotals(year: Int, month: Int): Map<String, Pair<Long, Long>> {
        val map = mutableMapOf<String, Pair<Long, Long>>()
        val c = db.readableDatabase.rawQuery(
            "SELECT account," +
                "COALESCE(SUM(CASE WHEN type='income' THEN amount ELSE 0 END),0)," +
                "COALESCE(SUM(CASE WHEN type='expense' THEN amount ELSE 0 END),0) " +
                "FROM txn WHERE date>=? AND date<=? GROUP BY account",
            arrayOf(Dates.monthStart(year, month), Dates.monthEnd(year, month)))
        c.use { while (it.moveToNext()) map[it.getString(0)] = Pair(it.getLong(1), it.getLong(2)) }
        return map
    }

    fun categoryTotals(year: Int, month: Int, type: String): List<CategoryTotal> {
        val list = mutableListOf<CategoryTotal>()
        val c = db.readableDatabase.rawQuery(
            "SELECT category, SUM(amount) FROM txn WHERE type=? AND date>=? AND date<=? " +
                "GROUP BY category ORDER BY SUM(amount) DESC",
            arrayOf(type, Dates.monthStart(year, month), Dates.monthEnd(year, month)))
        c.use { while (it.moveToNext()) list.add(CategoryTotal(it.getString(0), it.getLong(1))) }
        return list
    }

    fun months(): List<MonthRow> {
        val list = mutableListOf<MonthRow>()
        val c = db.readableDatabase.rawQuery(
            "SELECT substr(date,1,4), substr(date,6,2)," +
                "COALESCE(SUM(CASE WHEN type='income' THEN amount ELSE 0 END),0)," +
                "COALESCE(SUM(CASE WHEN type='expense' THEN amount ELSE 0 END),0)," +
                "COUNT(*) FROM txn GROUP BY substr(date,1,4), substr(date,6,2) " +
                "ORDER BY substr(date,1,4) DESC, substr(date,6,2) DESC", null)
        c.use {
            while (it.moveToNext()) list.add(
                MonthRow(
                    it.getString(0).toInt(), it.getString(1).toInt(),
                    it.getLong(2), it.getLong(3), it.getInt(4)
                )
            )
        }
        return list
    }
}
