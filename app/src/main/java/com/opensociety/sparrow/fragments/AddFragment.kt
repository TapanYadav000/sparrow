package com.opensociety.sparrow.fragments

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.databinding.FragmentAddBinding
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
class AddFragment : Fragment() {
    private lateinit var binding: FragmentAddBinding
    private var imageUri: Uri? = null

    private val launcher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            imageUri = uri
            binding.selectImage.setImageURI(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAddBinding.inflate(inflater, container, false)


        binding.selectImage.setOnClickListener {
            launcher.launch("image/*")
        }

        binding.cancelButton.setOnClickListener {
//            requireActivity().supportFragmentManager.beginTransaction()
//                .replace(R.id.fragment_home, HomeFragment())
//                .commit()
        }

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
                Log.d("AddFragment", "Starting photo upload process.")
                val file = File(requireContext().cacheDir, "temp_image.jpg")
                val inputStream = requireActivity().contentResolver.openInputStream(uri)
                val outputStream = FileOutputStream(file)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                Log.d("AddFragment", "Temporary file created at: ${file.absolutePath}")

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
                Log.d("AddFragment", "HTTP Request built: ${request.url}")

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Log.d("AddFragment", "Photo uploaded successfully. Response code: ${response.code}")
                        Log.e("AddFragment", "Response message: ${response.message}")
                        Log.e("AddFragment", "Response body: $responseBody")
                        Toast.makeText(requireContext(), "Photo uploaded successfully", Toast.LENGTH_SHORT).show()
//                        requireActivity().supportFragmentManager.beginTransaction()
//                            .replace(R.id.fragment_home, HomeFragment())
//                            .commit()
                    } else {
                        Log.e("AddFragment", "Failed to upload photo. Response code: ${response.code}")
                        Log.e("AddFragment", "Response message: ${response.message}")
                        Log.e("AddFragment", "Response body: $responseBody")
                        Toast.makeText(requireContext(), "Allow Permission", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("AddFragment", "Error uploading photo", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT)
                        .show()
                }
            }finally {
                    Log.d("AddFragment", "Photo upload process completed.")
                }
            }
        }
    }


