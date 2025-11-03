package com.habitsketch.ui.adapters

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.habitsketch.databinding.ItemCleaningTaskBinding
import com.habitsketch.ui.habits.CleaningTaskItem

class CleaningTaskAdapter(
    private val onTaskCheck: (CleaningTaskItem) -> Unit,
    private val onPostponeClick: (CleaningTaskItem) -> Unit,
    private val onEditClick: (CleaningTaskItem) -> Unit,
    private val onDeleteClick: (CleaningTaskItem) -> Unit
) : ListAdapter<CleaningTaskItem, CleaningTaskAdapter.TaskViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemCleaningTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding, onTaskCheck, onPostponeClick, onEditClick, onDeleteClick)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TaskViewHolder(
        private val binding: ItemCleaningTaskBinding,
        private val onTaskCheck: (CleaningTaskItem) -> Unit,
        private val onPostponeClick: (CleaningTaskItem) -> Unit,
        private val onEditClick: (CleaningTaskItem) -> Unit,
        private val onDeleteClick: (CleaningTaskItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: CleaningTaskItem) {
            binding.taskName.text = task.name
            binding.taskCheckbox.isChecked = task.isCompleted

            // Иконка в зависимости от типа задачи
            val icon = when {
                task.name.contains("пыль", ignoreCase = true) -> "🧹"
                task.name.contains("мыть", ignoreCase = true) -> "💧"
                task.name.contains("пылесос", ignoreCase = true) -> "🧹"
                task.name.contains("окна", ignoreCase = true) -> "🪟"
                task.name.contains("полы", ignoreCase = true) -> "🧹"
                task.name.contains("ванн", ignoreCase = true) -> "🚿"
                task.name.contains("кухн", ignoreCase = true) -> "🍽️"
                task.name.contains("белье", ignoreCase = true) -> "👕"
                else -> "🧹"
            }
            binding.taskIcon?.text = icon

            // Расписание
            val scheduleText = when (task.scheduleType) {
                "DAILY" -> "Ежедневно"
                "WEEKLY" -> "Еженедельно"
                "MONTHLY" -> "Ежемесячно"
                else -> task.daysOfWeek.joinToString(", ")
            }
            binding.scheduleText?.text = scheduleText

            // Зачеркивание для выполненных
            if (task.isCompleted) {
                binding.taskName.paintFlags =
                    binding.taskName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.root.alpha = 0.6f
                binding.btnPostpone?.isEnabled = false
            } else {
                binding.taskName.paintFlags =
                    binding.taskName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.root.alpha = 1.0f
                binding.btnPostpone?.isEnabled = task.canPostpone
            }

            // Клик на чекбокс
            binding.taskCheckbox.setOnClickListener {
                onTaskCheck(task)
            }

            // Кнопка "Перенести на завтра"
            binding.btnPostpone?.setOnClickListener {
                if (task.canPostpone) {
                    onPostponeClick(task)
                }
            }

            // Долгое нажатие для редактирования
            binding.root.setOnLongClickListener {
                onEditClick(task)
                true
            }

            // Кнопка удаления
            binding.btnDelete?.setOnClickListener {
                onDeleteClick(task)
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<CleaningTaskItem>() {
        override fun areItemsTheSame(oldItem: CleaningTaskItem, newItem: CleaningTaskItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: CleaningTaskItem, newItem: CleaningTaskItem): Boolean {
            return oldItem == newItem
        }
    }
}