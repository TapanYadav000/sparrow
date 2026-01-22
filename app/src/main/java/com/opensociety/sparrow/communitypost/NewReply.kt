package com.opensociety.sparrow.communitypost

data class NewReply(
    val id:String,
    val username: String?,
    val content: String,
    val likes: Int,
    val replyTo: String,
    val createdAt: String,
    val user: User
)
