package com.guruyuknow.hisabbook

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class ProfileFragment : Fragment() {

    private lateinit var btnEdit: TextView
    private lateinit var btnProceed: TextView
    private lateinit var layoutStaff: LinearLayout
    private lateinit var layoutCollection: LinearLayout
    private lateinit var layoutCashbook: LinearLayout
    private lateinit var layoutSettings: LinearLayout
    private lateinit var layoutHelp: LinearLayout
    private lateinit var layoutAbout: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        initViews(view)
        setupClickListeners()

        return view
    }

    private fun initViews(view: View) {
        btnEdit = view.findViewById(R.id.btn_edit)
        btnProceed = view.findViewById(R.id.btn_proceed)
        layoutStaff = view.findViewById(R.id.layout_staff)
        layoutCollection = view.findViewById(R.id.layout_collection)
        layoutCashbook = view.findViewById(R.id.layout_cashbook)
        layoutSettings = view.findViewById(R.id.layout_settings)
        layoutHelp = view.findViewById(R.id.layout_help)
        layoutAbout = view.findViewById(R.id.layout_about)
    }

    private fun setupClickListeners() {
        btnEdit.setOnClickListener {
            // Handle edit profile click
            showToast("Edit Profile clicked")
            val intent = Intent(requireContext(), EditProfileActivity::class.java)
            startActivity(intent)
        }

        btnProceed.setOnClickListener {
            // Handle proceed to business card click
            showToast("Proceeding to Business Card creation")
            // Navigate to business card creation
        }

        layoutStaff.setOnClickListener {
            // Handle staff management click
            showToast("Staff Management clicked")
            // val intent = Intent(requireContext(), StaffActivity::class.java)
            // startActivity(intent)
        }

        layoutCollection.setOnClickListener {
            // Handle collection management click
            showToast("Collection Management clicked")
            // val intent = Intent(requireContext(), CollectionActivity::class.java)
            // startActivity(intent)
        }

        layoutCashbook.setOnClickListener {
            // Handle cashbook click
            showToast("Cashbook clicked")
             val intent = Intent(requireContext(), CashbookActivity::class.java)
             startActivity(intent)
        }

        layoutSettings.setOnClickListener {
            // Handle settings click
            showToast("Settings clicked")
            // val intent = Intent(requireContext(), SettingsActivity::class.java)
            // startActivity(intent)
        }

        layoutHelp.setOnClickListener {
            // Handle help & support click
            showToast("Help & Support clicked")
            // val intent = Intent(requireContext(), HelpActivity::class.java)
            // startActivity(intent)
        }

        layoutAbout.setOnClickListener {
            // Handle about us click
            showToast("About Us clicked")
            // val intent = Intent(requireContext(), AboutActivity::class.java)
            // startActivity(intent)
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}