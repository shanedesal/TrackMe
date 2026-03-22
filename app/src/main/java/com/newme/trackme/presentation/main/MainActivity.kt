package com.newme.trackme.presentation.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.newme.trackme.databinding.ActivityMainBinding
import com.newme.trackme.util.WorkManagerScheduler
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // start background sync
        WorkManagerScheduler.schedulePeriodicalSync(this)
    }
}