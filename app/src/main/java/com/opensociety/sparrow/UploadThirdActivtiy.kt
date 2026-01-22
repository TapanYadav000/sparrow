package com.opensociety.sparrow


import androidx.appcompat.app.AppCompatActivity

class UploadThirdActivity : AppCompatActivity() {
//    Unecessary file and its related file are also uncessary even 3rd screen is not using any any external file
//    private var selectedImageUri: Uri? = null
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(binding.root)
//
//        binding.selectImageButton.setOnClickListener {
//            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
//            startActivityForResult(intent, 1)
//        }
//
//        binding.uploadButton.setOnClickListener {
//            uploadData()
//        }
//    }
//
//    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
//        super.onActivityResult(requestCode, resultCode, data)
//        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
//            selectedImageUri = data.data
//            binding.imageView.setImageURI(selectedImageUri)
//        }
//    }
//
//    private fun uploadData() {
//        val name = binding.nameEditText.text.toString().trim()
//        val bio = binding.bioEditText.text.toString().trim()
//
//        if (name.isEmpty()) {
//            Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        selectedImageUri?.let { uri ->
//            CoroutineScope(Dispatchers.IO).launch {
//                try {
//                    val file = File(cacheDir, "temp_image.jpg")
//                    val inputStream = contentResolver.openInputStream(uri)
//                    val outputStream = FileOutputStream(file)
//                    inputStream?.copyTo(outputStream)
//                    inputStream?.close()
//                    outputStream.close()
//
//                    val requestBody = MultipartBody.Builder()
//                        .setType(MultipartBody.FORM)
//                        .addFormDataPart("name", name)
//                        .addFormDataPart("bio", bio)
//                        .addFormDataPart("image", file.name, file.asRequestBody("image/jpeg".toMediaTypeOrNull()))
//                        .build()
//
//                    val client = OkHttpClient()
//                    val request = Request.Builder()
//                        .url("https://your-server-endpoint/profile/createProfile") // Replace with your server endpoint
//                        .post(requestBody)
//                        .addHeader("Authorization", "Bearer ${RetrofitInstance.getToken()}")
//                        .build()
//
//                    val response = client.newCall(request).execute()
//
//                    withContext(Dispatchers.Main) {
//                        if (response.isSuccessful) {
//                            Toast.makeText(this@UploadThirdActivity, "Upload successful", Toast.LENGTH_SHORT).show()
//                            // Handle successful upload, e.g., navigate to another fragment or activity
//                        } else {
//                            Toast.makeText(this@UploadThirdActivity, "Upload failed: Server error", Toast.LENGTH_SHORT).show()
//                        }
//                    }
//                } catch (e: Exception) {
//                    withContext(Dispatchers.Main) {
//                        Toast.makeText(this@UploadThirdActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
//                    }
//                }
//            }
//        } ?: run {
//            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show()
//        }
//    }
//
//    // Helper method to get real path from URI
//    private fun getRealPathFromURI(uri: Uri): String {
//        val projection = arrayOf(MediaStore.Images.Media.DATA)
//        val cursor = contentResolver.query(uri, projection, null, null, null)
//        cursor?.use {
//            it.moveToFirst()
//            val columnIndex = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
//            return it.getString(columnIndex)
//        }
//        return uri.path ?: ""
//    }
}














