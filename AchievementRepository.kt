package com.habitsketch.repository

import com.habitsketch.data.Achievement
import com.habitsketch.data.AchievementDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementRepository @Inject constructor(
    private val achievementDao: AchievementDao
) {

    suspend fun getAllAchievements(): List<Achievement> {
        return withContext(Dispatchers.IO) {
            achievementDao.getAllAchievements()
        }
    }

    suspend fun getUnlockedAchievements(): List<Achievement> {
        return withContext(Dispatchers.IO) {
            achievementDao.getUnlockedAchievements()
        }
    }

    suspend fun getLockedAchievements(): List<Achievement> {
        return withContext(Dispatchers.IO) {
            achievementDao.getLockedAchievements()
        }
    }

    suspend fun getAchievementById(achievementId: String): Achievement? {
        return withContext(Dispatchers.IO) {
            achievementDao.getAchievementById(achievementId)
        }
    }

    suspend fun insertAchievement(achievement: Achievement) {
        withContext(Dispatchers.IO) {
            achievementDao.insertAchievement(achievement)
        }
    }

    suspend fun updateAchievement(achievement: Achievement) {
        withContext(Dispatchers.IO) {
            achievementDao.updateAchievement(achievement)
        }
    }

    suspend fun unlockAchievement(achievementId: String) {
        withContext(Dispatchers.IO) {
            val now = LocalDateTime.now()
            achievementDao.unlockAchievement(achievementId, now)
        }
    }

    suspend fun updateProgress(achievementId: String, progress: Float) {
        withContext(Dispatchers.IO) {
            achievementDao.updateProgress(achievementId, progress)
        }
    }

    suspend fun getUnlockedCount(): Int {
        return withContext(Dispatchers.IO) {
            achievementDao.getUnlockedCount()
        }
    }

    suspend fun getTotalCount(): Int {
        return withContext(Dispatchers.IO) {
            achievementDao.getTotalCount()
        }
    }
}