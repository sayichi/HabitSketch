package com.habitsketch.data

import androidx.room.*
import java.time.LocalDateTime

@Dao
interface PiggyBankDao {

    @Query("SELECT * FROM piggy_banks WHERE habitId = :habitId LIMIT 1")
    suspend fun getPiggyBankByHabitId(habitId: String): PiggyBank?

    @Query("SELECT * FROM piggy_banks WHERE id = :piggyBankId")
    suspend fun getPiggyBankById(piggyBankId: String): PiggyBank?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPiggyBank(piggyBank: PiggyBank)

    @Update
    suspend fun updatePiggyBank(piggyBank: PiggyBank)

    @Query("UPDATE piggy_banks SET currentAmount = :newAmount, updatedAt = :updatedAt WHERE id = :piggyBankId")
    suspend fun updateAmount(piggyBankId: String, newAmount: Float, updatedAt: LocalDateTime)

    @Query("UPDATE piggy_banks SET goalAmount = :newGoal, updatedAt = :updatedAt WHERE id = :piggyBankId")
    suspend fun updateGoal(piggyBankId: String, newGoal: Float, updatedAt: LocalDateTime)

    @Query("DELETE FROM piggy_banks WHERE id = :piggyBankId")
    suspend fun deletePiggyBank(piggyBankId: String)

    @Query("DELETE FROM piggy_banks WHERE habitId = :habitId")
    suspend fun deleteAllPiggyBanksForHabit(habitId: String)
}