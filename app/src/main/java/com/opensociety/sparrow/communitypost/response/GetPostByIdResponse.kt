package com.opensociety.sparrow.communitypost.response

data class GetPostByIdResponse(
    val status: String,
    val message: String,
    val data: PostData
)

