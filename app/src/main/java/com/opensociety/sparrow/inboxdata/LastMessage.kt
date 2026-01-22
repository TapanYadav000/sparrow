package com.opensociety.sparrow.inboxdata

data class LastMessage(
    val id: String,
    val attachment: List<Any>,  // Assuming attachments could be any type
    val chatId: String,
    val sender: String,
    val receiver: String,
    val content: MessageContent,
    val timestamp: com.opensociety.sparrow.inboxdata.Timestamp
)

