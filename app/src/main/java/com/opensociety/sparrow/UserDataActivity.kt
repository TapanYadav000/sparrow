package com.opensociety.sparrow

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.opensociety.sparrow.databinding.ActivityUserDataBinding
import java.io.ByteArrayOutputStream
import java.io.InputStream

class UserDataActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserDataBinding
    private var selectedImageUri: Uri? = null

    companion object {
        const val TAG = "UserDataActivity"
        private const val PERMISSION_REQUEST_CODE = 1002

        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
        private val REQUIRED_PERMISSIONS = arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO
        )
    }

    private val pickImageContract =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                binding.profileImage.setImageURI(selectedImageUri)
                Log.d(TAG, "Selected image URI: $selectedImageUri")
            }
        }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        checkAndRequestPermissions()

        binding.addImage.setOnClickListener {
            openGallery()
        }

        binding.saveBtn.setOnClickListener {
            val name = binding.name.editText?.text.toString().trim()
            val bio = binding.bio.editText?.text.toString().trim()

            if (name.isNotEmpty()) {
                Log.d(TAG, "Uploading user data: name = $name, bio = $bio")
                uploadUserData(name, bio, selectedImageUri)
            } else {
                Toast.makeText(this@UserDataActivity, "Name is required", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openGallery() {
        pickImageContract.launch("image/*")
    }

    private fun getBase64FromUri(uri: Uri): String? {
        val inputStream: InputStream? = contentResolver.openInputStream(uri)
        val byteArrayOutputStream = ByteArrayOutputStream()
        val buffer = ByteArray(1024)
        var len: Int
        if (inputStream != null) {
            while (inputStream.read(buffer).also { len = it } != -1) {
                byteArrayOutputStream.write(buffer, 0, len)
            }
        }
        return Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.DEFAULT)
    }

    private fun uploadUserData(name: String, bio: String?, imageUri: Uri?) {
//        val base64Image = imageUri?.let { getBase64FromUri(it) }
//        val userData = UserData(name, bio, base64Image)
//
//        CoroutineScope(Dispatchers.IO).launch {
//            try {
//                val response = RetrofitInstance.api.uploadUserData("Bearer ${RetrofitInstance.getToken()}", userData)
//                if (response.isSuccessful) {
//                    Log.d(TAG, "Data uploaded successfully")
//                    runOnUiThread {
//                        Toast.makeText(this@UserDataActivity, "Data uploaded successfully", Toast.LENGTH_SHORT).show()
//                    }
//                } else {
//                    val errorBody = response.errorBody()?.string()
//                    Log.e(TAG, "Failed to upload data: $errorBody")
//                    runOnUiThread {
//                        Toast.makeText(this@UserDataActivity, "Failed to upload data: $errorBody", Toast.LENGTH_SHORT).show()
//                    }
//                }
//            } catch (e: Exception) {
//                Log.e(TAG, "Network error: ${e.message}", e)
//                runOnUiThread {
//                    Toast.makeText(this@UserDataActivity, "Network error. Please try again later.", Toast.LENGTH_SHORT).show()
//                }
//            }
//        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun checkAndRequestPermissions() {
        if (!arePermissionsGranted()) {
            ActivityCompat.requestPermissions(
                this,
                REQUIRED_PERMISSIONS,
                PERMISSION_REQUEST_CODE
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun arePermissionsGranted(): Boolean {
        for (permission in REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    permission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return false
            }
        }
        return true
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Log.d(TAG, "Permissions granted.")
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }
}




























