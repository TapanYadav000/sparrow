package com.opensociety.sparrow.onboard

import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.firebase.messaging.FirebaseMessaging
import com.opensociety.sparrow.Models.User
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.collegename.CollegeInfo
import com.opensociety.sparrow.databinding.FragmentPasswordBinding
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject


@AndroidEntryPoint
class PasswordFragment : Fragment() {

    private lateinit var binding: FragmentPasswordBinding
    private val viewModel: SignUpViewModel by activityViewModels()

    @Inject
    lateinit var apiService: ApiService

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentPasswordBinding.inflate(inflater, container, false)
        Log.d("PasswordFragment", "onCreateView: Fragment view is being created")
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d("PasswordFragment", "onViewCreated: Fragment view created successfully")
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
            val password = binding.passInput.text.toString().trim()

            Log.d("PasswordFragment", "onViewCreated: Next button clicked with password: $password")
            if (password.length >= 6) {

                val username = UserHelper.username
                val firstName = UserHelper.firstName
                val lastName = UserHelper.lastName
                val phoneNumber = UserHelper.phoneNumber
                val collegeName = UserHelper.collegeName
                val collegeId = UserHelper.collegeId
                val collegeCity = UserHelper.collegeCity

                Log.d("PasswordFragment", "onViewCreated: Username: $username, Phone: $phoneNumber")


                if (username != null && firstName != null && lastName != null && phoneNumber != null &&
                    collegeName != null && collegeId != null && collegeCity != null) {
                    fetchAndLogFCMToken { fcmToken ->
                        val collegeInfo = CollegeInfo(
                            name = collegeName,
                            id = collegeId,
                            city = collegeCity
                        )

                        val user = User(
                            username = username,
                            first_name = firstName,
                            last_name = lastName,
                            password = password,
                            fcmToken = fcmToken,
                            phoneNumber = phoneNumber,
                            college = collegeInfo
                        )
                        Log.d("PasswordFragment", "onViewCreated: Creating user object: $user")
                        triggerApi(user)
                    }
                } else {
                    Log.e("PasswordFragment", "onViewCreated: Missing user details")
                    Toast.makeText(context, "Missing user details", Toast.LENGTH_SHORT).show()
                }
            } else {
                binding.passInput.error = "Password must be at least 6 characters"
            }
        }
    }
    // Function to fetch and log the FCM token
    private fun fetchAndLogFCMToken(callback: (String?) -> Unit) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                Log.d("FCM Token", "FCM token: $token")
                callback(token)
            } else {
                Log.e("FCM Token", "Error retrieving FCM token", task.exception)
                callback(null) // Proceed with null token if unable to fetch
            }
        }
    }
    // Correct placement of the triggerApi function
    private fun triggerApi(user: User) {
        Log.d("PasswordFragment", "triggerApi: Triggering API call for user: $user")

        apiService.registerUser(user).enqueue(object : Callback<Unit> {
            override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                if (response.isSuccessful) {
                    Log.d("PasswordFragment", "triggerApi: API call successful")

                    val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                    sharedPreferences.edit().putString("last_visited_fragment", "passwordFragment").apply()

                    findNavController().navigate(R.id.action_passwordFragment_to_getOtpFragment)
                } else {
                    // Log HTTP status code and error details
                    Log.e(
                        "PasswordFragment", "triggerApi: API call error - HTTP ${response.code()}, " +
                                "Message: ${response.message()}, Error Body: ${response.errorBody()?.string()}"
                    )
                    Toast.makeText(
                        context, "Error Try Again",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<Unit>, t: Throwable) {
                Log.e("PasswordFragment", "triggerApi: API call failed", t)
//                Toast.makeText(context, "API call failed: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}


