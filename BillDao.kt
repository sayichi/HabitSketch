package com.habitsketch.data

import androidx.room.*
import java.time.LocalDate

@Dao
interface BillDao {

    @Query("SELECT * FROM bills WHERE habitId = :habitId ORDER BY dueDate ASC")
    suspend fun getBillsByHabitId(habitId: String): List<Bill>

    @Query("SELECT * FROM bills WHERE habitId = :habitId AND isPaid = 0 ORDER BY dueDate ASC")
    suspend fun getUnpaidBills(habitId: String): List<Bill>

    @Query("SELECT * FROM bills WHERE habitId = :habitId AND isPaid = 1 ORDER BY paidDate DESC")
    suspend fun getPaidBills(habitId: String): List<Bill>

    @Query("SELECT * FROM bills WHERE habitId = :habitId AND strftime('%Y', dueDate) = :year AND strftime('%m', dueDate) = :month")
    suspend fun getBillsForMonth(habitId: String, year: String, month: String): List<Bill>

    // Helper для вызова с Int параметрами
    suspend fun getBillsForMonth(habitId: String, year: Int, month: Int): List<Bill> {
        val yearStr = year.toString()
        val monthStr = String.format("%02d", month)
        return getBillsForMonth(habitId, yearStr, monthStr)
    }

    @Query("SELECT * FROM bills WHERE habitId = :habitId AND category = :category")
    suspend fun getBillsByCategory(habitId: String, category: String): List<Bill>

    @Query("SELECT * FROM bills WHERE id = :billId")
    suspend fun getBillById(billId: String): Bill?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: Bill)

    @Update
    suspend fun updateBill(bill: Bill)

    @Query("DELETE FROM bills WHERE id = :billId")
    suspend fun deleteBill(billId: String)

    @Query("UPDATE bills SET isPaid = 1, paidDate = :paidDate WHERE id = :billId")
    suspend fun markBillPaid(billId: String, paidDate: LocalDate = LocalDate.now())

    @Query("UPDATE bills SET isPaid = 0, paidDate = NULL WHERE id = :billId")
    suspend fun markBillUnpaid(billId: String)

    @Query("SELECT SUM(amount) FROM bills WHERE habitId = :habitId")
    suspend fun getTotalAmount(habitId: String): Float?

    @Query("SELECT SUM(amount) FROM bills WHERE habitId = :habitId AND isPaid = 1")
    suspend fun getTotalPaidAmount(habitId: String): Float?

    @Query("DELETE FROM bills WHERE habitId = :habitId")
    suspend fun deleteAllBillsForHabit(habitId: String)
}