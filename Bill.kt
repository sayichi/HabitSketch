package com.habitsketch.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "bills")
data class Bill(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val name: String,
    val amount: Float,
    val dueDate: Long, // timestamp
    val isPaid: Boolean = false,
    val category: String = "other",
    val createdAt: Long = System.currentTimeMillis()
)