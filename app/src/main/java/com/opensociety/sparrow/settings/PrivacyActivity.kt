package com.opensociety.sparrow.settings

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityPrivacyBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@AndroidEntryPoint
class PrivacyActivity : AppCompatActivity() {

    @Inject
    lateinit var apiService: ApiService

    private lateinit var binding: ActivityPrivacyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Set up ViewBinding
        binding = ActivityPrivacyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Adjust padding for system bars (for edge-to-edge)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Fetch and display privacy policy
        fetchPrivacyPolicy()
    }

    private fun fetchPrivacyPolicy() {
        // Call the API to get the privacy policy
        apiService.getPrivacyPolicy().enqueue(object : Callback<PrivacyResponse> {
            override fun onResponse(call: Call<PrivacyResponse>, response: Response<PrivacyResponse>) {
                if (response.isSuccessful) {
                    val privacyData = response.body()?.data?.firstOrNull()
                    privacyData?.let {
                        // Set the title and content in the TextViews
                        binding.tvTitle.text = it.title
                        binding.tvContent.text = it.content.joinToString("\n")
                    }
                } else {
                    // Handle failure response
                    Toast.makeText(this@PrivacyActivity, "Failed to fetch privacy policy", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<PrivacyResponse>, t: Throwable) {
                // Handle failure scenario
                Toast.makeText(this@PrivacyActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
