package com.opensociety.sparrow.settings

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityChangePasswordBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ChangePasswordActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChangePasswordBinding

    @Inject
    lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()

        // Debug log to check if onCreate is called
        Log.d("ChangePasswordActivity", "onCreate called")

        // Debug log to confirm that apiService is injected
        Log.d("ChangePasswordActivity", "ApiService injected: $apiService")

        // Set click listener for the change password button
        binding.nextButton.setOnClickListener {
            Log.d("ChangePasswordActivity", "Change Password Button clicked")
            handleChangePassword()
        }
    }

    private fun handleChangePassword() {
        val oldPassword = binding.oldPasswordInputLayout.text.toString()
        val newPassword = binding.newPasswordInputLayout.text.toString()

        // Log input values for debugging
        Log.d("ChangePasswordActivity", "Old Password: $oldPassword")
        Log.d("ChangePasswordActivity", "New Password: $newPassword")

        // Validate input
        if (oldPassword.isBlank() || newPassword.isBlank()) {
            Log.d("ChangePasswordActivity", "Validation failed: Both passwords must be entered")
            Toast.makeText(this, "Please enter both passwords", Toast.LENGTH_SHORT).show()
            return
        }

        // Create the request body
        val changePasswordRequest = ChangePasswordRequest(oldPassword, newPassword)
        Log.d("ChangePasswordActivity", "ChangePasswordRequest created: $changePasswordRequest")

        // Make the API call
        apiService.changePassword(changePasswordRequest).enqueue(object : Callback<ChangePasswordResponse> {
            override fun onResponse(
                call: Call<ChangePasswordResponse>,
                response: Response<ChangePasswordResponse>
            ) {
                Log.d("ChangePasswordActivity", "Response Code: ${response.code()}")
                Log.d("ChangePasswordActivity", "Response Headers: ${response.headers()}")
                Log.d("ChangePasswordActivity", "API response body: ${response.body()}")

                // Log the API response
                Log.d("ChangePasswordActivity", "API response received: ${response.body()}")

                if (response.isSuccessful) {
                    val changePasswordResponse = response.body()
                    if (changePasswordResponse?.success == true) {
                        Log.d("ChangePasswordActivity", "Password changed successfully")
                        Toast.makeText(this@ChangePasswordActivity, "Password changed successfully", Toast.LENGTH_SHORT).show()
                        finish()  // Close the activity if needed
                    } else {
                        Log.d("ChangePasswordActivity", "Password change failed: ${changePasswordResponse?.message}")
                        Toast.makeText(this@ChangePasswordActivity, changePasswordResponse?.message ?: "Error", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.d("ChangePasswordActivity", "Failed to change password: ${response.errorBody()?.string()}")
                    Toast.makeText(this@ChangePasswordActivity, "Failed to change password", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ChangePasswordResponse>, t: Throwable) {
                // Log the network error
                Log.d("ChangePasswordActivity", "Network error: ${t.message}")
                Toast.makeText(this@ChangePasswordActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}


