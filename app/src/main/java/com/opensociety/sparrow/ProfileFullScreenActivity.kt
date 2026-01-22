package com.opensociety.sparrow

import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.opensociety.sparrow.adapters.FullScreenPostsAdapter
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.RetrofitInstance
import com.opensociety.sparrow.databinding.ActivityHomeBinding
import com.opensociety.sparrow.databinding.ActivityProfileFullScreenBinding
import com.opensociety.sparrow.databinding.FragmentProfileBinding
import kotlinx.coroutines.launch

class ProfileFullScreenActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileFullScreenBinding

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            enableEdgeToEdge()

            // Initialize the binding
            binding = ActivityProfileFullScreenBinding.inflate(layoutInflater)
            setContentView(binding.root)

            // Enable edge-to-edge display if required
            enableEdgeToEdge()

            // Initialize the ViewPager2
            val viewPager = binding.viewPager
            val photoUrls =
                intent.getStringArrayListExtra("ALL_IMAGE_URLS")?.toMutableList() ?: mutableListOf()
            val currentImageUrl = intent.getStringExtra("CURRENT_IMAGE_URL") ?: ""


            Log.d("ProfileFullScreenActivity", "Current Image URL: $currentImageUrl")
            Log.d("ProfileFullScreenActivity", "All Image URLs: $photoUrls")

            val adapter = FullScreenPostsAdapter(this, photoUrls)
            viewPager.adapter = adapter

            // Set the initial item
            val initialPosition = photoUrls.indexOf(currentImageUrl)
            Log.d("ProfileFullScreenActivity", "Setting initial position: $initialPosition")
            viewPager.setCurrentItem(initialPosition, false)

        }
    }
