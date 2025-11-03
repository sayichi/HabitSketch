package com.habitsketch.repository

import com.habitsketch.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MentalHealthRepository @Inject constructor(
    private val habitDao: HabitDao,
    private val mentalPracticeDao: MentalPracticeDao,
    private val moodEntryDao: MoodEntryDao,
    private val completionDao: HabitCompletionDao
) {

    suspend fun getOrCreateDefaultHabit(): Habit = withContext(Dispatchers.IO) {
        val existingHabits = habitDao.getHabitsByCategory(HabitCategory.MENTAL_HEALTH)
        if (existingHabits.isNotEmpty()) {
            return@withContext existingHabits.first()
        }

        val habit = Habit(
            id = java.util.UUID.randomUUID().toString(),
            name = "Ментальное здоровье",
            category = HabitCategory.MENTAL_HEALTH,
            reminderTime = "20:00",
            isReminderEnabled = true,
            createdAt = LocalDateTime.now()
        )
        habitDao.insertHabit(habit)

        // Создаем базовые практики
        createDefaultPractices(habit.id)

        return@withContext habit
    }

    private suspend fun createDefaultPractices(habitId: String) {
        val defaultPractices = listOf(
            MentalPractice(
                id = java.util.UUID.randomUUID().toString(),
                habitId = habitId,
                name = "Медитация",
                duration = 10,
                icon = "🧘",
                createdAt = LocalDateTime.now()
            ),
            MentalPractice(
                id = java.util.UUID.randomUUID().toString(),
                habitId = habitId,
                name = "Дыхательные упражнения",
                duration = 5,
                icon = "🌬️",
                createdAt = LocalDateTime.now()
            ),
            MentalPractice(
                id = java.util.UUID.randomUUID().toString(),
                habitId = habitId,
                name = "Благодарности",
                duration = 5,
                icon = "🙏",
                createdAt = LocalDateTime.now()
            )
        )

        defaultPractices.forEach { practice ->
            mentalPracticeDao.insertPractice(practice)
        }
    }

    suspend fun getPracticesForHabit(habitId: String): List<MentalPractice> = withContext(Dispatchers.IO) {
        return@withContext mentalPracticeDao.getPracticesForHabit(habitId)
    }

    suspend fun getCompletedPracticesToday(habitId: String, date: LocalDate): List<String> = withContext(Dispatchers.IO) {
        val startOfDay = date.atStartOfDay()
        val endOfDay = date.atTime(23, 59, 59)

        val startMillis = startOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMillis = endOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val completions = completionDao.getAllCompletionsBetween(startMillis, endMillis)

        // В notes хранится ID практики
        return@withContext completions
            .filter { it.habitId == habitId && it.notes?.startsWith("practice:") == true }
            .mapNotNull { completion ->
                completion.notes?.removePrefix("practice:")
            }
    }

    suspend fun completePractice(practiceId: String, habitId: String) = withContext(Dispatchers.IO) {
        val completion = HabitCompletion(
            id = java.util.UUID.randomUUID().toString(),
            habitId = habitId,
            completedAt = LocalDateTime.now(),
            value = 1.0,
            notes = "practice:$practiceId"
        )
        completionDao.insertCompletion(completion)
    }

    suspend fun uncompletePractice(practiceId: String, habitId: String) = withContext(Dispatchers.IO) {
        val today = LocalDate.now()
        val startOfDay = today.atStartOfDay()
        val endOfDay = today.atTime(23, 59, 59)

        val startMillis = startOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMillis = endOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val completions = completionDao.getAllCompletionsBetween(startMillis, endMillis)

        completions
            .filter { it.habitId == habitId && it.notes == "practice:$practiceId" }
            .forEach { completion ->
                completionDao.deleteCompletion(completion)
            }
    }

    suspend fun getMoodHistory(habitId: String, days: Int): List<MoodEntry> = withContext(Dispatchers.IO) {
        val startDate = LocalDate.now().minusDays(days.toLong() - 1)
        return@withContext moodEntryDao.getMoodEntriesForHabitSince(habitId, startDate)
    }

    suspend fun addMoodEntry(entry: MoodEntry) = withContext(Dispatchers.IO) {
        // Проверяем, есть ли уже запись на сегодня
        val today = LocalDate.now()
        val existingEntry = moodEntryDao.getMoodEntryForDate(entry.habitId, today)

        if (existingEntry != null) {
            // Обновляем существующую запись
            val updated = existingEntry.copy(
                mood = entry.mood,
                notes = entry.notes,
                timestamp = LocalDateTime.now()
            )
            moodEntryDao.updateMoodEntry(updated)
        } else {
            // Создаем новую запись
            moodEntryDao.insertMoodEntry(entry)
        }
    }

    suspend fun addPractice(practice: MentalPractice) = withContext(Dispatchers.IO) {
        mentalPracticeDao.insertPractice(practice)
    }

    suspend fun updatePractice(practiceId: String, name: String) = withContext(Dispatchers.IO) {
        val practice = mentalPracticeDao.getPracticeById(practiceId)
        if (practice != null) {
            val updated = practice.copy(name = name)
            mentalPracticeDao.updatePractice(updated)
        }
    }

    suspend fun deletePractice(practiceId: String) = withContext(Dispatchers.IO) {
        val practice = mentalPracticeDao.getPracticeById(practiceId)
        if (practice != null) {
            mentalPracticeDao.deletePractice(practice)
        }
    }

    suspend fun isCompletedForDate(habitId: String, date: LocalDate): Boolean = withContext(Dispatchers.IO) {
        val practices = getPracticesForHabit(habitId)
        if (practices.isEmpty()) {
            // Если нет практик, проверяем наличие записи о настроении
            val moodEntry = moodEntryDao.getMoodEntryForDate(habitId, date)
            return@withContext moodEntry != null
        }

        val completedPracticesIds = getCompletedPracticesToday(habitId, date)
        val allCompleted = practices.all { practice -> completedPracticesIds.contains(practice.id) }

        return@withContext allCompleted
    }

    suspend fun getProgress(habitId: String, date: LocalDate): Float = withContext(Dispatchers.IO) {
        val practices = getPracticesForHabit(habitId)
        if (practices.isEmpty()) {
            // Если нет практик, прогресс зависит от настроения
            val moodEntry = moodEntryDao.getMoodEntryForDate(habitId, date)
            return@withContext if (moodEntry != null) 100f else 0f
        }

        val completedPracticesIds = getCompletedPracticesToday(habitId, date)
        val completedCount = practices.count { practice -> completedPracticesIds.contains(practice.id) }

        return@withContext (completedCount.toFloat() / practices.size) * 100f
    }

    suspend fun getAverageMood(habitId: String, days: Int): Float = withContext(Dispatchers.IO) {
        val moodEntries = getMoodHistory(habitId, days)
        if (moodEntries.isEmpty()) return@withContext 0f

        val average = moodEntries.map { it.mood }.average()
        return@withContext average.toFloat()
    }
}