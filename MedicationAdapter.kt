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
import com.habitsketch.data.Medication
import java.text.SimpleDateFormat
import java.util.*

class MedicationAdapter(
    private val onMedicationTaken: (String) -> Unit
) : ListAdapter<Medication, MedicationAdapter.MedicationViewHolder>(MedicationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_medication, parent, false)
        return MedicationViewHolder(view, onMedicationTaken)
    }

    override fun onBindViewHolder(holder: MedicationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MedicationViewHolder(
        itemView: View,
        private val onMedicationTaken: (String) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val nameTextView: TextView = itemView.findViewById(R.id.medicationName)
        private val timeTextView: TextView = itemView.findViewById(R.id.medicationTime)
        private val takeButton: Button = itemView.findViewById(R.id.takeButton)

        fun bind(medication: Medication) {
            nameTextView.text = medication.name
            timeTextView.text = formatTime(medication.time)

            if (medication.isTaken) {
                takeButton.text = "✅ Принято"
                takeButton.isEnabled = false
                takeButton.setBackgroundColor(
                    ContextCompat.getColor(itemView.context, R.color.success_green)
                )
            } else {
                takeButton.text = "Принять"
                takeButton.isEnabled = true
                takeButton.setBackgroundColor(
                    ContextCompat.getColor(itemView.context, R.color.primary)
                )

                takeButton.setOnClickListener {
                    onMedicationTaken(medication.id)
                }
            }
        }

        private fun formatTime(time: String): String {
            return "Время: $time"
        }
    }

    class MedicationDiffCallback : DiffUtil.ItemCallback<Medication>() {
        override fun areItemsTheSame(oldItem: Medication, newItem: Medication): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Medication, newItem: Medication): Boolean {
            return oldItem == newItem
        }
    }
}