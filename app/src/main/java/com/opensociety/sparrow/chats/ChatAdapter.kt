package com.opensociety.sparrow.chats

import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.ItemChatImageBinding
import com.opensociety.sparrow.databinding.ItemChatMessageBinding
import com.opensociety.sparrow.databinding.ItemDateHeaderBinding
import com.opensociety.sparrow.storage.ChatMessageEntity
import java.text.SimpleDateFormat
import java.util.*

class ChatAdapter(
    private var chatMessages: MutableList<ChatMessageEntity> = mutableListOf(),
    private val currentUserName: String, // Current user to distinguish sent/received
    private val onMessageLongPressed: (ChatMessageEntity) -> Unit,
    private val showDeleteConfirmationDialog: (ChatMessageEntity) -> Unit,
    private val openImageFullScreen: (Uri) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    // ViewHolder for the Chat Message
    inner class ChatMessageViewHolder(val binding: ItemChatMessageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatMessageEntity, isSent: Boolean) {
            with(binding) {
                // Set visibility based on message type
                messageText.visibility = if (message.messageType == "text") View.VISIBLE else View.GONE
                messageImage.visibility = if (message.messageType == "photo") View.VISIBLE else View.GONE

                // Set a long click listener for the message
                itemView.setOnLongClickListener {
                    if (isSent) {
                        onMessageLongPressed(message) // Trigger the callback
//                        binding.deleteButton.visibility = View.VISIBLE
                    }
                    true
                }
//                // Set up the delete button click listener
//                binding.deleteButton.setOnClickListener {
//                    showDeleteConfirmationDialog(message)
//                    binding.deleteButton.visibility = View.GONE // Hide the button after clicking
//                }
                // Handle message content
                when (message.messageType) {
                    "text" -> {
                        messageText.text = message.message
                    }
                    "photo" -> {
                        message.attachments.firstOrNull()?.let { uri ->
                            Glide.with(itemView.context)
                                .load(Uri.parse(uri))
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .placeholder(R.drawable.placeholder_image) // Optional placeholder
                                .error(R.drawable.error) // Optional error image
                                .into(messageImage)
                        }
                    }
                }

                // Convert timestamp from String to Long and format it
                val timestampLong = message.timestamp.toLongOrNull() ?: System.currentTimeMillis()
                messageTime.text =
                    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestampLong))

                // Set message status only if the sender is the current user
                messageStatus.visibility = if (isSent) {
                    messageStatus.text = message.status
                    View.VISIBLE
                } else {
                    View.GONE
                }

                // Adjust constraints based on whether it's a sent or received message
                adjustMessageAlignment(isSent)
            }
        }

        private fun adjustMessageAlignment(isSent: Boolean) {
            val paramsText = binding.messageText.layoutParams as ConstraintLayout.LayoutParams
            val paramsImage = binding.messageImage.layoutParams as ConstraintLayout.LayoutParams
            val paramsTime = binding.messageTime.layoutParams as ConstraintLayout.LayoutParams

            if (isSent) {
                // Sent Message (align to the right)
                binding.messageText.background =
                    ContextCompat.getDrawable(itemView.context, R.drawable.bg_sent_message)

                paramsText.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                paramsText.startToStart = ConstraintLayout.LayoutParams.UNSET
                paramsImage.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                paramsImage.startToStart = ConstraintLayout.LayoutParams.UNSET
                paramsTime.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                paramsTime.startToStart = ConstraintLayout.LayoutParams.UNSET
                binding.messageTime.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_END)

            } else {
                // Received Message (align to the left)
                binding.messageText.background =
                    ContextCompat.getDrawable(itemView.context, R.drawable.bg_received_message)

                paramsText.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                paramsText.endToEnd = ConstraintLayout.LayoutParams.UNSET
                paramsImage.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                paramsImage.endToEnd = ConstraintLayout.LayoutParams.UNSET
                paramsTime.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                paramsTime.endToEnd = ConstraintLayout.LayoutParams.UNSET
                binding.messageTime.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START)
            }

            // Apply modified constraints
            binding.messageText.layoutParams = paramsText
            binding.messageImage.layoutParams = paramsImage
            binding.messageTime.layoutParams = paramsTime
        }
    }

    // ViewHolder for Image Messages
    inner class ChatImageViewHolder(val binding: ItemChatImageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatMessageEntity, isSent: Boolean) {
            with(binding) {


                val imageUri = message.attachments.firstOrNull()?.let { Uri.parse(it) }
                Log.d("ChatAdapter", "Image URI: ${message.attachments.firstOrNull()}")

                Log.d("ChatAdapter", "Binding image message with URI: ${message.attachments.firstOrNull()}")

                if (imageUri != null) {
                    Glide.with(itemView.context)
                        .load(imageUri)
                        .error(R.drawable.error) // Optional error image
                        .into(binding.messageImage)
                } else {
                    messageImage.setImageResource(R.drawable.placeholder_image)
                }
                // Set up a click listener for full screen image
                messageImage.setOnClickListener {
                    imageUri?.let { uri -> openImageFullScreen(uri) }
                }

                itemView.setOnLongClickListener {
                    if (isSent) {
                        onMessageLongPressed(message) // Trigger the callback
                    }
                    true
                }
                // Convert timestamp from String to Long and format it
                val timestampLong = message.timestamp.toLongOrNull() ?: System.currentTimeMillis()
                messageTime.text =
                    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestampLong))

                // Adjust alignment for image message
                adjustImageAlignment(isSent)
            }
        }

        private fun adjustImageAlignment(isSent: Boolean) {
            val paramsImage = binding.messageImage.layoutParams as ConstraintLayout.LayoutParams
            val paramsTime = binding.messageTime.layoutParams as ConstraintLayout.LayoutParams

            if (isSent) {
                // Sent Message (align to the right)
                paramsImage.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                paramsImage.startToStart = ConstraintLayout.LayoutParams.UNSET
                paramsTime.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                paramsTime.startToStart = ConstraintLayout.LayoutParams.UNSET
                binding.messageTime.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_END)

            } else {
                // Received Message (align to the left)
                paramsImage.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                paramsImage.endToEnd = ConstraintLayout.LayoutParams.UNSET
                paramsTime.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                paramsTime.endToEnd = ConstraintLayout.LayoutParams.UNSET
                binding.messageTime.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START)
            }

            // Apply modified constraints
            binding.messageImage.layoutParams = paramsImage
            binding.messageTime.layoutParams = paramsTime
        }
    }

    // ViewHolder for the Date Header
    inner class DateHeaderViewHolder(val binding: ItemDateHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(dateText: String) {
            binding.dateText.text = dateText
        }
    }

    override fun getItemViewType(position: Int): Int {
        val message = chatMessages[position]

        return when {
            shouldShowDateHeader(position) -> VIEW_TYPE_DATE_HEADER
            message.messageType == "text" -> VIEW_TYPE_MESSAGE
            message.messageType == "photo" -> VIEW_TYPE_IMAGE
            else -> VIEW_TYPE_MESSAGE  // Default case
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_MESSAGE -> {
                val binding = ItemChatMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                ChatMessageViewHolder(binding)
            }
            VIEW_TYPE_DATE_HEADER -> {
                val binding = ItemDateHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                DateHeaderViewHolder(binding)
            }
            VIEW_TYPE_IMAGE -> {
                val binding = ItemChatImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                ChatImageViewHolder(binding)
            }
            else -> {
                throw IllegalArgumentException("Invalid view type")
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ChatMessageViewHolder) {
            val message = chatMessages[position]
            val isSent = message.sender == currentUserName
            holder.bind(message, isSent)
        } else if (holder is ChatImageViewHolder) {
            val message = chatMessages[position]
            val isSent = message.sender == currentUserName
            holder.bind(message, isSent)
        } else if (holder is DateHeaderViewHolder) {
            val message = chatMessages[position]
            val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(message.timestamp.toLong()))
            holder.bind(date)
        }
    }

    override fun getItemCount(): Int {
        return chatMessages.size
    }

    // Helper function to determine if we should show a date header
    private fun shouldShowDateHeader(position: Int): Boolean {
        if (position == 0) return true // Always show a date header for the first message

        val currentMessage = chatMessages[position]
        val previousMessage = chatMessages[position - 1]

        val currentDate = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
            .format(Date(currentMessage.timestamp.toLong()))
        val previousDate = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
            .format(Date(previousMessage.timestamp.toLong()))

        return currentDate != previousDate // Show date header if the date changes
    }

    // Update messages based on chatId
    fun updateMessages(newMessages: List<ChatMessageEntity>, chatId: String) {
        chatMessages.clear()
        // Filter messages that belong to the given chatId
        val filteredMessages = newMessages.filter { it.chatId == chatId }

        Log.d("ChatAdapter", "Filtered messages for chatId $chatId: $filteredMessages")

        if (filteredMessages.isNotEmpty()) {
            chatMessages.addAll(filteredMessages)
            Log.d("ChatAdapter", "Messages to display: $chatMessages")
            notifyDataSetChanged()  // Refresh RecyclerView
            Log.d("ChatAdapter", "Messages updated: ${chatMessages.size} items for chatId $chatId")
        } else {
            Log.d("ChatAdapter", "No messages found for chatId $chatId")
        }
    }

    fun addMessage(message: ChatMessageEntity, currentChatId: String) {
        if (message.chatId == currentChatId) {
            chatMessages.add(message)
            notifyItemInserted(chatMessages.size - 1)
        }
    }
    companion object {
        private const val VIEW_TYPE_MESSAGE = 1
        private const val VIEW_TYPE_DATE_HEADER = 2
        private const val VIEW_TYPE_IMAGE = 3
    }
}







