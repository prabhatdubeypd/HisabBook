package com.guruyuknow.hisabbook

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.guruyuknow.hisabbook.databinding.FragmentSimpleBinding

class HomeFragment : Fragment() {
    private var _b: FragmentSimpleBinding? = null
    private val b get() = _b!!

    // OnCreateView will inflate the layout and set up the binding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _b = FragmentSimpleBinding.inflate(inflater, container, false)
        // Set the title text dynamically
        b.title.text = "Welcome to Home"
        // You can add more UI modifications or logic here as needed
        return b.root
    }

    // Lifecycle method to clean up resources when the view is destroyed
    override fun onDestroyView() {
        super.onDestroyView()
        _b = null // Clear the reference to avoid memory leaks
    }

    // Additional methods can be added to handle UI interactions or data fetching
}
