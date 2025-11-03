package com.habitsketch.repository

import com.habitsketch.data.PiggyBank
import com.habitsketch.data.PiggyBankDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PiggyBankRepository @Inject constructor(
    private val piggyBankDao: PiggyBankDao
) {

    suspend fun getPiggyBankByHabitId(habitId: String): PiggyBank? {
        return withContext(Dispatchers.IO) {
            piggyBankDao.getPiggyBankByHabitId(habitId)
        }
    }

    suspend fun getPiggyBankById(piggyBankId: String): PiggyBank? {
        return withContext(Dispatchers.IO) {
            piggyBankDao.getPiggyBankById(piggyBankId)
        }
    }

    suspend fun insertPiggyBank(piggyBank: PiggyBank) {
        withContext(Dispatchers.IO) {
            piggyBankDao.insertPiggyBank(piggyBank)
        }
    }

    suspend fun updatePiggyBank(piggyBank: PiggyBank) {
        withContext(Dispatchers.IO) {
            piggyBankDao.updatePiggyBank(piggyBank)
        }
    }

    suspend fun updateAmount(piggyBankId: String, newAmount: Float) {
        withContext(Dispatchers.IO) {
            val now = LocalDateTime.now()
            piggyBankDao.updateAmount(piggyBankId, newAmount, now)
        }
    }

    suspend fun updateGoal(piggyBankId: String, newGoal: Float) {
        withContext(Dispatchers.IO) {
            val now = LocalDateTime.now()
            piggyBankDao.updateGoal(piggyBankId, newGoal, now)
        }
    }

    suspend fun deletePiggyBank(piggyBankId: String) {
        withContext(Dispatchers.IO) {
            piggyBankDao.deletePiggyBank(piggyBankId)
        }
    }

    suspend fun isGoalReached(piggyBankId: String): Boolean {
        return withContext(Dispatchers.IO) {
            val piggyBank = piggyBankDao.getPiggyBankById(piggyBankId)
            piggyBank?.let { it.currentAmount >= it.goalAmount } ?: false
        }
    }

    suspend fun getProgress(piggyBankId: String): Float {
        return withContext(Dispatchers.IO) {
            val piggyBank = piggyBankDao.getPiggyBankById(piggyBankId)
            piggyBank?.let {
                if (it.goalAmount > 0) {
                    (it.currentAmount / it.goalAmount * 100f).coerceAtMost(100f)
                } else {
                    0f
                }
            } ?: 0f
        }
    }
}