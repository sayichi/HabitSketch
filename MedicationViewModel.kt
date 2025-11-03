package com.habitsketch.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitsketch.data.Medication
import com.habitsketch.repository.MedicationRepository
import com.habitsketch.ui.habits.MedicationItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class MedicationViewModel @Inject constructor(
    private val medicationRepository: MedicationRepository
) : ViewModel() {

    private val _todayMedications = MutableStateFlow<List<MedicationItem>>(emptyList())
    val todayMedications: StateFlow<List<MedicationItem>> = _todayMedications.asStateFlow()

    private val _medicationProgress = MutableStateFlow(0f)
    val medicationProgress: StateFlow<Float> = _medicationProgress.asStateFlow()

    private var currentHabitId: String? = null
    private val allowedTimeWindow = 30 // минут

    fun loadHabit(habitId: String) {
        currentHabitId = habitId
        viewModelScope.launch {
            loadTodayMedications(habitId)
        }
    }

    fun loadDefaultMedicationHabit() {
        viewModelScope.launch {
            val habit = medicationRepository.getOrCreateDefaultHabit()
            currentHabitId = habit.id
            loadTodayMedications(habit.id)
        }
    }

    private suspend fun loadTodayMedications(habitId: String) {
        val today = LocalDate.now()
        val currentDayOfWeek = today.dayOfWeek

        // Получаем все лекарства для этой привычки
        val allMedications = medicationRepository.getMedicationsForHabit(habitId)

        // Фильтруем лекарства, которые нужно принять сегодня
        val todayMeds = allMedications.filter { med ->
            med.daysOfWeek.contains(currentDayOfWeek)
        }

        // Получаем информацию о приеме на сегодня
        val takenMedsIds = medicationRepository.getTakenMedicationsToday(habitId, today)

        // Преобразуем в MedicationItem
        val now = LocalTime.now()
        val medicationItems = todayMeds.map { med ->
            val isTaken = takenMedsIds.contains(med.id)
            val canTakeNow = isWithinTimeWindow(now, med.scheduledTime)

            MedicationItem(
                id = med.id,
                name = med.name,
                dosage = med.dosage,
                scheduledTime = med.scheduledTime,
                isTaken = isTaken,
                remaining = med.quantityInPackage,
                canTakeNow = canTakeNow
            )
        }.sortedBy { it.scheduledTime }

        _todayMedications.value = medicationItems
        calculateProgress(medicationItems)
    }

    private fun isWithinTimeWindow(currentTime: LocalTime, scheduledTime: LocalTime): Boolean {
        val minutesDiff = java.time.Duration.between(scheduledTime, currentTime).toMinutes()
        return Math.abs(minutesDiff) <= allowedTimeWindow
    }

    fun takeMedication(medicationId: String) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            medicationRepository.takeMedication(medicationId, habitId)

            // Уменьшаем количество таблеток в упаковке
            medicationRepository.decrementQuantity(medicationId)

            // Обновляем список
            loadTodayMedications(habitId)
        }
    }

    fun addMedication(
        name: String,
        dosage: String,
        time: LocalTime,
        daysOfWeek: List<DayOfWeek>,
        quantityInPackage: Int
    ) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            val medication = Medication(
                id = java.util.UUID.randomUUID().toString(),
                habitId = habitId,
                name = name,
                dosage = dosage,
                scheduledTime = time,
                daysOfWeek = daysOfWeek,
                quantityInPackage = quantityInPackage,
                createdAt = java.time.LocalDateTime.now()
            )

            medicationRepository.addMedication(medication)
            loadTodayMedications(habitId)
        }
    }

    fun updateMedication(
        id: String,
        name: String,
        dosage: String,
        time: LocalTime,
        quantity: Int
    ) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            medicationRepository.updateMedication(
                id = id,
                name = name,
                dosage = dosage,
                time = time,
                quantity = quantity
            )

            loadTodayMedications(habitId)
        }
    }

    fun deleteMedication(medicationId: String) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            medicationRepository.deleteMedication(medicationId)
            loadTodayMedications(habitId)
        }
    }

    private fun calculateProgress(medications: List<MedicationItem>) {
        if (medications.isEmpty()) {
            _medicationProgress.value = 0f
            return
        }

        val taken = medications.count { it.isTaken }
        val total = medications.size

        _medicationProgress.value = (taken.toFloat() / total) * 100f
    }

    fun refreshData() {
        currentHabitId?.let { loadTodayMedications(it) }
    }
}