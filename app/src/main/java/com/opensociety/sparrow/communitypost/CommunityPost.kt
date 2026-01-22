package com.opensociety.sparrow.communitypost

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.material.chip.Chip
import com.opensociety.sparrow.LoginActivity
import com.opensociety.sparrow.OtherUserProfileActivity
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.databinding.FragmentCommunityPostBinding
import com.opensociety.sparrow.utils.FileUtils.showGuestRegisterDialog
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject
import kotlin.math.abs
import android.content.res.Resources


@AndroidEntryPoint
class CommunityPost : Fragment(), PostAdapter.OnTagClickListener {

    private lateinit var binding: FragmentCommunityPostBinding
    private lateinit var postAdapter: PostAdapter
    private lateinit var shimmerFrameLayout: ShimmerFrameLayout
    private lateinit var layoutManager: LinearLayoutManager
    private var startAfterId: String? = null
    private var selectedType: Int? = null
    private var isTrending: Boolean = false
    private var isLoading = false
    private var isLastPage = false
    private var cachedPosts: MutableList<Post> = mutableListOf()


    private var lastSelectedChipId: Int? = null
    private lateinit var originalChipOrder: List<Chip>


    @Inject
    lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("CommunityPost", "onCreate() called")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d("CommunityPost", "onCreateView() called")
        binding = FragmentCommunityPostBinding.inflate(inflater, container, false)

        // Set up RecyclerView
        layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewPosts.layoutManager = layoutManager

        shimmerFrameLayout = binding.shimmerViewContainer
        shimmerFrameLayout.startShimmer()

// Initially show shimmer and hide RecyclerView
        shimmerFrameLayout.visibility = View.VISIBLE
        binding.recyclerViewPosts.visibility = View.GONE
        binding.progressBar.visibility = View.GONE

        val navController = findNavController()
        postAdapter = PostAdapter(navController, apiService, binding.recyclerViewPosts, this)

        // Set the click listener for usernames
        postAdapter.onUsernameClickListener = { username ->
            val intent = Intent(requireContext(), OtherUserProfileActivity::class.java).apply {
                putExtra("username", username)  // Pass the clicked username to the activity
            }
            startActivity(intent)
        }

        binding.recyclerViewPosts.adapter = postAdapter

        if (cachedPosts.isNotEmpty()) {
            showCachedPosts()
        } else {
            fetchPosts()
        }

        // Set up scroll listener for playing videos when centered
        binding.recyclerViewPosts.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                // Pagination
                if (!isLoading && !isLastPage) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 3
                        && firstVisibleItemPosition >= 0
                    ) {
                        fetchPosts(isLoadMore = true)
                    }
                }
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)

                // Auto-play only when user stops scrolling
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    playVisibleVideo()
                }
            }
        })

        originalChipOrder = (0 until binding.filterChipGroup.childCount)
            .map { binding.filterChipGroup.getChildAt(it) as Chip }

        // Chip click listener
        binding.filterChipGroup.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == -1 && lastSelectedChipId != -1) return@setOnCheckedChangeListener

            if (lastSelectedChipId == checkedId) {
                binding.filterChipGroup.clearCheck()
                binding.filterChipGroup.removeAllViews()
                originalChipOrder.forEach { chip ->
                    chip.setChipBackgroundColorResource(R.color.chip_background)
                    chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
                    binding.filterChipGroup.addView(chip)
                }

                selectedType = null
                isTrending = false
                lastSelectedChipId = null

                // Reset pagination
                startAfterId = null
                isLastPage = false

                fetchPosts()
                return@setOnCheckedChangeListener
            }

            val selectedChip = binding.filterChipGroup.findViewById<Chip>(checkedId)
            selectedChip?.let { chip ->
                // Move to start
                binding.filterChipGroup.removeView(chip)
                binding.filterChipGroup.addView(chip, 0)

                // Scroll to start
                binding.filterChipGroup.parent?.let { parent ->
                    if (parent is HorizontalScrollView) {
                        parent.post { parent.smoothScrollTo(0, 0) }
                    }
                }

                // Animate selection
                chip.animate().scaleX(1.1f).scaleY(1.1f).setDuration(150)
                    .withEndAction { chip.scaleX = 1f; chip.scaleY = 1f }
                    .start()

                // Update colors
                for (i in 0 until binding.filterChipGroup.childCount) {
                    val child = binding.filterChipGroup.getChildAt(i) as Chip
                    if (child.id == checkedId) {
                        child.setChipBackgroundColorResource(R.color.blue) // selected background
                        child.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                    } else {
                        child.setChipBackgroundColorResource(R.color.chip_background) // default background
                        child.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
                    }
                }
            }


            when (checkedId) {
                R.id.chip_first -> {
                    selectedType = 1; isTrending = false
                }

                R.id.chip_second -> {
                    selectedType = 2; isTrending = false
                }

                R.id.chip_third -> {
                    selectedType = 3; isTrending = false
                }

                R.id.chip_fourth -> {
                    selectedType = 4; isTrending = false
                }

                R.id.chip_fifth -> {
                    selectedType = 5; isTrending = false
                }

                R.id.chip_sixth -> {
                    selectedType = 6; isTrending = false
                }

                else -> {
                    selectedType = null; isTrending = false
                }
            }

            lastSelectedChipId = checkedId

            // Reset pagination before new filter
            startAfterId = null
            isLastPage = false

            fetchPosts()
        }

        return binding.root
    }


    override fun onTagClicked(postType: Int) {
        when (postType) {
            0 -> {
                selectedType = null
                isTrending = true
            }

            else -> {
                selectedType = postType
                isTrending = false
            }
        }
        fetchPosts()
    }


    private fun loadFragment(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .setReorderingAllowed(true)
            .commit()
    }

    private fun showCachedPosts() {
        shimmerFrameLayout.stopShimmer()
        shimmerFrameLayout.visibility = View.GONE
        binding.recyclerViewPosts.visibility = View.VISIBLE
        binding.progressBar.visibility = View.GONE
        postAdapter.submitList(cachedPosts)
    }

    // API call to fetch posts
    private fun fetchPosts(isLoadMore: Boolean = false) {
        if (isLoading || isLastPage) return
        isLoading = true

        if (!isLoadMore) {
            shimmerFrameLayout.startShimmer()
            shimmerFrameLayout.visibility = View.VISIBLE
            binding.recyclerViewPosts.visibility = View.GONE
        } else {
            binding.progressBar.visibility = View.VISIBLE
        }

        val queryMap = mutableMapOf<String, Any>()
        startAfterId?.let { queryMap["startAfterId"] = it }
        selectedType?.let { queryMap["type"] = it }
        if (isTrending) queryMap["trending"] = true

        apiService.getCommunityPosts(queryMap).enqueue(object : Callback<CommunityResponse> {
            override fun onResponse(
                call: Call<CommunityResponse>,
                response: Response<CommunityResponse>
            ) {
                isLoading = false
                shimmerFrameLayout.stopShimmer()
                shimmerFrameLayout.visibility = View.GONE
                binding.recyclerViewPosts.visibility = View.VISIBLE
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful) {
                    val posts = response.body()?.data?.posts ?: emptyList()

                    if (isLoadMore) {
                        postAdapter.appendPosts(posts)
                        cachedPosts.addAll(posts)
                    } else {
                        postAdapter.submitList(posts.toMutableList())
                        cachedPosts = posts.toMutableList()
                    }

                    // Update next page marker
                    if (posts.isNotEmpty()) {
                        startAfterId = posts.last().id   // assuming your Post model has `id`
                    } else {
                        isLastPage = true
                    }
                } else {
                    Log.e("CommunityPost", "Error: ${response.code()} ${response.message()}")
                }
            }

            override fun onFailure(call: Call<CommunityResponse>, t: Throwable) {
                isLoading = false
                shimmerFrameLayout.stopShimmer()
                shimmerFrameLayout.visibility = View.GONE
                binding.recyclerViewPosts.visibility = View.VISIBLE
                binding.progressBar.visibility = View.GONE
                Log.e("CommunityPost", "API failed: ${t.message}")
            }
        })

        binding.recyclerViewPosts.post {
            playVisibleVideo()
        }
    }

    private fun playVisibleVideo() {
        val screenHeight = Resources.getSystem().displayMetrics.heightPixels
        val screenCenter = screenHeight / 2

        var targetViewHolder: PostAdapter.PostViewHolder? = null
        var minDistanceToCenter = Int.MAX_VALUE

        val firstVisible = layoutManager.findFirstVisibleItemPosition()
        val lastVisible = layoutManager.findLastVisibleItemPosition()

        for (i in firstVisible..lastVisible) {
            val holder = binding.recyclerViewPosts.findViewHolderForAdapterPosition(i)
                    as? PostAdapter.PostViewHolder ?: continue

            val itemView = holder.itemView
            val rect = Rect()
            itemView.getGlobalVisibleRect(rect)

            val itemCenter = (rect.top + rect.bottom) / 2
            val distanceToCenter = abs(itemCenter - screenCenter)

            if (distanceToCenter < minDistanceToCenter) {
                minDistanceToCenter = distanceToCenter
                targetViewHolder = holder
            }
        }

        // Stop all other videos
        stopVideoPlayback()

        // Play only if it's a video
        targetViewHolder?.let { vh ->
            val post = vh.getBoundPost()
            if (post?.contentType == "video") {
                vh.playVideo()
            }
        }
    }


    private fun stopVideoPlayback() {
        for (i in 0 until layoutManager.childCount) {
            val child = layoutManager.getChildAt(i)
            val holder = child?.let { binding.recyclerViewPosts.getChildViewHolder(it) }
                    as? PostAdapter.PostViewHolder
            holder?.releaseExoPlayer()
        }
    }

    override fun onResume() {
        super.onResume()
        playVisibleVideo()
    }

    override fun onPause() {
        super.onPause()
        stopVideoPlayback()
    }
}

interface OnTagClickListener {
    fun onTagClicked(postType: Int)
}

