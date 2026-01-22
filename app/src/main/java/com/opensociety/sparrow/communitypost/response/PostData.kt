package com.opensociety.sparrow.communitypost.response

import com.opensociety.sparrow.communitypost.Post
import com.opensociety.sparrow.communitypost.UserInfo

data class PostData(
    val userInfo: UserInfo,
    val posts: Post
)

