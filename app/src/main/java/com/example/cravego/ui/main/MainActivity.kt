package com.example.cravego.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.cravego.data.local.FoodEntity
import com.example.cravego.data.repository.CraveGoRepository
import com.example.cravego.data.session.SessionManager
import com.example.cravego.databinding.ActivityMainBinding
import com.example.cravego.ui.cart.CartActivity
import com.example.cravego.ui.detail.FoodDetailActivity
import com.example.cravego.ui.menu.CategoryAdapter
import com.example.cravego.ui.menu.FoodAdapter
import com.example.cravego.ui.menu.MenuActivity
import com.example.cravego.ui.orderhistory.OrderHistoryActivity
import com.example.cravego.ui.profile.ProfileActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repository: CraveGoRepository
    private lateinit var sessionManager: SessionManager

    private lateinit var featuredAdapter: FoodAdapter
    private lateinit var popularAdapter: FoodAdapter

    private val categories = listOf("All", "Rice", "Noodles", "Chicken", "Snacks", "Drinks", "Desserts")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CraveGoRepository(this)
        sessionManager = SessionManager(this)

        setupSystemInsets()
        setupUI()
        loadData()
    }

    override fun onResume() {
        super.onResume()
        updateCartBadge()
    }

    private fun setupSystemInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { _, insets ->
            val statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            binding.headerBar.setPadding(
                binding.headerBar.paddingLeft,
                statusBarHeight + 16,
                binding.headerBar.paddingRight,
                binding.headerBar.paddingBottom
            )
            insets
        }
    }

    private fun setupUI() {
        val userName = sessionManager.getFullName().ifEmpty { "Student" }
        binding.tvUserGreeting.text = "Hello, $userName! 👋"

        // Search trigger
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.etSearch.text.toString().trim()
                val intent = Intent(this, MenuActivity::class.java).apply {
                    putExtra("EXTRA_QUERY", query)
                }
                startActivity(intent)
                true
            } else {
                false
            }
        }

        // Quick Navigation Buttons
        binding.btnQuickHistory.setOnClickListener {
            startActivity(Intent(this, OrderHistoryActivity::class.java))
        }

        binding.btnQuickMenu.setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
        }

        binding.tvSeeAll.setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
        }

        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // Bottom Navigation
        binding.btnNavHome.setOnClickListener {
            // Already home
        }

        binding.btnNavCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.btnNavProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // Category Adapter
        val categoryAdapter = CategoryAdapter(categories) { selectedCategory ->
            val intent = Intent(this, MenuActivity::class.java).apply {
                putExtra("EXTRA_CATEGORY", selectedCategory)
            }
            startActivity(intent)
        }
        binding.rvCategories.adapter = categoryAdapter

        // Featured Adapter (card layout)
        featuredAdapter = FoodAdapter(
            foods = emptyList(),
            isCardLayout = true,
            onItemClick = { openFoodDetail(it) },
            onAddToCartClick = { addFoodToCart(it) }
        )
        binding.rvFeatured.adapter = featuredAdapter

        // Popular Adapter (row list layout)
        popularAdapter = FoodAdapter(
            foods = emptyList(),
            isCardLayout = false,
            onItemClick = { openFoodDetail(it) },
            onAddToCartClick = { addFoodToCart(it) }
        )
        binding.rvPopular.adapter = popularAdapter
    }

    private fun loadData() {
        lifecycleScope.launch {
            val featuredList = repository.getFeaturedFoods()
            featuredAdapter.updateFoods(featuredList)

            val allList = repository.getAllFoods()
            popularAdapter.updateFoods(allList.take(8))

            updateCartBadge()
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

    private fun openFoodDetail(food: FoodEntity) {
        val intent = Intent(this, FoodDetailActivity::class.java).apply {
            putExtra("EXTRA_FOOD_ID", food.foodId)
        }
        startActivity(intent)
    }

    private fun addFoodToCart(food: FoodEntity) {
        lifecycleScope.launch {
            repository.addToCart(
                userId = sessionManager.getUserId(),
                foodId = food.foodId,
                quantity = 1,
                instructions = ""
            )
            Toast.makeText(this@MainActivity, "Added ${food.name} to cart!", Toast.LENGTH_SHORT).show()
            updateCartBadge()
        }
    }
}
