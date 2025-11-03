package com.habitsketch.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Запись о выполнении привычки
 */
@Entity(
    tableName = "habit_completions",
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habitId"]),
        Index(value = ["completionTime"])
    ]
)
data class HabitCompletion(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    /**
     * ID привычки, к которой относится выполнение
     */
    val habitId: String,

    /**
     * Значение выполнения (например, количество выпитой воды)
     */
    val value: Float = 1f,

    /**
     * Время выполнения в миллисекундах
     */
    val completionTime: Long = System.currentTimeMillis(),

    /**
     * Дополнительные заметки о выполнении
     */
    val notes: String? = null
)