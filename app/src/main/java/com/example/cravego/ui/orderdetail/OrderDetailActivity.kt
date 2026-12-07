package com.example.cravego.ui.orderdetail

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cravego.data.repository.CraveGoRepository
import com.example.cravego.databinding.ActivityOrderDetailBinding
import com.example.cravego.ui.checkout.OrderItemAdapter
import com.example.cravego.util.CurrencyUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderDetailBinding
    private lateinit var repository: CraveGoRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CraveGoRepository(this)

        val orderId = intent.getLongExtra("EXTRA_ORDER_ID", -1L)
        if (orderId == -1L) {
            Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.btnBack.setOnClickListener { finish() }
        loadOrderDetail(orderId)
    }

    private fun loadOrderDetail(orderId: Long) {
        lifecycleScope.launch {
            val orderWithItems = repository.getOrderById(orderId)
            if (orderWithItems == null) {
                Toast.makeText(this@OrderDetailActivity, "Order details not found", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            val order = orderWithItems.order
            val dateFormat = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())

            binding.tvOrderNumber.text = "Order #${order.orderNumber}"
            binding.tvOrderStatus.text = order.orderStatus
            binding.tvOrderDate.text = dateFormat.format(Date(order.orderDate))

            binding.tvOrderType.text = "Type: ${order.orderType}"
            binding.tvDeliveryAddress.text = "Address: ${order.deliveryAddress}"
            binding.tvPaymentMethod.text = "Payment: ${order.paymentMethod}"

            binding.rvOrderItems.adapter = OrderItemAdapter(orderWithItems.items)

            binding.tvSubtotal.text = CurrencyUtils.formatRupiah(order.subtotal)
            binding.tvDeliveryFee.text = CurrencyUtils.formatRupiah(order.deliveryFee)
            binding.tvTip.text = CurrencyUtils.formatRupiah(order.tipAmount)
            binding.tvGrandTotal.text = CurrencyUtils.formatRupiah(order.totalAmount)
        }
    }
}
