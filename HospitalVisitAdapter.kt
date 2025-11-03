package com.habitsketch.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.habitsketch.databinding.ItemHospitalVisitBinding
import com.habitsketch.ui.viewmodels.HospitalHabitViewModel
import java.time.format.DateTimeFormatter
import java.util.*

class HospitalVisitAdapter(
    private val onVisitComplete: (HospitalHabitViewModel.VisitItem) -> Unit,
    private val onAddToCalendar: (HospitalHabitViewModel.VisitItem) -> Unit,
    private val onVisitEdit: (HospitalHabitViewModel.VisitItem) -> Unit,
    private val onVisitDelete: (HospitalHabitViewModel.VisitItem) -> Unit
) : ListAdapter<HospitalHabitViewModel.VisitItem, HospitalVisitAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHospitalVisitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding, onVisitComplete, onAddToCalendar, onVisitEdit, onVisitDelete)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(
        private val binding: ItemHospitalVisitBinding,
        private val onVisitComplete: (HospitalHabitViewModel.VisitItem) -> Unit,
        private val onAddToCalendar: (HospitalHabitViewModel.VisitItem) -> Unit,
        private val onVisitEdit: (HospitalHabitViewModel.VisitItem) -> Unit,
        private val onVisitDelete: (HospitalHabitViewModel.VisitItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM, HH:mm", Locale("ru"))

        fun bind(visit: HospitalHabitViewModel.VisitItem) {
            binding.doctorNameText.text = visit.doctorName
            binding.specializationText.text = visit.specialization
            binding.visitDateText.text = visit.visitDateTime.format(dateFormatter)
            binding.addressText.text = visit.address

            if (visit.notes.isNotEmpty()) {
                binding.notesText.text = visit.notes
                binding.notesText.visibility = View.VISIBLE
            } else {
                binding.notesText.visibility = View.GONE
            }

            binding.completeButton.isEnabled = !visit.isCompleted
            binding.completeButton.alpha = if (visit.isCompleted) 0.5f else 1f

            if (visit.isCompleted) {
                binding.statusText.text = "✓ Завершено"
                binding.statusText.setTextColor(binding.root.context.getColor(android.R.color.holo_green_dark))
            } else {
                binding.statusText.text = "Запланировано"
                binding.statusText.setTextColor(binding.root.context.getColor(android.R.color.darker_gray))
            }

            binding.completeButton.setOnClickListener {
                onVisitComplete(visit)
            }

            binding.calendarButton.setOnClickListener {
                onAddToCalendar(visit)
            }

            binding.editButton.setOnClickListener {
                onVisitEdit(visit)
            }

            binding.deleteButton.setOnClickListener {
                onVisitDelete(visit)
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<HospitalHabitViewModel.VisitItem>() {
        override fun areItemsTheSame(
            oldItem: HospitalHabitViewModel.VisitItem,
            newItem: HospitalHabitViewModel.VisitItem
        ): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: HospitalHabitViewModel.VisitItem,
            newItem: HospitalHabitViewModel.VisitItem
        ): Boolean = oldItem == newItem
    }
}