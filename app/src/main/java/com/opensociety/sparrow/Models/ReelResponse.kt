package com.opensociety.sparrow.Models

import com.opensociety.sparrow.fragments.UserProfileData

data class ReelResponse(
    val status: String,
    val message: String,
    val data: List<UserProfileData>
)
