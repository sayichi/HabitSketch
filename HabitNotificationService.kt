package com.habitsketch.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.habitsketch.repository.HabitRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class HabitNotificationService : Service() {

    @Inject
    lateinit var habitRepository: HabitRepository

    @Inject
    lateinit var workManager: WorkManager

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()
        scheduleAllHabitNotifications()
        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "habits_channel",
                "Напоминания о привычках",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления о времени выполнения привычек"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
                setShowBadge(true)
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun scheduleAllHabitNotifications() {
        CoroutineScope(Dispatchers.IO).launch {
            val habits = habitRepository.getActiveHabitsForNotifications().first()
            habits.forEach { habit ->
                habit.reminderTime?.let { timeString ->
                    scheduleDailyNotification(habit, timeString)
                }
            }
        }
    }

    private fun scheduleDailyNotification(habit: com.habitsketch.data.Habit, timeString: String) {
        val (hours, minutes) = timeString.split(":").map { it.toInt() }
        val triggerTime = calculateTriggerTime(hours, minutes)

        val workRequest = OneTimeWorkRequestBuilder<HabitNotificationWorker>()
            .setInitialDelay(triggerTime, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("habit_id" to habit.id))
            .addTag("habit_${habit.id}")
            .build()

        workManager.enqueueUniqueWork(
            "habit_${habit.id}_${System.currentTimeMillis()}",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    private fun calculateTriggerTime(hours: Int, minutes: Int): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hours)
            set(Calendar.MINUTE, minutes)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        return calendar.timeInMillis - System.currentTimeMillis()
    }

    companion object {
        fun startService(context: Context) {
            val intent = Intent(context, HabitNotificationService::class.java)
            context.startService(intent)
        }

        fun stopService(context: Context) {
            val intent = Intent(context, HabitNotificationService::class.java)
            context.stopService(intent)
        }
    }
}