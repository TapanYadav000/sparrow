package com.opensociety.sparrow.password

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityEmailBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class EmailActivity : AppCompatActivity() {

    @Inject
    lateinit var apiService: ApiService

    private val binding by lazy {
        ActivityEmailBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        // Add a listener for keyboard visibility
        binding.root.viewTreeObserver.addOnGlobalLayoutListener {
            val rect = Rect()
            binding.root.getWindowVisibleDisplayFrame(rect)
            val screenHeight = binding.root.rootView.height
            val keypadHeight = screenHeight - rect.bottom

            if (keypadHeight > screenHeight * 0.15) {
                // Keyboard is visible, adjust the button and sparrow_greet position
                val translationValue = -keypadHeight.toFloat()
                binding.nextButton.translationY = translationValue
                binding.sparrowGreet.translationY = translationValue
            } else {
                // Keyboard is hidden, reset the positions
                binding.nextButton.translationY = 0f
                binding.sparrowGreet.translationY = 0f
            }
        }
        // Handle Next button click
        binding.nextButton.setOnClickListener {
            val email = binding.emailInput.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show()
            } else if (!isEmailValid(email)) {
                Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show()
            } else {
                sendForgotPasswordRequest(email)
            }
        }
    }

    private fun isEmailValid(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun sendForgotPasswordRequest(email: String) {
        lifecycleScope.launch {
            try {
                val response = apiService.forgotPassword(mapOf("email" to email))

                if (response.isSuccessful) {
                    Toast.makeText(this@EmailActivity, "Email sent successfully", Toast.LENGTH_SHORT).show()
                    navigateToOtpActivity(email)
                } else {
                    Toast.makeText(this@EmailActivity, "Failed to send email: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@EmailActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun navigateToOtpActivity(email: String) {
        val intent = Intent(this, OtpPasswordActivity::class.java)
        intent.putExtra("email", email)
        startActivity(intent)
    }
}
