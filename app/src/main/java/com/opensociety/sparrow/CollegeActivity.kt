package com.opensociety.sparrow


import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityCollegeBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@AndroidEntryPoint
class CollegeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCollegeBinding
    private var imageUri: Uri? = null

    @Inject
    lateinit var apiService: ApiService

    private val launcher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            imageUri = uri
            binding.selectImage.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollegeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.selectImage.setOnClickListener {
            launcher.launch("image/*")
        }

        binding.cancelButton.setOnClickListener {
            finish() // Finish the activity
        }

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
                val file = File(cacheDir, "temp_image.jpg")
                val inputStream = contentResolver.openInputStream(uri)
                val outputStream = FileOutputStream(file)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                val multipartBody = MultipartBody.Part.createFormData("image", file.name, requestBody)

                // Call API using Retrofit
                val response = apiService.uploadProfileImage(multipartBody)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@CollegeActivity, "Photo uploaded successfully", Toast.LENGTH_SHORT).show()
                        navigateToCollegeNameActivity()
                    } else {
                        Toast.makeText(this@CollegeActivity, "Failed to upload photo: ${response.message()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("CollegeActivity", "Error uploading photo", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@CollegeActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun navigateToCollegeNameActivity() {
        Toast.makeText(this, "Proceed to add your college name!", Toast.LENGTH_LONG).show()
        val intent = Intent(this, CollegeNameActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish() // Finish the current activity
    }
}


