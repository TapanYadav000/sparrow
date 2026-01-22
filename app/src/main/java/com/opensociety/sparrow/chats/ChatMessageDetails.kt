package com.opensociety.sparrow.chats

import com.opensociety.sparrow.Models.Timestamp

data class ChatMessageDetails(
    val attachment: List<Any>,
    val chatId: String,
    val sender: String,
    val SocketMessageId: String,
    val content: String,
    val timestamp: Timestamp
)
