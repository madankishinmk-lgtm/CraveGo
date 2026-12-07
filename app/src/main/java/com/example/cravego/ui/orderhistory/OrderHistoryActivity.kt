package com.example.cravego.ui.orderhistory

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cravego.data.repository.CraveGoRepository
import com.example.cravego.data.session.SessionManager
import com.example.cravego.databinding.ActivityOrderHistoryBinding
import com.example.cravego.ui.orderdetail.OrderDetailActivity
import kotlinx.coroutines.launch

class OrderHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderHistoryBinding
    private lateinit var repository: CraveGoRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: OrderHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CraveGoRepository(this)
        sessionManager = SessionManager(this)

        setupUI()
        loadOrders()
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener { finish() }

        adapter = OrderHistoryAdapter(
            orders = emptyList(),
            onOrderClick = { orderWithItems ->
                val intent = Intent(this, OrderDetailActivity::class.java).apply {
                    putExtra("EXTRA_ORDER_ID", orderWithItems.order.orderId)
                }
                startActivity(intent)
            }
        )
        binding.rvOrderHistory.adapter = adapter
    }

    private fun loadOrders() {
        lifecycleScope.launch {
            val orders = repository.getUserOrders(sessionManager.getUserId())
            if (orders.isEmpty()) {
                binding.rvOrderHistory.visibility = View.GONE
                binding.layoutEmptyHistory.visibility = View.VISIBLE
            } else {
                binding.rvOrderHistory.visibility = View.VISIBLE
                binding.layoutEmptyHistory.visibility = View.GONE
                adapter.updateOrders(orders)
            }
        }
    }
}
