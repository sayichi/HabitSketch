package com.habitsketch.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitsketch.data.Habit
import com.habitsketch.repository.HabitRepository
import com.habitsketch.util.TipManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val tipManager: TipManager
) : ViewModel() {

    private val _habitsForToday = MutableLiveData<List<Habit>>()
    val habitsForToday: LiveData<List<Habit>> = _habitsForToday

    private val _streakDays = MutableLiveData<Int>()
    val streakDays: LiveData<Int> = _streakDays

    private val _efficiency = MutableLiveData<Int>()
    val efficiency: LiveData<Int> = _efficiency

    private val _dailyTip = MutableLiveData<String>()
    val dailyTip: LiveData<String> = _dailyTip

    init {
        loadHabitsForDate(LocalDate.now())
        loadStats()
        loadDailyTip()
    }

    fun loadHabitsForDate(date: LocalDate) {
        viewModelScope.launch {
            try {
                val habits = habitRepository.getTodayHabits()
                _habitsForToday.value = habits
                calculateEfficiency(habits, date)
            } catch (e: Exception) {
                _habitsForToday.value = emptyList()
                _efficiency.value = 0
            }
        }
    }

    private fun calculateEfficiency(habits: List<Habit>, date: LocalDate) {
        viewModelScope.launch {
            val total = habits.size
            if (total == 0) {
                _efficiency.value = 0
                return@launch
            }

            val completedHabits = habits.count { habit ->
                habitRepository.isHabitCompletedOnDate(habit.id, date)
            }

            val efficiencyPercent = if (total > 0) (completedHabits * 100) / total else 0
            _efficiency.value = efficiencyPercent
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            try {
                val streak = habitRepository.getCurrentStreak()
                _streakDays.value = streak
            } catch (e: Exception) {
                _streakDays.value = 0
            }
        }
    }

    private fun loadDailyTip() {
        viewModelScope.launch {
            try {
                val userProgress = _efficiency.value ?: 0
                val streak = _streakDays.value ?: 0
                _dailyTip.value = tipManager.getDailyTip(userProgress, streak)
            } catch (e: Exception) {
                _dailyTip.value = tipManager.getRandomTip()
            }
        }
    }

    fun completeHabit(habit: Habit, date: LocalDate, value: Float = 1f) {
        viewModelScope.launch {
            try {
                habitRepository.completeHabit(habit.id, value)
                loadHabitsForDate(date)
                loadStats()
                loadDailyTip()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun uncompleteHabit(habit: Habit, date: LocalDate) {
        viewModelScope.launch {
            try {
                habitRepository.deleteHabitCompletionsForDate(habit.id, date)
                loadHabitsForDate(date)
                loadStats()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    suspend fun isHabitCompletedOnDate(habitId: String, date: LocalDate): Boolean {
        return habitRepository.isHabitCompletedOnDate(habitId, date)
    }

    fun refreshData() {
        loadHabitsForDate(LocalDate.now())
        loadStats()
        loadDailyTip()
    }

    fun getHabitsWithProgress(date: LocalDate) {
        viewModelScope.launch {
            try {
                val habitsWithProgress = habitRepository.getHabitsWithProgressForDate(date)
                _habitsForToday.value = habitsWithProgress
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}