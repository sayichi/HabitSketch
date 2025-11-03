package com.habitsketch.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitCompletionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: HabitCompletion)

    @Update
    suspend fun updateCompletion(completion: HabitCompletion)

    @Delete
    suspend fun deleteCompletion(completion: HabitCompletion)

    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId ORDER BY completedAt DESC")
    suspend fun getAllCompletionsForHabit(habitId: String): List<HabitCompletion>

    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId ORDER BY completedAt DESC")
    fun getCompletionsForHabitFlow(habitId: String): Flow<List<HabitCompletion>>

    @Query("""
        SELECT * FROM habit_completions 
        WHERE habitId = :habitId 
        AND completedAt >= :startMillis 
        AND completedAt <= :endMillis 
        ORDER BY completedAt DESC
    """)
    suspend fun getCompletionsBetween(
        habitId: String,
        startMillis: Long,
        endMillis: Long
    ): List<HabitCompletion>

    @Query("""
        SELECT * FROM habit_completions 
        WHERE habitId = :habitId 
        AND date(completedAt / 1000, 'unixepoch', 'localtime') = date(:dateMillis / 1000, 'unixepoch', 'localtime')
        ORDER BY completedAt DESC
    """)
    suspend fun getCompletionsForDate(habitId: String, dateMillis: Long): List<HabitCompletion>

    @Query("SELECT COUNT(*) FROM habit_completions")
    suspend fun getTotalCompletionsCount(): Int

    @Query("SELECT COUNT(*) FROM habit_completions WHERE habitId = :habitId")
    suspend fun getCompletionsCountForHabit(habitId: String): Int

    @Query("""
        SELECT * FROM habit_completions 
        WHERE completedAt >= :startMillis 
        AND completedAt <= :endMillis 
        ORDER BY completedAt DESC
    """)
    suspend fun getAllCompletionsBetween(startMillis: Long, endMillis: Long): List<HabitCompletion>

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId")
    suspend fun deleteAllCompletionsForHabit(habitId: String)

    @Query("""
        DELETE FROM habit_completions 
        WHERE habitId = :habitId 
        AND completedAt >= :startMillis 
        AND completedAt <= :endMillis
    """)
    suspend fun deleteCompletionsBetween(
        habitId: String,
        startMillis: Long,
        endMillis: Long
    )

    @Query("""
        SELECT SUM(value) FROM habit_completions 
        WHERE habitId = :habitId 
        AND completedAt >= :startMillis 
        AND completedAt <= :endMillis
    """)
    suspend fun getSumValueBetween(
        habitId: String,
        startMillis: Long,
        endMillis: Long
    ): Double?

    @Query("SELECT * FROM habit_completions ORDER BY completedAt DESC LIMIT :limit")
    suspend fun getRecentCompletions(limit: Int): List<HabitCompletion>
}