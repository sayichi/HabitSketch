package com.habitsketch.ui.adapters

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitsketch.R
import com.habitsketch.databinding.ItemWeekDayBinding
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.*

class WeekCalendarAdapter(
    private var currentDate: LocalDate,
    private val onDateClick: (LocalDate) -> Unit
) : RecyclerView.Adapter<WeekCalendarAdapter.ViewHolder>() {

    private val weekDates = generateWeekDates(currentDate)
    private var selectedDate = currentDate

    private fun generateWeekDates(centerDate: LocalDate): List<LocalDate> {
        val startOfWeek = centerDate.minusDays(3)
        return (0..6).map { startOfWeek.plusDays(it.toLong()) }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemWeekDayBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(weekDates[position])
    }

    override fun getItemCount() = weekDates.size

    fun updateCurrentDate(newDate: LocalDate) {
        selectedDate = newDate
        notifyDataSetChanged()
    }

    inner class ViewHolder(
        private val binding: ItemWeekDayBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(date: LocalDate) {
            binding.apply {
                dayOfWeek.text = date.dayOfWeek.getDisplayName(
                    TextStyle.SHORT,
                    Locale("ru")
                ).uppercase()

                dayNumber.text = date.dayOfMonth.toString()

                val isSelected = date == selectedDate
                val isToday = date == LocalDate.now()

                // Стили для выбранной даты
                if (isSelected) {
                    dayCard.setCardBackgroundColor(
                        root.context.getColor(R.color.primary)
                    )
                    dayNumber.setTextColor(
                        root.context.getColor(android.R.color.white)
                    )
                    dayNumber.setTypeface(null, Typeface.BOLD)
                } else if (isToday) {
                    dayCard.setCardBackgroundColor(
                        root.context.getColor(R.color.surface_variant)
                    )
                    dayNumber.setTextColor(
                        root.context.getColor(R.color.primary)
                    )
                } else {
                    dayCard.setCardBackgroundColor(
                        root.context.getColor(R.color.surface)
                    )
                    dayNumber.setTextColor(
                        root.context.getColor(R.color.text_primary)
                    )
                    dayNumber.setTypeface(null, Typeface.NORMAL)
                }

                root.setOnClickListener {
                    selectedDate = date
                    onDateClick(date)
                    notifyDataSetChanged()
                }
            }
        }
    }
}