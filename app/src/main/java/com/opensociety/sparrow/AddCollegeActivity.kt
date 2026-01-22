package com.opensociety.sparrow

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.opensociety.sparrow.adapters.CollegeAdapter
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.RetrofitInstance
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.collegename.AddCollegeRequest
import com.opensociety.sparrow.collegename.CollegeInfo
import com.opensociety.sparrow.collegename.CollegeRequest
import com.opensociety.sparrow.databinding.ActivityAddCollegeBinding
import com.opensociety.sparrow.onboard.SignUpViewModel
import com.opensociety.sparrow.onboard.UserHelper
import com.opensociety.sparrow.profile.EditProfileActivity
import com.opensociety.sparrow.tokens.RefreshTokenRequest
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class AddCollegeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddCollegeBinding
    private val viewModel: SignUpViewModel by viewModels()
    private lateinit var collegeAdapter: CollegeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCollegeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d("AddCollegeActivity", "onCreate called")

        // Setup RecyclerView
        binding.suggestionsRecyclerView.layoutManager = LinearLayoutManager(this)

        // TextWatcher for college search
        binding.collegeInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!s.isNullOrEmpty() && s.length >= 3) {
                    Log.d("AddCollegeActivity", "Searching colleges for query: $s")
                    searchColleges(s.toString())
                } else {
                    Log.d("AddCollegeActivity", "Query too short or empty. Hiding RecyclerView")
                    binding.suggestionsRecyclerView.visibility = View.GONE
                }
            }
        })

        // Save button click
        binding.saveButton.setOnClickListener {
            val selectedCollege = if (::collegeAdapter.isInitialized) collegeAdapter.getSelectedCollege() else null

            if (selectedCollege != null) {
                Log.d("AddCollegeActivity", "Selected college: ${selectedCollege.name}")

                UserHelper.collegeName = selectedCollege.name
                UserHelper.collegeId = selectedCollege.id
                UserHelper.collegeCity = selectedCollege.city

                // Save via API
                postSelectedCollege(
                    selectedCollege.name,
                    selectedCollege.id,
                    selectedCollege.city
                )
            } else {
                Toast.makeText(this, "Please select a college!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun searchColleges(query: String) {
        lifecycleScope.launch {
            Log.d("AddCollegeActivity", "Starting search for colleges with query: $query")
            try {
                val response = withContext(Dispatchers.IO) {
                    Log.d("AddCollegeActivity", "Making API call to search colleges")
                    RetrofitInstance.provideApiService(RetrofitInstance.provideRetrofit())
                        .searchColleges(query)
                }

                val colleges = response.data
                Log.d("AddCollegeActivity", "Received ${colleges.size} colleges from API")

                if (colleges.isNotEmpty()) {
                    collegeAdapter = CollegeAdapter(colleges, this@AddCollegeActivity) { selectedCollege ->
                        Log.d("AddCollegeActivity", "College selected: ${selectedCollege.name}")
                    }
                    binding.suggestionsRecyclerView.adapter = collegeAdapter
                    binding.suggestionsRecyclerView.visibility = View.VISIBLE
                } else {
                    binding.suggestionsRecyclerView.visibility = View.GONE
                }
            } catch (e: Exception) {
                Log.e("AddCollegeActivity", "Error searching colleges", e)
            }
        }
    }

    private fun postSelectedCollege(name: String, id: String, city: String) {
        if (id.isEmpty() || city.isEmpty()) {
            Toast.makeText(this, "Invalid college selection. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val collegeRequest = CollegeRequest(
                    CollegeInfo(name = name, id = id, city = city)
                )

                val response = withContext(Dispatchers.IO) {
                    RetrofitInstance.provideApiService(RetrofitInstance.provideRetrofit())
                        .addCollege(collegeRequest)
                }

                if (response.status == "success") {
                    val sharedPreferences = getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                    sharedPreferences.edit().putString("last_visited_screen", "AddCollegeActivity").apply()
                    sharedPreferences.edit().putBoolean("onboardingComplete", true).apply()

                    // Navigate to confirmation screen
                    val intent = Intent(this@AddCollegeActivity, EditProfileActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@AddCollegeActivity, "Failed to save college", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("AddCollegeActivity", "Error posting college", e)
            }
        }
    }
}

