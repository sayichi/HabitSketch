package com.habitsketch.ui.habits

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.habitsketch.R
import com.habitsketch.databinding.ActivityWaterHabitBinding
import com.habitsketch.ui.adapters.WaterHistoryAdapter
import com.habitsketch.ui.viewmodels.WaterHabitViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class WaterHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWaterHabitBinding
    private val viewModel: WaterHabitViewModel by viewModels()
    private lateinit var historyAdapter: WaterHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWaterHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        loadHabitData()
    }

    private fun setupUI() {
        setupBackButton()
        setupProgressCircle()
        setupVolumeButtons()
        setupHistory()
        setupGoalButton()
    }

    private fun setupBackButton() {
        binding.backButton?.setOnClickListener {
            finish()
        }
    }

    private fun setupProgressCircle() {
        binding.progressCircle.setProgress(0f, false)
    }

    private fun setupVolumeButtons() {
        binding.btn250ml.setOnClickListener { addWater(250f) }
        binding.btn350ml.setOnClickListener { addWater(350f) }
        binding.btn500ml.setOnClickListener { addWater(500f) }
        binding.btnCustom.setOnClickListener { showCustomVolumeDialog() }
    }

    private fun setupHistory() {
        historyAdapter = WaterHistoryAdapter()
        binding.historyRecyclerView?.apply {
            adapter = historyAdapter
            layoutManager = LinearLayoutManager(this@WaterHabitActivity)
        }
    }

    private fun setupGoalButton() {
        binding.btnChangeGoal?.setOnClickListener {
            showGoalDialog()
        }
    }

    private fun addWater(volume: Float) {
        lifecycleScope.launch {
            viewModel.addWater(volume)
            performHapticFeedback()
            showAddedToast(volume)
        }
    }

    private fun showCustomVolumeDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_custom_volume, null)
        val editText = dialogView.findViewById<EditText>(R.id.volumeEditText)

        AlertDialog.Builder(this)
            .setTitle("Введите объем")
            .setView(dialogView)
            .setPositiveButton("Добавить") { _, _ ->
                val volume = editText.text.toString().toFloatOrNull()
                if (volume != null && volume > 0 && volume <= 5000) {
                    addWater(volume)
                } else {
                    showError("Введите корректное значение (1-5000 мл)")
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showGoalDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_water_goal, null)
        val editText = dialogView.findViewById<EditText>(R.id.goalEditText)

        // Set current goal
        lifecycleScope.launch {
            viewModel.dailyGoal.collect { goal ->
                editText.setText(goal.toInt().toString())
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Изменить цель")
            .setMessage("Введите желаемое количество воды в день (мл)")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val newGoal = editText.text.toString().toFloatOrNull()
                if (newGoal != null && newGoal >= 500 && newGoal <= 5000) {
                    lifecycleScope.launch {
                        viewModel.updateDailyGoal(newGoal)
                        Toast.makeText(this@WaterHabitActivity, "Цель обновлена!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    showError("Введите значение от 500 до 5000 мл")
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.waterProgress.collect { progress ->
                binding.progressCircle.setProgress(progress, true)
            }
        }

        lifecycleScope.launch {
            viewModel.totalToday.collect { total ->
                updateProgressText(total)
            }
        }

        lifecycleScope.launch {
            viewModel.dailyGoal.collect { goal ->
                updateGoalText(goal)
            }
        }

        lifecycleScope.launch {
            viewModel.todayCompletions.collect { completions ->
                updateHistory(completions)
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
            // Load default water habit
            lifecycleScope.launch {
                viewModel.loadDefaultWaterHabit()
            }
        }
    }

    private fun updateProgressText(total: Float) {
        lifecycleScope.launch {
            viewModel.dailyGoal.collect { goal ->
                val totalLiters = total / 1000f
                val goalLiters = goal / 1000f
                binding.progressText?.text = String.format("%.1f л / %.1f л", totalLiters, goalLiters)
            }
        }
    }

    private fun updateGoalText(goal: Float) {
        val goalLiters = goal / 1000f
        binding.goalText?.text = String.format("Цель: %.1f л", goalLiters)
    }

    private fun updateHistory(completions: List<WaterCompletion>) {
        if (completions.isEmpty()) {
            binding.historyEmptyText?.visibility = android.view.View.VISIBLE
            binding.historyRecyclerView?.visibility = android.view.View.GONE
        } else {
            binding.historyEmptyText?.visibility = android.view.View.GONE
            binding.historyRecyclerView?.visibility = android.view.View.VISIBLE
            historyAdapter.submitList(completions)
        }
    }

    private fun showAddedToast(volume: Float) {
        val message = if (volume >= 1000) {
            "Добавлено: ${volume / 1000f} л"
        } else {
            "Добавлено: ${volume.toInt()} мл"
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun performHapticFeedback() {
        binding.root.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
    }
}

// Data class for water completion display
data class WaterCompletion(
    val time: String,
    val amount: Float
)