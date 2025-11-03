package com.habitsketch.ui.adapters

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.habitsketch.databinding.ItemSelfCareTaskBinding
import com.habitsketch.ui.habits.SelfCareTask

class SelfCareTaskAdapter(
    private val onTaskClick: (SelfCareTask) -> Unit,
    private val onTaskLongClick: (SelfCareTask) -> Unit,
    private val onDeleteClick: (SelfCareTask) -> Unit
) : ListAdapter<SelfCareTask, SelfCareTaskAdapter.TaskViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemSelfCareTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding, onTaskClick, onTaskLongClick, onDeleteClick)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TaskViewHolder(
        private val binding: ItemSelfCareTaskBinding,
        private val onTaskClick: (SelfCareTask) -> Unit,
        private val onTaskLongClick: (SelfCareTask) -> Unit,
        private val onDeleteClick: (SelfCareTask) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: SelfCareTask) {
            binding.taskCheckbox.text = task.title
            binding.taskCheckbox.isChecked = task.isCompleted

            // Зачеркивание для выполненных задач
            if (task.isCompleted) {
                binding.taskCheckbox.paintFlags =
                    binding.taskCheckbox.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                binding.taskCheckbox.paintFlags =
                    binding.taskCheckbox.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            // Клик на чекбокс
            binding.taskCheckbox.setOnClickListener {
                onTaskClick(task)
            }

            // Долгое нажатие для редактирования
            binding.root.setOnLongClickListener {
                onTaskLongClick(task)
                true
            }

            // Кнопка удаления
            binding.deleteButton?.setOnClickListener {
                onDeleteClick(task)
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<SelfCareTask>() {
        override fun areItemsTheSame(oldItem: SelfCareTask, newItem: SelfCareTask): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: SelfCareTask, newItem: SelfCareTask): Boolean {
            return oldItem == newItem
        }
    }
}