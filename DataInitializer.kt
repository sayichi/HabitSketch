package com.habitsketch.util

import android.content.Context
import com.habitsketch.data.*
import com.habitsketch.repository.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.util.*

class DataInitializer(
    private val context: Context,
    private val habitRepository: HabitRepository,
    private val achievementRepository: AchievementRepository,
    private val mentalHealthRepository: MentalHealthRepository
) {

    suspend fun initializeDefaultData() {
        withContext(Dispatchers.IO) {
            // Проверяем, нужна ли инициализация
            val preferences = PreferenceManager(context)
            if (!preferences.isFirstLaunch()) {
                return@withContext
            }

            // Инициализируем достижения
            initializeAchievements()

            // Инициализируем стандартные ментальные практики
            initializeMentalPractices()

            ErrorHandler.logInfo("DataInitializer", "Default data initialized successfully")
        }
    }

    private suspend fun initializeAchievements() {
        val achievements = listOf(
            // Серии
            Achievement(
                id = UUID.randomUUID().toString(),
                title = "Первые шаги",
                description = "Завершите 1 день",
                iconRes = "ic_achievement",
                isUnlocked = false,
                progress = 0f,
                category = "streak",
                requirement = 1f,
                createdAt = LocalDateTime.now()
            ),
            Achievement(
                id = UUID.randomUUID().toString(),
                title = "Недельный марафон",
                description = "7 дней подряд",
                iconRes = "ic_achievement",
                isUnlocked = false,
                progress = 0f,
                category = "streak",
                requirement = 7f,
                createdAt = LocalDateTime.now()
            ),
            Achievement(
                id = UUID.randomUUID().toString(),
                title = "Месяц дисциплины",
                description = "30 дней подряд",
                iconRes = "ic_achievement",
                isUnlocked = false,
                progress = 0f,
                category = "streak",
                requirement = 30f,
                createdAt = LocalDateTime.now()
            ),
            Achievement(
                id = UUID.randomUUID().toString(),
                title = "Центурион",
                description = "100 дней подряд",
                iconRes = "ic_achievement",
                isUnlocked = false,
                progress = 0f,
                category = "streak",
                requirement = 100f,
                createdAt = LocalDateTime.now()
            ),

            // Вода
            Achievement(
                id = UUID.randomUUID().toString(),
                title = "Гидратация 10л",
                description = "Выпейте 10 литров воды",
                iconRes = "ic_water",
                isUnlocked = false,
                progress = 0f,
                category = "water",
                requirement = 10f,
                createdAt = LocalDateTime.now()
            ),
            Achievement(
                id = UUID.randomUUID().toString(),
                title = "Гидратация 100л",
                description = "Выпейте 100 литров воды",
                iconRes = "ic_water",
                isUnlocked = false,
                progress = 0f,
                category = "water",
                requirement = 100f,
                createdAt = LocalDateTime.now()
            ),

            // Сон
            Achievement(
                id = UUID.randomUUID().toString(),
                title = "Режим сна",
                description = "7 дней здорового сна подряд",
                iconRes = "ic_sleep",
                isUnlocked = false,
                progress = 0f,
                category = "sleep",
                requirement = 7f,
                createdAt = LocalDateTime.now()
            ),

            // Активность
            Achievement(
                id = UUID.randomUUID().toString(),
                title = "Спортсмен",
                description = "30 тренировок",
                iconRes = "ic_activity",
                isUnlocked = false,
                progress = 0f,
                category = "activity",
                requirement = 30f,
                createdAt = LocalDateTime.now()
            ),

            // Универсальные
            Achievement(
                id = UUID.randomUUID().toString(),
                title = "Мультизадачность",
                description = "Завершите привычки во всех категориях",
                iconRes = "ic_achievement",
                isUnlocked = false,
                progress = 0f,
                category = "all_categories",
                requirement = 10f,
                createdAt = LocalDateTime.now()
            ),
            Achievement(
                id = UUID.randomUUID().toString(),
                title = "Идеальный день",
                description = "Завершите все привычки за один день",
                iconRes = "ic_achievement",
                isUnlocked = false,
                progress = 0f,
                category = "perfect_day",
                requirement = 1f,
                createdAt = LocalDateTime.now()
            )
        )

        achievements.forEach { achievement ->
            try {
                achievementRepository.insertAchievement(achievement)
            } catch (e: Exception) {
                ErrorHandler.log("DataInitializer", "Error inserting achievement", e)
            }
        }
    }

    private suspend fun initializeMentalPractices() {
        // Практики будут создаваться при создании привычки ментального здоровья
        // через MentalHealthViewModel
    }

    suspend fun checkAndUnlockAchievements(
        habitCompletions: List<HabitCompletion>,
        habits: List<Habit>
    ) {
        withContext(Dispatchers.IO) {
            val allAchievements = achievementRepository.getAllAchievements()

            allAchievements.filter { !it.isUnlocked }.forEach { achievement ->
                val progress = calculateAchievementProgress(achievement, habitCompletions, habits)

                // Обновляем прогресс
                achievementRepository.updateProgress(achievement.id, progress)

                // Проверяем разблокировку
                if (progress >= achievement.requirement) {
                    achievementRepository.unlockAchievement(achievement.id)
                    ErrorHandler.logInfo(
                        "DataInitializer",
                        "Achievement unlocked: ${achievement.title}"
                    )
                }
            }
        }
    }

    private fun calculateAchievementProgress(
        achievement: Achievement,
        completions: List<HabitCompletion>,
        habits: List<Habit>
    ): Float {
        return when (achievement.category) {
            "streak" -> {
                // Подсчитываем текущую серию
                calculateCurrentStreak(completions).toFloat()
            }
            "water" -> {
                // Подсчитываем общий объем воды
                val waterHabit = habits.find { it.category == HabitCategory.WATER }
                waterHabit?.let { habit ->
                    val waterCompletions = completions.filter { it.habitId == habit.id }
                    (waterCompletions.sumOf { it.value } / 1000f).toFloat() // В литрах
                } ?: 0f
            }
            "sleep" -> {
                // Подсчитываем дни с хорошим сном
                val sleepHabit = habits.find { it.category == HabitCategory.SLEEP }
                sleepHabit?.let { habit ->
                    val sleepCompletions = completions.filter {
                        it.habitId == habit.id && it.value >= 7.0
                    }
                    sleepCompletions.size.toFloat()
                } ?: 0f
            }
            "activity" -> {
                // Подсчитываем количество тренировок
                val activityHabit = habits.find { it.category == HabitCategory.ACTIVITY }
                activityHabit?.let { habit ->
                    completions.count { it.habitId == habit.id }.toFloat()
                } ?: 0f
            }
            "all_categories" -> {
                // Подсчитываем количество категорий с завершенными привычками
                HabitCategory.values().count { category ->
                    val categoryHabit = habits.find { it.category == category }
                    categoryHabit?.let { habit ->
                        completions.any { it.habitId == habit.id }
                    } ?: false
                }.toFloat()
            }
            "perfect_day" -> {
                // Проверяем есть ли день когда все привычки завершены
                // Упрощенная логика
                0f // TODO: Реализовать полную проверку
            }
            else -> 0f
        }
    }

    private fun calculateCurrentStreak(completions: List<HabitCompletion>): Int {
        if (completions.isEmpty()) return 0

        var streak = 0
        var currentDate = java.time.LocalDate.now()

        while (true) {
            val hasCompletionOnDate = completions.any { completion ->
                completion.completedAt.toLocalDate() == currentDate
            }

            if (hasCompletionOnDate) {
                streak++
                currentDate = currentDate.minusDays(1)
            } else {
                break
            }
        }

        return streak
    }
}