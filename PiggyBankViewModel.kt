package com.habitsketch.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitsketch.data.Habit
import com.habitsketch.data.HabitCategory
import com.habitsketch.data.PiggyBank
import com.habitsketch.repository.HabitRepository
import com.habitsketch.repository.PiggyBankRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.*
import javax.inject.Inject

@HiltViewModel
class PiggyBankViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val piggyBankRepository: PiggyBankRepository
) : ViewModel() {

    private val _currentAmount = MutableStateFlow(0f)
    val currentAmount: StateFlow<Float> = _currentAmount.asStateFlow()

    private val _goalAmount = MutableStateFlow(50000f)
    val goalAmount: StateFlow<Float> = _goalAmount.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    private var currentPiggyBankId: String? = null
    private var currentHabitId: String? = null

    fun loadPiggyBank() {
        viewModelScope.launch {
            try {
                val habit = habitRepository.getHabitByCategory(HabitCategory.PIGGY_BANK)

                if (habit != null) {
                    currentHabitId = habit.id
                    loadPiggyBankData(habit.id)
                } else {
                    createPiggyBankHabit()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun createPiggyBankHabit() {
        val habit = Habit(
            id = UUID.randomUUID().toString(),
            name = "Копилка",
            category = HabitCategory.PIGGY_BANK,
            targetValue = 50000f,
            createdAt = LocalDateTime.now()
        )
        habitRepository.insertHabit(habit)
        currentHabitId = habit.id

        // Создаем копилку
        val piggyBank = PiggyBank(
            id = UUID.randomUUID().toString(),
            habitId = habit.id,
            goalAmount = 50000f,
            currentAmount = 0f,
            currency = "RUB",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        piggyBankRepository.insertPiggyBank(piggyBank)
        currentPiggyBankId = piggyBank.id

        _goalAmount.value = 50000f
        _currentAmount.value = 0f
        _progress.value = 0f
    }

    private suspend fun loadPiggyBankData(habitId: String) {
        try {
            val piggyBank = piggyBankRepository.getPiggyBankByHabitId(habitId)

            if (piggyBank != null) {
                currentPiggyBankId = piggyBank.id
                _currentAmount.value = piggyBank.currentAmount
                _goalAmount.value = piggyBank.goalAmount
                calculateProgress()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun calculateProgress() {
        val progress = if (_goalAmount.value > 0) {
            (_currentAmount.value / _goalAmount.value * 100f).coerceAtMost(100f)
        } else {
            0f
        }
        _progress.value = progress
    }

    suspend fun deposit(amount: Float) {
        currentPiggyBankId?.let { piggyBankId ->
            try {
                val newAmount = _currentAmount.value + amount
                piggyBankRepository.updateAmount(piggyBankId, newAmount)

                _currentAmount.value = newAmount
                calculateProgress()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun withdraw(amount: Float) {
        currentPiggyBankId?.let { piggyBankId ->
            try {
                val newAmount = (_currentAmount.value - amount).coerceAtLeast(0f)
                piggyBankRepository.updateAmount(piggyBankId, newAmount)

                _currentAmount.value = newAmount
                calculateProgress()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun updateGoal(newGoal: Float) {
        currentPiggyBankId?.let { piggyBankId ->
            currentHabitId?.let { habitId ->
                try {
                    piggyBankRepository.updateGoal(piggyBankId, newGoal)
                    habitRepository.updateHabitTarget(habitId, newGoal)

                    _goalAmount.value = newGoal
                    calculateProgress()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}