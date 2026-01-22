package com.opensociety.sparrow.profile

data class ReportUserRequest(
    val reportedUserId: String,
    val reason: String,
    val details: String = ""
)
