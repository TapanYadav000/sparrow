package com.opensociety.sparrow.onboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.opensociety.sparrow.LoginActivity
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.ActivityCompleteRegistrationBinding
import com.opensociety.sparrow.databinding.ActivityLoginBinding
import com.opensociety.sparrow.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CompleteRegistrationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCompleteRegistrationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityCompleteRegistrationBinding.inflate(layoutInflater)
        setContentView(binding.root) // ✅ Now it's safe to use binding


        binding.startButton.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }
}