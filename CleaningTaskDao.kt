package com.habitsketch.data

import androidx.room.*
import java.time.LocalDate
import java.time.LocalDateTime

@Dao
interface CleaningTaskDao {

    @Query("SELECT * FROM cleaning_tasks WHERE habitId = :habitId ORDER BY targetDate ASC")
    suspend fun getTasksByHabitId(habitId: String): List<CleaningTask>

    @Query("SELECT * FROM cleaning_tasks WHERE habitId = :habitId AND targetDate = :date")
    suspend fun getTasksForDate(habitId: String, date: LocalDate): List<CleaningTask>

    @Query("SELECT * FROM cleaning_tasks WHERE habitId = :habitId AND targetDate BETWEEN :startDate AND :endDate ORDER BY targetDate ASC")
    suspend fun getTasksForDateRange(habitId: String, startDate: LocalDate, endDate: LocalDate): List<CleaningTask>

    @Query("SELECT * FROM cleaning_tasks WHERE habitId = :habitId AND isCompleted = 0 ORDER BY targetDate ASC")
    suspend fun getIncompleteTasks(habitId: String): List<CleaningTask>

    @Query("SELECT * FROM cleaning_tasks WHERE habitId = :habitId AND isCompleted = 1 ORDER BY completedAt DESC")
    suspend fun getCompletedTasks(habitId: String): List<CleaningTask>

    @Query("SELECT * FROM cleaning_tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: String): CleaningTask?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: CleaningTask)

    @Update
    suspend fun updateTask(task: CleaningTask)

    @Query("DELETE FROM cleaning_tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: String)

    @Query("UPDATE cleaning_tasks SET isCompleted = 1, completedAt = :completedAt WHERE id = :taskId")
    suspend fun markTaskCompleted(taskId: String, completedAt: LocalDateTime = LocalDateTime.now())

    @Query("UPDATE cleaning_tasks SET isCompleted = 0, completedAt = NULL WHERE id = :taskId")
    suspend fun markTaskIncomplete(taskId: String)

    @Query("UPDATE cleaning_tasks SET targetDate = :newDate WHERE id = :taskId")
    suspend fun updateTaskTargetDate(taskId: String, newDate: LocalDate)

    @Query("DELETE FROM cleaning_tasks WHERE habitId = :habitId")
    suspend fun deleteAllTasksForHabit(habitId: String)
}