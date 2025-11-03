package com.habitsketch.service

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.habitsketch.R
import com.habitsketch.data.HabitCategory
import com.habitsketch.repository.HabitRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NotificationWorker(
    context: Context,
    params: WorkerParameters,
    private val habitRepository: HabitRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                val habitId = inputData.getString("habit_id") ?: return@withContext Result.failure()
                showNotification(habitId)
                Result.success()
            } catch (e: Exception) {
                Result.failure()
            }
        }
    }

    private suspend fun showNotification(habitId: String) {
        // Здесь будет реализация показа уведомления
        // Пока заглушка
        createNotificationChannel()

        val notification = NotificationCompat.Builder(applicationContext, "habits_channel")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("HabitSketch")
            .setContentText("Время выполнить привычку!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        NotificationManagerCompat.from(applicationContext)
            .notify(habitId.hashCode(), notification)
    }

    private fun createNotificationChannel() {
        // Создание канала уведомлений (для API 26+)
        // Реализуем позже
    }

    private suspend fun getNotificationText(habitId: String): String {
        // TODO: Получить текст уведомления в зависимости от категории привычки
        return "Время выполнить вашу привычку!"
    }
}