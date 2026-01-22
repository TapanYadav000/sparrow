package com.opensociety.sparrow.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.opensociety.sparrow.R
import com.opensociety.sparrow.adapters.ReelAdapter
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.FragmentHomeBinding
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.opensociety.sparrow.Models.ReelPostData
import com.opensociety.sparrow.OtherUserProfileActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.gson.JsonParseException
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.utils.FileUtils.showGuestRegisterDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : Fragment() {
    @Inject
    lateinit var apiService: ApiService
    private lateinit var binding: FragmentHomeBinding
    private lateinit var adapter: ReelAdapter
    private val reelList = ArrayList<UserProfileData>()  // Updated to use ReelPostData directly

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = FragmentHomeBinding.inflate(inflater, container, false)

        adapter = ReelAdapter(
            context = requireContext(),
            reelList = reelList,
            apiService = apiService,
            onUsernameClick = { username ->
                openOthersProfileFragment(username)
            },
            lifecycleOwner = viewLifecycleOwner,
        )

        binding.viewPager.adapter = adapter

        // Setting up the ViewPager2 with vertical orientation
        binding.viewPager.layoutManager = LinearLayoutManager(requireContext()).apply {
            orientation = LinearLayoutManager.VERTICAL
        }

        val pagerSnapHelper = PagerSnapHelper()
        pagerSnapHelper.attachToRecyclerView(binding.viewPager)

        val itemTouchHelperCallback =
            object :
                ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
                override fun onMove(
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    target: RecyclerView.ViewHolder
                ): Boolean = false

                override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                    val position = viewHolder.adapterPosition
                    val reelPost = reelList.getOrNull(position)
                    when (direction) {
                        ItemTouchHelper.LEFT -> {
                            // Swipe left to open the user's profile
                            reelPost?.let {
                                binding.viewPager.post {
                                    openOthersProfileFragment(it.id)
                                }
                            }
                        }
                    }
                    adapter.notifyItemChanged(position)
                }
            }

        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(binding.viewPager)

        loadMoreReels()  // Fetch the first page of reels

        binding.viewPager.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val lastVisiblePosition = layoutManager.findLastVisibleItemPosition()

                if (lastVisiblePosition == reelList.size - 1) {
                    loadMoreReels()
                }
            }
        })
        // Set up double tap listener for liking posts
        binding.viewPager.setOnTouchListener(object : View.OnTouchListener {
            private var lastTapTime: Long = 0
            private var lastTapX: Float = 0f
            private var lastTapY: Float = 0f

            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                if (event?.action == MotionEvent.ACTION_DOWN) {
                    val currentTapTime = System.currentTimeMillis()
                    if (currentTapTime - lastTapTime < 500) { // Increased time threshold to 500ms
                        // Double-tap detected
                        val tappedPosition =
                            (binding.viewPager.layoutManager as LinearLayoutManager).findFirstVisibleItemPosition()
                        val reelPost = reelList.getOrNull(tappedPosition)
                        reelPost?.let {
                            if (TokenManager.getToken() == null) {
                                showGuestRegisterDialog(requireContext())

                            } else {
                                handleLikeClick(it)
//                            showHeartAnimation(event.x, event.y)
                            }
                        }
                    }
                    lastTapTime = currentTapTime
                    lastTapX = event.x
                    lastTapY = event.y
                }
                return false
            }
        })

        return binding.root
    }


    private fun handleLikeClick(reelPost: UserProfileData) {  // Updated parameter type
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val json = "{\"reciver\":\"${reelPost.id}\"}"
                val requestBody =
                    json.toRequestBody("application/json; charset=utf-8".toMediaType())

                val response = apiService.likeFeature(requestBody)
                if (response.isSuccessful) {
                    val likedResponse = response.body()
                    if (likedResponse?.status == "Success") {
                        Log.d("HomeFragment", "Like successful: ${likedResponse.message}")
                        Toast.makeText(requireContext(), "Liked", Toast.LENGTH_SHORT)
                            .show()
                    } else {
                        Log.e("HomeFragment", "Failed to like: ${likedResponse?.message}")
                    }
                } else {
                    Log.e("HomeFragment", "Response error: ${response.message()}")
                    Toast.makeText(requireContext(), "Already Liked", Toast.LENGTH_SHORT)
                        .show()
                }
            } catch (e: Exception) {
                Log.e("HomeFragment", "Error during like: ${e.message}")
            }
        }
    }


    private fun loadMoreReels() {
        val lastId: String? = if (reelList.isNotEmpty()) {
            reelList.last().id
        } else {
            null
        }
        fetchReels(lastId)
    }

    private fun fetchReels(lastId: String?) {
        viewLifecycleOwner.lifecycleScope.launch {
            // Show the loader
            binding.progressBar.visibility = View.VISIBLE
            binding.viewPager.visibility = View.GONE

            try {
                Log.d("HomeFragment", "Fetching reels with lastId: $lastId")
                val response = apiService.getReels(lastId)

                // Log raw response before processing
                val rawResponse = response.toString()
                Log.d("HomeFragment", "Raw Response JSON: $rawResponse")

                binding.progressBar.visibility = View.GONE
                binding.viewPager.visibility = View.VISIBLE

                if (response.data.isNotEmpty()) {
                    response.data.forEachIndexed { index, item ->
                        try {
                            Log.d("HomeFragment", "Processing item at index $index: $item")

                            // Log specific timestamp value
                            Log.d("HomeFragment", "Timestamp data: ${item.data.timestamp}")

                            // Add item to the list
                            reelList.add(item)
                        } catch (e: Exception) {
                            Log.e(
                                "HomeFragment",
                                "Error processing item at index $index: ${e.message}"
                            )
                            Log.e("HomeFragment", "Problematic item data: $item")
                        }
                    }

                    withContext(Dispatchers.Main) {
                        Log.d(
                            "HomeFragment",
                            "Reels data added to list. Total items: ${reelList.size}"
                        )
                        adapter.notifyDataSetChanged()
                    }
                } else {
                    Log.d("HomeFragment", "No more data to load")
                }
            } catch (e: JsonParseException) {
                Log.e("HomeFragment", "JSON Parsing Error: ${e.message}")
            } catch (e: IOException) {
                Log.e("HomeFragment", "IOException: ${e.message}")
            } catch (e: HttpException) {
                Log.e("HomeFragment", "HttpException: ${e.message}")
            } catch (e: Exception) {
                Log.e("HomeFragment", "Unexpected error: ${e.message}")
            }
        }
    }


    private fun openOthersProfileFragment(userId: String) {
        if (TokenManager.getToken() == null) {
            showGuestRegisterDialog(requireContext())
            return
        }
        val intent = Intent(requireContext(), OtherUserProfileActivity::class.java).apply {
            putExtra("username", userId)
        }
        startActivity(intent)
        requireActivity().overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }

    private fun sendMessageRequest(userId: String) {
        if (userId.isEmpty()) {
            Log.e("HomeFragment", "UserId is empty")
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            val json = "{\"receiver\":\"$userId\"}"
            val requestBody = json.toRequestBody("application/json; charset=utf-8".toMediaType())

            try {
                val response = apiService.createNewChat(requestBody)
                if (response.isSuccessful) {
                    navigateToMessageFragment(userId)
                } else {
                    val errorBody = response.errorBody()?.string()
                    if (errorBody?.contains("Chat already exists") == true) {
                        navigateToMessageFragment(userId)
                    }
                }
            } catch (e: IOException) {
                Log.e("HomeFragment", "IOException: ${e.message}")
            } catch (e: HttpException) {
                Log.e("HomeFragment", "HttpException: ${e.message}")
            }
        }
    }

    private fun navigateToMessageFragment(userId: String) {
        val bundle = Bundle().apply {
            putString("userId", userId)
        }

        // Navigate to the message fragment using NavController
        findNavController().navigate(R.id.notification, bundle)

        // Manually set the bottom navigation to the message tab
        val bottomNavigationView =
            requireActivity().findViewById<BottomNavigationView>(R.id.nav_view)
        bottomNavigationView.selectedItemId = R.id.notification
    }

}









