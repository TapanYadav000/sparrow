package com.opensociety.sparrow.profilemodels

data class Profile(
    val id: String,
    val data: ProfileDetails,
    val isConnected: Boolean
)