package com.habitsketch.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitsketch.data.Habit
import com.habitsketch.data.HabitCategory
import com.habitsketch.repository.HabitRepository
import com.habitsketch.ui.habits.Exercise
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class ActivityHabitViewModel @Inject constructor(
    private val habitRepository: HabitRepository
) : ViewModel() {

    private val _exercises = MutableStateFlow<List<Exercise>>(emptyList())
    val exercises: StateFlow<List<Exercise>> = _exercises.asStateFlow()

    private val _workoutDuration = MutableStateFlow(30) // минуты
    val workoutDuration: StateFlow<Int> = _workoutDuration.asStateFlow()

    private val _workoutProgress = MutableStateFlow(0f)
    val workoutProgress: StateFlow<Float> = _workoutProgress.asStateFlow()

    private var currentHabitId: String? = null

    init {
        loadDefaultExercises()
    }

    fun loadHabit(habitId: String) {
        currentHabitId = habitId
        viewModelScope.launch {
            val habit = habitRepository.getHabitById(habitId)
            if (habit != null) {
                _workoutDuration.value = habit.targetValue?.toInt() ?: 30
                loadExercisesForToday(habitId)
            }
        }
    }

    fun loadDefaultActivityHabit() {
        viewModelScope.launch {
            val activityHabits = habitRepository.getHabitsByCategory(HabitCategory.ACTIVITY)
            if (activityHabits.isNotEmpty()) {
                loadHabit(activityHabits.first().id)
            } else {
                createDefaultActivityHabit()
            }
        }
    }

    private suspend fun createDefaultActivityHabit() {
        val habit = Habit(
            id = java.util.UUID.randomUUID().toString(),
            name = "Тренировка 30 минут",
            category = HabitCategory.ACTIVITY,
            targetValue = 30f,
            unit = "минут",
            reminderTime = "18:00",
            isReminderEnabled = true,
            createdAt = java.time.LocalDateTime.now()
        )
        habitRepository.insertOrUpdateHabit(habit)
        currentHabitId = habit.id
        loadDefaultExercises()
    }

    private fun loadDefaultExercises() {
        val defaultExercises = listOf(
            Exercise("1", "Приседания", 20, false),
            Exercise("2", "Отжимания", 15, false),
            Exercise("3", "Планка", 60, false),
            Exercise("4", "Прыжки", 30, false),
            Exercise("5", "Выпады", 20, false),
            Exercise("6", "Растяжка", 10, false)
        )
        _exercises.value = defaultExercises
        calculateProgress()
    }

    private suspend fun loadExercisesForToday(habitId: String) {
        val today = LocalDate.now()

        // Здесь можно загрузить сохраненные упражнения из БД
        // Пока используем дефолтные
        loadDefaultExercises()

        // Проверяем выполнение на сегодня
        val isCompleted = habitRepository.isHabitCompletedOnDate(habitId, today)
        if (isCompleted) {
            _workoutProgress.value = 100f
        }
    }

    fun addExercise(name: String, reps: Int) {
        viewModelScope.launch {
            val exercises = _exercises.value.toMutableList()
            val newExercise = Exercise(
                id = java.util.UUID.randomUUID().toString(),
                name = name,
                reps = reps,
                isCompleted = false
            )
            exercises.add(newExercise)
            _exercises.value = exercises
            calculateProgress()
        }
    }

    fun completeExercise(exerciseId: String) {
        viewModelScope.launch {
            val exercises = _exercises.value.toMutableList()
            val index = exercises.indexOfFirst { it.id == exerciseId }
            if (index != -1) {
                exercises[index] = exercises[index].copy(isCompleted = true)
                _exercises.value = exercises
                calculateProgress()
            }
        }
    }

    fun deleteExercise(exerciseId: String) {
        viewModelScope.launch {
            val exercises = _exercises.value.toMutableList()
            exercises.removeAll { it.id == exerciseId }
            _exercises.value = exercises
            calculateProgress()
        }
    }

    fun setWorkoutDuration(minutes: Int) {
        viewModelScope.launch {
            _workoutDuration.value = minutes

            // Обновляем в привычке
            val habitId = currentHabitId ?: return@launch
            val habit = habitRepository.getHabitById(habitId)
            if (habit != null) {
                val updatedHabit = habit.copy(targetValue = minutes.toFloat())
                habitRepository.insertOrUpdateHabit(updatedHabit)
            }
        }
    }

    fun completeWorkout() {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            // Отмечаем все упражнения как выполненные
            val exercises = _exercises.value.map { it.copy(isCompleted = true) }
            _exercises.value = exercises

            // Сохраняем выполнение в БД
            habitRepository.completeHabit(habitId, _workoutDuration.value.toFloat())

            _workoutProgress.value = 100f
        }
    }

    private fun calculateProgress() {
        val total = _exercises.value.size
        if (total == 0) {
            _workoutProgress.value = 0f
            return
        }

        val completed = _exercises.value.count { it.isCompleted }
        _workoutProgress.value = (completed.toFloat() / total) * 100f
    }

    fun refreshData() {
        currentHabitId?.let { loadExercisesForToday(it) }
    }
}