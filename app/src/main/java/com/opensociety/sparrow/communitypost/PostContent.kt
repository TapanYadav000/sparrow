package com.opensociety.sparrow.communitypost

data class PostContent(
    val title: String,
    val content: String,
    val contentType: String,
    val attachments: String?, // Or list if multiple
    val replytopostId: String?,
    val postType: Int
)

