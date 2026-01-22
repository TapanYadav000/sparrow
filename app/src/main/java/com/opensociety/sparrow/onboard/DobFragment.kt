package com.opensociety.sparrow.onboard

import android.content.Context
import android.graphics.Rect
import android.icu.util.Calendar
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.DatePicker
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.FragmentDobBinding
import com.opensociety.sparrow.databinding.FragmentGetNameBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DobFragment : Fragment() {
    private lateinit var binding: FragmentDobBinding
    private val viewModel: SignUpViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentDobBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(
        view: View, savedInstanceState: Bundle?
    ){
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
        val datePicker = binding.datePicker
        val nextButton = binding.nextButton

      //  Add a listener to update the age in real-time as user changes the DatePicker
                datePicker.setOnDateChangedListener { _, year, month, dayOfMonth ->
                    Log.d("DOBFragment", "Date changed: $dayOfMonth/${month + 1}/$year")
                    val age = calculateAge(year, month + 1, dayOfMonth)
//                    sparrowGreet.text = "Don’t worry, we won’t tell anyone you're actually $age."
                    Log.d("DOBFragment", "Calculated age: $age")
                }

        nextButton.setOnClickListener {
            val day = datePicker.dayOfMonth
            val month = datePicker.month + 1
            val year = datePicker.year
            val dob = "$day/$month/$year"

            PreferencesHelper.saveData(requireContext(), "user_dob", dob)

            val age = calculateAge(year, month, day)
            Log.d("DOBFragment", "Age before navigating: $age")

            // Check if the age is less than 18, and prevent proceeding if true
            if (age < 18) {
                // Show a message and prevent navigation
                Toast.makeText(context, "You must be at least 18 years old to proceed.", Toast.LENGTH_SHORT).show()
                Log.d("DOBFragment", "Age is less than 18. Navigation blocked.")
                return@setOnClickListener
            }

            // Update the TextView with the calculated age
//            sparrowGreet.text = "Don’t worry, we won’t tell anyone you're actually $age."

            // Retrieve all saved data and send it to API
            val name = PreferencesHelper.getData(requireContext(), "user_name")
            val gender = PreferencesHelper.getData(requireContext(), "user_gender")

            val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
            sharedPreferences.edit().putString("last_visited_fragment", "dobFragment").apply()

            // Navigate to the next fragment
            findNavController().navigate(R.id.action_dobFragment_to_getGenderFragment)
            // You can send the data to your API here
//            Toast.makeText(context, "Name: $name, Gender: $gender, DOB: $dob", Toast.LENGTH_LONG).show()
        }

    }
    private fun calculateAge(year: Int, month: Int, day: Int): Int {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val currentMonth = Calendar.getInstance().get(Calendar.MONTH) + 1
        val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)

        var age = currentYear - year
        if (currentMonth < month || (currentMonth == month && currentDay < day)) {
            age-- // Adjust age if the birthday hasn't occurred yet this year
        }
        return age
    }
}
