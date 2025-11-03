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
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class SleepHabitViewModel @Inject constructor(
    private val habitRepository: HabitRepository
) : ViewModel() {

    private val _lastBedTime = MutableStateFlow<LocalTime?>(null)
    val lastBedTime: StateFlow<LocalTime?> = _lastBedTime.asStateFlow()

    private val _lastWakeTime = MutableStateFlow<LocalTime?>(null)
    val lastWakeTime: StateFlow<LocalTime?> = _lastWakeTime.asStateFlow()

    private val _sleepDuration = MutableStateFlow(0f)
    val sleepDuration: StateFlow<Float> = _sleepDuration.asStateFlow()

    private val _sleepQuality = MutableStateFlow("")
    val sleepQuality: StateFlow<String> = _sleepQuality.asStateFlow()

    private val _targetBedTime = MutableStateFlow(LocalTime.of(22, 0))
    val targetBedTime: StateFlow<LocalTime> = _targetBedTime.asStateFlow()

    private val _targetWakeTime = MutableStateFlow(LocalTime.of(6, 0))
    val targetWakeTime: StateFlow<LocalTime> = _targetWakeTime.asStateFlow()

    private val _weeklyData = MutableStateFlow<List<Pair<String, Float>>>(emptyList())
    val weeklyData: StateFlow<List<Pair<String, Float>>> = _weeklyData.asStateFlow()

    private val _averageSleepDuration = MutableStateFlow(0f)
    val averageSleepDuration: StateFlow<Float> = _averageSleepDuration.asStateFlow()

    private var currentHabitId: String? = null
    private var todayBedTime: LocalDateTime? = null

    fun loadHabit(habitId: String) {
        currentHabitId = habitId
        viewModelScope.launch {
            val habit = habitRepository.getHabitById(habitId)
            if (habit != null) {
                loadSleepData(habitId)
                loadWeeklyData(habitId)
            }
        }
    }

    fun loadDefaultSleepHabit() {
        viewModelScope.launch {
            val sleepHabits = habitRepository.getHabitsByCategory(HabitCategory.SLEEP)
            if (sleepHabits.isNotEmpty()) {
                loadHabit(sleepHabits.first().id)
            } else {
                createDefaultSleepHabit()
            }
        }
    }

    private suspend fun createDefaultSleepHabit() {
        val habit = Habit(
            id = java.util.UUID.randomUUID().toString(),
            name = "Спать 8 часов",
            category = HabitCategory.SLEEP,
            targetValue = 8f,
            unit = "часов",
            reminderTime = "22:00",
            isReminderEnabled = true,
            createdAt = LocalDateTime.now()
        )
        habitRepository.insertOrUpdateHabit(habit)
        currentHabitId = habit.id
    }

    private fun loadSleepData(habitId: String) {
        viewModelScope.launch {
            val today = LocalDate.now()
            val completions = habitRepository.getCompletionsForDate(habitId, today)

            if (completions.isNotEmpty()) {
                // Последняя запись - это время пробуждения
                val lastCompletion = completions.last()
                val wakeTime = lastCompletion.completedAt.toLocalTime()
                _lastWakeTime.value = wakeTime

                // Если есть время отхода ко сну (в value хранится)
                val duration = lastCompletion.value.toFloat()
                _sleepDuration.value = duration

                // Вычисляем время отхода ко сну
                val bedTime = wakeTime.minusHours(duration.toLong())
                    .minusMinutes(((duration % 1) * 60).toLong())
                _lastBedTime.value = bedTime

                // Оценка качества
                _sleepQuality.value = evaluateSleepQuality(duration)
            }
        }
    }

    private fun loadWeeklyData(habitId: String) {
        viewModelScope.launch {
            val data = mutableListOf<Pair<String, Float>>()
            val today = LocalDate.now()
            var totalDuration = 0f
            var daysWithData = 0

            for (i in 6 downTo 0) {
                val date = today.minusDays(i.toLong())
                val completions = habitRepository.getCompletionsForDate(habitId, date)

                val dayName = when (i) {
                    0 -> "Сегодня"
                    1 -> "Вчера"
                    else -> {
                        val formatter = DateTimeFormatter.ofPattern("EEE", java.util.Locale("ru"))
                        date.format(formatter)
                    }
                }

                if (completions.isNotEmpty()) {
                    val duration = completions.last().value.toFloat()
                    data.add(dayName to duration)
                    totalDuration += duration
                    daysWithData++
                } else {
                    data.add(dayName to 0f)
                }
            }

            _weeklyData.value = data
            _averageSleepDuration.value = if (daysWithData > 0) totalDuration / daysWithData else 0f
        }
    }

    fun recordBedTime(time: LocalTime) {
        viewModelScope.launch {
            _lastBedTime.value = time

            // Сохраняем как промежуточное значение
            todayBedTime = LocalDateTime.of(LocalDate.now(), time)
        }
    }

    fun recordWakeTime(time: LocalTime) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch
            val bedDateTime = todayBedTime ?: return@launch

            _lastWakeTime.value = time

            // Вычисляем длительность сна
            var wakeDateTime = LocalDateTime.of(LocalDate.now(), time)

            // Если проснулись раньше, чем легли (следующий день)
            if (wakeDateTime.isBefore(bedDateTime)) {
                wakeDateTime = wakeDateTime.plusDays(1)
            }

            val duration = java.time.Duration.between(bedDateTime, wakeDateTime)
            val hours = duration.toHours()
            val minutes = duration.toMinutes() % 60
            val totalHours = hours + (minutes / 60f)

            _sleepDuration.value = totalHours
            _sleepQuality.value = evaluateSleepQuality(totalHours)

            // Сохраняем в базу
            val completion = HabitCompletion(
                id = java.util.UUID.randomUUID().toString(),
                habitId = habitId,
                completedAt = wakeDateTime,
                value = totalHours.toDouble(),
                notes = "Bed: ${bedDateTime.toLocalTime()}, Wake: ${time}"
            )
            habitRepository.addCompletion(completion)

            // Обновляем данные
            loadSleepData(habitId)
            loadWeeklyData(habitId)

            // Сбрасываем временное значение
            todayBedTime = null
        }
    }

    fun setTargetSleepTime(bedTime: LocalTime, wakeTime: LocalTime) {
        viewModelScope.launch {
            _targetBedTime.value = bedTime
            _targetWakeTime.value = wakeTime

            // Сохраняем в привычку
            val habitId = currentHabitId ?: return@launch
            val habit = habitRepository.getHabitById(habitId)
            if (habit != null) {
                val updatedHabit = habit.copy(
                    reminderTime = bedTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                    notes = "Target: ${bedTime.format(DateTimeFormatter.ofPattern("HH:mm"))} - ${wakeTime.format(DateTimeFormatter.ofPattern("HH:mm"))}"
                )
                habitRepository.insertOrUpdateHabit(updatedHabit)
            }
        }
    }

    private fun evaluateSleepQuality(hours: Float): String {
        return when {
            hours < 4 -> "Очень мало 😴"
            hours < 6 -> "Недостаточно ⭐"
            hours in 6f..7f -> "Хорошо ⭐⭐"
            hours in 7f..9f -> "Отлично! ⭐⭐⭐"
            hours in 9f..10f -> "Хорошо ⭐⭐"
            else -> "Слишком много 😴"
        }
    }

    fun refreshData() {
        currentHabitId?.let { id ->
            loadSleepData(id)
            loadWeeklyData(id)
        }
    }
}