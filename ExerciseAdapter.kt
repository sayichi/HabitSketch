package com.habitsketch.ui.adapters

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.habitsketch.databinding.ItemExerciseBinding
import com.habitsketch.ui.habits.Exercise

class ExerciseAdapter(
    private val onExerciseClick: (Exercise) -> Unit,
    private val onExerciseComplete: (Exercise) -> Unit,
    private val onDeleteClick: (Exercise) -> Unit
) : ListAdapter<Exercise, ExerciseAdapter.ExerciseViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val binding = ItemExerciseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ExerciseViewHolder(binding, onExerciseClick, onExerciseComplete, onDeleteClick)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ExerciseViewHolder(
        private val binding: ItemExerciseBinding,
        private val onExerciseClick: (Exercise) -> Unit,
        private val onExerciseComplete: (Exercise) -> Unit,
        private val onDeleteClick: (Exercise) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(exercise: Exercise) {
            binding.exerciseName.text = exercise.name
            binding.exerciseReps.text = "${exercise.reps} повторений"
            binding.completeCheckbox.isChecked = exercise.isCompleted

            // Иконка в зависимости от типа упражнения
            val icon = when {
                exercise.name.contains("приседан", ignoreCase = true) -> "🦵"
                exercise.name.contains("отжиман", ignoreCase = true) -> "💪"
                exercise.name.contains("планка", ignoreCase = true) -> "🧘"
                exercise.name.contains("прыжк", ignoreCase = true) -> "🤸"
                exercise.name.contains("выпад", ignoreCase = true) -> "🦿"
                exercise.name.contains("растяжк", ignoreCase = true) -> "🧘‍♀️"
                exercise.name.contains("бег", ignoreCase = true) -> "🏃"
                exercise.name.contains("йога", ignoreCase = true) -> "🧘"
                else -> "💪"
            }
            binding.exerciseIcon?.text = icon

            // Зачеркивание для выполненных
            if (exercise.isCompleted) {
                binding.exerciseName.paintFlags =
                    binding.exerciseName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.exerciseReps.paintFlags =
                    binding.exerciseReps.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.root.alpha = 0.6f
            } else {
                binding.exerciseName.paintFlags =
                    binding.exerciseName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.exerciseReps.paintFlags =
                    binding.exerciseReps.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.root.alpha = 1.0f
            }

            // Клик на карточку
            binding.root.setOnClickListener {
                onExerciseClick(exercise)
            }

            // Клик на чекбокс
            binding.completeCheckbox.setOnClickListener {
                if (!exercise.isCompleted) {
                    onExerciseComplete(exercise)
                }
            }

            // Кнопка удаления
            binding.deleteButton?.setOnClickListener {
                onDeleteClick(exercise)
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<Exercise>() {
        override fun areItemsTheSame(oldItem: Exercise, newItem: Exercise): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Exercise, newItem: Exercise): Boolean {
            return oldItem == newItem
        }
    }
}