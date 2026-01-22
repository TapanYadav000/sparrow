package com.opensociety.sparrow.profile

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.RetrofitInstance
import com.opensociety.sparrow.databinding.ActivityConnectionBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class ConnectionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityConnectionBinding
    private lateinit var connectionAdapter: ConnectionAdapter

    @Inject
    lateinit var apiService: ApiService

    private var username: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityConnectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get username from intent (can be null)
        username = intent.getStringExtra("username")

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        fetchConnections()
    }

    private fun setupRecyclerView() {
        connectionAdapter = ConnectionAdapter()
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@ConnectionActivity)
            adapter = connectionAdapter
        }
        Log.d("ConnectionActivity", "setupRecyclerView: RecyclerView setup complete.")
    }

    private fun fetchConnections() {
        Log.d("ConnectionActivity", "fetchConnections: Fetching connections for username: $username")
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = if (username.isNullOrEmpty()) {
                    apiService.getConnections() // API to get current user's connections
                } else {
                    apiService.getConnections() // API to get other user's connections "(username!!)" add it for othersconnection
                }

                Log.d("ConnectionActivity", "fetchConnections: API call successful. Response: $response")
                withContext(Dispatchers.Main) {
                    if (!response.connections.isNullOrEmpty()) {
                        connectionAdapter.submitList(response.connections)
                        binding.emptyStateTextView.visibility = View.GONE
                    } else {
                        binding.emptyStateTextView.text = "No connections found."
                        binding.emptyStateTextView.visibility = View.VISIBLE
                    }
                }
            } catch (e: Exception) {
                Log.e("ConnectionActivity", "fetchConnections: API call failed. Error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    binding.emptyStateTextView.text = "Failed to load connections. Try again."
                    binding.emptyStateTextView.visibility = View.VISIBLE
                }
            }
        }
    }
}


