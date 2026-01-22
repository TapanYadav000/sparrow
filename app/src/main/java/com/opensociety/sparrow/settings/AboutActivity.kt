package com.opensociety.sparrow.settings

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityAboutBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AboutActivity : AppCompatActivity() {

    @Inject
    lateinit var apiService: ApiService

    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Set up ViewBinding
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handle system window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Fetch and display the "About" section from the API
        fetchAboutData()
    }

    private fun fetchAboutData() {
        apiService.getAboutInfo().enqueue(object : Callback<AboutResponse> {
            override fun onResponse(call: Call<AboutResponse>, response: Response<AboutResponse>) {
                if (response.isSuccessful) {
                    val aboutData = response.body()?.data?.firstOrNull()
                    aboutData?.let {
                        // Set the title and content in the TextViews
                        binding.tvTitle.text = it.title
                        binding.tvContent.text = it.content
                    }
                } else {
                    // Handle the failure case
                    Toast.makeText(this@AboutActivity, "Failed to load About info", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<AboutResponse>, t: Throwable) {
                // Handle API call failure
                Toast.makeText(this@AboutActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
