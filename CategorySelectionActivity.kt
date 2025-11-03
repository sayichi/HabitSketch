package com.habitsketch.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.habitsketch.data.HabitCategory
import com.habitsketch.databinding.ActivityCategorySelectionBinding
import com.habitsketch.ui.adapters.CategoryCardAdapter

class CategorySelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategorySelectionBinding

    private val categories = listOf(
        CategoryCard(
            HabitCategory.WATER,
            "💧",
            "Вода",
            "Следите за водным балансом"
        ),
        CategoryCard(
            HabitCategory.SELF_CARE,
            "✨",
            "Уход за собой",
            "Утренние и вечерние ритуалы"
        ),
        CategoryCard(
            HabitCategory.MEDICATION,
            "💊",
            "Лекарства",
            "Не пропускайте приём лекарств"
        ),
        CategoryCard(
            HabitCategory.ACTIVITY,
            "🏃",
            "Активность",
            "Тренировки и упражнения"
        ),
        CategoryCard(
            HabitCategory.HOSPITAL,
            "🏥",
            "Больница",
            "Записи к врачам"
        ),
        CategoryCard(
            HabitCategory.CLEANING,
            "🧹",
            "Уборка",
            "Поддерживайте чистоту"
        ),
        CategoryCard(
            HabitCategory.SLEEP,
            "😴",
            "Здоровый сон",
            "Высыпайтесь каждый день"
        ),
        CategoryCard(
            HabitCategory.MENTAL_HEALTH,
            "🧠",
            "Ментальное здоровье",
            "Практики осознанности"
        ),
        CategoryCard(
            HabitCategory.FINANCES,
            "💰",
            "Финансы",
            "Контролируйте расходы"
        ),
        CategoryCard(
            HabitCategory.PIGGY_BANK,
            "🐖",
            "Копилка",
            "Откладывайте на мечту"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategorySelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        val adapter = CategoryCardAdapter(
            categories = categories,
            onCategoryClick = { category ->
                openCategory(category.habitCategory)
            }
        )

        binding.categoriesRecyclerView.adapter = adapter
        binding.categoriesRecyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun openCategory(category: HabitCategory) {
        val intent = when (category) {
            HabitCategory.WATER -> Intent(this, WaterHabitActivity::class.java)
            HabitCategory.SELF_CARE -> Intent(this, SelfCareActivity::class.java)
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
        finish()
    }
}

data class CategoryCard(
    val habitCategory: HabitCategory,
    val emoji: String,
    val title: String,
    val description: String
)