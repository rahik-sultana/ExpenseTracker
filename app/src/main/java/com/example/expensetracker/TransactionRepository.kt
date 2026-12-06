package com.example.expensetracker

import android.content.Context

/**
 * Single entry point for reading and writing transactions in the local SQLite database.
 */
object TransactionRepository {

    @Volatile
    private var db: ExpenseDatabase? = null

    private fun database(context: Context): ExpenseDatabase {
        return db ?: synchronized(this) {
            db ?: ExpenseDatabase(context.applicationContext).also { db = it }
        }
    }

    fun getAll(context: Context): List<Transaction> = database(context).getAll()

    fun add(
        context: Context,
        title: String,
        category: Category,
        amount: Long,
        isIncome: Boolean,
        timeMillis: Long
    ): Long {
        return database(context).insert(title, category, amount, isIncome, timeMillis)
    }

    fun delete(context: Context, id: Long): Boolean = database(context).deleteById(id)

    fun clearAll(context: Context) {
        database(context).deleteAll()
    }
}
