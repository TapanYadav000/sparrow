package com.opensociety.sparrow.storage

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "chat_messages")
@TypeConverters(Converters::class)
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String,
    val message: String,
    val isLocal: Boolean = false,
    var status: String = "sending",  // e.g., sending, sent, delivered, read
    val localMessageId: String = "",
    val SocketMessageId: String? = null,
    val timestamp: String = System.currentTimeMillis().toString(), // Add timestamp as Long
    val reply: String? = null, // Optional field for reply message
    val messageType: String = "text", // Type of message (text, image, audio, video)
    val chatId: String, // Unique identifier for the chat
    val attachments: List<String> = emptyList(), // List of attachment URLs
    val members: List<String> = emptyList() // List of usernames in the chat
)
