package com.opensociety.sparrow.onboard

import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.opensociety.sparrow.R
import com.opensociety.sparrow.adapters.CollegeAdapter
import com.opensociety.sparrow.api.RetrofitInstance
import com.opensociety.sparrow.collegename.CollegeInfo
import com.opensociety.sparrow.collegename.CollegeRequest
import com.opensociety.sparrow.databinding.FragmentGetCollegeBinding
import com.opensociety.sparrow.databinding.FragmentInterestBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class GetCollegeFragment : Fragment() {

    private lateinit var binding: FragmentGetCollegeBinding
    private val viewModel: SignUpViewModel by activityViewModels()
    private lateinit var collegeAdapter: CollegeAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d("GetCollegeFragment", "onCreateView called")
        binding = FragmentGetCollegeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("GetCollegeFragment", "onViewCreated called")
        binding.suggestionsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        Log.d("GetCollegeFragment", "RecyclerView initialized with LinearLayoutManager")

        // Add a listener for keyboard visibility
//        binding.root.viewTreeObserver.addOnGlobalLayoutListener {
//            val rect = Rect()
//            binding.root.getWindowVisibleDisplayFrame(rect)
//            val screenHeight = binding.root.rootView.height
//            val keypadHeight = screenHeight - rect.bottom
//
//            if (keypadHeight > screenHeight * 0.15) {
//                // Keyboard is visible, adjust the button and sparrow_greet position
//                val translationValue = -keypadHeight.toFloat()
//                binding.nextButton.translationY = translationValue
////                binding.sparrowGreet.translationY = translationValue
//            } else {
//                // Keyboard is hidden, reset the positions
//                binding.nextButton.translationY = 0f
////                binding.sparrowGreet.translationY = 0f
//            }
//        }
        // TextWatcher to trigger college search as user types
        binding.collegeInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!s.isNullOrEmpty() && s.length >= 3) {
                    Log.d("GetCollegeFragment", "Searching colleges for query: $s")
                    searchColleges(s.toString())
                } else {
                    Log.d("GetCollegeFragment", "Query too short or empty. Hiding RecyclerView")
                    binding.suggestionsRecyclerView.visibility = View.GONE
                }
            }
        })

        // OnClickListener for Next button
        binding.nextButton.setOnClickListener {
            Log.d("GetCollegeFragment", "Next button clicked")
            val selectedCollege = collegeAdapter.getSelectedCollege()
            Log.d("GetCollegeFragment", "Selected college in fragment: ${selectedCollege?.name}")

            if (selectedCollege != null) {
                Log.d("GetCollegeFragment", "Selected college: ${selectedCollege.name} (ID: ${selectedCollege.id})")
//                postSelectedCollege(selectedCollege.name, selectedCollege.id , selectedCollege.city)
                UserHelper.collegeName = selectedCollege.name
                UserHelper.collegeId = selectedCollege.id
                UserHelper.collegeCity = selectedCollege.city
                findNavController().navigate(R.id.action_getCollegeFragment_to_passwordFragment)
            } else {
                Log.w("GetCollegeFragment", "No college selected. Showing toast.")
                Toast.makeText(requireContext(), "Please select a college!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun searchColleges(query: String) {
        lifecycleScope.launch {
            Log.d("GetCollegeFragment", "Starting search for colleges with query: $query")
            try {
                val response = withContext(Dispatchers.IO) {
                    Log.d("GetCollegeFragment", "Making API call to search colleges")
                    RetrofitInstance.provideApiService(RetrofitInstance.provideRetrofit())
                        .searchColleges(query)
                }

                val colleges = response.data
                Log.d("GetCollegeFragment", "Received ${colleges.size} colleges from API")
                if (colleges.isNotEmpty()) {
                    collegeAdapter = CollegeAdapter(colleges, requireContext()) { selectedCollege ->
                        Log.d("GetCollegeFragment", "College selected: ${selectedCollege.name}")
                        Log.d("GetCollegeFragment", "API Response: ${response.data}")
                        // Set the selected college name to the EditText
//                        binding.collegeInput.setText(selectedCollege.name)
//                        binding.collegeInput.setSelection(selectedCollege.name.length) // Move the cursor to the end
                    }
                    binding.suggestionsRecyclerView.adapter = collegeAdapter
                    binding.suggestionsRecyclerView.visibility = View.VISIBLE
                } else {
                    Log.d("GetCollegeFragment", "No colleges found for query: $query")
                    binding.suggestionsRecyclerView.visibility = View.GONE
                }
            } catch (e: Exception) {
                Log.e("GetCollegeFragment", "Error searching colleges", e)
            }
        }
    }

    private fun postSelectedCollege(name: String, id: String, city: String) {
        if (id.isNullOrEmpty()) {
            Log.e("GetCollegeFragment", "Empty Id")
            Toast.makeText(requireContext(), "Invalid college selection. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }
        if (city.isNullOrEmpty()) {
            Log.e("GetCollegeFragment", "Empty City")
            Toast.makeText(requireContext(), "Invalid college selection. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            Log.d("GetCollegeFragment", "Posting selected college: $name (ID: $id, City: $city)")

            try {
                // Create the request object with the additional city field
                val collegeRequest = CollegeRequest(
                    CollegeInfo(
                        name = name,
                        id = id,
                        city = city
                    )
                )

                val response = withContext(Dispatchers.IO) {
                    Log.d("GetCollegeFragment", "Making API call to post selected college")
                    RetrofitInstance.provideApiService(RetrofitInstance.provideRetrofit())
                        .addCollege(collegeRequest)
                }

                if (response.status == "success") {
                    Log.d("GetCollegeFragment", "College posted successfully")
                    val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                    sharedPreferences.edit().putString("last_visited_fragment", "getcollegeFragment").apply()
                    sharedPreferences.edit().apply {
                        putBoolean("onboardingComplete", true)  // Set onboarding as complete
                    }.apply()
                    Log.d("GetCollegeFragment", "SharedPreferences updated. Navigating to ConfirmationFragment")
                    // Navigate to the confirmation fragment if successful
                    findNavController().navigate(R.id.action_getCollegeFragment_to_confirmationFragment)
                } else {
                    Log.w("GetCollegeFragment", "Failed to save college. Showing toast.")
                    Toast.makeText(requireContext(), "Failed to save college", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("GetCollegeFragment", "Error posting college", e)
            }
        }
    }
//    private fun navigateToConfirmationFragment() {
//        val fragmentTransaction = parentFragmentManager.beginTransaction()
//        fragmentTransaction.replace(R.id.fragmentRegister, ConfirmationFragment())
//        fragmentTransaction.addToBackStack(null)
//        fragmentTransaction.commit()
//    }
}

