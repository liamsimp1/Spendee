package f1d02310107.pemberd.spendee

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import f1d02310107.pemberd.spendee.data.model.Pocket
import f1d02310107.pemberd.spendee.data.model.Transaction
import f1d02310107.pemberd.spendee.data.repository.PocketRepository
import f1d02310107.pemberd.spendee.data.repository.TransactionRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddTransactionActivity : AppCompatActivity() {

    private lateinit var transactionRepository: TransactionRepository
    private lateinit var pocketRepository: PocketRepository

    private lateinit var tvExpenseType: TextView
    private lateinit var tvIncomeType: TextView
    private lateinit var tvTransferType: TextView
    private lateinit var etAmount: EditText
    private lateinit var etNote: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var spinnerPocket: Spinner
    private lateinit var spinnerTargetPocket: Spinner
    private lateinit var tvDate: TextView
    private lateinit var btnSubmit: Button
    private lateinit var tvPocketLabel: TextView
    private lateinit var cardTargetPocket: CardView
    private lateinit var cardCategory: CardView

    private var selectedType = "expense"
    private var selectedDate = ""
    private val calendar = Calendar.getInstance()
    private var pockets: List<Pocket> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)

        transactionRepository = TransactionRepository(this)
        pocketRepository = PocketRepository(this)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        initViews()
        setupTypeToggle()
        setupDatePicker()
        loadPockets()
        setupSubmitButton()
    }

    private fun initViews() {
        tvExpenseType = findViewById(R.id.tv_expense_type)
        tvIncomeType = findViewById(R.id.tv_income_type)
        tvTransferType = findViewById(R.id.tv_transfer_type)
        etAmount = findViewById(R.id.et_amount)
        etNote = findViewById(R.id.et_note)
        spinnerCategory = findViewById(R.id.spinner_category)
        spinnerPocket = findViewById(R.id.spinner_pocket)
        spinnerTargetPocket = findViewById(R.id.spinner_target_pocket)
        tvDate = findViewById(R.id.tv_date)
        btnSubmit = findViewById(R.id.btn_submit)
        tvPocketLabel = findViewById(R.id.tv_pocket_label)
        cardTargetPocket = findViewById(R.id.card_target_pocket)
        cardCategory = findViewById(R.id.card_category)
    }

    private fun loadPockets() {
        pockets = pocketRepository.getAllPockets()
        val pocketNames = pockets.map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, pocketNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPocket.adapter = adapter
        spinnerTargetPocket.adapter = adapter
    }

    private fun setupTypeToggle() {
        tvExpenseType.setOnClickListener {
            updateTypeSelection("expense")
        }

        tvIncomeType.setOnClickListener {
            updateTypeSelection("income")
        }

        tvTransferType.setOnClickListener {
            updateTypeSelection("transfer")
        }
    }

    private fun updateTypeSelection(type: String) {
        selectedType = type
        
        // Reset backgrounds
        tvExpenseType.background = getDrawable(R.drawable.bg_type_unselected)
        tvIncomeType.background = getDrawable(R.drawable.bg_type_unselected)
        tvTransferType.background = getDrawable(R.drawable.bg_type_unselected)
        
        // Reset colors
        tvExpenseType.setTextColor(getColor(R.color.gray_text))
        tvIncomeType.setTextColor(getColor(R.color.gray_text))
        tvTransferType.setTextColor(getColor(R.color.gray_text))

        when (type) {
            "expense" -> {
                tvExpenseType.background = getDrawable(R.drawable.bg_type_selected_red)
                tvExpenseType.setTextColor(getColor(R.color.expense_red))
                tvPocketLabel.text = "Dari Pocket"
                cardTargetPocket.visibility = View.GONE
                cardCategory.visibility = View.VISIBLE
            }
            "income" -> {
                tvIncomeType.background = getDrawable(R.drawable.bg_type_selected_green)
                tvIncomeType.setTextColor(getColor(R.color.income_green))
                tvPocketLabel.text = "Ke Pocket"
                cardTargetPocket.visibility = View.GONE
                cardCategory.visibility = View.VISIBLE
            }
            "transfer" -> {
                tvTransferType.background = getDrawable(R.drawable.bg_type_selected_blue ?: R.drawable.bg_type_selected_green) // Fallback
                tvTransferType.setTextColor(getColor(R.color.purple_primary))
                tvPocketLabel.text = "Dari Pocket"
                cardTargetPocket.visibility = View.VISIBLE
                cardCategory.visibility = View.GONE
            }
        }
    }

    private fun setupDatePicker() {
        setupDefaultDate()

        findViewById<LinearLayout>(R.id.btn_date).setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    updateDateDisplay()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupDefaultDate() {
        calendar.time = Date()
        updateDateDisplay()
    }

    private fun updateDateDisplay() {
        val format = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        selectedDate = format.format(calendar.time)
        tvDate.text = selectedDate
    }

    private fun setupSubmitButton() {
        btnSubmit.setOnClickListener {
            val amountStr = etAmount.text.toString()
            val note = etNote.text.toString().ifEmpty { 
                when(selectedType) {
                    "expense" -> "Pengeluaran"
                    "income" -> "Pemasukan"
                    else -> "Transfer"
                }
            }
            val category = if (selectedType == "transfer") "Transfer" else spinnerCategory.selectedItem?.toString() ?: "Lainnya"
            
            if (pockets.isEmpty()) {
                Toast.makeText(this, "Buat pocket terlebih dahulu di beranda", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val selectedPocketIndex = spinnerPocket.selectedItemPosition
            val sourcePocket = pockets[selectedPocketIndex]

            if (amountStr.isEmpty()) {
                etAmount.error = "Jumlah tidak boleh kosong"
                return@setOnClickListener
            }

            val amount = amountStr.toIntOrNull()
            if (amount == null || amount <= 0) {
                etAmount.error = "Masukkan jumlah yang valid"
                return@setOnClickListener
            }

            var targetPocketId: Int? = null
            if (selectedType == "transfer") {
                val targetPocketIndex = spinnerTargetPocket.selectedItemPosition
                val targetPocket = pockets[targetPocketIndex]
                if (sourcePocket.id == targetPocket.id) {
                    Toast.makeText(this, "Pocket asal dan tujuan tidak boleh sama", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                targetPocketId = targetPocket.id
            }

            // Validasi saldo jika pengeluaran atau transfer
            if ((selectedType == "expense" || selectedType == "transfer") && amount > sourcePocket.balance) {
                Toast.makeText(this, "Saldo pocket '${sourcePocket.name}' tidak mencukupi (Sisa: Rp ${formatNumber(sourcePocket.balance)})", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Simpan ke database
            val transaction = Transaction(
                amount = amount,
                type = selectedType,
                pocketId = sourcePocket.id,
                targetPocketId = targetPocketId,
                category = category,
                note = note,
                date = selectedDate
            )

            val result = transactionRepository.addTransaction(transaction)
            if (result != -1L) {
                Toast.makeText(this, "Transaksi berhasil disimpan", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Gagal menyimpan transaksi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun formatNumber(amount: Int): String {
        return String.format(Locale("id", "ID"), "%,d", amount).replace(",", ".")
    }
}