package com.habitsketch.ui.habits

import android.animation.ObjectAnimator
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.habitsketch.R
import com.habitsketch.databinding.ActivityPiggyBankBinding
import com.habitsketch.ui.viewmodels.PiggyBankViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PiggyBankActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPiggyBankBinding
    private val viewModel: PiggyBankViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPiggyBankBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        viewModel.loadPiggyBank()
    }

    private fun setupUI() {
        setupBackButton()
        setupDepositButtons()
        setupGoalButton()
        setupProgressCircle()
    }

    private fun setupBackButton() {
        binding.backButton?.setOnClickListener {
            finish()
        }
    }

    private fun setupDepositButtons() {
        binding.btn100.setOnClickListener { deposit(100f) }
        binding.btn500.setOnClickListener { deposit(500f) }
        binding.btn1000.setOnClickListener { deposit(1000f) }
        binding.btnCustom.setOnClickListener { showCustomDepositDialog() }

        binding.withdrawButton.setOnClickListener { showWithdrawDialog() }
    }

    private fun setupGoalButton() {
        binding.changeGoalButton.setOnClickListener {
            showChangeGoalDialog()
        }
    }

    private fun setupProgressCircle() {
        binding.progressCircle.setProgress(0f, false)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.currentAmount.collect { amount ->
                updateAmountDisplay(amount)
            }
        }

        lifecycleScope.launch {
            viewModel.goalAmount.collect { goal ->
                updateGoalDisplay(goal)
            }
        }

        lifecycleScope.launch {
            viewModel.progress.collect { progress ->
                updateProgress(progress)
                updatePiggyBankImage(progress)
            }
        }
    }

    private fun deposit(amount: Float) {
        lifecycleScope.launch {
            viewModel.deposit(amount)
            showDepositAnimation(amount)
            performHapticFeedback()

            // Проверка достижения цели
            if (viewModel.progress.value >= 100f) {
                showGoalReachedDialog()
            }
        }
    }

    private fun showCustomDepositDialog() {
        val editText = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Введите сумму"
        }

        AlertDialog.Builder(this)
            .setTitle("Внести деньги")
            .setView(editText)
            .setPositiveButton("Внести") { _, _ ->
                val amount = editText.text.toString().toFloatOrNull()
                if (amount != null && amount > 0) {
                    deposit(amount)
                } else {
                    showError("Введите корректную сумму")
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showWithdrawDialog() {
        val currentAmount = viewModel.currentAmount.value

        val editText = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Доступно: ${String.format("%.2f", currentAmount)} ₽"
        }

        AlertDialog.Builder(this)
            .setTitle("Снять деньги")
            .setView(editText)
            .setPositiveButton("Снять") { _, _ ->
                val amount = editText.text.toString().toFloatOrNull()
                if (amount != null && amount > 0 && amount <= currentAmount) {
                    lifecycleScope.launch {
                        viewModel.withdraw(amount)
                        showSuccess("Снято ${String.format("%.2f", amount)} ₽")
                        performHapticFeedback()
                    }
                } else {
                    showError("Некорректная сумма или недостаточно средств")
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showChangeGoalDialog() {
        val editText = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Текущая цель: ${String.format("%.2f", viewModel.goalAmount.value)} ₽"
            setText(viewModel.goalAmount.value.toString())
        }

        AlertDialog.Builder(this)
            .setTitle("Изменить цель")
            .setView(editText)
            .setPositiveButton("Сохранить") { _, _ ->
                val newGoal = editText.text.toString().toFloatOrNull()
                if (newGoal != null && newGoal > 0) {
                    lifecycleScope.launch {
                        viewModel.updateGoal(newGoal)
                        showSuccess("Цель обновлена!")
                    }
                } else {
                    showError("Введите корректную сумму")
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun updateAmountDisplay(amount: Float) {
        binding.currentAmountText.text = String.format("%.2f ₽", amount)
    }

    private fun updateGoalDisplay(goal: Float) {
        binding.goalAmountText.text = String.format("Цель: %.2f ₽", goal)
    }

    private fun updateProgress(progress: Float) {
        binding.progressCircle.setProgress(progress, true)
        binding.progressPercentText.text = String.format("%.0f%%", progress)
    }

    private fun updatePiggyBankImage(progress: Float) {
        // Меняем изображение копилки в зависимости от прогресса
        val imageRes = when {
            progress >= 100f -> R.drawable.piggy_bank_full_broken // Разбитая копилка
            progress >= 75f -> R.drawable.piggy_bank_75
            progress >= 50f -> R.drawable.piggy_bank_50
            progress >= 25f -> R.drawable.piggy_bank_25
            else -> R.drawable.piggy_bank_empty
        }

        binding.piggyBankImage.setImageResource(imageRes)
    }

    private fun showDepositAnimation(amount: Float) {
        // Анимация монетки падающей в копилку
        val coinView = binding.coinAnimation
        coinView.visibility = View.VISIBLE
        coinView.alpha = 1f
        coinView.translationY = 0f

        ObjectAnimator.ofFloat(coinView, "translationY", 0f, 300f).apply {
            duration = 500
            start()
        }

        ObjectAnimator.ofFloat(coinView, "alpha", 1f, 0f).apply {
            duration = 500
            startDelay = 300
            start()
        }

        // Текст с суммой
        binding.depositAmountText.text = "+${String.format("%.2f", amount)} ₽"
        binding.depositAmountText.visibility = View.VISIBLE
        binding.depositAmountText.alpha = 1f

        ObjectAnimator.ofFloat(binding.depositAmountText, "alpha", 1f, 0f).apply {
            duration = 1000
            startDelay = 500
            start()
        }
    }

    private fun showGoalReachedDialog() {
        // Анимация "разбивания" копилки
        val breakAnimation = ObjectAnimator.ofFloat(binding.piggyBankImage, "rotation", 0f, 360f).apply {
            duration = 1000
            repeatCount = 2
        }
        breakAnimation.start()

        AlertDialog.Builder(this)
            .setTitle("🎉 Поздравляем!")
            .setMessage("Вы достигли своей цели!\n\nНакоплено: ${String.format("%.2f", viewModel.currentAmount.value)} ₽")
            .setPositiveButton("Супер!") { dialog, _ ->
                dialog.dismiss()
            }
            .setNeutralButton("Установить новую цель") { _, _ ->
                showChangeGoalDialog()
            }
            .show()

        performHapticFeedback()
    }

    private fun showSuccess(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun showError(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun performHapticFeedback() {
        binding.root.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
    }
}