// AppDatabase.kt
package com.habitsketch.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context

@Database(
    entities = [
        Habit::class,
        HabitCompletion::class,
        Achievement::class,
        MentalPractice::class,
        Medication::class,
        Bill::class,
        MoodEntry::class,
        HospitalVisit::class,
        CleaningTask::class,
        PiggyBank::class,
        SelfCareRoutine::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun completionDao(): HabitCompletionDao
    abstract fun achievementDao(): AchievementDao
    abstract fun mentalPracticeDao(): MentalPracticeDao
    abstract fun medicationDao(): MedicationDao
    abstract fun billDao(): BillDao
    abstract fun moodEntryDao(): MoodEntryDao
    abstract fun hospitalVisitDao(): HospitalVisitDao
    abstract fun cleaningTaskDao(): CleaningTaskDao
    abstract fun piggyBankDao(): PiggyBankDao
    abstract fun selfCareRoutineDao(): SelfCareRoutineDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Миграция с версии 3 на 4
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Создание новых таблиц
                database.execSQL("""
                    CREATE TABLE hospital_visits (
                        id TEXT PRIMARY KEY NOT NULL,
                        habitId TEXT NOT NULL,
                        doctorName TEXT NOT NULL,
                        specialization TEXT NOT NULL,
                        visitDate INTEGER NOT NULL,
                        address TEXT NOT NULL,
                        notes TEXT,
                        isCompleted INTEGER NOT NULL DEFAULT 0,
                        reminderTime INTEGER,
                        createdAt INTEGER NOT NULL
                    )
                """)

                database.execSQL("""
                    CREATE TABLE cleaning_tasks (
                        id TEXT PRIMARY KEY NOT NULL,
                        habitId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        scheduleType TEXT NOT NULL,
                        daysOfWeek TEXT NOT NULL,
                        isCompleted INTEGER NOT NULL DEFAULT 0,
                        completedAt INTEGER,
                        targetDate INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                """)

                database.execSQL("""
                    CREATE TABLE piggy_banks (
                        id TEXT PRIMARY KEY NOT NULL,
                        habitId TEXT NOT NULL,
                        goalAmount REAL NOT NULL,
                        currentAmount REAL NOT NULL DEFAULT 0,
                        currency TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """)

                database.execSQL("""
                    CREATE TABLE self_care_routines (
                        id TEXT PRIMARY KEY NOT NULL,
                        habitId TEXT NOT NULL,
                        routineType TEXT NOT NULL,
                        tasks TEXT NOT NULL,
                        completedTasks TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """)

                // Создание индексов для улучшения производительности
                database.execSQL("CREATE INDEX index_hospital_visits_habitId ON hospital_visits(habitId)")
                database.execSQL("CREATE INDEX index_hospital_visits_visitDate ON hospital_visits(visitDate)")
                database.execSQL("CREATE INDEX index_cleaning_tasks_habitId ON cleaning_tasks(habitId)")
                database.execSQL("CREATE INDEX index_cleaning_tasks_targetDate ON cleaning_tasks(targetDate)")
                database.execSQL("CREATE INDEX index_piggy_banks_habitId ON piggy_banks(habitId)")
                database.execSQL("CREATE INDEX index_self_care_routines_habitId ON self_care_routines(habitId)")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "habitsketch_database"
                )
                    .addMigrations(MIGRATION_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}