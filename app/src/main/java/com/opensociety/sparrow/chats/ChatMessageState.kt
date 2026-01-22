package com.opensociety.sparrow.chats

data class ChatMessageState(
    val messageId: String,
    val chatId: String,
    val members: List<String>
)
