package com.habitsketch.ui.habits

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.habitsketch.R
import com.habitsketch.data.HospitalVisit
import com.habitsketch.databinding.ActivityHospitalHabitBinding
import com.habitsketch.databinding.DialogAddHospitalVisitBinding
import com.habitsketch.ui.viewmodels.HospitalHabitViewModel
import com.habitsketch.util.AnimationHelper
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.*
import androidx.activity.viewModels
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.core.net.toUri

@AndroidEntryPoint
class HospitalHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHospitalHabitBinding
    private val viewModel: HospitalHabitViewModel by viewModels()
    private lateinit var adapter: HospitalVisitAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHospitalHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        loadHabitData()
    }

    private fun setupUI() {
        setupToolbar()
        setupRecyclerView()
        setupProgressCircle()
        setupAddVisitButton()
        setupCalendarIntegration()
        setupFilterButtons()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Визиты в больницу"
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        adapter = HospitalVisitAdapter(
            onVisitComplete = { visitId ->
                completeVisit(visitId)
            },
            onVisitClick = { visit ->
                showVisitDetails(visit)
            },
            onAddToCalendar = { visit ->
                addVisitToCalendar(visit)
            }
        )
        binding.visitsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.visitsRecyclerView.adapter = adapter
    }

    private fun setupProgressCircle() {
        binding.progressCircle.setProgress(0f, false)
    }

    private fun setupAddVisitButton() {
        binding.addVisitButton.setOnClickListener {
            showAddVisitDialog()
        }
    }

    private fun setupCalendarIntegration() {
        binding.addToCalendarButton.setOnClickListener {
            addAllVisitsToCalendar()
        }
    }

    private fun setupFilterButtons() {
        binding.filterAll.setOnClickListener {
            updateFilter(VisitFilter.ALL)
        }
        binding.filterUpcoming.setOnClickListener {
            updateFilter(VisitFilter.UPCOMING)
        }
        binding.filterCompleted.setOnClickListener {
            updateFilter(VisitFilter.COMPLETED)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.visits.collectLatest { visits ->
                adapter.submitList(visits)
                updateStats(visits)
                updateEmptyState(visits)
            }
        }

        lifecycleScope.launch {
            viewModel.progress.collectLatest { progress ->
                binding.progressCircle.setProgress(progress, true)
                binding.progressText.text = "${progress.toInt()}%"
            }
        }
    }

    private fun loadHabitData() {
        val habitId = intent.getStringExtra("habit_id")
        if (habitId != null) {
            viewModel.loadHabit(habitId)
        } else {
            showError("Ошибка загрузки привычки")
        }
    }

    private fun completeVisit(visitId: String) {
        viewModel.completeVisit(visitId)
        AnimationHelper.celebrateCompletion(binding.progressCircle)
    }

    private fun showAddVisitDialog() {
        val dialogBinding = DialogAddHospitalVisitBinding.inflate(layoutInflater)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Добавить визит к врачу")
            .setView(dialogBinding.root)
            .setPositiveButton("Добавить") { dialog, _ ->
                val doctorName = dialogBinding.doctorNameEditText.text.toString()
                val specialization = dialogBinding.specializationEditText.text.toString()
                val address = dialogBinding.addressEditText.text.toString()
                val notes = dialogBinding.notesEditText.text.toString()

                if (doctorName.isNotBlank() && specialization.isNotBlank() && address.isNotBlank()) {
                    val visit = HospitalVisit(
                        habitId = intent.getStringExtra("habit_id") ?: "",
                        doctorName = doctorName,
                        specialization = specialization,
                        visitDate = System.currentTimeMillis() + 24 * 60 * 60 * 1000,
                        address = address,
                        notes = if (notes.isNotBlank()) notes else null
                    )
                    viewModel.createVisit(visit)
                } else {
                    showError("Заполните все обязательные поля")
                }
                dialog.dismiss()
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun showVisitDetails(visit: HospitalVisit) {
        val dateFormat = SimpleDateFormat("dd MMMM yyyy 'в' HH:mm", Locale.getDefault())
        val visitDate = dateFormat.format(Date(visit.visitDate))

        MaterialAlertDialogBuilder(this)
            .setTitle("${visit.doctorName} - ${visit.specialization}")
            .setMessage(
                """
                Дата: $visitDate
                Адрес: ${visit.address}
                ${visit.notes?.let { "Заметки: $it" } ?: ""}
                Статус: ${if (visit.isCompleted) "✅ Завершено" else "⏳ Ожидается"}
                """.trimIndent()
            )
            .setPositiveButton("OK", null)
            .setNeutralButton("Добавить в календарь") { _, _ ->
                addVisitToCalendar(visit)
            }
            .show()
    }

    private fun addVisitToCalendar(visit: HospitalVisit) {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = "content://com.android.calendar/events".toUri()
            putExtra(Intent.EXTRA_TITLE, "Визит к ${visit.doctorName}")
            // ИСПРАВЛЕНО: используем строковый литерал вместо константы
            putExtra("description", "Специализация: ${visit.specialization}\nАдрес: ${visit.address}")
            putExtra("beginTime", visit.visitDate)
            putExtra("endTime", visit.visitDate + 60 * 60 * 1000)
            putExtra("eventLocation", visit.address)
        }

        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            showError("Приложение календаря не найдено")
        }
    }

    private fun addAllVisitsToCalendar() {
        val visits = viewModel.visits.value ?: emptyList()
        val upcomingVisits = visits.filter { !it.isCompleted && it.visitDate > System.currentTimeMillis() }

        if (upcomingVisits.isEmpty()) {
            showError("Нет предстоящих визитов для добавления в календарь")
            return
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Добавить в календарь")
            .setMessage("Добавить все ${upcomingVisits.size} предстоящих визитов в календарь?")
            .setPositiveButton("Добавить") { _, _ ->
                upcomingVisits.forEach { visit ->
                    addVisitToCalendar(visit)
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun updateStats(visits: List<HospitalVisit>) {
        val total = visits.size
        val completed = visits.count { it.isCompleted }
        val upcoming = visits.count { !it.isCompleted && it.visitDate > System.currentTimeMillis() }

        binding.statsText.text = "Всего: $total • Завершено: $completed • Ожидается: $upcoming"
    }

    private fun updateEmptyState(visits: List<HospitalVisit>) {
        binding.emptyState.isVisible = visits.isEmpty()
        binding.contentLayout.isVisible = visits.isNotEmpty()

        if (visits.isEmpty()) {
            binding.emptyStateTitle.text = "Нет запланированных визитов"
            binding.emptyStateMessage.text = "Добавьте ваш первый визит к врачу для отслеживания"
        }
    }

    private fun updateFilter(filter: VisitFilter) {
        binding.filterAll.isSelected = filter == VisitFilter.ALL
        binding.filterUpcoming.isSelected = filter == VisitFilter.UPCOMING
        binding.filterCompleted.isSelected = filter == VisitFilter.COMPLETED
    }

    private fun showError(message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Ошибка")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadHabitData()
    }
}

// Адаптер для списка визитов
class HospitalVisitAdapter(
    private val onVisitComplete: (String) -> Unit,
    private val onVisitClick: (HospitalVisit) -> Unit,
    private val onAddToCalendar: (HospitalVisit) -> Unit
) : ListAdapter<HospitalVisit, HospitalVisitAdapter.VisitViewHolder>(VisitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VisitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hospital_visit, parent, false)
        return VisitViewHolder(view, onVisitComplete, onVisitClick, onAddToCalendar)
    }

    override fun onBindViewHolder(holder: VisitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class VisitViewHolder(
        itemView: View,
        private val onVisitComplete: (String) -> Unit,
        private val onVisitClick: (HospitalVisit) -> Unit,
        private val onAddToCalendar: (HospitalVisit) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val doctorName: TextView = itemView.findViewById(R.id.doctorName)
        private val specialization: TextView = itemView.findViewById(R.id.specialization)
        private val visitDate: TextView = itemView.findViewById(R.id.visitDate)
        private val address: TextView = itemView.findViewById(R.id.address)
        private val completeButton: Button = itemView.findViewById(R.id.completeButton)
        private val calendarButton: Button = itemView.findViewById(R.id.calendarButton)

        fun bind(visit: HospitalVisit) {
            doctorName.text = visit.doctorName
            specialization.text = visit.specialization
            address.text = visit.address

            val dateFormat = SimpleDateFormat("dd MMMM yyyy 'в' HH:mm", Locale.getDefault())
            visitDate.text = dateFormat.format(Date(visit.visitDate))

            if (visit.isCompleted) {
                completeButton.text = "✅ Завершено"
                completeButton.isEnabled = false
                completeButton.setBackgroundColor(
                    ContextCompat.getColor(itemView.context, R.color.success_green)
                )
            } else {
                completeButton.text = "Завершить"
                completeButton.isEnabled = true
                completeButton.setBackgroundColor(
                    ContextCompat.getColor(itemView.context, R.color.primary)
                )
                completeButton.setOnClickListener {
                    onVisitComplete(visit.id)
                }
            }

            calendarButton.setOnClickListener {
                onAddToCalendar(visit)
            }

            itemView.setOnClickListener {
                onVisitClick(visit)
            }
        }
    }

    class VisitDiffCallback : DiffUtil.ItemCallback<HospitalVisit>() {
        override fun areItemsTheSame(oldItem: HospitalVisit, newItem: HospitalVisit): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: HospitalVisit, newItem: HospitalVisit): Boolean {
            return oldItem == newItem
        }
    }
}

enum class VisitFilter {
    ALL, UPCOMING, COMPLETED
}