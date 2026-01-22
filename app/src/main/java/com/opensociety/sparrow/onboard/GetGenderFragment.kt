package com.opensociety.sparrow.onboard

import android.content.Context
import android.graphics.Color
import android.graphics.Rect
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
import com.opensociety.sparrow.databinding.FragmentDobBinding
import com.opensociety.sparrow.databinding.FragmentGetGenderBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GetGenderFragment : Fragment() {
    private lateinit var binding: FragmentGetGenderBinding
    private val viewModel: SignUpViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentGetGenderBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(
        view: View, savedInstanceState: Bundle?
    ){

        val radioGroupGender = binding.radioGroupGender
        val nextButton = binding.nextButton
        // Set listener for the radio group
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
        nextButton.setOnClickListener {
            val selectedGenderId = radioGroupGender.checkedRadioButtonId
            if (selectedGenderId != -1) {
                val selectedGender = view.findViewById<RadioButton>(selectedGenderId).text.toString()

                PreferencesHelper.saveData(requireContext(), "user_gender", selectedGender)

                val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                sharedPreferences.edit().putString("last_visited_fragment", "getgenderFragment").apply()

                // Navigate to the next fragment
                findNavController().navigate(R.id.action_getGenderFragment_to_orientationFragment)
            } else {
                Toast.makeText(context, "Please select a gender", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
