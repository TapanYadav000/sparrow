package com.opensociety.sparrow.searchmodels

data class UserData(
    val followers: Int,
    val following: Int,
    val name: String,
    val bio: String,
    val profilePhotoUrl: String
)
