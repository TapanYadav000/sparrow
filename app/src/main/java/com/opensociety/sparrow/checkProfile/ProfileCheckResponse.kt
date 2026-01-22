package com.opensociety.sparrow.checkProfile

data class ProfileCheckResponse(
    val status: String,
    val message: String,
    val data: UserProfileData?
)
