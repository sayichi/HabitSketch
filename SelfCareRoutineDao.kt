package com.habitsketch.data

import androidx.room.*

@Dao
interface SelfCareRoutineDao {

    @Query("SELECT * FROM self_care_routines WHERE habitId = :habitId AND routineType = :routineType LIMIT 1")
    suspend fun getRoutine(habitId: String, routineType: String): SelfCareRoutine?

    @Query("SELECT * FROM self_care_routines WHERE habitId = :habitId ORDER BY createdAt ASC")
    suspend fun getRoutinesByHabitId(habitId: String): List<SelfCareRoutine>

    @Query("SELECT * FROM self_care_routines WHERE id = :routineId")
    suspend fun getRoutineById(routineId: String): SelfCareRoutine?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: SelfCareRoutine)

    @Update
    suspend fun updateRoutine(routine: SelfCareRoutine)

    @Query("DELETE FROM self_care_routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: String)

    @Query("DELETE FROM self_care_routines WHERE habitId = :habitId")
    suspend fun deleteAllRoutinesForHabit(habitId: String)

    @Query("UPDATE self_care_routines SET completedTasks = :completedTasks, updatedAt = :updatedAt WHERE id = :routineId")
    suspend fun updateCompletedTasks(routineId: String, completedTasks: List<String>, updatedAt: LocalDateTime)
}