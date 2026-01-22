package com.opensociety.sparrow.communitypost.response

data class Engagement(
    val likes: Int,
    val dislikes: Int,
    val commentsCount: Int,
    val slayScore: Int,
    val shares: Int,
    val views: Int
)
