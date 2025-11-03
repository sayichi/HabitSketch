package com.habitsketch.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitsketch.data.CleaningTask
import com.habitsketch.data.Habit
import com.habitsketch.data.HabitCategory
import com.habitsketch.repository.CleaningTaskRepository
import com.habitsketch.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*
import javax.inject.Inject

@HiltViewModel
class CleaningHabitViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val cleaningTaskRepository: CleaningTaskRepository
) : ViewModel() {

    private val _tasks = MutableStateFlow<List<CleaningTaskItem>>(emptyList())
    val tasks: StateFlow<List<CleaningTaskItem>> = _tasks.asStateFlow()

    private var currentHabitId: String? = null
    private var currentFilter = "TODAY"

    fun loadTasks() {
        viewModelScope.launch {
            try {
                val habit = habitRepository.getHabitByCategory(HabitCategory.CLEANING)

                if (habit != null) {
                    currentHabitId = habit.id
                    loadTasksForHabit(habit.id)
                } else {
                    createCleaningHabit()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun createCleaningHabit() {
        val habit = Habit(
            id = UUID.randomUUID().toString(),
            name = "Уборка",
            category = HabitCategory.CLEANING,
            createdAt = LocalDateTime.now()
        )
        habitRepository.insertHabit(habit)
        currentHabitId = habit.id

        // Создаем несколько стандартных задач
        createDefaultTasks(habit.id)
    }

    private suspend fun createDefaultTasks(habitId: String) {
        val defaultTasks = listOf(
            Triple("Пропылесосить", "DAILY", emptyList<DayOfWeek>()),
            Triple("Помыть посуду", "DAILY", emptyList<DayOfWeek>()),
            Triple("Вынести мусор", "DAYS_OF_WEEK", listOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)),
            Triple("Помыть полы", "WEEKLY", emptyList<DayOfWeek>()),
            Triple("Смена постельного белья", "WEEKLY", emptyList<DayOfWeek>())
        )

        defaultTasks.forEach { (name, scheduleType, days) ->
            val task = CleaningTask(
                id = UUID.randomUUID().toString(),
                habitId = habitId,
                name = name,
                scheduleType = scheduleType,
                daysOfWeek = days,
                isCompleted = false,
                targetDate = LocalDate.now(),
                createdAt = LocalDateTime.now()
            )
            cleaningTaskRepository.insertTask(task)
        }

        loadTasksForHabit(habitId)
    }

    private suspend fun loadTasksForHabit(habitId: String) {
        try {
            val allTasks = cleaningTaskRepository.getTasksByHabitId(habitId)
            val today = LocalDate.now()

            val filteredTasks = when (currentFilter) {
                "TODAY" -> allTasks.filter { shouldShowToday(it, today) }
                "WEEK" -> allTasks.filter { shouldShowThisWeek(it, today) }
                "ALL" -> allTasks
                else -> allTasks
            }

            val taskItems = filteredTasks.map { task ->
                CleaningTaskItem(
                    id = task.id,
                    name = task.name,
                    scheduleType = task.scheduleType,
                    daysOfWeek = task.daysOfWeek,
                    isCompleted = task.isCompleted,
                    targetDate = task.targetDate,
                    scheduleDescription = getScheduleDescription(task)
                )
            }.sortedWith(compareBy({ it.isCompleted }, { it.targetDate }))

            _tasks.value = taskItems
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun shouldShowToday(task: CleaningTask, today: LocalDate): Boolean {
        return when (task.scheduleType) {
            "DAILY" -> task.targetDate == today
            "DAYS_OF_WEEK" -> task.daysOfWeek.contains(today.dayOfWeek) && task.targetDate == today
            "WEEKLY", "MONTHLY" -> task.targetDate == today
            else -> false
        }
    }

    private fun shouldShowThisWeek(task: CleaningTask, today: LocalDate): Boolean {
        val endOfWeek = today.plusDays(7 - today.dayOfWeek.value.toLong())
        return task.targetDate >= today && task.targetDate <= endOfWeek
    }

    private fun getScheduleDescription(task: CleaningTask): String {
        return when (task.scheduleType) {
            "DAILY" -> "Ежедневно"
            "DAYS_OF_WEEK" -> {
                val days = task.daysOfWeek.joinToString(", ") {
                    when (it) {
                        DayOfWeek.MONDAY -> "Пн"
                        DayOfWeek.TUESDAY -> "Вт"
                        DayOfWeek.WEDNESDAY -> "Ср"
                        DayOfWeek.THURSDAY -> "Чт"
                        DayOfWeek.FRIDAY -> "Пт"
                        DayOfWeek.SATURDAY -> "Сб"
                        DayOfWeek.SUNDAY -> "Вс"
                    }
                }
                days
            }
            "WEEKLY" -> "Раз в неделю"
            "MONTHLY" -> "Раз в месяц"
            else -> ""
        }
    }

    suspend fun addTask(name: String, scheduleType: String, daysOfWeek: List<DayOfWeek>) {
        currentHabitId?.let { habitId ->
            try {
                val targetDate = calculateNextTargetDate(scheduleType, daysOfWeek)

                val task = CleaningTask(
                    id = UUID.randomUUID().toString(),
                    habitId = habitId,
                    name = name,
                    scheduleType = scheduleType,
                    daysOfWeek = daysOfWeek,
                    isCompleted = false,
                    targetDate = targetDate,
                    createdAt = LocalDateTime.now()
                )

                cleaningTaskRepository.insertTask(task)
                loadTasksForHabit(habitId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun calculateNextTargetDate(scheduleType: String, daysOfWeek: List<DayOfWeek>): LocalDate {
        val today = LocalDate.now()

        return when (scheduleType) {
            "DAILY" -> today
            "DAYS_OF_WEEK" -> {
                val currentDay = today.dayOfWeek
                val nextDay = daysOfWeek.firstOrNull { it.value >= currentDay.value }
                    ?: daysOfWeek.firstOrNull()

                if (nextDay != null) {
                    val daysUntil = if (nextDay.value >= currentDay.value) {
                        nextDay.value - currentDay.value
                    } else {
                        7 - currentDay.value + nextDay.value
                    }
                    today.plusDays(daysUntil.toLong())
                } else {
                    today
                }
            }
            "WEEKLY" -> today.plusWeeks(1)
            "MONTHLY" -> today.plusMonths(1)
            else -> today
        }
    }

    suspend fun completeTask(task: CleaningTaskItem) {
        try {
            cleaningTaskRepository.markTaskCompleted(task.id)

            // Планируем следующее выполнение
            val nextTargetDate = calculateNextTargetDate(task.scheduleType, task.daysOfWeek)
            cleaningTaskRepository.updateTaskTargetDate(task.id, nextTargetDate)

            currentHabitId?.let { loadTasksForHabit(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun postponeTask(task: CleaningTaskItem, newDate: LocalDate) {
        try {
            cleaningTaskRepository.updateTaskTargetDate(task.id, newDate)
            currentHabitId?.let { loadTasksForHabit(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteTask(task: CleaningTaskItem) {
        try {
            cleaningTaskRepository.deleteTask(task.id)
            currentHabitId?.let { loadTasksForHabit(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun filterTasks(filter: String) {
        currentFilter = filter
        currentHabitId?.let { habitId ->
            viewModelScope.launch {
                loadTasksForHabit(habitId)
            }
        }
    }

    data class CleaningTaskItem(
        val id: String,
        val name: String,
        val scheduleType: String,
        val daysOfWeek: List<DayOfWeek>,
        val isCompleted: Boolean,
        val targetDate: LocalDate,
        val scheduleDescription: String
    )
}