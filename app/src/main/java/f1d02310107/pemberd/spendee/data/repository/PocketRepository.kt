package f1d02310107.pemberd.spendee.data.repository

import android.content.Context
import f1d02310107.pemberd.spendee.data.db.DatabaseHelper
import f1d02310107.pemberd.spendee.data.model.Pocket

class PocketRepository(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun addPocket(pocket: Pocket): Long {
        return dbHelper.insertPocket(pocket)
    }

    fun getAllPockets(): List<Pocket> {
        return dbHelper.getAllPockets()
    }

    fun updatePocket(pocket: Pocket): Int {
        return dbHelper.updatePocket(pocket)
    }

    fun deletePocket(id: Int): Int {
        return dbHelper.deletePocket(id)
    }
    
    fun getPocketBalance(id: Int): Int {
        return dbHelper.getPocketBalance(id)
    }
}