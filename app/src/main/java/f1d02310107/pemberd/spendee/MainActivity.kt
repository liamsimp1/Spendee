package f1d02310107.pemberd.spendee

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import f1d02310107.pemberd.spendee.adapter.PocketAdapter
import f1d02310107.pemberd.spendee.adapter.TransactionAdapter
import f1d02310107.pemberd.spendee.data.model.Pocket
import f1d02310107.pemberd.spendee.data.model.Transaction
import f1d02310107.pemberd.spendee.data.repository.PocketRepository
import f1d02310107.pemberd.spendee.data.repository.TransactionRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var transactionRepository: TransactionRepository
    private lateinit var pocketRepository: PocketRepository
    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var pocketAdapter: PocketAdapter
    
    private lateinit var rvTransactions: RecyclerView
    private lateinit var rvPockets: RecyclerView
    private lateinit var tvBalance: TextView
    private lateinit var tvIncome: TextView
    private lateinit var tvExpense: TextView
    private lateinit var btnAddPocket: Button
    private lateinit var tvRecentTitle: TextView

    private var selectedPocketId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        transactionRepository = TransactionRepository(this)
        pocketRepository = PocketRepository(this)

        rvTransactions = findViewById(R.id.rv_transactions)
        rvPockets = findViewById(R.id.rv_pockets)
        tvBalance = findViewById(R.id.tv_balance)
        tvIncome = findViewById(R.id.tv_income)
        tvExpense = findViewById(R.id.tv_expense)
        btnAddPocket = findViewById(R.id.btn_add_pocket)
        // tvRecentTitle = findViewById(R.id.tv_recent_title) // Optional reference

        setupRecyclerViews()
        
        btnAddPocket.setOnClickListener {
            showAddPocketDialog()
        }

        updateUI()

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_beranda -> {
                    selectedPocketId = null
                    updateUI()
                    true
                }
                R.id.nav_transaksi, R.id.nav_tambah -> {
                    startActivity(Intent(this, AddTransactionActivity::class.java))
                    true
                }
                else -> {
                    Toast.makeText(this, "Fitur akan segera hadir!", Toast.LENGTH_SHORT).show()
                    true
                }
            }
        }
    }

    private fun setupRecyclerViews() {
        // Transactions
        transactionAdapter = TransactionAdapter(emptyList()) { transaction ->
            showDeleteTransactionDialog(transaction)
        }
        rvTransactions.adapter = transactionAdapter

        // Pockets
        pocketAdapter = PocketAdapter(emptyList(), { pocket ->
            // Toggle Filter by Pocket
            selectedPocketId = if (selectedPocketId == pocket.id) null else pocket.id
            updateUI()
            val msg = if (selectedPocketId != null) "Menampilkan: ${pocket.name}" else "Menampilkan Semua"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }, { pocket ->
            showPocketOptionsDialog(pocket)
        })
        rvPockets.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvPockets.adapter = pocketAdapter
    }

    private fun updateUI() {
        val allTransactions = transactionRepository.getAllTransactions()
        val pockets = pocketRepository.getAllPockets()
        
        val pocketMap = pockets.associateBy({ it.id }, { it.name })
        
        // Update transaction display data
        allTransactions.forEach {
            it.pocketName = pocketMap[it.pocketId] ?: "Unknown"
            if (it.type == "transfer" && it.targetPocketId != null) {
                it.targetPocketName = pocketMap[it.targetPocketId] ?: "Unknown"
            }
        }

        // Filter if needed
        val displayTransactions = if (selectedPocketId == null) {
            allTransactions
        } else {
            allTransactions.filter { it.pocketId == selectedPocketId || it.targetPocketId == selectedPocketId }
        }

        transactionAdapter.updateData(displayTransactions)
        pocketAdapter.updateData(pockets)
        updateBalanceSummary(pockets, allTransactions)
    }

    private fun updateBalanceSummary(pockets: List<Pocket>, transactions: List<Transaction>) {
        var totalIncome = 0
        var totalExpense = 0

        transactions.forEach {
            if (it.type == "income") totalIncome += it.amount
            else if (it.type == "expense") totalExpense += it.amount
        }

        val totalBalance = pockets.sumOf { it.balance }

        tvIncome.text = "Rp ${formatNumber(totalIncome)}"
        tvExpense.text = "Rp ${formatNumber(totalExpense)}"
        tvBalance.text = "Rp ${formatNumber(totalBalance)}"
    }

    private fun showAddPocketDialog() {
        val editText = EditText(this)
        editText.hint = "Nama Pocket (misal: Tabungan)"
        
        AlertDialog.Builder(this)
            .setTitle("Buat Pocket Baru")
            .setView(editText)
            .setPositiveButton("Simpan") { _, _ ->
                val name = editText.text.toString().trim()
                if (name.isNotEmpty()) {
                    val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                    val pocket = Pocket(name = name, createdAt = now, updatedAt = now)
                    pocketRepository.addPocket(pocket)
                    updateUI()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showPocketOptionsDialog(pocket: Pocket) {
        val options = arrayOf("Edit Nama", "Hapus Pocket")
        AlertDialog.Builder(this)
            .setTitle(pocket.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditPocketDialog(pocket)
                    1 -> showDeletePocketDialog(pocket)
                }
            }
            .show()
    }

    private fun showEditPocketDialog(pocket: Pocket) {
        val editText = EditText(this)
        editText.setText(pocket.name)
        
        AlertDialog.Builder(this)
            .setTitle("Edit Nama Pocket")
            .setView(editText)
            .setPositiveButton("Simpan") { _, _ ->
                val name = editText.text.toString().trim()
                if (name.isNotEmpty()) {
                    val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                    val updatedPocket = pocket.copy(name = name, updatedAt = now)
                    pocketRepository.updatePocket(updatedPocket)
                    updateUI()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDeletePocketDialog(pocket: Pocket) {
        if (pocket.balance != 0) {
            Toast.makeText(this, "Pindahkan saldo sebelum menghapus pocket (Saldo: Rp ${formatNumber(pocket.balance)})", Toast.LENGTH_LONG).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Hapus Pocket")
            .setMessage("Apakah Anda yakin ingin menghapus '${pocket.name}'?")
            .setPositiveButton("Hapus") { _, _ ->
                pocketRepository.deletePocket(pocket.id)
                updateUI()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDeleteTransactionDialog(transaction: Transaction) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Transaksi")
            .setMessage("Apakah Anda yakin ingin menghapus transaksi ini?")
            .setPositiveButton("Hapus") { _, _ ->
                transactionRepository.deleteTransaction(transaction.id)
                updateUI()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun formatNumber(amount: Int): String {
        return String.format(Locale("id", "ID"), "%,d", amount).replace(",", ".")
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }
}