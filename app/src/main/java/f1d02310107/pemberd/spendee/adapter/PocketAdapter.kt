package f1d02310107.pemberd.spendee.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import f1d02310107.pemberd.spendee.R
import f1d02310107.pemberd.spendee.data.model.Pocket

class PocketAdapter(
    private var pocketList: List<Pocket>,
    private val onClick: (Pocket) -> Unit,
    private val onLongClick: (Pocket) -> Unit
) : RecyclerView.Adapter<PocketAdapter.PocketViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PocketViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pocket, parent, false)
        return PocketViewHolder(view)
    }

    override fun onBindViewHolder(holder: PocketViewHolder, position: Int) {
        val pocket = pocketList[position]
        holder.bind(pocket)
        holder.itemView.setOnClickListener { onClick(pocket) }
        holder.itemView.setOnLongClickListener {
            onLongClick(pocket)
            true
        }
    }

    override fun getItemCount(): Int = pocketList.size

    fun updateData(newList: List<Pocket>) {
        pocketList = newList
        notifyDataSetChanged()
    }

    class PocketViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tv_pocket_name)
        private val tvBalance: TextView = itemView.findViewById(R.id.tv_pocket_balance)

        fun bind(pocket: Pocket) {
            tvName.text = pocket.name
            tvBalance.text = "Rp ${formatNumber(pocket.balance)}"
        }

        private fun formatNumber(amount: Int): String {
            return String.format("%,d", amount).replace(",", ".")
        }
    }
}