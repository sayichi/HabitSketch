package com.habitsketch.ui.habits

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.habitsketch.R
import com.habitsketch.databinding.ActivityMedicationBinding
import com.habitsketch.ui.adapters.MedicationAdapter
import com.habitsketch.ui.viewmodels.MedicationViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class MedicationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMedicationBinding
    private val viewModel: MedicationViewModel by viewModels()

    private lateinit var medicationAdapter: MedicationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMedicationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        loadHabitData()
    }

    private fun setupUI() {
        setupBackButton()
        setupMedicationsList()
        setupAddButton()
        setupProgressCircle()
    }

    private fun setupBackButton() {
        binding.backButton?.setOnClickListener {
            finish()
        }
    }

    private fun setupMedicationsList() {
        medicationAdapter = MedicationAdapter(
            onTakeClick = { medication ->
                takeMedication(medication)
            },
            onEditClick = { medication ->
                showEditMedicationDialog(medication)
            },
            onDeleteClick = { medication ->
                showDeleteConfirmation(medication)
            }
        )

        binding.medicationsRecyclerView?.apply {
            adapter = medicationAdapter
            layoutManager = LinearLayoutManager(this@MedicationActivity)
        }
    }

    private fun setupAddButton() {
        binding.btnAddMedication?.setOnClickListener {
            showAddMedicationDialog()
        }
    }

    private fun setupProgressCircle() {
        binding.progressCircle?.setProgress(0f, false)
    }

    private fun takeMedication(medication: MedicationItem) {
        val now = LocalTime.now()
        val scheduledTime = medication.scheduledTime
        val allowedWindow = 30 // минут до и после

        // Проверяем, находимся ли в допустимом окне времени
        val minutesDiff = java.time.Duration.between(scheduledTime, now).toMinutes()

        if (Math.abs(minutesDiff) > allowedWindow) {
            // Вне допустимого окна
            AlertDialog.Builder(this)
                .setTitle("Не время приема")
                .setMessage("Запланированное время: ${scheduledTime.format(DateTimeFormatter.ofPattern("HH:mm"))}\n" +
                        "Можно принять в промежутке ±$allowedWindow минут\n\n" +
                        "Отметить как принятое сейчас?")
                .setPositiveButton("Да, отметить") { _, _ ->
                    confirmTakeMedication(medication)
                }
                .setNegativeButton("Отмена", null)
                .show()
        } else {
            // В допустимом окне
            confirmTakeMedication(medication)
        }
    }

    private fun confirmTakeMedication(medication: MedicationItem) {
        lifecycleScope.launch {
            viewModel.takeMedication(medication.id)
            Toast.makeText(
                this@MedicationActivity,
                "✅ ${medication.name} принято",
                Toast.LENGTH_SHORT
            ).show()
            performHapticFeedback()
        }
    }

    private fun showAddMedicationDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_medication, null)

        val nameEditText = dialogView.findViewById<EditText>(R.id.medicationNameEditText)
        val dosageEditText = dialogView.findViewById<EditText>(R.id.dosageEditText)
        val quantityEditText = dialogView.findViewById<EditText>(R.id.quantityEditText)
        val daysChipGroup = dialogView.findViewById<ChipGroup>(R.id.daysChipGroup)
        val timeButton = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.timeButton)

        var selectedTime = LocalTime.of(9, 0)
        timeButton.text = selectedTime.format(DateTimeFormatter.ofPattern("HH:mm"))

        timeButton.setOnClickListener {
            TimePickerDialog(
                this,
                { _, hourOfDay, minute ->
                    selectedTime = LocalTime.of(hourOfDay, minute)
                    timeButton.text = selectedTime.format(DateTimeFormatter.ofPattern("HH:mm"))
                },
                selectedTime.hour,
                selectedTime.minute,
                true
            ).show()
        }

        AlertDialog.Builder(this)
            .setTitle("Добавить лекарство")
            .setView(dialogView)
            .setPositiveButton("Добавить") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val dosage = dosageEditText.text.toString().trim()
                val quantity = quantityEditText.text.toString().toIntOrNull() ?: 30

                if (name.isNotEmpty() && dosage.isNotEmpty()) {
                    val selectedDays = getSelectedDays(daysChipGroup)

                    lifecycleScope.launch {
                        viewModel.addMedication(
                            name = name,
                            dosage = dosage,
                            time = selectedTime,
                            daysOfWeek = selectedDays,
                            quantityInPackage = quantity
                        )
                        Toast.makeText(
                            this@MedicationActivity,
                            "Лекарство добавлено",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEditMedicationDialog(medication: MedicationItem) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_medication, null)

        val nameEditText = dialogView.findViewById<EditText>(R.id.medicationNameEditText)
        val dosageEditText = dialogView.findViewById<EditText>(R.id.dosageEditText)
        val quantityEditText = dialogView.findViewById<EditText>(R.id.quantityEditText)
        val timeButton = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.timeButton)

        nameEditText.setText(medication.name)
        dosageEditText.setText(medication.dosage)
        quantityEditText.setText(medication.remaining.toString())

        var selectedTime = medication.scheduledTime
        timeButton.text = selectedTime.format(DateTimeFormatter.ofPattern("HH:mm"))

        timeButton.setOnClickListener {
            TimePickerDialog(
                this,
                { _, hourOfDay, minute ->
                    selectedTime = LocalTime.of(hourOfDay, minute)
                    timeButton.text = selectedTime.format(DateTimeFormatter.ofPattern("HH:mm"))
                },
                selectedTime.hour,
                selectedTime.minute,
                true
            ).show()
        }

        AlertDialog.Builder(this)
            .setTitle("Редактировать лекарство")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val dosage = dosageEditText.text.toString().trim()
                val quantity = quantityEditText.text.toString().toIntOrNull() ?: 30

                if (name.isNotEmpty() && dosage.isNotEmpty()) {
                    lifecycleScope.launch {
                        viewModel.updateMedication(
                            id = medication.id,
                            name = name,
                            dosage = dosage,
                            time = selectedTime,
                            quantity = quantity
                        )
                        Toast.makeText(
                            this@MedicationActivity,
                            "Изменения сохранены",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDeleteConfirmation(medication: MedicationItem) {
        AlertDialog.Builder(this)
            .setTitle("Удалить лекарство?")
            .setMessage("${medication.name} будет удалено из списка")
            .setPositiveButton("Удалить") { _, _ ->
                lifecycleScope.launch {
                    viewModel.deleteMedication(medication.id)
                    Toast.makeText(
                        this@MedicationActivity,
                        "Лекарство удалено",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun getSelectedDays(chipGroup: ChipGroup): List<DayOfWeek> {
        val selectedDays = mutableListOf<DayOfWeek>()

        for (i in 0 until chipGroup.childCount) {
            val chip = chipGroup.getChildAt(i) as? Chip
            if (chip?.isChecked == true) {
                val day = when (chip.text.toString()) {
                    "Пн" -> DayOfWeek.MONDAY
                    "Вт" -> DayOfWeek.TUESDAY
                    "Ср" -> DayOfWeek.WEDNESDAY
                    "Чт" -> DayOfWeek.THURSDAY
                    "Пт" -> DayOfWeek.FRIDAY
                    "Сб" -> DayOfWeek.SATURDAY
                    "Вс" -> DayOfWeek.SUNDAY
                    else -> null
                }
                day?.let { selectedDays.add(it) }
            }
        }

        // Если ничего не выбрано, возвращаем все дни
        return if (selectedDays.isEmpty()) {
            DayOfWeek.values().toList()
        } else {
            selectedDays
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.todayMedications.collect { medications ->
                medicationAdapter.submitList(medications)
                updateProgress(medications)
                checkLowStock(medications)
            }
        }

        lifecycleScope.launch {
            viewModel.medicationProgress.collect { progress ->
                binding.progressCircle?.setProgress(progress, true)
            }
        }
    }

    private fun updateProgress(medications: List<MedicationItem>) {
        val total = medications.size
        if (total == 0) {
            binding.progressText?.text = "Нет запланированных приемов"
            return
        }

        val taken = medications.count { it.isTaken }
        binding.progressText?.text = "$taken / $total принято"
    }

    private fun checkLowStock(medications: List<MedicationItem>) {
        val lowStockMeds = medications.filter { it.remaining <= 5 && it.remaining > 0 }

        if (lowStockMeds.isNotEmpty()) {
            val message = lowStockMeds.joinToString("\n") {
                "${it.name}: осталось ${it.remaining} таб."
            }

            binding.warningText?.visibility = android.view.View.VISIBLE
            binding.warningText?.text = "⚠️ Заканчиваются:\n$message"
        } else {
            binding.warningText?.visibility = android.view.View.GONE
        }
    }

    private fun loadHabitData() {
        val habitId = intent.getStringExtra("habit_id")
        if (habitId != null) {
            lifecycleScope.launch {
                viewModel.loadHabit(habitId)
            }
        } else {
            lifecycleScope.launch {
                viewModel.loadDefaultMedicationHabit()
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

// Data class для отображения лекарства
data class MedicationItem(
    val id: String,
    val name: String,
    val dosage: String,
    val scheduledTime: LocalTime,
    val isTaken: Boolean,
    val remaining: Int, // Количество таблеток в упаковке
    val canTakeNow: Boolean // Можно ли принять сейчас (в пределах окна времени)
)