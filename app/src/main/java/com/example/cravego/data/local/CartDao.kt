package com.example.cravego.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface CartDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCartItem(cartItem: CartEntity): Long

    @Update
    fun updateCartItem(cartItem: CartEntity)

    @Delete
    fun deleteCartItem(cartItem: CartEntity)

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    fun clearCartByUserId(userId: Long)

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND foodId = :foodId LIMIT 1")
    fun getCartItem(userId: Long, foodId: Long): CartEntity?

    @Transaction
    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    fun getCartWithFoodByUserId(userId: Long): List<CartWithFood>

    @Query("SELECT COUNT(*) FROM cart_items WHERE userId = :userId")
    fun getCartCountByUserId(userId: Long): Int
}
