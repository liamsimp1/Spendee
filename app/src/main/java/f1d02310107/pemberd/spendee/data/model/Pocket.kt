package f1d02310107.pemberd.spendee.data.model

data class Pocket(
    var id: Int = 0,
    val name: String,
    val targetAmount: Int = 0,
    var balance: Int = 0, // This can be calculated or stored
    val createdAt: String,
    val updatedAt: String
)