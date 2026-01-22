package com.opensociety.sparrow.profile

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.databinding.FragmentPostBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream


@AndroidEntryPoint
class PostFragment : Fragment() {
    private lateinit var binding: FragmentPostBinding
    private var imageUri: Uri? = null

    // Activity result launcher to pick an image from gallery
    private val launcher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            imageUri = uri
            binding.selectedImage.setImageURI(uri)
        }
    }

    companion object {
        fun newInstance(): PostFragment {
            return PostFragment()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPostBinding.inflate(inflater, container, false)

        // Open gallery to select an image when the "Add Photo" button is clicked
        binding.addPhotoButton.setOnClickListener {
            launcher.launch("image/*")
        }

        // Handle the post button click and upload the image
        binding.postButton.setOnClickListener {
            imageUri?.let { uri ->
                uploadData(uri)
            } ?: run {
                Toast.makeText(requireContext(), "Please select an image", Toast.LENGTH_SHORT).show()
            }
        }

        return binding.root
    }

    private fun uploadData(uri: Uri) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("PostFragment", "Starting photo upload process.")
                val file = File(requireContext().cacheDir, "temp_image.jpg")
                val inputStream = requireActivity().contentResolver.openInputStream(uri)
                val outputStream = FileOutputStream(file)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                Log.d("PostFragment", "Temporary file created at: ${file.absolutePath}")

                val requestBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("attachments", file.name, file.asRequestBody("image/jpeg".toMediaTypeOrNull()))
                    .build()

                val client = OkHttpClient()

                val request = Request.Builder()
                    .url("https://sparrow.theopensociety.in/profile/createProfile/addPhoto")
                    .addHeader("Authorization", "Bearer ${TokenManager.getToken()}")
                    .post(requestBody)
                    .build()

                Log.d("PostFragment", "HTTP Request built: ${request.url}")

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Log.d("PostFragment", "Photo uploaded successfully. Response code: ${response.code}")
                        Log.e("PostFragment", "Response message: ${response.message}")
                        Log.e("PostFragment", "Response body: $responseBody")
                        Toast.makeText(requireContext(), "Photo uploaded successfully", Toast.LENGTH_SHORT).show()
                    } else {
                        Log.e("PostFragment", "Failed to upload photo. Response code: ${response.code}")
                        Log.e("PostFragment", "Response message: ${response.message}")
                        Log.e("PostFragment", "Response body: $responseBody")
                        Toast.makeText(requireContext(), "Error uploading photo", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("PostFragment", "Error uploading photo", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } finally {
                Log.d("PostFragment", "Photo upload process completed.")
            }
        }
    }
}
