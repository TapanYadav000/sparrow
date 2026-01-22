package com.opensociety.sparrow.password

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.opensociety.sparrow.LoginActivity
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.RetrofitInstance
import com.opensociety.sparrow.databinding.ActivityEmailBinding
import com.opensociety.sparrow.databinding.ActivityResetPasswordBinding
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

@AndroidEntryPoint
class ResetPasswordActivity : AppCompatActivity() {

    @Inject
    lateinit var apiService: ApiService

    private val binding by lazy {
        ActivityResetPasswordBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        // Retrieve email from intent
        val email = intent.getStringExtra("email") ?: ""
        Log.d("ResetPasswordActivity", "Retrieved email: $email")
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val passInput = binding.passInput
        val confirmPassInput = binding.confirmPassInput
        // Add a listener for keyboard visibility
        binding.root.viewTreeObserver.addOnGlobalLayoutListener {
            val rect = Rect()
            binding.root.getWindowVisibleDisplayFrame(rect)
            val screenHeight = binding.root.rootView.height
            val keypadHeight = screenHeight - rect.bottom
            Log.d("ResetPasswordActivity", "Keypad height: $keypadHeight")

            if (keypadHeight > screenHeight * 0.15) {
                // Keyboard is visible, adjust the button and sparrow_greet position
                val translationValue = -keypadHeight.toFloat()
                binding.nextButton.translationY = translationValue
                binding.sparrowGreet.translationY = translationValue
            } else {
                // Keyboard is hidden, reset the positions
                binding.nextButton.translationY = 0f
                binding.sparrowGreet.translationY = 0f
                Log.d("ResetPasswordActivity", "Keyboard is hidden. Resetting view positions.")
            }
        }

        // Password visibility toggle logic
        var isPasswordVisible = false
        binding.togglePasswordVisibility.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                binding.passInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                binding.togglePasswordVisibility.setImageResource(R.drawable.visibilityon) // Icon for visible password
            } else {
                binding.passInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                binding.togglePasswordVisibility.setImageResource(R.drawable.visible) // Icon for hidden password
            }
            // Move cursor to the end of the text
            binding.passInput.setSelection(binding.passInput.text?.length ?: 0)
        }

        binding.nextButton.setOnClickListener {
            val password = passInput.text.toString().trim()
            val confirmedPassword = confirmPassInput.text.toString().trim()

            Log.d("ResetPasswordActivity", "Password entered: $password")
            Log.d("ResetPasswordActivity", "Confirmed password entered: $confirmedPassword")

            if (password.isEmpty() || confirmedPassword.isEmpty()) {
                Log.d("ResetPasswordActivity", "One or both password fields are empty.")
                Toast.makeText(this, "Please fill in both fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmedPassword) {
                Log.d("ResetPasswordActivity", "Passwords do not match.")
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Log.d("ResetPasswordActivity", "Passwords match, triggering API request.")
            triggerResetPasswordApi(email, password, confirmedPassword)
        }
    }

    private fun triggerResetPasswordApi(email: String, password: String, confirmedPassword: String) {
        Log.d("ResetPasswordActivity", "Triggering password reset API for email: $email")

        val apiRequest = ResetPasswordRequest(email, password, confirmedPassword)
        Log.d("ResetPasswordActivity", "API request created: $apiRequest")

        apiService.resetPassword(apiRequest).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    // Log detailed information about the failed response
                    Log.e("ResetPasswordActivity", "Failed to reset password. Response code: ${response.code()}")
                    Log.e("ResetPasswordActivity", "Response message: ${response.message()}")

                    // If there's a response body, log it as well
                    response.errorBody()?.let {
                        val errorMessage = it.string() // Read the error body if available
                        Log.e("ResetPasswordActivity", "Error response body: $errorMessage")
                    }

                    Toast.makeText(this@ResetPasswordActivity, "Password reset successful", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@ResetPasswordActivity, LoginActivity::class.java))
                    finish()
                } else {
                    Log.d("ResetPasswordActivity", "Failed to reset password. Response: ${response.message()}")
                    Toast.makeText(this@ResetPasswordActivity, "Failed to reset password", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Log.e("ResetPasswordActivity", "API request failed: ${t.message}", t)
                Toast.makeText(this@ResetPasswordActivity, "An error occurred: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    data class ResetPasswordRequest(val email: String, val password: String, val confirmedPassword: String)
}
