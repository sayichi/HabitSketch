package com.habitsketch.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.habitsketch.data.Habit
import com.habitsketch.data.HabitCategory
import com.habitsketch.service.NotificationActionReceiver

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_HABITS = "habits_channel"
        const val CHANNEL_REMINDERS = "reminders_channel"
    }

    fun createHabitNotification(habit: Habit): Notification {
        return createHabitNotificationWithActions(habit)
    }

    fun createHabitNotificationWithActions(habit: Habit): Notification {
        val notificationId = habit.id.hashCode()
        val (title, message) = getNotificationContent(habit)

        val builder = NotificationCompat.Builder(context, CHANNEL_HABITS)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // временная иконка
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setTimeoutAfter(3600000)

        // Специальные кнопки для воды
        if (habit.category == HabitCategory.WATER) {
            builder.addAction(createWaterAction(habit.id, notificationId, 250))
                .addAction(createWaterAction(habit.id, notificationId, 500))
                .addAction(createWaterAction(habit.id, notificationId, 350))
        } else {
            // Стандартные кнопки
            builder.addAction(createCompleteAction(habit.id, notificationId))
                .addAction(createSnoozeAction(habit.id, notificationId))
        }

        return builder.build()
    }

    private fun getNotificationContent(habit: Habit): Pair<String, String> {
        val title = habit.name
        val message = "Время выполнить привычку!"
        return Pair(title, message)
    }

    private fun createCompleteAction(habitId: String, notificationId: Int): NotificationCompat.Action {
        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_COMPLETE
            putExtra(NotificationActionReceiver.EXTRA_HABIT_ID, habitId)
            putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            habitId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_save, // временная иконка
            "✅ Выполнено",
            pendingIntent
        ).build()
    }

    private fun createSnoozeAction(habitId: String, notificationId: Int): NotificationCompat.Action {
        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_SNOOZE
            putExtra(NotificationActionReceiver.EXTRA_HABIT_ID, habitId)
            putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            habitId.hashCode() + 1000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_revert, // временная иконка
            "⏰ Позже",
            pendingIntent
        ).build()
    }

    private fun createWaterAction(
        habitId: String,
        notificationId: Int,
        ml: Int
    ): NotificationCompat.Action {
        val action = when (ml) {
            250 -> NotificationActionReceiver.ACTION_WATER_250
            500 -> NotificationActionReceiver.ACTION_WATER_500
            350 -> NotificationActionReceiver.ACTION_WATER_350
            else -> NotificationActionReceiver.ACTION_COMPLETE
        }

        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            this.action = action
            putExtra(NotificationActionReceiver.EXTRA_HABIT_ID, habitId)
            putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            habitId.hashCode() + ml,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_save, // временная иконка
            "${ml}мл",
            pendingIntent
        ).build()
    }

    fun createNotificationChannels() {
        // Создание каналов уведомлений
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val habitsChannel = NotificationChannel(
                CHANNEL_HABITS,
                "Напоминания о привычках",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления о времени выполнения привычек"
            }

            val remindersChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                "Напоминания",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Общие напоминания"
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(habitsChannel)
            notificationManager.createNotificationChannel(remindersChannel)
        }
    }
}