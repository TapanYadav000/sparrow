package com.opensociety.sparrow.userprofile

import com.opensociety.sparrow.communitypost.Post
import com.opensociety.sparrow.communitypost.UserInfo

data class UserPostData(
    val userInfo: UserInfo,
    val post: List<Post>,
    val lastDocId: String?
)
