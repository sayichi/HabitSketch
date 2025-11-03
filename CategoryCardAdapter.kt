package com.habitsketch.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitsketch.databinding.ItemCategoryCardBinding
import com.habitsketch.ui.CategoryCard

class CategoryCardAdapter(
    private val categories: List<CategoryCard>,
    private val onCategoryClick: (CategoryCard) -> Unit
) : RecyclerView.Adapter<CategoryCardAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCategoryCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(categories[position])
    }

    override fun getItemCount() = categories.size

    inner class ViewHolder(
        private val binding: ItemCategoryCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(category: CategoryCard) {
            binding.apply {
                categoryEmoji.text = category.emoji
                categoryName.text = category.title
                categoryDescription.text = category.description

                root.setOnClickListener {
                    onCategoryClick(category)
                }
            }
        }
    }
}