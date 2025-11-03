package com.habitsketch.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.habitsketch.R
import com.habitsketch.data.Habit
import com.habitsketch.data.HabitCategory
import com.habitsketch.databinding.ActivityMainBinding
import com.habitsketch.ui.adapters.TodayHabitAdapter
import com.habitsketch.ui.adapters.WeekCalendarAdapter
import com.habitsketch.viewmodel.MainViewModel
import com.google.android.material.datepicker.MaterialDatePicker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    private lateinit var todayHabitAdapter: TodayHabitAdapter
    private lateinit var weekCalendarAdapter: WeekCalendarAdapter

    private var currentDate: LocalDate = LocalDate.now()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWeekCalendar()
        setupTodayHabits()
        setupBottomNavigation()
        setupClickListeners()
        observeViewModel()
        setupGreeting()

        loadDataForDate(currentDate)
    }

    private fun setupGreeting() {
        val hour = LocalTime.now().hour
        val (greeting, icon) = when (hour) {
            in 5..11 -> "Доброе утро" to "🌅"
            in 12..17 -> "Добрый день" to "☀️"
            in 18..22 -> "Добрый вечер" to "🌆"
            else -> "Доброй ночи" to "🌙"
        }
        binding.greetingText?.text = "$icon $greeting"
    }

    private fun setupWeekCalendar() {
        weekCalendarAdapter = WeekCalendarAdapter(
            currentDate = currentDate,
            onDateClick = { date ->
                currentDate = date
                updateDateLabel()
                loadDataForDate(date)
            }
        )

        binding.weekCalendar.apply {
            adapter = weekCalendarAdapter
            layoutManager = LinearLayoutManager(
                this@MainActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
        }
    }

    private fun setupTodayHabits() {
        todayHabitAdapter = TodayHabitAdapter(
            onHabitClick = { habit ->
                openHabitDetail(habit.category)
            },
            onHabitCheck = { habit, isChecked ->
                lifecycleScope.launch {
                    if (isChecked) {
                        viewModel.completeHabit(habit, currentDate)
                    } else {
                        viewModel.uncompleteHabit(habit, currentDate)
                    }
                }
            }
        )

        binding.todayHabitsRecyclerView.apply {
            adapter = todayHabitAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Already on home
                    true
                }
                R.id.nav_categories -> {
                    showCategoriesDialog()
                    true
                }
                R.id.nav_stats -> {
                    startActivity(Intent(this, AchievementsActivity::class.java))
                    true
                }
                R.id.nav_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                else -> false
            }
        }

        binding.bottomNav.selectedItemId = R.id.nav_home
    }

    private fun setupClickListeners() {
        binding.dateDropdown.setOnClickListener {
            showDatePicker()
        }

        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.achievementsButton?.setOnClickListener {
            startActivity(Intent(this, AchievementsActivity::class.java))
        }

        binding.addHabitButton.setOnClickListener {
            showCategoriesDialog()
        }
    }

    private fun observeViewModel() {
        viewModel.habitsForToday.observe(this) { habits ->
            if (habits.isEmpty()) {
                showEmptyState()
            } else {
                hideEmptyState()
                todayHabitAdapter.submitList(habits)
                updateProgress(habits)
            }
        }

        viewModel.streakDays.observe(this) { streak ->
            binding.streakDays.text = streak.toString()
        }

        viewModel.efficiency.observe(this) { efficiency ->
            binding.efficiencyPercent.text = "$efficiency%"
        }

        viewModel.dailyTip.observe(this) { tip ->
            binding.dailyTipText.text = tip
        }
    }

    private fun loadDataForDate(date: LocalDate) {
        lifecycleScope.launch {
            viewModel.loadHabitsForDate(date)
        }
    }

    private fun updateDateLabel() {
        val today = LocalDate.now()
        val label = when {
            currentDate == today -> "Сегодня"
            currentDate == today.minusDays(1) -> "Вчера"
            currentDate == today.plusDays(1) -> "Завтра"
            else -> {
                val dayOfWeek = currentDate.dayOfWeek.getDisplayName(
                    TextStyle.FULL,
                    Locale("ru")
                )
                val formatter = DateTimeFormatter.ofPattern("d MMMM", Locale("ru"))
                "$dayOfWeek, ${currentDate.format(formatter)}"
            }
        }
        binding.dateLabel.text = label
    }

    private fun showDatePicker() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Выберите дату")
            .setSelection(
                currentDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            )
            .build()

        picker.addOnPositiveButtonClickListener { selection ->
            currentDate = LocalDate.ofInstant(
                java.time.Instant.ofEpochMilli(selection),
                ZoneId.systemDefault()
            )
            updateDateLabel()
            weekCalendarAdapter.updateCurrentDate(currentDate)
            loadDataForDate(currentDate)
        }

        picker.show(supportFragmentManager, "DATE_PICKER")
    }

    private fun showCategoriesDialog() {
        val intent = Intent(this, CategorySelectionActivity::class.java)
        startActivity(intent)
    }

    private fun openHabitDetail(category: HabitCategory) {
        val intent = when (category) {
            HabitCategory.WATER -> Intent(this, WaterHabitActivity::class.java)
            HabitCategory.SELF_CARE -> Intent(this, SelfCareHabitActivity::class.java)
            HabitCategory.MEDICATION -> Intent(this, MedicationActivity::class.java)
            HabitCategory.ACTIVITY -> Intent(this, ActivityHabitActivity::class.java)
            HabitCategory.HOSPITAL -> Intent(this, HospitalHabitActivity::class.java)
            HabitCategory.CLEANING -> Intent(this, CleaningHabitActivity::class.java)
            HabitCategory.SLEEP -> Intent(this, SleepHabitActivity::class.java)
            HabitCategory.MENTAL_HEALTH -> Intent(this, MentalHealthActivity::class.java)
            HabitCategory.FINANCES -> Intent(this, FinanceHabitActivity::class.java)
            HabitCategory.PIGGY_BANK -> Intent(this, PiggyBankActivity::class.java)
        }
        startActivity(intent)
    }

    private fun updateProgress(habits: List<Habit>) {
        val total = habits.size
        if (total == 0) {
            binding.progressBar.progress = 0
            binding.progressText.text = "0% выполнено"
            hideSuccessImage()
            return
        }

        lifecycleScope.launch {
            var completed = 0
            habits.forEach { habit ->
                if (viewModel.isHabitCompletedOnDate(habit.id, currentDate)) {
                    completed++
                }
            }

            val percentage = if (total > 0) (completed * 100) / total else 0

            binding.progressBar.progress = percentage
            binding.progressText.text = "$percentage% выполнено"

            // Показать картинку успеха при 100%
            if (percentage == 100) {
                showSuccessAnimation()
            } else {
                hideSuccessImage()
            }
        }
    }

    private fun showSuccessAnimation() {
        binding.successImage?.let { imageView ->
            imageView.visibility = View.VISIBLE
            imageView.alpha = 0f
            imageView.animate()
                .alpha(1f)
                .setDuration(500)
                .start()
        }
    }

    private fun hideSuccessImage() {
        binding.successImage?.visibility = View.GONE
    }

    private fun showEmptyState() {
        binding.habitsSection?.visibility = View.GONE
        binding.emptyState.visibility = View.VISIBLE
    }

    private fun hideEmptyState() {
        binding.habitsSection?.visibility = View.VISIBLE
        binding.emptyState.visibility = View.GONE
    }

    override fun onResume() {
        super.onResume()
        loadDataForDate(currentDate)
        setupGreeting()
    }
}