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
import com.habitsketch.data.Bill
import java.text.NumberFormat
import java.util.*

class BillAdapter(
    private val onBillPaid: (String) -> Unit
) : ListAdapter<Bill, BillAdapter.BillViewHolder>(BillDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BillViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_bill, parent, false)
        return BillViewHolder(view, onBillPaid)
    }

    override fun onBindViewHolder(holder: BillViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class BillViewHolder(
        itemView: View,
        private val onBillPaid: (String) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val nameTextView: TextView = itemView.findViewById(R.id.billName)
        private val amountTextView: TextView = itemView.findViewById(R.id.billAmount)
        private val dueDateTextView: TextView = itemView.findViewById(R.id.billDueDate)
        private val categoryTextView: TextView = itemView.findViewById(R.id.billCategory)
        private val payButton: Button = itemView.findViewById(R.id.payButton)

        fun bind(bill: Bill) {
            nameTextView.text = bill.name
            amountTextView.text = formatAmount(bill.amount)
            dueDateTextView.text = formatDueDate(bill.dueDate)

            // ИСПРАВЛЕНИЕ: Добавляем отображение категории
            categoryTextView.text = getCategoryDisplayName(bill.category)
            categoryTextView.visibility = if (bill.category.isNotBlank()) View.VISIBLE else View.GONE

            if (bill.isPaid) {
                payButton.text = "✅ Оплачено"
                payButton.isEnabled = false
                payButton.setBackgroundColor(
                    ContextCompat.getColor(itemView.context, R.color.success_green)
                )
                // ИСПРАВЛЕНИЕ: Добавляем визуальное оформление для оплаченных счетов
                itemView.alpha = 0.6f
            } else {
                payButton.text = "Оплатить"
                payButton.isEnabled = true
                payButton.setBackgroundColor(
                    ContextCompat.getColor(itemView.context, R.color.primary)
                )
                itemView.alpha = 1.0f

                payButton.setOnClickListener {
                    onBillPaid(bill.id)
                }
            }
        }

        private fun formatAmount(amount: Float): String {
            val ruLocale = Locale("ru", "RU")
            val format = NumberFormat.getCurrencyInstance(ruLocale)
            format.maximumFractionDigits = 0
            return format.format(amount)
        }

        private fun formatDueDate(dueDate: Long): String {
            val dateFormat = java.text.SimpleDateFormat("dd MMMM", Locale("ru"))
            return "До ${dateFormat.format(Date(dueDate))}"
        }

        private fun getCategoryDisplayName(category: String): String {
            return when (category) {
                "utilities" -> "Коммунальные услуги"
                "internet" -> "Интернет"
                "mobile" -> "Мобильная связь"
                "rent" -> "Аренда"
                "other" -> "Прочее"
                else -> category
            }
        }
    }

    class BillDiffCallback : DiffUtil.ItemCallback<Bill>() {
        override fun areItemsTheSame(oldItem: Bill, newItem: Bill): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Bill, newItem: Bill): Boolean {
            return oldItem == newItem
        }
    }
}