package com.habitsketch.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "piggy_banks")
data class PiggyBank(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val goalAmount: Float,
    val currentAmount: Float = 0f,
    val currency: String = "RUB",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)