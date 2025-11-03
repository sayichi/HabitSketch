package com.habitsketch.di

import android.content.Context
import androidx.room.Room
import com.habitsketch.data.*
import com.habitsketch.repository.*
import com.habitsketch.service.NotificationHelper
import com.habitsketch.util.PreferenceManager
import com.habitsketch.util.TipManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "habitsketch_database"
        )
            .addMigrations(AppDatabase.MIGRATION_3_4)
            .fallbackToDestructiveMigration() // Только для разработки!
            .build()
    }

    // ========== DAOs ==========

    @Provides
    @Singleton
    fun provideHabitDao(database: AppDatabase): HabitDao {
        return database.habitDao()
    }

    @Provides
    @Singleton
    fun provideHabitCompletionDao(database: AppDatabase): HabitCompletionDao {
        return database.completionDao()
    }

    @Provides
    @Singleton
    fun provideAchievementDao(database: AppDatabase): AchievementDao {
        return database.achievementDao()
    }

    @Provides
    @Singleton
    fun provideMentalPracticeDao(database: AppDatabase): MentalPracticeDao {
        return database.mentalPracticeDao()
    }

    @Provides
    @Singleton
    fun provideMedicationDao(database: AppDatabase): MedicationDao {
        return database.medicationDao()
    }

    @Provides
    @Singleton
    fun provideBillDao(database: AppDatabase): BillDao {
        return database.billDao()
    }

    @Provides
    @Singleton
    fun provideMoodEntryDao(database: AppDatabase): MoodEntryDao {
        return database.moodEntryDao()
    }

    @Provides
    @Singleton
    fun provideHospitalVisitDao(database: AppDatabase): HospitalVisitDao {
        return database.hospitalVisitDao()
    }

    @Provides
    @Singleton
    fun provideCleaningTaskDao(database: AppDatabase): CleaningTaskDao {
        return database.cleaningTaskDao()
    }

    @Provides
    @Singleton
    fun providePiggyBankDao(database: AppDatabase): PiggyBankDao {
        return database.piggyBankDao()
    }

    @Provides
    @Singleton
    fun provideSelfCareRoutineDao(database: AppDatabase): SelfCareRoutineDao {
        return database.selfCareRoutineDao()
    }

    // ========== Repositories ==========

    @Provides
    @Singleton
    fun provideHabitRepository(
        habitDao: HabitDao,
        completionDao: HabitCompletionDao
    ): HabitRepository {
        return HabitRepository(habitDao, completionDao)
    }

    @Provides
    @Singleton
    fun provideAchievementRepository(
        achievementDao: AchievementDao
    ): AchievementRepository {
        return AchievementRepository(achievementDao)
    }

    @Provides
    @Singleton
    fun provideMedicationRepository(
        medicationDao: MedicationDao
    ): MedicationRepository {
        return MedicationRepository(medicationDao)
    }

    @Provides
    @Singleton
    fun provideMentalHealthRepository(
        mentalPracticeDao: MentalPracticeDao,
        moodEntryDao: MoodEntryDao
    ): MentalHealthRepository {
        return MentalHealthRepository(mentalPracticeDao, moodEntryDao)
    }

    @Provides
    @Singleton
    fun provideFinanceRepository(
        billDao: BillDao
    ): FinanceRepository {
        return FinanceRepository(billDao)
    }

    @Provides
    @Singleton
    fun provideHospitalVisitRepository(
        hospitalVisitDao: HospitalVisitDao
    ): HospitalVisitRepository {
        return HospitalVisitRepository(hospitalVisitDao)
    }

    @Provides
    @Singleton
    fun provideCleaningTaskRepository(
        cleaningTaskDao: CleaningTaskDao
    ): CleaningTaskRepository {
        return CleaningTaskRepository(cleaningTaskDao)
    }

    @Provides
    @Singleton
    fun providePiggyBankRepository(
        piggyBankDao: PiggyBankDao
    ): PiggyBankRepository {
        return PiggyBankRepository(piggyBankDao)
    }

    @Provides
    @Singleton
    fun provideSelfCareRepository(
        selfCareRoutineDao: SelfCareRoutineDao
    ): SelfCareRepository {
        return SelfCareRepository(selfCareRoutineDao)
    }

    // ========== Utilities ==========

    @Provides
    @Singleton
    fun providePreferenceManager(
        @ApplicationContext context: Context
    ): PreferenceManager {
        return PreferenceManager(context)
    }

    @Provides
    @Singleton
    fun provideTipManager(
        @ApplicationContext context: Context
    ): TipManager {
        return TipManager(context)
    }

    @Provides
    @Singleton
    fun provideNotificationHelper(
        @ApplicationContext context: Context
    ): NotificationHelper {
        return NotificationHelper(context)
    }
}