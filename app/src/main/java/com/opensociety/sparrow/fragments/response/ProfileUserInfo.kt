package com.opensociety.sparrow.fragments.response

class ProfileUserInfo(
    val liked: MutableList<String> = mutableListOf(),
    val disliked: MutableList<String> = mutableListOf(),
    val notifications: Int
)