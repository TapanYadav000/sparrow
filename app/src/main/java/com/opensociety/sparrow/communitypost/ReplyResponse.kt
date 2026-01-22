package com.opensociety.sparrow.communitypost

data class ReplyResponse(
    val status: String,
    val message: String,
    val data: ReplyWrapper
)
