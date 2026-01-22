package com.opensociety.sparrow

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.ActivityHomeBinding
import com.opensociety.sparrow.api.ApiService
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.missedonboard.GetCollegeActivity
import com.opensociety.sparrow.missedonboard.GetNameActivity
import com.opensociety.sparrow.missedonboard.GetPhotoActivity
import com.opensociety.sparrow.payment.PaywallActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    @Inject
    lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navView: BottomNavigationView = binding.navView
        val navController = findNavController(R.id.nav_host_fragment_activity_home)
        navView.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.fullScreenPostFragment) {
                navView.visibility = View.GONE  // Hide BottomNavigationView
            } else {
                navView.visibility = View.VISIBLE  // Show BottomNavigationView
            }
        }

    // Trigger profile check API
        Log.d("HomeActivity", "Starting profile check")

        handleIntent(navController)

        val token = TokenManager.getToken()
        if (!token.isNullOrEmpty()) {
//            checkUserProfile(navController)
        } else {
            Log.w("HomeActivity", "JWT token not available. Skipping profile check.")
        }
    }

    private fun handleIntent(navController: NavController) {
        val data = intent?.data
        Log.d("DeepLink", "Intent data: $data")

        if (data != null &&
            data.host == "sparrow.theopensociety.in" &&
            data.path == "/community/post") {

            val postId = data.getQueryParameter("postId")
            Log.d("DeepLink", "Extracted postId from query: $postId")

            if (!postId.isNullOrEmpty()) {
                val bundle = Bundle().apply {
                    putString("postId", postId)
                }

                Log.d("DeepLink", "Navigating to fullScreenPostFragment with postId: $postId")
                navController.navigate(R.id.fullScreenPostFragment, bundle)
            } else {
                Log.e("DeepLink", "postId query parameter is null or empty")
            }

            return
        }

        // Fallback for other possible navigation
        val navigateTo = intent.getStringExtra("navigate_to")
        if (navigateTo == "MessageFragment") {
            val otherUserId = intent.getStringExtra("otherUserId")
            val username = intent.getStringExtra("username")

            val bundle = Bundle().apply {
                putString("otherUserId", otherUserId)
                putString("username", username)
            }

            navController.navigate(R.id.notification, bundle)
            binding.navView.selectedItemId = R.id.notification
        }
    }


}
/*private fun checkUserProfile(navController: NavController) {
    lifecycleScope.launch {
        try {
            Log.d("HomeActivity", "Making API call to check profile")
            val response = apiService.checkProfile()
            if (response.isSuccessful) {
                Log.d("HomeActivity", "API call successful")
                val data = response.body()?.data
                Log.d("HomeActivity", "Received profile data: $data")

                if (data != null) { // Null check
                    Log.d("HomeActivity", "Processing profile data")
                    when {
                        data.collegeId.isNullOrEmpty() -> {
                            Log.d("HomeActivity", "College ID is missing. Navigating to GetCollegeActivity.")
                            // Navigate to GetCollegeActivity
                            startActivity(Intent(this@HomeActivity, GetCollegeActivity::class.java))
                        }
                        else -> {
                            Log.d("HomeActivity", "All profile fields are complete. No navigation required.")
                        }
                    }
                } else {
                    Log.e("HomeActivity", "Profile data is null. Unable to proceed.")
                }
            }
            else {
                val errorBody = response.errorBody()?.string()
                Log.e("HomeActivity", "API call failed with response code: ${response.code()}")
                Log.e("HomeActivity", "Error details: $errorBody")
            }
        } catch (e: Exception) {
            Log.e("HomeActivity", "Exception occurred while checking profile", e)
        }
    }
}*/
//    private fun checkPremiumAccess(onComplete: (Boolean) -> Unit) {
//        val sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
//        val isPaid = sharedPreferences.getBoolean("isPaid", false)
//        onComplete(isPaid)
//    }



// Listen for navigation item selections
/*        navView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.message -> {
                    Log.d("HomeActivity", "Message tab selected, checking premium access")

                    checkPremiumAccess { isPremium ->
                        if (isPremium) {
                            navController.navigate(R.id.message)
                        } else {
                            // Navigate to PaywallActivity if user is not premium
                            startActivity(Intent(this, PaywallActivity::class.java))
                        }
                    }
                    true
                }

                else -> {
                    navController.navigate(item.itemId)
                    true
                }
            }
        }*/