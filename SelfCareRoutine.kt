package com.habitsketch.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "self_care_routines")
data class SelfCareRoutine(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val routineType: RoutineType,
    val tasks: List<String>,
    val completedTasks: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class RoutineType {
    MORNING, EVENING
}