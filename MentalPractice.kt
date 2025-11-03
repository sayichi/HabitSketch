package com.habitsketch.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "mental_practices")
data class MentalPractice(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val practiceType: String, // meditation, breathing, mindfulness, journaling
    val durationMinutes: Int,
    val notes: String? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val targetDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)