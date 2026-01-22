package com.opensociety.sparrow.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ChatMessageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chatMessage: ChatMessageEntity)

    @Query(
        """
    SELECT * FROM chat_messages 
    WHERE chatId = :chatId 
    ORDER BY timestamp DESC 
    LIMIT 1
"""
    )
    suspend fun getLastMessageByChatId(chatId: String): ChatMessageEntity?

    @Query("SELECT * FROM chat_messages WHERE chatId = :chatId")
    suspend fun getMessagesByChatId(chatId: String): List<ChatMessageEntity>

    @Query("SELECT * FROM chat_messages WHERE status = :status AND chatId = :chatId")
    suspend fun getMessagesByStatus(chatId: String, status: String): List<ChatMessageEntity>

    // Updated the query to only use localMessageId for status updates
    @Query("UPDATE chat_messages SET status = :status WHERE localMessageId = :localMessageId")
    suspend fun updateMessageStatus(localMessageId: String, status: String)

    @Query("SELECT * FROM chat_messages")
    suspend fun getAllMessages(): List<ChatMessageEntity>

    @Query("SELECT * FROM chat_messages WHERE localMessageId = :localMessageId")
    suspend fun getMessageByLocalId(localMessageId: String): ChatMessageEntity?

    @Query("SELECT * FROM chat_messages WHERE SocketMessageId = :socketMessageId")
    suspend fun getMessageBySocketId(socketMessageId: String): ChatMessageEntity?

    @Query("DELETE FROM chat_messages WHERE localMessageId = :messageId")
    fun deleteMessageById(messageId: String)

}

