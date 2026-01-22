package com.opensociety.sparrow

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.lifecycleScope
import com.opensociety.sparrow.adapters.CollegeAdapter
import com.opensociety.sparrow.api.RetrofitInstance
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.collegename.CollegeInfo
import com.opensociety.sparrow.collegename.CollegeRequest
import com.opensociety.sparrow.databinding.ActivityCollegeNameBinding
import com.opensociety.sparrow.tokens.RefreshTokenRequest
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CollegeNameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCollegeNameBinding
    private lateinit var collegeAdapter: CollegeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollegeNameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d("CollegeNameActivity", "onCreate called")

        binding.suggestionsRecyclerView.layoutManager = LinearLayoutManager(this)
        Log.d("CollegeNameActivity", "RecyclerView initialized with LinearLayoutManager")

        // TextWatcher to trigger college search as user types
        binding.collegeInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!s.isNullOrEmpty() && s.length >= 3) {
                    Log.d("CollegeNameActivity", "Searching colleges for query: $s")
                    searchColleges(s.toString())
                } else {
                    Log.d("CollegeNameActivity", "Query too short or empty. Hiding RecyclerView")
                    binding.suggestionsRecyclerView.visibility = View.GONE
                }
            }
        })

        // OnClickListener for Next button
        binding.nextButton.setOnClickListener {
            Log.d("CollegeNameActivity", "Next button clicked")
            val selectedCollege = collegeAdapter.getSelectedCollege()

            if (selectedCollege != null) {
                Log.d("CollegeNameActivity", "Selected college: ${selectedCollege.name} (ID: ${selectedCollege.id})")
                postSelectedCollege(selectedCollege.name, selectedCollege.id, selectedCollege.city)
            } else {
                Log.w("CollegeNameActivity", "No college selected. Showing toast.")
                Toast.makeText(this, "Please select a college!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun searchColleges(query: String) {
        lifecycleScope.launch {
            Log.d("CollegeNameActivity", "Starting search for colleges with query: $query")
            try {
                val response = withContext(Dispatchers.IO) {
                    Log.d("CollegeNameActivity", "Making API call to search colleges")
                    RetrofitInstance.provideApiService(RetrofitInstance.provideRetrofit())
                        .searchColleges(query)
                }

                val colleges = response.data
                Log.d("CollegeNameActivity", "Received ${colleges.size} colleges from API")
                if (colleges.isNotEmpty()) {
                    collegeAdapter = CollegeAdapter(colleges, this@CollegeNameActivity){ selectedCollege ->
                        Log.d("CollegeNameActivity", "College selected: ${selectedCollege.name}")
                    }
                    binding.suggestionsRecyclerView.adapter = collegeAdapter
                    binding.suggestionsRecyclerView.visibility = View.VISIBLE
                } else {
                    Log.d("CollegeNameActivity", "No colleges found for query: $query")
                    binding.suggestionsRecyclerView.visibility = View.GONE
                }
            } catch (e: Exception) {
                Log.e("CollegeNameActivity", "Error searching colleges", e)
            }
        }
    }

    private fun postSelectedCollege(name: String, id: String, city: String) {
        if (id.isEmpty()) {
            Log.e("CollegeNameActivity", "Empty Id")
            Toast.makeText(this, "Invalid college selection. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }
        if (city.isEmpty()) {
            Log.e("CollegeNameActivity", "Empty City")
            Toast.makeText(this, "Invalid college selection. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            Log.d("CollegeNameActivity", "Posting selected college: $name (ID: $id, City: $city)")

            try {
                val collegeRequest = CollegeRequest(
                    CollegeInfo(
                        name = name,
                        id = id,
                        city = city
                    )
                )

                val response = withContext(Dispatchers.IO) {
                    Log.d("CollegeNameActivity", "Making API call to post selected college")
                    RetrofitInstance.provideApiService(RetrofitInstance.provideRetrofit())
                        .addCollege(collegeRequest)
                }

                if (response.status == "success") {
                    Log.d("CollegeNameActivity", "College posted successfully")
                    val sharedPreferences = getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                    sharedPreferences.edit().apply {
                        putString("last_visited_activity", "CollegeNameActivity")
                        putBoolean("onboardingComplete", true)  // Set onboarding as complete
                        apply()
                    }
                    Log.d("CollegeNameActivity", "SharedPreferences updated. Navigating to confirmation screen")

                    // Navigate to confirmation screen
                    startActivity(Intent(this@CollegeNameActivity, HomeActivity::class.java))
                } else {
                    Log.w("CollegeNameActivity", "Failed to save college. Showing toast.")
                    Toast.makeText(this@CollegeNameActivity, "Failed to save college", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("CollegeNameActivity", "Error posting college", e)
            }
        }
    }
}




