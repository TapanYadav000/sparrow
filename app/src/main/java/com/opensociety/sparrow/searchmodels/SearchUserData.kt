package com.opensociety.sparrow.searchmodels

data class SearchUserData(
    val _id: String,
    val username: String,
    val name: String,
    val mainPhotoUrl: String,
    val collegeName: String,
    val isVerified: String
// This is not nullable since it appears all users have a photo URL
//    @SerializedName("__v")
//    val version: Int
)
