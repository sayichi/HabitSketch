package com.habitsketch.ui

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.habitsketch.databinding.ActivityAchievementsBinding
import com.habitsketch.ui.adapters.AchievementAdapter
import com.habitsketch.ui.viewmodels.AchievementsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AchievementsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAchievementsBinding
    private val viewModel: AchievementsViewModel by viewModels()
    private lateinit var adapter: AchievementAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAchievementsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBackPressedHandler()
        setupUI()
        observeViewModel()
    }

    private fun setupBackPressedHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        })
    }

    private fun setupUI() {
        setupRecyclerView()
        setupToolbar()
    }

    private fun setupRecyclerView() {
        adapter = AchievementAdapter()
        binding.achievementsGrid.layoutManager = GridLayoutManager(this, 2)
        binding.achievementsGrid.adapter = adapter
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Мои достижения"
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun observeViewModel() {
        viewModel.achievements.observe(this) { achievements ->
            adapter.submitList(achievements)
            updateStats(achievements)
        }
    }

    private fun updateStats(achievements: List<com.habitsketch.data.Achievement>) {
        val total = achievements.size
        val unlocked = achievements.count { it.isUnlocked }
        binding.progressText.text = "$unlocked/$total"
        binding.progressBar.max = total
        binding.progressBar.progress = unlocked
    }
}