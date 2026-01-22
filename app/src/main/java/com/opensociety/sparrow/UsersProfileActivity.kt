package com.opensociety.sparrow

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.opensociety.sparrow.databinding.ActivityUsersProfileBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UsersProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUsersProfileBinding
    private var isButtonClicked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityUsersProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

       binding.followBtn.setOnClickListener {
           if (isButtonClicked) {
               // Restore original text
               binding.followBtn.text = "Follow"
           } else {
               // Change text when clicked
               binding.followBtn.text = "Following"
           }
           // Toggle button state
           isButtonClicked = !isButtonClicked

       }

    }
    }
