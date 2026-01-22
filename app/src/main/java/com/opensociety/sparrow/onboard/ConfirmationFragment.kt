package com.opensociety.sparrow.onboard

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import com.opensociety.sparrow.HomeActivity
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.FragmentConfirmationBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ConfirmationFragment : Fragment() {

    private lateinit var binding: FragmentConfirmationBinding
    private val viewModel: SignUpViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentConfirmationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set the congratulations message and humorous line
        binding.textViewCongrats.text = "You're all set, Superstar! 💫"
//        binding.textViewHumor.text = "Now go swipe right on life... and maybe on some cute profiles 😉"

        // Set up continue button
        binding.continueButton.setOnClickListener {
            // Navigate to HomeActivity
            val intent = Intent(requireContext(), HomeActivity::class.java)
            startActivity(intent)
            requireActivity().finish() // Optional: Finish the current activity (ConfirmationFragment) to clear the stack
        }
    }
}

