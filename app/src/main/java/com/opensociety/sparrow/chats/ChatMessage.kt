package com.opensociety.sparrow.chats

data class ChatMessage(
    val sender: String,
    val message: String,
    val localMessageId: String? = null,
    val SocketMessageId: String? = null,
    val status: String? = null,
    val isLocal: Boolean = false,
    val chatId: String
)
