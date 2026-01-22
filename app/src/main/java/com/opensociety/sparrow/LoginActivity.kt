package com.opensociety.sparrow

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.util.Log
import android.view.MotionEvent
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.opensociety.sparrow.databinding.ActivityLoginBinding
import com.opensociety.sparrow.Models.LoginRequest
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.TokenManager
import com.google.firebase.messaging.FirebaseMessaging
import com.opensociety.sparrow.password.EmailActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

// LoginActivity.kt
@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {
    @Inject
    lateinit var apiService: ApiService
    private val binding by lazy {
        ActivityLoginBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize TokenManager instead of RetrofitInstance
        TokenManager.init(applicationContext)

        enableEdgeToEdge()
        setContentView(binding.root)

        binding.forgetPassword.setOnClickListener {
            // Start the EmailActivity
            val intent = Intent(this, EmailActivity::class.java)
            startActivity(intent)
        }

        binding.skipText.setOnClickListener {
            // Start the EmailActivity
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
        }
        binding.loginBtn.setOnClickListener {
            // Trim leading and trailing spaces
            val loginInput = binding.phoneNumberInput.text.toString().trim()
            val loginDetail = if (loginInput.startsWith("+91") && loginInput.length == 13) {
                loginInput
            } else {
                loginInput // for future compatibility (e.g., if username login used)
            }
            val password = binding.passwordInput.text.toString().trim()

            if (loginDetail.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val medium = if (isPhoneNumber(loginDetail)) "phoneNumber" else "userName"

                // Get the FCM token
                FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val fcmToken = task.result
                        Log.d("LoginActivity", "Login request: $fcmToken")
                        val loginRequest = LoginRequest(
                            loginDetail = loginDetail,
                            password = password,
                            medium = medium,
                            fcmToken = fcmToken
                        )
                        Log.d("LoginActivity", "Login request: $loginRequest")
                        performLogin(loginRequest)
                    } else {
                        Log.e("LoginActivity", "Failed to retrieve FCM token")
                        Toast.makeText(
                            this,
                            "Failed to retrieve FCM token",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
        // Handle sign-up button click
        binding.signUpBtn.setOnClickListener {
            val intent = Intent(this, com.opensociety.sparrow.onboard.SignUpActivity::class.java)
            startActivity(intent)
        }
        // Handle forget password button click
        binding.forgetPassword.setOnClickListener {
            val intent = Intent(this, EmailActivity::class.java)
            startActivity(intent)
        }
// Prefill with +91 and restrict input after it
        binding.phoneNumberInput.apply {
            setText("+91")
            setSelection(text.length)

            // Allow only digits after +91
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    if (s == null) return

                    // Ensure +91 is always at the start
                    if (!s.startsWith("+91")) {
                        setText("+91")
                        setSelection(text.length)
                        return
                    }

                    // Trim any characters beyond +91XXXXXXXXXX (13 chars total)
                    if (s.length > 13) {
                        val trimmed = s.substring(0, 13)
                        setText(trimmed)
                        setSelection(trimmed.length)
                    }

                    // Remove non-digit characters after +91
                    val digitsOnly = s.substring(3).replace("[^\\d]".toRegex(), "")
                    val newText = "+91$digitsOnly"
                    if (newText != s.toString()) {
                        setText(newText)
                        setSelection(newText.length)
                    }
                }
            })
        }

    }

    private fun isPhoneNumber(input: String): Boolean {
        return input.matches(Regex("^\\+?[0-9]{10,13}\$"))
    }


    private fun performLogin(loginRequest: LoginRequest) {
        lifecycleScope.launch {
            try {
                Log.d("LoginActivity", "Sending login request: $loginRequest")
                val response = apiService.login(loginRequest)
                Log.d("LoginActivity", "Response received: $response")

                if (response.isSuccessful && response.body()?.jwt != null) {
                    val jwtToken = response.body()?.jwt
                    val refreshToken = response.body()?.refereshtoken
                    Log.d(
                        "LoginActivity",
                        "Login successful, token: $jwtToken, refreshToken: $refreshToken"
                    )
                    saveTokens(jwtToken, refreshToken)
                    startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                    finish()
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = parseErrorMessage(errorBody)

                    Log.e("LoginActivity", "Login failed: $errorMessage")
                    Toast.makeText(this@LoginActivity, errorMessage, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e("LoginActivity", "Error during login: ${e.localizedMessage}")
                Toast.makeText(
                    this@LoginActivity,
                    "Error: ${e.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun parseErrorMessage(jsonString: String?): String {
        return try {
            if (jsonString == null) return "Login failed. Please try again."
            val json = JSONObject(jsonString)
            json.optString("message", "Login failed. Please try again.")
        } catch (e: Exception) {
            Log.e("LoginActivity", "Error parsing error message: ${e.localizedMessage}")
            "Login failed. Please try again."
        }
    }

    private fun saveTokens(jwtToken: String?, refreshToken: String?) {
        // Use TokenManager to save tokens
        if (jwtToken != null && refreshToken != null) {
            TokenManager.saveToken(jwtToken, refreshToken)
            Log.d("LoginActivity", "Tokens saved: jwtToken: $jwtToken, refreshToken: $refreshToken")
        }
    }
}





