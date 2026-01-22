package com.opensociety.sparrow.chats

import com.opensociety.sparrow.storage.ChatMessageDao
import com.opensociety.sparrow.storage.ChatMessageEntity
import javax.inject.Inject

class ChatMessageRepository @Inject constructor(private val chatMessageDao: ChatMessageDao) {

    // Insert a new message into the database
    suspend fun insertMessage(chatMessage: ChatMessageEntity) {
        chatMessageDao.insert(chatMessage)
    }

    // Update the status of a message
    suspend fun updateMessageStatus(localMessageId: String, serverMessageId: String?, status: String) {
        if (serverMessageId != null) {
            chatMessageDao.updateMessageStatus(localMessageId,  status)
        }
    }

    // Get all messages from the local database
    suspend fun getMessages(): List<ChatMessageEntity> {
        return chatMessageDao.getAllMessages()
    }
}
