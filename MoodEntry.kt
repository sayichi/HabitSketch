package com.habitsketch.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "mood_entries")
data class MoodEntry(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val mood: Int, // 1-5
    val timestamp: Long = System.currentTimeMillis(),
    val note: String? = null
)