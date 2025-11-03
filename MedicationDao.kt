package com.habitsketch.data

import androidx.room.*
import java.time.LocalDateTime
import java.time.LocalTime

@Dao
interface MedicationDao {

    @Query("SELECT * FROM medications WHERE habitId = :habitId ORDER BY scheduledTime ASC")
    suspend fun getMedicationsByHabitId(habitId: String): List<Medication>

    @Query("SELECT * FROM medications WHERE habitId = :habitId AND daysOfWeek LIKE '%' || :dayOfWeek || '%'")
    suspend fun getMedicationsForDay(habitId: String, dayOfWeek: Int): List<Medication>

    @Query("SELECT * FROM medications WHERE habitId = :habitId AND isActive = 1 ORDER BY scheduledTime ASC")
    suspend fun getActiveMedications(habitId: String): List<Medication>

    @Query("SELECT * FROM medications WHERE habitId = :habitId AND scheduledTime >= :currentTime AND isActive = 1 ORDER BY scheduledTime ASC")
    suspend fun getUpcomingMedications(habitId: String, currentTime: LocalTime): List<Medication>

    @Query("SELECT * FROM medications WHERE id = :medicationId")
    suspend fun getMedicationById(medicationId: String): Medication?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: Medication)

    @Update
    suspend fun updateMedication(medication: Medication)

    @Query("DELETE FROM medications WHERE id = :medicationId")
    suspend fun deleteMedication(medicationId: String)

    @Query("UPDATE medications SET isTaken = 1, lastTakenAt = :takenAt WHERE id = :medicationId")
    suspend fun markMedicationTaken(medicationId: String, takenAt: LocalDateTime = LocalDateTime.now())

    @Query("UPDATE medications SET isTaken = 0, lastTakenAt = NULL WHERE id = :medicationId")
    suspend fun markMedicationNotTaken(medicationId: String)

    @Query("UPDATE medications SET quantity = quantity - 1 WHERE id = :medicationId AND quantity > 0")
    suspend fun decrementQuantity(medicationId: String)

    @Query("UPDATE medications SET quantity = :newQuantity WHERE id = :medicationId")
    suspend fun updateQuantity(medicationId: String, newQuantity: Int)

    @Query("UPDATE medications SET isActive = :isActive WHERE id = :medicationId")
    suspend fun setMedicationActive(medicationId: String, isActive: Boolean)

    @Query("SELECT * FROM medications WHERE habitId = :habitId AND quantity <= :threshold")
    suspend fun getLowStockMedications(habitId: String, threshold: Int = 5): List<Medication>

    @Query("DELETE FROM medications WHERE habitId = :habitId")
    suspend fun deleteAllMedicationsForHabit(habitId: String)
}