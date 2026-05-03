package f1d02310107.pemberd.spendee.data.repository

import android.content.Context
import f1d02310107.pemberd.spendee.data.db.DatabaseHelper
import f1d02310107.pemberd.spendee.data.model.Transaction

class TransactionRepository(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun addTransaction(transaction: Transaction): Long {
        return dbHelper.insertTransaction(transaction)
    }

    fun getAllTransactions(): List<Transaction> {
        return dbHelper.getAllTransactions()
    }

    fun deleteTransaction(id: Int): Int {
        return dbHelper.deleteTransaction(id)
    }

    fun updateTransaction(transaction: Transaction): Int {
        return dbHelper.updateTransaction(transaction)
    }
}