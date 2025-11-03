package com.habitsketch.ui.habits

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.habitsketch.R
import com.habitsketch.databinding.ActivityMentalHealthBinding
import com.habitsketch.ui.adapters.MentalPracticeAdapter
import com.habitsketch.ui.viewmodels.MentalHealthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@AndroidEntryPoint
class MentalHealthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMentalHealthBinding
    private val viewModel: MentalHealthViewModel by viewModels()

    private lateinit var practiceAdapter: MentalPracticeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMentalHealthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        loadHabitData()
    }

    private fun setupUI() {
        setupBackButton()
        setupMoodChart()
        setupMoodButton()
        setupPracticesList()
        setupProgressCircle()
    }

    private fun setupBackButton() {
        binding.backButton?.setOnClickListener {
            finish()
        }
    }

    private fun setupMoodChart() {
        binding.moodChart?.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            setPinchZoom(false)
            setDrawGridBackground(false)
            legend.isEnabled = true

            // X Axis
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        val date = LocalDate.now().minusDays((6 - value.toInt()).toLong())
                        return date.format(DateTimeFormatter.ofPattern("dd MMM", Locale("ru")))
                    }
                }
            }

            // Y Axis (left)
            axisLeft.apply {
                axisMinimum = 0f
                axisMaximum = 10f
                setDrawGridLines(true)
                gridColor = Color.LTGRAY
            }

            axisRight.isEnabled = false
        }
    }

    private fun setupMoodButton() {
        binding.btnAddMood?.setOnClickListener {
            showMoodDialog()
        }
    }

    private fun setupPracticesList() {
        practiceAdapter = MentalPracticeAdapter(
            onPracticeClick = { practice ->
                togglePracticeCompletion(practice)
            },
            onEditClick = { practice ->
                showEditPracticeDialog(practice)
            },
            onDeleteClick = { practice ->
                showDeleteConfirmation(practice)
            }
        )

        binding.practicesRecyclerView?.apply {
            adapter = practiceAdapter
            layoutManager = LinearLayoutManager(this@MentalHealthActivity)
        }
    }

    private fun setupProgressCircle() {
        binding.progressCircle?.setProgress(0f, false)
    }

    private fun showMoodDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_mood_entry, null)

        val moodSeekBar = dialogView.findViewById<SeekBar>(R.id.moodSeekBar)
        val moodValueText = dialogView.findViewById<android.widget.TextView>(R.id.moodValueText)
        val moodEmojiText = dialogView.findViewById<android.widget.TextView>(R.id.moodEmojiText)
        val notesEditText = dialogView.findViewById<EditText>(R.id.notesEditText)

        var currentMood = 5

        moodSeekBar.max = 10
        moodSeekBar.progress = 5
        updateMoodDisplay(5, moodValueText, moodEmojiText)

        moodSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                currentMood = progress
                updateMoodDisplay(progress, moodValueText, moodEmojiText)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        AlertDialog.Builder(this)
            .setTitle("Как ваше настроение?")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val notes = notesEditText.text.toString().trim()
                saveMoodEntry(currentMood, notes)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun updateMoodDisplay(
        mood: Int,
        valueText: android.widget.TextView,
        emojiText: android.widget.TextView
    ) {
        valueText.text = "$mood / 10"

        val emoji = when (mood) {
            in 0..2 -> "😢"
            in 3..4 -> "😕"
            5 -> "😐"
            in 6..7 -> "🙂"
            in 8..9 -> "😊"
            10 -> "😄"
            else -> "😐"
        }

        val description = when (mood) {
            in 0..2 -> "Очень плохо"
            in 3..4 -> "Не очень"
            5 -> "Нормально"
            in 6..7 -> "Хорошо"
            in 8..9 -> "Отлично"
            10 -> "Превосходно"
            else -> "Нормально"
        }

        emojiText.text = "$emoji $description"
    }

    private fun saveMoodEntry(mood: Int, notes: String) {
        lifecycleScope.launch {
            viewModel.addMoodEntry(mood, notes)
            Toast.makeText(
                this@MentalHealthActivity,
                "Настроение сохранено",
                Toast.LENGTH_SHORT
            ).show()
            performHapticFeedback()
        }
    }

    private fun togglePracticeCompletion(practice: MentalPracticeItem) {
        lifecycleScope.launch {
            if (practice.isCompleted) {
                viewModel.uncompletePractice(practice.id)
            } else {
                viewModel.completePractice(practice.id)
            }
            performHapticFeedback()
        }
    }

    private fun showEditPracticeDialog(practice: MentalPracticeItem) {
        val input = EditText(this)
        input.setText(practice.name)

        AlertDialog.Builder(this)
            .setTitle("Редактировать практику")
            .setView(input)
            .setPositiveButton("Сохранить") { _, _ ->
                val newName = input.text.toString().trim()
                if (newName.isNotEmpty()) {
                    lifecycleScope.launch {
                        viewModel.updatePractice(practice.id, newName)
                        Toast.makeText(
                            this@MentalHealthActivity,
                            "Изменения сохранены",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showDeleteConfirmation(practice: MentalPracticeItem) {
        AlertDialog.Builder(this)
            .setTitle("Удалить практику?")
            .setMessage("${practice.name} будет удалена")
            .setPositiveButton("Удалить") { _, _ ->
                lifecycleScope.launch {
                    viewModel.deletePractice(practice.id)
                    Toast.makeText(
                        this@MentalHealthActivity,
                        "Практика удалена",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.todayPractices.collect { practices ->
                practiceAdapter.submitList(practices)
                updateProgress(practices)
            }
        }

        lifecycleScope.launch {
            viewModel.moodHistory.collect { moodEntries ->
                updateMoodChart(moodEntries)
                updateAverageMood(moodEntries)
            }
        }

        lifecycleScope.launch {
            viewModel.mentalHealthProgress.collect { progress ->
                binding.progressCircle?.setProgress(progress, true)
            }
        }

        lifecycleScope.launch {
            viewModel.todayMood.collect { mood ->
                updateTodayMoodDisplay(mood)
            }
        }
    }

    private fun updateMoodChart(moodEntries: List<MoodEntryItem>) {
        if (moodEntries.isEmpty()) {
            binding.moodChart?.clear()
            binding.noDataText?.visibility = android.view.View.VISIBLE
            return
        }

        binding.noDataText?.visibility = android.view.View.GONE

        val entries = moodEntries.mapIndexed { index, entry ->
            Entry(index.toFloat(), entry.mood.toFloat())
        }

        val dataSet = LineDataSet(entries, "Настроение").apply {
            color = Color.parseColor("#4CAF50")
            setCircleColor(Color.parseColor("#4CAF50"))
            lineWidth = 2f
            circleRadius = 4f
            setDrawCircleHole(false)
            valueTextSize = 10f
            setDrawValues(true)
            mode = LineDataSet.Mode.CUBIC_BEZIER
            cubicIntensity = 0.2f
        }

        val lineData = LineData(dataSet)
        binding.moodChart?.apply {
            data = lineData
            animateX(500)
            invalidate()
        }
    }

    private fun updateAverageMood(moodEntries: List<MoodEntryItem>) {
        if (moodEntries.isEmpty()) {
            binding.averageMoodText?.text = "Нет данных"
            return
        }

        val average = moodEntries.map { it.mood }.average()
        val emoji = when {
            average < 3 -> "😢"
            average < 5 -> "😕"
            average < 7 -> "🙂"
            average < 9 -> "😊"
            else -> "😄"
        }

        binding.averageMoodText?.text = "$emoji ${String.format("%.1f", average)} / 10"
    }

    private fun updateTodayMoodDisplay(mood: Int?) {
        if (mood == null) {
            binding.todayMoodCard?.visibility = android.view.View.GONE
            return
        }

        binding.todayMoodCard?.visibility = android.view.View.VISIBLE

        val emoji = when (mood) {
            in 0..2 -> "😢"
            in 3..4 -> "😕"
            5 -> "😐"
            in 6..7 -> "🙂"
            in 8..9 -> "😊"
            10 -> "😄"
            else -> "😐"
        }

        binding.todayMoodEmoji?.text = emoji
        binding.todayMoodValue?.text = "$mood / 10"
    }

    private fun updateProgress(practices: List<MentalPracticeItem>) {
        val total = practices.size
        if (total == 0) {
            binding.progressText?.text = "Нет практик на сегодня"
            return
        }

        val completed = practices.count { it.isCompleted }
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
                viewModel.loadDefaultMentalHealthHabit()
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

// Data classes
data class MentalPracticeItem(
    val id: String,
    val name: String,
    val duration: Int, // в минутах
    val icon: String,
    val isCompleted: Boolean
)

data class MoodEntryItem(
    val id: String,
    val mood: Int,
    val notes: String?,
    val timestamp: java.time.LocalDateTime
)