package com.opensociety.sparrow.storage.inbox

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.opensociety.sparrow.storage.Converters

@Entity(tableName = "chats")
@TypeConverters(Converters::class)
data class Chat(
    @PrimaryKey val id: String,
    val name: String,
    val lastMessage: String,
    val lastMessageTimestamp: Long
)
