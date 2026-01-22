package com.opensociety.sparrow

import android.Manifest
import androidx.navigation.findNavController
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.Settings
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.ActivityMainBinding
import com.opensociety.sparrow.databinding.NetworkErrorBinding
import com.opensociety.sparrow.databinding.ServerErrorBinding
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.socket.SocketManager
import com.google.firebase.messaging.FirebaseMessaging
import com.opensociety.sparrow.communitypost.SharedPostViewModel
import com.opensociety.sparrow.onboard.CompleteRegistrationActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var networkErrorBinding: NetworkErrorBinding
    private lateinit var serverErrorBinding: ServerErrorBinding
    private val sharedPostViewModel: SharedPostViewModel by viewModels()

    @Inject
    lateinit var apiService: ApiService

    @Inject
    lateinit var socketManager: SocketManager // Inject the SocketManager

    private companion object {
        private const val PERMISSION_REQUEST_CODE = 123

        private const val APN_PERMISSION_REQUEST_CODE = 124 // Request code for APN permission
        private const val TAG = "MainActivity" // Tag for logging
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "onCreate called")
        // Disable window animations
        window.setWindowAnimations(0)

        // Initialize view binding for main activity
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        enableEdgeToEdge()
        sharedPreferences = getSharedPreferences("app_preferences", Context.MODE_PRIVATE)

//        checkAndRequestPermissions()

        val isDarkMode = sharedPreferences.getBoolean("dark_mode", false)
        Log.d("MainActivity", "Dark mode set to: $isDarkMode")
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        // Initialize network and server error views with view binding
        networkErrorBinding = NetworkErrorBinding.inflate(layoutInflater)
        serverErrorBinding = ServerErrorBinding.inflate(layoutInflater)

        // Initialize the socket connection
//        socketManager.connect("https://dae6-2405-201-6005-8c7-f9f1-f77d-8743-b8ff.ngrok-free.app")

        // Check network connectivity and fallback
        if (!isNetworkAvailable()) {
            Log.d("MainActivity", "Network not available, showing error view")
            showErrorView(networkErrorBinding.root, "Network error. Please check your connection.")
        } else {
            Log.d("MainActivity", "Network available, proceeding with app startup")
            // Fetch and log FCM token with a fallback for network issues
            fetchAndLogFCMToken()
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                FirebaseMessaging.getInstance().subscribeToTopic("user_$userId")
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d("FCM", "Subscribed to topic: user_$userId")
                        } else {
                            Log.e("FCM", "Failed to subscribe", task.exception)
                        }
                    }
            }
            // Global topic for broadcasting
            FirebaseMessaging.getInstance().subscribeToTopic("all")
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d("FCM", "Subscribed to topic: all")
                    } else {
                        Log.e("FCM", "Failed to subscribe to topic 'all'", task.exception)
                    }
                }
            // Check notification permissions
//            checkNotificationPermission()

            // Delay app startup, handle JWT token checks and transitions
            Handler(Looper.getMainLooper()).postDelayed({
                handleAppStartup()
            }, 500) // Reduced delay for better UX
        }
        // Log saved tokens on app open
        logSavedTokens()

    }

    private fun enableEdgeToEdge() {
        // Custom logic for edge-to-edge
    }

    // Handle app startup by checking for JWT token and profile data
    /* private fun handleAppStartup() {
         Log.d(TAG, "handleAppStartup called")
         // Corrected to use the same SharedPreferences instance as in your original code
         val sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
         val jwtToken = sharedPreferences.getString("jwtToken", null)
         if (jwtToken != null) {
             // Check if onboarding is completed, for example, by checking if a certain SharedPreference flag is set
 //            val isOnboardingComplete = sharedPreferences.getBoolean("onboardingComplete", false)
 //            if (isOnboardingComplete) {
                 startActivity(Intent(this, com.opensociety.sparrow.onboard.SignUpActivity::class.java))
 //            } else {
                 // Continue onboarding from the last visited fragment
 //                continueOnboarding()
 //            }
         } else {
             startActivity(Intent(this, SignUpActivity::class.java))
         }

         finish()
     }*/
    private fun handleAppStartup() {
        Log.d("MainActivity", "handleAppStartup called")
        // Corrected to use the same SharedPreferences instance as in your original code
        val sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        // Get the token from TokenManager
        val token = TokenManager.getToken()
      /*  if (token.isNullOrEmpty()) {
            Log.d("MainActivity", "Starting LoginActivity")
            startActivity(Intent(this, LoginActivity::class.java))

        } else {
            Log.d("MainActivity", "JWT Token exists")
            Log.d("MainActivity", "Profile uploaded, starting HomeActivity")
            startActivity(Intent(this, HomeActivity::class.java))
        }*/
        val nextIntent = Intent(this, if (token.isNullOrEmpty()) LoginActivity::class.java else HomeActivity::class.java)

        // 🔥 Forward deep link data (if any)
        intent?.data?.let { deepLinkUri ->
            Log.d("DeepLink", "Deep link detected: $deepLinkUri")
            nextIntent.data = deepLinkUri
        }

        startActivity(nextIntent)

        finish()
    }

    // Network availability check
    private fun isNetworkAvailable(): Boolean {
        return try {
            val connectivityManager =
                getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val networkCapabilities =
                connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
            networkCapabilities != null && (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))
        } catch (e: Exception) {
            false
        }
    }

    // Show error view with retry button
    // Function to show error view with retry logic
    private fun showErrorView(errorView: View, message: String) {
        setContentView(errorView) // Attach the error view to the activity

        if (errorView === networkErrorBinding.root) {
            networkErrorBinding.networkErrorMessage.text = message
            networkErrorBinding.networkErrorRetryButton.setOnClickListener {
                if (isNetworkAvailable()) {
                    recreate() // Restart the activity
                } else {
                    showErrorView(
                        networkErrorBinding.root,
                        "Network error. Please check your connection."
                    )
                }
            }
        } else if (errorView === serverErrorBinding.root) {
            serverErrorBinding.serverErrorMessage.text = message
            serverErrorBinding.serverErrorRetryButton.setOnClickListener {
                if (isNetworkAvailable()) {
                    recreate() // Restart the activity
                } else {
                    showErrorView(serverErrorBinding.root, "Server error. Please try again later.")
                }
            }
        }
    }

    private fun navigateToProfileFragment(profileId: String) {
        // Assume you're using a NavController for fragment transactions
        val bundle = Bundle()
        bundle.putString("USER_ID", profileId)
        val navController = findNavController(R.id.nav_host_fragment_activity_home)
        navController.navigate(R.id.profile, bundle)
    }


    // FCM token fetch with retry logic for network issues
    private fun fetchAndLogFCMToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                Log.d("FCM Token", "FCM token: $token")
            } else {
                Log.e("FCM Token", "Error retrieving FCM token", task.exception)
            }
        }
    }


    private fun logSavedTokens() {
        val jwtToken = TokenManager.getToken()
        val refreshToken = TokenManager.getRefreshToken()
        Log.d("MainActivity", "Saved JWT Token: $jwtToken")
        Log.d("MainActivity", "Saved Refresh Token: $refreshToken")
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    private fun continueOnboarding() {
        val lastVisitedFragment =
            sharedPreferences.getString("last_visited_fragment", "usernameFragment")
        when (lastVisitedFragment) {
            "usernameFragment" -> startFragment(R.id.usernameFragment)
            "emailFragment" -> startFragment(R.id.emailFragment)
            "passwordFragment" -> startFragment(R.id.passwordFragment)
            "nameFragment" -> startFragment(R.id.getNameFragment)
            "getbioFragment" -> startFragment(R.id.getBioFragment)
            "getpersonalityFragment" -> startFragment(R.id.getPersonalityFragment)
            "interestFragment" -> startFragment(R.id.interestFragment)
            "getcollegeFragment" -> startFragment(R.id.getCollegeFragment)
            "orientationFragment" -> startFragment(R.id.orientationFragment)
            "lovelangFragment" -> startFragment(R.id.loveLangFragment)
            else -> startFragment(R.id.usernameFragment)
        }
    }

    private fun startFragment(fragmentId: Int) {
        // Use NavController to start the fragment dynamically
        findNavController(R.id.navHostFragment).navigate(fragmentId)
    }

    private fun checkAndRequestPermissions() {
        val permissionsNeeded = arrayOf(
            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE,
            Manifest.permission.ACCESS_WIFI_STATE,
            Manifest.permission.RECEIVE_BOOT_COMPLETED,
            Manifest.permission.WAKE_LOCK,
            Manifest.permission.VIBRATE,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.CAMERA,
            Manifest.permission.MODIFY_AUDIO_SETTINGS,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )

        val permissionsToRequest = permissionsNeeded.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissionsToRequest.toTypedArray(),
                PERMISSION_REQUEST_CODE
            )
        } else {
            proceedToApp()
        }
    }

    private fun proceedToApp() {
        // Logic to proceed when all permissions are granted
        Log.d("MainActivity", "All permissions granted")
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            val deniedPermissions = permissions.filterIndexed { index, _ ->
                grantResults[index] != PackageManager.PERMISSION_GRANTED
            }


            if (deniedPermissions.isEmpty()) {
                proceedToApp()
            } else {
                Log.d("MainActivity", "Permissions denied. Please grant permissions from settings.")
//                redirectToSettings()
            }
        }
    }
}

//    private fun redirectToSettings() {
//        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
//        val uri = Uri.fromParts("package", packageName, null)
//        intent.data = uri
//        startActivity(intent)
//    }



