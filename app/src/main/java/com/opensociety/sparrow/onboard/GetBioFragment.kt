package com.opensociety.sparrow.onboard

import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.FragmentGetBioBinding
import com.opensociety.sparrow.databinding.FragmentOrientationBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GetBioFragment : Fragment() {

    private lateinit var binding: FragmentGetBioBinding
    private val viewModel: SignUpViewModel by activityViewModels()
    private val wordLimit = 50

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentGetBioBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(
        view: View, savedInstanceState: Bundle?
    ) {

       val textInput = binding.textInput
        val wordCount = binding.wordCount
       val continueButton = binding.nextButton

        // Add a listener for keyboard visibility
        binding.root.viewTreeObserver.addOnGlobalLayoutListener {
            val rect = Rect()
            binding.root.getWindowVisibleDisplayFrame(rect)
            val screenHeight = binding.root.rootView.height
            val keypadHeight = screenHeight - rect.bottom

            if (keypadHeight > screenHeight * 0.101) {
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
        // Track word count
        textInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val words = s.toString().trim().split("\\s+".toRegex())
                val wordCountValue = words.filter { it.isNotEmpty() }.size

                if (wordCountValue > wordLimit) {
                    // Trim extra words if limit exceeded
                    textInput.setText(words.take(wordLimit).joinToString(" "))
                    textInput.setSelection(textInput.text.length)
                }

                // Update word count display
                wordCount.text = "$wordCountValue/$wordLimit words"
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Save bio and navigate to the next fragment
        continueButton.setOnClickListener {
            val bio = textInput.text.toString().trim()
            if (bio.isNotEmpty()) {
                PreferencesHelper.saveData(requireContext(), "user_bio", bio)

                val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                sharedPreferences.edit().putString("last_visited_fragment", "getbioFragment").apply()
                // Navigate to InterestFragment
                findNavController().navigate(R.id.action_getBioFragment_to_loveLangFragment)
            } else {
                Toast.makeText(requireContext(), "Bio cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }

    }
}

