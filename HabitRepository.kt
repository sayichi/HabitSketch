package com.habitsketch.repository

import com.habitsketch.data.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepository @Inject constructor(
    private val habitDao: HabitDao,
    private val completionDao: HabitCompletionDao
) {

    // Получить все привычки
    fun getAllHabits(): Flow<List<Habit>> {
        return habitDao.getAllHabits()
    }

    // Получить привычку по ID
    suspend fun getHabitById(habitId: String): Habit? {
        return habitDao.getHabitById(habitId)
    }

    // Получить привычки на сегодня
    suspend fun getTodayHabits(): List<Habit> {
        return habitDao.getAllHabitsList()
    }

    // Получить привычки по категории
    suspend fun getHabitsByCategory(category: HabitCategory): List<Habit> {
        return habitDao.getHabitsByCategory(category)
    }

    // Создать или обновить привычку
    suspend fun insertOrUpdateHabit(habit: Habit) {
        habitDao.insertHabit(habit)
    }

    // Удалить привычку
    suspend fun deleteHabit(habit: Habit) {
        habitDao.deleteHabit(habit)
    }

    // ========== COMPLETION METHODS ==========

    // Отметить привычку как выполненную
    suspend fun completeHabit(habitId: String, value: Float = 1f) {
        val completion = HabitCompletion(
            id = java.util.UUID.randomUUID().toString(),
            habitId = habitId,
            completedAt = LocalDateTime.now(),
            value = value.toDouble()
        )
        completionDao.insertCompletion(completion)
    }

    // Добавить выполнение
    suspend fun addCompletion(completion: HabitCompletion) {
        completionDao.insertCompletion(completion)
    }

    // Получить выполнения за дату
    suspend fun getCompletionsForDate(habitId: String, date: LocalDate): List<HabitCompletion> {
        val startOfDay = date.atStartOfDay()
        val endOfDay = date.atTime(23, 59, 59)

        val startMillis = startOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMillis = endOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        return completionDao.getCompletionsBetween(habitId, startMillis, endMillis)
    }

    // Проверить выполнена ли привычка на дату
    suspend fun isHabitCompletedOnDate(habitId: String, date: LocalDate): Boolean {
        val completions = getCompletionsForDate(habitId, date)
        return completions.isNotEmpty()
    }

    // Удалить выполнения за дату
    suspend fun deleteHabitCompletionsForDate(habitId: String, date: LocalDate) {
        val startOfDay = date.atStartOfDay()
        val endOfDay = date.atTime(23, 59, 59)

        val startMillis = startOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMillis = endOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val completions = completionDao.getCompletionsBetween(habitId, startMillis, endMillis)
        completions.forEach { completion ->
            completionDao.deleteCompletion(completion)
        }
    }

    // ========== PROGRESS METHODS ==========

    // Получить текущий прогресс привычки
    suspend fun getCurrentProgress(habitId: String): Float {
        val habit = habitDao.getHabitById(habitId) ?: return 0f
        val today = LocalDate.now()

        return when (habit.category) {
            HabitCategory.WATER -> {
                val completions = getCompletionsForDate(habitId, today)
                val totalMl = completions.sumOf { it.value }.toFloat()
                val goal = habit.targetValue ?: 2000f
                ((totalMl / goal) * 100f).coerceAtMost(100f)
            }
            HabitCategory.SLEEP -> {
                val completion = getCompletionsForDate(habitId, today).firstOrNull()
                if (completion != null) 100f else 0f
            }
            HabitCategory.PIGGY_BANK -> {
                val completions = completionDao.getAllCompletionsForHabit(habitId)
                val totalAmount = completions.sumOf { it.value }.toFloat()
                val goal = habit.targetValue ?: 50000f
                ((totalAmount / goal) * 100f).coerceAtMost(100f)
            }
            else -> {
                val isCompleted = isHabitCompletedOnDate(habitId, today)
                if (isCompleted) 100f else 0f
            }
        }
    }

    // Получить привычки с прогрессом на дату
    suspend fun getHabitsWithProgressForDate(date: LocalDate): List<Habit> {
        val habits = habitDao.getAllHabitsList()
        // В будущем можно добавить поле progress в Habit
        return habits
    }

    // ========== STREAK METHODS ==========

    // Получить текущую серию (streak)
    suspend fun getCurrentStreak(): Int {
        val allHabits = habitDao.getAllHabitsList()
        if (allHabits.isEmpty()) return 0

        var streak = 0
        var currentDate = LocalDate.now()

        // Проверяем каждый день назад
        while (true) {
            var allCompletedForDay = true

            for (habit in allHabits) {
                if (!isHabitCompletedOnDate(habit.id, currentDate)) {
                    allCompletedForDay = false
                    break
                }
            }

            if (!allCompletedForDay) {
                break
            }

            streak++
            currentDate = currentDate.minusDays(1)

            // Ограничение проверки (не больше 365 дней)
            if (streak > 365) break
        }

        return streak
    }

    // Получить лучшую серию
    suspend fun getBestStreak(): Int {
        // TODO: Implement best streak calculation
        return getCurrentStreak()
    }

    // ========== STATISTICS METHODS ==========

    // Получить общее количество выполнений
    suspend fun getTotalCompletions(): Int {
        return completionDao.getTotalCompletionsCount()
    }

    // Получить выполнения за период
    suspend fun getCompletionsBetween(habitId: String, startDate: LocalDate, endDate: LocalDate): List<HabitCompletion> {
        val startMillis = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMillis = endDate.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        return completionDao.getCompletionsBetween(habitId, startMillis, endMillis)
    }

    // Получить статистику за последние N дней
    suspend fun getStatisticsForLastDays(days: Int): Map<LocalDate, Int> {
        val allHabits = habitDao.getAllHabitsList()
        val stats = mutableMapOf<LocalDate, Int>()

        for (i in 0 until days) {
            val date = LocalDate.now().minusDays(i.toLong())
            var completedCount = 0

            for (habit in allHabits) {
                if (isHabitCompletedOnDate(habit.id, date)) {
                    completedCount++
                }
            }

            stats[date] = completedCount
        }

        return stats
    }

    // ========== WATER SPECIFIC ==========

    suspend fun getTotalWaterForDate(habitId: String, date: LocalDate): Float {
        val completions = getCompletionsForDate(habitId, date)
        return completions.sumOf { it.value }.toFloat()
    }

    suspend fun addWaterAmount(habitId: String, amount: Float) {
        val completion = HabitCompletion(
            id = java.util.UUID.randomUUID().toString(),
            habitId = habitId,
            completedAt = LocalDateTime.now(),
            value = amount.toDouble()
        )
        completionDao.insertCompletion(completion)
    }
}