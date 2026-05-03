package f1d02310107.pemberd.spendee.data.model

data class Transaction(
    var id: Int = 0,
    val pocketId: Int,
    var pocketName: String = "", // Added for display
    val amount: Int,
    val type: String,   // "income", "expense", or "transfer"
    val targetPocketId: Int? = null, // For transfers
    var targetPocketName: String? = null, // Added for display
    val category: String,
    val note: String,
    val date: String
)