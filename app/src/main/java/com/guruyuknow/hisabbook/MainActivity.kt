package com.guruyuknow.hisabbook

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.guruyuknow.hisabbook.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set default fragment
        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
            binding.navHome.isSelected = true
        }

        // Bottom navigation click listeners
        binding.navHome.setOnClickListener {
            replaceFragment(HomeFragment())
            resetNavSelection()
            binding.navHome.isSelected = true
        }

        binding.navChats.setOnClickListener {
            replaceFragment(ChatsFragment())
            resetNavSelection()
            binding.navChats.isSelected = true
        }

        binding.navStats.setOnClickListener {
            replaceFragment(StatsFragment())
            resetNavSelection()
            binding.navStats.isSelected = true
        }

        binding.navProfile.setOnClickListener {
            replaceFragment(ProfileFragment())
            resetNavSelection()
            binding.navProfile.isSelected = true
        }

        // FloatingActionButton click listener for "+" button
        binding.fabAdd.setOnClickListener {
            // Navigate to Add Transaction screen
            // You can replace this with your add transaction logic
            // For example: startActivity(Intent(this, AddTransactionActivity::class.java))
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        if (currentFragment?.javaClass != fragment.javaClass) {
            currentFragment = fragment
            supportFragmentManager.beginTransaction()
                .replace(R.id.container, fragment)
                .commit()
        }
    }

    private fun resetNavSelection() {
        binding.navHome.isSelected = false
        binding.navChats.isSelected = false
        binding.navStats.isSelected = false
        binding.navProfile.isSelected = false
    }
}