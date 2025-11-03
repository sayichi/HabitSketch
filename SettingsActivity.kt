package com.habitsketch.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.habitsketch.databinding.ActivitySettingsBinding
import com.habitsketch.data.AppDatabase
import com.habitsketch.util.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    @Inject
    lateinit var preferenceManager: PreferenceManager

    @Inject
    lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        loadSettings()
    }

    private fun setupUI() {
        setupBackButton()
        setupNotificationSettings()
        setupTipsSettings()
        setupThemeSettings()
        setupDataManagement()
        setupAbout()
    }

    private fun setupBackButton() {
        binding.backButton?.setOnClickListener {
            finish()
        }
    }

    private fun setupNotificationSettings() {
        // Переключатель уведомлений
        binding.switchNotifications?.isChecked = preferenceManager.areNotificationsEnabled()
        binding.switchNotifications?.setOnCheckedChangeListener { _, isChecked ->
            preferenceManager.setNotificationsEnabled(isChecked)
            if (isChecked) {
                Toast.makeText(this, "Уведомления включены", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Уведомления отключены", Toast.LENGTH_SHORT).show()
            }
        }

        // Режим "Не беспокоить"
        binding.quietHoursLayout?.setOnClickListener {
            showQuietHoursDialog()
        }

        updateQuietHoursDisplay()
    }

    private fun setupTipsSettings() {
        binding.switchTips?.isChecked = preferenceManager.areTipsEnabled()
        binding.switchTips?.setOnCheckedChangeListener { _, isChecked ->
            preferenceManager.setTipsEnabled(isChecked)
        }
    }

    private fun setupThemeSettings() {
        binding.switchDarkMode?.isChecked = preferenceManager.isDarkModeEnabled()
        binding.switchDarkMode?.setOnCheckedChangeListener { _, isChecked ->
            preferenceManager.setDarkModeEnabled(isChecked)
            showThemeChangeDialog()
        }
    }

    private fun setupDataManagement() {
        // Экспорт данных
        binding.btnExportData?.setOnClickListener {
            exportData()
        }

        // Сброс данных
        binding.btnResetData?.setOnClickListener {
            showResetDataDialog()
        }

        // Резервное копирование
        binding.btnBackup?.setOnClickListener {
            createBackup()
        }
    }

    private fun setupAbout() {
        binding.appVersionText?.text = "Версия ${getAppVersion()}"

        binding.aboutLayout?.setOnClickListener {
            showAboutDialog()
        }
    }

    private fun loadSettings() {
        // Загружаем текущие настройки
        binding.switchNotifications?.isChecked = preferenceManager.areNotificationsEnabled()
        binding.switchTips?.isChecked = preferenceManager.areTipsEnabled()
        binding.switchDarkMode?.isChecked = preferenceManager.isDarkModeEnabled()
        updateQuietHoursDisplay()
    }

    private fun showQuietHoursDialog() {
        val startTime = preferenceManager.getQuietHoursStart()
        val endTime = preferenceManager.getQuietHoursEnd()

        AlertDialog.Builder(this)
            .setTitle("Не беспокоить")
            .setMessage("Текущие часы тишины:\n$startTime - $endTime")
            .setPositiveButton("Изменить") { _, _ ->
                showTimeRangePicker()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showTimeRangePicker() {
        // Диалог для выбора начала
        android.app.TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                val startTime = String.format("%02d:%02d", hourOfDay, minute)

                // Затем диалог для выбора конца
                android.app.TimePickerDialog(
                    this,
                    { _, hourOfDay2, minute2 ->
                        val endTime = String.format("%02d:%02d", hourOfDay2, minute2)

                        preferenceManager.setQuietHoursStart(startTime)
                        preferenceManager.setQuietHoursEnd(endTime)
                        updateQuietHoursDisplay()
                        Toast.makeText(this, "Часы тишины обновлены", Toast.LENGTH_SHORT).show()
                    },
                    8, 0, true
                ).apply {
                    setTitle("Время окончания")
                    show()
                }
            },
            22, 0, true
        ).apply {
            setTitle("Время начала")
            show()
        }
    }

    private fun updateQuietHoursDisplay() {
        val start = preferenceManager.getQuietHoursStart()
        val end = preferenceManager.getQuietHoursEnd()
        binding.quietHoursText?.text = "$start - $end"
    }

    private fun showThemeChangeDialog() {
        AlertDialog.Builder(this)
            .setTitle("Перезапуск приложения")
            .setMessage("Для применения темы требуется перезапуск приложения")
            .setPositiveButton("Перезапустить") { _, _ ->
                restartApp()
            }
            .setNegativeButton("Позже", null)
            .show()
    }

    private fun exportData() {
        lifecycleScope.launch {
            try {
                val exportFile = createExportFile()

                withContext(Dispatchers.IO) {
                    // Экспортируем базу данных
                    val dbFile = getDatabasePath("habitsketch_database")
                    dbFile.copyTo(exportFile, overwrite = true)
                }

                Toast.makeText(
                    this@SettingsActivity,
                    "Данные экспортированы: ${exportFile.name}",
                    Toast.LENGTH_LONG
                ).show()

                // Показываем диалог с путем к файлу
                showExportSuccessDialog(exportFile)

            } catch (e: Exception) {
                Toast.makeText(
                    this@SettingsActivity,
                    "Ошибка экспорта: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun createExportFile(): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "habitsketch_backup_$timestamp.db"
        val exportDir = File(getExternalFilesDir(null), "exports")
        exportDir.mkdirs()
        return File(exportDir, fileName)
    }

    private fun showExportSuccessDialog(file: File) {
        AlertDialog.Builder(this)
            .setTitle("Экспорт завершен")
            .setMessage("Данные сохранены:\n${file.absolutePath}\n\nРазмер: ${file.length() / 1024} KB")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun createBackup() {
        lifecycleScope.launch {
            try {
                val backupFile = createBackupFile()

                withContext(Dispatchers.IO) {
                    val dbFile = getDatabasePath("habitsketch_database")
                    dbFile.copyTo(backupFile, overwrite = true)
                }

                Toast.makeText(
                    this@SettingsActivity,
                    "Резервная копия создана",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this@SettingsActivity,
                    "Ошибка создания копии: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun createBackupFile(): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "backup_$timestamp.db"
        val backupDir = File(getExternalFilesDir(null), "backups")
        backupDir.mkdirs()
        return File(backupDir, fileName)
    }

    private fun showResetDataDialog() {
        AlertDialog.Builder(this)
            .setTitle("⚠️ Сброс всех данных")
            .setMessage("Это действие удалит:\n\n• Все привычки\n• Весь прогресс\n• Все настройки\n\nДействие нельзя отменить!")
            .setPositiveButton("Удалить всё") { _, _ ->
                showConfirmResetDialog()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showConfirmResetDialog() {
        AlertDialog.Builder(this)
            .setTitle("Подтвердите сброс")
            .setMessage("Вы уверены? Все данные будут безвозвратно удалены.")
            .setPositiveButton("Да, удалить") { _, _ ->
                resetAllData()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun resetAllData() {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    // Очищаем базу данных
                    database.clearAllTables()

                    // Очищаем настройки
                    preferenceManager.clearAllData()
                }

                Toast.makeText(
                    this@SettingsActivity,
                    "Все данные удалены",
                    Toast.LENGTH_SHORT
                ).show()

                // Перезапускаем приложение
                restartApp()

            } catch (e: Exception) {
                Toast.makeText(
                    this@SettingsActivity,
                    "Ошибка сброса: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("О приложении")
            .setMessage("""
                HabitSketch
                Версия: ${getAppVersion()}
                
                Приложение для трекинга привычек
                с уникальным скетчно-стилем.
                
                © 2025 HabitSketch
            """.trimIndent())
            .setPositiveButton("OK", null)
            .show()
    }

    private fun getAppVersion(): String {
        return try {
            val packageInfo = packageManager.getPackageInfo(packageName, 0)
            packageInfo.versionName ?: "1.0"
        } catch (e: Exception) {
            "1.0"
        }
    }

    private fun restartApp() {
        val intent = Intent(this, SplashActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}