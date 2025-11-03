package com.habitsketch.data

import android.R.attr.category
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.UUID

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: HabitCategory,
    val iconRes: Int,
    val targetValue: Float = 1f,
    val currentValue: Float = 0f,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val reminderTime: String? = null,
    val daysOfWeek: List<Int> = listOf(1,2,3,4,5,6,7) // 1-пн, 7-вс
)

enum class HabitCategory {
    WATER, SELF_CARE, MEDICATION, ACTIVITY, HOSPITAL,
    CLEANING, SLEEP, MENTAL_HEALTH, FINANCES, PIGGY_BANK;

    fun getEmoji(): String {
        return when (this) {
            HabitCategory.WATER -> "💧"
            HabitCategory.SELF_CARE -> "✨"
            HabitCategory.MEDICATION -> "💊"
            HabitCategory.ACTIVITY -> "🏃"
            HabitCategory.HOSPITAL -> "🏥"
            HabitCategory.CLEANING -> "🧹"
            HabitCategory.SLEEP -> "😴"
            HabitCategory.MENTAL_HEALTH -> "🧠"
            HabitCategory.FINANCES -> "💰"
            HabitCategory.PIGGY_BANK -> "🐖"
        }
    }

    fun getCurrentProgress(): Int {
        // TODO: Реализовать получение текущего прогресса
        return 0
    }

    fun isCompletedForDate(date: LocalDate): Boolean {
        // TODO: Реализовать проверку выполнения на дату
        return false
    }
}