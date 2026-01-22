package com.opensociety.sparrow.fragments.response

import com.opensociety.sparrow.communitypost.Post
import com.opensociety.sparrow.communitypost.UserInfo

data class ProfileData(
    val userInfo: ProfileUserInfo,
    val posts: List<UserPost>,
    val lastDocId: String
)
