package com.opensociety.sparrow.communitypost

data class Comment(
    val _id: String,
    val postId: String,
    val userId: String,
    val text: String,
    val likes: Int,
    val repliesCount: Int,
    val replies: MutableList<Reply>,
    val createdAt: String,
    val user: User,
    var isRepliesVisible: Boolean = false,
    var isReply: Boolean = false
)

