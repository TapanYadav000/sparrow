package com.opensociety.sparrow.chats

import com.opensociety.sparrow.storage.ChatMessageEntity

sealed class ChatItem {
    data class ServerMessage(val message: ChatMessageEntity) : ChatItem()
    data class ReceiverMessage(val message: ChatMessageDetails) : ChatItem()
}