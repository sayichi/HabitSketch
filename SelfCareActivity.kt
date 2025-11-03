ppackage com.habitsketch.ui.habits

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.habitsketch.R
import com.habitsketch.databinding.ActivitySelfCareHabitBinding
import com.habitsketch.ui.adapters.SelfCareTaskAdapter
import com.habitsketch.ui.viewmodels.SelfCareViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SelfCareHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySelfCareHabitBinding
    private val viewModel: SelfCareViewModel by viewModels()

    private lateinit var morningAdapter: SelfCareTaskAdapter
    private lateinit var eveningAdapter: SelfCareTaskAdapter

    private var currentRoutineType = "morning"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelfCareHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        loadHabitData()
    }

    private fun setupUI() {
        setupBackButton()
        setupTabs()
        setupRecyclerViews()
        setupAddButton()
        setupProgressCircle()
    }

    private fun setupBackButton() {
        binding.backButton?.setOnClickListener {
            finish()
        }
    }

    private fun setupTabs() {
        binding.routineTabs.addTab(binding.routineTabs.newTab().setText("☀️ Утро"))
        binding.routineTabs.addTab(binding.routineTabs.newTab().setText("🌙 Вечер"))

        binding.routineTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> switchToMorning()
                    1 -> switchToEvening()
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupRecyclerViews() {
        morningAdapter = SelfCareTaskAdapter(
            onTaskClick = { task ->
                lifecycleScope.launch {
                    viewModel.toggleTask(task.id, "morning")
                }
            },
            onTaskLongClick = { task ->
                showEditTaskDialog(task.id, task.title, "morning")
            },
            onDeleteClick = { task ->
                showDeleteConfirmation(task.id, "morning")
            }
        )

        eveningAdapter = SelfCareTaskAdapter(
            onTaskClick = { task ->
                lifecycleScope.launch {
                    viewModel.toggleTask(task.id, "evening")
                }
            },
            onTaskLongClick = { task ->
                showEditTaskDialog(task.id, task.title, "evening")
            },
            onDeleteClick = { task ->
                showDeleteConfirmation(task.id, "evening")
            }
        )

        binding.morningRecyclerView.apply {
            adapter = morningAdapter
            layoutManager = LinearLayoutManager(this@SelfCareHabitActivity)
        }

        binding.eveningRecyclerView.apply {
            adapter = eveningAdapter
            layoutManager = LinearLayoutManager(this@SelfCareHabitActivity)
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

    private fun switchToMorning() {
        currentRoutineType = "morning"
        binding.morningRecyclerView.visibility = android.view.View.VISIBLE
        binding.eveningRecyclerView.visibility = android.view.View.GONE
        updateProgress()
    }

    private fun switchToEvening() {
        currentRoutineType = "evening"
        binding.morningRecyclerView.visibility = android.view.View.GONE
        binding.eveningRecyclerView.visibility = android.view.View.VISIBLE
        updateProgress()
    }

    private fun showAddTaskDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null)
        val editText = dialogView.findViewById<EditText>(R.id.taskEditText)

        AlertDialog.Builder(this)
            .setTitle("Добавить задачу")
            .setMessage("${if (currentRoutineType == "morning") "Утренний" else "Вечерний"} ритуал")
            .setView(dialogView)
            .setPositiveButton("Добавить") { _, _ ->
                val taskTitle = editText.text.toString().trim()
                if (taskTitle.isNotEmpty()) {
                    lifecycleScope.launch {
                        viewModel.addTask(taskTitle, currentRoutineType)
                        Toast.makeText(this@SelfCareHabitActivity, "Задача добавлена", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Введите название задачи", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEditTaskDialog(taskId: String, currentTitle: String, routineType: String) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null)
        val editText = dialogView.findViewById<EditText>(R.id.taskEditText)
        editText.setText(currentTitle)

        AlertDialog.Builder(this)
            .setTitle("Редактировать задачу")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val newTitle = editText.text.toString().trim()
                if (newTitle.isNotEmpty()) {
                    lifecycleScope.launch {
                        viewModel.updateTask(taskId, newTitle, routineType)
                        Toast.makeText(this@SelfCareHabitActivity, "Задача обновлена", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDeleteConfirmation(taskId: String, routineType: String) {
        AlertDialog.Builder(this)
            .setTitle("Удалить задачу?")
            .setMessage("Это действие нельзя отменить")
            .setPositiveButton("Удалить") { _, _ ->
                lifecycleScope.launch {
                    viewModel.deleteTask(taskId, routineType)
                    Toast.makeText(this@SelfCareHabitActivity, "Задача удалена", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.morningTasks.collect { tasks ->
                morningAdapter.submitList(tasks)
                if (currentRoutineType == "morning") {
                    updateProgress()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.eveningTasks.collect { tasks ->
                eveningAdapter.submitList(tasks)
                if (currentRoutineType == "evening") {
                    updateProgress()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.overallProgress.collect { progress ->
                binding.overallProgressText?.text = "Общий прогресс: ${progress.toInt()}%"
            }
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
                viewModel.loadDefaultSelfCareHabit()
            }
        }
    }

    private fun updateProgress() {
        lifecycleScope.launch {
            val progress = if (currentRoutineType == "morning") {
                val tasks = viewModel.morningTasks.value
                if (tasks.isEmpty()) 0f
                else (tasks.count { it.isCompleted }.toFloat() / tasks.size) * 100f
            } else {
                val tasks = viewModel.eveningTasks.value
                if (tasks.isEmpty()) 0f
                else (tasks.count { it.isCompleted }.toFloat() / tasks.size) * 100f
            }

            binding.progressCircle?.setProgress(progress, true)

            val completed = if (currentRoutineType == "morning") {
                viewModel.morningTasks.value.count { it.isCompleted }
            } else {
                viewModel.eveningTasks.value.count { it.isCompleted }
            }

            val total = if (currentRoutineType == "morning") {
                viewModel.morningTasks.value.size
            } else {
                viewModel.eveningTasks.value.size
            }

            binding.progressText?.text = "$completed / $total выполнено"
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshData()
    }
}

// Data class для задачи ухода за собой
data class SelfCareTask(
    val id: String,
    val title: String,
    val isCompleted: Boolean,
    val routineType: String // "morning" or "evening"
)