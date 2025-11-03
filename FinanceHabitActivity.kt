package com.habitsketch.ui.habits

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import com.habitsketch.R
import com.habitsketch.databinding.ActivityFinanceHabitBinding
import com.habitsketch.ui.adapters.BillAdapter
import com.habitsketch.ui.viewmodels.FinanceHabitViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@AndroidEntryPoint
class FinanceHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFinanceHabitBinding
    private val viewModel: FinanceHabitViewModel by viewModels()

    private lateinit var billsAdapter: BillAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFinanceHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        loadHabitData()
    }

    private fun setupUI() {
        setupBackButton()
        setupExpenseChart()
        setupBillsList()
        setupAddButton()
        setupProgressCircle()
    }

    private fun setupBackButton() {
        binding.backButton?.setOnClickListener {
            finish()
        }
    }

    private fun setupExpenseChart() {
        binding.expenseChart?.apply {
            setUsePercentValues(true)
            description.isEnabled = false
            setExtraOffsets(5f, 10f, 5f, 5f)

            dragDecelerationFrictionCoef = 0.95f

            isDrawHoleEnabled = true
            setHoleColor(Color.WHITE)

            setTransparentCircleColor(Color.WHITE)
            setTransparentCircleAlpha(110)

            holeRadius = 58f
            transparentCircleRadius = 61f

            setDrawCenterText(true)

            rotationAngle = 0f
            isRotationEnabled = true
            isHighlightPerTapEnabled = true

            legend.isEnabled = true
            legend.textSize = 12f
        }
    }

    private fun setupBillsList() {
        billsAdapter = BillAdapter(
            onBillClick = { bill ->
                toggleBillPayment(bill)
            },
            onEditClick = { bill ->
                showEditBillDialog(bill)
            },
            onDeleteClick = { bill ->
                showDeleteConfirmation(bill)
            }
        )

        binding.billsRecyclerView?.apply {
            adapter = billsAdapter
            layoutManager = LinearLayoutManager(this@FinanceHabitActivity)
        }
    }

    private fun setupAddButton() {
        binding.btnAddBill?.setOnClickListener {
            showAddBillDialog()
        }
    }

    private fun setupProgressCircle() {
        binding.progressCircle?.setProgress(0f, false)
    }

    private fun toggleBillPayment(bill: BillItem) {
        lifecycleScope.launch {
            if (bill.isPaid) {
                viewModel.unpayBill(bill.id)
            } else {
                viewModel.payBill(bill.id)
            }
            performHapticFeedback()
        }
    }

    private fun showAddBillDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_bill, null)

        val nameEditText = dialogView.findViewById<EditText>(R.id.billNameEditText)
        val amountEditText = dialogView.findViewById<EditText>(R.id.billAmountEditText)
        val categoryEditText = dialogView.findViewById<EditText>(R.id.billCategoryEditText)
        val dueDayEditText = dialogView.findViewById<EditText>(R.id.dueDayEditText)

        AlertDialog.Builder(this)
            .setTitle("Добавить счет")
            .setView(dialogView)
            .setPositiveButton("Добавить") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val amountStr = amountEditText.text.toString().trim()
                val category = categoryEditText.text.toString().trim()
                val dueDayStr = dueDayEditText.text.toString().trim()

                if (name.isEmpty() || amountStr.isEmpty()) {
                    Toast.makeText(this, "Заполните обязательные поля", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val amount = amountStr.toDoubleOrNull()
                if (amount == null || amount <= 0) {
                    Toast.makeText(this, "Введите корректную сумму", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val dueDay = dueDayStr.toIntOrNull() ?: 1
                if (dueDay !in 1..31) {
                    Toast.makeText(this, "День должен быть от 1 до 31", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                lifecycleScope.launch {
                    viewModel.addBill(
                        name = name,
                        amount = amount,
                        category = category.ifEmpty { "Другое" },
                        dueDay = dueDay
                    )
                    Toast.makeText(
                        this@FinanceHabitActivity,
                        "Счет добавлен",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEditBillDialog(bill: BillItem) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_bill, null)

        val nameEditText = dialogView.findViewById<EditText>(R.id.billNameEditText)
        val amountEditText = dialogView.findViewById<EditText>(R.id.billAmountEditText)
        val categoryEditText = dialogView.findViewById<EditText>(R.id.billCategoryEditText)
        val dueDayEditText = dialogView.findViewById<EditText>(R.id.dueDayEditText)

        nameEditText.setText(bill.name)
        amountEditText.setText(bill.amount.toString())
        categoryEditText.setText(bill.category)
        dueDayEditText.setText(bill.dueDay.toString())

        AlertDialog.Builder(this)
            .setTitle("Редактировать счет")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val amountStr = amountEditText.text.toString().trim()
                val category = categoryEditText.text.toString().trim()
                val dueDayStr = dueDayEditText.text.toString().trim()

                if (name.isEmpty() || amountStr.isEmpty()) {
                    Toast.makeText(this, "Заполните обязательные поля", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val amount = amountStr.toDoubleOrNull()
                if (amount == null || amount <= 0) {
                    Toast.makeText(this, "Введите корректную сумму", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val dueDay = dueDayStr.toIntOrNull() ?: 1

                lifecycleScope.launch {
                    viewModel.updateBill(
                        id = bill.id,
                        name = name,
                        amount = amount,
                        category = category,
                        dueDay = dueDay
                    )
                    Toast.makeText(
                        this@FinanceHabitActivity,
                        "Изменения сохранены",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDeleteConfirmation(bill: BillItem) {
        AlertDialog.Builder(this)
            .setTitle("Удалить счет?")
            .setMessage("${bill.name} будет удален")
            .setPositiveButton("Удалить") { _, _ ->
                lifecycleScope.launch {
                    viewModel.deleteBill(bill.id)
                    Toast.makeText(
                        this@FinanceHabitActivity,
                        "Счет удален",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.monthlyBills.collect { bills ->
                billsAdapter.submitList(bills)
                updateProgress(bills)
            }
        }

        lifecycleScope.launch {
            viewModel.expensesByCategory.collect { expenses ->
                updateExpenseChart(expenses)
            }
        }

        lifecycleScope.launch {
            viewModel.totalAmount.collect { total ->
                updateTotalAmount(total)
            }
        }

        lifecycleScope.launch {
            viewModel.paidAmount.collect { paid ->
                updatePaidAmount(paid)
            }
        }

        lifecycleScope.launch {
            viewModel.financeProgress.collect { progress ->
                binding.progressCircle?.setProgress(progress, true)
            }
        }
    }

    private fun updateExpenseChart(expenses: Map<String, Double>) {
        if (expenses.isEmpty()) {
            binding.expenseChart?.clear()
            binding.noDataText?.visibility = android.view.View.VISIBLE
            return
        }

        binding.noDataText?.visibility = android.view.View.GONE

        val entries = expenses.map { (category, amount) ->
            PieEntry(amount.toFloat(), category)
        }

        val dataSet = PieDataSet(entries, "Расходы по категориям").apply {
            setDrawIcons(false)
            sliceSpace = 3f
            iconsOffset = android.graphics.MPPointF(0f, 40f)
            selectionShift = 5f

            colors = listOf(
                Color.parseColor("#FF6384"),
                Color.parseColor("#36A2EB"),
                Color.parseColor("#FFCE56"),
                Color.parseColor("#4BC0C0"),
                Color.parseColor("#9966FF"),
                Color.parseColor("#FF9F40")
            )
        }

        val data = PieData(dataSet).apply {
            setValueFormatter(PercentFormatter(binding.expenseChart))
            setValueTextSize(11f)
            setValueTextColor(Color.WHITE)
        }

        binding.expenseChart?.apply {
            this.data = data
            highlightValues(null)
            invalidate()
            animateY(1400, Easing.EaseInOutQuad)
        }
    }

    private fun updateTotalAmount(total: Double) {
        binding.totalAmountText?.text = String.format("%.2f ₽", total)
    }

    private fun updatePaidAmount(paid: Double) {
        binding.paidAmountText?.text = String.format("%.2f ₽", paid)
    }

    private fun updateProgress(bills: List<BillItem>) {
        val total = bills.size
        if (total == 0) {
            binding.progressText?.text = "Нет счетов на этот месяц"
            return
        }

        val paid = bills.count { it.isPaid }
        binding.progressText?.text = "$paid / $total оплачено"
    }

    private fun loadHabitData() {
        val habitId = intent.getStringExtra("habit_id")
        if (habitId != null) {
            lifecycleScope.launch {
                viewModel.loadHabit(habitId)
            }
        } else {
            lifecycleScope.launch {
                viewModel.loadDefaultFinanceHabit()
            }
        }
    }

    private fun performHapticFeedback() {
        binding.root.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshData()
    }
}

// Data class для счета
data class BillItem(
    val id: String,
    val name: String,
    val amount: Double,
    val category: String,
    val dueDay: Int,
    val dueDate: LocalDate,
    val isPaid: Boolean,
    val isOverdue: Boolean
)