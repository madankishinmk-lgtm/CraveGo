package com.example.cravego.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    val orderId: Long = 0,
    val userId: Long,
    val orderNumber: String,
    val orderDate: Long = System.currentTimeMillis(),
    val orderType: String, // "Delivery" or "Pickup"
    val deliveryAddress: String,
    val deliveryNotes: String = "",
    val paymentMethod: String, // COD, E-Wallet, Bank Transfer
    val subtotal: Double,
    val deliveryFee: Double,
    val tipPercentage: Int, // 0, 5, 10, 15, 20
    val tipAmount: Double,
    val totalAmount: Double,
    val orderStatus: String = "Confirmed" // Confirmed, Preparing, Out for Delivery, Completed
)
