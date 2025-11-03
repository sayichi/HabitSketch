package com.habitsketch.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitsketch.data.Habit
import com.habitsketch.data.HabitCategory
import com.habitsketch.data.HospitalVisit
import com.habitsketch.repository.HabitRepository
import com.habitsketch.repository.HospitalVisitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.*
import javax.inject.Inject

@HiltViewModel
class HospitalHabitViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val hospitalVisitRepository: HospitalVisitRepository
) : ViewModel() {

    private val _upcomingVisits = MutableStateFlow<List<VisitItem>>(emptyList())
    val upcomingVisits: StateFlow<List<VisitItem>> = _upcomingVisits.asStateFlow()

    private var currentHabitId: String? = null

    fun loadVisits() {
        viewModelScope.launch {
            try {
                val habit = habitRepository.getHabitByCategory(HabitCategory.HOSPITAL)

                if (habit != null) {
                    currentHabitId = habit.id
                    loadVisitsForHabit(habit.id)
                } else {
                    createHospitalHabit()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun createHospitalHabit() {
        val habit = Habit(
            id = UUID.randomUUID().toString(),
            name = "Поход в больницу",
            category = HabitCategory.HOSPITAL,
            createdAt = LocalDateTime.now()
        )
        habitRepository.insertHabit(habit)
        currentHabitId = habit.id
    }

    private suspend fun loadVisitsForHabit(habitId: String) {
        try {
            val visits = hospitalVisitRepository.getVisitsByHabitId(habitId)
            val visitItems = visits.map { visit ->
                VisitItem(
                    id = visit.id,
                    doctorName = visit.doctorName,
                    specialization = visit.specialization,
                    visitDateTime = visit.visitDate,
                    address = visit.address,
                    notes = visit.notes ?: "",
                    isCompleted = visit.isCompleted,
                    reminderTime = visit.reminderTime
                )
            }.sortedBy { it.visitDateTime }

            _upcomingVisits.value = visitItems
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun addVisit(
        doctorName: String,
        specialization: String,
        visitDateTime: LocalDateTime,
        address: String,
        notes: String
    ) {
        currentHabitId?.let { habitId ->
            try {
                val visit = HospitalVisit(
                    id = UUID.randomUUID().toString(),
                    habitId = habitId,
                    doctorName = doctorName,
                    specialization = specialization,
                    visitDate = visitDateTime,
                    address = address,
                    notes = notes,
                    isCompleted = false,
                    reminderTime = visitDateTime.minusHours(2), // Напоминание за 2 часа
                    createdAt = LocalDateTime.now()
                )

                hospitalVisitRepository.insertVisit(visit)
                loadVisitsForHabit(habitId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun completeVisit(visit: VisitItem) {
        try {
            hospitalVisitRepository.markVisitCompleted(visit.id)
            currentHabitId?.let { loadVisitsForHabit(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteVisit(visit: VisitItem) {
        try {
            hospitalVisitRepository.deleteVisit(visit.id)
            currentHabitId?.let { loadVisitsForHabit(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    data class VisitItem(
        val id: String,
        val doctorName: String,
        val specialization: String,
        val visitDateTime: LocalDateTime,
        val address: String,
        val notes: String,
        val isCompleted: Boolean,
        val reminderTime: LocalDateTime?
    )
}