package com.habitsketch.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val iconRes: Int,
    val type: AchievementType,
    val condition: String, // Например, "streak_7", "water_100"
    val progress: Int = 0,
    val target: Int,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null,
    val sketchIconRes: Int // Специальная иконка в скетч-стиле
)

enum class AchievementType {
    STREAK, WATER, SLEEP, MEDITATION, FINANCE, GENERAL, CONSISTENCY
}