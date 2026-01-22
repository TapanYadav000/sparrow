package com.opensociety.sparrow.communitypost

data class NewComment(
    val _id: String,
    val postId: String,
    val userId: String,
    val text: String,
    val likes: Int,
    val repliesCount: Int,
    val replies: List<Reply>,
    val createdAt: String,
    val user: User
)
