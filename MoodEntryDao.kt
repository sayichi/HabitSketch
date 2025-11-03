package com.habitsketch.data

import androidx.room.*
import java.time.LocalDate

@Dao
interface MoodEntryDao {

    @Query("SELECT * FROM mood_entries WHERE habitId = :habitId ORDER BY date DESC")
    suspend fun getMoodEntriesByHabitId(habitId: String): List<MoodEntry>

    @Query("SELECT * FROM mood_entries WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun getMoodForDate(habitId: String, date: LocalDate): MoodEntry?

    @Query("SELECT * FROM mood_entries WHERE habitId = :habitId AND date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    suspend fun getMoodEntriesForDateRange(habitId: String, startDate: LocalDate, endDate: LocalDate): List<MoodEntry>

    @Query("SELECT * FROM mood_entries WHERE habitId = :habitId ORDER BY date DESC LIMIT :limit")
    suspend fun getRecentMoodEntries(habitId: String, limit: Int): List<MoodEntry>

    @Query("SELECT AVG(rating) FROM mood_entries WHERE habitId = :habitId")
    suspend fun getAverageMood(habitId: String): Double?

    @Query("SELECT AVG(rating) FROM mood_entries WHERE habitId = :habitId AND date BETWEEN :startDate AND :endDate")
    suspend fun getAverageMoodForPeriod(habitId: String, startDate: LocalDate, endDate: LocalDate): Double?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoodEntry(moodEntry: MoodEntry)

    @Update
    suspend fun updateMoodEntry(moodEntry: MoodEntry)

    @Query("DELETE FROM mood_entries WHERE id = :moodId")
    suspend fun deleteMoodEntry(moodId: String)

    @Query("DELETE FROM mood_entries WHERE habitId = :habitId")
    suspend fun deleteAllMoodEntriesForHabit(habitId: String)
}