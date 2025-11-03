package com.habitsketch.repository

import com.habitsketch.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SelfCareRepository @Inject constructor(
    private val habitDao: HabitDao,
    private val selfCareRoutineDao: SelfCareRoutineDao
) {

    suspend fun getOrCreateDefaultHabit(): Habit = withContext(Dispatchers.IO) {
        // Пробуем найти существующую привычку
        val existingHabits = habitDao.getHabitsByCategory(HabitCategory.SELF_CARE)
        if (existingHabits.isNotEmpty()) {
            return@withContext existingHabits.first()
        }

        // Создаем новую
        val habit = Habit(
            id = java.util.UUID.randomUUID().toString(),
            name = "Уход за собой",
            category = HabitCategory.SELF_CARE,
            reminderTime = "08:00",
            isReminderEnabled = true,
            createdAt = LocalDateTime.now()
        )
        habitDao.insertHabit(habit)

        // Создаем дефолтные рутины
        createDefaultRoutines(habit.id)

        return@withContext habit
    }

    private suspend fun createDefaultRoutines(habitId: String) {
        val morningTasks = listOf(
            "Умыться холодной водой",
            "Почистить зубы",
            "Нанести увлажняющий крем",
            "Расчесать волосы",
            "Принять душ"
        )

        val eveningTasks = listOf(
            "Снять макияж",
            "Умыться тёплой водой",
            "Почистить зубы",
            "Нанести ночной крем",
            "Расслабляющая ванна"
        )

        val morningRoutine = SelfCareRoutine(
            id = java.util.UUID.randomUUID().toString(),
            habitId = habitId,
            routineType = "morning",
            tasks = morningTasks,
            completedTasks = emptyList(),
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        val eveningRoutine = SelfCareRoutine(
            id = java.util.UUID.randomUUID().toString(),
            habitId = habitId,
            routineType = "evening",
            tasks = eveningTasks,
            completedTasks = emptyList(),
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        selfCareRoutineDao.insertRoutine(morningRoutine)
        selfCareRoutineDao.insertRoutine(eveningRoutine)
    }

    suspend fun getRoutineForDate(
        habitId: String,
        routineType: String,
        date: LocalDate
    ): SelfCareRoutine? = withContext(Dispatchers.IO) {
        // Получаем последнюю рутину для этого типа
        val routine = selfCareRoutineDao.getRoutineByType(habitId, routineType)

        if (routine == null) {
            // Создаем дефолтную рутину, если ее нет
            createDefaultRoutines(habitId)
            return@withContext selfCareRoutineDao.getRoutineByType(habitId, routineType)
        }

        // Проверяем, является ли рутина сегодняшней
        val routineDate = routine.updatedAt.toLocalDate()
        if (routineDate != date) {
            // Сбрасываем completed tasks для нового дня
            val updatedRoutine = routine.copy(
                completedTasks = emptyList(),
                updatedAt = LocalDateTime.now()
            )
            selfCareRoutineDao.updateRoutine(updatedRoutine)
            return@withContext updatedRoutine
        }

        return@withContext routine
    }

    suspend fun updateRoutineCompletion(
        habitId: String,
        routineType: String,
        allTasks: List<String>,
        completedTasks: List<String>
    ) = withContext(Dispatchers.IO) {
        val routine = selfCareRoutineDao.getRoutineByType(habitId, routineType)

        if (routine != null) {
            val updatedRoutine = routine.copy(
                tasks = allTasks,
                completedTasks = completedTasks,
                updatedAt = LocalDateTime.now()
            )
            selfCareRoutineDao.updateRoutine(updatedRoutine)
        } else {
            // Создаем новую рутину
            val newRoutine = SelfCareRoutine(
                id = java.util.UUID.randomUUID().toString(),
                habitId = habitId,
                routineType = routineType,
                tasks = allTasks,
                completedTasks = completedTasks,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            )
            selfCareRoutineDao.insertRoutine(newRoutine)
        }
    }

    suspend fun updateRoutineTasks(
        habitId: String,
        routineType: String,
        tasks: List<String>
    ) = withContext(Dispatchers.IO) {
        val routine = selfCareRoutineDao.getRoutineByType(habitId, routineType)

        if (routine != null) {
            val updatedRoutine = routine.copy(
                tasks = tasks,
                updatedAt = LocalDateTime.now()
            )
            selfCareRoutineDao.updateRoutine(updatedRoutine)
        }
    }

    suspend fun getProgress(habitId: String, date: LocalDate): Float = withContext(Dispatchers.IO) {
        val morningRoutine = getRoutineForDate(habitId, "morning", date)
        val eveningRoutine = getRoutineForDate(habitId, "evening", date)

        val morningProgress = if (morningRoutine != null && morningRoutine.tasks.isNotEmpty()) {
            morningRoutine.completedTasks.size.toFloat() / morningRoutine.tasks.size
        } else {
            0f
        }

        val eveningProgress = if (eveningRoutine != null && eveningRoutine.tasks.isNotEmpty()) {
            eveningRoutine.completedTasks.size.toFloat() / eveningRoutine.tasks.size
        } else {
            0f
        }

        // Среднее между утренней и вечерней рутиной
        return@withContext ((morningProgress + eveningProgress) / 2f) * 100f
    }

    suspend fun isCompletedForDate(habitId: String, date: LocalDate): Boolean = withContext(Dispatchers.IO) {
        val morningRoutine = getRoutineForDate(habitId, "morning", date)
        val eveningRoutine = getRoutineForDate(habitId, "evening", date)

        val morningCompleted = morningRoutine?.let { routine ->
            routine.tasks.isNotEmpty() && routine.completedTasks.size == routine.tasks.size
        } ?: false

        val eveningCompleted = eveningRoutine?.let { routine ->
            routine.tasks.isNotEmpty() && routine.completedTasks.size == routine.tasks.size
        } ?: false

        // Считаем выполненным, если выполнена хотя бы одна рутина
        return@withContext morningCompleted || eveningCompleted
    }
}