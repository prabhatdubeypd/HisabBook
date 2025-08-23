package com.guruyuknow.hisabbook

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.guruyuknow.hisabbook.R
import com.guruyuknow.hisabbook.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set default fragment
        replace(HomeFragment())

        // Bottom navigation click listeners
        binding.navHome.setOnClickListener { replace(HomeFragment()) }
        binding.navChats.setOnClickListener { replace(ChatsFragment()) }
        binding.navStats.setOnClickListener { replace(StatsFragment()) }
        binding.navProfile.setOnClickListener { replace(ProfileFragment()) }

        // FloatingActionButton click listener for "+" button
        binding.fabAdd.setOnClickListener {
            // Your logic to open a new screen or dialog
        }
    }

    private fun replace(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commit()
    }
}
