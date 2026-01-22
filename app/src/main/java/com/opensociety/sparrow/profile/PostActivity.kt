package com.opensociety.sparrow.profile

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityPostBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

@AndroidEntryPoint
class PostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPostBinding
    private var imageUri: Uri? = null

    @Inject
    lateinit var apiService: ApiService // Inject the ApiService instance

    private val launcher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            imageUri = uri
            binding.selectImage.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Edge to edge setup for system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Select image logic
        binding.selectImage.setOnClickListener {
            launcher.launch("image/*")
        }

        // Cancel button logic
        binding.cancelButton.setOnClickListener {
            finish() // Finish the activity when cancel is clicked
        }

        // Post button logic
        binding.postButton.setOnClickListener {
            imageUri?.let { uri ->
                uploadData(uri)
            } ?: run {
                Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun uploadData(uri: Uri) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("PostActivity", "Starting photo upload process.")
                val file = File(cacheDir, "temp_image.jpg")
                val inputStream = contentResolver.openInputStream(uri)
                val outputStream = FileOutputStream(file)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                Log.d("PostActivity", "Temporary file created at: ${file.absolutePath}")

                // Create a MultipartBody.Part for the file
                val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                val bodyPart = MultipartBody.Part.createFormData("attachments", file.name, requestBody)

                // Use the injected ApiService to make the upload call
                val response = apiService.uploadPhoto(bodyPart)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Log.d("PostActivity", "Photo uploaded successfully. Response code: ${response.code()}")
                        Toast.makeText(this@PostActivity, "Photo uploaded successfully", Toast.LENGTH_SHORT).show()
                    } else {
                        Log.e("PostActivity", "Failed to upload photo. Response code: ${response.code()}")
                        Toast.makeText(this@PostActivity, "Failed to upload photo", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("PostActivity", "Error uploading photo", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@PostActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } finally {
                Log.d("PostActivity", "Photo upload process completed.")
            }
        }
    }
}

