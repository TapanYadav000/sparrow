package com.opensociety.sparrow.settings

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityHelpBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class HelpActivity : AppCompatActivity() {

    @Inject
    lateinit var apiService: ApiService

    private lateinit var binding: ActivityHelpBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Set up ViewBinding
        binding = ActivityHelpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handle system window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Fetch and display the Help Center data from the API
        fetchHelpData()
    }

    private fun fetchHelpData() {
        apiService.getHelpInfo().enqueue(object : Callback<HelpResponse> {
            override fun onResponse(call: Call<HelpResponse>, response: Response<HelpResponse>) {
                if (response.isSuccessful) {
                    val helpData = response.body()?.data?.firstOrNull()
                    helpData?.let {
                        // Set the title and content in the TextViews
                        binding.tvTitle.text = it.title
                        binding.tvContent.text = it.content.joinToString("\n\n")
                    }
                } else {
                    // Handle the failure case
                    Toast.makeText(this@HelpActivity, "Failed to load Help info", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<HelpResponse>, t: Throwable) {
                // Handle API call failure
                Toast.makeText(this@HelpActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
