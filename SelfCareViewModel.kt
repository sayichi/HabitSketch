package com.habitsketch.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitsketch.data.Habit
import com.habitsketch.data.HabitCategory
import com.habitsketch.repository.SelfCareRepository
import com.habitsketch.ui.habits.SelfCareTask
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class SelfCareViewModel @Inject constructor(
    private val selfCareRepository: SelfCareRepository
) : ViewModel() {

    private val _morningTasks = MutableStateFlow<List<SelfCareTask>>(emptyList())
    val morningTasks: StateFlow<List<SelfCareTask>> = _morningTasks.asStateFlow()

    private val _eveningTasks = MutableStateFlow<List<SelfCareTask>>(emptyList())
    val eveningTasks: StateFlow<List<SelfCareTask>> = _eveningTasks.asStateFlow()

    private val _overallProgress = MutableStateFlow(0f)
    val overallProgress: StateFlow<Float> = _overallProgress.asStateFlow()

    private var currentHabitId: String? = null

    init {
        loadDefaultTasks()
    }

    fun loadHabit(habitId: String) {
        currentHabitId = habitId
        viewModelScope.launch {
            loadRoutines(habitId)
        }
    }

    fun loadDefaultSelfCareHabit() {
        viewModelScope.launch {
            val habit = selfCareRepository.getOrCreateDefaultHabit()
            currentHabitId = habit.id
            loadRoutines(habit.id)
        }
    }

    private fun loadDefaultTasks() {
        // Задачи по умолчанию для утра
        val defaultMorningTasks = listOf(
            SelfCareTask("1", "Умыться холодной водой", false, "morning"),
            SelfCareTask("2", "Почистить зубы", false, "morning"),
            SelfCareTask("3", "Нанести увлажняющий крем", false, "morning"),
            SelfCareTask("4", "Расчесать волосы", false, "morning"),
            SelfCareTask("5", "Принять душ", false, "morning")
        )

        // Задачи по умолчанию для вечера
        val defaultEveningTasks = listOf(
            SelfCareTask("6", "Снять макияж", false, "evening"),
            SelfCareTask("7", "Умыться тёплой водой", false, "evening"),
            SelfCareTask("8", "Почистить зубы", false, "evening"),
            SelfCareTask("9", "Нанести ночной крем", false, "evening"),
            SelfCareTask("10", "Расслабляющая ванна", false, "evening")
        )

        _morningTasks.value = defaultMorningTasks
        _eveningTasks.value = defaultEveningTasks
        calculateOverallProgress()
    }

    private suspend fun loadRoutines(habitId: String) {
        val today = LocalDate.now()

        // Загружаем утренние задачи
        val morningRoutine = selfCareRepository.getRoutineForDate(habitId, "morning", today)
        if (morningRoutine != null) {
            _morningTasks.value = morningRoutine.tasks.mapIndexed { index, task ->
                SelfCareTask(
                    id = "$index-morning",
                    title = task,
                    isCompleted = morningRoutine.completedTasks.contains(task),
                    routineType = "morning"
                )
            }
        }

        // Загружаем вечерние задачи
        val eveningRoutine = selfCareRepository.getRoutineForDate(habitId, "evening", today)
        if (eveningRoutine != null) {
            _eveningTasks.value = eveningRoutine.tasks.mapIndexed { index, task ->
                SelfCareTask(
                    id = "$index-evening",
                    title = task,
                    isCompleted = eveningRoutine.completedTasks.contains(task),
                    routineType = "evening"
                )
            }
        }

        calculateOverallProgress()
    }

    fun toggleTask(taskId: String, routineType: String) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            if (routineType == "morning") {
                val tasks = _morningTasks.value.toMutableList()
                val index = tasks.indexOfFirst { it.id == taskId }
                if (index != -1) {
                    tasks[index] = tasks[index].copy(isCompleted = !tasks[index].isCompleted)
                    _morningTasks.value = tasks

                    // Сохраняем в базу
                    selfCareRepository.updateRoutineCompletion(
                        habitId,
                        "morning",
                        tasks.map { it.title },
                        tasks.filter { it.isCompleted }.map { it.title }
                    )
                }
            } else {
                val tasks = _eveningTasks.value.toMutableList()
                val index = tasks.indexOfFirst { it.id == taskId }
                if (index != -1) {
                    tasks[index] = tasks[index].copy(isCompleted = !tasks[index].isCompleted)
                    _eveningTasks.value = tasks

                    // Сохраняем в базу
                    selfCareRepository.updateRoutineCompletion(
                        habitId,
                        "evening",
                        tasks.map { it.title },
                        tasks.filter { it.isCompleted }.map { it.title }
                    )
                }
            }

            calculateOverallProgress()
        }
    }

    fun addTask(title: String, routineType: String) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            if (routineType == "morning") {
                val tasks = _morningTasks.value.toMutableList()
                val newTask = SelfCareTask(
                    id = "${tasks.size}-morning",
                    title = title,
                    isCompleted = false,
                    routineType = "morning"
                )
                tasks.add(newTask)
                _morningTasks.value = tasks

                // Сохраняем в базу
                selfCareRepository.updateRoutineTasks(habitId, "morning", tasks.map { it.title })
            } else {
                val tasks = _eveningTasks.value.toMutableList()
                val newTask = SelfCareTask(
                    id = "${tasks.size}-evening",
                    title = title,
                    isCompleted = false,
                    routineType = "evening"
                )
                tasks.add(newTask)
                _eveningTasks.value = tasks

                // Сохраняем в базу
                selfCareRepository.updateRoutineTasks(habitId, "evening", tasks.map { it.title })
            }

            calculateOverallProgress()
        }
    }

    fun updateTask(taskId: String, newTitle: String, routineType: String) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            if (routineType == "morning") {
                val tasks = _morningTasks.value.toMutableList()
                val index = tasks.indexOfFirst { it.id == taskId }
                if (index != -1) {
                    tasks[index] = tasks[index].copy(title = newTitle)
                    _morningTasks.value = tasks

                    // Сохраняем в базу
                    selfCareRepository.updateRoutineTasks(habitId, "morning", tasks.map { it.title })
                }
            } else {
                val tasks = _eveningTasks.value.toMutableList()
                val index = tasks.indexOfFirst { it.id == taskId }
                if (index != -1) {
                    tasks[index] = tasks[index].copy(title = newTitle)
                    _eveningTasks.value = tasks

                    // Сохраняем в базу
                    selfCareRepository.updateRoutineTasks(habitId, "evening", tasks.map { it.title })
                }
            }
        }
    }

    fun deleteTask(taskId: String, routineType: String) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            if (routineType == "morning") {
                val tasks = _morningTasks.value.toMutableList()
                tasks.removeAll { it.id == taskId }
                _morningTasks.value = tasks

                // Сохраняем в базу
                selfCareRepository.updateRoutineTasks(habitId, "morning", tasks.map { it.title })
            } else {
                val tasks = _eveningTasks.value.toMutableList()
                tasks.removeAll { it.id == taskId }
                _eveningTasks.value = tasks

                // Сохраняем в базу
                selfCareRepository.updateRoutineTasks(habitId, "evening", tasks.map { it.title })
            }

            calculateOverallProgress()
        }
    }

    private fun calculateOverallProgress() {
        val morningTotal = _morningTasks.value.size
        val morningCompleted = _morningTasks.value.count { it.isCompleted }
        val eveningTotal = _eveningTasks.value.size
        val eveningCompleted = _eveningTasks.value.count { it.isCompleted }

        val totalTasks = morningTotal + eveningTotal
        val completedTasks = morningCompleted + eveningCompleted

        _overallProgress.value = if (totalTasks > 0) {
            (completedTasks.toFloat() / totalTasks) * 100f
        } else {
            0f
        }
    }

    fun refreshData() {
        currentHabitId?.let { loadRoutines(it) }
    }
}