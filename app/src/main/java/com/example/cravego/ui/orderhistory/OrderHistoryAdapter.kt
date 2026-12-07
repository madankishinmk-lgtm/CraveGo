package com.example.cravego.ui.orderhistory

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cravego.R
import com.example.cravego.data.local.OrderWithItems
import com.example.cravego.util.CurrencyUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderHistoryAdapter(
    private var orders: List<OrderWithItems>,
    private val onOrderClick: (OrderWithItems) -> Unit
) : RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder>() {

    class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOrderNumber: TextView = itemView.findViewById(R.id.tvOrderNumber)
        val tvOrderStatus: TextView = itemView.findViewById(R.id.tvOrderStatus)
        val tvOrderDate: TextView = itemView.findViewById(R.id.tvOrderDate)
        val tvItemCount: TextView = itemView.findViewById(R.id.tvItemCount)
        val tvTotalAmount: TextView = itemView.findViewById(R.id.tvTotalAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val orderWithItems = orders[position]
        val order = orderWithItems.order
        val dateFormat = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())
        val formattedDate = dateFormat.format(Date(order.orderDate))

        holder.tvOrderNumber.text = "Order #${order.orderNumber}"
        holder.tvOrderStatus.text = order.orderStatus
        holder.tvOrderDate.text = formattedDate
        holder.tvItemCount.text = "${orderWithItems.items.sumOf { it.quantity }} Items (${order.orderType})"
        holder.tvTotalAmount.text = CurrencyUtils.formatRupiah(order.totalAmount)

        holder.itemView.setOnClickListener { onOrderClick(orderWithItems) }
    }

    override fun getItemCount(): Int = orders.size

    fun updateOrders(newOrders: List<OrderWithItems>) {
        this.orders = newOrders
        notifyDataSetChanged()
    }
}
