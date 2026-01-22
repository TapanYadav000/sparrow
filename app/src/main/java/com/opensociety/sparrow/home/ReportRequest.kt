package com.opensociety.sparrow.home

data class ReportRequest(
    val reportedUserId: String,
    val reason: String,
    val details: String,
    val postId: String
)
