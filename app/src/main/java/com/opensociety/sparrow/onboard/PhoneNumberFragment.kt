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
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.FragmentEmailBinding
import com.opensociety.sparrow.databinding.FragmentPhoneNumberBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PhoneNumberFragment : Fragment() {
    private lateinit var binding: FragmentPhoneNumberBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentPhoneNumberBinding.inflate(inflater, container, false)
        Log.d("PhoneNumberFragment", "onCreateView called")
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
        binding.nextButton.setOnClickListener {
            val phoneNumber = binding.phoneNumberEditText.text.toString()

            // Ensure the phone number starts with +91 if not present
            val formattedPhoneNumber = if (phoneNumber.startsWith("+91")) {
                phoneNumber
            } else {
                "+91$phoneNumber"
            }

            // Validate the phone number (ensure it's 10 digits after +91)
            if (formattedPhoneNumber.length == 13) {

                UserHelper.phoneNumber = formattedPhoneNumber
                // Navigate to the next fragment
                findNavController().navigate(R.id.action_phonenumberFragment_to_getCollegeFragment)
            } else {
                // Show an error if the phone number is invalid
                Toast.makeText(
                    context,
                    "Please enter a valid 10-digit phone number",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        return binding.root
    }
}
