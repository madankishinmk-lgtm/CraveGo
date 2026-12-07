package com.example.cravego.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey(autoGenerate = true)
    val foodId: Long = 0,
    val name: String,
    val description: String,
    val price: Double,
    val category: String, // Rice, Noodles, Chicken, Snacks, Drinks, Desserts
    val imageResName: String,
    val isAvailable: Boolean = true,
    val isFeatured: Boolean = false,
    val rating: Double = 4.8
)
