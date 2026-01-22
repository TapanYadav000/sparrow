package com.opensociety.sparrow.Models

data class LoginRequest(
    val loginDetail: String,
    val password: String,
    val medium: String,
    val fcmToken: String
)
