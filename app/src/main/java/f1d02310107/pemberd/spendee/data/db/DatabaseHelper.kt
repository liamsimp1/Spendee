package f1d02310107.pemberd.spendee.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import f1d02310107.pemberd.spendee.data.model.Pocket
import f1d02310107.pemberd.spendee.data.model.Transaction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "spendee.db"
        private const val DATABASE_VERSION = 2 // Incremented version

        // Pockets Table
        const val TABLE_POCKETS = "pockets"
        const val COL_POCKET_ID = "id"
        const val COL_POCKET_NAME = "name"
        const val COL_POCKET_TARGET = "target_amount"
        const val COL_POCKET_CREATED_AT = "created_at"
        const val COL_POCKET_UPDATED_AT = "updated_at"

        // Transactions Table
        const val TABLE_TRANSACTIONS = "transactions"
        const val COL_ID = "id"
        const val COL_POCKET_REF_ID = "pocket_id"
        const val COL_AMOUNT = "amount"
        const val COL_TYPE = "type"
        const val COL_TARGET_POCKET_ID = "target_pocket_id"
        const val COL_CATEGORY = "category"
        const val COL_NOTE = "note"
        const val COL_DATE = "date"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createPocketsTable = """
            CREATE TABLE $TABLE_POCKETS (
                $COL_POCKET_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_POCKET_NAME TEXT NOT NULL,
                $COL_POCKET_TARGET INTEGER DEFAULT 0,
                $COL_POCKET_CREATED_AT TEXT NOT NULL,
                $COL_POCKET_UPDATED_AT TEXT NOT NULL
            )
        """.trimIndent()

        val createTransactionsTable = """
            CREATE TABLE $TABLE_TRANSACTIONS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_POCKET_REF_ID INTEGER NOT NULL,
                $COL_AMOUNT INTEGER NOT NULL,
                $COL_TYPE TEXT NOT NULL,
                $COL_TARGET_POCKET_ID INTEGER,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_NOTE TEXT,
                $COL_DATE TEXT NOT NULL,
                FOREIGN KEY($COL_POCKET_REF_ID) REFERENCES $TABLE_POCKETS($COL_POCKET_ID)
            )
        """.trimIndent()

        db.execSQL(createPocketsTable)
        db.execSQL(createTransactionsTable)

        // Insert a default pocket
        val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        db.execSQL("INSERT INTO $TABLE_POCKETS ($COL_POCKET_NAME, $COL_POCKET_CREATED_AT, $COL_POCKET_UPDATED_AT) VALUES ('Dompet Utama', '$now', '$now')")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS transactions")
            db.execSQL("DROP TABLE IF EXISTS pockets")
            onCreate(db)
        }
    }

    // --- Pocket CRUD ---

    fun insertPocket(pocket: Pocket): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_POCKET_NAME, pocket.name)
            put(COL_POCKET_TARGET, pocket.targetAmount)
            put(COL_POCKET_CREATED_AT, pocket.createdAt)
            put(COL_POCKET_UPDATED_AT, pocket.updatedAt)
        }
        return db.insert(TABLE_POCKETS, null, values)
    }

    fun getAllPockets(): List<Pocket> {
        val db = readableDatabase
        val cursor = db.query(TABLE_POCKETS, null, null, null, null, null, null)
        val pockets = mutableListOf<Pocket>()
        with(cursor) {
            while (moveToNext()) {
                val id = getInt(getColumnIndexOrThrow(COL_POCKET_ID))
                val pocket = Pocket(
                    id = id,
                    name = getString(getColumnIndexOrThrow(COL_POCKET_NAME)),
                    targetAmount = getInt(getColumnIndexOrThrow(COL_POCKET_TARGET)),
                    createdAt = getString(getColumnIndexOrThrow(COL_POCKET_CREATED_AT)),
                    updatedAt = getString(getColumnIndexOrThrow(COL_POCKET_UPDATED_AT)),
                    balance = getPocketBalance(id)
                )
                pockets.add(pocket)
            }
        }
        cursor.close()
        return pockets
    }

    fun getPocketBalance(pocketId: Int): Int {
        val db = readableDatabase
        var balance = 0
        
        // Income to this pocket
        val incomeCursor = db.rawQuery("SELECT SUM($COL_AMOUNT) FROM $TABLE_TRANSACTIONS WHERE $COL_POCKET_REF_ID = ? AND $COL_TYPE = 'income'", arrayOf(pocketId.toString()))
        if (incomeCursor.moveToFirst()) balance += incomeCursor.getInt(0)
        incomeCursor.close()

        // Expense from this pocket
        val expenseCursor = db.rawQuery("SELECT SUM($COL_AMOUNT) FROM $TABLE_TRANSACTIONS WHERE $COL_POCKET_REF_ID = ? AND $COL_TYPE = 'expense'", arrayOf(pocketId.toString()))
        if (expenseCursor.moveToFirst()) balance -= expenseCursor.getInt(0)
        expenseCursor.close()

        // Transfer OUT from this pocket
        val transferOutCursor = db.rawQuery("SELECT SUM($COL_AMOUNT) FROM $TABLE_TRANSACTIONS WHERE $COL_POCKET_REF_ID = ? AND $COL_TYPE = 'transfer'", arrayOf(pocketId.toString()))
        if (transferOutCursor.moveToFirst()) balance -= transferOutCursor.getInt(0)
        transferOutCursor.close()

        // Transfer IN to this pocket
        val transferInCursor = db.rawQuery("SELECT SUM($COL_AMOUNT) FROM $TABLE_TRANSACTIONS WHERE $COL_TARGET_POCKET_ID = ? AND $COL_TYPE = 'transfer'", arrayOf(pocketId.toString()))
        if (transferInCursor.moveToFirst()) balance += transferInCursor.getInt(0)
        transferInCursor.close()

        return balance
    }

    fun updatePocket(pocket: Pocket): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_POCKET_NAME, pocket.name)
            put(COL_POCKET_TARGET, pocket.targetAmount)
            put(COL_POCKET_UPDATED_AT, pocket.updatedAt)
        }
        return db.update(TABLE_POCKETS, values, "$COL_POCKET_ID = ?", arrayOf(pocket.id.toString()))
    }

    fun deletePocket(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_POCKETS, "$COL_POCKET_ID = ?", arrayOf(id.toString()))
    }

    // --- Transaction CRUD ---

    fun insertTransaction(transaction: Transaction): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_POCKET_REF_ID, transaction.pocketId)
            put(COL_AMOUNT, transaction.amount)
            put(COL_TYPE, transaction.type)
            put(COL_TARGET_POCKET_ID, transaction.targetPocketId)
            put(COL_CATEGORY, transaction.category)
            put(COL_NOTE, transaction.note)
            put(COL_DATE, transaction.date)
        }
        return db.insert(TABLE_TRANSACTIONS, null, values)
    }

    fun getAllTransactions(): List<Transaction> {
        val db = readableDatabase
        val cursor = db.query(TABLE_TRANSACTIONS, null, null, null, null, null, "$COL_DATE DESC")
        val transactions = mutableListOf<Transaction>()
        with(cursor) {
            while (moveToNext()) {
                transactions.add(Transaction(
                    id = getInt(getColumnIndexOrThrow(COL_ID)),
                    pocketId = getInt(getColumnIndexOrThrow(COL_POCKET_REF_ID)),
                    amount = getInt(getColumnIndexOrThrow(COL_AMOUNT)),
                    type = getString(getColumnIndexOrThrow(COL_TYPE)),
                    targetPocketId = if (isNull(getColumnIndexOrThrow(COL_TARGET_POCKET_ID))) null else getInt(getColumnIndexOrThrow(COL_TARGET_POCKET_ID)),
                    category = getString(getColumnIndexOrThrow(COL_CATEGORY)),
                    note = getString(getColumnIndexOrThrow(COL_NOTE)),
                    date = getString(getColumnIndexOrThrow(COL_DATE))
                ))
            }
        }
        cursor.close()
        return transactions
    }

    fun updateTransaction(transaction: Transaction): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_POCKET_REF_ID, transaction.pocketId)
            put(COL_AMOUNT, transaction.amount)
            put(COL_TYPE, transaction.type)
            put(COL_TARGET_POCKET_ID, transaction.targetPocketId)
            put(COL_CATEGORY, transaction.category)
            put(COL_NOTE, transaction.note)
            put(COL_DATE, transaction.date)
        }
        return db.update(TABLE_TRANSACTIONS, values, "$COL_ID = ?", arrayOf(transaction.id.toString()))
    }

    fun deleteTransaction(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_TRANSACTIONS, "$COL_ID = ?", arrayOf(id.toString()))
    }
}