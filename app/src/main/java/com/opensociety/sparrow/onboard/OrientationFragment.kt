package com.opensociety.sparrow.onboard

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.FragmentGetGenderBinding
import com.opensociety.sparrow.databinding.FragmentOrientationBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OrientationFragment : Fragment() {

    private lateinit var binding: FragmentOrientationBinding
    private val viewModel: SignUpViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentOrientationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View, savedInstanceState: Bundle?
    ) {

        // Initialize views
       val radioGroupGender = binding.radioGroupGender
        val nextButton = binding.nextButton

        radioGroupGender.setOnCheckedChangeListener { _, checkedId ->
            for (i in 0 until radioGroupGender.childCount) {
                val radioButton = radioGroupGender.getChildAt(i) as RadioButton
                // Set text color back to the original color (colorButton)
                radioButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorButton))
            }

            // If a radio button is selected, change its text color to white
            val selectedRadioButton = view.findViewById<RadioButton>(checkedId)
            selectedRadioButton.setTextColor(Color.WHITE)
        }
        // Handle Next button click
        nextButton.setOnClickListener {
            // Get selected orientation
            val selectedOptionId = radioGroupGender.checkedRadioButtonId
            if (selectedOptionId != -1) {
                val selectedRadioButton = view.findViewById<RadioButton>(selectedOptionId)
                val selectedOrientation = selectedRadioButton.text.toString()

                // Save the selected orientation
                PreferencesHelper.saveData(requireContext(), "user_orientation", selectedOrientation)
                // Save current fragment to SharedPreferences
                val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                sharedPreferences.edit().putString("last_visited_fragment", "orientationFragment").apply()
                findNavController().navigate(R.id.action_orientationFragment_to_getBioFragment)
            } else {
                // Show a message if no option is selected
                Toast.makeText(requireContext(), "Please select an orientation", Toast.LENGTH_SHORT).show()
            }
        }

    }
}
