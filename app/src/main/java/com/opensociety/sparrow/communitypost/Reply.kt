package com.opensociety.sparrow.communitypost

data class Reply(
    val id: String? = null,
    val username: String?,
    val content: String,
    val likes: Int,
    val replyTo: String?,
    val createdAt: String,
    val user: User? = null
)
