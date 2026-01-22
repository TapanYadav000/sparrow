package com.opensociety.sparrow.fragments.response

import com.opensociety.sparrow.communitypost.CommunityData

data class ProfileResponse(
    val status: String,
    val message: String,
    val data: CommunityData
)
