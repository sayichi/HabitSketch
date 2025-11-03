package com.habitsketch.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitsketch.data.Habit
import com.habitsketch.data.HabitCategory
import com.habitsketch.data.HabitCompletion
import com.habitsketch.repository.HabitRepository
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
class WaterHabitViewModel @Inject constructor(
    private val habitRepository: HabitRepository
) : ViewModel() {

    private val _waterProgress = MutableStateFlow(0f)
    val waterProgress: StateFlow<Float> = _waterProgress.asStateFlow()

    private val _currentAmount = MutableStateFlow(0f)
    val currentAmount: StateFlow<Float> = _currentAmount.asStateFlow()

    private val _currentGoal = MutableStateFlow(2000f)
    val currentGoal: StateFlow<Float> = _currentGoal.asStateFlow()

    private val _todayCompletions = MutableStateFlow<List<WaterCompletion>>(emptyList())
    val todayCompletions: StateFlow<List<WaterCompletion>> = _todayCompletions.asStateFlow()

    private var currentHabitId: String? = null

    init {
        loadHabit()
    }

    fun loadHabit() {
        viewModelScope.launch {
            try {
                val waterHabit = habitRepository.getHabitByCategory(HabitCategory.WATER)

                if (waterHabit != null) {
                    currentHabitId = waterHabit.id
                    _currentGoal.value = waterHabit.targetValue ?: 2000f
                    loadTodayCompletions()
                } else {
                    // Создаем привычку если не существует
                    createWaterHabit()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun createWaterHabit() {
        val habit = Habit(
            id = UUID.randomUUID().toString(),
            name = "Выпить 8 стаканов воды",
            category = HabitCategory.WATER,
            targetValue = 2000f,
            createdAt = LocalDateTime.now()
        )
        habitRepository.insertHabit(habit)
        currentHabitId = habit.id
    }

    private fun loadTodayCompletions() {
        viewModelScope.launch {
            try {
                currentHabitId?.let { habitId ->
                    val today = LocalDate.now()
                    val completions = habitRepository.getCompletionsForDate(habitId, today)

                    // Преобразуем в WaterCompletion
                    val waterCompletions = completions.map { completion ->
                        WaterCompletion(
                            id = completion.id,
                            volume = completion.value.toInt(),
                            time = completion.completedAt
                        )
                    }.sortedByDescending { it.time }

                    _todayCompletions.value = waterCompletions

                    // Подсчитываем общий объем
                    val totalAmount = completions.sumOf { it.value.toDouble() }.toFloat()
                    _currentAmount.value = totalAmount

                    // Вычисляем прогресс
                    val progress = (totalAmount / _currentGoal.value * 100f).coerceAtMost(100f)
                    _waterProgress.value = progress
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun addWater(volume: Float) {
        currentHabitId?.let { habitId ->
            try {
                val completion = HabitCompletion(
                    id = UUID.randomUUID().toString(),
                    habitId = habitId,
                    completedAt = LocalDateTime.now(),
                    value = volume.toDouble()
                )

                habitRepository.addCompletion(completion)
                loadTodayCompletions()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun updateDailyGoal(goalMl: Float) {
        currentHabitId?.let { habitId ->
            try {
                habitRepository.updateHabitTarget(habitId, goalMl)
                _currentGoal.value = goalMl

                // Пересчитываем прогресс
                val progress = (_currentAmount.value / goalMl * 100f).coerceAtMost(100f)
                _waterProgress.value = progress
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    data class WaterCompletion(
        val id: String,
        val volume: Int,
        val time: LocalDateTime
    )
}