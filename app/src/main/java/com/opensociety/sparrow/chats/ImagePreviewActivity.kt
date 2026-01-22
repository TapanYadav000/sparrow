package com.opensociety.sparrow.chats

import android.net.Uri
import android.os.Bundle
import android.util.Log
import com.google.gson.reflect.TypeToken
import androidx.appcompat.app.AppCompatActivity
import java.util.UUID
import com.bumptech.glide.Glide
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityImagePreviewBinding
import com.opensociety.sparrow.inboxdata.Member
import com.opensociety.sparrow.storage.ChatMessageDao
import com.opensociety.sparrow.storage.ChatMessageEntity
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject


@AndroidEntryPoint
class ImagePreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImagePreviewBinding
    private lateinit var chatId: String
    private var selectedImageUri: Uri? = null
    private lateinit var currentUserName: String
    private lateinit var members: List<Member>



    @Inject
    lateinit var apiService: ApiService
    @Inject
    lateinit var chatMessageDao: ChatMessageDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImagePreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)


        // Get the image URI from the intent
        val imageUri = intent.getStringExtra("imageUri")
        chatId = intent.getStringExtra("chatId") ?: ""
        currentUserName = intent.getStringExtra("currentUserName") ?: "defaultUserName"
        val membersJson = intent.getStringExtra("members") ?: "[]"
        members = Gson().fromJson(membersJson, object : TypeToken<List<Member>>() {}.type)
        Log.d("ImagePreviewActivity", "Received image URI: $imageUri, chatId: $chatId")
        Log.d("ImagePreviewActivity", "currentUserName: $currentUserName")


        // Convert the URI string to Uri and set it to selectedImageUri
        selectedImageUri = imageUri?.let { Uri.parse(it) }

        // Display the image in the ImageView
        selectedImageUri?.let {
            Glide.with(this).load(it).into(binding.fullScreenImageView)
        }

        binding.cancelButton.setOnClickListener {
            Log.d("ImagePreviewActivity", "Cancel button clicked")
            finish() // Close activity if canceled
        }
        binding.sendButton.setOnClickListener {
            Log.d("ImagePreviewActivity", "Send button clicked")
            uploadImage()
        }

    }
    // Inside ImagePreviewActivity
    private fun uploadImage() {
        val imageUri = selectedImageUri
        if (imageUri == null) {
            Log.e("ImagePreviewActivity", "No image selected. Cannot upload.")
            return
        }
        val contentResolver = contentResolver

        Log.d("ImagePreviewActivity", "Starting image upload for URI: $imageUri")

        val stream = contentResolver.openInputStream(imageUri)
        if (stream == null) {
            Log.e("ImagePreviewActivity", "Failed to open input stream for image URI: $imageUri")
            return
        }

        val requestFile = RequestBody.create("image/*".toMediaTypeOrNull(), stream.readBytes())
        val attachmentPart = MultipartBody.Part.createFormData("attachments", "image_${System.currentTimeMillis()}.jpg", requestFile)


        // Prepare other parameters
        val chatIdPart = RequestBody.create("text/plain".toMediaTypeOrNull(), chatId)
        val contentPart = RequestBody.create("text/plain".toMediaTypeOrNull(), "Image attachment")

        // Generate a temporary local message ID
        val localMessageId = UUID.randomUUID().toString()
        // Prepare other parameters
        val typePart = "image".toRequestBody("text/plain".toMediaTypeOrNull())
        val messagePart = "Image attachment".toRequestBody("text/plain".toMediaTypeOrNull())
        val isLocalPart = "true".toRequestBody("text/plain".toMediaTypeOrNull())
        val localMessageIdPart = localMessageId.toRequestBody("text/plain".toMediaTypeOrNull())
        val statusPart = "sending".toRequestBody("text/plain".toMediaTypeOrNull())
        val timestampPart = System.currentTimeMillis().toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val membersJson = Gson().toJson(members.map { it.username })
        val membersPart = membersJson.toRequestBody("application/json".toMediaTypeOrNull())
        val usernamePart = currentUserName.toRequestBody("text/plain".toMediaTypeOrNull())

        // Optional: replyToMsg (if you have this data)
        val replyToMsgPart = "".toRequestBody("text/plain".toMediaTypeOrNull()) // Empty if not used
        // Create a new ChatMessageEntity for the image
        val newMessage = ChatMessageEntity(
            sender = currentUserName,
            message = "Image attachment",
            isLocal = true,
            localMessageId = localMessageId,
            status = "sending",  // Message initially in "sending" state
            timestamp = System.currentTimeMillis().toString(),
            chatId = chatId,
            messageType = "photo",
            attachments = listOf(imageUri.toString()),  // Save the URI as an attachment
            members = members.map { it.username }  // Assuming members is a list of users
        )

        // Save the message with 'sending' status to the local database
        saveMessageToLocalDB(newMessage, chatId)

        // Call the API
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("ImagePreviewActivity", "Uploading image to server...")
                val response = apiService.uploadImage(
                    attachmentPart, chatIdPart, contentPart, typePart, messagePart, isLocalPart,
                    localMessageIdPart, statusPart, timestampPart, membersPart, replyToMsgPart, usernamePart
                )
                if (response.isSuccessful) {
                    Log.d("ImagePreviewActivity", "Image uploaded successfully.")
                    // Update local message status to "sent"
                    updateLocalMessageWithId(localMessageId, "sent")
                    finish() // Close the activity
                } else {
                    Log.e("ImagePreviewActivity", "Failed to upload image: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("ImagePreviewActivity", "Error uploading image: ${e.message}")
            }
        }
    }
    private fun saveMessageToLocalDB(message: ChatMessageEntity, currentChatId: String) {
        Log.d("ImagePreviewActivity", "Attempting to save message to local DB: $message")
        CoroutineScope(Dispatchers.IO).launch {
            Log.d("ImagePreviewActivity", "Coroutine started for saving message")
            val existingMessage = chatMessageDao.getMessageByLocalId(message.localMessageId)
            if (existingMessage == null) {
                chatMessageDao.insert(message)
                withContext(Dispatchers.Main) {
                    // Assuming you have a reference to your chat adapter
                    // chatAdapter.addMessage(message, currentChatId) // If needed
                    // scrollToBottom() // If needed
                }
            } else {
                Log.d("ImagePreviewActivity", "Message already exists. No need to re-insert.")
            }
        }
    }

    private fun updateLocalMessageWithId(localMessageId: String, newStatus: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                chatMessageDao.updateMessageStatus(localMessageId, newStatus)
                Log.d(
                    "ImagePreviewActivity",
                    "Message status updated to $newStatus with server ID: $localMessageId"
                )
            } catch (e: Exception) {
                Log.e("ImagePreviewActivity", "Failed to update message status: ${e.localizedMessage}")
            }
        }
    }
}




