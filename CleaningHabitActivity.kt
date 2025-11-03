package com.habitsketch.ui.habits

import android.app.DatePickerDialog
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
import com.habitsketch.databinding.ActivityCleaningHabitBinding
import com.habitsketch.ui.adapters.CleaningTaskAdapter
import com.habitsketch.ui.viewmodels.CleaningHabitViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@AndroidEntryPoint
class CleaningHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCleaningHabitBinding
    private val viewModel: CleaningHabitViewModel by viewModels()

    private lateinit var todayTasksAdapter: CleaningTaskAdapter
    private lateinit var upcomingTasksAdapter: CleaningTaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCleaningHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        loadHabitData()
    }

    private fun setupUI() {
        setupBackButton()
        setupTodayTasks()
        setupUpcomingTasks()
        setupAddButton()
        setupProgressCircle()
    }

    private fun setupBackButton() {
        binding.backButton?.setOnClickListener {
            finish()
        }
    }

    private fun setupTodayTasks() {
        todayTasksAdapter = CleaningTaskAdapter(
            onTaskClick = { task ->
                toggleTaskCompletion(task)
            },
            onPostponeClick = { task ->
                showPostponeDialog(task)
            },
            onEditClick = { task ->
                showEditTaskDialog(task)
            },
            onDeleteClick = { task ->
                showDeleteConfirmation(task)
            }
        )

        binding.todayTasksRecyclerView?.apply {
            adapter = todayTasksAdapter
            layoutManager = LinearLayoutManager(this@CleaningHabitActivity)
        }
    }

    private fun setupUpcomingTasks() {
        upcomingTasksAdapter = CleaningTaskAdapter(
            onTaskClick = { task ->
                showTaskDetails(task)
            },
            onPostponeClick = null,
            onEditClick = { task ->
                showEditTaskDialog(task)
            },
            onDeleteClick = { task ->
                showDeleteConfirmation(task)
            }
        )

        binding.upcomingTasksRecyclerView?.apply {
            adapter = upcomingTasksAdapter
            layoutManager = LinearLayoutManager(this@CleaningHabitActivity)
        }
    }

    private fun setupAddButton() {
        binding.btnAddTask?.setOnClickListener {
            showAddTaskDialog()
        }
    }

    private fun setupProgressCircle() {
        binding.progressCircle?.setProgress(0f, false)
    }

    private fun toggleTaskCompletion(task: CleaningTaskItem) {
        lifecycleScope.launch {
            if (task.isCompleted) {
                viewModel.uncompleteTask(task.id)
            } else {
                viewModel.completeTask(task.id)
            }
            performHapticFeedback()
        }
    }

    private fun showPostponeDialog(task: CleaningTaskItem) {
        val options = arrayOf(
            "Завтра",
            "Через 3 дня",
            "На следующую неделю",
            "Выбрать дату"
        )

        AlertDialog.Builder(this)
            .setTitle("Перенести задачу")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> postponeTask(task, LocalDate.now().plusDays(1))
                    1 -> postponeTask(task, LocalDate.now().plusDays(3))
                    2 -> postponeTask(task, LocalDate.now().plusWeeks(1))
                    3 -> showCustomDatePicker(task)
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showCustomDatePicker(task: CleaningTaskItem) {
        val today = Calendar.getInstance()
        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 1) }

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
                postponeTask(task, selectedDate)
            },
            tomorrow.get(Calendar.YEAR),
            tomorrow.get(Calendar.MONTH),
            tomorrow.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = tomorrow.timeInMillis
            show()
        }
    }

    private fun postponeTask(task: CleaningTaskItem, newDate: LocalDate) {
        lifecycleScope.launch {
            viewModel.postponeTask(task.id, newDate)
            val formatter = DateTimeFormatter.ofPattern("d MMMM", Locale("ru"))
            Toast.makeText(
                this@CleaningHabitActivity,
                "Задача перенесена на ${newDate.format(formatter)}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showAddTaskDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_cleaning_task, null)

        val nameEditText = dialogView.findViewById<EditText>(R.id.taskNameEditText)
        val scheduleChipGroup = dialogView.findViewById<ChipGroup>(R.id.scheduleChipGroup)
        val daysChipGroup = dialogView.findViewById<ChipGroup>(R.id.daysChipGroup)

        AlertDialog.Builder(this)
            .setTitle("Добавить задачу уборки")
            .setView(dialogView)
            .setPositiveButton("Добавить") { _, _ ->
                val name = nameEditText.text.toString().trim()
                if (name.isEmpty()) {
                    Toast.makeText(this, "Введите название задачи", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val scheduleType = getSelectedScheduleType(scheduleChipGroup)
                val daysOfWeek = if (scheduleType == "weekly") {
                    getSelectedDays(daysChipGroup)
                } else {
                    emptyList()
                }

                lifecycleScope.launch {
                    viewModel.addTask(name, scheduleType, daysOfWeek)
                    Toast.makeText(
                        this@CleaningHabitActivity,
                        "Задача добавлена",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEditTaskDialog(task: CleaningTaskItem) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_cleaning_task, null)

        val nameEditText = dialogView.findViewById<EditText>(R.id.taskNameEditText)
        val scheduleChipGroup = dialogView.findViewById<ChipGroup>(R.id.scheduleChipGroup)
        val daysChipGroup = dialogView.findViewById<ChipGroup>(R.id.daysChipGroup)

        nameEditText.setText(task.name)
        preselectScheduleType(scheduleChipGroup, task.scheduleType)
        preselectDays(daysChipGroup, task.daysOfWeek)

        AlertDialog.Builder(this)
            .setTitle("Редактировать задачу")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val name = nameEditText.text.toString().trim()
                if (name.isEmpty()) {
                    Toast.makeText(this, "Введите название задачи", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val scheduleType = getSelectedScheduleType(scheduleChipGroup)
                val daysOfWeek = if (scheduleType == "weekly") {
                    getSelectedDays(daysChipGroup)
                } else {
                    emptyList()
                }

                lifecycleScope.launch {
                    viewModel.updateTask(task.id, name, scheduleType, daysOfWeek)
                    Toast.makeText(
                        this@CleaningHabitActivity,
                        "Изменения сохранены",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDeleteConfirmation(task: CleaningTaskItem) {
        AlertDialog.Builder(this)
            .setTitle("Удалить задачу?")
            .setMessage("${task.name} будет удалена из расписания")
            .setPositiveButton("Удалить") { _, _ ->
                lifecycleScope.launch {
                    viewModel.deleteTask(task.id)
                    Toast.makeText(
                        this@CleaningHabitActivity,
                        "Задача удалена",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showTaskDetails(task: CleaningTaskItem) {
        val scheduleText = when (task.scheduleType) {
            "daily" -> "Каждый день"
            "weekly" -> {
                val days = task.daysOfWeek.joinToString(", ") { day ->
                    when (day) {
                        DayOfWeek.MONDAY -> "Пн"
                        DayOfWeek.TUESDAY -> "Вт"
                        DayOfWeek.WEDNESDAY -> "Ср"
                        DayOfWeek.THURSDAY -> "Чт"
                        DayOfWeek.FRIDAY -> "Пт"
                        DayOfWeek.SATURDAY -> "Сб"
                        DayOfWeek.SUNDAY -> "Вс"
                    }
                }
                "По дням: $days"
            }
            "monthly" -> "Раз в месяц"
            else -> "Разовая"
        }

        val formatter = DateTimeFormatter.ofPattern("d MMMM", Locale("ru"))
        val dateText = task.targetDate.format(formatter)

        AlertDialog.Builder(this)
            .setTitle(task.name)
            .setMessage("Расписание: $scheduleText\nЗапланировано: $dateText")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun getSelectedScheduleType(chipGroup: ChipGroup): String {
        val selectedChipId = chipGroup.checkedChipId
        if (selectedChipId == -1) return "daily"

        val chip = chipGroup.findViewById<Chip>(selectedChipId)
        return when (chip?.text.toString()) {
            "Ежедневно" -> "daily"
            "По дням недели" -> "weekly"
            "Раз в месяц" -> "monthly"
            else -> "once"
        }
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

        return selectedDays.ifEmpty { DayOfWeek.values().toList() }
    }

    private fun preselectScheduleType(chipGroup: ChipGroup, scheduleType: String) {
        val chipText = when (scheduleType) {
            "daily" -> "Ежедневно"
            "weekly" -> "По дням недели"
            "monthly" -> "Раз в месяц"
            else -> "Разовая"
        }

        for (i in 0 until chipGroup.childCount) {
            val chip = chipGroup.getChildAt(i) as? Chip
            if (chip?.text.toString() == chipText) {
                chip.isChecked = true
                break
            }
        }
    }

    private fun preselectDays(chipGroup: ChipGroup, daysOfWeek: List<DayOfWeek>) {
        for (i in 0 until chipGroup.childCount) {
            val chip = chipGroup.getChildAt(i) as? Chip
            val day = when (chip?.text.toString()) {
                "Пн" -> DayOfWeek.MONDAY
                "Вт" -> DayOfWeek.TUESDAY
                "Ср" -> DayOfWeek.WEDNESDAY
                "Чт" -> DayOfWeek.THURSDAY
                "Пт" -> DayOfWeek.FRIDAY
                "Сб" -> DayOfWeek.SATURDAY
                "Вс" -> DayOfWeek.SUNDAY
                else -> null
            }
            chip?.isChecked = day in daysOfWeek
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.todayTasks.collect { tasks ->
                todayTasksAdapter.submitList(tasks)
                updateProgress(tasks)
            }
        }

        lifecycleScope.launch {
            viewModel.upcomingTasks.collect { tasks ->
                upcomingTasksAdapter.submitList(tasks)
            }
        }

        lifecycleScope.launch {
            viewModel.cleaningProgress.collect { progress ->
                binding.progressCircle?.setProgress(progress, true)
            }
        }
    }

    private fun updateProgress(tasks: List<CleaningTaskItem>) {
        val total = tasks.size
        if (total == 0) {
            binding.progressText?.text = "Нет задач на сегодня"
            return
        }

        val completed = tasks.count { it.isCompleted }
        binding.progressText?.text = "$completed / $total выполнено"
    }

    private fun loadHabitData() {
        val habitId = intent.getStringExtra("habit_id")
        if (habitId != null) {
            lifecycleScope.launch {
                viewModel.loadHabit(habitId)
            }
        } else {
            lifecycleScope.launch {
                viewModel.loadDefaultCleaningHabit()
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

// Data class для задачи уборки
data class CleaningTaskItem(
    val id: String,
    val name: String,
    val scheduleType: String, // "daily", "weekly", "monthly", "once"
    val daysOfWeek: List<DayOfWeek>,
    val targetDate: LocalDate,
    val isCompleted: Boolean,
    val isOverdue: Boolean
)