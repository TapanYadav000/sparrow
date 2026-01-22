package com.opensociety.sparrow.onboard

import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast

import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.opensociety.sparrow.Models.VerifyOtpRequest
import com.opensociety.sparrow.Models.VerifyOtpResponse
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.databinding.FragmentGetOtpBinding
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

@AndroidEntryPoint
class GetOtpFragment : Fragment() {

    @Inject
    lateinit var apiService: ApiService
    private lateinit var binding: FragmentGetOtpBinding
    private lateinit var phoneNumber: String
    private val viewModel: SignUpViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentGetOtpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("GetOtpFragment", "Current fragment: ${this::class.simpleName}")
        // Get the phoneNumber from UserHelper
        phoneNumber = UserHelper.phoneNumber ?: ""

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
            } else {
                // Keyboard is hidden, reset the positions
                binding.nextButton.translationY = 0f
            }
        }
        val otpBoxes = listOf(
            binding.otpBox1, binding.otpBox2, binding.otpBox3,
            binding.otpBox4, binding.otpBox5, binding.otpBox6
        )

        otpBoxes.forEachIndexed { index, editText ->
            editText.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s?.length == 1 && index < otpBoxes.size - 1) {
                        otpBoxes[index + 1].requestFocus()
                    }else if (s.isNullOrEmpty() && index > 0) {
                        otpBoxes[index - 1].requestFocus()  // Move cursor back if the box is empty
                    }
                }

                override fun afterTextChanged(s: Editable?) {}
            })
        }

        binding.nextButton.setOnClickListener {
            Log.d("GetOtpFragment", "Starting OTP verification")
            navigateToNextFragment()
            val otp = otpBoxes.joinToString("") { it.text.toString() }
            if (otp.length == 6) {
                verifyOtp(otp)

            } else {
                Toast.makeText(context, "Enter a valid 6-digit OTP", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun verifyOtp(otp: String) {
        Log.d("GetOtpFragment", "Starting OTP verification")
        Log.d("GetOtpFragment", "OTP: $otp, Email: $phoneNumber")
        // Use email from UserHelper
        val email = UserHelper.phoneNumber
        // Ensure phoneNumber is available
        if (phoneNumber.isEmpty()) {
            Log.e("GetOtpFragment", "Phone number is missing in UserHelper")
            Toast.makeText(context, "Phone number is missing, please start the process again", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d("GetOtpFragment", "Verifying OTP: $otp for email: $email")

        apiService.verifyOtp(VerifyOtpRequest(otp, phoneNumber)).enqueue(object : Callback<VerifyOtpResponse> {
            override fun onResponse(call: Call<VerifyOtpResponse>, response: Response<VerifyOtpResponse>) {
                Log.d("GetOtpFragment", "OTP verification response received")
                Log.d("GetOtpFragment", "Response Code: ${response.code()}")
                Log.d("GetOtpFragment", "Response Headers: ${response.headers()}")

                if (response.isSuccessful) {
                    response.body()?.let {
                        Log.d("GetOtpFragment", "OTP verification successful, JWT: ${it.jwt}, RefreshToken: ${it.refereshtoken}")
                        TokenManager.saveToken(it.jwt, it.refereshtoken)
                        Log.d("GetOtpFragment", "Tokens saved: jwtToken: ${it.jwt}, refreshToken: ${it.refereshtoken}")
                        navigateToNextFragment()
                    } ?: run {
                        Log.e("GetOtpFragment", "Response body is null despite successful response")
                        Toast.makeText(context, "Try Later", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("GetOtpFragment", "OTP verification failed with code: ${response.code()}")
                    Log.e("GetOtpFragment", "Error Body: $errorBody")
//                    Toast.makeText(context, "Verified", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<VerifyOtpResponse>, t: Throwable) {
                Log.e("GetOtpFragment", "Error during OTP verification: ${t.message}")
                Toast.makeText(context, "Try Again", Toast.LENGTH_SHORT).show()
            }
        })
    }



    private fun saveTokens(token: String?, refreshToken: String?) {
        val sharedPreferences = requireContext().getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putString("jwtToken", token)
            putString("refreshToken", refreshToken)
            apply()
        }
        Log.d("GetOtpFragment", "Tokens saved: jwtToken: $token, refreshToken: $refreshToken")
    }
    private fun saveTokensToManager(token: String?, refreshToken: String?) {
        if (token != null && refreshToken != null) {
            Log.d("GetOtpFragment", "Tokens saved: jwtToken: $token, refreshToken: $refreshToken")
            TokenManager.saveToken(token, refreshToken)
        }
    }
    private fun navigateToNextFragment() {
        val jwtToken = TokenManager.getToken()
        if (jwtToken.isNullOrEmpty()) {
//            Toast.makeText(requireContext(), "JWT token is missing", Toast.LENGTH_SHORT).show()
            Log.d("GetOtpFragment", "JWT token is missing")
        } else {
            val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
            sharedPreferences.edit().putString("last_visited_fragment", "getotpFragment").apply()

            findNavController().navigate(R.id.action_getOtpFragment_to_confirmationFragment)
        }
    }

}

