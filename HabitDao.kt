package com.habitsketch.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    /**
     * Получить все активные привычки
     */
    @Query("SELECT * FROM habits WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getActiveHabits(): Flow<List<Habit>>

    /**
     * Получить все привычки (включая неактивные)
     */
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun getAllHabits(): Flow<List<Habit>>

    /**
     * Получить все привычки синхронно (для внутреннего использования)
     */
    @Query("SELECT * FROM habits")
    suspend fun getAllHabitsSync(): List<Habit>

    /**
     * Получить привычки по категории
     */
    @Query("SELECT * FROM habits WHERE category = :category AND isActive = 1 ORDER BY createdAt DESC")
    fun getHabitsByCategory(category: HabitCategory): Flow<List<Habit>>

    /**
     * Получить активные привычки с установленными напоминаниями
     */
    @Query("SELECT * FROM habits WHERE isActive = 1 AND reminderTime IS NOT NULL")
    fun getActiveHabitsForNotifications(): Flow<List<Habit>>

    /**
     * Получить привычку по ID
     */
    @Query("SELECT * FROM habits WHERE id = :habitId LIMIT 1")
    suspend fun getHabitById(habitId: String): Habit?

    /**
     * Вставить новую привычку
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit)

    /**
     * Вставить несколько привычек
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(habits: List<Habit>)

    /**
     * Обновить привычку
     */
    @Update
    suspend fun updateHabit(habit: Habit)

    /**
     * Удалить привычку
     */
    @Delete
    suspend fun deleteHabit(habit: Habit)

    /**
     * Удалить привычку по ID
     */
    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabitById(habitId: String)

    /**
     * Обновить значение выполнения привычки
     */
    @Query("UPDATE habits SET currentValue = :value WHERE id = :habitId")
    suspend fun updateHabitValue(habitId: String, value: Float)

    /**
     * Обновить время напоминания
     */
    @Query("UPDATE habits SET reminderTime = :reminderTime WHERE id = :habitId")
    suspend fun updateReminderTime(habitId: String, reminderTime: String?)

    /**
     * Обновить целевое значение
     */
    @Query("UPDATE habits SET targetValue = :targetValue WHERE id = :habitId")
    suspend fun updateTargetValue(habitId: String, targetValue: Float)

    /**
     * Деактивировать привычку
     */
    @Query("UPDATE habits SET isActive = 0 WHERE id = :habitId")
    suspend fun deactivateHabit(habitId: String)

    /**
     * Активировать привычку
     */
    @Query("UPDATE habits SET isActive = 1 WHERE id = :habitId")
    suspend fun activateHabit(habitId: String)

    /**
     * Получить количество активных привычек
     */
    @Query("SELECT COUNT(*) FROM habits WHERE isActive = 1")
    suspend fun getActiveHabitsCount(): Int

    /**
     * Получить количество привычек по категории
     */
    @Query("SELECT COUNT(*) FROM habits WHERE category = :category AND isActive = 1")
    suspend fun getHabitsCountByCategory(category: HabitCategory): Int

    /**
     * Сбросить дневные значения всех привычек
     */
    @Query("UPDATE habits SET currentValue = 0")
    suspend fun resetAllHabitValues()
}