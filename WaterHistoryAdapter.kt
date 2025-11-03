package com.habitsketch.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.habitsketch.databinding.ItemWaterHistoryBinding
import com.habitsketch.ui.habits.WaterCompletion

class WaterHistoryAdapter : ListAdapter<WaterCompletion, WaterHistoryAdapter.WaterHistoryViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WaterHistoryViewHolder {
        val binding = ItemWaterHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return WaterHistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WaterHistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class WaterHistoryViewHolder(
        private val binding: ItemWaterHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(completion: WaterCompletion) {
            binding.timeText.text = completion.time

            val amountText = if (completion.amount >= 1000) {
                String.format("%.1f л", completion.amount / 1000f)
            } else {
                String.format("%.0f мл", completion.amount)
            }
            binding.amountText.text = amountText

            // Optional: Add icon based on amount
            binding.iconView?.text = when {
                completion.amount <= 250 -> "💧"
                completion.amount <= 500 -> "💧💧"
                else -> "💧💧💧"
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<WaterCompletion>() {
        override fun areItemsTheSame(oldItem: WaterCompletion, newItem: WaterCompletion): Boolean {
            return oldItem.time == newItem.time
        }

        override fun areContentsTheSame(oldItem: WaterCompletion, newItem: WaterCompletion): Boolean {
            return oldItem == newItem
        }
    }
}