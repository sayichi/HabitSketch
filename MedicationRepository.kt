package com.habitsketch.repository

import com.habitsketch.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicationRepository @Inject constructor(
    private val habitDao: HabitDao,
    private val medicationDao: MedicationDao,
    private val completionDao: HabitCompletionDao
) {

    suspend fun getOrCreateDefaultHabit(): Habit = withContext(Dispatchers.IO) {
        val existingHabits = habitDao.getHabitsByCategory(HabitCategory.MEDICATION)
        if (existingHabits.isNotEmpty()) {
            return@withContext existingHabits.first()
        }

        val habit = Habit(
            id = java.util.UUID.randomUUID().toString(),
            name = "Прием лекарств",
            category = HabitCategory.MEDICATION,
            reminderTime = "09:00",
            isReminderEnabled = true,
            createdAt = LocalDateTime.now()
        )
        habitDao.insertHabit(habit)
        return@withContext habit
    }

    suspend fun getAllMedications(habitId: String): List<Medication> = withContext(Dispatchers.IO) {
        return@withContext medicationDao.getMedicationsByHabit(habitId)
    }

    suspend fun getMedicationById(medicationId: String): Medication? = withContext(Dispatchers.IO) {
        return@withContext medicationDao.getMedicationById(medicationId)
    }

    suspend fun addMedication(medication: Medication) = withContext(Dispatchers.IO) {
        medicationDao.insertMedication(medication)
    }

    suspend fun updateMedication(
        medicationId: String,
        name: String,
        dosage: String,
        time: String,
        packageSize: Int
    ) = withContext(Dispatchers.IO) {
        val medication = medicationDao.getMedicationById(medicationId)
        if (medication != null) {
            val updated = medication.copy(
                name = name,
                dosage = dosage,
                timeToTake = time,
                totalInPackage = packageSize
            )
            medicationDao.updateMedication(updated)
        }
    }

    suspend fun deleteMedication(medicationId: String) = withContext(Dispatchers.IO) {
        val medication = medicationDao.getMedicationById(medicationId)
        if (medication != null) {
            medicationDao.deleteMedication(medication)
        }
    }

    suspend fun takeMedication(medicationId: String) = withContext(Dispatchers.IO) {
        val medication = medicationDao.getMedicationById(medicationId) ?: return@withContext

        val completion = HabitCompletion(
            id = java.util.UUID.randomUUID().toString(),
            habitId = medication.habitId,
            completedAt = LocalDateTime.now(),
            value = 1.0,
            notes = "Medication: ${medication.name} - ${medication.dosage}"
        )
        completionDao.insertCompletion(completion)
    }

    suspend fun getTakenMedicationsForDate(
        habitId: String,
        date: LocalDate
    ): List<TakenMedication> = withContext(Dispatchers.IO) {
        val completions = completionDao.getCompletionsForDate(
            habitId,
            date.atStartOfDay().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        )

        // Извлекаем ID лекарств из notes
        return@withContext completions.mapNotNull { completion ->
            val notes = completion.notes ?: return@mapNotNull null
            if (notes.startsWith("Medication:")) {
                val parts = notes.split(" - ")
                if (parts.size >= 2) {
                    TakenMedication(
                        medicationId = completion.id,
                        name = parts[0].removePrefix("Medication: "),
                        takenAt = completion.completedAt
                    )
                } else null
            } else null
        }
    }

    suspend fun decrementPackageCount(medicationId: String) = withContext(Dispatchers.IO) {
        val medication = medicationDao.getMedicationById(medicationId)
        if (medication != null && medication.remainingInPackage > 0) {
            val updated = medication.copy(
                remainingInPackage = medication.remainingInPackage - 1
            )
            medicationDao.updateMedication(updated)
        }
    }

    suspend fun refillPackage(medicationId: String) = withContext(Dispatchers.IO) {
        val medication = medicationDao.getMedicationById(medicationId)
        if (medication != null) {
            val updated = medication.copy(
                remainingInPackage = medication.totalInPackage
            )
            medicationDao.updateMedication(updated)
        }
    }

    suspend fun getMedicationsForToday(habitId: String): List<Medication> = withContext(Dispatchers.IO) {
        val allMedications = medicationDao.getMedicationsByHabit(habitId)
        val today = LocalDate.now().dayOfWeek
        val todayShort = today.getDisplayName(
            java.time.format.TextStyle.SHORT,
            java.util.Locale("ru")
        ).uppercase()

        return@withContext allMedications.filter { medication ->
            medication.daysOfWeek.contains(todayShort)
        }
    }
}

data class TakenMedication(
    val medicationId: String,
    val name: String,
    val takenAt: LocalDateTime
)