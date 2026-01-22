package com.opensociety.sparrow.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.FragmentMyPostBinding
import com.opensociety.sparrow.databinding.FragmentMyProfileBinding


class MyProfileFragment : Fragment() {
    private lateinit var binding: FragmentMyProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMyProfileBinding.inflate(inflater, container, false)

        // Sample user data (replace with actual data fetching)
        binding.tvUsername.text = "Alex Johnson, 28"
        binding.tvBio.text = "Nature lover 🌿 | Coffee enthusiast ☕ | Looking for meaningful connections 💕"
        // Add any additional setup for actions like button clicks here

        return binding.root
    }
}
