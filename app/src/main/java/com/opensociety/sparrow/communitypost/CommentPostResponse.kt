package com.opensociety.sparrow.communitypost

data class CommentPostResponse(
    val status: String,
    val message: String,
    val data:  CommentDataWrapper
)
