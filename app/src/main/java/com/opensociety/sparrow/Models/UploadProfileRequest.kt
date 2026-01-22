package com.opensociety.sparrow.Models

data class UploadProfileRequest(
    val name: String,
    val bio: String,
    val interest: List<String>,
    val gender: String,
    val orientation: String,
    val dob: String,
    val personality: String,
    val lovelang: String
)
