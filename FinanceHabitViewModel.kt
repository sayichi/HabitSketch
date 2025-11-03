package com.habitsketch.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitsketch.data.Bill
import com.habitsketch.repository.FinanceRepository
import com.habitsketch.ui.habits.BillItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class FinanceHabitViewModel @Inject constructor(
    private val financeRepository: FinanceRepository
) : ViewModel() {

    private val _monthlyBills = MutableStateFlow<List<BillItem>>(emptyList())
    val monthlyBills: StateFlow<List<BillItem>> = _monthlyBills.asStateFlow()

    private val _expensesByCategory = MutableStateFlow<Map<String, Double>>(emptyMap())
    val expensesByCategory: StateFlow<Map<String, Double>> = _expensesByCategory.asStateFlow()

    private val _totalAmount = MutableStateFlow(0.0)
    val totalAmount: StateFlow<Double> = _totalAmount.asStateFlow()

    private val _paidAmount = MutableStateFlow(0.0)
    val paidAmount: StateFlow<Double> = _paidAmount.asStateFlow()

    private val _financeProgress = MutableStateFlow(0f)
    val financeProgress: StateFlow<Float> = _financeProgress.asStateFlow()

    private var currentHabitId: String? = null

    fun loadHabit(habitId: String) {
        currentHabitId = habitId
        viewModelScope.launch {
            loadBills(habitId)
        }
    }

    fun loadDefaultFinanceHabit() {
        viewModelScope.launch {
            val habit = financeRepository.getOrCreateDefaultHabit()
            currentHabitId = habit.id
            loadBills(habit.id)
        }
    }

    private suspend fun loadBills(habitId: String) {
        val currentMonth = LocalDate.now().withDayOfMonth(1)
        val bills = financeRepository.getBillsForHabit(habitId)
        val paidBillsIds = financeRepository.getPaidBillsForMonth(habitId, currentMonth)

        val today = LocalDate.now()

        val billItems = bills.map { bill ->
            val dueDate = calculateDueDate(bill.dueDay)
            val isPaid = paidBillsIds.contains(bill.id)
            val isOverdue = dueDate.isBefore(today) && !isPaid

            BillItem(
                id = bill.id,
                name = bill.name,
                amount = bill.amount,
                category = bill.category,
                dueDay = bill.dueDay,
                dueDate = dueDate,
                isPaid = isPaid,
                isOverdue = isOverdue
            )
        }.sortedBy { it.dueDate }

        _monthlyBills.value = billItems

        // Подсчитываем суммы
        val total = billItems.sumOf { it.amount }
        val paid = billItems.filter { it.isPaid }.sumOf { it.amount }

        _totalAmount.value = total
        _paidAmount.value = paid

        // Группируем по категориям
        val byCategory = billItems.groupBy { it.category }
            .mapValues { (_, bills) -> bills.sumOf { it.amount } }

        _expensesByCategory.value = byCategory

        calculateProgress(billItems)
    }

    private fun calculateDueDate(dueDay: Int): LocalDate {
        val today = LocalDate.now()
        val currentMonth = today.month
        val currentYear = today.year

        val dueDate = try {
            LocalDate.of(currentYear, currentMonth, dueDay)
        } catch (e: Exception) {
            // Если день больше максимального для месяца, берем последний день
            LocalDate.of(currentYear, currentMonth, currentMonth.length(false))
        }

        // Если дата уже прошла, берем следующий месяц
        return if (dueDate.isBefore(today)) {
            val nextMonth = today.plusMonths(1).withDayOfMonth(1)
            try {
                nextMonth.withDayOfMonth(dueDay)
            } catch (e: Exception) {
                nextMonth.withDayOfMonth(nextMonth.month.length(false))
            }
        } else {
            dueDate
        }
    }

    fun payBill(billId: String) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            financeRepository.payBill(billId, habitId)
            loadBills(habitId)
        }
    }

    fun unpayBill(billId: String) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            financeRepository.unpayBill(billId, habitId)
            loadBills(habitId)
        }
    }

    fun addBill(
        name: String,
        amount: Double,
        category: String,
        dueDay: Int
    ) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            val bill = Bill(
                id = java.util.UUID.randomUUID().toString(),
                habitId = habitId,
                name = name,
                amount = amount,
                category = category,
                dueDay = dueDay,
                createdAt = java.time.LocalDateTime.now()
            )

            financeRepository.addBill(bill)
            loadBills(habitId)
        }
    }

    fun updateBill(
        id: String,
        name: String,
        amount: Double,
        category: String,
        dueDay: Int
    ) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            financeRepository.updateBill(
                id = id,
                name = name,
                amount = amount,
                category = category,
                dueDay = dueDay
            )

            loadBills(habitId)
        }
    }

    fun deleteBill(billId: String) {
        viewModelScope.launch {
            val habitId = currentHabitId ?: return@launch

            financeRepository.deleteBill(billId)
            loadBills(habitId)
        }
    }

    private fun calculateProgress(bills: List<BillItem>) {
        if (bills.isEmpty()) {
            _financeProgress.value = 100f
            return
        }

        val paid = bills.count { it.isPaid }
        _financeProgress.value = (paid.toFloat() / bills.size) * 100f
    }

    fun refreshData() {
        currentHabitId?.let { loadBills(it) }
    }
}