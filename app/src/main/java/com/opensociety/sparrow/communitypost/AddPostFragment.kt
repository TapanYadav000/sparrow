package com.opensociety.sparrow.communitypost

import android.Manifest
import android.app.Activity
import android.app.ProgressDialog
import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.arthenica.mobileffmpeg.Config
import com.arthenica.mobileffmpeg.FFmpeg
import com.arthenica.mobileffmpeg.ExecuteCallback
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.opensociety.sparrow.LoginActivity
import com.opensociety.sparrow.Models.ProfileData
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.communitypost.response.CountingRequestBody
import com.opensociety.sparrow.databinding.FragmentAddPostBinding
import com.opensociety.sparrow.utils.ApiUtils
import com.opensociety.sparrow.utils.PermissionHelper
import com.opensociety.sparrow.utils.PermissionHelper.REQUEST_CODE_STORAGE
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.HttpException
import java.io.File


@AndroidEntryPoint
class AddPostFragment : Fragment() {

    private var _binding: FragmentAddPostBinding? = null
    private val binding get() = _binding!!
    var isAnonymous = false

    @Inject
    lateinit var apiService: ApiService

    @Inject
    lateinit var apiUtils: ApiUtils

    @Inject
    lateinit var permissionHelper: PermissionHelper

    private var selectedMediaUri: Uri? = null
    private var isVideo: Boolean = false
    private var isDocument: Boolean = false
    private var postId: String? = null
    private var name: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d("AddPostFragment", "onCreateView called")
        _binding = FragmentAddPostBinding.inflate(inflater, container, false)

        val jwtToken: String? = try {
            TokenManager.getToken()
        } catch (e: Exception) {
            Log.e("AddPostFragment", "TokenManager.getToken() threw: ${e.message}", e)
            null
        }

        val masked = maskToken(jwtToken)
        if (jwtToken.isNullOrEmpty()) {
            Log.d(
                "AddPostFragment",
                "JWT Token is null or empty. Masked token: $masked. Redirecting to LoginActivity now."
            )
            redirectToLogin()
            // IMPORTANT: stop further work in this fragment if there's no token
            return binding.root
        } else {
            Log.d(
                "AddPostFragment",
                "JWT Token present. length=${jwtToken.length}, masked=$masked. Proceeding to setupView."
            )
        }

        // pass token into setupView so you can attach it to the request (if needed)
        setupView()

        arguments?.let {
            postId = it.getString("postId")
            name = it.getString(("name"))
        }

        return binding.root
    }

    private fun redirectToLogin() {
        Log.d("AddPostFragment", "Redirecting to login")
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    private fun setupView() {
        Log.d("AddPostFragment", "setupView: Initializing view setup")

        // Fetch user profile data directly from API
        Log.d("AddPostFragment", "setupView: Starting to fetch user profile data (direct call)")

        try {
            Log.d("AddPostFragment", "apiService instance: $apiService")
            val call = apiService.getUserProfileData()
            Log.d("AddPostFragment", "Retrofit Call object created: $call")

            call.enqueue(object : Callback<ProfileData> {
                override fun onResponse(call: Call<ProfileData>, response: Response<ProfileData>) {
                    Log.d("AddPostFragment", "onResponse triggered")
                    Log.d("AddPostFragment", "Response code: ${response.code()}")
                    Log.d("AddPostFragment", "Response message: ${response.message()}")
                    Log.d("AddPostFragment", "Raw response: $response")
                    Log.d("AddPostFragment", "Response body: ${response.body()}")

                    if (response.isSuccessful) {
                        val profileData = response.body()
                        if (profileData != null) {
                            Log.d("AddPostFragment", "Fetched ProfileData: $profileData")

                            Glide.with(requireContext())
                                .load(profileData.profile.data.mainPhotoUrl)
                                .placeholder(R.drawable.user23)
                                .error(R.drawable.user23)
                                .circleCrop()
                                .into(binding.imageViewUserAvatar)

                            Log.d("AddPostFragment", "Profile image loaded successfully")
                        } else {
                            Log.e("AddPostFragment", "ProfileData is null in response body")
                            Toast.makeText(
                                requireContext(),
                                "Profile data is empty",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        Log.e(
                            "AddPostFragment",
                            "HTTP error: ${response.code()} - ${response.message()}"
                        )
                        if (response.code() == 401) {
                            redirectToLogin()
                            return
                        }
                        Toast.makeText(
                            requireContext(),
                            "Failed to load profile data",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<ProfileData>, t: Throwable) {
                    Log.e("AddPostFragment", "onFailure triggered: ${t.message}", t)
                    Toast.makeText(
                        requireContext(),
                        "Error: ${t.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        } catch (e: Exception) {
            Log.e("AddPostFragment", "Exception before enqueue: ${e.message}", e)
        }

        Log.d("AddPostFragment", "setupView: Setting up button listeners")

        binding.buttonAddImage.setOnClickListener {
            Log.d("AddPostFragment", "Add image button clicked")
            openGallery("image/*")
        }

        binding.buttonAddVideo.setOnClickListener {
            Log.d("AddPostFragment", "Add video button clicked")
            openGallery("video/*")
        }

        binding.buttonPost.setOnClickListener {
            Log.d("AddPostFragment", "Post button clicked")
            uploadPost()
        }
        binding.buttonAnonymousToggle.setOnClickListener {
            isAnonymous = !isAnonymous
            if (isAnonymous) {
                binding.buttonAnonymousToggle.setImageResource(R.drawable.ic_anonymous_on)
                Toast.makeText(requireContext(), "Anonymous mode enabled", Toast.LENGTH_SHORT)
                    .show()
            } else {
                binding.buttonAnonymousToggle.setImageResource(R.drawable.ic_anonymous_off)
                Toast.makeText(requireContext(), "Anonymous mode enabled", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }


    private fun openDocumentPicker() {
        Log.d("AddPostFragment", "Opening document picker")
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "application/pdf"    // This allows any type of file to be selected
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(intent, REQUEST_DOCUMENT)
    }

    private fun openGallery(mediaType: String) {
        Log.d("AddPostFragment", "Opening gallery for media type: $mediaType")
        val intent = Intent(Intent.ACTION_PICK).apply {
            type = mediaType
        }
        Log.d("AddPostFragment", "Starting activity for result with type: $mediaType")
        startActivityForResult(intent, if (mediaType == "image/*") REQUEST_IMAGE else REQUEST_VIDEO)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        Log.d(
            "AddPostFragment",
            "onActivityResult called with requestCode: $requestCode, resultCode: $resultCode"
        )
        if (resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                selectedMediaUri = uri
                Log.d("AddPostFragment", "Media URI received: $uri")
                isVideo = requestCode == REQUEST_VIDEO
                isDocument = requestCode == REQUEST_DOCUMENT
                showPreview(uri)
            }
        }
    }

    private fun showPreview(uri: Uri) {
        Log.d("AddPostFragment", "showPreview called with URI: $uri")
        binding.imageViewMediaPreview.visibility = View.VISIBLE
        if (isVideo) {
            Log.d("AddPostFragment", "Previewing video with URI: $uri")
            binding.imageViewVideoIcon.visibility = View.VISIBLE
            // Optionally, load a thumbnail from the video URI
            Glide.with(requireContext())
                .load(uri)
                .placeholder(R.drawable.videocamera)
                .into(binding.imageViewMediaPreview)
        } else if (isDocument) {
            binding.imageViewMediaPreview.visibility = View.GONE
            binding.documentPreviewContainer.visibility = View.VISIBLE
            binding.textViewDocumentName.text = getDocumentName(uri)
        } else {
            Log.d("AddPostFragment", "Previewing image with URI: $uri")
            binding.imageViewVideoIcon.visibility = View.GONE
            Glide.with(requireContext())
                .load(uri)
                .placeholder(R.drawable.image)
                .into(binding.imageViewMediaPreview)
        }
    }

    private fun compressVideo(
        inputUri: Uri,
        outputFile: File,
        onCompressionComplete: (File) -> Unit
    ) {

        val inputPath = FileUtils.getPath(requireContext(), inputUri)
        val outputPath = "${requireContext().cacheDir.absolutePath}/compressed_video.mp4"
        val outputFileFixed = File(outputPath)


        if (outputFile.exists()) {
            outputFile.delete()
        }

        Log.d("CompressVideo", "Starting compression...")
        Log.d("CompressVideo", "Input Path: $inputPath")
        Log.d("CompressVideo", "Output Path: $outputPath")

        if (inputPath.isNullOrEmpty()) {
            Log.e("CompressVideo", "Input path is null or empty. Compression cannot proceed.")
            Toast.makeText(
                requireContext(),
                "Invalid input file for compression",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val command = arrayOf(
            "-y",
            "-i",
            "'$inputPath'",
            "-vf",
            "scale=-2:720",  // Resize video to a height of 720, maintaining aspect ratio
            "-preset",
            "fast",      // Use the "fast" preset for quicker compression
            "-crf",
            "23",           // Adjust quality with Constant Rate Factor (lower value = higher quality)
            "'$outputPath'"
        )

        Log.d("CompressVideo", "FFmpeg Command: ${command.joinToString(" ")}")

        // Enable logging for FFmpeg
        Config.enableLogCallback { logMessage ->
            Log.d("CompressVideo", logMessage.text)
        }

        // Show progress dialog
        val dialog = ProgressDialog(requireContext())
        dialog.setMessage("Compressing video...")
        dialog.setCancelable(false)
        dialog.show()

        // Execute FFmpeg command asynchronously
        val executionId = FFmpeg.executeAsync(command.joinToString(" "), object : ExecuteCallback {
            override fun apply(executionId: Long, returnCode: Int) {
                requireActivity().runOnUiThread {
                    dialog.dismiss()
                    if (returnCode == Config.RETURN_CODE_SUCCESS) {
                        Log.d("CompressVideo", "Compression successful: Output file is $outputPath")
                        onCompressionComplete(outputFile)
                    } else if (returnCode == Config.RETURN_CODE_CANCEL) {
                        Log.d("CompressVideo", "Compression cancelled")
                        Toast.makeText(
                            requireContext(),
                            "Compression cancelled",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Log.e("CompressVideo", "Compression failed")
                        Toast.makeText(requireContext(), "Compression failed", Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            }
        })

        Log.d("CompressVideo", "Started FFmpeg async execution with id: $executionId")
    }

    private fun uploadPost() {
        val title = binding.editTextPostTitle.text.toString()
        val content = binding.editTextPostContent.text.toString()
        if (title.isBlank()) {
            Toast.makeText(requireContext(), "Caption Empty", Toast.LENGTH_SHORT).show()
            return
        }

        // Check if selected media URI is null
        if (selectedMediaUri == null) {
            // No media selected, upload null file
            uploadCompressedFile(title, null)
            return
        }

        if (isVideo) {
            // If it's a video, first compress it before uploading
            val outputFile = File(requireContext().cacheDir, "compressed_video.mp4")

            compressVideo(selectedMediaUri!!, outputFile) { compressedFile ->
                uploadCompressedFile(title, compressedFile)
            }
        } else {
            // If it's an image or document, upload without compression
            val tempFile = File(requireContext().cacheDir, "temp_file")
            if (copyUriToFile(requireContext(), selectedMediaUri!!, tempFile)) {
                uploadCompressedFile(title, tempFile)
            } else {
                Toast.makeText(requireContext(), "Failed to process file", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    private fun getSelectedChipValue(): Int {
        val selectedChipId = binding.chipGroupCategories.checkedChipId
        return when (selectedChipId) {
            R.id.chip_first -> 1
            R.id.chip_second -> 2
            R.id.chip_third -> 3
            R.id.chip_fourth -> 4
            R.id.chip_fifth -> 5
            R.id.chip_sixth -> 6
            else -> 0 // Nothing selected
        }
    }

    private fun uploadCompressedFile(title: String, compressedFile: File?) {
        val startTime = System.currentTimeMillis()

        val contentType = when {
            isVideo -> "video"
            isDocument -> "document"
            selectedMediaUri != null -> "photo"
            else -> "plain_text"
        }
        Log.d("AddPostFragment", "➡️ Step 1: Preparing upload at ${System.currentTimeMillis() - startTime} ms")
        Log.d("AddPostFragment", "Content type: $contentType")

        val documentName = if (isDocument && selectedMediaUri != null) {
            getDocumentName(selectedMediaUri!!)
        } else ""

        val content = if (isDocument) documentName else binding.editTextPostContent.text.toString()
        val selectedChipValue = getSelectedChipValue()

        val dataMap = mutableMapOf<String, RequestBody>().apply {
            put("title", title.toRequestBody("text/plain".toMediaTypeOrNull()))
            put("content", content.toRequestBody("text/plain".toMediaTypeOrNull()))
            put("contentType", contentType.toRequestBody("text/plain".toMediaTypeOrNull()))
            put("postType", selectedChipValue.toString().toRequestBody("text/plain".toMediaTypeOrNull()))
            put("isAnonymous", isAnonymous.toString().toRequestBody("text/plain".toMediaTypeOrNull()))
            postId?.let { put("replytopostId", it.toRequestBody("text/plain".toMediaTypeOrNull())) }
        }

        // ✅ Track upload progress
        var multipartPart: MultipartBody.Part? = null
        if (compressedFile != null) {
            val requestBody = CountingRequestBody(
                compressedFile.asRequestBody("application/octet-stream".toMediaTypeOrNull())
            ) { bytesWritten, contentLength ->
                val progress = (100 * bytesWritten / contentLength).toInt()
                if (progress % 10 == 0) { // log every 10%
                    Log.d("AddPostFragment", "⏫ Upload Progress: $progress% (${bytesWritten / 1024} KB / ${contentLength / 1024} KB)")
                }
            }

            multipartPart = MultipartBody.Part.createFormData("attachments", compressedFile.name, requestBody)

            Log.d(
                "AddPostFragment",
                "➡️ Step 2: Attachment ready (${compressedFile.length() / 1024} KB) at ${System.currentTimeMillis() - startTime} ms"
            )
        }

        Log.d("AddPostFragment", "➡️ Step 3: DataMap prepared at ${System.currentTimeMillis() - startTime} ms")
        binding.progressBar.visibility = View.VISIBLE
        Log.d("AddPostFragment", "⏳ Progress bar visible, starting API request at ${System.currentTimeMillis() - startTime} ms")

        // Start upload
        apiService.addPost(dataMap, multipartPart).enqueue(object : Callback<Unit> {
            override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                val elapsed = System.currentTimeMillis() - startTime
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    Log.d(
                        "AddPostFragment",
                        "✅ Upload complete in ${elapsed / 1000.0}s. Response: ${response.code()}"
                    )
                    Toast.makeText(
                        requireContext(),
                        "Post uploaded successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    requireActivity().onBackPressed()
                } else {
                    val errorBody = try {
                        response.errorBody()?.string()
                    } catch (e: Exception) {
                        "Error parsing errorBody: ${e.message}"
                    }

                    Log.e(
                        "AddPostFragment",
                        """
            ❌ Upload failed in ${elapsed / 1000.0}s
            🔹 Code: ${response.code()}
            🔹 Message: ${response.message()}
            🔹 URL: ${response.raw().request.url}
            🔹 Headers: ${response.headers()}
            🔹 Error body: $errorBody
            """.trimIndent()
                    )

                    Toast.makeText(requireContext(), "Failed to upload post", Toast.LENGTH_SHORT)
                        .show()
                }
            }

            override fun onFailure(call: Call<Unit>, t: Throwable) {
                val elapsed = System.currentTimeMillis() - startTime
                binding.progressBar.visibility = View.GONE
                Log.e("AddPostFragment", "🚨 Upload failed after ${elapsed / 1000.0}s: ${t.message}", t)
                Toast.makeText(requireContext(), "Failed", Toast.LENGTH_SHORT).show()
            }
        })
    }



    private fun getDocumentName(uri: Uri): String {
        val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
        return cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) it.getString(nameIndex) else "Unknown"
            } else {
                "Unknown"
            }
        } ?: "Unknown"
    }

    private fun copyUriToFile(context: Context, uri: Uri, destinationFile: File): Boolean {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                destinationFile.outputStream().use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            true
        } catch (e: Exception) {
            Log.e("FileUtils", "Failed to copy URI to file: ${e.message}", e)
            false
        }
    }

    private fun maskToken(token: String?): String {
        if (token.isNullOrEmpty()) return "NULL_OR_EMPTY"
        return if (token.length <= 12) token else "${token.take(6)}...${token.takeLast(4)}"
    }

    // Handle permission request result
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        if (requestCode == REQUEST_CODE_STORAGE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(requireContext(), "Permission granted!", Toast.LENGTH_SHORT).show()
            } else {
                // Check if the user selected "Don't ask again"
                val neverAskAgainSelected = permissions.any {
                    !shouldShowRequestPermissionRationale(it)
                }
                if (neverAskAgainSelected) {
                    Toast.makeText(
                        requireContext(),
                        "Permission denied permanently. Please enable it in settings.",
                        Toast.LENGTH_LONG
                    ).show()
                    // Optional: Direct user to app settings
                } else {
                    Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val REQUEST_IMAGE = 1
        private const val REQUEST_VIDEO = 2
        private const val REQUEST_DOCUMENT = 3
    }
}