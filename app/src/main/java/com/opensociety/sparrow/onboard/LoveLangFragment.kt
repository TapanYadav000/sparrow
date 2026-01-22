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
import com.opensociety.sparrow.databinding.FragmentGetBioBinding
import com.opensociety.sparrow.databinding.FragmentLoveLangBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoveLangFragment : Fragment() {
    private lateinit var binding: FragmentLoveLangBinding
    private val viewModel: SignUpViewModel by activityViewModels()
    private val selectedLoveLanguages = mutableSetOf<String>()

    private val roastLines = mapOf(
        "Words Of Affirmations" to "So, do you need affirmations every 5 minutes or just once a day to stay alive?\uD83E\uDD14\uD83D\uDCAC⏰",
        "Quality Time" to "So, you need constant attention to feel alive? How cute.\uD83E\uDD7A\uD83D\uDC81\u200D♂\uFE0F",
        "Physical Touch" to "So, you’re saying hugs are non-negotiable? Bold.  \uD83E",
        "Acts of Service" to "Oh, you just want someone to do the hard work while you relax? Classic move.😏",
        "Receiving Gifts" to "Nothing says love like a well-wrapped bribe. \uD83D\uDE0E\uD83D\uDE44"
    )


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLoveLangBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View, savedInstanceState: Bundle?
    ) {

        val radioGroup = binding.radioGroupLovelang
        val nextButton = binding.nextButton

        // Add listeners to all radio buttons
        val radioButtons = listOf(
           binding.radiowordsOffAfirmation,
           binding.radioQualityTime,
           binding.radioPhysicalTouch,
           binding.radioActsofService,
           binding.radioReceivingGifts
        )

        // Set listener for the radio group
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

        radioButtons.forEach { radioButton ->
            radioButton.setOnClickListener {
                // Update the selected love language set
                selectedLoveLanguages.clear()
                selectedLoveLanguages.add(radioButton.text.toString())

                // Update the sparrowGreet TextView with the roast line
                val selectedLanguage = radioButton.text.toString()
                binding.sparrowGreet.text = roastLines[selectedLanguage]
            }
        }

        // Next button functionality
        nextButton.setOnClickListener {
            if (selectedLoveLanguages.isNotEmpty()) {
                // Save data in preferences
                PreferencesHelper.saveData(
                    requireContext(),
                    "user_lovelang",
                    selectedLoveLanguages.joinToString(",")
                )
                // Save current fragment to SharedPreferences
                val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                sharedPreferences.edit().putString("last_visited_fragment", "lovelangFragment").apply()
                // Navigate to InterestFragment
                findNavController().navigate(R.id.action_loveLangFragment_to_getPersonalityFragment)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Please select at least one love language.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    }
}
