package com.habitsketch.service

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.habitsketch.repository.HabitRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.Calendar

@HiltWorker
class DailySummaryWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val habitRepository: HabitRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val yesterdayStats = calculateYesterdayStats()
            showDailySummaryNotification(yesterdayStats)
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private suspend fun calculateYesterdayStats(): DailyStats {
        val habits = habitRepository.getActiveHabitsForNotifications().first()
        var completedHabits = 0
        var totalProgress = 0f

        habits.forEach { habit ->
            val completions = habitRepository.getTodayCompletions(habit.id)
            val completedValue = completions.sumOf { it.value.toDouble() }.toFloat()
            if (completedValue >= habit.targetValue) {
                completedHabits++
            }
            totalProgress += (completedValue / habit.targetValue).coerceIn(0f, 1f)
        }

        val efficiency = if (habits.isNotEmpty()) {
            (completedHabits.toFloat() / habits.size * 100f).toInt()
        } else {
            0
        }

        return DailyStats(
            totalHabits = habits.size,
            completedHabits = completedHabits,
            efficiency = efficiency,
            averageProgress = if (habits.isNotEmpty()) (totalProgress / habits.size * 100f).toInt() else 0
        )
    }

    private fun showDailySummaryNotification(stats: DailyStats) {
        val notificationHelper = NotificationHelper(applicationContext)
        val notification = notificationHelper.createDailySummaryNotification(stats)

        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        notificationManager.notify(DAILY_SUMMARY_ID, notification)
    }

    companion object {
        const val DAILY_SUMMARY_ID = 1001
    }
}

data class DailyStats(
    val totalHabits: Int,
    val completedHabits: Int,
    val efficiency: Int,
    val averageProgress: Int
)