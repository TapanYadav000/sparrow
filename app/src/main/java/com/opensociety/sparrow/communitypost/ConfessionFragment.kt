package com.opensociety.sparrow.communitypost

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.FragmentConfessionBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ConfessionFragment : Fragment() {

    private lateinit var binding: FragmentConfessionBinding
    private lateinit var postAdapter: PostAdapter

    @Inject
    lateinit var apiService: ApiService  // Inject API Service

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        binding = FragmentConfessionBinding.inflate(inflater, container, false)

        // Fetch confessions when fragment opens
//        fetchConfessions()

        return binding.root
    }
/*
    private fun fetchConfessions() {
        binding.progressBar.visibility = View.VISIBLE
        apiService.getConfessions("/confessions/new").enqueue(object : Callback<ConfessionsResponse> {
            override fun onResponse(call: Call<ConfessionsResponse>, response: Response<ConfessionsResponse>) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    val confessions = response.body()?.data ?: emptyList()
                    Log.d("ConfessionsFragment", "Fetched ${confessions.size} confessions")
                } else {
                    Log.e("ConfessionsFragment", "Failed: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<ConfessionsResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Log.e("ConfessionsFragment", "Error: ${t.message}")
            }
        })
    }*/
}