package com.opensociety.sparrow.chats

data class ChatHistoryResponse(
    val status: String,
    val message: String,
    val data: List<ChatMessageData>
)
