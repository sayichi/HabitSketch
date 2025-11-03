package com.habitsketch.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.habitsketch.R
import com.habitsketch.data.MentalPractice

class MentalPracticeAdapter(
    private val onPracticeComplete: (String) -> Unit
) : ListAdapter<MentalPractice, MentalPracticeAdapter.PracticeViewHolder>(PracticeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PracticeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mental_practice, parent, false)
        return PracticeViewHolder(view, onPracticeComplete)
    }

    override fun onBindViewHolder(holder: PracticeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class PracticeViewHolder(
        itemView: View,
        private val onPracticeComplete: (String) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val nameTextView: TextView = itemView.findViewById(R.id.practiceName)
        private val durationTextView: TextView = itemView.findViewById(R.id.practiceDuration)
        private val completeButton: Button = itemView.findViewById(R.id.completeButton)

        fun bind(practice: MentalPractice) {
            // ИСПРАВЛЕНИЕ: Преобразуем practiceType в читаемое название
            nameTextView.text = getPracticeTypeDisplayName(practice.practiceType)
            durationTextView.text = "${practice.durationMinutes} мин"

            if (practice.isCompleted) {
                completeButton.text = "✅ Выполнено"
                completeButton.isEnabled = false
                completeButton.setBackgroundColor(
                    ContextCompat.getColor(itemView.context, R.color.success_green)
                )
            } else {
                completeButton.text = "Выполнить"
                completeButton.isEnabled = true
                completeButton.setBackgroundColor(
                    ContextCompat.getColor(itemView.context, R.color.primary)
                )

                completeButton.setOnClickListener {
                    onPracticeComplete(practice.id)
                }
            }
        }

        private fun getPracticeTypeDisplayName(practiceType: String): String {
            return when (practiceType) {
                "meditation" -> "Медитация"
                "breathing" -> "Дыхательные упражнения"
                "mindfulness" -> "Практика осознанности"
                "journaling" -> "Ведение дневника"
                else -> practiceType.replaceFirstChar { it.uppercase() }
            }
        }
    }

    class PracticeDiffCallback : DiffUtil.ItemCallback<MentalPractice>() {
        override fun areItemsTheSame(oldItem: MentalPractice, newItem: MentalPractice): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MentalPractice, newItem: MentalPractice): Boolean {
            return oldItem == newItem
        }
    }
}