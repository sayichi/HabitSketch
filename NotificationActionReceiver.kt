package com.habitsketch.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.habitsketch.R
import com.habitsketch.data.HabitCompletion
import com.habitsketch.repository.HabitRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class NotificationActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var habitRepository: HabitRepository

    companion object {
        const val ACTION_COMPLETE = "com.habitsketch.ACTION_COMPLETE"
        const val ACTION_SNOOZE = "com.habitsketch.ACTION_SNOOZE"
        const val ACTION_WATER_250 = "com.habitsketch.ACTION_WATER_250"
        const val ACTION_WATER_500 = "com.habitsketch.ACTION_WATER_500"
        const val ACTION_WATER_350 = "com.habitsketch.ACTION_WATER_350"
        const val EXTRA_HABIT_ID = "habit_id"
        const val EXTRA_NOTIFICATION_ID = "notification_id"
        const val EXTRA_HABIT_NAME = "habit_name"
        const val EXTRA_HABIT_CATEGORY = "habit_category"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getStringExtra(EXTRA_HABIT_ID) ?: return
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
        val habitName = intent.getStringExtra(EXTRA_HABIT_NAME) ?: "Привычка"
        val habitCategory = intent.getStringExtra(EXTRA_HABIT_CATEGORY)

        when (intent.action) {
            ACTION_COMPLETE -> {
                completeHabit(context, habitId, notificationId, 1.0, habitName)
            }
            ACTION_SNOOZE -> {
                snoozeNotification(context, habitId, notificationId, habitName, habitCategory)
            }
            ACTION_WATER_250 -> {
                completeHabit(context, habitId, notificationId, 250.0, "Выпито 250мл воды")
            }
            ACTION_WATER_500 -> {
                completeHabit(context, habitId, notificationId, 500.0, "Выпито 500мл воды")
            }
            ACTION_WATER_350 -> {
                completeHabit(context, habitId, notificationId, 350.0, "Выпито 350мл воды")
            }
        }
    }

    private fun completeHabit(
        context: Context,
        habitId: String,
        notificationId: Int,
        value: Double,
        message: String
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val completion = HabitCompletion(
                    id = java.util.UUID.randomUUID().toString(),
                    habitId = habitId,
                    completedAt = LocalDateTime.now(),
                    value = value
                )
                habitRepository.addCompletion(completion)

                // Закрыть уведомление
                NotificationManagerCompat.from(context).cancel(notificationId)

                // Показать success уведомление
                val successMessage = if (value >= 100) {
                    "💧 $message"
                } else {
                    "✅ $message выполнена!"
                }
                showSuccessNotification(context, successMessage)

                // Вибрация
                vibrateSuccess(context)
            } catch (e: Exception) {
                showErrorNotification(context, "Ошибка при сохранении")
            }
        }
    }

    private fun snoozeNotification(
        context: Context,
        habitId: String,
        notificationId: Int,
        habitName: String,
        habitCategory: String?
    ) {
        // Закрыть текущее уведомление
        NotificationManagerCompat.from(context).cancel(notificationId)

        // Показать уведомление об отложении
        showSuccessNotification(context, "⏰ Напомню через 15 минут")

        // Запланировать новое уведомление через 15 минут
        scheduleDelayedNotification(context, habitId, habitName, habitCategory, 15)
    }

    private fun scheduleDelayedNotification(
        context: Context,
        habitId: String,
        habitName: String,
        habitCategory: String?,
        delayMinutes: Long
    ) {
        val workData = workDataOf(
            "habit_id" to habitId,
            "habit_name" to habitName,
            "habit_category" to habitCategory
        )

        val workRequest = OneTimeWorkRequestBuilder<HabitNotificationWorker>()
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
            .setInputData(workData)
            .addTag("snooze_$habitId")
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }

    private fun vibrateSuccess(context: Context) {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.vibrate(
                    VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                it.vibrate(200)
            }
        }
    }

    private fun showSuccessNotification(context: Context, message: String) {
        val notification = NotificationCompat.Builder(
            context,
            NotificationHelper.CHANNEL_REMINDERS
        )
            .setSmallIcon(R.drawable.ic_check_sketch)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setTimeoutAfter(3000)
            .build()

        NotificationManagerCompat.from(context).notify(
            System.currentTimeMillis().toInt(),
            notification
        )
    }

    private fun showErrorNotification(context: Context, message: String) {
        val notification = NotificationCompat.Builder(
            context,
            NotificationHelper.CHANNEL_REMINDERS
        )
            .setSmallIcon(R.drawable.ic_app_logo)
            .setContentTitle("Ошибка")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(
            System.currentTimeMillis().toInt(),
            notification
        )
    }
}