package com.habitsketch.ui.habits

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.habitsketch.R
import com.habitsketch.databinding.ActivitySleepHabitBinding
import com.habitsketch.ui.viewmodels.SleepHabitViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class SleepHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySleepHabitBinding
    private val viewModel: SleepHabitViewModel by viewModels()

    private var bedTime: LocalTime? = null
    private var wakeTime: LocalTime? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySleepHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        loadHabitData()
    }

    private fun setupUI() {
        setupBackButton()
        setupSleepButtons()
        setupTargetTimeButton()
        setupChart()
    }

    private fun setupBackButton() {
        binding.backButton?.setOnClickListener {
            finish()
        }
    }

    private fun setupSleepButtons() {
        binding.btnGoToBed?.setOnClickListener {
            recordBedTime()
        }

        binding.btnWakeUp?.setOnClickListener {
            recordWakeTime()
        }
    }

    private fun setupTargetTimeButton() {
        binding.btnSetTargetTime?.setOnClickListener {
            showTargetTimeDialog()
        }
    }

    private fun setupChart() {
        binding.sleepChart?.let { chart ->
            chart.description.isEnabled = false
            chart.setTouchEnabled(true)
            chart.isDragEnabled = true
            chart.setScaleEnabled(false)
            chart.setPinchZoom(false)
            chart.setDrawGridBackground(false)

            val xAxis = chart.xAxis
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            xAxis.granularity = 1f
            xAxis.valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    val days = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                    val index = value.toInt()
                    return if (index in days.indices) days[index] else ""
                }
            }

            chart.axisLeft.axisMinimum = 0f
            chart.axisLeft.axisMaximum = 12f
            chart.axisRight.isEnabled = false

            chart.legend.isEnabled = true
        }
    }

    private fun recordBedTime() {
        val now = LocalTime.now()
        bedTime = now

        lifecycleScope.launch {
            viewModel.recordBedTime(now)
            updateBedTimeDisplay(now)
            Toast.makeText(this@SleepHabitActivity, "Время отхода ко сну записано", Toast.LENGTH_SHORT).show()
            performHapticFeedback()
        }
    }

    private fun recordWakeTime() {
        val now = LocalTime.now()
        wakeTime = now

        if (bedTime == null) {
            Toast.makeText(this, "Сначала запишите время отхода ко сну", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            viewModel.recordWakeTime(now)
            updateWakeTimeDisplay(now)
            calculateSleepDuration()
            Toast.makeText(this@SleepHabitActivity, "Время пробуждения записано", Toast.LENGTH_SHORT).show()
            performHapticFeedback()
        }
    }

    private fun showTargetTimeDialog() {
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        val bedTimeStr = viewModel.targetBedTime.value?.format(timeFormatter) ?: "22:00"
        val wakeTimeStr = viewModel.targetWakeTime.value?.format(timeFormatter) ?: "06:00"

        android.app.AlertDialog.Builder(this)
            .setTitle("Целевое время сна")
            .setMessage("Текущее: $bedTimeStr - $wakeTimeStr")
            .setPositiveButton("Изменить") { _, _ ->
                showTimePickerDialog()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showTimePickerDialog() {
        val currentBedTime = viewModel.targetBedTime.value ?: LocalTime.of(22, 0)
        val currentWakeTime = viewModel.targetWakeTime.value ?: LocalTime.of(6, 0)

        // Диалог для времени отхода ко сну
        android.app.TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                val newBedTime = LocalTime.of(hourOfDay, minute)

                // Затем диалог для времени пробуждения
                android.app.TimePickerDialog(
                    this,
                    { _, hourOfDay2, minute2 ->
                        val newWakeTime = LocalTime.of(hourOfDay2, minute2)

                        lifecycleScope.launch {
                            viewModel.setTargetSleepTime(newBedTime, newWakeTime)
                            Toast.makeText(
                                this@SleepHabitActivity,
                                "Целевое время обновлено",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    currentWakeTime.hour,
                    currentWakeTime.minute,
                    true
                ).apply {
                    setTitle("Время пробуждения")
                    show()
                }
            },
            currentBedTime.hour,
            currentBedTime.minute,
            true
        ).apply {
            setTitle("Время отхода ко сну")
            show()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.lastBedTime.collect { time ->
                time?.let { updateBedTimeDisplay(it) }
            }
        }

        lifecycleScope.launch {
            viewModel.lastWakeTime.collect { time ->
                time?.let { updateWakeTimeDisplay(it) }
            }
        }

        lifecycleScope.launch {
            viewModel.sleepDuration.collect { duration ->
                updateSleepDurationDisplay(duration)
            }
        }

        lifecycleScope.launch {
            viewModel.sleepQuality.collect { quality ->
                updateSleepQuality(quality)
            }
        }

        lifecycleScope.launch {
            viewModel.weeklyData.collect { data ->
                updateSleepChart(data)
            }
        }

        lifecycleScope.launch {
            viewModel.targetBedTime.collect { time ->
                updateTargetTimeDisplay()
            }
        }

        lifecycleScope.launch {
            viewModel.averageSleepDuration.collect { avg ->
                updateAverageDisplay(avg)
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
                viewModel.loadDefaultSleepHabit()
            }
        }
    }

    private fun updateBedTimeDisplay(time: LocalTime) {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        binding.bedTimeText?.text = "Лёг спать: ${time.format(formatter)}"
        binding.btnGoToBed?.isEnabled = false
        binding.btnWakeUp?.isEnabled = true
    }

    private fun updateWakeTimeDisplay(time: LocalTime) {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        binding.wakeTimeText?.text = "Проснулся: ${time.format(formatter)}"
        binding.btnWakeUp?.isEnabled = false
    }

    private fun calculateSleepDuration() {
        val bed = bedTime ?: return
        val wake = wakeTime ?: return

        var duration = java.time.Duration.between(bed, wake)

        // Если проснулся раньше, чем лёг (следующий день)
        if (duration.isNegative) {
            duration = duration.plusHours(24)
        }

        val hours = duration.toHours()
        val minutes = duration.toMinutes() % 60

        binding.sleepDurationText?.text = "Длительность: ${hours}ч ${minutes}м"

        // Оценка качества сна
        val quality = when {
            hours in 7..9 -> "Отлично! ⭐⭐⭐"
            hours in 6..7 || hours in 9..10 -> "Хорошо ⭐⭐"
            else -> "Недостаточно ⭐"
        }
        binding.sleepQualityText?.text = quality
    }

    private fun updateSleepDurationDisplay(duration: Float) {
        val hours = duration.toInt()
        val minutes = ((duration - hours) * 60).toInt()
        binding.sleepDurationText?.text = "Длительность: ${hours}ч ${minutes}м"

        binding.progressCircle?.setProgress((duration / 8f) * 100f, true)
    }

    private fun updateSleepQuality(quality: String) {
        binding.sleepQualityText?.text = quality
    }

    private fun updateSleepChart(weeklyData: List<Pair<String, Float>>) {
        val chart = binding.sleepChart ?: return

        if (weeklyData.isEmpty()) {
            chart.clear()
            return
        }

        val entries = weeklyData.mapIndexed { index, (_, duration) ->
            Entry(index.toFloat(), duration)
        }

        val dataSet = LineDataSet(entries, "Длительность сна (часы)").apply {
            color = resources.getColor(R.color.primaryColor, null)
            setCircleColor(resources.getColor(R.color.primaryColor, null))
            lineWidth = 2f
            circleRadius = 4f
            setDrawValues(true)
            valueTextSize = 10f
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }

        // Добавляем целевую линию (8 часов)
        val targetEntries = weeklyData.mapIndexed { index, _ ->
            Entry(index.toFloat(), 8f)
        }

        val targetDataSet = LineDataSet(targetEntries, "Цель").apply {
            color = resources.getColor(R.color.accentColor, null)
            lineWidth = 1f
            setDrawCircles(false)
            setDrawValues(false)
            enableDashedLine(10f, 5f, 0f)
        }

        val lineData = LineData(dataSet, targetDataSet)
        chart.data = lineData
        chart.invalidate()
    }

    private fun updateTargetTimeDisplay() {
        val bedTime = viewModel.targetBedTime.value
        val wakeTime = viewModel.targetWakeTime.value

        if (bedTime != null && wakeTime != null) {
            val formatter = DateTimeFormatter.ofPattern("HH:mm")
            binding.targetTimeText?.text = "Цель: ${bedTime.format(formatter)} - ${wakeTime.format(formatter)}"
        }
    }

    private fun updateAverageDisplay(average: Float) {
        val hours = average.toInt()
        val minutes = ((average - hours) * 60).toInt()
        binding.averageSleepText?.text = "Средняя длительность: ${hours}ч ${minutes}м"
    }

    private fun performHapticFeedback() {
        binding.root.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
    }

    override fun onResume() {
        super.onResume()
        // Сбросить состояние кнопок при возврате на экран
        binding.btnGoToBed?.isEnabled = true
        binding.btnWakeUp?.isEnabled = false
        bedTime = null
        wakeTime = null
    }
}