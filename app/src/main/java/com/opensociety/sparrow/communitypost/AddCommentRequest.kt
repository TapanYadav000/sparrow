package com.opensociety.sparrow.communitypost

data class AddCommentRequest(
    val content: String,
    val postId: String
)