package com.example.cravego.data.repository

import android.content.Context
import com.example.cravego.data.local.CartEntity
import com.example.cravego.data.local.CartWithFood
import com.example.cravego.data.local.CraveGoDatabase
import com.example.cravego.data.local.FoodEntity
import com.example.cravego.data.local.OrderEntity
import com.example.cravego.data.local.OrderItemEntity
import com.example.cravego.data.local.OrderWithItems
import com.example.cravego.data.local.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CraveGoRepository(context: Context) {
    private val db = CraveGoDatabase.getDatabase(context)
    private val userDao = db.userDao()
    private val foodDao = db.foodDao()
    private val cartDao = db.cartDao()
    private val orderDao = db.orderDao()

    // User Operations
    suspend fun registerUser(user: UserEntity): Long = withContext(Dispatchers.IO) {
        userDao.insertUser(user)
    }

    suspend fun getUserByEmail(email: String): UserEntity? = withContext(Dispatchers.IO) {
        userDao.getUserByEmail(email)
    }

    suspend fun getUserById(userId: Long): UserEntity? = withContext(Dispatchers.IO) {
        userDao.getUserById(userId)
    }

    suspend fun updateUser(user: UserEntity) = withContext(Dispatchers.IO) {
        userDao.updateUser(user)
    }

    // Food Operations
    suspend fun getAllFoods(): List<FoodEntity> = withContext(Dispatchers.IO) {
        foodDao.getAllFoods()
    }

    suspend fun getFeaturedFoods(): List<FoodEntity> = withContext(Dispatchers.IO) {
        foodDao.getFeaturedFoods()
    }

    suspend fun getFoodsByCategory(category: String): List<FoodEntity> = withContext(Dispatchers.IO) {
        if (category.equals("All", ignoreCase = true)) {
            foodDao.getAllFoods()
        } else {
            foodDao.getFoodsByCategory(category)
        }
    }

    suspend fun searchFoods(query: String): List<FoodEntity> = withContext(Dispatchers.IO) {
        foodDao.searchFoods(query)
    }

    suspend fun getFoodById(foodId: Long): FoodEntity? = withContext(Dispatchers.IO) {
        foodDao.getFoodById(foodId)
    }

    // Cart Operations
    suspend fun addToCart(userId: Long, foodId: Long, quantity: Int, instructions: String) = withContext(Dispatchers.IO) {
        val existing = cartDao.getCartItem(userId, foodId)
        if (existing != null) {
            existing.quantity += quantity
            if (instructions.isNotBlank()) {
                existing.specialInstructions = instructions
            }
            cartDao.updateCartItem(existing)
        } else {
            val cartItem = CartEntity(
                userId = userId,
                foodId = foodId,
                quantity = quantity,
                specialInstructions = instructions
            )
            cartDao.insertCartItem(cartItem)
        }
    }

    suspend fun updateCartQuantity(cartItem: CartEntity, newQuantity: Int) = withContext(Dispatchers.IO) {
        if (newQuantity <= 0) {
            cartDao.deleteCartItem(cartItem)
        } else {
            cartItem.quantity = newQuantity
            cartDao.updateCartItem(cartItem)
        }
    }

    suspend fun removeFromCart(cartItem: CartEntity) = withContext(Dispatchers.IO) {
        cartDao.deleteCartItem(cartItem)
    }

    suspend fun clearCart(userId: Long) = withContext(Dispatchers.IO) {
        cartDao.clearCartByUserId(userId)
    }

    suspend fun getCartWithFood(userId: Long): List<CartWithFood> = withContext(Dispatchers.IO) {
        cartDao.getCartWithFoodByUserId(userId)
    }

    suspend fun getCartCount(userId: Long): Int = withContext(Dispatchers.IO) {
        cartDao.getCartCountByUserId(userId)
    }

    // Order Operations
    suspend fun placeOrder(
        userId: Long,
        orderNumber: String,
        orderType: String,
        deliveryAddress: String,
        deliveryNotes: String,
        paymentMethod: String,
        subtotal: Double,
        deliveryFee: Double,
        tipPercentage: Int,
        tipAmount: Double,
        totalAmount: Double,
        cartItems: List<CartWithFood>
    ): Long = withContext(Dispatchers.IO) {
        val order = OrderEntity(
            userId = userId,
            orderNumber = orderNumber,
            orderType = orderType,
            deliveryAddress = deliveryAddress,
            deliveryNotes = deliveryNotes,
            paymentMethod = paymentMethod,
            subtotal = subtotal,
            deliveryFee = deliveryFee,
            tipPercentage = tipPercentage,
            tipAmount = tipAmount,
            totalAmount = totalAmount,
            orderStatus = "Confirmed"
        )
        val orderId = orderDao.insertOrder(order)

        val orderItems = cartItems.map { cartWithFood ->
            OrderItemEntity(
                orderId = orderId,
                foodId = cartWithFood.food.foodId,
                foodNameSnapshot = cartWithFood.food.name,
                foodPriceSnapshot = cartWithFood.food.price,
                quantity = cartWithFood.cartItem.quantity,
                specialInstructions = cartWithFood.cartItem.specialInstructions,
                itemSubtotal = cartWithFood.food.price * cartWithFood.cartItem.quantity
            )
        }
        orderDao.insertOrderItems(orderItems)
        cartDao.clearCartByUserId(userId)
        orderId
    }

    suspend fun getUserOrders(userId: Long): List<OrderWithItems> = withContext(Dispatchers.IO) {
        orderDao.getOrdersByUserId(userId)
    }

    suspend fun getOrderById(orderId: Long): OrderWithItems? = withContext(Dispatchers.IO) {
        orderDao.getOrderById(orderId)
    }
}
