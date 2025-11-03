package com.habitsketch.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.habitsketch.repository.HabitRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class NotificationReceiver : BroadcastReceiver() {

    @Inject
    lateinit var habitRepository: HabitRepository

    @Inject
    lateinit var notificationScheduler: NotificationScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getStringExtra("habit_id") ?: return

        when (intent.action) {
            "COMPLETE_ACTION" -> {
                // Отмечаем привычку как выполненную
                CoroutineScope(Dispatchers.IO).launch {
                    habitRepository.completeHabit(habitId, 1f)

                    // Отменяем уведомление
                    NotificationManagerCompat.from(context).cancel(habitId.hashCode())

                    // Показываем уведомление о успешном выполнении
                    showCompletionNotification(context, habitId)
                }
            }
            "REMIND_LATER_ACTION" -> {
                // Планируем напоминание через 30 минут
                notificationScheduler.scheduleReminder(habitId, 30)

                // Отменяем текущее уведомление
                NotificationManagerCompat.from(context).cancel(habitId.hashCode())
            }
        }
    }

    private suspend fun showCompletionNotification(context: Context, habitId: String) {
        val habit = habitRepository.getHabitById(habitId)
        habit?.let {
            val notificationHelper = NotificationHelper(context)
            val notification = notificationHelper.createHabitNotification(habit)
                .setContentTitle("✅ Выполнено!")
                .setContentText("Привычка \"${it.name}\" отмечена как выполненная")
                .clearActions()
                .build()

            NotificationManagerCompat.from(context)
                .notify(habitId.hashCode() + 1000, notification)
        }
    }
}