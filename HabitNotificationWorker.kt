package com.habitsketch.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.habitsketch.R
import com.habitsketch.data.HabitCategory
import com.habitsketch.repository.HabitRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class HabitNotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted private val params: WorkerParameters,
    private val habitRepository: HabitRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val habitId = inputData.getString("habit_id") ?: return Result.failure()
        val habitName = inputData.getString("habit_name") ?: "Привычка"
        val habitCategoryStr = inputData.getString("habit_category")

        return try {
            val habit = habitRepository.getHabitById(habitId)
            if (habit != null) {
                showNotification(habit.id, habit.name, habit.category)
            } else {
                showNotification(habitId, habitName, parseCategoryFromString(habitCategoryStr))
            }
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun showNotification(habitId: String, habitName: String, category: HabitCategory?) {
        val notificationId = habitId.hashCode()
        val (title, message) = getNotificationContent(habitName, category)

        val completeIntent = Intent(applicationContext, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_COMPLETE
            putExtra(NotificationActionReceiver.EXTRA_HABIT_ID, habitId)
            putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }

        val completePendingIntent = PendingIntent.getBroadcast(
            applicationContext,
            habitId.hashCode(),
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(applicationContext, NotificationHelper.CHANNEL_HABITS)
            .setSmallIcon(R.drawable.ic_app_logo)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(R.drawable.ic_check_sketch, "✅ Выполнено", completePendingIntent)
            .setAutoCancel(true)

        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, builder.build())
    }

    private fun getNotificationContent(habitName: String, category: HabitCategory?): Pair<String, String> {
        return when (category) {
            HabitCategory.WATER -> "💧 Вода" to "Пора выпить воды!"
            HabitCategory.SLEEP -> "😴 Сон" to "Пора готовиться ко сну."
            HabitCategory.SELF_CARE -> "✨ Уход" to "Время ухода за собой."
            else -> habitName to "Напоминание о привычке."
        }
    }

    private fun parseCategoryFromString(categoryStr: String?): HabitCategory? =
        try { categoryStr?.let { HabitCategory.valueOf(it) } } catch (_: Exception) { null }
}
