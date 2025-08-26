package com.guruyuknow.hisabbook

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.guruyuknow.hisabbook.databinding.ActivityMainBinding
import io.github.jan.supabase.auth.auth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Default tab on fresh launch
        if (savedInstanceState == null) {
            selectTab(Tab.HOME)
        }

        // Bottom navigation click listeners
        binding.navHome.setOnClickListener { selectTab(Tab.HOME) }
        binding.navChats.setOnClickListener { selectTab(Tab.CHATS) }
        binding.navStats.setOnClickListener { selectTab(Tab.STATS) }
        binding.navProfile.setOnClickListener { selectTab(Tab.PROFILE) }

        // Center FAB click
        binding.fabAdd.setOnClickListener {
            // TODO: startActivity(Intent(this, AddTransactionActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        // If session somehow missing (e.g., after sign-out), go to Login
        if (Supa.client.auth.currentSessionOrNull() == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun selectTab(tab: Tab) {
        when (tab) {
            Tab.HOME -> replaceFragment(HomeFragment())
            Tab.CHATS -> replaceFragment(ChatsFragment())
            Tab.STATS -> replaceFragment(StatsFragment())
            Tab.PROFILE -> replaceFragment(ProfileFragment())
        }
        updateNavUI(tab)
    }

    private fun replaceFragment(fragment: Fragment) {
        if (currentFragment?.javaClass == fragment.javaClass) return
        currentFragment = fragment
        supportFragmentManager
            .beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.container, fragment)
            .commit()
    }

    private fun updateNavUI(active: Tab) {
        val selected = ContextCompat.getColor(this, R.color.white)
        val unselected = ContextCompat.getColor(this, R.color.white_60)

        fun style(
            iconId: Int,
            labelId: Int,
            isActive: Boolean
        ) {
            val iconView = findViewById<android.widget.ImageView>(iconId)
            val labelView = findViewById<android.widget.TextView>(labelId)
            ImageViewCompat.setImageTintList(
                iconView,
                android.content.res.ColorStateList.valueOf(if (isActive) selected else unselected)
            )
            labelView.setTextColor(if (isActive) selected else unselected)
        }

        style(R.id.icHome, R.id.tvHome, active == Tab.HOME)
        style(R.id.icChats, R.id.tvChats, active == Tab.CHATS)
        style(R.id.icStats, R.id.tvStats, active == Tab.STATS)
        style(R.id.icProfile, R.id.tvProfile, active == Tab.PROFILE)
    }

    private enum class Tab { HOME, CHATS, STATS, PROFILE }
}
