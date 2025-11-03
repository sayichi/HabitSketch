package com.habitsketch.data

import androidx.room.*
import java.time.LocalDateTime

@Dao
interface HospitalVisitDao {

    @Query("SELECT * FROM hospital_visits WHERE habitId = :habitId ORDER BY visitDate ASC")
    suspend fun getVisitsByHabitId(habitId: String): List<HospitalVisit>

    @Query("SELECT * FROM hospital_visits WHERE habitId = :habitId AND visitDate >= :now AND isCompleted = 0 ORDER BY visitDate ASC")
    suspend fun getUpcomingVisits(habitId: String, now: LocalDateTime): List<HospitalVisit>

    @Query("SELECT * FROM hospital_visits WHERE habitId = :habitId AND isCompleted = 1 ORDER BY visitDate DESC")
    suspend fun getPastVisits(habitId: String): List<HospitalVisit>

    @Query("SELECT * FROM hospital_visits WHERE id = :visitId")
    suspend fun getVisitById(visitId: String): HospitalVisit?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisit(visit: HospitalVisit)

    @Update
    suspend fun updateVisit(visit: HospitalVisit)

    @Query("DELETE FROM hospital_visits WHERE id = :visitId")
    suspend fun deleteVisit(visitId: String)

    @Query("UPDATE hospital_visits SET isCompleted = 1 WHERE id = :visitId")
    suspend fun markVisitCompleted(visitId: String)

    @Query("SELECT * FROM hospital_visits WHERE habitId = :habitId AND DATE(visitDate) = DATE(:date)")
    suspend fun getVisitsForDate(habitId: String, date: LocalDateTime): List<HospitalVisit>

    @Query("DELETE FROM hospital_visits WHERE habitId = :habitId")
    suspend fun deleteAllVisitsForHabit(habitId: String)
}