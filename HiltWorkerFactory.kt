package com.habitsketch.di

import android.content.Context
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import com.habitsketch.HabitSketchApplication
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Главный класс приложения, в котором интегрируется Hilt с WorkManager.
 * Обеспечивает внедрение зависимостей (@Inject) в WorkManager'ы (в том числе HabitNotificationWorker).
 */
@HiltAndroidApp
class HabitSketchApplication : android.app.Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun getWorkManagerConfiguration(): Configuration {
        return Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        // Инициализация WorkManager с поддержкой Hilt
        WorkManager.initialize(
            this,
            getWorkManagerConfiguration()
        )
    }
}
