package com.habitsketch.repository

import com.habitsketch.data.Bill
import com.habitsketch.data.BillDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FinanceRepository @Inject constructor(
    private val billDao: BillDao
) {

    suspend fun getBillsByHabitId(habitId: String): List<Bill> {
        return withContext(Dispatchers.IO) {
            billDao.getBillsByHabitId(habitId)
        }
    }

    suspend fun getUnpaidBills(habitId: String): List<Bill> {
        return withContext(Dispatchers.IO) {
            billDao.getUnpaidBills(habitId)
        }
    }

    suspend fun getPaidBills(habitId: String): List<Bill> {
        return withContext(Dispatchers.IO) {
            billDao.getPaidBills(habitId)
        }
    }

    suspend fun getBillsForMonth(habitId: String, year: Int, month: Int): List<Bill> {
        return withContext(Dispatchers.IO) {
            billDao.getBillsForMonth(habitId, year, month)
        }
    }

    suspend fun getBillsByCategory(habitId: String, category: String): List<Bill> {
        return withContext(Dispatchers.IO) {
            billDao.getBillsByCategory(habitId, category)
        }
    }

    suspend fun getBillById(billId: String): Bill? {
        return withContext(Dispatchers.IO) {
            billDao.getBillById(billId)
        }
    }

    suspend fun insertBill(bill: Bill) {
        withContext(Dispatchers.IO) {
            billDao.insertBill(bill)
        }
    }

    suspend fun updateBill(bill: Bill) {
        withContext(Dispatchers.IO) {
            billDao.updateBill(bill)
        }
    }

    suspend fun deleteBill(billId: String) {
        withContext(Dispatchers.IO) {
            billDao.deleteBill(billId)
        }
    }

    suspend fun markBillPaid(billId: String) {
        withContext(Dispatchers.IO) {
            billDao.markBillPaid(billId)
        }
    }

    suspend fun markBillUnpaid(billId: String) {
        withContext(Dispatchers.IO) {
            billDao.markBillUnpaid(billId)
        }
    }

    suspend fun getTotalAmount(habitId: String): Float {
        return withContext(Dispatchers.IO) {
            billDao.getTotalAmount(habitId) ?: 0f
        }
    }

    suspend fun getTotalPaidAmount(habitId: String): Float {
        return withContext(Dispatchers.IO) {
            billDao.getTotalPaidAmount(habitId) ?: 0f
        }
    }

    suspend fun getBillsByCategoryMap(habitId: String): Map<String, Float> {
        return withContext(Dispatchers.IO) {
            val bills = billDao.getBillsByHabitId(habitId)
            bills.groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amount.toDouble() }.toFloat() }
        }
    }
}