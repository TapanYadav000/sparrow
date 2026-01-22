package com.opensociety.sparrow

import android.animation.ObjectAnimator
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.transition.TransitionInflater
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.Badge
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.google.android.flexbox.FlexboxLayout
import com.opensociety.sparrow.adapters.OthersProfilePagerAdapter
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.profile.ReportUserRequest
import com.opensociety.sparrow.profilemodels.ProfileDetails
import com.opensociety.sparrow.utils.ApiUtils
import com.opensociety.sparrow.Models.ProfileData
import com.opensociety.sparrow.databinding.ActivityOtherUserProfileBinding
import com.opensociety.sparrow.notifications.data.ConnectionRequest
import com.opensociety.sparrow.notifications.data.DeleteConnectionRequest
import com.opensociety.sparrow.profile.ConnectionActivity
import com.opensociety.sparrow.profile.OtherUserProfileAdapter
import com.opensociety.sparrow.profilemodels.Level
import com.opensociety.sparrow.profilemodels.Title
import com.opensociety.sparrow.userprofile.UserProfileAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class OtherUserProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtherUserProfileBinding
    private lateinit var userProfileAdapter: OtherUserProfileAdapter
    private var reportedUserId: String? = null
    private var currentConnectionStatus: String? = null
    private var isProfileLoaded = false
    private var isPostsLoaded = false


    @Inject
    lateinit var apiUtils: ApiUtils

    @Inject
    lateinit var apiService: ApiService

    // For NavController required by UserProfileAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("OtherUserProfileActivity", "onCreate started")

        binding = ActivityOtherUserProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d("OtherUserProfileActivity", "ViewBinding initialized")

        binding.shimmerLayout.visibility = View.VISIBLE
        binding.shimmerLayout.startShimmer()
        binding.realContentScrollView.visibility = View.GONE

        userProfileAdapter = OtherUserProfileAdapter(
            apiService = apiService,
            recyclerView = binding.postsRecyclerView,
            userInfo = null,
            profileData = null,
            posts = listOf()
        )

        binding.postsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@OtherUserProfileActivity)
            adapter = userProfileAdapter
        }


        // Set window transitions as you already have
        window.enterTransition =
            TransitionInflater.from(this).inflateTransition(android.R.transition.fade)
        window.exitTransition =
            TransitionInflater.from(this).inflateTransition(android.R.transition.fade)

        Log.d("OtherUserProfileActivity", "Window transitions set")

        val username = getUsernameFromIntent()
        Log.d("OtherUserProfileActivity", "Received username: $username")
        binding.connectButton.setOnClickListener {
            handleConnection(username)
        }
        if (username.isNotEmpty()) {
            fetchProfileData(username)
            fetchUserPosts(username)
        } else {
            showToast("Username not provided")
        }
    }

    private fun handleConnection(username: String) {
        val button = binding.connectButton
        val isCurrentlyConnected = button.text.toString().equals("Connected", ignoreCase = true)

        lifecycleScope.launch {
            try {
                if (isCurrentlyConnected) {
                    // Disconnect request
                    val response = apiService.deleteConnection(DeleteConnectionRequest(username))
                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@OtherUserProfileActivity,
                            "Disconnected",
                            Toast.LENGTH_SHORT
                        ).show()
                        button.text = "Connect"
                        button.setBackgroundTintList(
                            ContextCompat.getColorStateList(
                                this@OtherUserProfileActivity,
                                R.color.connect_button_bg
                            )
                        )
                        button.setTextColor(Color.WHITE)
                        button.isEnabled = true
                    } else {
                        Log.e("OtherUserProfileActivity", "Disconnect Error: ${response.code()}")
                        showToast("Failed to Disconnect")
                    }
                } else {
                    // Connect request
                    val response = apiService.createConnection(ConnectionRequest(username))
                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@OtherUserProfileActivity,
                            "Connection Sent",
                            Toast.LENGTH_SHORT
                        ).show()
                        button.text = "Connecting"
                        button.setBackgroundTintList(
                            ContextCompat.getColorStateList(
                                this@OtherUserProfileActivity,
                                R.color.button_disabled_blue
                            )
                        )
                        button.setTextColor(Color.WHITE)
                        button.isEnabled = false
                    } else {
                        Log.e("OtherUserProfileActivity", "Connection error: ${response.code()}")
                        showToast("Failed to Connect")
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                showToast("Error: ${e.message}")
            }
        }
    }


    private fun getUsernameFromIntent(): String {
        return intent.getStringExtra("username") ?: ""
    }

    private fun fetchUserPosts(username: String) {
        lifecycleScope.launch {
            try {
                val response = apiService.getUserPosts(username)
                if (response.isSuccessful) {
                    val postData = response.body()?.data
                    val posts = postData?.post ?: emptyList()
                    val userInfo = postData?.userInfo
                    Log.d("OtherUserProfileActivity", "Fetched ${posts.size} posts")

                    if (userInfo != null) {
                        userProfileAdapter.setUserInfo(userInfo) // ✅ Set user info to adapter
                    }
                    userProfileAdapter.submitList(posts)


                    isPostsLoaded = true
                    showContentIfReady()

                } else {
                    Log.e("OtherUserProfileActivity", "Response not successful: ${response.code()}")
                    showToast("Failed to load posts")
                }
            } catch (e: Exception) {
                Log.e("OtherUserProfileActivity", "API error: ${e.localizedMessage}", e)
                showToast("An error occurred while loading posts")
            }
        }
    }

    private fun fetchProfileData(username: String) {
        lifecycleScope.launch {
            try {
                val response = apiService.getOtherUserProfile(username)
                if (response.isSuccessful) {
                    val profileData = response.body()
                    if (profileData != null) {
                        updateProfileUI(profileData)
                        isProfileLoaded = true
                        showContentIfReady()
                    } else {

                        showToast("User profile not found")
                    }
                } else {
                    showToast("Failed to load profile")
                }
            } catch (e: Exception) {
                Log.e("OtherUserProfileActivity", "Error loading profile: ${e.message}", e)
                showToast("Error loading profile")
            }
        }
    }

    private fun updateProfileUI(profileData: ProfileData) {
        val user = profileData.profile.data
        val level = user.level
        val isConnected = profileData.profile.isConnected
        Log.d("OtherUserProfileActivity", "Connection Status: $isConnected")
        binding.name.text = user.name
        binding.bio.text = user.bio ?: ""
        binding.college.text = user.college.collegeName

        Glide.with(this)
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

        binding.connections.text = "${user.connections} Connections"

        /*        binding.connections.setOnClickListener {
                    val username = getUsernameFromIntent() // get the current profile's username
                    val intent = Intent(this, ConnectionActivity::class.java).apply {
                        putExtra("username", username) // pass the username whose connections to show
                    }
                    startActivity(intent)
                }*/


        addBadges(binding.badgeContainer, user.titles ?: emptyList())

        if (isConnected) {
            binding.connectButton.text = "Connected"
            binding.connectButton.setBackgroundTintList(
                ContextCompat.getColorStateList(this, R.color.connected_button_bg)
            )
            binding.connectButton.setTextColor(Color.WHITE)
            binding.connectButton.isEnabled = true // ✅ allow user to click and disconnect
        } else {
            binding.connectButton.text = "Connect"
            binding.connectButton.setBackgroundTintList(
                ContextCompat.getColorStateList(this, R.color.connect_button_bg)
            )
            binding.connectButton.setTextColor(Color.WHITE)
            binding.connectButton.isEnabled = true
        }

        binding.blueTick.visibility = if (user.isVerified) View.VISIBLE else View.GONE

    }


    private fun addBadges(badgeContainer: FlexboxLayout, badges: List<Title>) {
        badgeContainer.removeAllViews()

        for (badge in badges) {
            val textView = TextView(this).apply {
                text = badge.title
                setPadding(20, 10, 20, 10)
                textSize = 12f
                setTypeface(null, Typeface.BOLD)

                try {
                    setTextColor(Color.parseColor(badge.textColor))
                } catch (e: Exception) {
                    setTextColor(Color.BLACK)
                }

                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 40f
                    try {
                        setColor(Color.parseColor(badge.backgroundColor))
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

    private fun showContentIfReady() {
        if (isProfileLoaded && isPostsLoaded) {
            binding.shimmerLayout.stopShimmer()
            binding.shimmerLayout.visibility = View.GONE
            binding.realContentScrollView.visibility = View.VISIBLE
        }
    }


    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
    // keep your existing fetchProfileData, handleConnection, sendMessageRequest, navigateToMessageFragment, getUsernameFromIntent, updateProfileUI, showReportBottomSheet, submitReport, showToast methods unchanged.

}
