package com.habitsketch.ui.habits

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.habitsketch.R
import com.habitsketch.databinding.ActivityActivityHabitBinding
import com.habitsketch.ui.adapters.ExerciseAdapter
import com.habitsketch.ui.viewmodels.ActivityHabitViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ActivityHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityActivityHabitBinding
    private val viewModel: ActivityHabitViewModel by viewModels()

    private lateinit var exerciseAdapter: ExerciseAdapter
    private var workoutTimer: CountDownTimer? = null
    private var isWorkoutActive = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityActivityHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        loadHabitData()
    }

    private fun setupUI() {
        setupBackButton()
        setupWorkoutButton()
        setupExercisesList()
        setupAddExerciseButton()
        setupDurationButton()
    }

    private fun setupBackButton() {
        binding.backButton?.setOnClickListener {
            finish()
        }
    }

    private fun setupWorkoutButton() {
        binding.btnStartWorkout?.setOnClickListener {
            if (isWorkoutActive) {
                pauseWorkout()
            } else {
                startWorkout()
            }
        }

        binding.btnStopWorkout?.setOnClickListener {
            stopWorkout()
        }
    }

    private fun setupExercisesList() {
        exerciseAdapter = ExerciseAdapter(
            onExerciseClick = { exercise ->
                showExerciseDetails(exercise)
            },
            onExerciseComplete = { exercise ->
                lifecycleScope.launch {
                    viewModel.completeExercise(exercise.id)
                }
            },
            onDeleteClick = { exercise ->
                showDeleteExerciseDialog(exercise)
            }
        )

        binding.exercisesRecyclerView?.apply {
            adapter = exerciseAdapter
            layoutManager = LinearLayoutManager(this@ActivityHabitActivity)
        }
    }

    private fun setupAddExerciseButton() {
        binding.btnAddExercise?.setOnClickListener {
            showAddExerciseDialog()
        }
    }

    private fun setupDurationButton() {
        binding.btnSetDuration?.setOnClickListener {
            showDurationDialog()
        }
    }

    private fun startWorkout() {
        val duration = viewModel.workoutDuration.value * 60 * 1000L // минуты в миллисекунды

        if (duration == 0L) {
            Toast.makeText(this, "Установите длительность тренировки", Toast.LENGTH_SHORT).show()
            return
        }

        isWorkoutActive = true
        binding.btnStartWorkout?.text = "⏸️ Пауза"
        binding.btnStopWorkout?.isEnabled = true

        workoutTimer = object : CountDownTimer(duration, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                updateTimerDisplay(millisUntilFinished)
            }

            override fun onFinish() {
                completeWorkout()
            }
        }.start()

        // Вибрация старта
        performHapticFeedback()
    }

    private fun pauseWorkout() {
        workoutTimer?.cancel()
        isWorkoutActive = false
        binding.btnStartWorkout?.text = "▶️ Продолжить"
    }

    private fun stopWorkout() {
        workoutTimer?.cancel()
        isWorkoutActive = false
        binding.btnStartWorkout?.text = "▶️ Начать"
        binding.btnStopWorkout?.isEnabled = false
        binding.timerText?.text = "00:00"

        Toast.makeText(this, "Тренировка остановлена", Toast.LENGTH_SHORT).show()
    }

    private fun completeWorkout() {
        workoutTimer?.cancel()
        isWorkoutActive = false
        binding.btnStartWorkout?.text = "▶️ Начать"
        binding.btnStopWorkout?.isEnabled = false
        binding.timerText?.text = "00:00"

        lifecycleScope.launch {
            viewModel.completeWorkout()
            Toast.makeText(this@ActivityHabitActivity, "🎉 Тренировка завершена!", Toast.LENGTH_LONG).show()
            performHapticFeedback()
        }
    }

    private fun updateTimerDisplay(millisUntilFinished: Long) {
        val minutes = millisUntilFinished / 1000 / 60
        val seconds = (millisUntilFinished / 1000) % 60
        binding.timerText?.text = String.format("%02d:%02d", minutes, seconds)

        // Обновляем прогресс
        val totalMillis = viewModel.workoutDuration.value * 60 * 1000L
        val progress = ((totalMillis - millisUntilFinished).toFloat() / totalMillis) * 100f
        binding.progressCircle?.setProgress(progress, true)
    }

    private fun showAddExerciseDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_exercise, null)
        val nameEditText = dialogView.findViewById<EditText>(R.id.exerciseNameEditText)
        val repsEditText = dialogView.findViewById<EditText>(R.id.repsEditText)

        AlertDialog.Builder(this)
            .setTitle("Добавить упражнение")
            .setView(dialogView)
            .setPositiveButton("Добавить") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val reps = repsEditText.text.toString().toIntOrNull() ?: 10

                if (name.isNotEmpty()) {
                    lifecycleScope.launch {
                        viewModel.addExercise(name, reps)
                        Toast.makeText(this@ActivityHabitActivity, "Упражнение добавлено", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDurationDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_workout_duration, null)
        val durationEditText = dialogView.findViewById<EditText>(R.id.durationEditText)
        durationEditText.setText(viewModel.workoutDuration.value.toString())

        AlertDialog.Builder(this)
            .setTitle("Длительность тренировки")
            .setMessage("Укажите время в минутах")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val duration = durationEditText.text.toString().toIntOrNull()
                if (duration != null && duration > 0 && duration <= 180) {
                    lifecycleScope.launch {
                        viewModel.setWorkoutDuration(duration)
                        Toast.makeText(
                            this@ActivityHabitActivity,
                            "Длительность: $duration мин",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(this, "Введите от 1 до 180 минут", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showExerciseDetails(exercise: Exercise) {
        AlertDialog.Builder(this)
            .setTitle(exercise.name)
            .setMessage("Повторений: ${exercise.reps}\nСтатус: ${if (exercise.isCompleted) "✅ Выполнено" else "⏳ В процессе"}")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showDeleteExerciseDialog(exercise: Exercise) {
        AlertDialog.Builder(this)
            .setTitle("Удалить упражнение?")
            .setMessage("${exercise.name} будет удалено из комплекса")
            .setPositiveButton("Удалить") { _, _ ->
                lifecycleScope.launch {
                    viewModel.deleteExercise(exercise.id)
                    Toast.makeText(this@ActivityHabitActivity, "Упражнение удалено", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.exercises.collect { exercises ->
                exerciseAdapter.submitList(exercises)
                updateExerciseProgress(exercises)
            }
        }

        lifecycleScope.launch {
            viewModel.workoutDuration.collect { duration ->
                binding.durationText?.text = "Длительность: $duration мин"
            }
        }

        lifecycleScope.launch {
            viewModel.workoutProgress.collect { progress ->
                if (!isWorkoutActive) {
                    binding.progressCircle?.setProgress(progress, true)
                }
            }
        }
    }

    private fun updateExerciseProgress(exercises: List<Exercise>) {
        val total = exercises.size
        if (total == 0) {
            binding.exerciseProgressText?.text = "Добавьте упражнения"
            return
        }

        val completed = exercises.count { it.isCompleted }
        binding.exerciseProgressText?.text = "$completed / $total упражнений"
    }

    private fun loadHabitData() {
        val habitId = intent.getStringExtra("habit_id")
        if (habitId != null) {
            lifecycleScope.launch {
                viewModel.loadHabit(habitId)
            }
        } else {
            lifecycleScope.launch {
                viewModel.loadDefaultActivityHabit()
            }
        }
    }

    private fun performHapticFeedback() {
        binding.root.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
    }

    override fun onPause() {
        super.onPause()
        if (isWorkoutActive) {
            pauseWorkout()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        workoutTimer?.cancel()
    }
}

// Data class для упражнения
data class Exercise(
    val id: String,
    val name: String,
    val reps: Int,
    val isCompleted: Boolean
)