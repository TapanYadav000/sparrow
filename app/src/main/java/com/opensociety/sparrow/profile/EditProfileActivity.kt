package com.opensociety.sparrow.profile

import android.Manifest
import android.app.AlertDialog
import android.content.ContentValues
import com.opensociety.sparrow.R
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.opensociety.sparrow.AddCollegeActivity
import com.opensociety.sparrow.CollegeNameActivity
import com.opensociety.sparrow.Models.ProfileData
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityEditProfileBinding
import com.opensociety.sparrow.profilemodels.ProfileDetails
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import javax.inject.Inject

@AndroidEntryPoint
class EditProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var cameraLauncher: ActivityResultLauncher<Uri>
    private lateinit var galleryLauncher: ActivityResultLauncher<String>
    private lateinit var imageUri: Uri

    @Inject
    lateinit var apiService: ApiService

    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            openCamera()
        } else {
            if (!shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                showGoToSettingsDialog("Camera access is permanently denied. Please enable it in Settings.")
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val requestGalleryPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            openGallery()
        } else {
            val galleryPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }

            if (!shouldShowRequestPermissionRationale(galleryPermission)) {
                showGoToSettingsDialog("Gallery access is permanently denied. Please enable it in Settings.")
            } else {
                Toast.makeText(this, "Gallery permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.d("EditProfileActivity", "onCreate called")

        val mainPhotoUrl = intent.getStringExtra("mainPhotoUrl")
        if (mainPhotoUrl != null) {
            Log.d("EditProfileActivity", "Received IMAGE_URL: $mainPhotoUrl")
        } else {
            Log.e("EditProfileActivity", "Received IMAGE_URL is null")
        }

        // Camera launcher
        cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                binding.profileImage.setImageURI(imageUri)
            } else {
                Toast.makeText(this, "Failed to capture image", Toast.LENGTH_SHORT).show()
            }
        }

// Gallery launcher
        galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                binding.profileImage.setImageURI(it)
            }
        }


        // Set up the views using the binding object
        binding.btnSave.setOnClickListener {
            updateProfile()
        }
        // Change photo click
        binding.btnChangePhoto.setOnClickListener {
            showPhotoOptionsDialog()
        }

        val years = listOf("1st Year", "2nd Year", "3rd Year", "4th Year", "5th Year")
        val yearAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, years)
        binding.spinnerCollegeYear.setAdapter(yearAdapter)

        // ===== New: College Title / Position dropdown =====
        val titles = listOf(
            "Class Representative",
            "Secretary",
            "Event Organizer",
            "Sports Captain",
            "Cultural Head",
            "Student Council Member",
            "Club President",
            "Volunteer Coordinator"
        )

        val titleAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            titles
        )
        binding.spinnerCollegeTitle.setAdapter(titleAdapter)

        binding.selectCollege.setOnClickListener {
            startActivity(Intent(this, AddCollegeActivity::class.java))
        }


        // Fetch and display user profile
        fetchUserProfile()
    }

    private fun showPhotoOptionsDialog() {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.dialog_photo_options, null)
        dialog.setContentView(view)

        view.findViewById<TextView>(R.id.optionDelete)?.setOnClickListener {
            lifecycleScope.launch {
                try {
                    val body =
                        mapOf("photoId" to "main") // replace "main" with actual ID if available
                    val response = apiService.deletePhoto(body)
                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@EditProfileActivity,
                            "Photo deleted",
                            Toast.LENGTH_SHORT
                        ).show()
                        binding.profileImage.setImageResource(R.drawable.unknownuser) // fallback image
                    } else {
                        Toast.makeText(
                            this@EditProfileActivity,
                            "Failed to delete",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@EditProfileActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            dialog.dismiss()
        }

        view.findViewById<TextView>(R.id.optionCamera)?.setOnClickListener {
            checkCameraPermissionAndOpen()
            dialog.dismiss()
        }

        view.findViewById<TextView>(R.id.optionGallery)?.setOnClickListener {
            checkGalleryPermissionAndOpen()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun fetchUserProfile() {
        val call = apiService.getUserProfileData()

        call.enqueue(object : Callback<ProfileData> {
            override fun onResponse(call: Call<ProfileData>, response: Response<ProfileData>) {
                if (response.isSuccessful) {
                    val profile = response.body()?.profile
                    profile?.let { populateProfileData(it.data) }
                } else {
                    // Handle the error
                }
            }

            override fun onFailure(call: Call<ProfileData>, t: Throwable) {
                // Handle the failure
            }
        })
    }

    private fun populateProfileData(profileDetails: ProfileDetails) {
        binding.inputName.setText(profileDetails.name)
        binding.inputBio.setText(profileDetails.bio)

        // Load the profile image using Picasso or another image loading library
        Picasso.get().load(profileDetails.mainPhotoUrl).into(binding.profileImage)


        // ✅ Control college title field based on verification
        // ✅ Enable College Title only if verified
        if (profileDetails.isVerified) {
            binding.spinnerCollegeTitle.isEnabled = true
            binding.spinnerCollegeTitle.hint = "College Title / Position"
            binding.spinnerCollegeTitle.setText("") // optional: reset
        } else {
            binding.spinnerCollegeTitle.isEnabled = false
            binding.spinnerCollegeTitle.setText("") // clear any previous selection
            binding.spinnerCollegeTitle.hint = "Verified users only"

            // Optional: prevent dropdown from opening
            binding.spinnerCollegeTitle.setOnClickListener {
                Toast.makeText(this, "Only verified users can select a college title", Toast.LENGTH_SHORT).show()
            }
        }


    }

    private fun updateProfile() {
        val updatedData = UpdatedData(
            name = binding.inputName.text.toString(),
            bio = binding.inputBio.text.toString(),
            collegeYear = binding.spinnerCollegeYear.text.toString(),
            collegeTitle = binding.spinnerCollegeTitle.text.toString() // include title if needed
        )

        val requestBody = UpdateProfileRequest(updatedData)

        // Log request body
        Log.d("EditProfileActivity", "UpdateProfileRequest: $requestBody")

        val call = apiService.updateProfile(requestBody)

        call.enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                Log.d("EditProfileActivity", "Response code: ${response.code()}")
                Log.d("EditProfileActivity", "Response message: ${response.message()}")
                try {
                    val errorBody = response.errorBody()?.string()
                    if (!errorBody.isNullOrEmpty()) {
                        Log.e("EditProfileActivity", "Error body: $errorBody")
                    }
                } catch (e: Exception) {
                    Log.e("EditProfileActivity", "Error reading errorBody", e)
                }

                if (response.isSuccessful) {
                    Log.d("EditProfileActivity", "Profile update successful")
                    Toast.makeText(this@EditProfileActivity, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Log.e(
                        "EditProfileActivity",
                        "Profile update failed with code: ${response.code()} and message: ${response.message()}"
                    )
                    Toast.makeText(this@EditProfileActivity, "Failed to update profile", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Log.e("EditProfileActivity", "Profile update failed due to: ${t.message}", t)
                Toast.makeText(this@EditProfileActivity, "Failed to update profile", Toast.LENGTH_SHORT).show()
            }
        })
    }


    /** ===== PERMISSION CHECKS ===== **/

    private fun checkCameraPermissionAndOpen() {
        val cameraPermission = Manifest.permission.CAMERA

        when {
            ContextCompat.checkSelfPermission(this, cameraPermission) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            shouldShowRequestPermissionRationale(cameraPermission) -> {
                showPermissionRationale(
                    message = "We need camera access so you can take a profile picture.",
                    permission = cameraPermission,
                    launcher = requestCameraPermission
                )
            }
            else -> {
                requestCameraPermission.launch(cameraPermission)
            }
        }
    }

    private fun checkGalleryPermissionAndOpen() {
        val galleryPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        when {
            ContextCompat.checkSelfPermission(this, galleryPermission) == PackageManager.PERMISSION_GRANTED -> {
                openGallery()
            }
            shouldShowRequestPermissionRationale(galleryPermission) -> {
                showPermissionRationale(
                    message = "We need access to your photos so you can choose a profile picture.",
                    permission = galleryPermission,
                    launcher = requestGalleryPermission
                )
            }
            else -> {
                requestGalleryPermission.launch(galleryPermission)
            }
        }
    }


    /** ===== OPEN CAMERA / GALLERY ===== **/

    private fun openCamera() {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.TITLE, "New Picture")
            put(MediaStore.Images.Media.DESCRIPTION, "From Camera")
        }

        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        if (uri != null) {
            imageUri = uri
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(this, "Unable to open camera", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openGallery() {
        galleryLauncher.launch("image/*")
    }

    private fun showGoToSettingsDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Permission Required")
            .setMessage(message)
            .setPositiveButton("Go to Settings") { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                intent.data = Uri.fromParts("package", packageName, null)
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }


    private fun showPermissionRationale(message: String, permission: String, launcher: ActivityResultLauncher<String>) {
        AlertDialog.Builder(this)
            .setTitle("Permission Required")
            .setMessage(message)
            .setPositiveButton("OK") { _, _ ->
                Log.d("EditProfileActivity", "User accepted rationale. Requesting permission: $permission")
                launcher.launch(permission)
            }
            .setNegativeButton("Cancel") { _, _ ->
                Log.d("EditProfileActivity", "User declined rationale for permission: $permission")
            }
            .show()
    }


    private fun openZoomPreview(bitmap: Bitmap) {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        val byteArray = stream.toByteArray()

        val intent = Intent(this, PreviewActivity::class.java)
        intent.putExtra("image_bitmap", byteArray)
        startActivity(intent)
    }



}
