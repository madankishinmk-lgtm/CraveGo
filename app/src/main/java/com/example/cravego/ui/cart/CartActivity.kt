package com.example.cravego.ui.cart

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cravego.data.local.CartWithFood
import com.example.cravego.data.repository.CraveGoRepository
import com.example.cravego.data.session.SessionManager
import com.example.cravego.databinding.ActivityCartBinding
import com.example.cravego.ui.checkout.CheckoutActivity
import com.example.cravego.ui.menu.MenuActivity
import com.example.cravego.util.CurrencyUtils
import kotlinx.coroutines.launch

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var repository: CraveGoRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var cartAdapter: CartAdapter

    private var currentCartItems: List<CartWithFood> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CraveGoRepository(this)
        sessionManager = SessionManager(this)

        setupUI()
    }

    override fun onResume() {
        super.onResume()
        loadCartItems()
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnClearCart.setOnClickListener {
            lifecycleScope.launch {
                repository.clearCart(sessionManager.getUserId())
                Toast.makeText(this@CartActivity, "Cart cleared", Toast.LENGTH_SHORT).show()
                loadCartItems()
            }
        }

        binding.btnExploreMenu.setOnClickListener {
            val intent = Intent(this, MenuActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnCheckout.setOnClickListener {
            if (currentCartItems.isEmpty()) {
                Toast.makeText(this, "Your cart is empty!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(this, CheckoutActivity::class.java)
            startActivity(intent)
        }

        cartAdapter = CartAdapter(
            cartItems = emptyList(),
            onQuantityChanged = { cartWithFood, newQuantity ->
                lifecycleScope.launch {
                    repository.updateCartQuantity(cartWithFood.cartItem, newQuantity)
                    loadCartItems()
                }
            },
            onRemoveClick = { cartWithFood ->
                lifecycleScope.launch {
                    repository.removeFromCart(cartWithFood.cartItem)
                    Toast.makeText(this@CartActivity, "Removed ${cartWithFood.food.name}", Toast.LENGTH_SHORT).show()
                    loadCartItems()
                }
            }
        )
        binding.rvCart.adapter = cartAdapter
    }

    private fun loadCartItems() {
        lifecycleScope.launch {
            val cartList = repository.getCartWithFood(sessionManager.getUserId())
            currentCartItems = cartList

            if (cartList.isEmpty()) {
                binding.rvCart.visibility = View.GONE
                binding.layoutEmptyCart.visibility = View.VISIBLE
                binding.btnClearCart.visibility = View.GONE
                binding.btnCheckout.isEnabled = false
                binding.tvSubtotal.text = CurrencyUtils.formatRupiah(0.0)
            } else {
                binding.rvCart.visibility = View.VISIBLE
                binding.layoutEmptyCart.visibility = View.GONE
                binding.btnClearCart.visibility = View.VISIBLE
                binding.btnCheckout.isEnabled = true
                cartAdapter.updateCartItems(cartList)

                val subtotal = cartList.sumOf { it.food.price * it.cartItem.quantity }
                binding.tvSubtotal.text = CurrencyUtils.formatRupiah(subtotal)
            }
        }
    }
}
