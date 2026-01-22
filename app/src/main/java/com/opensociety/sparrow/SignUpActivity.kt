package com.opensociety.sparrow

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.Html
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.opensociety.sparrow.Models.User
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.settings.TermsActivity
import com.google.firebase.messaging.FirebaseMessaging
import com.opensociety.sparrow.databinding.ActivitySignUpBinding
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

@AndroidEntryPoint
class SignUpActivity : AppCompatActivity() {
    @Inject
    lateinit var apiService: ApiService
    private val binding by lazy {
        ActivitySignUpBinding.inflate(layoutInflater)
    }
    private lateinit var user: User
    private var isUsernameValid = false // To track if the username is available

  /*  override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        enableEdgeToEdge()

        var text = "<font color=#333333>Already have an account?</font> <font color=#000EBF>Login</font>"
        binding.login.text = Html.fromHtml(text)
        var textview = "<font color=@color/text_primary>I accept the</font> <font color=@color/text_primary>Terms and Conditions</font>"
        binding.termsTextView.text = Html.fromHtml(textview)

        user = User()

        // Add TextWatcher to check username availability
        binding.username.editText?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val username = s.toString().trim()
                if (username.length >= 4) {
                    Log.d("SignUpActivity", "Username entered: $username")
                    checkUsernameAvailability(username)
                } else {
                    // Reset the indicator if username is less than 4 characters
                    binding.usernameStatusText.apply {
                        text = "Enter at least 4 characters"
                        setTextColor(ContextCompat.getColor(this@SignUpActivity, android.R.color.darker_gray))
                        visibility = View.VISIBLE
                    }
                    isUsernameValid = false
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })
        // Enable/Disable sign-up button based on checkbox states
        binding.ageConfirmationCheckBox.setOnCheckedChangeListener { _, _ -> updateSignUpButtonState() }
        binding.termsCheckBox.setOnCheckedChangeListener { _, _ -> updateSignUpButtonState() }

        // Click listener for the terms TextView
        binding.termsTextView.setOnClickListener {
            // Open TermsActivity
            startActivity(Intent(this@SignUpActivity, TermsActivity::class.java))
        }
        binding.signUpBtn.setOnClickListener {
            val username = binding.username.editText?.text.toString().trim()
            val password = binding.password.editText?.text.toString().trim()
            val email = binding.email.editText?.text.toString().trim()

            Log.d("SignUpActivity", "Sign Up button clicked")
            Log.d("SignUpActivity", "Username: $username, Password: $password, Email: $email")

            if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
                Toast.makeText(this@SignUpActivity, "Fill all fields", Toast.LENGTH_SHORT).show()
            } else if (!isUsernameValid) {
                Toast.makeText(this@SignUpActivity, "Username is not available", Toast.LENGTH_SHORT).show()
            } else {
                // Retrieve FCM token and then register user
                FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val fcmToken = task.result
                        Log.d("SignUpActivity", "FCM Token retrieved: $fcmToken")

                        user.username = username
                        user.password = password
                        user.email = email
                        user.fcmToken = fcmToken

                        registerUser(user)
                    } else {
                        Log.e("SignUpActivity", "Failed to retrieve FCM token")
                        Toast.makeText(this@SignUpActivity, "Failed to retrieve FCM token", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        binding.login.setOnClickListener {
            Log.d("SignUpActivity", "Navigating to LoginActivity")
            startActivity(Intent(this@SignUpActivity, LoginActivity::class.java))
            finish()
        }

    }
    private fun updateSignUpButtonState() {
        binding.signUpBtn.isEnabled = binding.ageConfirmationCheckBox.isChecked && binding.termsCheckBox.isChecked
    }
    private fun checkUsernameAvailability(username: String) {
        Log.d("SignUpActivity", "Checking availability for username: $username")

        val checkUsernameRequest = mapOf("username" to username)
        apiService.checkUsername(checkUsernameRequest).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Log.d("SignUpActivity", "Username available: $username")
                    isUsernameValid = true
                    binding.username.editText?.error = null // Clear any previous error
                } else {
                    Log.d("SignUpActivity", "Username already exists: $username")
                    isUsernameValid = false
                    binding.username.editText?.error = "Username already exists"
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Log.e("SignUpActivity", "Error checking username availability: ${t.localizedMessage}")
                isUsernameValid = false
                binding.username.editText?.error = "Error checking username"
            }
        })
    }
    private fun registerUser(user: User) {
        Log.d("SignUpActivity", "Registering user: ${user.username}")
        apiService.registerUser(user).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Log.d("SignUpActivity", "Registration successful for user: ${user.username}")
                    Toast.makeText(this@SignUpActivity, "Check your email for OTP", Toast.LENGTH_SHORT).show()

                    // Save username in SharedPreferences
                    user.username?.let { saveUsername(it) }
                    // Start OTP verification activity with the registered email
                    val intent = Intent(this@SignUpActivity, OtpActivity::class.java)
                    intent.putExtra("email", user.email) // Pass email to OTP activity
                    startActivity(intent)
                    finish()
                } else {
                    Log.d("SignUpActivity", "Registration failed with status code: ${response.code()}")
                    Toast.makeText(this@SignUpActivity, "Registration failed", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@SignUpActivity, "Registration failed: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        })
    }
    private fun saveUsername(username: String) {
        val sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("username", username)
        editor.apply()
    }*/
}




