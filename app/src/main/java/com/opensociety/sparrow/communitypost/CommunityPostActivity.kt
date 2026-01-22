package com.opensociety.sparrow.communitypost

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityCommunityPostBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CommunityPostActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCommunityPostBinding

    @Inject
    lateinit var apiService: ApiService


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Trigger profile check API
        Log.d("CommunityPostActivity", "CommunityPostActivity opened")
        // Initialize view binding for main activity
        binding = ActivityCommunityPostBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()

    }
}