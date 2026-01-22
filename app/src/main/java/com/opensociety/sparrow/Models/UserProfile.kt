package com.opensociety.sparrow.Models

data class UserProfile(
val username: String,
val profilePictureUri: String,
val followers: Int,
val following: Int,
val posts: List<String> // Assuming posts are URLs to images or videos
)
