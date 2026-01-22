package com.opensociety.sparrow.utils

import android.net.Uri
import com.opensociety.sparrow.chats.ChatMessage
import com.opensociety.sparrow.storage.ChatMessageEntity
import java.util.UUID
/*
fun uploadImage(uri: Uri, folderName: String, callback:(String?)->Unit){
    var imageUrl: String?=null
    FirebaseStorage.getInstance().getReference(folderName).child(UUID.randomUUID().toString())
        .putFile(uri)
        .addOnSuccessListener {
            it.storage.downloadUrl.addOnSuccessListener {
                imageUrl = it.toString()
                callback(imageUrl!!)
            }
        }

}*/
fun formatTimeAgo(seconds: Long): String {
    val currentTime = System.currentTimeMillis() / 1000
    val timeDifference = currentTime - seconds
    return when {
        timeDifference < 60 -> "$timeDifference seconds ago"
        timeDifference < 3600 -> "${timeDifference / 60} minutes ago"
        timeDifference < 86400 -> "${timeDifference / 3600} hours ago"
        else -> "${timeDifference / 86400} days ago"
    }
}

fun ChatMessage.toEntity(): ChatMessageEntity {
    return ChatMessageEntity(
        sender = this.sender,
        message = this.message,
        isLocal = this.isLocal,
        status = this.status ?: "sending",
        localMessageId = this.localMessageId ?: "",
        SocketMessageId = this.SocketMessageId,
        chatId = this.chatId,
        timestamp = System.currentTimeMillis().toString(), // Assuming you want to generate timestamp here
        // Include attachments and members if needed
        attachments = emptyList(), // or pass actual attachments
        members = emptyList() // or pass actual members
    )
}

// Converts ChatMessageEntity to ChatMessage
fun ChatMessageEntity.toChatMessage(): ChatMessage {
    return ChatMessage(
        sender = this.sender,
        message = this.message,
        isLocal = this.isLocal,
        status = this.status,
        localMessageId = this.localMessageId,
        SocketMessageId = this.SocketMessageId,
        chatId = this.chatId,
    )

}