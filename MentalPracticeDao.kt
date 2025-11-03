package com.habitsketch.data

import androidx.room.*

@Dao
interface MentalPracticeDao {

    @Query("SELECT * FROM mental_practices WHERE habitId = :habitId ORDER BY createdAt ASC")
    suspend fun getPracticesByHabitId(habitId: String): List<MentalPractice>

    @Query("SELECT * FROM mental_practices WHERE id = :practiceId")
    suspend fun getPracticeById(practiceId: String): MentalPractice?

    @Query("SELECT * FROM mental_practices WHERE habitId = :habitId AND duration <= :maxDuration ORDER BY duration ASC")
    suspend fun getPracticesByDuration(habitId: String, maxDuration: Int): List<MentalPractice>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPractice(practice: MentalPractice)

    @Update
    suspend fun updatePractice(practice: MentalPractice)

    @Query("DELETE FROM mental_practices WHERE id = :practiceId")
    suspend fun deletePractice(practiceId: String)

    @Query("DELETE FROM mental_practices WHERE habitId = :habitId")
    suspend fun deleteAllPracticesForHabit(habitId: String)

    @Query("SELECT COUNT(*) FROM mental_practices WHERE habitId = :habitId")
    suspend fun getPracticeCount(habitId: String): Int
}