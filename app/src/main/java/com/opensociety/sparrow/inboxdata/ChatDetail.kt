package com.opensociety.sparrow.inboxdata

data class ChatDetail(
    val members: List<Member>,
    val name: String,
    val timestamp: com.opensociety.sparrow.inboxdata.Timestamp,
    val lastMessage: LastMessage? = null  // Optional, since lastMessage may not be present
)
{
    val lastMessageTimestamp: Long
        get() = lastMessage?.timestamp?._seconds ?: 0 // Set a default value if lastMessage is null
}