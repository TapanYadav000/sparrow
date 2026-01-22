package com.opensociety.sparrow.communitypost

import com.google.gson.annotations.SerializedName

data class CommunityData(
    val userInfo: UserInfo,
    val posts: List<Post>, // <-- FIX
    val lastDocId: String
)
