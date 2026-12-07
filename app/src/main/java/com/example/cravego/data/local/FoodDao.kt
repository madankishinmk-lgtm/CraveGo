package com.example.cravego.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FoodDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertFoods(foods: List<FoodEntity>)

    @Query("SELECT * FROM foods")
    fun getAllFoods(): List<FoodEntity>

    @Query("SELECT * FROM foods WHERE isFeatured = 1 AND isAvailable = 1")
    fun getFeaturedFoods(): List<FoodEntity>

    @Query("SELECT * FROM foods WHERE category = :category")
    fun getFoodsByCategory(category: String): List<FoodEntity>

    @Query("SELECT * FROM foods WHERE name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchFoods(query: String): List<FoodEntity>

    @Query("SELECT * FROM foods WHERE foodId = :foodId LIMIT 1")
    fun getFoodById(foodId: Long): FoodEntity?

    @Query("SELECT COUNT(*) FROM foods")
    fun getFoodCount(): Int
}
