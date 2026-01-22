package com.opensociety.sparrow.chats

data class ReportMessageRequest(
    val messageId: String,
    val reason: String
)
