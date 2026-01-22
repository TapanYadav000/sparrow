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
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.FragmentGetPersonalityBinding
import com.opensociety.sparrow.databinding.FragmentLoveLangBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GetPersonalityFragment : Fragment() {

    private lateinit var binding: FragmentGetPersonalityBinding
    private val viewModel: SignUpViewModel by activityViewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentGetPersonalityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View, savedInstanceState: Bundle?
    ) {


        // Find views
        val continueButton = binding.nextButton
        val radioGroup = binding.radioGroupGender

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            for (i in 0 until radioGroup.childCount) {
                val radioButton = radioGroup.getChildAt(i) as RadioButton
                // Set text color back to the original color (colorButton)
                radioButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorButton))
            }

            // If a radio button is selected, change its text color to white
            val selectedRadioButton = view.findViewById<RadioButton>(checkedId)
            selectedRadioButton.setTextColor(Color.WHITE)
        }
        // Set click listener for continue button
        continueButton.setOnClickListener {
            val selectedRadioButtonId = radioGroup.checkedRadioButtonId
            val selectedPersonality = when (selectedRadioButtonId) {
                R.id.radioINTJ -> "INTJ"
                R.id.radioESFJ -> "ESFJ"
                R.id.radioENTJ -> "ENTJ"
                R.id.radioENTP -> "ENTP"
                R.id.radioINFJ -> "INFJ"
                R.id.radioISTJ -> "ISTJ"
                R.id.radioENFP -> "ENFP"
//                R.id.radioENFP -> "ENFP"
//                R.id.radioISTJ -> "ISTJ"
//                R.id.radioISFJ -> "ISFJ"
//                R.id.radioESTJ -> "ESTJ"
//                R.id.radioESFJ -> "ESFJ"
//                R.id.radioISTP -> "ISTP"
//                R.id.radioISFP -> "ISFP"
//                R.id.radioESTP -> "ESTP"
//                R.id.radioESFP -> "ESFP"
                else -> null
            }

            // Save the selected personality type in SharedPreferences
            selectedPersonality?.let {
                PreferencesHelper.saveData(requireContext(), "user_personality", it)
            }

            val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
            sharedPreferences.edit().putString("last_visited_fragment", "getpersonalityFragment").apply()
            // Navigate to the InterestFragment
            findNavController().navigate(R.id.action_getPersonalityFragment_to_interestFragment)
        }

    }

//    private fun navigateToInterestFragment() {
//        val transaction = requireActivity().supportFragmentManager.beginTransaction()
//        transaction.replace(R.id.fragmentRegister, InterestFragment())
//        transaction.addToBackStack(null)
//        transaction.commit()
//    }
}
