package com.example.cravego.ui.checkout

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cravego.data.local.CartWithFood
import com.example.cravego.data.local.OrderItemEntity
import com.example.cravego.data.repository.CraveGoRepository
import com.example.cravego.data.session.SessionManager
import com.example.cravego.databinding.ActivityCheckoutBinding
import com.example.cravego.ui.ordersuccess.OrderSuccessActivity
import com.example.cravego.util.CurrencyUtils
import com.example.cravego.util.PasswordUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class CheckoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutBinding
    private lateinit var repository: CraveGoRepository
    private lateinit var sessionManager: SessionManager

    private var cartItems: List<CartWithFood> = emptyList()

    private val paymentMethods = arrayOf(
        "Cash on Delivery (COD)",
        "Simulated E-Wallet (CravePay)",
        "Simulated Bank Transfer (Virtual Account)"
    )

    private var isDelivery: Boolean = true
    private var subtotalAmount: Double = 0.0
    private var deliveryFee: Double = 10000.0
    private var tipPercentage: Int = 0
    private var tipAmount: Double = 0.0
    private var grandTotalAmount: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CraveGoRepository(this)
        sessionManager = SessionManager(this)

        setupFormControls()
        loadCartSummary()
    }

    private fun setupFormControls() {
        binding.btnBack.setOnClickListener { finish() }

        // Required Component 3: Spinner for Payment Method Selection
        val paymentAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            paymentMethods
        )
        paymentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPaymentMethod.adapter = paymentAdapter

        // Required Component 4: Radio Buttons for Order Type (Delivery / Pickup)
        binding.rgOrderType.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == binding.rbDelivery.id) {
                isDelivery = true
                deliveryFee = 10000.0
                binding.layoutDeliveryFields.visibility = View.VISIBLE
            } else {
                isDelivery = false
                deliveryFee = 0.0
                binding.layoutDeliveryFields.visibility = View.GONE
            }
            calculateGrandTotal()
        }

        // Required Component 6: SeekBar for Tip Selection (0% to 20% in 5% increments)
        binding.seekBarTip.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                // Snap to nearest 5% increment (0, 5, 10, 15, 20)
                val rounded = ((progress + 2.5) / 5).toInt() * 5
                val clamped = rounded.coerceIn(0, 20)
                if (clamped != progress && seekBar != null) {
                    seekBar.progress = clamped
                    return
                }
                tipPercentage = clamped
                calculateGrandTotal()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Required Component 5: Button to Place Order
        binding.btnPlaceOrder.setOnClickListener {
            performOrderPlacement()
        }
    }

    private fun loadCartSummary() {
        lifecycleScope.launch {
            val items = repository.getCartWithFood(sessionManager.getUserId())
            if (items.isEmpty()) {
                Toast.makeText(this@CheckoutActivity, "Cart is empty!", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            cartItems = items
            subtotalAmount = items.sumOf { it.food.price * it.cartItem.quantity }

            // Bind order item preview
            val orderItemEntities = items.map {
                OrderItemEntity(
                    orderId = 0,
                    foodId = it.food.foodId,
                    foodNameSnapshot = it.food.name,
                    foodPriceSnapshot = it.food.price,
                    quantity = it.cartItem.quantity,
                    specialInstructions = it.cartItem.specialInstructions,
                    itemSubtotal = it.food.price * it.cartItem.quantity
                )
            }
            binding.rvOrderItems.adapter = OrderItemAdapter(orderItemEntities)

            calculateGrandTotal()
        }
    }

    private fun calculateGrandTotal() {
        tipAmount = subtotalAmount * (tipPercentage / 100.0)
        grandTotalAmount = subtotalAmount + deliveryFee + tipAmount

        binding.tvTipDisplay.text = "$tipPercentage% (${CurrencyUtils.formatRupiah(tipAmount)})"
        binding.tvSummarySubtotal.text = CurrencyUtils.formatRupiah(subtotalAmount)
        binding.tvSummaryDeliveryFee.text = CurrencyUtils.formatRupiah(deliveryFee)
        binding.tvSummaryTip.text = CurrencyUtils.formatRupiah(tipAmount)
        binding.tvSummaryGrandTotal.text = CurrencyUtils.formatRupiah(grandTotalAmount)
    }

    private fun performOrderPlacement() {
        val address = binding.etDeliveryAddress.text?.toString()?.trim() ?: ""
        val notes = binding.etDeliveryNotes.text?.toString()?.trim() ?: ""
        val passwordInput = binding.etSecurityPassword.text?.toString()?.trim() ?: ""
        val isConfirmed = binding.cbConfirmOrder.isChecked
        val selectedPayment = binding.spinnerPaymentMethod.selectedItem.toString()
        val orderTypeStr = if (isDelivery) "Delivery" else "Pickup"

        // Validation 1: Delivery Address (if order type is Delivery)
        if (isDelivery && address.isEmpty()) {
            binding.etDeliveryAddress.error = "Delivery address is required for delivery orders"
            binding.etDeliveryAddress.requestFocus()
            return
        }

        // Validation 2: Password Input
        if (passwordInput.isEmpty()) {
            binding.etSecurityPassword.error = "Password confirmation is required"
            binding.etSecurityPassword.requestFocus()
            return
        }

        // Validation 3: Checkbox Confirmation
        if (!isConfirmed) {
            Toast.makeText(this, "Please check the confirmation box to place your order", Toast.LENGTH_SHORT).show()
            return
        }

        // Verify password against logged-in user in DB
        lifecycleScope.launch {
            val user = repository.getUserById(sessionManager.getUserId())
            if (user == null || !PasswordUtils.verifyPassword(passwordInput, user.passwordHash)) {
                binding.etSecurityPassword.error = "Incorrect password! Order placement cancelled."
                binding.etSecurityPassword.requestFocus()
                return@launch
            }

            // Generate unique Order Number
            val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
            val randomSuffix = Random.nextInt(1000, 9999)
            val orderNumber = "CRV-$dateStr-$randomSuffix"

            val orderId = repository.placeOrder(
                userId = sessionManager.getUserId(),
                orderNumber = orderNumber,
                orderType = orderTypeStr,
                deliveryAddress = if (isDelivery) address else "Pickup at Campus Counter",
                deliveryNotes = notes,
                paymentMethod = selectedPayment,
                subtotal = subtotalAmount,
                deliveryFee = deliveryFee,
                tipPercentage = tipPercentage,
                tipAmount = tipAmount,
                totalAmount = grandTotalAmount,
                cartItems = cartItems
            )

            if (orderId > 0) {
                Toast.makeText(this@CheckoutActivity, "Order placed successfully!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this@CheckoutActivity, OrderSuccessActivity::class.java).apply {
                    putExtra("EXTRA_ORDER_ID", orderId)
                }
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this@CheckoutActivity, "Failed to place order. Try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
