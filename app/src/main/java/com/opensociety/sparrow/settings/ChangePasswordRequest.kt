package com.opensociety.sparrow.settings

data class ChangePasswordRequest(
    val oldPassword: String,
    val password: String
)
