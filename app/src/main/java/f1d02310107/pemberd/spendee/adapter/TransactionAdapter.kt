package f1d02310107.pemberd.spendee.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import f1d02310107.pemberd.spendee.R
import f1d02310107.pemberd.spendee.data.model.Transaction
import java.util.Locale

class TransactionAdapter(
    private var transactionList: List<Transaction>,
    private val onItemLongClick: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactionList[position]
        holder.bind(transaction)

        holder.itemView.setOnLongClickListener {
            onItemLongClick(transaction)
            true
        }
    }

    override fun getItemCount(): Int = transactionList.size

    fun updateData(newList: List<Transaction>) {
        transactionList = newList
        notifyDataSetChanged()
    }

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tv_tx_name)
        private val tvCategory: TextView = itemView.findViewById(R.id.tv_tx_cat)
        private val tvAmount: TextView = itemView.findViewById(R.id.tv_tx_amount)
        private val tvPocket: TextView = itemView.findViewById(R.id.tv_tx_pocket)

        fun bind(transaction: Transaction) {
            tvName.text = if (transaction.note.isNotEmpty()) transaction.note else transaction.category
            tvCategory.text = transaction.category
            
            if (transaction.type == "transfer") {
                tvPocket.text = "${transaction.pocketName} ➔ ${transaction.targetPocketName ?: "?"}"
            } else {
                tvPocket.text = transaction.pocketName
            }

            val prefix = when (transaction.type) {
                "income" -> "+"
                "expense" -> "-"
                "transfer" -> "⇄"
                else -> ""
            }
            
            val color = when (transaction.type) {
                "income" -> itemView.context.getColor(R.color.income_green)
                "expense" -> itemView.context.getColor(R.color.expense_red)
                else -> itemView.context.getColor(R.color.gray_text)
            }
            
            tvAmount.text = "$prefix Rp ${formatNumber(transaction.amount)}"
            tvAmount.setTextColor(color)
        }

        private fun formatNumber(amount: Int): String {
            return String.format(Locale("id", "ID"), "%,d", amount).replace(",", ".")
        }
    }
}