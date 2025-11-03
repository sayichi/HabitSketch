package com.habitsketch.data

import androidx.room.*
import java.time.LocalDateTime

@Dao
interface AchievementDao {

    @Query("SELECT * FROM achievements ORDER BY unlockedDate DESC, id ASC")
    suspend fun getAllAchievements(): List<Achievement>

    @Query("SELECT * FROM achievements WHERE isUnlocked = 1 ORDER BY unlockedDate DESC")
    suspend fun getUnlockedAchievements(): List<Achievement>

    @Query("SELECT * FROM achievements WHERE isUnlocked = 0 ORDER BY progress DESC")
    suspend fun getLockedAchievements(): List<Achievement>

    @Query("SELECT * FROM achievements WHERE id = :achievementId")
    suspend fun getAchievementById(achievementId: String): Achievement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: Achievement)

    @Update
    suspend fun updateAchievement(achievement: Achievement)

    @Query("UPDATE achievements SET isUnlocked = 1, unlockedDate = :unlockedDate WHERE id = :achievementId")
    suspend fun unlockAchievement(achievementId: String, unlockedDate: LocalDateTime)

    @Query("UPDATE achievements SET progress = :progress WHERE id = :achievementId")
    suspend fun updateProgress(achievementId: String, progress: Float)

    @Query("SELECT COUNT(*) FROM achievements WHERE isUnlocked = 1")
    suspend fun getUnlockedCount(): Int

    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun getTotalCount(): Int

    @Query("DELETE FROM achievements WHERE id = :achievementId")
    suspend fun deleteAchievement(achievementId: String)

    @Query("DELETE FROM achievements")
    suspend fun deleteAllAchievements()
}