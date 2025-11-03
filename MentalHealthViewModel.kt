package com.habitsketch.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitsketch.data.Habit
import com.habitsketch.data.HabitCategory
import com.habitsketch.data.HabitCompletion
import com.habitsketch.data.MentalPractice
import com.habitsketch.data.MoodEntry
import com.habitsketch.repository.HabitRepository
import com.habitsketch.repository.MentalHealthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*
import javax.inject.Inject

@HiltViewModel
class MentalHealthViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val mentalHealthRepository: MentalHealthRepository
) : ViewModel() {

    private val _practices = MutableStateFlow<List<PracticeItem>>(emptyList())
    val practices: StateFlow<List<PracticeItem>> = _practices.asStateFlow()

    private val _moodHistory = MutableStateFlow<List<MoodEntry>>(emptyList())
    val moodHistory: StateFlow<List<MoodEntry>> = _moodHistory.asStateFlow()

    private val _todayMood = MutableStateFlow<Int?>(null)
    val todayMood: StateFlow<Int?> = _todayMood.asStateFlow()

    private var currentHabitId: String? = null
    private var selectedPractice: PracticeItem? = null

    fun loadPractices() {
        viewModelScope.launch {
            try {
                val habit = habitRepository.getHabitByCategory(HabitCategory.MENTAL_HEALTH)

                if (habit != null) {
                    currentHabitId = habit.id
                    loadPracticesForHabit(habit.id)
                    loadMoodHistory(habit.id)
                } else {
                    createMentalHealthHabit()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun createMentalHealthHabit() {
        val habit = Habit(
            id = UUID.randomUUID().toString(),
            name = "Ментальное здоровье",
            category = HabitCategory.MENTAL_HEALTH,
            createdAt = LocalDateTime.now()
        )
        habitRepository.insertHabit(habit)
        currentHabitId = habit.id

        // Создаем стандартные практики
        createDefaultPractices(habit.id)
    }

    private suspend fun createDefaultPractices(habitId: String) {
        val defaultPractices = listOf(
            Triple("Медитация", 10, "Сосредоточьтесь на дыхании"),
            Triple("Дыхательные упражнения", 5, "Глубокое дыхание 4-7-8"),
            Triple("Ведение дневника", 15, "Запишите свои мысли"),
            Triple("Прогулка на природе", 30, "Прогулка на свежем воздухе"),
            Triple("Йога", 20, "Простые упражнения йоги"),
            Triple("Благодарность", 5, "Запишите 3 вещи, за которые благодарны")
        )

        defaultPractices.forEach { (name, duration, description) ->
            val practice = MentalPractice(
                id = UUID.randomUUID().toString(),
                habitId = habitId,
                name = name,
                duration = duration,
                description = description,
                createdAt = LocalDateTime.now()
            )
            mentalHealthRepository.insertPractice(practice)
        }

        loadPracticesForHabit(habitId)
    }

    private suspend fun loadPracticesForHabit(habitId: String) {
        try {
            val practices = mentalHealthRepository.getPracticesByHabitId(habitId)
            val practiceItems = practices.map { practice ->
                PracticeItem(
                    id = practice.id,
                    name = practice.name,
                    duration = practice.duration,
                    description = practice.description
                )
            }

            _practices.value = practiceItems
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun loadMoodHistory(habitId: String) {
        try {
            val last7Days = (0..6).map { LocalDate.now().minusDays(it.toLong()) }
            val moodEntries = mutableListOf<MoodEntry>()

            for (date in last7Days) {
                val mood = mentalHealthRepository.getMoodForDate(habitId, date)
                if (mood != null) {
                    moodEntries.add(mood)
                }
            }

            _moodHistory.value = moodEntries.sortedBy { it.date }

            // Загружаем сегодняшнее настроение
            val today = mentalHealthRepository.getMoodForDate(habitId, LocalDate.now())
            _todayMood.value = today?.rating
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun selectPractice(practice: PracticeItem) {
        selectedPractice = practice
    }

    suspend fun saveMood(rating: Int) {
        currentHabitId?.let { habitId ->
            try {
                val moodEntry = MoodEntry(
                    id = UUID.randomUUID().toString(),
                    habitId = habitId,
                    date = LocalDate.now(),
                    rating = rating,
                    createdAt = LocalDateTime.now()
                )

                mentalHealthRepository.insertMood(moodEntry)
                _todayMood.value = rating

                loadMoodHistory(habitId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun completePractice() {
        currentHabitId?.let { habitId ->
            selectedPractice?.let { practice ->
                try {
                    val completion = HabitCompletion(
                        id = UUID.randomUUID().toString(),
                        habitId = habitId,
                        completedAt = LocalDateTime.now(),
                        value = practice.duration.toDouble()
                    )

                    habitRepository.addCompletion(completion)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    suspend fun addPractice(name: String, duration: Int, description: String) {
        currentHabitId?.let { habitId ->
            try {
                val practice = MentalPractice(
                    id = UUID.randomUUID().toString(),
                    habitId = habitId,
                    name = name,
                    duration = duration,
                    description = description,
                    createdAt = LocalDateTime.now()
                )

                mentalHealthRepository.insertPractice(practice)
                loadPracticesForHabit(habitId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun deletePractice(practice: PracticeItem) {
        try {
            mentalHealthRepository.deletePractice(practice.id)
            currentHabitId?.let { loadPracticesForHabit(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    data class PracticeItem(
        val id: String,
        val name: String,
        val duration: Int,
        val description: String
    )
}