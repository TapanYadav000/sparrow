package com.opensociety.sparrow.chats

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.opensociety.sparrow.OtherUserProfileActivity
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.databinding.ActivityChatBinding
import com.opensociety.sparrow.gamemessage.TruthAndDareRequest
import com.opensociety.sparrow.inboxdata.Member
import com.opensociety.sparrow.storage.AppDatabase
import com.opensociety.sparrow.storage.ChatMessageDao
import com.opensociety.sparrow.storage.ChatMessageEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.opensociety.sparrow.calls.CallActivity
import dagger.hilt.android.AndroidEntryPoint
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URISyntaxException
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var socket: Socket
    private lateinit var chatAdapter: ChatAdapter
    private val chatMessages =
        mutableListOf<ChatMessageEntity>() // This expects ChatItem, not ChatMessage
    private lateinit var chatHistoryResponse: ChatHistoryResponse // Ensure this is initialized properly
    private lateinit var chatId: String
    private var socketMessageId: String? = null
    private lateinit var members: List<Member>
    private lateinit var currentUserName: String
    private lateinit var otherMemberName: String
    private lateinit var numberPickerView: View
    private lateinit var truthDarePickerView: View
    private var isNumberPickerVisible = false
    private var isTruthDarePickerVisible = false
    private val sentQuestions = mutableListOf<String>()
    private var isUserScrolling = false
    private val IMAGE_PICK_CODE = 1000
    private val REQUEST_IMAGE_PREVIEW = 2000
    private var currentScrollPosition = 0
    private var scrollPosition: Int = 0
    private var isLoading = false
    private var currentPage = 1
    private lateinit var chatMessageDao: ChatMessageDao
    private val processedMessageIds = mutableSetOf<String>()
    private val existingMessageIds = mutableSetOf<String>()
    private val chatViewModel: ChatMessageViewModel by viewModels()
    private var currentChatId: String = ""
    private var isBlocked = false


    @Inject
    lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Retrieve currentUserName from intent
        currentUserName = intent.getStringExtra("currentUserName") ?: ""
        chatAdapter = ChatAdapter(
            mutableListOf(),
            currentUserName,
            onMessageLongPressed = { message ->
                // This will only show the delete button now, no confirmation dialog
                showDeleteConfirmationDialog(message)
            },
            showDeleteConfirmationDialog = { message -> showDeleteConfirmationDialog(message) },
            openImageFullScreen = { imageUri ->
                // Handle the full-screen image preview
                openFullScreenImage(imageUri)
            }
        ) // Initialize with an empty list of messages
// Check if binding is working
        if (binding.chatMessageInput == null) {
            Log.e("ChatActivity", "chatMessageInput is null!")
        } else {
            Log.d("ChatActivity", "chatMessageInput is initialized.")
        }
        binding.chatRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.chatRecyclerView.adapter = chatAdapter // Ensure this is the correct adapter
        binding.chatMessageInput.requestFocus()
        binding.chatSendButton.visibility = View.GONE
        binding.gameButton.visibility = View.VISIBLE
//        binding.imageGalleryButton.visibility = View.VISIBLE

        setupRecyclerView()
        // Initialize Truth Dare Picker View
        setupTruthDarePickerView()

        chatId = intent.getStringExtra("chatId") ?: ""
        val membersJson = intent.getStringExtra("members") ?: "[]"
        members = Gson().fromJson(membersJson, object : TypeToken<List<Member>>() {}.type)
        // Get the currentChatId from the intent
        currentChatId = intent.getStringExtra("chatId") ?: ""
        Log.d("ChatActivity", "Current Chat ID: $currentChatId")

        Log.d("ChatActivity", "Chat Id: $chatId")
        Log.d("ChatActivity", "Current user name: $currentUserName")
        Log.d("ChatActivity", "Memberlist user names: $members")

        // Initialize ChatDatabase
        val database = AppDatabase.getDatabase(applicationContext)
        chatMessageDao = database.chatMessageDao()

        // Load messages from local database
        loadMessagesFromLocalDB()

//        val imageGalleryButton: ImageButton = findViewById(R.id.image_gallery_button)

//        imageGalleryButton.setOnClickListener {
//            openGallery()
//        }

        // Check for savedInstanceState to restore scroll position
        if (savedInstanceState != null) {
            scrollPosition = savedInstanceState.getInt("scrollPosition", 0)
        }

        binding.chatUserName.text = intent.getStringExtra("name")
        Glide.with(this).load(intent.getStringExtra("userPhotoUrl"))
            .into(binding.chatUserProfileImage)

        // Extract otherMemberName from the Intent
        otherMemberName = intent.getStringExtra("othermembername") ?: ""

        Log.d("ChatActivity", "Other user name: $otherMemberName")

        if (otherMemberName.isEmpty()) {
            Log.e("ChatActivity", "otherMemberName is not provided.")
            return
        }
        /* binding.startCallButton.setOnClickListener {
             val intent = Intent(this@ChatActivity, CallActivity::class.java)

             // Pass the necessary data to CallActivity
             intent.putExtra("CALLER_ID", currentUserName) // Or any other caller ID
             intent.putExtra("RECEIVER_ID", otherMemberName) // Pass the receiver's name or ID
             intent.putExtra("IS_INCOMING_CALL", false) // Specify this is an outgoing call
             intent.putExtra("MEMBERS", Gson().toJson(members)) // Pass the members list

             startActivity(intent)
         }*/

        setupRecyclerView()
        // Check for savedInstanceState to restore scroll position
        if (savedInstanceState != null) {
            scrollPosition = savedInstanceState.getInt("scrollPosition", 0)
        }
        binding.chatMessageInput.addTextChangedListener(object : TextWatcher {
            init {
                Log.d("ChatActivity", "TextWatcher attached")
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                Log.d("ChatActivity", "Text is being changed: $s")
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                Log.d("ChatActivity", "Text changed: $s")
                if (s.isNullOrEmpty()) {
                    // If EditText is empty, show the game and gallery buttons, hide send button
                    binding.chatSendButton.visibility = View.GONE
                    binding.gameButton.visibility = View.VISIBLE
//                    binding.imageGalleryButton.visibility = View.VISIBLE
                } else {
                    // If user is typing, hide game and gallery buttons, show send button
                    binding.chatSendButton.visibility = View.VISIBLE
                    binding.gameButton.visibility = View.GONE
//                    binding.imageGalleryButton.visibility = View.GONE
                }
            }

            override fun afterTextChanged(s: Editable?) {
                Log.d("ChatActivity", "After text changed: $s")
            }
        })
        binding.chatSendButton.setOnClickListener {
            val messageText = binding.chatMessageInput.text.toString()
            if (messageText.isNotEmpty()) {
                sendMessage(messageText)
                binding.chatMessageInput.text.clear()
            }
        }

        // Restore scroll position after orientation change or pause
        if (!isUserScrolling) {
            val layoutManager = binding.chatRecyclerView.layoutManager as LinearLayoutManager
            layoutManager.scrollToPositionWithOffset(scrollPosition, 0)
        }

        // Set up click listeners for profile image and username
        binding.chatUserProfileImage.setOnClickListener {
            openOtherUserProfile()
        }

        binding.chatUserName.setOnClickListener {
            openOtherUserProfile()
        }

        binding.gameButton.setOnClickListener {
            toggleTruthDarePickerVisibility()
        }
        binding.moreButton.setOnClickListener {
            showBlockUnblockPopup(it)
        }
        binding.chatRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                isUserScrolling = newState != RecyclerView.SCROLL_STATE_IDLE
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                isUserScrolling = dy != 0
            }
        })


        try {
            initiateSocketConnection()
        } catch (e: URISyntaxException) {
            Log.e("ChatActivity", "URISyntaxException: ${e.message}")
        }

        // Handling keyboard visibility
        handleKeyboardVisibility()

        // Inflate and setup number picker view
//        setupTruthDarePickerView()

    }

    override fun onResume() {
        super.onResume()

        val layoutManager = binding.chatRecyclerView.layoutManager as? LinearLayoutManager
        if (layoutManager != null) {
            // Restore scroll position if the user was not scrolling
            if (!isUserScrolling) {
                layoutManager.scrollToPositionWithOffset(scrollPosition, 0)
            }
//            scrollPosition = layoutManager.findFirstVisibleItemPosition()
//            Log.d("ChatActivity", "onResume called. Scrolling to latest message.")
        } else {
            Log.e("ChatActivity", "LayoutManager is null.")
        }
    }

    private fun loadMessagesFromLocalDB() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Retrieve messages for the specific chatId
                val messages = chatMessageDao.getMessagesByChatId(chatId)
                Log.d(
                    "ChatActivity",
                    "Loaded ${messages.size} messages from local DB for ChatId=$chatId"
                )
                messages.forEach {
                    Log.d(
                        "ChatActivity",
                        "Message loaded: localMessageId=${it.localMessageId}, Message='${it.message}', Status=${it.status}, Sender=${it.sender}, Chat"
                    )
                }
                // Fetch messages with the status "delivered" and emit status update
                val deliveredMessages = chatMessageDao.getMessagesByStatus(chatId, "delivered")
                Log.d(
                    "ChatActivity",
                    "Emitting status update for ${deliveredMessages.size} delivered messages"
                )

                deliveredMessages.forEach { message ->
                    emitStatusUpdate(message.localMessageId, "seen")
                }

                // Update the UI on the main thread
                if (messages.isNotEmpty()) {
                    // Update the UI on the main thread
                    withContext(Dispatchers.Main) {
                        chatAdapter.updateMessages(messages, chatId)
                        Log.d(
                            "ChatActivity",
                            "ChatAdapter updated with ${messages.size} messages for chatId=$chatId"
                        )
                        scrollToBottom()
                    }
                } else {
                    Log.d("ChatActivity", "No messages found for chatId $chatId")
                }
            } catch (e: Exception) {
                Log.e("ChatActivity", "Error loading messages from local DB: ${e.localizedMessage}")
            }
        }
    }

    private fun setupRecyclerView() {
        chatAdapter =
            ChatAdapter(mutableListOf(), currentUserName,

                onMessageLongPressed = { message ->
                    // Show the confirmation dialog
                    showDeleteConfirmationDialog(message)
                },

                showDeleteConfirmationDialog = { message -> showDeleteConfirmationDialog(message) },
                openImageFullScreen = { imageUri ->
                    // Handle the full-screen image preview
                    openFullScreenImage(imageUri)
                })
        binding.chatRecyclerView.adapter = chatAdapter
        binding.chatRecyclerView.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
    }

    private fun scrollToBottom() {
        val layoutManager = binding.chatRecyclerView.layoutManager as? LinearLayoutManager
        val itemCount = chatAdapter.itemCount
        if (layoutManager != null && itemCount > 0) {
            layoutManager.scrollToPosition(itemCount - 1)
        }
    }

    private fun initiateSocketConnection() {
        val token = TokenManager.getToken()
        Log.d("ChatActivity", "Token obtained: $token")

        val opts = IO.Options().apply {
            auth = mapOf("token" to token)
        }

        try {
            socket =
                IO.socket("https://sparrow.theopensociety.in", opts)
            Log.d("ChatActivity", "Socket initialized successfully")
        } catch (e: URISyntaxException) {
            Log.e("ChatActivity", "URISyntaxException during socket initialization: ${e.message}")
            return
        }

        socket.apply {
            on(Socket.EVENT_CONNECT) {
                Log.d("ChatActivity", "Socket connected successfully")

                // Emit the "UNRECIEVED_MESSAGE" event without any data

                socket.emit("UNRECIEVED_MESSAGE")
                Log.d("ChatActivity", "Emitted UNRECIEVED_MESSAGE event")

            }.on("DELETE_MESSAGE") { args ->
                Log.d(
                    "ChatActivity",
                    "DELETE_MESSAGE event received with args: ${args.joinToString()}"
                )
                val data = args[0] as? JSONObject
                data?.let {
                    val chatId = it.getString("chatId")
                    val localMessageId = it.getString("localMessageId")
                    val user = it.getString("user")
                    Log.d(
                        "ChatActivity",
                        "Attempting to delete message with chatId: $chatId, localMessageId: $localMessageId by user: $user"
                    )

                    // Delete the message from the local database
                    deleteMessageFromDatabase(chatId, localMessageId)
                }
            }.on(Socket.EVENT_DISCONNECT) {
                Log.d("ChatActivity", "Socket disconnected")
            }.on(Socket.EVENT_CONNECT_ERROR) { args ->
                val error = args[0] as? Throwable
                Log.e("ChatActivity", "Socket connection error: ${error?.message}")
            }.on("NEW_MESSAGE") { args ->
                Log.d("ChatActivity", "NEW_MESSAGE event received")
                handleNewMessage(args[0] as? JSONObject, currentChatId)
            }.on("MESSAGE_STATUS") { args ->
                Log.d(
                    "ChatActivity",
                    "MESSAGE_STATUS event received with args: ${args.joinToString()}"
                )
                handleMessageStatus(args[0] as? JSONObject)
            }
                // Listening for UNRECIEVED_MESSAGE event
                .on("UNRECIEVED_MESSAGE") { args ->
                    Log.d(
                        "ChatActivity",
                        "UNRECIEVED_MESSAGE event received with args: ${args.joinToString()}"
                    )
                    handleUnreceivedMessage(args[0] as? JSONObject)
                }


            connect() // Initiating the socket connection

        } ?: run {
            Log.e("ChatActivity", "Socket is null, cannot connect.")
        }

        Log.d("ChatActivity", "Socket connection initiated")
    }

    private fun handleUnreceivedMessage(data: JSONObject?) {
        data?.let { jsonObject ->
            val messagesArray = jsonObject.optJSONArray("messages") // Get the messages array
            handleMessages(messagesArray) // Pass the array to another method for processing
        } ?: run {
            Log.e("ChatActivity", "Received null data in UNRECIEVED_MESSAGE event.")
        }
    }

    private fun handleMessages(dataArray: JSONArray?) {
        dataArray?.let { jsonArray ->
            for (i in 0 until jsonArray.length()) {
                val messageObject = jsonArray.optJSONObject(i)
                messageObject?.let { jsonMessage ->
                    // Extract the message details from the JSON object
                    val messageContent = jsonMessage.optString("content", "")
                    val socketMessageId = jsonMessage.optString("SocketMessageId", "")
                    val sender = jsonMessage.optString("sender", "Unknown")
                    val chatId = jsonMessage.optString("chatId", "")
                    val status = jsonMessage.optString("status", "")
                    val messageType = jsonMessage.optString("messageType", "")
                    val localMessageId = jsonMessage.optString("localMessageId", "")
                    val attachments = jsonMessage.optString("attachments", "")
                    val timestamp =
                        jsonMessage.optString("timestamp", System.currentTimeMillis().toString())
                    val replyToMsg = jsonMessage.optString("replyToMsg", "")

                    Log.d("ChatActivity", "Processing message: $messageContent")

                    // Save to local database
                    CoroutineScope(Dispatchers.IO).launch {
                        val existingMessage = chatMessageDao.getMessageByLocalId(localMessageId)
                            ?: chatMessageDao.getMessageBySocketId(socketMessageId)

                        if (existingMessage == null) {
                            // New message, insert into the local database
                            val newMessage = ChatMessageEntity(
                                sender = sender,
                                message = messageContent,
                                localMessageId = localMessageId,
                                SocketMessageId = socketMessageId,
                                timestamp = timestamp,
                                status = status,
                                reply = replyToMsg,
                                messageType = messageType,
                                chatId = chatId,
                                attachments = listOf(attachments)
                            )
                            saveMessageToLocalDB(newMessage, currentChatId)
                        } else {
                            // Message already exists, update status or content if needed
                            Log.d("ChatActivity", "Message already exists. Updating if necessary.")
                            updateMessageStatus(localMessageId, status)
                        }
                    }
                } ?: run {
                    Log.e("ChatActivity", "Invalid message object in UNRECIEVED_MESSAGE")
                }
            }
        } ?: run {
            Log.e("ChatActivity", "Received null data in UNRECIEVED_MESSAGE event.")
        }
    }

    private fun handleNewMessage(data: JSONObject?, currentChatId: String) {
        data?.let { jsonObject ->
            // Extract the "message" object
            val messageObject = jsonObject.optJSONObject("message") ?: run {
                Log.e("ChatActivity", "Message object is null.")
                return
            }
            // Extract the message content and sender
            val messageContent = messageObject.optString("content", "")
            val sender =
                messageObject.optJSONObject("sender")?.optString("username", "Unknown") ?: "Unknown"
            val socketMessageId = messageObject.optString("SocketMessageId", "")
            val localMessageId = messageObject.optString("localMessageId", "")
            val timestamp = messageObject.optString(
                "timestamp",
                System.currentTimeMillis().toString()
            )
            val attachment = messageObject.optString("attachments", "")
            val replyToMsg = messageObject.optString(" replyToMsg", "")
            val messageType = messageObject.optString("messageType", "")
            val chatId = messageObject.optString("chatId", "")

            Log.d("ChatActivity", "timestamp is $timestamp")
            Log.d("ChatActivity", "localMessageId is $localMessageId")
            Log.d("ChatActivity", "chatId is $chatId")

            // Check if message already exists in the local database by either localMessageId or socketMessageId
            CoroutineScope(Dispatchers.IO).launch {
                val existingMessage = chatMessageDao.getMessageByLocalId(localMessageId)
                    ?: chatMessageDao.getMessageBySocketId(socketMessageId)

                if (existingMessage == null) {
                    // New message, insert into the local database
                    val newMessage = ChatMessageEntity(
                        sender = sender,
                        message = messageContent,
                        localMessageId = localMessageId,
                        SocketMessageId = socketMessageId,
                        timestamp = timestamp,
                        status = "delivered",
                        reply = replyToMsg,
                        messageType = messageType,
                        chatId = chatId,
                        attachments = listOf(attachment)
                    )
                    saveMessageToLocalDB(newMessage, currentChatId)
                } else {
                    // Message already exists, update status or content if needed
                    Log.d("ChatActivity", "Message already exists. Updating if necessary.")
                    updateMessageStatus(localMessageId, "sent")
                }
            }

//            if (socketMessageId.isNotEmpty()) {
//                emitStatusUpdate(localMessageId, "seen")
//            }
        } ?: run {
            Log.e("ChatActivity", "Received null data in NEW_MESSAGE event.")
        }
    }

    private fun saveMessageToLocalDB(message: ChatMessageEntity, currentChatId: String) {
        Log.d("ChatActivity", "Attempting to save message to local DB: $message")
        CoroutineScope(Dispatchers.IO).launch {
            Log.d("ChatActivity", "Coroutine started for saving message")
            try {
                val existingMessage = chatMessageDao.getMessageByLocalId(message.localMessageId)
                Log.d("ChatActivity", "Result of getMessageByLocalId: $existingMessage")

                if (existingMessage == null) {
                    Log.d(
                        "ChatActivity",
                        "Message does not exist in the database. Proceeding to insert."
                    )
                    chatMessageDao.insert(message)
                    Log.d("ChatActivity", "Message inserted successfully: $message")

                    withContext(Dispatchers.Main) {
                        chatAdapter.addMessage(message, currentChatId)
                        scrollToBottom()
                    }
                } else {
                    Log.d(
                        "ChatActivity",
                        "Message already exists in the database with localMessageId: ${existingMessage.localMessageId}"
                    )
                    Log.d("ChatActivity", "Existing message details: $existingMessage")
                }
            } catch (e: Exception) {
                Log.e("ChatActivity", "Error while saving message to local DB: ${e.message}", e)
            }
        }
    }

    // Function to send a message
    private fun sendMessage(
        message: String,
        imageUri: String? = null,
        attachment: Any? = null,
        replyToMessage: String? = null
    ) {
        // Determine messageType based on input parameters
        val messageType = when {
            message.isNotBlank() -> "text"
            imageUri != null -> "photo"
            else -> {
                Log.w("ChatActivity", "No valid message content. Aborting sendMessage.")
                return
            }
        }

        if ((message.isBlank() && imageUri.isNullOrEmpty()) || chatId.isBlank() || members.isEmpty()) {
            Log.w("ChatActivity", "Invalid input. Aborting sendMessage.")
            return
        }

        val memberUsernames = members.map { it.username }
        Log.d("ChatActivity", "Message sent successfully with ID: $memberUsernames")

        // Generate a temporary local message ID
        val localMessageId = UUID.randomUUID().toString()

        val newMessage = ChatMessageEntity(
            sender = currentUserName,
            message = message,
            isLocal = true,
            localMessageId = localMessageId,
            status = "sending",  // Message initially in "sending" state
            timestamp = System.currentTimeMillis().toString(),
            chatId = chatId,
            reply = replyToMessage,
            messageType = messageType,
            attachments = listOfNotNull(imageUri),
            members = memberUsernames

        )
        // Save the message with 'sending' status
        saveMessageToLocalDB(newMessage, currentChatId)


        val messageData = JSONObject().apply {
            put("message", message)
            put("chatId", chatId)
            put("members", JSONArray(memberUsernames))
            put("attachments", imageUri ?: "")
            put("localMessageId", localMessageId)  // Use local message ID
            replyToMessage?.let { put("replyToMsg", it) }
            put("messageType", messageType)
            put("timestamp", System.currentTimeMillis().toString())  // Add timestamp
        }

        // Emit the new message
        Log.d("ChatActivity", "Emitting NEW_MESSAGE event with data: $messageData")
        socket.emit("NEW_MESSAGE", messageData).on("MESSAGE_SENT_ACK") { args ->
            val response = args[0] as? JSONObject
            response?.let {
                updateLocalMessageWithId(localMessageId, "sent")

            }
        }
    }

    // Function to handle receiving messages
    private fun receiveMessage(sender: String, message: String?, socketMessageId: String) {
        Log.d("ChatActivity", "Receiving message from $sender: $message")

        if (message != null) {
            Log.d("ChatActivity", "Message is not null. Proceeding to add to chatMessages list.")

            runOnUiThread {
                try {
                    // Check if the message with the given SocketMessageId already exists
                    if (existingMessageIds.contains(socketMessageId)) {
                        Log.w(
                            "ChatActivity",
                            "Duplicate message ID received: $socketMessageId. Ignoring this message."
                        )
                        return@runOnUiThread // Exit if the message ID already exists
                    }
                    // Log before adding the message
                    Log.d(
                        "ChatActivity",
                        "Before adding message. Current chatMessages size: ${chatMessages.size}"
                    )

                    // Create a new received message entity
                    val receivedMessage = ChatMessageEntity(
                        sender = sender,
                        message = message,
                        localMessageId = UUID.randomUUID()
                            .toString(), // or another mechanism for local IDs
                        SocketMessageId = socketMessageId,
                        timestamp = System.currentTimeMillis().toString(),
                        status = "delivered",
                        chatId = chatId,
                        attachments = emptyList(), // Adjust as needed
                        reply = null, // Adjust if you're handling replies
                        messageType = "text" // Adjust based on the actual message type
                    )
                    Log.d(
                        "ChatActivity",
                        "After adding message. chatMessages size: ${chatMessages.size}"
                    )
                    Log.d(
                        "ChatActivity",
                        "Added message: sender = $sender, message = $message, listIndex = ${chatMessages.size - 1}"
                    )

                    // Add message to local DB
                    saveMessageToLocalDB(receivedMessage, currentChatId)
                    // Add the message to the chat adapter's data
                    chatAdapter.updateMessages(mutableListOf(receivedMessage), chatId)
                    chatAdapter.notifyItemInserted(chatMessages.size - 1)
                    Log.d("ChatActivity", "Message added and adapter notified.")

                    // Scroll to the bottom
                    scrollToBottom()

                } catch (e: Exception) {
                    Log.e("ChatActivity", "Error adding received message: ${e.localizedMessage}")
                }
            }
        } else {
            Log.e("ChatActivity", "Received null message from $sender.")
        }
    }

    private fun updateLocalMessageWithId(localMessageId: String, newStatus: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                chatMessageDao.updateMessageStatus(localMessageId, newStatus)
                Log.d(
                    "ChatActivity",
                    "Message status updated to $newStatus with server ID: $localMessageId"
                )
            } catch (e: Exception) {
                Log.e("ChatActivity", "Failed to update message status: ${e.localizedMessage}")
            }
        }
    }

    private fun updateMessageStatusToSeen(
        localMessageId: String,
        serverMessageId: String,
        newStatus: String
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                chatMessageDao.updateMessageStatus(localMessageId, newStatus)
                Log.d(
                    "ChatActivity",
                    "Message status updated to $newStatus for localMessageId: $localMessageId"
                )
            } catch (e: Exception) {
                Log.e("ChatActivity", "Failed to update message status: ${e.localizedMessage}")
            }
        }
    }

    private fun emitStatusUpdate(localMessageId: String, status: String) {

        val statusUpdate = JSONObject().apply {
            put("status", status)
            put("localMessageId", localMessageId)  // Use SocketMessageId here put("chatId", chatId)
        }
        Log.d("ChatActivity", "Emitting MESSAGE_STATUS event: $statusUpdate")
        socket.emit("MESSAGE_STATUS", statusUpdate)
    }

    private fun handleMessageStatus(data: JSONObject?) {
        data?.let {
            val messageId = it.optString("messageId", "")
            val status = it.optString("status", "")
            val localMessageId = it.optString("localMessageId", "")

            Log.d(
                "ChatActivity",
                "Received MESSAGE_STATUS event: messageId=$messageId, status=$status"
            )

            if (status.isEmpty()) {
                Log.w(
                    "ChatActivity",
                    "MESSAGE_STATUS event received but 'status' is empty. Ignoring."
                )
            } else {
                runOnUiThread {
                    Log.d(
                        "ChatActivity",
                        "Handling status update for messageId=$messageId with status=$status"
                    )
                    // Handle status update
                    updateMessageStatus(localMessageId, status)
                    if (status == "seen") {
                        Log.d("ChatActivity", "Status is 'seen'. Attempting to emit new message.")
                        currentChatMessageState?.let { state ->
                            emitNewMessage(
                                "Message Content",
                                state.chatId,
                                state.members
                            ) // Pass actual message content
                        }
                    }
                }
            }
        } ?: Log.e(
            "ChatActivity",
            "MESSAGE_STATUS event received but data is null. Cannot process."
        )
    }

    private fun emitNewMessage(messageContent: String, chatId: String, members: List<String>) {
        val message = JSONObject().apply {
            put("messageId", socketMessageId)   // Use SocketMessageId here
            put("chatId", chatId)
            put("members", JSONArray(members))
            put("content", messageContent)
        }
        Log.d("ChatActivity", "Emitting NEW_MESSAGE event: $message")
        socket.emit("NEW_MESSAGE", message)

        // Store the current chat message state using the messageId
        currentChatMessageState = socketMessageId?.let { ChatMessageState(it, chatId, members) }
        Log.d(
            "ChatActivity",
            "Updated currentChatMessageState with new message: $currentChatMessageState"
        )
    }

    private fun listenForMessageStatusUpdates() {
        socket.on("MESSAGE_STATUS") { args ->
            if (args.isNotEmpty()) {
                try {
                    val statusUpdate = args[0] as JSONObject
                    val localMessageId = statusUpdate.getString("localMessageId")
                    val status = statusUpdate.getString("status")
                    Log.d(
                        "ChatActivity",
                        "Received MESSAGE_STATUS event: localMessageId=$localMessageId, status=$status"
                    )

                    // Update the message status in the database to "seen"
                    updateMessageStatus(localMessageId, status)

                } catch (e: Exception) {
                    Log.e(
                        "ChatActivity",
                        "Error processing MESSAGE_STATUS event: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    private fun updateMessageStatus(localMessageId: String, status: String) {
        Log.d(
            "ChatActivity",
            "Updating message status: localMessageId=$localMessageId, status=$status"
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Update message status in the database
                chatMessageDao.updateMessageStatus(localMessageId, status)
                Log.d(
                    "ChatActivity",
                    "Message status updated to $status for localMessageId=$localMessageId"
                )
                loadMessagesFromLocalDB()
                // After updating the database, update the UI on the main thread

            } catch (e: Exception) {
                Log.e("ChatActivity", "Failed to update message status: ${e.localizedMessage}")
            }
        }
    }


    /*
        private fun setupNumberPickerView() {
            numberPickerView = LayoutInflater.from(this).inflate(R.layout.game_box, binding.root, false)
            numberPickerView.visibility = View.GONE
            binding.root.addView(numberPickerView)

            setupNumberPickerListeners()
        }
    */

    private fun setupTruthDarePickerListeners() {
        val truthButton = truthDarePickerView.findViewById<Button>(R.id.truth_button)
        val dareButton = truthDarePickerView.findViewById<Button>(R.id.dare_button)

        truthButton?.setOnClickListener {
            fetchTruthOrDare("t1") // Call the API for Truth
        }

        dareButton?.setOnClickListener {
            fetchTruthOrDare("d1") // Call the API for Dare
        }
    }

    /*  private fun showTruthDarePicker() {
          truthdarePickerView.visibility = View.VISIBLE
          isTruthDareVisibile = true

          // Set listeners for Truth and Dare buttons dynamically
          setTruthDareListeners(truthdarePickerView)
      }*/
    /*    private fun setupNumberPickerListeners() {
            numberPickerView.findViewById<TextView>(R.id.number_one).setOnClickListener {
                onNumberSelected(1)
            }
            numberPickerView.findViewById<TextView>(R.id.number_two).setOnClickListener {
                onNumberSelected(2)
            }
            numberPickerView.findViewById<TextView>(R.id.number_three).setOnClickListener {
                onNumberSelected(3)
            }
            numberPickerView.findViewById<TextView>(R.id.number_four).setOnClickListener {
                onNumberSelected(4)
            }
            numberPickerView.findViewById<TextView>(R.id.number_five).setOnClickListener {
                onNumberSelected(5)
            }
            numberPickerView.findViewById<TextView>(R.id.number_six).setOnClickListener {
                onNumberSelected(6)
            }
        }*/

    /*
        private fun onNumberSelected(number: Int) {
            val type = when (number) {
                1 -> "Funny"
                2 -> "Deep"
                3 -> "Raw"
                4 -> "Wild"
                5 -> "Fierce"
                6 -> "Insane"
                else -> "Funny"
            }

            fetchTruthOrDare(type)
        }
    */

    /*  private fun toggleNumberPickerVisibility() {
          if (isNumberPickerVisible) {
              // Only hide the number picker if the game box is not visible
              if (numberPickerView.findViewById<View>(R.id.game_box).visibility == View.GONE) {
                  hideNumberPicker()
              }
          } else {
              showNumberPicker()
          }
      }*/

    private fun toggleTruthDarePickerVisibility() {
        if (isTruthDarePickerVisible) {
            // Only hide the picker if the game box is not visible
            if (truthDarePickerView.findViewById<View>(R.id.game_box).visibility == View.GONE) {
                hideTruthDarePicker()
            }
        } else {
            showTruthDarePicker()
        }
    }

    /* private fun showNumberPicker() {
         (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
             .hideSoftInputFromWindow(binding.chatMessageInput.windowToken, 0)
         numberPickerView.visibility = View.VISIBLE
         isNumberPickerVisible = true
     }

     private fun hideNumberPicker() {
         numberPickerView.visibility = View.GONE
         isNumberPickerVisible = false
     }*/
    private fun showTruthDarePicker() {
        // Hide the keyboard when showing the picker
        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(binding.chatMessageInput.windowToken, 0)

        truthDarePickerView.visibility = View.VISIBLE
        isTruthDarePickerVisible = true

        // Set up listeners for Truth and Dare buttons
        setupTruthDarePickerListeners()
    }

    private fun hideTruthDarePicker() {
        truthDarePickerView.visibility = View.GONE
        isTruthDarePickerVisible = false
    }

    private fun setupTruthDarePickerView() {
        // Inflate the Truth and Dare picker layout
        truthDarePickerView =
            LayoutInflater.from(this).inflate(R.layout.game_box, binding.root, false)
        truthDarePickerView.visibility = View.GONE // Initially hidden

        // Add it to the root view
        binding.root.addView(truthDarePickerView)
    }

    private fun fetchTruthOrDare(type: String) {
        lifecycleScope.launch {
            try {
                // Create the request object with the list of sent questions
                val request = TruthAndDareRequest(type)
                val response = apiService.getTruthOrDare(request)
                if (response.isSuccessful) {
                    val truthOrDareData = response.body()
                    truthOrDareData?.let {
                        val content = it.data.content ?: "No content available"
                        // Add the fetched question to the list of sent questions
                        sentQuestions.add(content)
                        displayGameContent(content)
                    }
                } else {
//                    displayGameContent("Error: ${response.message()}")

                    Log.d("ChatActivity", "Error: ${response.message()}")
                }
            } catch (e: Exception) {
//                displayGameContent("Failed to fetch content: ${e.message}")
                Log.d("ChatActivity", "Failed to fetch content: ${e.message}")
            }
        }
    }

    private fun handleKeyboardVisibility() {
        val rootView = binding.root
        rootView.viewTreeObserver.addOnGlobalLayoutListener {
            val rect = Rect()
            rootView.getWindowVisibleDisplayFrame(rect)
            val screenHeight = rootView.height
            val keypadHeight = screenHeight - rect.bottom

            if (keypadHeight > screenHeight * 0.15) {
//                Log.d("ChatActivity", "Keyboard is visible.")
                if (!isUserScrolling) {
                    binding.chatRecyclerView.post {
                        binding.chatRecyclerView.scrollToPosition(chatMessages.size - 1)
                    }
                }
            }
        }
    }

    private fun openOtherUserProfile() {
        val userName = intent.getStringExtra("userName") ?: ""
        val intent = Intent(this, OtherUserProfileActivity::class.java)
        Log.d("ChatActivity", "Opening OtherUserProfileActivity with username: $userName")
        intent.putExtra("username", userName)
        startActivity(intent)
    }


    private fun openGallery() {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, IMAGE_PICK_CODE)
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == IMAGE_PICK_CODE && resultCode == Activity.RESULT_OK) {
            data?.data?.let { imageUri ->
                // Pass the selected image URI and chatId to ImagePreviewActivity
                val membersJson = Gson().toJson(members)
                val intent = Intent(this, ImagePreviewActivity::class.java).apply {
                    putExtra(
                        "imageUri",
                        imageUri.toString()
                    )  // Pass imageUri to ImagePreviewActivity
                    putExtra("chatId", chatId)  // Pass chatId here
                    putExtra("currentUserName", currentUserName)
                    putExtra("members", membersJson)
                }
                startActivityForResult(intent, REQUEST_IMAGE_PREVIEW)  // Launch preview screen
            }
        } else if (requestCode == REQUEST_IMAGE_PREVIEW && resultCode == Activity.RESULT_OK) {
            // Handle the image URI sent back from ImagePreviewActivity
            val imageUri = data?.getStringExtra("imageUri")
            val chatId = data?.getStringExtra("chatId") ?: return

            // Call the sendMessage function with the imageUri
            if (imageUri != null) {
                sendMessage("", imageUri)  // Pass empty message and imageUri
            } else {
                Log.e("ChatActivity", "No image URI returned from ImagePreviewActivity")
            }
        }
    }


    private fun displayGameContent(content: String) {
        val gameBox: TextView = truthDarePickerView.findViewById(R.id.game_box)
        gameBox.text = content
        // Set the content to the chat input field instead of sending it directly
        binding.chatMessageInput.setText(content)
    }

    private fun showDeleteConfirmationDialog(message: ChatMessageEntity) {
        // Inflate the custom layout
        val dialogView = layoutInflater.inflate(R.layout.dialog_confirmation, null)

        // Create the AlertDialog
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        // Get references to the buttons
        val buttonYes = dialogView.findViewById<TextView>(R.id.button_yes)
        val buttonNo = dialogView.findViewById<TextView>(R.id.button_no)

        // Log the message details for debugging
        Log.d(
            "ChatActivity",
            "Showing delete confirmation dialog for message ID: ${message.localMessageId}"
        )

        // Set the click listener for the "Yes" button
        buttonYes.setOnClickListener {
            Log.d(
                "ChatActivity",
                "User confirmed deletion for message ID: ${message.localMessageId}"
            )
            deleteMessage(message) // Call your de // lete message function
            dialog.dismiss() // Dismiss the dialog
        }

        // Set the click listener for the "No" button
        buttonNo.setOnClickListener {
            Log.d(
                "ChatActivity",
                "User canceled deletion for message ID: ${message.localMessageId}"
            )
            dialog.dismiss() // Dismiss the dialog
        }

        dialog.show() // Show the dialog
    }

    private fun deleteMessage(message: ChatMessageEntity) {
        Log.d("ChatActivity", "Starting deletion for message ID: ${message.localMessageId}")

        CoroutineScope(Dispatchers.IO).launch {
            // Assuming you have a method in your DAO to delete by ID
            chatMessageDao.deleteMessageById(message.localMessageId)
            Log.d("ChatActivity", "Message deleted from database: ${message.localMessageId}")
            withContext(Dispatchers.Main) {
                loadMessagesFromLocalDB()
                Log.d("ChatActivity", "Messages reloaded from local DB after deletion.")
                // Remove the message from the adapter's list and notify changes
                chatMessages.remove(message)
                chatAdapter.notifyDataSetChanged()
                Log.d("ChatActivity", "Message removed from adapter's list and UI updated.")
                // Emit DELETE_MESSAGE event to the socket
                val deleteMessageData = JSONObject().apply {
                    put("chatId", chatId)
                    put("localMessageId", message.localMessageId)
                    put("user", currentUserName)
                }

                socket?.emit("DELETE_MESSAGE", deleteMessageData)
                Log.d("ChatActivity", "Emitted DELETE_MESSAGE event with data: $deleteMessageData")
            }
        }
    }

    private fun deleteMessageFromDatabase(chatId: String, localMessageId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val message = chatMessageDao.getMessageByLocalId(localMessageId)

            if (message != null && message.chatId == chatId) {
                // If message is found and chatId matches, delete it
                chatMessageDao.deleteMessageById(localMessageId)
                Log.d(
                    "ChatActivity",
                    "Message with ID: $localMessageId and chatId: $chatId deleted from local DB"
                )

                withContext(Dispatchers.Main) {
                    loadMessagesFromLocalDB()
                    chatMessages.remove(message)
                    chatAdapter.notifyDataSetChanged()
                    Log.d("ChatActivity", "UI updated after message deletion.")
                }
            } else {
                Log.d(
                    "ChatActivity",
                    "No message found with chatId: $chatId and localMessageId: $localMessageId"
                )
            }
        }
    }

    private fun handleReportMessage(messageId: String, messageContent: String) {
        val intent = Intent(this, ReportMessageActivity::class.java).apply {
            putExtra("MESSAGE_ID", messageId)
            putExtra("MESSAGE_CONTENT", messageContent)
        }
        startActivity(intent)
    }

    fun openFullScreenImage(imageUri: Uri) {
        val intent = Intent(this, ChatFullImageActivity::class.java).apply {
            putExtra("imageUri", imageUri.toString())
        }
        startActivityForResult(intent, REQUEST_IMAGE_PREVIEW)
    }

    // Helper function to notify the adapter with a delay
    private fun notifyChatAdapterWithDelay() {
        // Optionally remove or reduce delay based on your needs.
        chatAdapter.notifyItemInserted(chatMessages.size - 1)
        Log.d("ChatActivity", "Adapter notified without delay.")
    }

    private fun showBlockUnblockPopup(view: View) {

        val popup = PopupMenu(this, view)
        // Inflate the menu into the popup's menu
        popup.menuInflater.inflate(R.menu.block_unblock_menu, popup.menu)

        // Set menu item based on whether the user is blocked or not
        val blockUnblockItem = popup.menu.findItem(R.id.action_block_unblock)
        blockUnblockItem.title = if (isBlocked) "Unblock" else "Block"

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_block_unblock -> {
                    if (isBlocked) {
                        unblockUser()
                    } else {
                        blockUser()
                    }
                    true
                }

                else -> false
            }
        }
        popup.show()
    }

    private fun blockUser() {
        Log.d("ChatActivity", "Attempting to block user")

        // Create a coroutine to handle the API call
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Call the blockUser API
                val response = apiService.blockUser(BlockUserRequest(otherMemberName))

                if (response.isSuccessful) {
                    val blockUserResponse = response.body()
                    // Handle success response
                    if (blockUserResponse != null) {
                        Log.d(
                            "ChatActivity",
                            "User blocked successfully: ${blockUserResponse.message}"
                        )
                        isBlocked = true // Update the blocked status only after success
                        // Optionally, save the new block status to persistent storage
                        saveBlockStatus(isBlocked)

                        withContext(Dispatchers.Main) {
                            // Update UI if necessary
                        }

                        // Optionally, update the UI or notify the user
                        withContext(Dispatchers.Main) {
                            // Update UI if necessary
                        }
                    }
                } else {
                    // Handle error response
                    Log.e(
                        "ChatActivity",
                        "Failed to block user: ${response.code()} - ${
                            response.errorBody()?.string()
                        }"
                    )
                }
            } catch (e: Exception) {
                Log.e("ChatActivity", "Error while blocking user: ${e.localizedMessage}")
            }
        }
    }


    private fun unblockUser() {
        Log.d("ChatActivity", "Attempting to unblock user")
        isBlocked = false
        // Create a coroutine to handle the API call
        /* CoroutineScope(Dispatchers.IO).launch {
             try {
                 // Call the unblockUser API
                 val response = apiService.unblockUser(UnblockUserRequest(otherMemberName))

                 if (response.isSuccessful) {
                     val unblockUserResponse = response.body()
                     // Handle success response
                     if (unblockUserResponse != null) {
                         Log.d("ChatActivity", "User unblocked successfully: ${unblockUserResponse.message}")
                         isBlocked = false // Update the blocked status only after success
                          saveBlockStatus(isBlocked)
                         // Optionally, update the UI or notify the user
                         withContext(Dispatchers.Main) {
                             // Update UI if necessary
                         }
                     }
                 } else {
                     // Handle error response
                     Log.e("ChatActivity", "Failed to unblock user: ${response.code()} - ${response.errorBody()?.string()}")
                 }
             } catch (e: Exception) {
                 Log.e("ChatActivity", "Error while unblocking user: ${e.localizedMessage}")
             }
         }*/
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == IMAGE_PICK_CODE && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openGallery()
        }
    }

    // Optionally override onPause to ensure position is saved even when the activity is paused
    override fun onPause() {
        super.onPause()
        val layoutManager = binding.chatRecyclerView.layoutManager
        if (layoutManager is LinearLayoutManager) {
            scrollPosition = layoutManager.findFirstVisibleItemPosition()
        } else {
            // Handle the case where layoutManager is not a LinearLayoutManager or is null
            Log.e("ChatActivity", "LayoutManager is null or not a LinearLayoutManager")
        }
    }

    override fun onStop() {
        super.onStop()
        Log.d("ChatActivity", "onStop called. Disconnecting socket.")
        socket.disconnect()
        currentScrollPosition =
            (binding.chatRecyclerView.layoutManager as? LinearLayoutManager)?.findFirstVisibleItemPosition()
                ?: 0
        Log.d("ChatActivity", "onStop called. Saving scroll position: $currentScrollPosition")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val layoutManager = binding.chatRecyclerView.layoutManager as? LinearLayoutManager
        // Save the current scroll position
        scrollPosition = layoutManager?.findFirstVisibleItemPosition() ?: RecyclerView.NO_POSITION
        outState.putInt("scrollPosition", scrollPosition)
    }

    private fun onSomeEvent() {
        socketMessageId?.let {
            emitStatusUpdate(it, "delivered")  // Pass both SocketMessageId and status
        } ?: Log.e("ChatActivity", "No SocketMessageId available for status update.")
    }

    //    private fun updateLocalMessageStatus(localMessage: ChatMessage, serverMessageId: String, status: String) {
//        Log.d("ChatActivity", "Attempting to update local message status for localMessageId: ${localMessage.localMessageId}, serverMessageId: $serverMessageId, status: $status")
//        CoroutineScope(Dispatchers.IO).launch {
//            try {
//                chatMessageDao.updateMessageStatus(localMessage.localMessageId, serverMessageId, status)
//                Log.d("ChatActivity", "Message status successfully updated in local DB.")
//            } catch (e: Exception) {
//                Log.e("ChatActivity", "Error updating message status in local DB: ${e.localizedMessage}")
//            }
//        }
//    }
    override fun onDestroy() {
        super.onDestroy()
        socket.disconnect()
    }

    override fun onStart() {
        super.onStart()
        Log.d("ChatActivity", "onStart called. Reconnecting socket.")
        initiateSocketConnection()  // Reconnect socket when app returns to foreground
    }

    private fun saveBlockStatus(isBlocked: Boolean) {
        // Replace with actual implementation to save the status
        val sharedPreferences = getSharedPreferences("app_preferences", MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putBoolean("isBlocked_$otherMemberName", isBlocked)
            apply()
        }
    }

    // Function to retrieve the block status from persistent storage
    private fun loadBlockStatus() {
        val sharedPreferences = getSharedPreferences("app_preferences", MODE_PRIVATE)
        isBlocked = sharedPreferences.getBoolean("isBlocked_$otherMemberName", false)
    }

    companion object {
        private var currentChatMessageState: ChatMessageState? = null
    }
}

