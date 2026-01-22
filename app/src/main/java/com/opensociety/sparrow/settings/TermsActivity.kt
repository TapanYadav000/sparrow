package com.opensociety.sparrow.settings

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject
@AndroidEntryPoint
class TermsActivity : AppCompatActivity() {

    @Inject
    lateinit var apiService: ApiService

    private lateinit var tvTitle: TextView
    private lateinit var tvContent: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Assuming this method is properly defined
        setContentView(R.layout.activity_terms)

        // Initialize UI components
        tvTitle = findViewById(R.id.tvTitle)
        tvContent = findViewById(R.id.tvContent)

        // Fetch the terms from the API
        fetchTerms()
    }

    private fun fetchTerms() {
        apiService.getTerms().enqueue(object : Callback<TermsResponse> {
            override fun onResponse(call: Call<TermsResponse>, response: Response<TermsResponse>) {
                if (response.isSuccessful) {
                    response.body()?.let { termsResponse ->
                        val termsData = termsResponse.data.firstOrNull()
                        termsData?.let {
                            // Set the title and content from API response
                            tvTitle.text = it.title
                            tvContent.text = it.content
                        }
                    }
                } else {
                    // Handle API response error
                    handleApiError(response)
                }
            }

            override fun onFailure(call: Call<TermsResponse>, t: Throwable) {
                // Handle API failure
                Toast.makeText(this@TermsActivity, "Error: ${t.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun handleApiError(response: Response<TermsResponse>) {
        val errorBody = response.errorBody()?.string()
        if (!errorBody.isNullOrEmpty()) {
            // Show specific error message from the server response if available
            Toast.makeText(this, "Error: $errorBody", Toast.LENGTH_LONG).show()
        } else {
            // Fallback error message
            Toast.makeText(this, "Failed to fetch terms. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }
}
