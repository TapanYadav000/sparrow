package com.opensociety.sparrow.onboard

import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.FragmentEmailBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EmailFragment : Fragment() {
    private lateinit var binding: FragmentEmailBinding
    private val viewModel: SignUpViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        Log.d("EmailFragment", "onCreateView called")
        binding = FragmentEmailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("EmailFragment", "onViewCreated called")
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

        binding.nextButton.setOnClickListener {
            val email = binding.emailInput.text.toString().trim()
            Log.d("EmailFragment", "Entered email: $email")
            if (Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                // Store the email in UserHelper
                UserHelper.email = email
                Log.d("EmailFragment", "Valid email, storing in UserHelper")

                val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                sharedPreferences.edit().putString("last_visited_fragment", "emailFragment").apply()

                findNavController().navigate(R.id.action_emailFragment_to_getPhotoFragment)
                Log.d("EmailFragment", "Navigating to PhoneNumberFragment")
            } else {
                binding.emailInput.error = "Enter a valid email"
                Log.d("EmailFragment", "Invalid email, showing error")
            }
        }
    }
}
