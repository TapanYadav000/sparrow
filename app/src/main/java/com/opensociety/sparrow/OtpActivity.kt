package com.opensociety.sparrow

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.opensociety.sparrow.Models.VerifyOtpRequest
import com.opensociety.sparrow.Models.VerifyOtpResponse
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityOtpBinding
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

@AndroidEntryPoint
class OtpActivity : AppCompatActivity() {

    @Inject
    lateinit var apiService: ApiService
    private val binding by lazy {
        ActivityOtpBinding.inflate(layoutInflater)
    }
    private lateinit var email: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        enableEdgeToEdge()

        email = intent.getStringExtra("email") ?: ""

        binding.verifyButton.setOnClickListener {
            val otp = binding.pinview.text.toString().trim()
            if (otp.isNotEmpty()) {
                verifyOtp(otp, email)
            } else {
                Toast.makeText(this, "Please enter the OTP", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun verifyOtp(otp: String, email: String) {
        apiService.verifyOtp(VerifyOtpRequest(otp, email)).enqueue(object : Callback<VerifyOtpResponse> {
            override fun onResponse(
                call: Call<VerifyOtpResponse>,
                response: Response<VerifyOtpResponse>
            ) {
                val responseBody = response.body()
                Log.d("OtpActivity", "Response body: $responseBody")

                if (response.isSuccessful) {
                    val verifyOtpResponse = response.body()
                    verifyOtpResponse?.let {
                        val jwtToken = it.jwt
                        val refreshToken = it.refereshtoken
                        saveTokens(jwtToken, refreshToken)
                        Toast.makeText(
                            this@OtpActivity,
                            "OTP verified successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                        Log.d("OtpActivity", "JWT Token: $jwtToken, Refresh Token: $refreshToken")

                        // Navigate to UploadProfileActivity
                        startActivity(Intent(this@OtpActivity, UploadProfileActivity::class.java))
                        finish()
                    } ?: run {
                        Toast.makeText(this@OtpActivity, "Failed to verify OTP", Toast.LENGTH_SHORT)
                            .show()
                        Log.e("OtpActivity", "Failed to verify OTP. Response body is null.")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("OtpActivity", "Failed to verify OTP: ${response.code()}, $errorBody")
                    Toast.makeText(this@OtpActivity, "Failed to verify OTP", Toast.LENGTH_SHORT)
                        .show()
                }
            }

            override fun onFailure(call: Call<VerifyOtpResponse>, t: Throwable) {
                Log.e("OtpActivity", "Error verifying OTP: ${t.message}")
                Toast.makeText(this@OtpActivity, "Error verifying OTP", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun saveTokens(token: String?, refreshToken: String?) {
        val sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putString("jwtToken", token)
            putString("refreshToken", refreshToken)
            apply()
        }
        Log.d("OtpActivity", "Tokens saved: jwtToken: $token, refreshToken: $refreshToken")
    }
}






