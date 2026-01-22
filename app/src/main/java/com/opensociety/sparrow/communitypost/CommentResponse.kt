package com.opensociety.sparrow.communitypost


data class CommentResponse(
    val status: String,
    val message: String,
    val data: List<Comment>
)
