package com.example.cravego.ui.detail

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cravego.R
import com.example.cravego.data.local.FoodEntity
import com.example.cravego.data.repository.CraveGoRepository
import com.example.cravego.data.session.SessionManager
import com.example.cravego.databinding.ActivityFoodDetailBinding
import com.example.cravego.ui.cart.CartActivity
import com.example.cravego.util.CurrencyUtils
import kotlinx.coroutines.launch

class FoodDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFoodDetailBinding
    private lateinit var repository: CraveGoRepository
    private lateinit var sessionManager: SessionManager

    private var currentFood: FoodEntity? = null
    private var quantity: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFoodDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CraveGoRepository(this)
        sessionManager = SessionManager(this)

        val foodId = intent.getLongExtra("EXTRA_FOOD_ID", -1L)
        if (foodId == -1L) {
            Toast.makeText(this, "Invalid food selected", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupListeners()
        loadFoodDetail(foodId)
    }

    override fun onResume() {
        super.onResume()
        updateCartBadge()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.btnMinus.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateQuantityAndTotal()
            }
        }

        binding.btnPlus.setOnClickListener {
            quantity++
            updateQuantityAndTotal()
        }

        binding.btnAddToCart.setOnClickListener {
            val food = currentFood ?: return@setOnClickListener
            val instructions = binding.etInstructions.text?.toString()?.trim() ?: ""

            lifecycleScope.launch {
                repository.addToCart(
                    userId = sessionManager.getUserId(),
                    foodId = food.foodId,
                    quantity = quantity,
                    instructions = instructions
                )
                Toast.makeText(
                    this@FoodDetailActivity,
                    "Added $quantity x ${food.name} to cart!",
                    Toast.LENGTH_SHORT
                ).show()
                updateCartBadge()
            }
        }
    }

    private fun loadFoodDetail(foodId: Long) {
        lifecycleScope.launch {
            val food = repository.getFoodById(foodId)
            if (food == null) {
                Toast.makeText(this@FoodDetailActivity, "Food not found", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            currentFood = food
            binding.tvFoodName.text = food.name
            binding.tvCategory.text = food.category
            binding.tvRating.text = "${food.rating} (100+ ratings)"
            binding.tvPrice.text = CurrencyUtils.formatRupiah(food.price)
            binding.tvDescription.text = food.description

            val imageResId = resources.getIdentifier(food.imageResName, "drawable", packageName)
            if (imageResId != 0) {
                binding.imgFood.setImageResource(imageResId)
            } else {
                binding.imgFood.setImageResource(R.drawable.ic_food_chicken_rice)
            }

            updateQuantityAndTotal()
        }
    }

    private fun updateQuantityAndTotal() {
        binding.tvQuantity.text = quantity.toString()
        val food = currentFood ?: return
        val total = food.price * quantity
        binding.tvTotalPrice.text = CurrencyUtils.formatRupiah(total)
    }

    private fun updateCartBadge() {
        lifecycleScope.launch {
            val count = repository.getCartCount(sessionManager.getUserId())
            if (count > 0) {
                binding.tvCartBadge.visibility = View.VISIBLE
                binding.tvCartBadge.text = count.toString()
            } else {
                binding.tvCartBadge.visibility = View.GONE
            }
        }
    }
}
