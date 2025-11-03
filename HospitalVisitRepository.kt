package com.habitsketch.repository

import com.habitsketch.data.HospitalVisit
import com.habitsketch.data.HospitalVisitDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HospitalVisitRepository @Inject constructor(
    private val hospitalVisitDao: HospitalVisitDao
) {

    suspend fun getVisitsByHabitId(habitId: String): List<HospitalVisit> {
        return withContext(Dispatchers.IO) {
            hospitalVisitDao.getVisitsByHabitId(habitId)
        }
    }

    suspend fun getUpcomingVisits(habitId: String): List<HospitalVisit> {
        return withContext(Dispatchers.IO) {
            val now = LocalDateTime.now()
            hospitalVisitDao.getUpcomingVisits(habitId, now)
        }
    }

    suspend fun getPastVisits(habitId: String): List<HospitalVisit> {
        return withContext(Dispatchers.IO) {
            hospitalVisitDao.getPastVisits(habitId)
        }
    }

    suspend fun getVisitById(visitId: String): HospitalVisit? {
        return withContext(Dispatchers.IO) {
            hospitalVisitDao.getVisitById(visitId)
        }
    }

    suspend fun insertVisit(visit: HospitalVisit) {
        withContext(Dispatchers.IO) {
            hospitalVisitDao.insertVisit(visit)
        }
    }

    suspend fun updateVisit(visit: HospitalVisit) {
        withContext(Dispatchers.IO) {
            hospitalVisitDao.updateVisit(visit)
        }
    }

    suspend fun deleteVisit(visitId: String) {
        withContext(Dispatchers.IO) {
            hospitalVisitDao.deleteVisit(visitId)
        }
    }

    suspend fun markVisitCompleted(visitId: String) {
        withContext(Dispatchers.IO) {
            hospitalVisitDao.markVisitCompleted(visitId)
        }
    }

    suspend fun getVisitsForDate(habitId: String, date: LocalDateTime): List<HospitalVisit> {
        return withContext(Dispatchers.IO) {
            hospitalVisitDao.getVisitsForDate(habitId, date)
        }
    }
}