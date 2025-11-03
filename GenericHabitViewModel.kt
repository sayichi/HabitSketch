package com.habitsketch.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitsketch.data.Habit
import com.habitsketch.data.HabitCompletion
import com.habitsketch.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GenericHabitViewModel @Inject constructor(
    private val habitRepository: HabitRepository
) : ViewModel() {

    private val _habit = MutableStateFlow<Habit?>(null)
    val habit: StateFlow<Habit?> = _habit.asStateFlow()

    private val _completions = MutableStateFlow<List<HabitCompletion>>(emptyList())
    val completions: StateFlow<List<HabitCompletion>> = _completions.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    fun loadHabit(habitId: String) {
        viewModelScope.launch {
            val loadedHabit = habitRepository.getHabitById(habitId)
            _habit.value = loadedHabit

            if (loadedHabit != null) {
                val habitCompletions = habitRepository.getCompletionsByHabitId(habitId)
                _completions.value = habitCompletions
                calculateProgress(loadedHabit, habitCompletions)
            }
        }
    }

    fun completeHabit(value: Float = 1f) {
        viewModelScope.launch {
            val currentHabit = _habit.value
            if (currentHabit != null) {
                habitRepository.completeHabit(currentHabit.id, value)

                // Обновляем локальное состояние
                val newCompletion = HabitCompletion(
                    habitId = currentHabit.id,
                    value = value
                )
                _completions.value = _completions.value + newCompletion

                // Обновляем прогресс
                val updatedHabit = currentHabit.copy(currentValue = currentHabit.currentValue + value)
                _habit.value = updatedHabit
                calculateProgress(updatedHabit, _completions.value)
            }
        }
    }

    fun updateHabitValue(newValue: Float) {
        viewModelScope.launch {
            val currentHabit = _habit.value
            if (currentHabit != null) {
                habitRepository.updateHabitValue(currentHabit.id, newValue)
                val updatedHabit = currentHabit.copy(currentValue = newValue)
                _habit.value = updatedHabit
                calculateProgress(updatedHabit, _completions.value)
            }
        }
    }

    fun resetDailyProgress() {
        viewModelScope.launch {
            val currentHabit = _habit.value
            if (currentHabit != null) {
                habitRepository.updateHabitValue(currentHabit.id, 0f)
                val updatedHabit = currentHabit.copy(currentValue = 0f)
                _habit.value = updatedHabit
                calculateProgress(updatedHabit, _completions.value)
            }
        }
    }

    private fun calculateProgress(habit: Habit, completions: List<HabitCompletion>) {
        val progress = if (habit.targetValue > 0) {
            (habit.currentValue / habit.targetValue * 100f).coerceIn(0f, 100f)
        } else {
            0f
        }
        _progress.value = progress
    }

    fun getTodayCompletions(): List<HabitCompletion> {
        val today = System.currentTimeMillis()
        val startOfDay = today - (today % (24 * 60 * 60 * 1000))
        return _completions.value.filter { it.completionTime >= startOfDay }
    }
}