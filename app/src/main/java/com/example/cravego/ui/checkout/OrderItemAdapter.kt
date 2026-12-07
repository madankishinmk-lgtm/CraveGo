package com.example.cravego.ui.checkout

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cravego.R
import com.example.cravego.data.local.OrderItemEntity
import com.example.cravego.util.CurrencyUtils

class OrderItemAdapter(
    private val items: List<OrderItemEntity>
) : RecyclerView.Adapter<OrderItemAdapter.OrderItemViewHolder>() {

    class OrderItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvQuantityAndName: TextView = itemView.findViewById(R.id.tvQuantityAndName)
        val tvUnitPrice: TextView = itemView.findViewById(R.id.tvUnitPrice)
        val tvItemSubtotal: TextView = itemView.findViewById(R.id.tvItemSubtotal)
        val tvInstructions: TextView = itemView.findViewById(R.id.tvInstructions)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_detail_food, parent, false)
        return OrderItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderItemViewHolder, position: Int) {
        val item = items[position]
        holder.tvQuantityAndName.text = "${item.quantity}x ${item.foodNameSnapshot}"
        holder.tvUnitPrice.text = "${CurrencyUtils.formatRupiah(item.foodPriceSnapshot)} each"
        holder.tvItemSubtotal.text = CurrencyUtils.formatRupiah(item.itemSubtotal)

        if (item.specialInstructions.isNotBlank()) {
            holder.tvInstructions.visibility = View.VISIBLE
            holder.tvInstructions.text = "Note: ${item.specialInstructions}"
        } else {
            holder.tvInstructions.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = items.size
}
