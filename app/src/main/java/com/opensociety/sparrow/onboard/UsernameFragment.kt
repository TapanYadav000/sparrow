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
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.FragmentUsernameBinding
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

@AndroidEntryPoint
class UsernameFragment : Fragment() {
    private lateinit var binding: FragmentUsernameBinding
    private val viewModel: SignUpViewModel by activityViewModels()


    @Inject
    lateinit var apiService: ApiService
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentUsernameBinding.inflate(inflater, container, false)
        return binding.root

    }

    // This is called after the view has been created
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Add a listener for keyboard visibility
        binding.root.viewTreeObserver.addOnGlobalLayoutListener {
            val rect = Rect()
            binding.root.getWindowVisibleDisplayFrame(rect)
            val screenHeight = binding.root.rootView.height
            val keypadHeight = screenHeight - rect.bottom

            if (keypadHeight > screenHeight * 0.15) {
                // Keyboard is visible, adjust the button position
                // Keyboard is visible, adjust the button and sparrow_greet position
                val translationValue = -keypadHeight.toFloat()
                binding.nextButton.translationY = translationValue
            } else {
                // Keyboard is hidden, reset the button position
                binding.nextButton.translationY = 0f

            }
        }

        // Username input field text watcher
        binding.usernameInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(charSequence: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(editable: Editable?) {
                val username = editable.toString().trim()
                if (username.length >= 4) {
                    // Trigger the API call to check username availability
                    checkUsernameAvailability(username)
                } else {
                    // Reset the indicator if username is less than 4 characters
                    binding.usernameStatus.text = "Enter at least 4 characters"
                    binding.usernameStatus.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.darker_gray))
                    binding.usernameError.visibility = View.VISIBLE
                    isUsernameValid = false
                }
            }
        })


        binding.nextButton.setOnClickListener {
            val username = binding.usernameInput.text.toString().trim()
            if (username.length >= 4 && isUsernameValid) {
                // Store the username in UserHelper
                UserHelper.username = username

                // Save current fragment to SharedPreferences
                val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                sharedPreferences.edit().putString("last_visited_fragment", "usernameFragment").apply()

                findNavController().navigate(R.id.action_usernameFragment_to_PhoneNumberFragment)
            } else {
                binding.usernameInput.error = "Enter a valid username"
            }
        }
    }

    // Function to check if the username is available by making an API call
    private fun checkUsernameAvailability(username: String) {
        val request = mapOf("username" to username)

        apiService.checkUsername(request).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {

                Log.d("UsernameFragment", "API Response: ${response.code()} - ${response.message()}")

                if (response.isSuccessful) {
                    // Username is available, show green icon
                    Log.d("UsernameFragment", "Username is available: $username")
                    binding.usernameStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.green))
                    binding.usernameStatus.text = "Username is available"
                    binding.usernameInput.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_check_green, 0)
                    binding.usernameError.visibility = View.GONE
                    isUsernameValid = true
                } else {
                    // Username is already taken, show warning icon
                    Log.d("UsernameFragment", "Username already exists or error: $username, Response code: ${response.code()}")

                    binding.usernameStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.redgrad))
                    binding.usernameStatus.text = "Username is already taken"
                    binding.usernameInput.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_warning_red, 0)
                    binding.usernameError.visibility = View.VISIBLE
                    isUsernameValid = false
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                // Handle error when the API call fails
                Log.e("UsernameFragment", "Error checking username availability: ${t.localizedMessage}")
                binding.usernameStatus.text = "Failed to check username"

                binding.usernameInput.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
                binding.usernameError.visibility = View.GONE
                isUsernameValid = false
            }
        })
    }

    // Boolean to track if the username is valid
    private var isUsernameValid = false
}

