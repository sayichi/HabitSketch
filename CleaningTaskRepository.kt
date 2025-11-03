package com.habitsketch.repository

import com.habitsketch.data.CleaningTask
import com.habitsketch.data.CleaningTaskDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CleaningTaskRepository @Inject constructor(
    private val cleaningTaskDao: CleaningTaskDao
) {

    suspend fun getTasksByHabitId(habitId: String): List<CleaningTask> {
        return withContext(Dispatchers.IO) {
            cleaningTaskDao.getTasksByHabitId(habitId)
        }
    }

    suspend fun getTasksForToday(habitId: String, today: LocalDate): List<CleaningTask> {
        return withContext(Dispatchers.IO) {
            cleaningTaskDao.getTasksForDate(habitId, today)
        }
    }

    suspend fun getTasksForWeek(habitId: String, startDate: LocalDate, endDate: LocalDate): List<CleaningTask> {
        return withContext(Dispatchers.IO) {
            cleaningTaskDao.getTasksForDateRange(habitId, startDate, endDate)
        }
    }

    suspend fun getIncompleteTasks(habitId: String): List<CleaningTask> {
        return withContext(Dispatchers.IO) {
            cleaningTaskDao.getIncompleteTasks(habitId)
        }
    }

    suspend fun getCompletedTasks(habitId: String): List<CleaningTask> {
        return withContext(Dispatchers.IO) {
            cleaningTaskDao.getCompletedTasks(habitId)
        }
    }

    suspend fun getTaskById(taskId: String): CleaningTask? {
        return withContext(Dispatchers.IO) {
            cleaningTaskDao.getTaskById(taskId)
        }
    }

    suspend fun insertTask(task: CleaningTask) {
        withContext(Dispatchers.IO) {
            cleaningTaskDao.insertTask(task)
        }
    }

    suspend fun updateTask(task: CleaningTask) {
        withContext(Dispatchers.IO) {
            cleaningTaskDao.updateTask(task)
        }
    }

    suspend fun deleteTask(taskId: String) {
        withContext(Dispatchers.IO) {
            cleaningTaskDao.deleteTask(taskId)
        }
    }

    suspend fun markTaskCompleted(taskId: String) {
        withContext(Dispatchers.IO) {
            cleaningTaskDao.markTaskCompleted(taskId)
        }
    }

    suspend fun markTaskIncomplete(taskId: String) {
        withContext(Dispatchers.IO) {
            cleaningTaskDao.markTaskIncomplete(taskId)
        }
    }

    suspend fun updateTaskTargetDate(taskId: String, newDate: LocalDate) {
        withContext(Dispatchers.IO) {
            cleaningTaskDao.updateTaskTargetDate(taskId, newDate)
        }
    }
}