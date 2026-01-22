package com.opensociety.sparrow.chats

sealed class Attachment {
    data class Image(val url: String) : Attachment()
    data class Audio(val url: String) : Attachment()
    data class Video(val url: String) : Attachment()
    // Add other attachment types if necessary
}
