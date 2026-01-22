package com.opensociety.sparrow


import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.opensociety.sparrow.databinding.ActivityUploadProfileBinding
import com.opensociety.sparrow.Models.UploadProfileRequest
import com.opensociety.sparrow.api.ApiService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class UploadProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUploadProfileBinding

    @Inject
    lateinit var apiService: ApiService

/*    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUploadProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.saveBtn.setOnClickListener {
            uploadData()
        }
    }*/

  /*  private fun uploadData() {
        val name = binding.nameEditText.text.toString().trim()
        val bio = binding.bioEditText.text.toString().trim()
        val interests = binding.interestEditText.text.toString().trim().split(",").map { it.trim() }
        val age = binding.ageEditText.text.toString().trim().toIntOrNull() ?: 0
        val city = binding.cityEditText.text.toString().trim()
        val gender = binding.genderEditText.text.toString().trim()
        val orientation = binding.orientationEditText.text.toString().trim().split(",").map { it.trim() }
        val personality = binding.personalityEditText.text.toString().trim()

        if (name.isEmpty()) {
            Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val profileRequest = UploadProfileRequest(
                    name = name,
                    bio = bio,
                    interest = interests,
                    age = age,
                    city = city,
                    gender = gender,
                    orientation = orientation,
                    personality = personality
                )


                // API call without passing the token manually
                val response = apiService.createProfile(profileRequest)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@UploadProfileActivity,
                            "Profile uploaded successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                        navigateToHome()
                    } else {
                        Toast.makeText(
                            this@UploadProfileActivity,
                            "Failed to upload profile: ${response.message()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@UploadProfileActivity,
                        "Error: ${e.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }*/

    private fun navigateToHome() {
        Toast.makeText(this, "Add a cool and aesthetic profile photo!", Toast.LENGTH_LONG).show()
        val intent = Intent(this, CollegeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}


