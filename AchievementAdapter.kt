package com.habitsketch.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.habitsketch.R
import com.habitsketch.data.Achievement

class AchievementAdapter : ListAdapter<Achievement, AchievementAdapter.AchievementViewHolder>(
    AchievementDiffCallback()
) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AchievementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_achievement, parent, false)
        return AchievementViewHolder(view)
    }

    override fun onBindViewHolder(holder: AchievementViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class AchievementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val icon: ImageView = itemView.findViewById(R.id.achievementIcon)
        private val name: TextView = itemView.findViewById(R.id.achievementName)
        private val description: TextView = itemView.findViewById(R.id.achievementDescription)
        private val progress: ProgressBar = itemView.findViewById(R.id.achievementProgress)
        private val progressText: TextView = itemView.findViewById(R.id.achievementProgressText)
        private val lockedOverlay: View = itemView.findViewById(R.id.lockedOverlay)
        private val unlockedBadge: View = itemView.findViewById(R.id.unlockedBadge)

        fun bind(achievement: Achievement) {
            name.text = achievement.name
            description.text = achievement.description

            if (achievement.isUnlocked) {
                // ИСПРАВЛЕНИЕ: Используем sketchIconRes для разблокированных ачивок
                icon.setImageResource(achievement.sketchIconRes)
                progress.visibility = View.GONE
                progressText.visibility = View.GONE
                lockedOverlay.visibility = View.GONE
                unlockedBadge.visibility = View.VISIBLE
                icon.alpha = 1.0f

                // Анимация для разблокированных ачивок
                if (achievement.unlockedAt != null &&
                    System.currentTimeMillis() - achievement.unlockedAt < 5000) {
                    icon.animate()
                        .scaleX(1.2f)
                        .scaleY(1.2f)
                        .setDuration(300)
                        .withEndAction {
                            icon.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(200)
                                .start()
                        }
                        .start()
                }
            } else {
                // ИСПРАВЛЕНИЕ: Используем iconRes для заблокированных ачивок
                icon.setImageResource(achievement.iconRes)
                icon.alpha = 0.6f
                lockedOverlay.visibility = View.VISIBLE
                unlockedBadge.visibility = View.GONE

                // Показываем прогресс
                val progressValue = achievement.progress.coerceAtMost(achievement.target)
                progress.max = achievement.target
                progress.progress = progressValue
                progressText.text = "${progressValue}/${achievement.target}"
                progress.visibility = View.VISIBLE
                progressText.visibility = View.VISIBLE
            }
        }
    }

    class AchievementDiffCallback : DiffUtil.ItemCallback<Achievement>() {
        override fun areItemsTheSame(oldItem: Achievement, newItem: Achievement): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Achievement, newItem: Achievement): Boolean {
            return oldItem == newItem
        }
    }
}