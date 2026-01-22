package com.opensociety.sparrow.Models

data class UserData(
    val name: String,
    val bio: String?,
    val image: String? // Base64 encoded string
)
