package com.habitsketch.ui.habits

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.habitsketch.databinding.ActivitySelfCareBinding
import com.habitsketch.ui.viewmodels.SelfCareViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SelfCareHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySelfCareBinding
    private val viewModel: SelfCareViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelfCareBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
    }

    private fun setupUI() {
        // TODO: Реализовать интерфейс для утренних/вечерних ритуалов
    }
}