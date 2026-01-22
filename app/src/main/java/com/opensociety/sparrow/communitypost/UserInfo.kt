package com.opensociety.sparrow.communitypost

data class UserInfo(
    val liked: MutableList<String> = mutableListOf(),
    val disliked: MutableList<String> = mutableListOf(),
    val notifications: Int
)
