package com.opensociety.sparrow.onboard

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.FragmentGetPhotoBinding
import com.opensociety.sparrow.databinding.FragmentUsernameBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class GetPhotoFragment : Fragment() {

    private val REQUEST_PERMISSION = 1
    private val REQUEST_GALLERY = 2
    private var selectedImageUri: Uri? = null
    private lateinit var binding: FragmentGetPhotoBinding
    private var navigateToHomeActivity: Boolean = false

    @Inject
    lateinit var apiService: ApiService// Inject ApiService using Dagger Hilt

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentGetPhotoBinding.inflate(inflater, container, false)
        Log.d("GetPhotoFragment", "onCreateView called")
        Log.d("GetPhotoFragment", "apiService initialized: ${::apiService.isInitialized}")
        binding.imagePreview.setOnClickListener {
            openGallery()
        }
// Check if there's an argument passed to determine navigation
        arguments?.let {
            navigateToHomeActivity = it.getBoolean("navigateToHome", false)
        }
        // Handle the Next button click
        binding.nextButton.setOnClickListener {
            selectedImageUri?.let { uri ->
                Log.d("GetPhotoFragment", "Selected Image URI: $uri")
                uploadProfileImage(uri)
            } ?: Toast.makeText(requireContext(), "Please select an image", Toast.LENGTH_SHORT)
                .show()
        }


        return binding.root
    }


    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, REQUEST_GALLERY)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery()  // Open the gallery if permission is granted
            } else {
                Toast.makeText(requireContext(), "Permission Denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_GALLERY && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                selectedImageUri = uri
                // Load selected image into the photo section of the screen
                val imageView = view?.findViewById<ImageView>(R.id.imagePreview)
                imageView?.setImageURI(uri)  // Assuming you have an ImageView to display the image
            }
        }
    }

    private fun uploadProfileImage(imageUri: Uri) {
        Log.d("GetPhotoFragment", "Uploading image: $imageUri")
        // Convert the Uri into a MultipartBody.Part
        val file = File(getRealPathFromURI(imageUri))  // Convert URI to file path
        Log.d("GetPhotoFragment", "File path: ${file.absolutePath}")
        val requestBody = RequestBody.create("image/*".toMediaType(), file)
        val body = MultipartBody.Part.createFormData("attachments", file.name, requestBody)

        // Using the injected ApiService to upload the profile image
            lifecycleScope.launch {
                try {
                    val response = apiService.uploadProfileImage(body)
                    if (response.isSuccessful) {
                        Log.d("GetPhotoFragment", "Upload successful")

                        val sharedPreferences = requireContext().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                        sharedPreferences.edit().putString("last_visited_fragment", "getphotoFragment").apply()
                        sharedPreferences.edit().putBoolean("photoUploaded", true).apply()
                        // If the flag is true, navigate to HomeActivity
                        if (navigateToHomeActivity) {
                            findNavController().navigate(R.id.action_getPhotoFragment_to_homeActivity)
                        } else {
                            findNavController().navigate(R.id.action_getPhotoFragment_to_getNameFragment)
                        }
                    } else {
                        val errorMsg = response.errorBody()?.string()
                        Log.e("GetPhotoFragment", "Upload failed: $errorMsg")
                        Toast.makeText(requireContext(), "AllowPermission: $errorMsg", Toast.LENGTH_SHORT)
                            .show()
                    }
                } catch (e: Exception) {
                    Log.e("GetPhotoFragment", "Error uploading image: ${e.message}")
                    Toast.makeText(requireContext(), "Upload failed", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun getRealPathFromURI(contentUri: Uri): String {
        Log.d("GetPhotoFragment", "Getting real path for URI: $contentUri")
        val cursor = requireContext().contentResolver.query(contentUri, null, null, null, null)
        cursor?.moveToFirst()
        val index = cursor?.getColumnIndex(MediaStore.Images.ImageColumns.DATA)
        val path = cursor?.getString(index!!) ?: ""
        Log.d("GetPhotoFragment", "File path: $path")
        return cursor?.getString(index!!) ?: ""
    }
}

//    private fun navigateToConfirmationFragment() {
//        val fragmentTransaction = parentFragmentManager.beginTransaction()
//        fragmentTransaction.replace(R.id.fragmentRegister, GetNameFragment())
//        fragmentTransaction.addToBackStack(null)
//        fragmentTransaction.commit()
//    }


