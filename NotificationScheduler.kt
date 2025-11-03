package com.habitsketch.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.*
import com.habitsketch.data.Habit
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

class NotificationScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val workManager = WorkManager.getInstance(context)

    /**
     * Запланировать уведомление для привычки
     */
    fun scheduleHabitReminder(habit: Habit) {
        // Используем WorkManager для периодических уведомлений
        val workRequest = PeriodicWorkRequestBuilder<HabitNotificationWorker>(
            1, TimeUnit.DAYS,
            15, TimeUnit.MINUTES // Flex interval
        )
            .setInputData(
                workDataOf(
                    "habit_id" to habit.id,
                    "habit_name" to habit.name,
                    "habit_category" to habit.category.name
                )
            )
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(false)
                    .build()
            )
            .addTag("habit_${habit.id}")
            .build()

        workManager.enqueueUniquePeriodicWork(
            "habit_reminder_${habit.id}",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }

    /**
     * Запланировать одноразовое уведомление с задержкой
     */
    fun scheduleDelayedNotification(habitId: String, delayMs: Long) {
        val workRequest = OneTimeWorkRequestBuilder<HabitNotificationWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf("habit_id" to habitId)
            )
            .addTag("delayed_habit_$habitId")
            .build()

        workManager.enqueue(workRequest)
    }

    /**
     * Запланировать точное уведомление через AlarmManager
     */
    fun scheduleExactNotification(habitId: String, triggerTime: LocalDateTime) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = "HABIT_REMINDER"
            putExtra("habit_id", habitId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            habitId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAtMillis = triggerTime
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                // Fallback to inexact alarm
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    /**
     * Отменить все уведомления для привычки
     */
    fun cancelHabitReminders(habitId: String) {
        // Отменяем WorkManager задачи
        workManager.cancelAllWorkByTag("habit_$habitId")
        workManager.cancelAllWorkByTag("delayed_habit_$habitId")

        // Отменяем AlarmManager задачи
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            habitId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    /**
     * Запланировать ежедневное напоминание в определенное время
     */
    fun scheduleDailyReminder(habitId: String, hour: Int, minute: Int) {
        val now = LocalDateTime.now()
        var scheduledTime = now.withHour(hour).withMinute(minute).withSecond(0)

        // Если время уже прошло сегодня, планируем на завтра
        if (scheduledTime.isBefore(now)) {
            scheduledTime = scheduledTime.plusDays(1)
        }

        scheduleExactNotification(habitId, scheduledTime)
    }

    /**
     * Запланировать напоминания для всех активных привычек
     */
    fun scheduleAllHabitReminders(habits: List<Habit>) {
        habits.forEach { habit ->
            if (habit.isActive) {
                scheduleHabitReminder(habit)
            }
        }
    }

    /**
     * Отменить все уведомления
     */
    fun cancelAllReminders() {
        workManager.cancelAllWork()
    }

    companion object {
        const val DEFAULT_REMINDER_HOUR = 9
        const val DEFAULT_REMINDER_MINUTE = 0
        const val SNOOZE_DURATION_MS = 15 * 60 * 1000L // 15 минут
    }
}