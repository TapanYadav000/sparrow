package com.opensociety.sparrow.settings

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.opensociety.sparrow.BookmarksActivity
import com.opensociety.sparrow.LoginActivity
import com.opensociety.sparrow.R
import com.opensociety.sparrow.SignUpActivity
import com.opensociety.sparrow.api.RetrofitInstance
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.databinding.ActivitySettingsBinding
import com.opensociety.sparrow.profile.EditProfileActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsBinding
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("app_preferences", Context.MODE_PRIVATE)

        // Enable edge-to-edge display
        enableEdgeToEdge()

        // Load user preference for dark mode
        val isDarkMode = sharedPreferences.getBoolean("dark_mode", false)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        // Retrieve the passed data
        val name = intent.getStringExtra("name")
        val bio = intent.getStringExtra("bio")
        val mainPhotoUrl = intent.getStringExtra("mainPhotoUrl")

        // Display the data
        binding.name.text = name
        binding.bio.text = bio
        Glide.with(this).load(mainPhotoUrl).into(binding.profileImage)


        binding.editProfileButton.setOnClickListener {
//            startActivity(Intent(this, EditProfileActivity::class.java))
            if (mainPhotoUrl != null) {
                Log.d("SettingsActivity", "Starting EditProfileActivity with IMAGE_URL: $mainPhotoUrl")
                val intent = Intent(this, EditProfileActivity::class.java).apply {
                    putExtra("mainPhotoUrl", mainPhotoUrl)
                }
                startActivity(intent)
            } else {
                Log.e("SettingsActivity", "Image URL is null or not set")
            }
        }
        binding.nextLogout.setOnClickListener {
            // Show confirmation dialog
            showLogoutConfirmationDialog()
        }
        binding.nextPassword.setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        }
        binding.nextTerms.setOnClickListener {
            startActivity(Intent(this, TermsActivity::class.java))
        }

        // Handle profile photo click
        binding.nextPrivacy.setOnClickListener {
            startActivity(Intent(this, PrivacyActivity::class.java))
        }
        binding.nextAbout.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
        binding.nextHelp.setOnClickListener {
            startActivity(Intent(this, HelpActivity::class.java))
        }

        // Set window insets listener for edge-to-edge support
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.settings)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Set the switch state based on the saved preference
        binding.switchButton.isChecked = isDarkMode
        // Toggle dark mode
        binding.switchButton.setOnClickListener {
            Log.d("SettingsActivity", "Dark mode toggle clicked")
//            val currentNightMode = AppCompatDelegate.getDefaultNightMode()
//            Log.d("SettingsActivity", "Current Night Mode: $currentNightMode")

            val newNightMode = if (binding.switchButton.isChecked) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
            AppCompatDelegate.setDefaultNightMode(newNightMode)

            // Save preference
            with(sharedPreferences.edit()) {
                putBoolean("dark_mode", newNightMode == AppCompatDelegate.MODE_NIGHT_YES)
                apply()
            }
        }



    }
    private fun showLogoutConfirmationDialog() {
        // Create a custom dialog
        val dialogBinding = LayoutInflater.from(this).inflate(R.layout.dialog_confirmation_logout, null)
        val builder = AlertDialog.Builder(this)
            .setView(dialogBinding)
            .setCancelable(false)  // Make it non-cancelable by clicking outside

        val dialog = builder.create()

        // Get references to the dialog views
        val btnYes = dialogBinding.findViewById<Button>(R.id.btnYes)
        val btnNo = dialogBinding.findViewById<Button>(R.id.btnNo)

        btnYes.setOnClickListener {
            // Clear the tokens when the user confirms logout
            clearAuthorizationTokens()
            // Navigate to LoginActivity
            // Start LoginActivity and clear back stack
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish() // Finish the current activity to prevent going back to the settings
        }

        btnNo.setOnClickListener {
            // Close the dialog if the user clicks No
            dialog.dismiss()
        }

        // Show the dialog
        dialog.show()
    }

    private fun clearAuthorizationTokens() {
        // Use your TokenManager to clear the JWT and refresh token
        TokenManager.saveToken("", "")  // Set both tokens to empty or null to clear them
        Log.d("SettingsActivity", "Authorization tokens cleared")
    }

    // Helper function to enable edge-to-edge display
    private fun enableEdgeToEdge() {
        // Implement your edge-to-edge display logic here
    }

}



