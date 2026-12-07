package com.example.cravego.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class CartWithFood(
    @Embedded val cartItem: CartEntity,
    @Relation(
        parentColumn = "foodId",
        entityColumn = "foodId"
    )
    val food: FoodEntity
)
