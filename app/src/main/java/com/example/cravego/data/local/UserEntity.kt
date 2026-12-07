package com.example.cravego.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val userId: Long = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val phoneNumber: String,
    val preferredArea: String,
    val createdAt: Long = System.currentTimeMillis()
)
