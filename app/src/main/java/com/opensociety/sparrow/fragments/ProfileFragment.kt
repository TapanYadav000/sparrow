package com.opensociety.sparrow.fragments

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.text.InputFilter
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.opensociety.sparrow.FullScreenImageActivity
import com.opensociety.sparrow.Models.ProfileData
import com.opensociety.sparrow.adapters.UserProfilePagerAdapter
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.databinding.FragmentProfileBinding
import com.opensociety.sparrow.profilemodels.Level
import com.opensociety.sparrow.userprofile.UserProfileAdapter
import com.opensociety.sparrow.utils.ApiUtils
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.lifecycleScope
import com.google.android.flexbox.FlexboxLayout
import com.opensociety.sparrow.profilemodels.Title
import kotlinx.coroutines.launch
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.opensociety.sparrow.LoginActivity
import com.opensociety.sparrow.communitypost.Post
import com.opensociety.sparrow.profile.ConnectionActivity
import com.opensociety.sparrow.profile.EditProfileActivity
import com.opensociety.sparrow.userprofile.UserPostsResponse
import com.opensociety.sparrow.verification.GetVerifiedActivity
import com.opensociety.sparrow.verification.VerificationStatusActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException


// ProfileFragment.kt
@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var userProfileAdapter: UserProfileAdapter
    private var reportedUserId: String? = null
    private var currentConnectionStatus: String? = null
    private var isProfileLoaded = false
    private var arePostsLoaded = false
    private var currentPage = 1
    private val pageSize = 10
    private var isLoading = false
    private var isLastPage = false


    @Inject
    lateinit var apiUtils: ApiUtils

    @Inject
    lateinit var apiService: ApiService

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d("ProfileFragment", "onViewCreated started")

        binding.shimmerLayout.visibility = View.VISIBLE
        binding.shimmerLayout.startShimmer()
        binding.realContentScrollView.visibility = View.GONE

        // ✅ Check for JWT token
        val jwtToken = TokenManager.getToken()
        if (jwtToken.isNullOrEmpty()) {
            Log.d("ProfileFragment", "JWT Token is null or empty. Redirecting to LoginActivity")
            redirectToLogin()
            return  // ⛔ Stop further execution
        }

        Log.d("ProfileFragment", "onViewCreated started")

        val navController = findNavController()

        userProfileAdapter = UserProfileAdapter(
            navController = navController,
            apiService = apiService,
            recyclerView = binding.postsRecyclerView,
            userInfo = null,
            profileData = null,
            posts = listOf()
        )


        binding.postsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = userProfileAdapter
            isNestedScrollingEnabled = false
        }
        binding.postsRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                if (!isLoading && !isLastPage) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                        && firstVisibleItemPosition >= 0
                        && totalItemCount >= pageSize
                    ) {
                        loadMorePosts()
                    }
                }
            }
        })

// Inside onViewCreated or after binding your profile UI
        binding.getVerifiedCard.setOnClickListener {
            val status = binding.getVerifiedText.text.toString()
            Log.d("ProfileFragment", "Clicked GetVerifiedCard. Status = $status")

            if (status.equals("Pending", ignoreCase = true)) {
                Log.d("ProfileFragment", "Opening VerificationStatusActivity")
                startActivity(Intent(requireContext(), VerificationStatusActivity::class.java))
            } else {
                Log.d("ProfileFragment", "Opening GetVerifiedActivity")
                startActivity(Intent(requireContext(), GetVerifiedActivity::class.java))
            }
        }


        // ✅ Launch both calls safely in parallel and close responses
        // Launch network calls safely
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                fetchProfileDataSafe()
                fetchUserPostsSafe(currentPage)
                checkAndShowContent()
            } catch (e: Exception) {
                Log.e("ProfileFragment", "Error loading profile/posts: ${e.message}", e)
                showToast("Retry")
            }
        }
    }

        private fun redirectToLogin() {
        Log.d("ProfileFragment", "Redirecting to login")
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    private fun handleConnection() {
        Toast.makeText(requireContext(), "Connection button clicked", Toast.LENGTH_SHORT).show()
    }


    private suspend fun fetchProfileDataSafe() {
        Log.d("ProfileFragment", "fetchProfileDataSafe: starting API call")
        try {
            withContext(Dispatchers.IO) {
                Log.d("ProfileFragment", "fetchProfileDataSafe: on IO thread")
                val response = apiService.getUserProfile()
                Log.d(
                    "ProfileFragment",
                    "fetchProfileDataSafe: API call finished, code=${response.code()}"
                )

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        Log.d("ProfileFragment", "fetchProfileDataSafe: body received")
                        updateProfileUI(response.body()!!)
                        isProfileLoaded = true
                    } else if (response.code() == 401) {
                        Log.d("ProfileFragment", "fetchProfileDataSafe: 401 unauthorized")
                        redirectToLogin()
                    } else {
                        Log.e(
                            "ProfileFragment",
                            "fetchProfileDataSafe: failed with code ${response.code()}"
                        )
                    }

                    response.errorBody()?.let {
                        Log.e("ProfileFragment", "fetchProfileDataSafe: errorBody=${it.string()}")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("ProfileFragment", "fetchProfileDataSafe: Exception=${e.message}", e)
            withContext(Dispatchers.Main) { showToast("Error loading profile") }
        }
    }


    private suspend fun fetchUserPostsSafe(page: Int) {
        Log.d("ProfileFragment", "fetchUserPostsSafe: loading page $page")
        try {
            withContext(Dispatchers.IO) {
                val response = apiService.getMyPosts(page, pageSize)

                withContext(Dispatchers.Main) {
                    isLoading = false
                    if (response.isSuccessful) {
                        val postData = response.body()
                        val posts = postData?.data?.posts ?: emptyList()
                        val userInfo = postData?.data?.userInfo

                        if (page == 1) {
                            userProfileAdapter.submitList(posts)
                        } else {
                            val current = userProfileAdapter.currentList.toMutableList()
                            current.addAll(posts)
                            userProfileAdapter.submitList(current)
                        }

                        if (userInfo != null) userProfileAdapter.setUserInfo(userInfo)

                        if (posts.size < pageSize) isLastPage = true
                        arePostsLoaded = true
                    } else {
                        Log.e("ProfileFragment", "Failed code=${response.code()}")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("ProfileFragment", "fetchUserPostsSafe: Exception=${e.message}", e)
            withContext(Dispatchers.Main) { showToast("Error loading posts") }
        }
    }


    private fun updateProfileUI(profileData: ProfileData) {
        val user = profileData.profile.data
        val level = user.level

        binding.name.text = user.name
        // ✅ Set bio with fallback if null or blank
        binding.bio.text = if (user.bio.isNullOrBlank()) {
            "No bio added yet"
        } else {
            user.bio
        }
        binding.college.text = user.college.collegeName
        Glide.with(requireContext())
            .load(user.mainPhotoUrl)
            .into(binding.profileImage)

        val collegeTitle = user.collegeTitle
        if (!collegeTitle.isNullOrBlank()) {
            binding.profileHeaderGradient.visibility = View.VISIBLE
            binding.recognitionCard.visibility = View.VISIBLE
            binding.title.text = collegeTitle
        } else {
            binding.profileHeaderGradient.visibility = View.GONE
            binding.recognitionCard.visibility = View.GONE
        }

        // ✅ Set connections count
        binding.connections.text = "${user.connections} Connections"
// ✅ Make connections clickable
        binding.connections.setOnClickListener {
//            val intent = Intent(requireContext(), ConnectionActivity::class.java).apply {
//                putExtra("username", user.name) // or pass user ID if needed
//            }
//            startActivity(intent)
        }

        // ✅ Handle edit profile click with latest photo URL
        binding.btnEditProfile.setOnClickListener {
            val intent = Intent(requireContext(), EditProfileActivity::class.java).apply {
                putExtra("mainPhotoUrl", user.mainPhotoUrl)
            }
            startActivity(intent)
        }

        updateLevelProgress(level)
        addBadges(binding.badgeContainer, user.titles ?: emptyList())
        // ✅ Hide or show getVerifiedCard based on isVerified
        binding.getVerifiedCard.visibility = if (user.isVerified) View.GONE else View.VISIBLE
        // ✅ Verification logic
        if (user.isVerified) {
            binding.getVerifiedCard.visibility = View.GONE
            binding.blueTick.visibility = View.VISIBLE
        } else {
            binding.getVerifiedCard.visibility = View.VISIBLE
            binding.blueTick.visibility = View.GONE

            // Show "Pending" if status is pending
            if (user.verificationStatus.equals("pending", ignoreCase = true)) {
                binding.getVerifiedText.text = "Pending"
                binding.getVerifiedCard.isEnabled = true // keep enabled!
            } else {
                binding.getVerifiedText.text = "Get Verified"
                binding.getVerifiedCard.isEnabled = true
            }

        }
    }

    private fun updateLevelProgress(level: Level) {
        binding.levelProgressBar.max = level.xpForNextLevel
        ObjectAnimator.ofInt(binding.levelProgressBar, "progress", level.xpIntoCurrentLevel)
            .setDuration(500)
            .start()

        binding.levelProgressText.text = "${level.xpIntoCurrentLevel} / ${level.xpForNextLevel} XP"
        binding.levelProgressBar.tooltipText = "Level ${level.level}"
        // ✅ Set profile level TextView
        binding.profileLevel.text = "Lv. ${level.level}"
    }

    private fun addBadges(badgeContainer: FlexboxLayout, badges: List<Title?>?) {
        badgeContainer.removeAllViews()

        badges?.forEach { badge ->
            if (badge == null || badge.title.isNullOrBlank()) {
                Log.w("ProfileFragment", "Skipping null or invalid badge")
                return@forEach
            }

            val textView = TextView(requireContext()).apply {
                text = badge.title
                setPadding(20, 10, 20, 10)
                textSize = 12f
                setTypeface(null, Typeface.BOLD)

                try {
                    setTextColor(Color.parseColor(badge.textColor ?: "#000000"))
                } catch (e: Exception) {
                    setTextColor(Color.BLACK)
                }

                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 40f
                    try {
                        setColor(Color.parseColor(badge.backgroundColor ?: "#D3D3D3"))
                    } catch (e: Exception) {
                        setColor(Color.LTGRAY)
                    }
                }

                layoutParams = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(8, 8, 8, 8)
                }
            }
            badgeContainer.addView(textView)
        }
    }


    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun loadMorePosts() {
        isLoading = true
        currentPage++
        viewLifecycleOwner.lifecycleScope.launch {
            fetchUserPostsSafe(currentPage)
        }
    }


    private fun checkAndShowContent() {
        if (isProfileLoaded && arePostsLoaded) {
            binding.shimmerLayout.stopShimmer()
            binding.shimmerLayout.visibility = View.GONE
            binding.realContentScrollView.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}



























