package com.habitsketch.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.habitsketch.R
import com.habitsketch.data.Habit
import com.habitsketch.data.HabitCategory
import com.habitsketch.data.AppDatabase
import com.habitsketch.databinding.ActivityOnboardingBinding
import com.habitsketch.ui.adapters.CategoryAdapter
import com.habitsketch.util.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    @Inject
    lateinit var preferenceManager: PreferenceManager

    @Inject
    lateinit var database: AppDatabase

    private val selectedCategories = mutableSetOf<HabitCategory>()
    private lateinit var categoryAdapter: CategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupCategoryGrid()
        setupContinueButton()
    }

    private fun setupCategoryGrid() {
        val categories = listOf(
            CategoryAdapter.CategoryItem(HabitCategory.WATER, "Вода", R.drawable.ic_water_sketch),
            CategoryAdapter.CategoryItem(HabitCategory.SELF_CARE, "Уход за собой", R.drawable.ic_activity_sketch),
            CategoryAdapter.CategoryItem(HabitCategory.MEDICATION, "Прием лекарств", R.drawable.ic_hospital_sketch),
            CategoryAdapter.CategoryItem(HabitCategory.ACTIVITY, "Активность", R.drawable.ic_activity_sketch),
            CategoryAdapter.CategoryItem(HabitCategory.HOSPITAL, "Поход в больницу", R.drawable.ic_hospital_sketch),
            CategoryAdapter.CategoryItem(HabitCategory.CLEANING, "Уборка", R.drawable.ic_cleaning_sketch),
            CategoryAdapter.CategoryItem(HabitCategory.SLEEP, "Здоровый сон", R.drawable.ic_water_sketch),
            CategoryAdapter.CategoryItem(HabitCategory.MENTAL_HEALTH, "Ментальное здоровье", R.drawable.ic_activity_sketch),
            CategoryAdapter.CategoryItem(HabitCategory.FINANCES, "Финансы", R.drawable.ic_finances_sketch),
            CategoryAdapter.CategoryItem(HabitCategory.PIGGY_BANK, "Копилка", R.drawable.ic_finances_sketch)
        )

        categoryAdapter = CategoryAdapter(categories) { category, isSelected ->
            if (isSelected) {
                selectedCategories.add(category)
            } else {
                selectedCategories.remove(category)
            }
            updateContinueButton()
        }

        binding.categoriesGrid.apply {
            layoutManager = GridLayoutManager(this@OnboardingActivity, 2)
            adapter = categoryAdapter
        }
    }

    private fun updateContinueButton() {
        binding.btnContinue.isEnabled = selectedCategories.isNotEmpty()
        binding.btnContinue.alpha = if (selectedCategories.isNotEmpty()) 1.0f else 0.5f
    }

    private fun setupContinueButton() {
        binding.btnContinue.setOnClickListener {
            binding.btnContinue.isEnabled = false
            binding.progressBar?.visibility = android.view.View.VISIBLE

            lifecycleScope.launch {
                try {
                    saveSelectedCategories()
                    preferenceManager.setFirstLaunchCompleted()

                    startActivity(Intent(this@OnboardingActivity, MainActivity::class.java))
                    finish()
                } catch (e: Exception) {
                    binding.btnContinue.isEnabled = true
                    binding.progressBar?.visibility = android.view.View.GONE
                    // Показать ошибку
                }
            }
        }
    }

    private suspend fun saveSelectedCategories() {
        // Сохраняем выбранные категории в SharedPreferences
        preferenceManager.saveSelectedCategories(selectedCategories)

        // Создаем привычки по умолчанию для каждой выбранной категории
        selectedCategories.forEach { category ->
            createDefaultHabitForCategory(category)
        }
    }

    private suspend fun createDefaultHabitForCategory(category: HabitCategory) {
        val habit = when (category) {
            HabitCategory.WATER -> Habit(
                id = UUID.randomUUID().toString(),
                name = "Выпить 8 стаканов воды",
                category = category,
                targetValue = 2000.0,
                createdAt = LocalDateTime.now(),
                isActive = true
            )
            HabitCategory.SLEEP -> Habit(
                id = UUID.randomUUID().toString(),
                name = "Спать 8 часов",
                category = category,
                targetValue = 8.0,
                createdAt = LocalDateTime.now(),
                isActive = true
            )
            HabitCategory.SELF_CARE -> Habit(
                id = UUID.randomUUID().toString(),
                name = "Утренний и вечерний уход",
                category = category,
                targetValue = 2.0, // 2 ритуала: утро и вечер
                createdAt = LocalDateTime.now(),
                isActive = true
            )
            HabitCategory.MEDICATION -> Habit(
                id = UUID.randomUUID().toString(),
                name = "Прием лекарств",
                category = category,
                targetValue = 1.0,
                createdAt = LocalDateTime.now(),
                isActive = true
            )
            HabitCategory.ACTIVITY -> Habit(
                id = UUID.randomUUID().toString(),
                name = "Тренировка 30 минут",
                category = category,
                targetValue = 30.0,
                createdAt = LocalDateTime.now(),
                isActive = true
            )
            HabitCategory.HOSPITAL -> Habit(
                id = UUID.randomUUID().toString(),
                name = "Поход в больницу",
                category = category,
                targetValue = 1.0,
                createdAt = LocalDateTime.now(),
                isActive = true
            )
            HabitCategory.CLEANING -> Habit(
                id = UUID.randomUUID().toString(),
                name = "Уборка",
                category = category,
                targetValue = 1.0,
                createdAt = LocalDateTime.now(),
                isActive = true
            )
            HabitCategory.MENTAL_HEALTH -> Habit(
                id = UUID.randomUUID().toString(),
                name = "Ментальное здоровье",
                category = category,
                targetValue = 1.0,
                createdAt = LocalDateTime.now(),
                isActive = true
            )
            HabitCategory.FINANCES -> Habit(
                id = UUID.randomUUID().toString(),
                name = "Финансы",
                category = category,
                targetValue = 1.0,
                createdAt = LocalDateTime.now(),
                isActive = true
            )
            HabitCategory.PIGGY_BANK -> Habit(
                id = UUID.randomUUID().toString(),
                name = "Копилка",
                category = category,
                targetValue = 50000.0,
                createdAt = LocalDateTime.now(),
                isActive = true
            )
        }

        // Сохраняем в базу
        database.habitDao().insertHabit(habit)
    }
}