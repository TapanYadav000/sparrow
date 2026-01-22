package com.opensociety.sparrow.communitypost

data class CommentReply(
    val content: String,
    val commentId: String,
    val replyTo: String
)
