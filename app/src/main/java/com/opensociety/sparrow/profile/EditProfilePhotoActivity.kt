package com.opensociety.sparrow.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class EditProfilePhotoActivity : AppCompatActivity() {
    private val PICK_IMAGE_REQUEST = 1
    private lateinit var imageView: ImageView
    private lateinit var changePhotoButton: ImageButton
    private lateinit var saveImageButton: ImageButton

    @Inject
    lateinit var apiService: ApiService

    private var selectedImageUri: Uri? = null // Store the selected image URI

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_profile_photo)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        imageView = findViewById(R.id.edit_profile_photo)
        changePhotoButton = findViewById(R.id.change_photo_button)
        saveImageButton = findViewById(R.id.save_image_button)

        val imageUrl = intent.getStringExtra("IMAGE_URL")
        Log.d("EditProfilePhotoActivity", "Received image URL: $imageUrl")

        if (imageUrl != null) {
            Glide.with(this).load(imageUrl).into(imageView)
        } else {
            Log.e("EditProfilePhotoActivity", "Image URL is null")
        }

        changePhotoButton.setOnClickListener {
            Log.d("EditProfilePhotoActivity", "Change photo button clicked")
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }

        saveImageButton.setOnClickListener {
            Log.d("EditProfilePhotoActivity", "Save image button clicked")
            selectedImageUri?.let { uri ->
                updateProfilePhoto(uri)
            } ?: run {
                Log.e("EditProfilePhotoActivity", "No image selected to save")
                Toast.makeText(this, "No image selected!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.data != null) {
            selectedImageUri = data.data
            Log.d("EditProfilePhotoActivity", "Image selected: $selectedImageUri")
            imageView.setImageURI(selectedImageUri)
        } else {
            Log.e("EditProfilePhotoActivity", "Failed to select image or no image data")
        }
    }

    private fun updateProfilePhoto(uri: Uri) {
        val file = File(getRealPathFromURI(uri)) // Convert URI to File
        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("attachments", file.name, requestFile)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("EditProfilePhotoActivity", "Uploading image: ${file.name}")
                val response = apiService.updateProfilePhoto(body)
                Log.d("EditProfilePhotoActivity", "API response: ${response.body()}")
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        Log.d("EditProfilePhotoActivity", "Image uploaded successfully")
                        Toast.makeText(this@EditProfilePhotoActivity, "Image uploaded successfully!", Toast.LENGTH_SHORT).show()
                    } else {
                        Log.e("EditProfilePhotoActivity", "Failed to upload image: ${response.errorBody()?.string()}")
                        Toast.makeText(this@EditProfilePhotoActivity, "Saved", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("EditProfilePhotoActivity", "Exception while uploading image: ${e.message}")
                withContext(Dispatchers.Main) {
//                    Toast.makeText(this@EditProfilePhotoActivity, "An error occurred: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun getRealPathFromURI(uri: Uri): String {
        var path = ""
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = contentResolver.query(uri, projection, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val columnIndex = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                path = it.getString(columnIndex)
            }
        }
        return path
    }

    private fun enableEdgeToEdge() {
        // Implement your edge-to-edge display logic here
    }
}



