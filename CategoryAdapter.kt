package com.habitsketch.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.habitsketch.R
import com.habitsketch.data.HabitCategory

class CategoryAdapter(
    private val categories: List<CategoryItem>,
    private val onCategoryClick: (HabitCategory, Boolean) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    private val selectedCategories = mutableSetOf<HabitCategory>()

    data class CategoryItem(
        val category: HabitCategory,
        val name: String,
        val iconRes: Int
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val item = categories[position]
        holder.bind(item, selectedCategories.contains(item.category))
    }

    override fun getItemCount(): Int = categories.size

    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val categoryIcon: ImageView = itemView.findViewById(R.id.categoryIcon)
        private val categoryName: TextView = itemView.findViewById(R.id.categoryName)
        private val container: View = itemView.findViewById(R.id.categoryContainer)

        fun bind(item: CategoryItem, isSelected: Boolean) {
            categoryName.text = item.name
            categoryIcon.setImageResource(item.iconRes)

            // Визуальное отображение выбранного состояния
            if (isSelected) {
                container.setBackgroundColor(
                    ContextCompat.getColor(itemView.context, R.color.category_selected)
                )
            } else {
                container.setBackgroundColor(
                    ContextCompat.getColor(itemView.context, R.color.category_default)
                )
            }

            container.setOnClickListener {
                val newSelectedState = !isSelected

                // Используем bindingAdapterPosition вместо устаревшего adapterPosition
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    if (newSelectedState) {
                        selectedCategories.add(item.category)
                    } else {
                        selectedCategories.remove(item.category)
                    }

                    notifyItemChanged(position)
                    onCategoryClick(item.category, newSelectedState)
                }
            }
        }
    }

    fun getSelectedCategories(): Set<HabitCategory> = selectedCategories.toSet()

    fun clearSelection() {
        selectedCategories.clear()
        notifyDataSetChanged()
    }
}