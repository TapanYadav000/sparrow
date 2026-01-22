package com.opensociety.sparrow.verification

import android.app.Activity
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityGetVerifiedBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.SocketTimeoutException
import javax.inject.Inject

@AndroidEntryPoint
class GetVerifiedActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGetVerifiedBinding
    private var documentUploaded = false
    private var cameraImageUri: Uri? = null
    private var documentUri: Uri? = null


    @Inject
    lateinit var apiService: ApiService

    private val imagePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val granted = permissions.entries.all { it.value }
            if (granted) {
                openImagePickerOptions()
            } else {
                Toast.makeText(this, "Permissions denied. Cannot upload photo.", Toast.LENGTH_SHORT).show()
            }
        }

    private val filePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                openFilePicker()
            } else {
                Toast.makeText(this, "Permission denied. Cannot upload file.", Toast.LENGTH_SHORT).show()
            }
        }

    // Image picker result
    private val imagePickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                // If user picked from gallery
                val pickedUri = result.data?.data

                documentUri = pickedUri ?: cameraImageUri  // fallback to camera URI

                documentUri?.let {
                    documentUploaded = true
                    Toast.makeText(this, "Document photo selected", Toast.LENGTH_SHORT).show()
                    checkSubmitButtonState()
                }
            }
        }

    private val filePickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                documentUri = result.data?.data
                documentUri?.let {
                    documentUploaded = true
                    Toast.makeText(this, "Document selected", Toast.LENGTH_SHORT).show()
                    checkSubmitButtonState()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGetVerifiedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSubmitVerification.isEnabled = false
        binding.btnSubmitVerification.alpha = 0.5f

        binding.uploadDocPhotoOption.setOnClickListener { checkImagePermissions() }
        binding.uploadDocFileOption.setOnClickListener { checkFilePermission() }

        // Submit button
        binding.btnSubmitVerification.setOnClickListener {
            uploadVerification()
        }
    }

    private fun checkImagePermissions() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(android.Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            permissions.add(android.Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permissions.add(android.Manifest.permission.CAMERA)

        imagePermissionLauncher.launch(permissions.toTypedArray())
    }

    private fun checkFilePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            openFilePicker()
        } else {
            filePermissionLauncher.launch(android.Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    private fun openImagePickerOptions() {
        val options = arrayOf("Camera", "Gallery")
        MaterialAlertDialogBuilder(this)
            .setTitle("Select Photo")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun openCamera() {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.TITLE, "Document Photo")
            put(MediaStore.Images.Media.DESCRIPTION, "Photo taken for verification")
        }
        cameraImageUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri)
        }
        imagePickerLauncher.launch(intent)
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.type = "application/pdf"
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        filePickerLauncher.launch(intent)
    }

    private fun checkSubmitButtonState() {
        if (documentUploaded) {
            binding.btnSubmitVerification.isEnabled = true
            binding.btnSubmitVerification.alpha = 1f
        }
    }


    private fun uploadVerification() {
        if (documentUri == null) {
            Log.w("UploadVerification", "Document URI is null. Aborting upload.")
            return
        }

        // Show progress dialog
        val progressDialog = ProgressDialog(this).apply {
            setMessage("Uploading your document...")
            setCancelable(false)
            show()
        }

        lifecycleScope.launch {
            try {
                Log.d("UploadVerification", "Opening input stream for documentUri: $documentUri")

                val inputStream = contentResolver.openInputStream(documentUri!!)
                val fileBytes = inputStream?.readBytes()

                if (fileBytes == null) {
                    Log.e("UploadVerification", "Failed to read file bytes. InputStream is null.")
                    progressDialog.dismiss()
                    return@launch
                }

                Log.d("UploadVerification", "File read successfully. Size: ${fileBytes.size} bytes")

                val requestBody = fileBytes.toRequestBody("application/pdf".toMediaTypeOrNull())
                val filePart = MultipartBody.Part.createFormData(
                    "attachments",
                    "document.pdf",
                    requestBody
                )

                Log.d("UploadVerification", "Multipart file created. Name: document.pdf, MediaType: application/pdf")

                val response = try {
                    apiService.uploadVerificationFile(filePart)
                } catch (e: SocketTimeoutException) {
                    Log.e("UploadVerification", "Upload timed out", e)
                    progressDialog.dismiss()
                    showRetryDialog("Upload timed out. Please try again.")
                    return@launch
                }

                progressDialog.dismiss()

                Log.d("UploadVerification", "API call completed. Response code: ${response.code()}, message: ${response.message()}")

                if (response.isSuccessful) {
                    Log.i("UploadVerification", "Upload successful. Response body: ${response.body()}")
                    Toast.makeText(this@GetVerifiedActivity, "Submitted Successfully", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@GetVerifiedActivity, VerificationStatusActivity::class.java))
                    finish()
                } else {
                    Log.w("UploadVerification", "Upload failed. Error body: ${response.errorBody()?.string()}")
                    Toast.makeText(this@GetVerifiedActivity, "Submission failed", Toast.LENGTH_SHORT).show()
                }
            } catch (e: SocketTimeoutException) {
                Log.e("UploadVerification", "Timeout during upload", e)
                progressDialog.dismiss()
                showRetryDialog("Upload failed due to timeout. Please try again.")
            } catch (e: Exception) {
                Log.e("UploadVerification", "Exception during upload: ${e.message}", e)
                progressDialog.dismiss()
                Toast.makeText(this@GetVerifiedActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showRetryDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Upload Error")
            .setMessage(message)
            .setPositiveButton("Retry") { _, _ -> uploadVerification() }
            .setNegativeButton("Cancel", null)
            .show()
    }
}




