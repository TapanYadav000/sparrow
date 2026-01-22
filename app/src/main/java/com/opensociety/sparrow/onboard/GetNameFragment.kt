package com.opensociety.sparrow.onboard

import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.FragmentGetNameBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GetNameFragment : Fragment() {

    private lateinit var binding: FragmentGetNameBinding
    private val viewModel: SignUpViewModel by activityViewModels() // Share the ViewModel with activity
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentGetNameBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(
        view: View, savedInstanceState: Bundle?
    ){

        val firstnameEditText = binding.firstnameInput
        val lastnameEditText = binding.lastnameInput
        val nextButton = binding.nextButton
        Log.d("NavController", "Current destination: ${findNavController().currentDestination?.id}")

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
//                binding.sparrowGreet.translationY = translationValue
            } else {
                // Keyboard is hidden, reset the button position
                binding.nextButton.translationY = 0f
//                binding.sparrowGreet.translationY = 0f
            }
        }

        nextButton.setOnClickListener {
            val firstname = firstnameEditText.text.toString()
            val lastname = lastnameEditText.text.toString()
            if (firstname.isNotEmpty() && lastname.isNotEmpty()) {
                PreferencesHelper.saveData(requireContext(), "first_name", firstname)
                PreferencesHelper.saveData(requireContext(), "last_name", lastname)
                UserHelper.firstName = firstname
                UserHelper.lastName = lastname
                // Log and navigate to the next fragment (DobFragment)
                Log.d("GetNameFragment", "Name entered: $firstname $lastname")
                val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                sharedPreferences.edit().putString("last_visited_fragment", "getnameFragment").apply()

                // Navigate to the next fragment
                findNavController().navigate(R.id.action_getNameFragment_to_usernameFragment)
            } else {
                Toast.makeText(context, "Please enter your name", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
