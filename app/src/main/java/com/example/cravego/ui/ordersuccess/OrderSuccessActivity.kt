package com.example.cravego.ui.ordersuccess

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cravego.data.repository.CraveGoRepository
import com.example.cravego.databinding.ActivityOrderSuccessBinding
import com.example.cravego.ui.main.MainActivity
import com.example.cravego.ui.orderdetail.OrderDetailActivity
import com.example.cravego.util.CurrencyUtils
import kotlinx.coroutines.launch

class OrderSuccessActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderSuccessBinding
    private lateinit var repository: CraveGoRepository
    private var orderId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CraveGoRepository(this)
        orderId = intent.getLongExtra("EXTRA_ORDER_ID", -1L)

        setupListeners()
        loadOrderSummary()
    }

    private fun setupListeners() {
        binding.btnViewOrderDetail.setOnClickListener {
            if (orderId != -1L) {
                val intent = Intent(this, OrderDetailActivity::class.java).apply {
                    putExtra("EXTRA_ORDER_ID", orderId)
                }
                startActivity(intent)
                finish()
            }
        }

        binding.btnBackToHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    private fun loadOrderSummary() {
        if (orderId == -1L) return

        lifecycleScope.launch {
            val orderWithItems = repository.getOrderById(orderId)
            if (orderWithItems == null) {
                Toast.makeText(this@OrderSuccessActivity, "Order details not found", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val order = orderWithItems.order
            binding.tvOrderNumber.text = "Order #${order.orderNumber}"
            binding.tvOrderType.text = order.orderType
            binding.tvPaymentMethod.text = order.paymentMethod
            binding.tvTotalAmount.text = CurrencyUtils.formatRupiah(order.totalAmount)
        }
    }
}
