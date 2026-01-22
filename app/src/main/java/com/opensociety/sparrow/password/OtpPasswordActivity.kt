package com.opensociety.sparrow.password

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.RetrofitInstance
import com.opensociety.sparrow.databinding.ActivityOtpPasswordBinding
import com.opensociety.sparrow.databinding.ActivityResetPasswordBinding
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

@AndroidEntryPoint
class OtpPasswordActivity : AppCompatActivity() {

    @Inject
    lateinit var apiService: ApiService
    private lateinit var otpEditTexts: List<EditText>

    private val binding by lazy {
        ActivityOtpPasswordBinding.inflate(layoutInflater)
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

        // Setup OTP EditText list
        otpEditTexts = listOf(
            findViewById(R.id.otp_box_1),
            findViewById(R.id.otp_box_2),
            findViewById(R.id.otp_box_3),
            findViewById(R.id.otp_box_4),
            findViewById(R.id.otp_box_5),
            findViewById(R.id.otp_box_6)
        )

        // Set OnClickListener for nextButton
        findViewById<ImageButton>(R.id.nextButton).setOnClickListener {
            val email = intent.getStringExtra("email") ?: ""
            val otp = collectOtp()
            if (otp.length == 6) {
                verifyOtp(email, otp)
            } else {
                Toast.makeText(this, "Invalid Email/OTP", Toast.LENGTH_SHORT).show()
            }
        }

        // Handle window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Collect OTP from the EditTexts
    private fun collectOtp(): String {
        val otpBuilder = StringBuilder()
        otpEditTexts.forEach { editText ->
            otpBuilder.append(editText.text.toString())
        }
        return otpBuilder.toString()
    }

    // Verify OTP using Retrofit
    private fun verifyOtp(email: String, otp: String) {
        val otpRequest = OtpRequest(email, otp)

        apiService.verifyOtp(otpRequest).enqueue(object : Callback<OtpResponse> {
            override fun onResponse(call: Call<OtpResponse>, response: Response<OtpResponse>) {
                Log.d("OtpPasswordActivity", "OTP verification response: ${response.code()}")
                if (response.isSuccessful) {

                    Log.d("OtpPasswordActivity", "OTP verified successfully.")
                    Toast.makeText(this@OtpPasswordActivity, "OTP Verified!", Toast.LENGTH_SHORT).show()
                    // Pass email to ResetPasswordActivity
                    val intent = Intent(this@OtpPasswordActivity, ResetPasswordActivity::class.java)
                    intent.putExtra("email", email)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@OtpPasswordActivity, "Invalid OTP", Toast.LENGTH_SHORT)
                        .show()
                }
            }

            override fun onFailure(call: Call<OtpResponse>, t: Throwable) {
                Toast.makeText(
                    this@OtpPasswordActivity,
                    "Failed to verify OTP: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}
