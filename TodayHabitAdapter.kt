package com.habitsketch.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.habitsketch.data.Habit
import com.habitsketch.databinding.ItemTodayHabitBinding

class TodayHabitAdapter(
    private val onHabitClick: (Habit) -> Unit,
    private val onHabitCheck: (Habit, Boolean) -> Unit
) : ListAdapter<Habit, TodayHabitAdapter.ViewHolder>(HabitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTodayHabitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemTodayHabitBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(habit: Habit) {
            binding.apply {
                // ИСПРАВЛЕНИЕ: Используем emoji из категории привычки
                habitEmoji.text = habit.category.getEmoji()
                habitName.text = habit.name

                // ИСПРАВЛЕНИЕ: Используем currentValue и targetValue напрямую
                val progress = habit.currentValue.toInt()
                val target = habit.targetValue.toInt()
                habitCounter.text = "$progress/$target"

                // ИСПРАВЛЕНИЕ: Добавляем обработчик для checkbox
                habitCheckbox.isChecked = habit.currentValue >= habit.targetValue
                habitCheckbox.setOnCheckedChangeListener { _, isChecked ->
                    onHabitCheck(habit, isChecked)
                }

                root.setOnClickListener {
                    onHabitClick(habit)
                }
            }
        }
    }

    private class HabitDiffCallback : DiffUtil.ItemCallback<Habit>() {
        override fun areItemsTheSame(oldItem: Habit, newItem: Habit): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Habit, newItem: Habit): Boolean {
            return oldItem == newItem
        }
    }
}