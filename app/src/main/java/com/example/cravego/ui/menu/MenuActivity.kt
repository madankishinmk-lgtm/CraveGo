package com.example.cravego.ui.menu

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import com.example.cravego.data.local.FoodEntity
import com.example.cravego.data.repository.CraveGoRepository
import com.example.cravego.data.session.SessionManager
import com.example.cravego.databinding.ActivityMenuBinding
import com.example.cravego.ui.cart.CartActivity
import com.example.cravego.ui.detail.FoodDetailActivity
import kotlinx.coroutines.launch

class MenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMenuBinding
    private lateinit var repository: CraveGoRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var foodAdapter: FoodAdapter

    private val categories = listOf("All", "Rice", "Noodles", "Chicken", "Snacks", "Drinks", "Desserts")
    private var selectedCategory: String = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CraveGoRepository(this)
        sessionManager = SessionManager(this)

        selectedCategory = intent.getStringExtra("EXTRA_CATEGORY") ?: "All"
        val queryParam = intent.getStringExtra("EXTRA_QUERY") ?: ""

        setupUI(queryParam)
        filterMenu(selectedCategory, queryParam)
    }

    override fun onResume() {
        super.onResume()
        updateCartBadge()
    }

    private fun setupUI(initialQuery: String) {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        // Category Filter Adapter
        val categoryAdapter = CategoryAdapter(categories) { category ->
            selectedCategory = category
            filterMenu(category, binding.etSearch.text.toString().trim())
        }
        binding.rvCategories.adapter = categoryAdapter

        // Food Adapter
        foodAdapter = FoodAdapter(
            foods = emptyList(),
            isCardLayout = false,
            onItemClick = { food ->
                val intent = Intent(this, FoodDetailActivity::class.java).apply {
                    putExtra("EXTRA_FOOD_ID", food.foodId)
                }
                startActivity(intent)
            },
            onAddToCartClick = { food ->
                addFoodToCart(food)
            }
        )
        binding.rvMenu.adapter = foodAdapter

        if (initialQuery.isNotEmpty()) {
            binding.etSearch.setText(initialQuery)
        }

        binding.etSearch.addTextChangedListener { text ->
            val q = text?.toString()?.trim() ?: ""
            filterMenu(selectedCategory, q)
        }

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                filterMenu(selectedCategory, binding.etSearch.text.toString().trim())
                true
            } else {
                false
            }
        }
    }

    private fun filterMenu(category: String, query: String) {
        lifecycleScope.launch {
            val list = if (query.isNotEmpty()) {
                repository.searchFoods(query).filter {
                    category.equals("All", ignoreCase = true) || it.category.equals(category, ignoreCase = true)
                }
            } else {
                repository.getFoodsByCategory(category)
            }

            if (list.isEmpty()) {
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.rvMenu.visibility = View.GONE
            } else {
                binding.tvEmptyState.visibility = View.GONE
                binding.rvMenu.visibility = View.VISIBLE
                foodAdapter.updateFoods(list)
            }
        }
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

    private fun addFoodToCart(food: FoodEntity) {
        lifecycleScope.launch {
            repository.addToCart(
                userId = sessionManager.getUserId(),
                foodId = food.foodId,
                quantity = 1,
                instructions = ""
            )
            Toast.makeText(this@MenuActivity, "Added ${food.name} to cart!", Toast.LENGTH_SHORT).show()
            updateCartBadge()
        }
    }
}
