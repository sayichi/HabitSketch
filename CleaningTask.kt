package com.habitsketch.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "cleaning_tasks")
data class CleaningTask(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val name: String,
    val scheduleType: ScheduleType,
    val daysOfWeek: List<Int> = emptyList(),
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val targetDate: Long,
    val createdAt: Long = System.currentTimeMillis()
)

enum class ScheduleType {
    DAILY, WEEKLY, MONTHLY, CUSTOM
}